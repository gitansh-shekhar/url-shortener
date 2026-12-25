import { Link } from 'react-router-dom'

export default function ErrorPage() {
  return <section className="center-page sky">
    <h1>Page not found</h1>
    <p>Check the address or go back to Linklytics.</p>
    <Link className="button" to="/">Back home</Link>
  </section>
}
