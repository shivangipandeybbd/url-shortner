import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || '',
})

export const shortenUrl = (url) =>
  api.post('/api/v1/urls', { url }).then(r => r.data.data)

export const getStats = (code) =>
  api.get(`/api/v1/urls/${code}/stats`).then(r => r.data.data)

export const getTimeline = (code) =>
  api.get(`/api/v1/urls/${code}/stats/timeline`).then(r => r.data.data)

export const getBreakdown = (code) =>
  api.get(`/api/v1/urls/${code}/stats/breakdown`).then(r => r.data.data)
