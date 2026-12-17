import { useNavigate } from 'react-router-dom'
import { Badge } from '../../components/ui/Badge'
import { EmptyState } from '../../components/ui/EmptyState'
import { TopBar } from '../../components/layout/TopBar'

const MOCK_ESCALATED = [
  { ref: 'SUN-2026-0003-GHI', category: 'Threatening', status: 'ESCALATED', date: '2026-12-15' },
  { ref: 'SUN-2026-0001-ABC', category: 'Physical violence', status: 'ESCALATED', date: '2026-12-17' },
]

export default function HodDashboard() {
  const navigate = useNavigate()
  return (
    <div className="min-h-screen bg-slate-100 dark:bg-slate-900 flex">
      <TopBar />
      <aside className="hidden lg:flex flex-col w-56 bg-white dark:bg-slate-800 border-r border-slate-200 dark:border-slate-700 p-4 gap-1">
        <p className="text-xs font-semibold text-slate-400 uppercase tracking-wide mb-3 px-2">HOD / Director</p>
        {['Dashboard','Escalated Cases','Statistics'].map(item => (
          <button key={item} className="text-left px-3 py-2 rounded-lg text-sm text-slate-700 dark:text-slate-300 hover:bg-purple-50 dark:hover:bg-slate-700 transition-colors">{item}</button>
        ))}
        <div className="mt-auto">
          <button onClick={() => navigate('/')} className="text-left px-3 py-2 rounded-lg text-sm text-red-500 hover:bg-red-50 w-full transition-colors">Sign out</button>
        </div>
      </aside>

      <main className="flex-1 p-6 overflow-auto">
        <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100 mb-6">HOD / Director Dashboard</h1>

        <div className="grid grid-cols-2 gap-4 mb-8">
          {[{ label: 'Escalated to You', value: 2, color: 'text-red-600' }, { label: 'Pending Response', value: 1, color: 'text-amber-600' }].map(stat => (
            <div key={stat.label} className="bg-white dark:bg-slate-800 rounded-xl p-4 shadow-sm border border-slate-200 dark:border-slate-700">
              <p className="text-xs text-slate-500 dark:text-slate-400 mb-1">{stat.label}</p>
              <p className={`text-3xl font-bold ${stat.color}`}>{stat.value}</p>
            </div>
          ))}
        </div>

        <div className="bg-amber-50 dark:bg-amber-900/30 border border-amber-200 dark:border-amber-700 rounded-xl p-4 mb-6 text-sm text-amber-800 dark:text-amber-300">
          ⚠️ You can only view cases that have been escalated or where the student has allowed HOD visibility.
        </div>

        <div className="bg-white dark:bg-slate-800 rounded-xl shadow-sm border border-slate-200 dark:border-slate-700 overflow-hidden">
          <div className="px-5 py-4 border-b border-slate-200 dark:border-slate-700">
            <h2 className="font-semibold text-slate-700 dark:text-slate-200">Escalated Cases</h2>
          </div>
          {MOCK_ESCALATED.length === 0 ? (
            <EmptyState icon="📭" title="No escalated cases" description="Cases escalated to you will appear here." />
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead className="bg-slate-50 dark:bg-slate-700 text-xs text-slate-500 uppercase tracking-wide">
                  <tr>{['Reference','Category','Status','Date'].map(h => <th key={h} className="px-4 py-3 text-left font-medium">{h}</th>)}</tr>
                </thead>
                <tbody className="divide-y divide-slate-100 dark:divide-slate-700">
                  {MOCK_ESCALATED.map(c => (
                    <tr key={c.ref} className="hover:bg-slate-50 dark:hover:bg-slate-700/50 transition-colors">
                      <td className="px-4 py-3 font-mono text-xs text-purple-600 dark:text-purple-400">{c.ref}</td>
                      <td className="px-4 py-3 text-slate-700 dark:text-slate-300">{c.category}</td>
                      <td className="px-4 py-3"><Badge variant="danger">{c.status}</Badge></td>
                      <td className="px-4 py-3 text-slate-500">{c.date}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </main>
    </div>
  )
}
