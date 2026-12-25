import { useState } from 'react'
import { FiArrowUpRight, FiBarChart2 } from 'react-icons/fi'
import { shortLink } from '../../api/api'
import { CopyButton } from '../Shortener'
import Graph from './Graph'

export default function ShortenItem({ originalUrl, shortUrl, clickCount, createdDate }) {
  const [expanded, setExpanded] = useState(false)
  const href = shortLink(shortUrl)
  return <article className="panel">
    <div className="between link-row">
      <div>
        <a href={href} target="_blank" rel="noreferrer">{href.replace(/^https?:\/\//, '')} <FiArrowUpRight /></a>
        <p title={originalUrl}>{originalUrl}</p>
        <small>{new Date(createdDate).toLocaleDateString()} · {clickCount} {clickCount === 1 ? 'click' : 'clicks'}</small>
      </div>
      <div className="row-actions">
        <CopyButton href={href} />
        <button className="secondary" aria-expanded={expanded} onClick={() => setExpanded(!expanded)}>
          <FiBarChart2 /> Analytics
        </button>
      </div>
    </div>
    {expanded && <Graph code={shortUrl} />}
  </article>
}
