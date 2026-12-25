import axios from 'axios'

export const apiOrigin = import.meta.env.VITE_BACKEND_URL?.replace(/\/$/, '') || ''
export default axios.create({ baseURL: apiOrigin, timeout: 15000 })

export function shortLink(code) {
  const domain = import.meta.env.VITE_REACT_SUBDOMAIN?.replace(/\/$/, '')
  return (domain || (apiOrigin || window.location.origin) + '/s') + '/' + code
}

export function errorMessage(error) {
  const data = error.response?.data
  if (data?.errors) return Object.values(data.errors)[0]
  return data?.message || 'Could not reach the server. Please try again.'
}
