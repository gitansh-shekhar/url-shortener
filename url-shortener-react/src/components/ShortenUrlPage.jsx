import { useEffect } from 'react'
import { useParams } from 'react-router-dom'
import { apiOrigin } from '../api/api'
import ErrorPage from './ErrorPage'

export default function ShortenUrlPage() {
  const { url } = useParams()
  const valid = /^[A-Za-z0-9]{8}$/.test(url)
  useEffect(() => {
    if (valid) window.location.replace(apiOrigin ? apiOrigin + '/' + url : '/s/' + url)
  }, [url, valid])
  return valid ? <p className="empty">Redirecting…</p> : <ErrorPage />
}
