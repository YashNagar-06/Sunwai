import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Button } from '../components/ui/Button'
import { Input } from '../components/ui/Input'
import { QuickExit } from '../components/ui/QuickExit'
import { TopBar } from '../components/layout/TopBar'

interface Message { sender: 'REPORTER' | 'STAFF'; body: string; time: string }

const MOCK_MESSAGES: Message[] = [
  { sender: 'STAFF', body: 'We have received your complaint and are reviewing it. We may contact you for more details.', time: '10:30 AM' },
]

export default function SecretChamber() {
  const navigate = useNavigate()
  const [refNo, setRefNo] = useState('')
  const [statusCode, setStatusCode] = useState('')
  const [pin, setPin] = useState('')
  const [entered, setEntered] = useState(false)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [messages, setMessages] = useState<Message[]>(MOCK_MESSAGES)
  const [newMsg, setNewMsg] = useState('')

  const handleEnter = async (e: React.FormEvent) => {
    e.preventDefault()
    setLoading(true); setError('')
    await new Promise(r => setTimeout(r, 700))
    if (refNo === 'SUN-2026-0001-ABC' && pin.length >= 6) {
      setEntered(true)
    } else {
      setError('Invalid codes. Please check your reference number and PIN.')
    }
    setLoading(false)
  }

  const sendMessage = () => {
    if (!newMsg.trim()) return
    setMessages(m => [...m, { sender: 'REPORTER', body: newMsg.trim(), time: new Date().toLocaleTimeString() }])
    setNewMsg('')
  }

  return (
    <div className="min-h-screen bg-slate-50 dark:bg-slate-900 px-4 py-8">
      <TopBar />
      <QuickExit />
      <div className="max-w-2xl mx-auto">
        <button onClick={() => navigate('/guest')} className="text-sm text-indigo-600 dark:text-indigo-400 hover:underline mb-4 block">← Back</button>
        <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100 mb-2">🔒 Secret Chamber</h1>
        <p className="text-sm text-slate-500 dark:text-slate-400 mb-6">Private communication with the Anti-Ragging Committee.</p>

        {!entered ? (
          <div className="bg-white dark:bg-slate-800 rounded-xl shadow-md p-6">
            <div className="bg-slate-50 dark:bg-slate-700 rounded-lg p-3 mb-5 text-xs text-slate-600 dark:text-slate-400">
              🔑 Enter your reference number, Status Code, and PIN to access the chamber.
              <br />⚠️ Never share these codes with anyone.
            </div>
            <form onSubmit={handleEnter} className="space-y-4">
              <Input label="Reference Number" required value={refNo} onChange={e => setRefNo(e.target.value)} placeholder="SUN-2026-0001-ABC" />
              <Input label="Status Code" required type="password" value={statusCode} onChange={e => setStatusCode(e.target.value)} />
              <Input label="PIN" required type="password" value={pin} onChange={e => setPin(e.target.value)} helper="6+ digit PIN from your receipt" />
              {error && <p className="text-sm text-red-600 dark:text-red-400 bg-red-50 dark:bg-red-900/30 px-3 py-2 rounded-lg">{error}</p>}
              <Button type="submit" loading={loading} className="w-full">Enter Chamber</Button>
            </form>
          </div>
        ) : (
          <div className="bg-white dark:bg-slate-800 rounded-xl shadow-md overflow-hidden">
            <div className="bg-indigo-600 px-5 py-3">
              <p className="text-white text-sm font-medium">🔒 This conversation is visible to the Anti-Ragging Committee only</p>
            </div>
            <div className="p-4 h-80 overflow-y-auto space-y-3 bg-slate-50 dark:bg-slate-900">
              {messages.map((m, i) => (
                <div key={i} className={`flex ${m.sender === 'REPORTER' ? 'justify-end' : 'justify-start'}`}>
                  <div className={`max-w-xs px-3 py-2 rounded-xl text-sm ${
                    m.sender === 'REPORTER'
                      ? 'bg-indigo-600 text-white'
                      : 'bg-white dark:bg-slate-800 text-slate-800 dark:text-slate-200 border border-slate-200 dark:border-slate-700'}`}>
                    <p>{m.body}</p>
                    <p className={`text-xs mt-1 ${m.sender === 'REPORTER' ? 'text-indigo-200' : 'text-slate-400'}`}>{m.time}</p>
                  </div>
                </div>
              ))}
            </div>
            <div className="p-4 border-t border-slate-200 dark:border-slate-700 flex gap-2">
              <input value={newMsg} onChange={e => setNewMsg(e.target.value)}
                onKeyDown={e => e.key === 'Enter' && sendMessage()}
                placeholder="Type a message…"
                className="flex-1 px-3 py-2 rounded-lg border border-slate-300 dark:border-slate-600 bg-white dark:bg-slate-800 text-sm text-slate-900 dark:text-slate-100 focus:outline-none focus:ring-2 focus:ring-indigo-500" />
              <Button onClick={sendMessage} size="sm">Send</Button>
            </div>
          </div>
        )}
      </div>
    </div>
  )
}
