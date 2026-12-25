import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import '@fontsource-variable/plus-jakarta-sans'
import '@fontsource/dm-serif-display/latin-400-italic.css'
import './index.css'
import App from './App'
import { ContextProvider } from './contextApi/ContextApi'

const client = new QueryClient({ defaultOptions: { queries: { retry: 1 } } })

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <QueryClientProvider client={client}>
      <ContextProvider><App /></ContextProvider>
    </QueryClientProvider>
  </StrictMode>,
)
