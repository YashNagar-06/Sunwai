import { useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { Button } from '../components/ui/Button'
import { PasswordInput } from '../components/ui/PasswordInput'
import { Input } from '../components/ui/Input'
import { useLanguage } from '../lib/i18n'
import { TopBar } from '../components/layout/TopBar'

type ErrorState = 'none' | 'invalid' | 'locked' | 'server'

const roleInfo: Record<string, { label: string; icon: string; color: string; desc: string }> = {
  committee: { label: 'Anti-Ragging Committee', icon: '🛡️', color: 'indigo', desc: 'For committee members managing anti-ragging cases.' },
  hod:       { label: 'HOD / Director',         icon: '🎓', color: 'purple', desc: 'For Heads of Department and the Director.' },
  admin:     { label: 'Admin',                  icon: '⚙️', color: 'slate',  desc: 'For system administration only. No complaint access.' },
}

export default function Login() {
  const { role = 'committee' } = useParams<{ role: string }>()
  const navigate = useNavigate()
  const { t } = useLanguage()

  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [loading, setLoading] = useState(false)
  const [errorState, setErrorState] = useState<ErrorState>('none')

  // Dev toggle to preview all error states
  const [devError, setDevError] = useState<ErrorState>('none')

  const info = roleInfo[role] ?? roleInfo.committee
  const shownError = devError !== 'none' ? devError : errorState

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setLoading(true)
    setErrorState('none')

    // Mock: treat "wrong" as error, "arc.member1" as success
    await new Promise(r => setTimeout(r, 800))
    if (username === 'arc.member1' || username === 'hod.member1' || username === 'admin') {
      navigate(`/dashboard/${role}`)
    } else {
      setErrorState('invalid')
    }
    setLoading(false)
  }

  return (
    <div className="min-h-screen flex bg-slate-50 dark:bg-slate-900">
      <TopBar />

      {/* Left info panel */}
      <div className="hidden lg:flex flex-col justify-center w-2/5 bg-indigo-700 dark:bg-indigo-900 p-12 text-white">
        <div className="text-5xl mb-6">{info.icon}</div>
        <h1 className="text-3xl font-bold mb-3">Sunwai</h1>
        <p className="text-indigo-200 text-lg mb-6">{info.label}</p>
        <p className="text-indigo-200 text-sm leading-relaxed">{info.desc}</p>
        <div className="mt-auto pt-12">
          <p className="text-indigo-300 text-xs">
            This system handles confidential complaint data. Unauthorised access is prohibited.
          </p>
        </div>
      </div>

      {/* Right form panel */}
      <div className="flex-1 flex items-center justify-center p-6">
        <div className="w-full max-w-sm">
          <div className="lg:hidden text-center mb-8">
            <span className="text-4xl">{info.icon}</span>
            <h2 className="text-2xl font-bold text-slate-800 dark:text-slate-100 mt-2">{info.label}</h2>
          </div>

          <h2 className="hidden lg:block text-2xl font-bold text-slate-800 dark:text-slate-100 mb-8">{t('login.title')}</h2>

          {/* Dev error state toggle */}
          <div className="mb-4 p-3 bg-amber-50 dark:bg-amber-900/30 rounded-lg border border-amber-200 text-xs">
            <p className="font-medium text-amber-800 dark:text-amber-300 mb-2">Dev preview:</p>
            <div className="flex flex-wrap gap-2">
              {(['none','invalid','locked','server'] as ErrorState[]).map(e => (
                <button key={e} onClick={() => setDevError(e)}
                  className={`px-2 py-1 rounded ${devError === e ? 'bg-amber-500 text-white' : 'bg-white text-amber-700 border border-amber-300'}`}>
                  {e}
                </button>
              ))}
            </div>
          </div>

          <form onSubmit={handleSubmit} className="space-y-4">
            <Input
              label={t('login.username')}
              required
              value={username}
              onChange={e => setUsername(e.target.value)}
              autoComplete="username"
            />
            <PasswordInput
              label={t('login.password')}
              required
              value={password}
              onChange={e => setPassword(e.target.value)}
              autoComplete="current-password"
            />

            {shownError === 'invalid' && (
              <p className="text-sm text-red-600 dark:text-red-400 bg-red-50 dark:bg-red-900/30 px-3 py-2 rounded-lg">
                {t('login.invalidCredentials')}
              </p>
            )}
            {shownError === 'locked' && (
              <p className="text-sm text-amber-700 dark:text-amber-400 bg-amber-50 dark:bg-amber-900/30 px-3 py-2 rounded-lg">
                {t('login.accountLocked')}
              </p>
            )}
            {shownError === 'server' && (
              <p className="text-sm text-slate-600 dark:text-slate-400 bg-slate-50 dark:bg-slate-700 px-3 py-2 rounded-lg">
                {t('login.serverError')}
              </p>
            )}

            <Button type="submit" loading={loading} className="w-full mt-2">
              {t('login.submit')}
            </Button>
          </form>

          <button onClick={() => navigate('/')} className="mt-6 text-sm text-indigo-600 dark:text-indigo-400 hover:underline w-full text-center">
            ← Back to portal
          </button>
        </div>
      </div>
    </div>
  )
}
