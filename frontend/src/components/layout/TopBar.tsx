import { useLanguage } from '../../lib/i18n'
import { useTheme } from '../../lib/theme'

export function TopBar() {
  const { lang, toggleLang, t } = useLanguage()
  const { theme, toggleTheme } = useTheme()

  return (
    <div className="fixed top-3 right-3 z-40 flex items-center gap-2">
      <button
        onClick={toggleLang}
        className="px-3 py-1.5 text-xs font-medium rounded-lg bg-white dark:bg-slate-700
          border border-slate-200 dark:border-slate-600 text-slate-700 dark:text-slate-200
          hover:bg-slate-50 dark:hover:bg-slate-600 transition-colors shadow-sm"
        aria-label="Toggle language"
      >
        {lang === 'en' ? 'हिंदी' : 'English'}
      </button>
      <button
        onClick={toggleTheme}
        className="px-3 py-1.5 text-xs font-medium rounded-lg bg-white dark:bg-slate-700
          border border-slate-200 dark:border-slate-600 text-slate-700 dark:text-slate-200
          hover:bg-slate-50 dark:hover:bg-slate-600 transition-colors shadow-sm"
        aria-label="Toggle theme"
      >
        {theme === 'light' ? '🌙' : '☀️'}
      </button>
    </div>
  )
}
