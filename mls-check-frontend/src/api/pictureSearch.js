import request from '@/api/request'

export const pictureSearchApi = {
  // 综合搜索（multipart/form-data）
  search(searchData) {
    const formData = new FormData()

    if (searchData.searchType) formData.append('searchType', searchData.searchType)
    if (searchData.productId) formData.append('productId', searchData.productId)
    if (searchData.page) formData.append('page', searchData.page)
    if (searchData.size) formData.append('size', searchData.size)

    if (searchData.parameters) {
      Object.keys(searchData.parameters).forEach(key => {
        if (searchData.parameters[key]) {
          formData.append(key, searchData.parameters[key])
        }
      })
    }

    if (searchData.referenceImage) {
      formData.append('referenceImage', searchData.referenceImage)
    }

    return request({
      url: '/api/picture-search/search',
      method: 'post',
      data: formData,
      headers: { 'Content-Type': 'multipart/form-data' },
      timeout: 30000
    })
  },

  getCategories() {
    return request({
      url: '/api/picture-search/categories',
      method: 'get'
    })
  }
}



