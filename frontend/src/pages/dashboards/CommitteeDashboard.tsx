import { useNavigate } from 'react-router-dom'
import { Badge } from '../../components/ui/Badge'
import { EmptyState } from '../../components/ui/EmptyState'
import { TopBar } from '../../components/layout/TopBar'

const MOCK_CASES = [
  { ref: 'SUN-2026-0001-ABC', category: 'Physical violence', status: 'UNDER_REVIEW', date: '2026-12-17', severity: 'HIGH' },
  { ref: 'SUN-2026-0002-DEF', category: 'Ragging',           status: 'RECEIVED',     date: '2026-12-16', severity: 'MEDIUM' },
  { ref: 'SUN-2026-0003-GHI', category: 'Threatening',       status: 'ESCALATED',    date: '2026-12-15', severity: 'CRITICAL' },
  { ref: 'SUN-2026-0004-JKL', category: 'Harassment',        status: 'RECEIVED',     date: '2026-12-14', severity: 'LOW' },
  { ref: 'SUN-2026-0005-MNO', category: 'Mental harassment', status: 'RESOLVED',     date: '2026-12-10', severity: 'MEDIUM' },
]

const statusVariant: Record<string, 'info'|'warning'|'danger'|'success'|'neutral'> = {
  RECEIVED: 'info', UNDER_REVIEW: 'warning', ESCALATED: 'danger', RESOLVED: 'success', CLOSED: 'neutral', INFO_REQUESTED: 'warning',
}

export default function CommitteeDashboard() {
  const navigate = useNavigate()
  return (
    <div className="min-h-screen bg-slate-100 dark:bg-slate-900 flex">
      <TopBar />
      {/* Sidebar */}
      <aside className="hidden lg:flex flex-col w-56 bg-white dark:bg-slate-800 border-r border-slate-200 dark:border-slate-700 p-4 gap-1">
        <p className="text-xs font-semibold text-slate-400 uppercase tracking-wide mb-3 px-2">Committee</p>
        {['Dashboard','My Cases','All Cases','Chamber','Audit Log'].map(item => (
          <button key={item} className="text-left px-3 py-2 rounded-lg text-sm text-slate-700 dark:text-slate-300 hover:bg-indigo-50 dark:hover:bg-slate-700 transition-colors">{item}</button>
        ))}
        <div className="mt-auto">
          <button onClick={() => navigate('/')} className="text-left px-3 py-2 rounded-lg text-sm text-red-500 hover:bg-red-50 dark:hover:bg-red-900/30 w-full transition-colors">Sign out</button>
        </div>
      </aside>

      <main className="flex-1 p-6 overflow-auto">
        <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100 mb-6">Committee Dashboard</h1>

        {/* Stat cards */}
        <div className="grid grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
          {[
            { label: 'New', value: 2, color: 'text-blue-600' },
            { label: 'Due Soon', value: 3, color: 'text-amber-600' },
            { label: 'Critical', value: 1, color: 'text-red-600' },
            { label: 'Assigned to Me', value: 2, color: 'text-indigo-600' },
          ].map(stat => (
            <div key={stat.label} className="bg-white dark:bg-slate-800 rounded-xl p-4 shadow-sm border border-slate-200 dark:border-slate-700">
              <p className="text-xs text-slate-500 dark:text-slate-400 mb-1">{stat.label}</p>
              <p className={`text-3xl font-bold ${stat.color}`}>{stat.value}</p>
            </div>
          ))}
        </div>

        {/* Case list */}
        <div className="bg-white dark:bg-slate-800 rounded-xl shadow-sm border border-slate-200 dark:border-slate-700 overflow-hidden">
          <div className="px-5 py-4 border-b border-slate-200 dark:border-slate-700">
            <h2 className="font-semibold text-slate-700 dark:text-slate-200">Recent Cases</h2>
          </div>
          {MOCK_CASES.length === 0 ? (
            <EmptyState icon="📭" title="No cases yet" description="Submitted complaints will appear here." />
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead className="bg-slate-50 dark:bg-slate-700 text-xs text-slate-500 dark:text-slate-400 uppercase tracking-wide">
                  <tr>
                    {['Reference','Category','Status','AI Suggestion','Date'].map(h => (
                      <th key={h} className="px-4 py-3 text-left font-medium">{h}</th>
                    ))}
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 dark:divide-slate-700">
                  {MOCK_CASES.map(c => (
                    <tr key={c.ref} className="hover:bg-slate-50 dark:hover:bg-slate-700/50 transition-colors">
                      <td className="px-4 py-3 font-mono text-xs text-indigo-600 dark:text-indigo-400">{c.ref}</td>
                      <td className="px-4 py-3 text-slate-700 dark:text-slate-300">{c.category}</td>
                      <td className="px-4 py-3"><Badge variant={statusVariant[c.status]}>{c.status.replace('_',' ')}</Badge></td>
                      <td className="px-4 py-3">
                        <span className="text-xs text-slate-400 italic">AI advice only: </span>
                        <Badge variant={c.severity === 'CRITICAL' ? 'danger' : c.severity === 'HIGH' ? 'warning' : c.severity === 'MEDIUM' ? 'info' : 'neutral'}>{c.severity}</Badge>
                      </td>
                      <td className="px-4 py-3 text-slate-500 dark:text-slate-400">{c.date}</td>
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
