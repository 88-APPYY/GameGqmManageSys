import axios from 'axios'

const http = axios.create({ baseURL: '/api' })

export const gameApi = {
  list: () => http.get('/games'),
  create: (data) => http.post('/games', data),
  update: (id, data) => http.put(`/games/${id}`, data),
  remove: (id) => http.delete(`/games/${id}`)
}

export const codeApi = {
  list: (gameId) => http.get('/codes', { params: gameId ? { gameId } : {} }),
  create: (data) => http.post('/codes', data),
  update: (id, data) => http.put(`/codes/${id}`, data),
  remove: (id) => http.delete(`/codes/${id}`)
}
