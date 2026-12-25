import { lazy, Suspense, useEffect } from 'react'
import { Routes, Route, Navigate, useLocation } from 'react-router-dom'
import { Toaster } from 'react-hot-toast'
import { useStoreContext } from './contextApi/useStoreContext'
import Navbar from './components/NavBar'
import Footer from './components/Footer'
import LoginPage from './components/LoginPage'
import RegisterPage from './components/RegisterPage'
import LandingPage from './components/LandingPage'
import AboutPage from './components/AboutPage'
import ShortenUrlPage from './components/ShortenUrlPage'
import ErrorPage from './components/ErrorPage'
import Loader from './components/Loader'

const Dashboard = lazy(() => import('./components/Dashboard/DashboardLayout'))

export function SubDomainRouter() {
  return <Routes>
    <Route path="/:url" element={<ShortenUrlPage />} />
    <Route path="*" element={<ErrorPage />} />
  </Routes>
}

export default function AppRouter() {
  const { token } = useStoreContext()
  const { pathname, hash } = useLocation()
  useEffect(() => {
    if (hash === '#how-it-works') document.getElementById('how-it-works')?.scrollIntoView()
    else window.scrollTo(0, 0)
  }, [pathname, hash])
  const dashboard = <Navigate to="/dashboard" replace />
  return <>
    <Navbar />
    <main>
      <Suspense fallback={<Loader />}>
        <Routes>
          <Route path="/" element={<LandingPage />} />
          <Route path="/about" element={<AboutPage />} />
          <Route path="/login" element={token ? dashboard : <LoginPage />} />
          <Route path="/register" element={token ? dashboard : <RegisterPage />} />
          <Route path="/dashboard" element={token ? <Dashboard /> : <Navigate replace to="/login" />} />
          <Route path="/s/:url" element={<ShortenUrlPage />} />
          <Route path="*" element={<ErrorPage />} />
        </Routes>
      </Suspense>
    </main>
    <Footer />
    <Toaster position="bottom-center" />
  </>
}
