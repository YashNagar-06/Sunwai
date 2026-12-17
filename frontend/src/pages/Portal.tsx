import { useNavigate } from 'react-router-dom'
import { useLanguage } from '../lib/i18n'
import { useTheme } from '../lib/theme'
import { TopBar } from '../components/layout/TopBar'

interface RoleCard {
  key: string
  icon: string
  titleKey: string
  descKey: string
  route: string
  accent: string
  border: string
}

const roles: RoleCard[] = [
  { key: 'committee', icon: '🛡️', titleKey: 'portal.committee', descKey: 'portal.committeeDesc', route: '/login/committee', accent: 'bg-indigo-600 hover:bg-indigo-700', border: 'border-indigo-200 dark:border-indigo-800' },
  { key: 'hod',       icon: '🎓', titleKey: 'portal.hod',       descKey: 'portal.hodDesc',       route: '/login/hod',       accent: 'bg-purple-600 hover:bg-purple-700', border: 'border-purple-200 dark:border-purple-800' },
  { key: 'admin',     icon: '⚙️', titleKey: 'portal.admin',     descKey: 'portal.adminDesc',     route: '/login/admin',     accent: 'bg-slate-600 hover:bg-slate-700',   border: 'border-slate-200 dark:border-slate-700' },
  { key: 'guest',     icon: '📋', titleKey: 'portal.guest',     descKey: 'portal.guestDesc',     route: '/guest',           accent: 'bg-amber-500 hover:bg-amber-600',   border: 'border-amber-200 dark:border-amber-800' },
]

export default function Portal() {
  const navigate = useNavigate()
  const { t } = useLanguage()
  const { theme } = useTheme()

  return (
    <div className={`min-h-screen flex flex-col items-center justify-center px-4 py-16 relative overflow-hidden
      ${theme === 'dark' ? 'bg-slate-900' : 'bg-gradient-to-br from-indigo-50 via-white to-amber-50'}`}>
      {/* Subtle background shape */}
      <div className="absolute inset-0 overflow-hidden pointer-events-none" aria-hidden>
        <div className="absolute -top-40 -right-40 w-96 h-96 bg-indigo-100 dark:bg-indigo-900/20 rounded-full blur-3xl opacity-50" />
        <div className="absolute -bottom-40 -left-40 w-96 h-96 bg-amber-100 dark:bg-amber-900/20 rounded-full blur-3xl opacity-50" />
      </div>

      <TopBar />

      <div className="relative z-10 max-w-4xl w-full">
        {/* Header */}
        <div className="text-center mb-10 animate-fade-in">
          <h1 className="text-5xl font-bold text-indigo-700 dark:text-indigo-400 mb-2">{t('portal.title')}</h1>
          <p className="text-slate-600 dark:text-slate-400 text-lg mb-4">{t('portal.subtitle')}</p>
          <div className="inline-block bg-amber-50 dark:bg-amber-900/30 border border-amber-200 dark:border-amber-700 rounded-lg px-4 py-2 max-w-lg">
            <p className="text-sm text-amber-800 dark:text-amber-300">
              ⚠️ {t('portal.confidentialNote')}
            </p>
          </div>
        </div>

        {/* Role cards */}
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 animate-fade-in">
          {roles.map(role => (
            <button
              key={role.key}
              onClick={() => navigate(role.route)}
              className={`group flex items-center gap-4 p-5 rounded-xl border-2 ${role.border}
                bg-white dark:bg-slate-800 shadow-md
                hover:shadow-xl hover:-translate-y-1
                transition-all duration-200
                focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:ring-offset-2
                text-left w-full`}
            >
              <div className={`w-12 h-12 rounded-full flex items-center justify-center text-2xl text-white shrink-0 ${role.accent} transition-colors`}>
                {role.icon}
              </div>
              <div>
                <p className="font-semibold text-slate-800 dark:text-slate-100 text-base">{t(role.titleKey)}</p>
                <p className="text-sm text-slate-500 dark:text-slate-400 mt-0.5">{t(role.descKey)}</p>
              </div>
              <span className="ml-auto text-slate-300 group-hover:text-indigo-500 transition-colors">→</span>
            </button>
          ))}
        </div>
      </div>
    </div>
  )
}
