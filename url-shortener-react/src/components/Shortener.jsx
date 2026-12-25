import { useRef, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { FiArrowRight, FiCheck, FiCopy, FiLink, FiX } from 'react-icons/fi'
import { useQueryClient } from '@tanstack/react-query'
import toast from 'react-hot-toast'
import { useStoreContext } from '../contextApi/useStoreContext'
import { errorMessage, shortLink } from '../api/api'
import { createLink } from '../hooks/useQuery'

export function CopyButton({ href }) {
  const [copied, setCopied] = useState(false)
  async function copy() {
    try {
      await navigator.clipboard.writeText(href)
      setCopied(true)
      setTimeout(() => setCopied(false), 2000)
    } catch {
      toast.error('Copy unavailable. Select the short link and copy it manually.')
    }
  }
  return <button className="button" type="button" onClick={copy}>
    {copied ? <><FiCheck /> Copied</> : <><FiCopy /> Copy</>}
  </button>
}

function normalize(input) {
  const value = input.trim()
  if (!value || /\s/.test(value)) return null
  try {
    const url = new URL(/^https?:\/\//i.test(value) ? value : 'https://' + value)
    if ((!url.hostname.includes('.') && url.hostname !== 'localhost' && !url.hostname.startsWith('['))
      || url.username || url.password || url.href.length > 4096) return null
    return url.href
  } catch {
    return null
  }
}

export default function Shortener({ initial = '' }) {
  const [value, setValue] = useState(initial)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [href, setHref] = useState('')
  const input = useRef(null)
  const { token } = useStoreContext()
  const navigate = useNavigate()
  const client = useQueryClient()

  async function shorten(event) {
    event.preventDefault()
    const destination = normalize(value)
    if (!destination) {
      setError('Enter a valid URL, such as https://example.com.')
      input.current.focus()
      return
    }
    if (!token) return navigate('/register', { state: { destination } })
    setBusy(true)
    try {
      const link = await createLink(token, destination)
      client.invalidateQueries({ queryKey: ['links'] })
      setHref(shortLink(link.shortUrl))
      setValue('')
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  return <div className="shortener">
    {href ? <div className="url-box result" role="status">
      <FiCheck /><a href={href} target="_blank" rel="noreferrer">{href}</a>
      <CopyButton href={href} />
      <button className="clear" onClick={() => setHref('')} aria-label="Shorten another link"><FiX /></button>
    </div> : <form className="url-box" onSubmit={shorten}>
      <FiLink aria-hidden="true" />
      <input ref={input} inputMode="url" aria-label="Long URL" autoComplete="url" placeholder="Paste your long URL here"
        value={value} readOnly={busy} onChange={e => { setValue(e.target.value); setError('') }} />
      <button className="button" disabled={busy}>{busy ? 'Shortening…' : 'Shorten URL'} <FiArrowRight /></button>
    </form>}
    {error && <p role="alert">{error}</p>}
    {!token && <p className="hint"><Link to="/register" state={{ destination: normalize(value) }}>Sign up free</Link> to shorten links and track clicks.</p>}
  </div>
}
