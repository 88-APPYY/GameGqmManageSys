import axios from 'axios'

const http = axios.create({ baseURL: '/api' })

export const gameApi = {
  list: () => http.get('/games'),
  create: (data) => http.post('/games', data),
  update: (id, data) => http.put(`/games/${id}`, data),
  remove: (id) => http.delete(`/games/${id}`)
}

export const categoryApi = {
  list: () => http.get('/categories'),
  create: (data) => http.post('/categories', data),
  update: (id, data) => http.put(`/categories/${id}`, data),
  remove: (id) => http.delete(`/categories/${id}`)
}

export const codeApi = {
  list: (params) => http.get('/codes', { params }),
  create: (data) => http.post('/codes', data),
  update: (id, data) => http.put(`/codes/${id}`, data),
  remove: (id) => http.delete(`/codes/${id}`)
}

export const uploadApi = {
  uploadImage: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return http.post('/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  }
}
