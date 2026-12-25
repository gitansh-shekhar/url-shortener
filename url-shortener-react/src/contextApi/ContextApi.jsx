import { useCallback, useEffect, useState } from 'react'
import { useQueryClient } from '@tanstack/react-query'
import toast from 'react-hot-toast'
import api from '../api/api'

import { ContextApi } from './useStoreContext'
const key = 'JWT_TOKEN'

function readSession() {
  try {
    const token = JSON.parse(localStorage.getItem(key))
    return typeof token === 'string' && token ? token : null
  } catch {
    return null
  }
}

export function ContextProvider({ children }) {
  const [token, update] = useState(readSession)
  const client = useQueryClient()
  const setToken = useCallback(value => {
    client.clear()
    if (value) localStorage.setItem(key, JSON.stringify(value))
    else localStorage.removeItem(key)
    update(value)
  }, [client])

  useEffect(() => {
    const interceptor = api.interceptors.response.use(undefined, error => {
      if (error.response?.status === 401 && token && token === readSession()
          && error.config.headers.Authorization === 'Bearer ' + token) {
        setToken(null)
        toast.error('Your session expired. Please log in again.')
      }
      return Promise.reject(error)
    })
    function sync(event) {
      if (event.key === key || event.key === null) {
        client.clear()
        update(readSession())
      }
    }
    window.addEventListener('storage', sync)
    return () => {
      api.interceptors.response.eject(interceptor)
      window.removeEventListener('storage', sync)
    }
  }, [client, token, setToken])

  return <ContextApi.Provider value={{ token, setToken }}>{children}</ContextApi.Provider>
}
