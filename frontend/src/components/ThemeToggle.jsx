import { useEffect, useState } from 'react'

const STORAGE_KEY = 'aralytics-theme'
const THEME_EVENT = 'aralytics-theme-change'

function readIsDark() {
  if (typeof document === 'undefined') return false
  return document.documentElement.classList.contains('dark')
}

export default function ThemeToggle({ className = '' }) {
  const [isDark, setIsDark] = useState(readIsDark)

  useEffect(() => {
    const sync = () => setIsDark(readIsDark())
    const onStorage = (event) => {
      if (event.key !== STORAGE_KEY) return
      const nextDark = event.newValue === 'dark'
      document.documentElement.classList.toggle('dark', nextDark)
      setIsDark(nextDark)
    }
    window.addEventListener(THEME_EVENT, sync)
    window.addEventListener('storage', onStorage)
    return () => {
      window.removeEventListener(THEME_EVENT, sync)
      window.removeEventListener('storage', onStorage)
    }
  }, [])

  const toggleTheme = () => {
    const nextDark = !isDark
    document.documentElement.classList.toggle('dark', nextDark)
    try {
      localStorage.setItem(STORAGE_KEY, nextDark ? 'dark' : 'light')
    } catch {
      // Ignore storage errors in restricted browsing contexts.
    }
    setIsDark(nextDark)
    window.dispatchEvent(new Event(THEME_EVENT))
  }

  return (
    <button
      aria-label={isDark ? 'Switch to light mode' : 'Switch to dark mode'}
      aria-pressed={isDark}
      className={`min-w-[44px] min-h-[44px] rounded-xl bg-surface-container-low hover:bg-surface-container flex items-center justify-center text-on-surface-variant hover:text-on-surface transition-colors cursor-pointer shrink-0 ${className}`}
      onClick={toggleTheme}
      title={isDark ? 'Light mode' : 'Dark mode'}
      type="button"
    >
      <span aria-hidden="true" className="relative inline-flex w-5 h-5 items-center justify-center">
        <svg
          className={`absolute inset-0 transition-[opacity,transform,filter] duration-200 ease-[cubic-bezier(0.2,0,0,1)] ${
            isDark ? 'opacity-100 scale-100 blur-0' : 'opacity-0 scale-25 blur-[4px]'
          }`}
          fill="currentColor"
          height="20"
          viewBox="0 -960 960 960"
          width="20"
        >
          <path d="M480-360q50 0 85-35t35-85q0-50-35-85t-85-35q-50 0-85 35t-35 85q0 50 35 85t85 35Zm0 80q-83 0-141.5-58.5T280-480q0-83 58.5-141.5T480-680q83 0 141.5 58.5T680-480q0 83-58.5 141.5T480-280ZM200-440H40v-80h160v80Zm720 0H760v-80h160v80ZM440-760v-160h80v160h-80Zm0 720v-160h80v160h-80ZM256-650l-101-97 57-59 96 100-52 56Zm492 496-97-101 53-55 101 97-57 59Zm-98-550 97-101 59 57-100 96-56-52ZM154-212l101-97 55 53-97 101-59-57Z" />
        </svg>
        <svg
          className={`absolute inset-0 transition-[opacity,transform,filter] duration-200 ease-[cubic-bezier(0.2,0,0,1)] ${
            isDark ? 'opacity-0 scale-25 blur-[4px]' : 'opacity-100 scale-100 blur-0'
          }`}
          fill="currentColor"
          height="20"
          viewBox="0 -960 960 960"
          width="20"
        >
          <path d="M480-120q-150 0-255-105T120-480q0-150 105-255t255-105q14 0 27.5 1t26.5 3q-41 29-65.5 75.5T444-660q0 90 63 153t153 63q55 0 101-24.5t75-65.5q2 13 3 26.5t1 27.5q0 150-105 255T480-120Zm0-80q88 0 158-48.5T740-375q-20 5-40 8t-40 3q-123 0-209.5-86.5T364-660q0-20 3-40t8-40q-78 32-126.5 102T200-480q0 116 82 198t198 82Z" />
        </svg>
      </span>
    </button>
  )
}
