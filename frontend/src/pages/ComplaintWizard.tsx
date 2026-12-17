import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Button } from '../components/ui/Button'
import { Input } from '../components/ui/Input'
import { Stepper } from '../components/ui/Stepper'
import { QuickExit } from '../components/ui/QuickExit'
import { useLanguage } from '../lib/i18n'

const CATEGORIES = ['Ragging','Physical violence','Harassment','Mental harassment','Threatening','Other safety concerns']

const steps = [
  { label: 'Category & Location' },
  { label: 'Incident Details' },
  { label: 'Evidence' },
  { label: 'Scholar ID' },
  { label: 'Consent & Submit' },
]

interface WizardData {
  category: string; location: string; incidentAt: string
  description: string; accused: string
  files: File[]
  scholarId: string
  hodVisible: boolean; consent: boolean; pin: string
}

const initial: WizardData = {
  category: '', location: '', incidentAt: '',
  description: '', accused: '',
  files: [],
  scholarId: '',
  hodVisible: false, consent: false, pin: '',
}

export default function ComplaintWizard() {
  const navigate = useNavigate()
  const { t } = useLanguage()
  const [step, setStep] = useState(0)
  const [data, setData] = useState<WizardData>(initial)
  const [errors, setErrors] = useState<Partial<WizardData & { general: string }>>({})
  const [holdProgress, setHoldProgress] = useState(0)
  const [holding, setHolding] = useState(false)

  const update = (field: keyof WizardData, value: unknown) =>
    setData(d => ({ ...d, [field]: value }))

  const validateStep = (): boolean => {
    const e: typeof errors = {}
    if (step === 0) {
      if (!data.category) e.category = 'Please select a category'
      if (!data.location.trim()) e.location = 'Location is required'
    }
    if (step === 1) {
      if (data.description.length < 50) e.description = 'Please describe the incident in at least 50 characters'
    }
    if (step === 3) {
      if (data.scholarId && !/^aitr/i.test(data.scholarId))
        e.scholarId = 'Scholar ID must start with AITR'
    }
    if (step === 4) {
      if (!data.consent) e.general = 'You must give consent to submit'
      if (data.pin.length < 6) e.pin = 'PIN must be at least 6 digits'
    }
    setErrors(e)
    return Object.keys(e).length === 0
  }

  const next = () => { if (validateStep()) setStep(s => s + 1) }
  const back = () => { setStep(s => s - 1); setErrors({}) }

  // Hold-to-submit
  let holdInterval: ReturnType<typeof setInterval>
  const startHold = () => {
    setHolding(true)
    holdInterval = setInterval(() => {
      setHoldProgress(p => {
        if (p >= 100) { clearInterval(holdInterval); handleSubmit(); return 100 }
        return p + 5
      })
    }, 100)
  }
  const stopHold = () => {
    clearInterval(holdInterval)
    setHolding(false)
    setHoldProgress(0)
  }

  const handleSubmit = () => {
    if (!validateStep()) return
    // Mock — navigate to receipt page
    navigate('/guest/receipt', { state: {
      referenceNo: 'SUN-2026-0001-ABC',
      statusCode: 'mock-status-code-shown-once',
      pin: data.pin || '123456',
    }})
  }

  return (
    <div className="min-h-screen bg-slate-50 dark:bg-slate-900 px-4 py-8">
      <QuickExit />
      <div className="max-w-2xl mx-auto">
        <div className="mb-6">
          <button onClick={() => navigate('/guest')} className="text-sm text-indigo-600 dark:text-indigo-400 hover:underline">← Back</button>
          <h1 className="text-2xl font-bold text-slate-800 dark:text-slate-100 mt-2">File a Complaint</h1>
          <p className="text-xs text-amber-700 dark:text-amber-400 mt-1 bg-amber-50 dark:bg-amber-900/30 px-3 py-1.5 rounded-lg">
            ⚠️ {t('wizard.draftWarning')}
          </p>
        </div>

        <div className="mb-8"><Stepper steps={steps} currentStep={step} /></div>

        <div className="bg-white dark:bg-slate-800 rounded-xl shadow-md p-6">
          {/* Step 0 */}
          {step === 0 && (
            <div className="space-y-4">
              <h2 className="font-semibold text-slate-700 dark:text-slate-200">Category & Location</h2>
              <div>
                <label className="text-sm font-medium text-slate-700 dark:text-slate-300 block mb-1">Category *</label>
                <select value={data.category} onChange={e => update('category', e.target.value)}
                  className="w-full px-3 py-2 rounded-lg border border-slate-300 dark:border-slate-600 bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 text-sm focus:ring-2 focus:ring-indigo-500 focus:outline-none">
                  <option value="">Select category…</option>
                  {CATEGORIES.map(c => <option key={c} value={c}>{c}</option>)}
                </select>
                {errors.category && <p className="text-xs text-red-600 mt-1">{errors.category}</p>}
              </div>
              <Input label="Location" required value={data.location} onChange={e => update('location', e.target.value)} error={errors.location} helper="Building, hostel, or area where it happened" />
              <Input label="Date and time (optional)" type="datetime-local" value={data.incidentAt} onChange={e => update('incidentAt', e.target.value)} />
            </div>
          )}

          {/* Step 1 */}
          {step === 1 && (
            <div className="space-y-4">
              <h2 className="font-semibold text-slate-700 dark:text-slate-200">Incident Details</h2>
              <div>
                <label className="text-sm font-medium text-slate-700 dark:text-slate-300 block mb-1">What happened? * <span className="text-xs text-slate-400">({data.description.length}/50 min)</span></label>
                <textarea value={data.description} onChange={e => update('description', e.target.value)} rows={5}
                  className="w-full px-3 py-2 rounded-lg border border-slate-300 dark:border-slate-600 bg-white dark:bg-slate-800 text-slate-900 dark:text-slate-100 text-sm focus:ring-2 focus:ring-indigo-500 focus:outline-none resize-none"
                  placeholder="Describe what happened in detail…" />
                {errors.description && <p className="text-xs text-red-600 mt-1">{errors.description}</p>}
              </div>
              <Input label="Person(s) involved (optional)" value={data.accused} onChange={e => update('accused', e.target.value)} helper="Name, roll number, or description if known" />
            </div>
          )}

          {/* Step 2 */}
          {step === 2 && (
            <div className="space-y-4">
              <h2 className="font-semibold text-slate-700 dark:text-slate-200">Evidence (optional)</h2>
              <p className="text-xs text-slate-500 dark:text-slate-400">Allowed: jpg, png, webp, mp4, mov. Max 5 files. Images max 10MB, videos max 100MB.</p>
              <p className="text-xs text-amber-700 dark:text-amber-400 bg-amber-50 dark:bg-amber-900/30 px-3 py-2 rounded-lg">
                Note: Automated media checks can be inaccurate. A human reviewer will examine all evidence.
              </p>
              <label className="flex flex-col items-center justify-center border-2 border-dashed border-slate-300 dark:border-slate-600 rounded-xl p-8 cursor-pointer hover:border-indigo-400 transition-colors">
                <span className="text-3xl mb-2">📎</span>
                <span className="text-sm text-slate-600 dark:text-slate-400">Click to upload files</span>
                <input type="file" multiple accept=".jpg,.jpeg,.png,.webp,.mp4,.mov" className="sr-only"
                  onChange={e => update('files', Array.from(e.target.files ?? []))} />
              </label>
              {data.files.length > 0 && (
                <ul className="text-sm text-slate-600 dark:text-slate-400 space-y-1">
                  {data.files.map((f, i) => <li key={i} className="flex items-center gap-2"><span>📄</span>{f.name}</li>)}
                </ul>
              )}
            </div>
          )}

          {/* Step 3 */}
          {step === 3 && (
            <div className="space-y-4">
              <h2 className="font-semibold text-slate-700 dark:text-slate-200">Scholar ID Vault</h2>
              <div className="bg-indigo-50 dark:bg-indigo-900/30 border border-indigo-200 dark:border-indigo-700 rounded-lg px-4 py-3">
                <p className="text-sm text-indigo-800 dark:text-indigo-300 font-medium mb-1">🔒 Who can see this?</p>
                <p className="text-xs text-indigo-700 dark:text-indigo-400">Only Anti-Ragging Committee members. HOD and Admin cannot access your Scholar ID.</p>
              </div>
              <Input label="Scholar ID (optional)" value={data.scholarId} onChange={e => update('scholarId', e.target.value)}
                error={errors.scholarId} helper="Must start with AITR. This checks format only — not that the ID exists." placeholder="AITR00000" />
            </div>
          )}

          {/* Step 4 */}
          {step === 4 && (
            <div className="space-y-4">
              <h2 className="font-semibold text-slate-700 dark:text-slate-200">Visibility & Consent</h2>
              <label className="flex items-start gap-3 cursor-pointer">
                <input type="checkbox" checked={data.hodVisible} onChange={e => update('hodVisible', e.target.checked)} className="mt-0.5" />
                <div>
                  <p className="text-sm font-medium text-slate-700 dark:text-slate-300">Allow HOD to read this complaint</p>
                  <p className="text-xs text-slate-500 dark:text-slate-400">Default: off. Your complaint goes only to the Committee unless you enable this.</p>
                </div>
              </label>
              <Input label="Create a PIN (6+ digits)" type="password" required value={data.pin}
                onChange={e => update('pin', e.target.value)} error={errors.pin}
                helper="You will need this to access the Secret Chamber. Write it down — it cannot be recovered." />
              <label className="flex items-start gap-3 cursor-pointer">
                <input type="checkbox" checked={data.consent} onChange={e => update('consent', e.target.checked)} className="mt-0.5" />
                <p className="text-sm text-slate-700 dark:text-slate-300">
                  I consent to this complaint being reviewed by the Anti-Ragging Committee of AITR. I understand it is confidential, not anonymous.
                </p>
              </label>
              {errors.general && <p className="text-sm text-red-600 dark:text-red-400">{errors.general}</p>}

              {data.consent && (
                <div className="mt-4">
                  <p className="text-xs text-slate-500 dark:text-slate-400 mb-2 text-center">Hold the button to submit</p>
                  <div className="relative">
                    <button
                      onMouseDown={startHold} onMouseUp={stopHold} onMouseLeave={stopHold}
                      onTouchStart={startHold} onTouchEnd={stopHold}
                      className="w-full py-3 rounded-xl bg-indigo-600 text-white font-semibold text-sm relative overflow-hidden focus:outline-none focus:ring-2 focus:ring-indigo-500"
                    >
                      <div className="absolute inset-0 bg-indigo-400 transition-all" style={{ width: `${holdProgress}%` }} />
                      <span className="relative z-10">{holding ? `Submitting… ${holdProgress}%` : '🔒 Hold to Submit'}</span>
                    </button>
                  </div>
                </div>
              )}
            </div>
          )}

          {/* Nav buttons */}
          <div className="flex justify-between mt-8">
            <Button variant="ghost" onClick={step === 0 ? () => navigate('/guest') : back}>{t('common.back')}</Button>
            {step < 4 && <Button onClick={next}>{t('common.next')}</Button>}
          </div>
        </div>
      </div>
    </div>
  )
}
