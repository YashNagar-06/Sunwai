import { Routes, Route } from 'react-router-dom'
import { useEffect } from 'react'
import { ToastProvider } from './components/ui/Toast'
import { useTheme } from './lib/theme'

import Portal from './pages/Portal'
import Login from './pages/Login'
import GuestDashboard from './pages/GuestDashboard'
import ComplaintWizard from './pages/ComplaintWizard'
import HowToUse from './pages/HowToUse'
import TrackCase from './pages/TrackCase'
import SecretChamber from './pages/SecretChamber'
import Receipt from './pages/Receipt'
import CommitteeDashboard from './pages/dashboards/CommitteeDashboard'
import HodDashboard from './pages/dashboards/HodDashboard'
import AdminDashboard from './pages/dashboards/AdminDashboard'
import HealthPage from './pages/HealthPage'

function AppRoutes() {
  const { theme } = useTheme()

  useEffect(() => {
    document.documentElement.setAttribute('data-theme', theme)
    document.documentElement.classList.toggle('dark', theme === 'dark')
  }, [theme])

  return (
    <Routes>
      <Route path="/" element={<Portal />} />
      <Route path="/login/:role" element={<Login />} />
      <Route path="/guest" element={<GuestDashboard />} />
      <Route path="/guest/complaint" element={<ComplaintWizard />} />
      <Route path="/guest/witness" element={<ComplaintWizard />} />
      <Route path="/guest/how-to-use" element={<HowToUse />} />
      <Route path="/guest/track" element={<TrackCase />} />
      <Route path="/guest/chamber" element={<SecretChamber />} />
      <Route path="/guest/receipt" element={<Receipt />} />
      <Route path="/guest/support" element={<HowToUse />} />
      <Route path="/dashboard/committee" element={<CommitteeDashboard />} />
      <Route path="/dashboard/hod" element={<HodDashboard />} />
      <Route path="/dashboard/admin" element={<AdminDashboard />} />
      <Route path="/health" element={<HealthPage />} />
    </Routes>
  )
}

export default function App() {
  return (
    <ToastProvider>
      <AppRoutes />
    </ToastProvider>
  )
}
