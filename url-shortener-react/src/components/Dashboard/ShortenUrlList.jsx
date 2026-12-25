import ShortenItem from './ShortenItem'

export default function ShortenUrlList({ data }) {
  return <section>
    <h2>Saved links ({data.length})</h2>
    {data.map(item => <ShortenItem key={item.id} {...item} />)}
  </section>
}
