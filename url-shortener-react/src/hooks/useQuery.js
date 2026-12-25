import { useQuery } from '@tanstack/react-query'
import api from '../api/api'
import { useStoreContext } from '../contextApi/useStoreContext'

const auth = token => ({ headers: { Authorization: 'Bearer ' + token } })

export async function createLink(token, originalUrl) {
  const { data } = await api.post('/api/urls/shorten', { originalUrl }, auth(token))
  return data
}

export function useFetchMyShortUrls() {
  const { token } = useStoreContext()
  return useQuery({
    queryKey: ['links'],
    queryFn: async ({ signal }) =>
      (await api.get('/api/urls/myUrls', { ...auth(token), signal })).data,
  })
}

function dateKey(offset) {
  const day = new Date()
  day.setDate(day.getDate() + offset)
  return [day.getFullYear(), day.getMonth() + 1, day.getDate()].map(n => String(n).padStart(2, '0')).join('-')
}

export function useClicks(code = 'totalClicks', days = 7) {
  const { token } = useStoreContext()
  const dates = Array.from({ length: days }, (_, i) => dateKey(i - days + 1))
  return useQuery({
    queryKey: ['analytics', code, dates[0], days],
    queryFn: async ({ signal }) => {
      const { data } = await api.get('/api/urls/analytics/' + code, {
        ...auth(token), signal,
        params: { startDate: dates[0] + 'T00:00:00', endDate: dates.at(-1) + 'T23:59:59.999999' },
      })
      const counts = Array.isArray(data) ? Object.fromEntries(data.map(d => [d.clickDate, d.count])) : data
      return dates.map(date => ({ date, count: counts[date] || 0 }))
    },
  })
}
