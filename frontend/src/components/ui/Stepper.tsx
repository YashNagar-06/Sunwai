interface Step {
  label: string
  description?: string
}

interface StepperProps {
  steps: Step[]
  currentStep: number
}

export function Stepper({ steps, currentStep }: StepperProps) {
  return (
    <nav aria-label="Progress" className="w-full">
      <ol className="flex items-center w-full">
        {steps.map((step, index) => {
          const status = index < currentStep ? 'complete' : index === currentStep ? 'current' : 'upcoming'
          return (
            <li key={step.label} className={`flex items-center ${index < steps.length - 1 ? 'flex-1' : ''}`}>
              <div className="flex flex-col items-center">
                <div className={`w-8 h-8 rounded-full flex items-center justify-center text-sm font-semibold border-2
                  ${status === 'complete' ? 'bg-indigo-600 border-indigo-600 text-white' : ''}
                  ${status === 'current' ? 'border-indigo-600 text-indigo-600 bg-white dark:bg-slate-800' : ''}
                  ${status === 'upcoming' ? 'border-slate-300 text-slate-400 bg-white dark:bg-slate-800' : ''}
                `}>
                  {status === 'complete' ? '✓' : index + 1}
                </div>
                <span className={`mt-1 text-xs text-center hidden sm:block
                  ${status === 'current' ? 'text-indigo-600 font-medium' : 'text-slate-500'}`}>
                  {step.label}
                </span>
              </div>
              {index < steps.length - 1 && (
                <div className={`flex-1 h-0.5 mx-2 mb-5
                  ${index < currentStep ? 'bg-indigo-600' : 'bg-slate-200 dark:bg-slate-700'}`} />
              )}
            </li>
          )
        })}
      </ol>
    </nav>
  )
}
