import { useState } from 'react'
import { FiEye, FiEyeOff } from 'react-icons/fi'

export default function TextField({ name, label, type = 'text', ...props }) {
  const [visible, setVisible] = useState(false)
  return <div className="field">
    <label htmlFor={name}>{label}</label>
    <input id={name} name={name} required type={visible ? 'text' : type} {...props} />
    {type === 'password' && <button type="button" onClick={() => setVisible(!visible)}
      aria-label={visible ? 'Hide password' : 'Show password'}>
      {visible ? <FiEyeOff /> : <FiEye />}
    </button>}
  </div>
}
