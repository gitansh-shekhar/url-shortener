import Shortener from './Shortener'
import Card from './Card'
import { useStoreContext } from '../contextApi/useStoreContext'
import { Link } from 'react-router-dom'

export function Steps() {
  return <section id="how-it-works" className="steps wrap">
    <h2>How it works<svg viewBox="0 0 40 40" aria-hidden="true">
      <path d="M6 23 11 7M16 28 31 15M21 36 36 34" fill="none" stroke="currentColor" strokeWidth="4" strokeLinecap="round" />
    </svg></h2>
    <div className="cards">
      <Card icon="paste" title="Paste your link" desc="Enter the long URL you want to share." />
      <Card icon="link" title="Shorten & share" desc="Copy your short link and share it anywhere." />
      <Card icon="track" title="Track clicks" desc="See how your links perform over time." />
    </div>
  </section>
}

export default function LandingPage() {
  const { token } = useStoreContext()
  return <>
    <section className="hero sky">
      <img className="trail" src="/trail.svg" alt="" />
      <img className="plane" src="/plane.svg" alt="" />
      <div className="intro">
        <h1>Short links. <em>Big impact.<svg viewBox="0 0 364 20" preserveAspectRatio="none" aria-hidden="true">
          <path d="M2 16Q137 -11 355 10Q364 12 358 14Q155 3 7 20Q-2 21 2 16" fill="currentColor" />
        </svg></em></h1>
        <p>Turn long URLs into short, shareable links and track every click.</p>
        <Shortener />
        {token && <Link className="hint" to="/dashboard">View my links →</Link>}
      </div>
    </section>
    <Steps />
  </>
}
