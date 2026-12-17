import { useEffect, useState } from 'react'
import { fetchHealth } from '../lib/api'

type State = 'loading' | 'up' | 'error'

export default function HealthPage() {
  const [state, setState] = useState<State>('loading')
  const [errorMsg, setErrorMsg] = useState<string>('')

  useEffect(() => {
    fetchHealth()
      .then(() => setState('up'))
      .catch((err: Error) => {
        setState('error')
        setErrorMsg(err.message)
      })
  }, [])

  return (
    <main className="min-h-screen bg-gray-50 flex items-center justify-center p-4">
      <div className="bg-white rounded-2xl shadow-md p-8 max-w-sm w-full text-center">
        <h1 className="text-2xl font-semibold text-primary-700 mb-6">Sunwai</h1>

        {state === 'loading' && (
          <div className="flex flex-col items-center gap-3">
            <div className="w-8 h-8 border-4 border-primary-500 border-t-transparent rounded-full animate-spin" />
            <p className="text-gray-500 text-sm">Connecting to server…</p>
          </div>
        )}

        {state === 'up' && (
          <div className="flex flex-col items-center gap-3">
            <span className="text-4xl">✅</span>
            <p className="text-green-700 font-medium">Backend is running</p>
            <p className="text-gray-400 text-xs">GET /api/health → UP</p>
          </div>
        )}

        {state === 'error' && (
          <div className="flex flex-col items-center gap-3">
            <span className="text-4xl">⚠️</span>
            <p className="text-amber-700 font-medium">Could not reach the server</p>
            <p className="text-gray-400 text-xs break-all">{errorMsg}</p>
            <p className="text-gray-500 text-xs mt-1">
              Make sure the backend is running on{' '}
              <code className="bg-gray-100 px-1 rounded">
                {import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'}
              </code>
            </p>
          </div>
        )}
      </div>
    </main>
  )
}
