import { forwardRef, useState, useEffect, KeyboardEvent } from 'react'
import { Input } from './Input'

interface PasswordInputProps {
  label?: string
  error?: string
  helper?: string
  id?: string
  required?: boolean
  value?: string
  onChange?: (e: React.ChangeEvent<HTMLInputElement>) => void
  autoComplete?: string
}

export const PasswordInput = forwardRef<HTMLInputElement, PasswordInputProps>(
  ({ ...props }, ref) => {
    const [show, setShow] = useState(false)
    const [capsLock, setCapsLock] = useState(false)

    useEffect(() => {
      const handler = (e: globalThis.KeyboardEvent) => {
        setCapsLock(e.getModifierState('CapsLock'))
      }
      window.addEventListener('keydown', handler)
      window.addEventListener('keyup', handler)
      return () => {
        window.removeEventListener('keydown', handler)
        window.removeEventListener('keyup', handler)
      }
    }, [])

    return (
      <div className="relative">
        <Input
          ref={ref}
          type={show ? 'text' : 'password'}
          {...props}
        />
        <button
          type="button"
          onClick={() => setShow(s => !s)}
          className="absolute right-3 top-[2.1rem] text-slate-400 hover:text-slate-600 text-xs"
          aria-label={show ? 'Hide password' : 'Show password'}
        >
          {show ? '🙈' : '👁️'}
        </button>
        {capsLock && (
          <p className="text-xs text-amber-600 mt-1">⚠️ Caps Lock is on</p>
        )}
      </div>
    )
  }
)
PasswordInput.displayName = 'PasswordInput'
