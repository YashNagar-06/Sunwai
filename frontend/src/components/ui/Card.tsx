import { ReactNode } from 'react'

interface CardProps {
  children: ReactNode
  header?: ReactNode
  footer?: ReactNode
  className?: string
  onClick?: () => void
}

export function Card({ children, header, footer, className = '', onClick }: CardProps) {
  const interactive = !!onClick
  return (
    <div
      onClick={onClick}
      className={`bg-white dark:bg-slate-800 rounded-xl shadow-md border border-slate-200 dark:border-slate-700
        ${interactive ? 'cursor-pointer hover:shadow-lg hover:-translate-y-0.5 transition-all duration-200' : ''}
        ${className}`}
    >
      {header && (
        <div className="px-6 py-4 border-b border-slate-200 dark:border-slate-700">{header}</div>
      )}
      <div className="px-6 py-4">{children}</div>
      {footer && (
        <div className="px-6 py-4 border-t border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-900 rounded-b-xl">
          {footer}
        </div>
      )}
    </div>
  )
}
