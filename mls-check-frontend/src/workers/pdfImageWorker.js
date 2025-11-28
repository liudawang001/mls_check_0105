/**
 * PDF 图片处理 Web Worker
 * 在后台线程中处理图片加载、缩放和格式转换
 * 避免阻塞主线程，提升 PDF 导出性能
 *
 * 优化版：支持并发批量处理，大幅提升处理速度
 */

// 并发配置
const CONCURRENT_LIMIT = 4  // 同时处理的图片数量（根据设备性能调整）

// Worker 接收消息处理
self.addEventListener('message', async (e) => {
  const { type, data } = e.data

  try {
    switch (type) {
      case 'LOAD_AND_PROCESS_IMAGES':
        await processImages(data)
        break

      case 'PROCESS_SINGLE_IMAGE':
        await processSingleImage(data)
        break

      default:
        self.postMessage({
          type: 'ERROR',
          error: `Unknown message type: ${type}`
        })
    }
  } catch (error) {
    self.postMessage({
      type: 'ERROR',
      error: error.message
    })
  }
})

/**
 * 批量并发处理图片（优化版）
 * @param {Object} data - 包含图片列表和配置
 */
async function processImages(data) {
  const { images, maxSize = 600, quality = 0.85, baseUrl } = data
  const results = new Array(images.length)  // 预分配数组，保持顺序
  let completedCount = 0

  /**
   * 处理单张图片的核心逻辑
   * @param {Object} imageData - 图片数据
   */
  const processOne = async (imageData) => {
    try {
      // 加载图片
      const imgUrl = `${baseUrl}/api/files/image/${imageData.imagePath}`
      const response = await fetch(imgUrl)

      if (!response.ok) {
        throw new Error(`HTTP ${response.status}`)
      }

      const blob = await response.blob()
      const bitmap = await createImageBitmap(blob)

      // 计算缩放尺寸
      let width = bitmap.width
      let height = bitmap.height

      if (width > height) {
        if (width > maxSize) {
          height = (maxSize / width) * height
          width = maxSize
        }
      } else {
        if (height > maxSize) {
          width = (maxSize / height) * width
          height = maxSize
        }
      }

      // 创建离屏画布处理图片
      const canvas = new OffscreenCanvas(Math.round(width), Math.round(height))
      const ctx = canvas.getContext('2d')

      ctx.imageSmoothingEnabled = true
      ctx.imageSmoothingQuality = 'high'
      ctx.drawImage(bitmap, 0, 0, width, height)

      // 转换为 JPEG Blob
      const processedBlob = await canvas.convertToBlob({
        type: 'image/jpeg',
        quality: quality
      })

      // 转换为 Base64
      const base64 = await blobToBase64(processedBlob)

      // 释放资源
      bitmap.close()

      return {
        imagePath: imageData.imagePath,
        workDate: imageData.workDate,
        customer: imageData.customer,
        patternType: imageData.patternType,
        difficulty: imageData.difficulty,
        orderType: imageData.orderType,
        base64,
        success: true
      }

    } catch (error) {
      console.warn(`图片处理失败: ${imageData.imagePath}`, error)
      return {
        imagePath: imageData.imagePath,
        workDate: imageData.workDate,
        customer: imageData.customer,
        patternType: imageData.patternType,
        difficulty: imageData.difficulty,
        orderType: imageData.orderType,
        base64: null,
        success: false,
        error: error.message
      }
    }
  }

  /**
   * 更新并发送进度
   */
  const updateProgress = () => {
    completedCount++
    self.postMessage({
      type: 'PROGRESS',
      current: completedCount,
      total: images.length,
      percentage: Math.round((completedCount / images.length) * 100)
    })
  }

  // 使用并发池处理图片
  const processBatch = async (startIndex) => {
    const batch = []
    const endIndex = Math.min(startIndex + CONCURRENT_LIMIT, images.length)

    for (let i = startIndex; i < endIndex; i++) {
      const idx = i  // 捕获索引值
      batch.push(
        processOne(images[i]).then(result => {
          results[idx] = result  // 保持原始顺序
          updateProgress()
          return result
        })
      )
    }

    await Promise.all(batch)

    // 如果还有更多图片，继续处理下一批
    if (endIndex < images.length) {
      await processBatch(endIndex)
    }
  }

  // 开始并发处理
  if (images.length > 0) {
    await processBatch(0)
  }

  // 发送完成消息
  self.postMessage({
    type: 'COMPLETE',
    results
  })
}

/**
 * 处理单张图片
 * @param {Object} data - 单张图片数据
 */
async function processSingleImage(data) {
  const { imagePath, maxSize = 600, quality = 0.85, baseUrl } = data

  try {
    const imgUrl = `${baseUrl}/api/files/image/${imagePath}`
    const blob = await fetch(imgUrl).then(r => r.blob())
    const bitmap = await createImageBitmap(blob)

    let width = bitmap.width
    let height = bitmap.height
    
    if (width > height) {
      if (width > maxSize) {
        height = (maxSize / width) * height
        width = maxSize
      }
    } else {
      if (height > maxSize) {
        width = (maxSize / height) * width
        height = maxSize
      }
    }

    const canvas = new OffscreenCanvas(width, height)
    const ctx = canvas.getContext('2d')

    ctx.imageSmoothingEnabled = true
    ctx.imageSmoothingQuality = 'high'  // 使用高质量渲染
    ctx.drawImage(bitmap, 0, 0, width, height)

    const processedBlob = await canvas.convertToBlob({
      type: 'image/jpeg',
      quality: quality
    })

    const base64 = await blobToBase64(processedBlob)

    self.postMessage({
      type: 'SINGLE_COMPLETE',
      result: {
        imagePath,
        base64,
        success: true
      }
    })

  } catch (error) {
    self.postMessage({
      type: 'SINGLE_COMPLETE',
      result: {
        imagePath,
        base64: null,
        success: false,
        error: error.message
      }
    })
  }
}

/**
 * 将 Blob 转换为 Base64
 */
function blobToBase64(blob) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onloadend = () => resolve(reader.result)
    reader.onerror = reject
    reader.readAsDataURL(blob)
  })
}

