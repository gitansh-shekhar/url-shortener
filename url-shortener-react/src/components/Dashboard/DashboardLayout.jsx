import { useLocation } from 'react-router-dom'
import { FiRefreshCw } from 'react-icons/fi'
import { useQueryClient } from '@tanstack/react-query'
import { useFetchMyShortUrls } from '../../hooks/useQuery'
import Shortener from '../Shortener'
import Loader from '../Loader'
import ShortenUrlList from './ShortenUrlList'
import Graph from './Graph'

export default function DashboardLayout() {
  const { state } = useLocation()
  const client = useQueryClient()
  const links = useFetchMyShortUrls()
  return <div className="dashboard">
    <section className="wrap">
      <div className="between">
        <h1>My links</h1>
        <button className="secondary" onClick={() => client.invalidateQueries()}><FiRefreshCw /> Refresh</button>
      </div>
      <Shortener initial={state?.destination} />
      {links.isPending ? <Loader /> : links.isError ? <p role="alert">Couldn’t load links. Try refreshing.</p>
        : links.data.length ? <>
          <div className="panel"><Graph /></div>
          <ShortenUrlList data={links.data} />
        </> : <div className="empty panel">
          <img src="/link.svg" width="116" alt="" />
          <h2>No links yet</h2><p>Paste a URL above to create your first short link.</p>
        </div>}
    </section>
  </div>
}
