export function QuickExit() {
  const handleExit = () => {
    // Clear all local state
    sessionStorage.clear()
    localStorage.removeItem('sunwai-draft')
    // Replace history so Back button doesn't return to Sunwai
    window.location.replace('https://www.google.com')
  }

  return (
    <button
      onClick={handleExit}
      className="fixed bottom-4 left-4 z-50 bg-red-600 hover:bg-red-700 text-white text-xs font-semibold
        px-3 py-2 rounded-lg shadow-lg transition-colors duration-150
        focus:outline-none focus:ring-2 focus:ring-red-500 focus:ring-offset-2"
      aria-label="Quick Exit — leave this site immediately"
    >
      🚪 Quick Exit
    </button>
  )
}
