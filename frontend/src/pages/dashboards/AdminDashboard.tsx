import { useNavigate } from 'react-router-dom'
import { Badge } from '../../components/ui/Badge'
import { TopBar } from '../../components/layout/TopBar'

const MOCK_ACCOUNTS = [
  { username: 'arc.member1', role: 'COMMITTEE', display: 'Committee Member 1', active: true },
  { username: 'arc.member2', role: 'COMMITTEE', display: 'Committee Member 2', active: true },
  { username: 'hod.member1', role: 'HOD',       display: 'HOD Member 1',       active: true },
  { username: 'admin',       role: 'ADMIN',     display: 'Administrator',       active: true },
]

export default function AdminDashboard() {
  const navigate = useNavigate()
  return (
    <div className="min-h-screen bg-slate-100 dark:bg-slate-900 flex">
      <TopBar />
      <aside className="hidden lg:flex flex-col w-56 bg-white dark:bg-slate-800 border-r border-slate-200 dark:border-slate-700 p-4 gap-1">
        <p className="text-xs font-semibold text-slate-400 uppercase tracking-wide mb-3 px-2">Admin</p>
        {['Dashboard','Accounts','Alerts','Audit Log','Settings'].map(item => (
          <button key={item} className="text-left px-3 py-2 rounded-lg text-sm text-slate-700 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-700 transition-colors">{item}</button>
        ))}
        <div className="mt-auto">
          <button onClick={() => navigate('/')} className="text-left px-3 py-2 rounded-lg text-sm text-red-500 hover:bg-red-50 w-full transition-colors">Sign out</button>
        </div>
      </aside>

      <main className="flex-1 p-6 overflow-auto">
        <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100 mb-4">Admin Dashboard</h1>

        {/* Critical notice */}
        <div className="bg-red-50 dark:bg-red-900/30 border border-red-300 dark:border-red-700 rounded-xl p-4 mb-6">
          <p className="text-red-700 dark:text-red-300 font-semibold text-sm">🚫 Admin cannot view complaints or Chamber messages</p>
          <p className="text-red-600 dark:text-red-400 text-xs mt-1">This is enforced on the server. Any attempt returns 403 Forbidden.</p>
        </div>

        <div className="grid grid-cols-3 gap-4 mb-8">
          {[{ label: 'Total Accounts', value: 10 }, { label: 'Locked Accounts', value: 0 }, { label: 'Recent Alerts', value: 0 }].map(stat => (
            <div key={stat.label} className="bg-white dark:bg-slate-800 rounded-xl p-4 shadow-sm border border-slate-200 dark:border-slate-700">
              <p className="text-xs text-slate-500 dark:text-slate-400 mb-1">{stat.label}</p>
              <p className="text-3xl font-bold text-slate-700 dark:text-slate-200">{stat.value}</p>
            </div>
          ))}
        </div>

        <div className="bg-white dark:bg-slate-800 rounded-xl shadow-sm border border-slate-200 dark:border-slate-700 overflow-hidden">
          <div className="px-5 py-4 border-b border-slate-200 dark:border-slate-700 flex justify-between items-center">
            <h2 className="font-semibold text-slate-700 dark:text-slate-200">Staff Accounts</h2>
            <button className="text-xs bg-indigo-600 text-white px-3 py-1.5 rounded-lg hover:bg-indigo-700 transition-colors">+ New Account</button>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 dark:bg-slate-700 text-xs text-slate-500 uppercase tracking-wide">
                <tr>{['Username','Role','Display Name','Status','Actions'].map(h => <th key={h} className="px-4 py-3 text-left font-medium">{h}</th>)}</tr>
              </thead>
              <tbody className="divide-y divide-slate-100 dark:divide-slate-700">
                {MOCK_ACCOUNTS.map(a => (
                  <tr key={a.username} className="hover:bg-slate-50 dark:hover:bg-slate-700/50 transition-colors">
                    <td className="px-4 py-3 font-mono text-xs text-slate-700 dark:text-slate-300">{a.username}</td>
                    <td className="px-4 py-3"><Badge variant={a.role === 'ADMIN' ? 'danger' : a.role === 'HOD' ? 'warning' : 'info'}>{a.role}</Badge></td>
                    <td className="px-4 py-3 text-slate-700 dark:text-slate-300">{a.display}</td>
                    <td className="px-4 py-3"><Badge variant="success">Active</Badge></td>
                    <td className="px-4 py-3 text-xs text-indigo-600 dark:text-indigo-400 space-x-2">
                      <button className="hover:underline">Reset password</button>
                      <button className="hover:underline text-red-500">Deactivate</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </main>
    </div>
  )
}
