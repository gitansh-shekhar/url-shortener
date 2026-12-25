import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { FiArrowRight } from 'react-icons/fi'
import TextField from './TextField'
import { useStoreContext } from '../contextApi/useStoreContext'
import api, { errorMessage } from '../api/api'
import { createLink } from '../hooks/useQuery'
import toast from 'react-hot-toast'

export default function LoginPage({ register = false }) {
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const { setToken } = useStoreContext()
  const { state } = useLocation()
  const navigate = useNavigate()
  const title = register ? 'Create account' : 'Log in'

  async function submit(event) {
    event.preventDefault()
    const credentials = Object.fromEntries(new FormData(event.currentTarget))
    setBusy(true)
    setError('')
    try {
      const { data } = await api.post('/api/auth/' + (register ? 'register' : 'login'), credentials)
      let pending = state?.destination
      if (pending) {
        try {
          await createLink(data.token, pending)
          pending = ''
          toast.success('Short link created')
        } catch (err) {
          toast.error(errorMessage(err))
        }
      }
      setToken(data.token)
      navigate('/dashboard', { replace: true, state: { destination: pending } })
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  return <section className="center-page sky">
    <form className="auth panel" onSubmit={submit}>
      <img src="/favicon.svg" alt="" width="42" />
      <h1>{register ? 'Create your account' : 'Welcome back'}</h1>
      <p>{state?.destination ? (register ? 'Sign up' : 'Log in') + ' to shorten ' + new URL(state.destination).hostname + '.'
        : register ? 'Shorten links and track clicks for free.' : 'Log in to manage your links.'}</p>
      {register && <TextField label="Name" name="username" autoComplete="name" placeholder="Your name" maxLength={80} />}
      <TextField label="Email" name="email" autoComplete="email" type="email" placeholder="you@example.com" />
      <TextField label="Password" name="password" type="password" minLength={register ? 6 : undefined}
        autoComplete={register ? 'new-password' : 'current-password'}
        placeholder={register ? 'At least 6 characters' : 'Enter your password'} />
      {error && <p role="alert">{error}</p>}
      <button disabled={busy} className="button">{busy ? 'Please wait…' : title} <FiArrowRight /></button>
      <small>{register ? 'Already have an account? ' : 'New to Linklytics? '}
        <Link to={register ? '/login' : '/register'} state={state} replace>{register ? 'Log in' : 'Sign up free'}</Link>
      </small>
    </form>
  </section>
}

