const BASE_URL = import.meta.env.VITE_API_BASE_URL ?? ''

export async function fetchHealth(): Promise<{ status: string }> {
  const res = await fetch(`${BASE_URL}/api/health`)
  if (!res.ok) {
    throw new Error(`Server responded with ${res.status}`)
  }
  return res.json() as Promise<{ status: string }>
}
