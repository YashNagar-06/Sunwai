interface SkeletonProps {
  width?: string
  height?: string
  className?: string
}

export function Skeleton({ width = 'w-full', height = 'h-4', className = '' }: SkeletonProps) {
  return (
    <div className={`animate-pulse bg-slate-200 dark:bg-slate-700 rounded ${width} ${height} ${className}`} />
  )
}

export function SkeletonCard() {
  return (
    <div className="bg-white dark:bg-slate-800 rounded-xl p-6 shadow-md space-y-3">
      <Skeleton height="h-5" width="w-1/3" />
      <Skeleton height="h-4" />
      <Skeleton height="h-4" width="w-3/4" />
    </div>
  )
}
