import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { FiArrowUpRight, FiMenu, FiX } from 'react-icons/fi'
import { useStoreContext } from '../contextApi/useStoreContext'

export default function Navbar() {
  const { token, setToken } = useStoreContext()
  const { pathname, hash, state } = useLocation()
  const [open, setOpen] = useState(false)
  const navigate = useNavigate()
  const actions = token ? <>
    <button onClick={() => { setToken(null); navigate('/') }}>Log out</button>
    <Link className="button" to="/dashboard">Dashboard <FiArrowUpRight /></Link>
  </> : <>
    <Link to="/login" state={state}>Log in</Link>
    <Link className="button" to="/register" state={state}>Get started <FiArrowUpRight /></Link>
  </>
  return <header onKeyDown={event => { if (event.key === 'Escape') setOpen(false) }}>
    <div className="wrap navbar" onClick={event => {
      if (event.target.closest('a,button:not(.menu)')) setOpen(false)
    }}>
      <Link className="brand" to="/"><img src="/favicon.svg" alt="" />Linklytics</Link>
      <nav id="main-nav" className={open ? 'open' : ''}>
        {[['/', 'Home'], ['/#how-it-works', 'How it works'], ['/about', 'About']].map(([href, label]) =>
          <Link key={href} to={href} aria-current={pathname + hash === href ? 'page' : undefined}>{label}</Link>)}
        <div className="mobile-actions">{actions}</div>
      </nav>
      <div className="actions">{actions}</div>
      <button className="menu" aria-controls="main-nav" aria-expanded={open} aria-label="Menu"
        onClick={() => setOpen(!open)}>{open ? <FiX /> : <FiMenu />}</button>
    </div>
  </header>
}
