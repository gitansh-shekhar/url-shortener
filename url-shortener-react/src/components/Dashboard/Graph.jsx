import { useState } from 'react'
import { Bar } from 'react-chartjs-2'
import { Chart, BarElement, CategoryScale, LinearScale, Tooltip } from 'chart.js'
import { useClicks } from '../../hooks/useQuery'
import Loader from '../Loader'

Chart.register(BarElement, CategoryScale, LinearScale, Tooltip)

export default function Graph({ code }) {
  const [days, setDays] = useState(7)
  const { data, isPending, isError } = useClicks(code, days)
  if (isPending) return <Loader />
  if (isError) return <p role="alert">Analytics unavailable. Please refresh.</p>
  const total = data.reduce((sum, item) => sum + item.count, 0)
  return <section className="graph">
    <div className="between">
      <h2>{total} {total === 1 ? 'click' : 'clicks'}</h2>
      <select aria-label="Time period" value={days} onChange={e => setDays(Number(e.target.value))}>
        <option value="7">Last 7 days</option>
        <option value="30">Last 30 days</option>
      </select>
    </div>
    {total === 0 ? <p className="empty">No clicks in this period.</p> :
      <div className="chart"><Bar
        aria-label={data.map(d => d.date + ' — ' + d.count).join(', ')}
        data={{
          labels: data.map(d => new Date(d.date + 'T00:00:00').toLocaleDateString('en', { month: 'short', day: 'numeric' })),
          datasets: [{ label: 'Clicks', data: data.map(d => d.count), backgroundColor: '#315dfb', borderRadius: 6, maxBarThickness: 42 }],
        }}
        options={{ maintainAspectRatio: false, scales: {
          y: { beginAtZero: true, ticks: { precision: 0 } },
          x: { grid: { display: false }, ticks: { maxRotation: 0, maxTicksLimit: 10 } },
        } }}
      /></div>}
  </section>
}
