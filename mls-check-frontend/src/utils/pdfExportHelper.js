/**
 * PDF 导出辅助工具
 * 封装 Web Worker 调用逻辑
 */

export class PDFImageProcessor {
  constructor() {
    this.worker = null
    this.isProcessing = false
  }

  /**
   * 初始化 Worker
   */
  init() {
    if (!this.worker) {
      this.worker = new Worker(
        new URL('../workers/pdfImageWorker.js', import.meta.url),
        { type: 'module' }
      )
    }
  }

  /**
   * 批量处理图片
   * @param {Array} images - 图片数据列表
   * @param {Object} options - 配置选项
   * @param {Function} onProgress - 进度回调
   * @returns {Promise<Array>} 处理后的图片列表
   */
  async processImages(images, options = {}, onProgress = null) {
    this.init()

    const {
      maxSize = 600,      // 默认600px，保证清晰度
      quality = 0.85,     // 默认0.85质量，平衡文件大小和清晰度
      baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8082'
    } = options

    return new Promise((resolve, reject) => {
      this.isProcessing = true

      // 设置消息监听器
      const messageHandler = (e) => {
        const { type, results, current, total, percentage, error } = e.data

        switch (type) {
          case 'PROGRESS':
            if (onProgress) {
              onProgress({ current, total, percentage })
            }
            break

          case 'COMPLETE':
            this.worker.removeEventListener('message', messageHandler)
            this.isProcessing = false
            resolve(results)
            break

          case 'ERROR':
            this.worker.removeEventListener('message', messageHandler)
            this.isProcessing = false
            reject(new Error(error))
            break
        }
      }

      this.worker.addEventListener('message', messageHandler)

      // 发送处理请求
      this.worker.postMessage({
        type: 'LOAD_AND_PROCESS_IMAGES',
        data: {
          images,
          maxSize,
          quality,
          baseUrl
        }
      })
    })
  }

  /**
   * 处理单张图片
   * @param {String} imagePath - 图片路径
   * @param {Object} options - 配置选项
   * @returns {Promise<Object>} 处理后的图片数据
   */
  async processSingleImage(imagePath, options = {}) {
    this.init()

    const {
      maxSize = 600,      // 默认600px，保证清晰度
      quality = 0.85,     // 默认0.85质量，平衡文件大小和清晰度
      baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8082'
    } = options

    return new Promise((resolve, reject) => {
      const messageHandler = (e) => {
        const { type, result, error } = e.data

        if (type === 'SINGLE_COMPLETE') {
          this.worker.removeEventListener('message', messageHandler)
          if (result.success) {
            resolve(result)
          } else {
            reject(new Error(error || 'Image processing failed'))
          }
        } else if (type === 'ERROR') {
          this.worker.removeEventListener('message', messageHandler)
          reject(new Error(error))
        }
      }

      this.worker.addEventListener('message', messageHandler)

      this.worker.postMessage({
        type: 'PROCESS_SINGLE_IMAGE',
        data: {
          imagePath,
          maxSize,
          quality,
          baseUrl
        }
      })
    })
  }

  /**
   * 终止 Worker
   */
  terminate() {
    if (this.worker) {
      this.worker.terminate()
      this.worker = null
      this.isProcessing = false
    }
  }

  /**
   * 检查浏览器是否支持 Web Worker
   */
  static isSupported() {
    return typeof Worker !== 'undefined' && typeof OffscreenCanvas !== 'undefined'
  }
}

/**
 * 创建单例实例
 */
let processorInstance = null

export function getPDFImageProcessor() {
  if (!processorInstance) {
    processorInstance = new PDFImageProcessor()
  }
  return processorInstance
}

/**
 * 清理处理器实例
 */
export function cleanupPDFImageProcessor() {
  if (processorInstance) {
    processorInstance.terminate()
    processorInstance = null
  }
}

