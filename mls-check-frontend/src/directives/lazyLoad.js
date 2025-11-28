/**
 * 图片懒加载指令
 * 使用 Intersection Observer API 实现图片懒加载
 * 当图片进入视口时才开始加载，提升页面性能
 * 
 * 使用方式：
 * <img v-lazy="imageUrl" />
 * <img v-lazy="{ src: imageUrl, loading: loadingUrl, error: errorUrl }" />
 */

// 默认占位图（Base64 透明图片）
const DEFAULT_LOADING = 'data:image/gif;base64,R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7'

// 默认错误图（简单的灰色占位符）
const DEFAULT_ERROR = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIxMDAiIGhlaWdodD0iMTAwIiB2aWV3Qm94PSIwIDAgMTAwIDEwMCI+PHJlY3Qgd2lkdGg9IjEwMCIgaGVpZ2h0PSIxMDAiIGZpbGw9IiNlNWU3ZWIiLz48dGV4dCB4PSI1MCIgeT0iNTAiIGZvbnQtZmFtaWx5PSJBcmlhbCIgZm9udC1zaXplPSIxMiIgZmlsbD0iIzliOWI5YiIgdGV4dC1hbmNob3I9Im1pZGRsZSIgZHk9Ii4zZW0iPuWKoOi9veWksei0pTwvdGV4dD48L3N2Zz4='

// 缓存已加载的图片 URL
const loadedImages = new Set()

// 创建 IntersectionObserver 实例
let observer = null

/**
 * 初始化 Observer
 */
function initObserver() {
  if (observer) return observer
  
  observer = new IntersectionObserver(
    (entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          const el = entry.target
          loadImage(el)
          observer.unobserve(el)
        }
      })
    },
    {
      rootMargin: '50px', // 提前 50px 开始加载
      threshold: 0.01
    }
  )
  
  return observer
}

/**
 * 加载图片
 * @param {HTMLImageElement} el - 图片元素
 */
function loadImage(el) {
  const config = el._lazyConfig || {}
  const src = config.src
  
  if (!src) return
  
  // 如果已经缓存，直接使用
  if (loadedImages.has(src)) {
    el.src = src
    el.classList.remove('lazy-loading')
    el.classList.add('lazy-loaded')
    return
  }
  
  // 创建临时图片预加载
  const img = new Image()
  
  img.onload = () => {
    el.src = src
    el.classList.remove('lazy-loading')
    el.classList.add('lazy-loaded')
    loadedImages.add(src)
  }
  
  img.onerror = () => {
    el.src = config.error || DEFAULT_ERROR
    el.classList.remove('lazy-loading')
    el.classList.add('lazy-error')
  }
  
  img.src = src
}

/**
 * 获取配置
 * @param {string|object} binding - 指令绑定值
 */
function getConfig(binding) {
  if (typeof binding === 'string') {
    return {
      src: binding,
      loading: DEFAULT_LOADING,
      error: DEFAULT_ERROR
    }
  }
  return {
    src: binding.src,
    loading: binding.loading || DEFAULT_LOADING,
    error: binding.error || DEFAULT_ERROR
  }
}

/**
 * Vue 指令定义
 */
export const vLazy = {
  mounted(el, binding) {
    const config = getConfig(binding.value)
    el._lazyConfig = config
    
    // 设置占位图
    el.src = config.loading
    el.classList.add('lazy-loading')
    
    // 初始化并观察
    initObserver().observe(el)
  },
  
  updated(el, binding) {
    const newConfig = getConfig(binding.value)
    const oldSrc = el._lazyConfig?.src
    
    // 如果 src 变化，重新加载
    if (newConfig.src !== oldSrc) {
      el._lazyConfig = newConfig
      el.src = newConfig.loading
      el.classList.remove('lazy-loaded', 'lazy-error')
      el.classList.add('lazy-loading')
      
      // 重新观察
      if (observer) {
        observer.unobserve(el)
        observer.observe(el)
      }
    }
  },
  
  unmounted(el) {
    if (observer) {
      observer.unobserve(el)
    }
    delete el._lazyConfig
  }
}

export default vLazy

