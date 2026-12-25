import { createContext, useContext } from 'react'

export const ContextApi = createContext()
export const useStoreContext = () => useContext(ContextApi)
