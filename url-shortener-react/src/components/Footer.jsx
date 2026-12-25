import { Link } from 'react-router-dom'

const year = new Date().getFullYear()

export default function Footer() {
  return <footer><div className="wrap between">
    <span>© {year} Linklytics</span>
    <Link to="/about">About Linklytics</Link>
  </div></footer>
}

