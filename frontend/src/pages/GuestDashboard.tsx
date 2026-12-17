import { useNavigate } from 'react-router-dom'
import { useLanguage } from '../lib/i18n'
import { QuickExit } from '../components/ui/QuickExit'
import { TopBar } from '../components/layout/TopBar'

interface GuestCard {
  icon: string
  titleKey: string
  descKey: string
  route: string
  accent: string
}

const cards: GuestCard[] = [
  { icon: '📝', titleKey: 'guest.fileComplaint',   descKey: 'guest.fileComplaintDesc',   route: '/guest/complaint', accent: 'border-indigo-400 hover:border-indigo-600' },
  { icon: '👁️', titleKey: 'guest.reportWitness',   descKey: 'guest.reportWitnessDesc',   route: '/guest/witness',   accent: 'border-purple-400 hover:border-purple-600' },
  { icon: '🔍', titleKey: 'guest.trackCase',       descKey: 'guest.trackCaseDesc',       route: '/guest/track',     accent: 'border-blue-400 hover:border-blue-600' },
  { icon: '🔒', titleKey: 'guest.chamber',         descKey: 'guest.chamberDesc',         route: '/guest/chamber',   accent: 'border-slate-400 hover:border-slate-600' },
  { icon: '💙', titleKey: 'guest.support',         descKey: 'guest.supportDesc',         route: '/guest/support',   accent: 'border-green-400 hover:border-green-600' },
]

export default function GuestDashboard() {
  const navigate = useNavigate()
  const { t } = useLanguage()

  return (
    <div className="min-h-screen bg-slate-50 dark:bg-slate-900 px-4 py-8">
      <TopBar />
      <QuickExit />

      <div className="max-w-2xl mx-auto">
        <div className="text-center mb-8">
          <h1 className="text-3xl font-bold text-indigo-700 dark:text-indigo-400 mb-1">Sunwai</h1>
          <p className="text-slate-500 dark:text-slate-400 text-sm">Campus Anti-Ragging Platform, AITR</p>
        </div>

        {/* How to use link */}
        <div className="mb-6 text-center">
          <button
            onClick={() => navigate('/guest/how-to-use')}
            className="text-sm text-indigo-600 dark:text-indigo-400 hover:underline"
          >
            ❓ {t('nav.howToUse')}
          </button>
        </div>

        {/* 5 cards in exact order */}
        <div className="flex flex-col gap-3">
          {cards.map(card => (
            <button
              key={card.titleKey}
              onClick={() => navigate(card.route)}
              className={`flex items-center gap-4 p-4 rounded-xl border-2 bg-white dark:bg-slate-800
                shadow-sm hover:shadow-md transition-all duration-200
                focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:ring-offset-2
                text-left w-full ${card.accent}`}
            >
              <span className="text-3xl">{card.icon}</span>
              <div className="flex-1">
                <p className="font-semibold text-slate-800 dark:text-slate-100">{t(card.titleKey)}</p>
                <p className="text-sm text-slate-500 dark:text-slate-400 mt-0.5">{t(card.descKey)}</p>
              </div>
              <span className="text-slate-300 dark:text-slate-500">→</span>
            </button>
          ))}
        </div>

        <p className="text-center text-xs text-slate-400 dark:text-slate-500 mt-8">
          Your session is temporary. Use Quick Exit to leave safely at any time.
        </p>
      </div>
    </div>
  )
}
