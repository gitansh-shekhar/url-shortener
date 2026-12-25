import { Link } from 'react-router-dom'
import { Steps } from './LandingPage'
import { useStoreContext } from '../contextApi/useStoreContext'

export default function AboutPage() {
  const { token } = useStoreContext()
  return <>
    <section className="sky about center-page">
      <h1>About <em>Linklytics</em></h1>
      <p>Linklytics turns long web addresses into short links. Each link takes visitors straight to its destination, and your private dashboard shows daily click counts for each link and all your links combined.</p>
      <Link className="button" to={token ? '/dashboard' : '/register'}>{token ? 'Open dashboard' : 'Get started free'}</Link>
    </section>
    <Steps />
  </>
}
