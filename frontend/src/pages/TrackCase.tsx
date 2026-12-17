import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Button } from '../components/ui/Button'
import { Input } from '../components/ui/Input'
import { Badge } from '../components/ui/Badge'
import { QuickExit } from '../components/ui/QuickExit'
import { TopBar } from '../components/layout/TopBar'

type Status = 'RECEIVED' | 'UNDER_REVIEW' | 'INFO_REQUESTED' | 'ESCALATED' | 'RESOLVED' | 'CLOSED'

const statusVariant: Record<Status, 'info' | 'warning' | 'success' | 'danger' | 'neutral'> = {
  RECEIVED: 'info', UNDER_REVIEW: 'warning', INFO_REQUESTED: 'warning',
  ESCALATED: 'danger', RESOLVED: 'success', CLOSED: 'neutral',
}

const MOCK_CASES: Record<string, { status: Status; updatedAt: string }> = {
  'SUN-2026-0001-ABC': { status: 'UNDER_REVIEW', updatedAt: '2026-12-17T10:30:00Z' },
}

export default function TrackCase() {
  const navigate = useNavigate()
  const [refNo, setRefNo] = useState('')
  const [statusCode, setStatusCode] = useState('')
  const [result, setResult] = useState<{ status: Status; updatedAt: string } | null>(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [attempts, setAttempts] = useState(0)

  const handleTrack = async (e: React.FormEvent) => {
    e.preventDefault()
    if (attempts >= 5) { setError('Too many attempts. Please wait before trying again.'); return }
    setLoading(true); setError(''); setResult(null)
    await new Promise(r => setTimeout(r, 600))
    const found = MOCK_CASES[refNo.trim().toUpperCase()]
    if (found) { setResult(found); setAttempts(0) }
    else { setError('No case found for these details.'); setAttempts(a => a + 1) }
    setLoading(false)
  }

  return (
    <div className="min-h-screen bg-slate-50 dark:bg-slate-900 px-4 py-8">
      <TopBar />
      <QuickExit />
      <div className="max-w-md mx-auto">
        <button onClick={() => navigate('/guest')} className="text-sm text-indigo-600 dark:text-indigo-400 hover:underline mb-4 block">← Back</button>
        <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100 mb-6">Track your case</h1>

        <div className="bg-white dark:bg-slate-800 rounded-xl shadow-md p-6">
          <form onSubmit={handleTrack} className="space-y-4">
            <Input label="Reference Number" required value={refNo} onChange={e => setRefNo(e.target.value)} placeholder="SUN-2026-0001-ABC" />
            <Input label="Status Code" required value={statusCode} onChange={e => setStatusCode(e.target.value)} type="password" helper="The long code from your receipt" />
            {error && <p className="text-sm text-red-600 dark:text-red-400 bg-red-50 dark:bg-red-900/30 px-3 py-2 rounded-lg">{error}</p>}
            {attempts >= 5 && <p className="text-xs text-amber-700 dark:text-amber-400">Too many attempts. Please wait a few minutes.</p>}
            <Button type="submit" loading={loading} className="w-full">Check status</Button>
          </form>

          {result && (
            <div className="mt-6 pt-6 border-t border-slate-200 dark:border-slate-700">
              <p className="text-sm text-slate-500 dark:text-slate-400 mb-3">Case status:</p>
              <div className="flex items-center justify-between">
                <Badge variant={statusVariant[result.status]}>{result.status.replace('_', ' ')}</Badge>
                <p className="text-xs text-slate-400">{new Date(result.updatedAt).toLocaleDateString()}</p>
              </div>
              <p className="text-xs text-slate-400 dark:text-slate-500 mt-3">Last updated: {new Date(result.updatedAt).toLocaleString()}</p>
            </div>
          )}
        </div>

        <p className="text-xs text-slate-400 dark:text-slate-500 mt-4 text-center">
          Status and date only are shown. No complaint content is returned.
        </p>
      </div>
    </div>
  )
}
