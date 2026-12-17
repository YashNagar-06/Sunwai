import { useEffect, useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { Button } from '../components/ui/Button'
import { QuickExit } from '../components/ui/QuickExit'

interface ReceiptState { referenceNo: string; statusCode: string; pin: string }

export default function Receipt() {
  const location = useLocation()
  const navigate = useNavigate()
  const state = location.state as ReceiptState | null
  const [revealed, setRevealed] = useState(false)

  useEffect(() => {
    if (!state) navigate('/guest')
  }, [state, navigate])

  if (!state) return null

  return (
    <div className="min-h-screen bg-slate-50 dark:bg-slate-900 px-4 py-8">
      <QuickExit />
      <div className="max-w-md mx-auto">
        <div className="bg-green-50 dark:bg-green-900/30 border border-green-300 dark:border-green-700 rounded-xl p-5 mb-6">
          <p className="text-green-700 dark:text-green-300 font-semibold text-lg">✅ Complaint submitted</p>
          <p className="text-green-600 dark:text-green-400 text-sm mt-1">Your complaint has been received by the Anti-Ragging Committee.</p>
        </div>

        <div className="bg-red-50 dark:bg-red-900/30 border border-red-300 dark:border-red-700 rounded-xl p-4 mb-6">
          <p className="text-red-700 dark:text-red-300 font-semibold text-sm">⚠️ These codes are shown ONCE and cannot be recovered</p>
          <p className="text-red-600 dark:text-red-400 text-xs mt-1">Write them down or print this page immediately before closing.</p>
        </div>

        <div className="bg-white dark:bg-slate-800 rounded-xl shadow-md p-6 space-y-4">
          <div>
            <p className="text-xs font-medium text-slate-500 dark:text-slate-400 uppercase tracking-wide mb-1">Reference Number</p>
            <p className="font-mono font-bold text-slate-800 dark:text-slate-100 text-lg">{state.referenceNo}</p>
            <p className="text-xs text-slate-400 mt-0.5">Use this to track your case</p>
          </div>

          <div>
            <p className="text-xs font-medium text-slate-500 dark:text-slate-400 uppercase tracking-wide mb-1">Status Code</p>
            {revealed ? (
              <p className="font-mono text-sm text-slate-800 dark:text-slate-100 break-all bg-slate-50 dark:bg-slate-700 px-3 py-2 rounded-lg">{state.statusCode}</p>
            ) : (
              <button onClick={() => setRevealed(true)} className="text-sm text-indigo-600 dark:text-indigo-400 hover:underline">🔍 Click to reveal</button>
            )}
            <p className="text-xs text-slate-400 mt-0.5">Use with reference number to track and enter the Chamber</p>
          </div>

          <div>
            <p className="text-xs font-medium text-slate-500 dark:text-slate-400 uppercase tracking-wide mb-1">Chamber PIN</p>
            {revealed ? (
              <p className="font-mono text-lg font-bold text-slate-800 dark:text-slate-100">{state.pin}</p>
            ) : (
              <button onClick={() => setRevealed(true)} className="text-sm text-indigo-600 dark:text-indigo-400 hover:underline">🔍 Click to reveal</button>
            )}
            <p className="text-xs text-slate-400 mt-0.5">Use with Status Code to access the Secret Chamber</p>
          </div>

          <Button variant="secondary" className="w-full" onClick={() => window.print()}>🖨️ Print this page</Button>
        </div>

        <Button className="w-full mt-4" onClick={() => navigate('/guest')}>Return to home</Button>
      </div>
    </div>
  )
}
