export default function Card({ icon, title, desc }) {
  return <article className="step">
    <img width="152" height="106" src={'/' + icon + '.svg'} alt="" />
    <h3>{title}</h3>
    <p>{desc}</p>
  </article>
}
