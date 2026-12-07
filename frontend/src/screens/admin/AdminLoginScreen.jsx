import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import BrandLogo from '../../components/BrandLogo'
import ThemeToggle from '../../components/ThemeToggle'
import Button from '../../components/ui/Button'
import Badge from '../../components/ui/Badge'
import Card from '../../components/ui/Card'
import { ApiError, saveSession } from '../../api/client'
import { DataError } from '../../components/DataState'

const ADMIN_EMAIL = 'admin@school.edu.ph'
const ADMIN_PASSWORD = 'admin123'
const IS_DEMO = import.meta.env.VITE_DEMO_MODE === 'true'

const INPUT_CLASS =
  'w-full bg-surface-container-low text-on-surface placeholder:text-outline/70 border border-outline-variant/50 pl-10 pr-4 py-2.5 rounded-xl font-body-lg text-[14.5px] transition-[background-color,border-color,box-shadow] focus:bg-surface-container-lowest focus:border-primary focus:outline-none focus:ring-2 focus:ring-primary/20'

export default function AdminLoginScreen() {
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [error, setError] = useState(null)

  function handleSubmit(event) {
    event.preventDefault()
    setError(null)

    if (email.trim().toLowerCase() !== ADMIN_EMAIL || password !== ADMIN_PASSWORD) {
      setError(new ApiError('Incorrect email or password. Check the admin credentials and try again.', { status: 400 }))
      return
    }

    // shortcut: credentials are mocked in the browser; replace with a real admin auth endpoint.
    saveSession({
      token: 'mock-admin-token',
      user: { fullName: 'Dr. Santos', role: 'ADMIN', email: ADMIN_EMAIL },
    })
    navigate('/admin/dashboard', { replace: true })
  }

  return (
    <div className="bg-surface font-body-md text-on-surface min-h-dvh flex flex-col justify-between antialiased selection:bg-primary-fixed selection:text-on-primary-fixed overflow-x-hidden">
      <header className="w-full bg-surface/90 backdrop-blur-xl border-b border-outline-variant/50 shrink-0">
        <div className="max-w-[1120px] mx-auto px-4 md:px-6 h-16 flex items-center justify-between">
          <BrandLogo to="/" />
          <div className="flex items-center gap-1.5 sm:gap-2 shrink-0">
            <ThemeToggle />
            <Link
              className="inline-flex items-center gap-1.5 min-h-[44px] px-2 font-label-lg text-[14px] font-medium text-on-surface-variant hover:text-primary transition-colors whitespace-nowrap"
              to="/login"
            >
              <span aria-hidden="true" className="material-symbols-outlined text-[18px]">school</span>
              <span className="hidden sm:inline">Student / Teacher sign in</span>
              <span className="sm:hidden">Sign in</span>
            </Link>
          </div>
        </div>
      </header>

      <main className="flex-1 min-h-0 w-full max-w-[1120px] mx-auto px-4 md:px-6 py-4 flex items-center justify-center">
        <Card variant="elevated" className="w-full max-w-[860px] overflow-hidden grid grid-cols-1 md:grid-cols-2">
          <div className="bg-primary text-on-primary p-6 sm:p-8 flex flex-col justify-between gap-space-xl">
            <div className="flex flex-col gap-space-md">
              <div className="w-11 h-11 rounded-xl bg-on-primary text-primary flex items-center justify-center shadow-sm">
                <span aria-hidden="true" className="material-symbols-outlined text-[24px]">admin_panel_settings</span>
              </div>
              <div>
                <p className="font-label-md text-label-md uppercase tracking-wide opacity-80">
                  School Administrator
                </p>
                <h1 className="font-display-lg text-[28px] sm:text-[32px] leading-tight font-extrabold tracking-tight mt-1">
                  Admin Portal
                </h1>
              </div>
              <p className="font-body-md text-[15px] leading-relaxed opacity-90">
                Manage institution codes, faculty activation PINs, and department-level access from one place.
              </p>
            </div>

            {IS_DEMO && (
              <div className="rounded-xl bg-on-primary/10 border border-on-primary/20 p-space-md">
                <p className="font-label-md text-label-md font-bold uppercase tracking-wide opacity-80">
                  Demo credentials
                </p>
                <p className="font-body-sm text-[13px] mt-1 break-all">{ADMIN_EMAIL} / {ADMIN_PASSWORD}</p>
              </div>
            )}
          </div>

          <form className="p-6 sm:p-8 flex flex-col gap-space-md" onSubmit={handleSubmit}>
            <div className="flex items-center justify-between gap-space-sm">
              <div>
                <h2 className="font-headline-sm text-headline-sm text-on-surface">Sign in</h2>
                <p className="font-body-sm text-body-sm text-on-surface-variant">
                  Use your school administrator account.
                </p>
              </div>
              <Badge tone="ai" dot={false}>Admin</Badge>
            </div>

            {error && <DataError error={error} />}

            <div className="flex flex-col gap-1">
              <label className="font-label-lg text-[14px] font-semibold text-on-surface" htmlFor="admin-email">
                Email Address
              </label>
              <div className="relative flex items-center">
                <span aria-hidden="true" className="material-symbols-outlined text-outline absolute left-3.5 pointer-events-none text-[20px]">
                  mail
                </span>
                <input
                  autoComplete="username"
                  className={INPUT_CLASS}
                  id="admin-email"
                  onChange={(event) => setEmail(event.target.value)}
                  placeholder="admin@school.edu.ph"
                  required
                  type="email"
                  value={email}
                />
              </div>
            </div>

            <div className="flex flex-col gap-1">
              <label className="font-label-lg text-[14px] font-semibold text-on-surface" htmlFor="admin-password">
                Password
              </label>
              <div className="relative flex items-center">
                <span aria-hidden="true" className="material-symbols-outlined text-outline absolute left-3.5 pointer-events-none text-[20px]">
                  lock
                </span>
                <input
                  autoComplete="current-password"
                  className={`${INPUT_CLASS} pr-12`}
                  id="admin-password"
                  onChange={(event) => setPassword(event.target.value)}
                  placeholder="Enter your admin password"
                  required
                  type={showPassword ? 'text' : 'password'}
                  value={password}
                />
                <button
                  aria-label="Toggle password visibility"
                  className="absolute right-1 text-outline hover:text-on-surface flex items-center justify-center min-w-[44px] min-h-[44px] rounded-lg transition-colors cursor-pointer"
                  onClick={() => setShowPassword((visible) => !visible)}
                  type="button"
                >
                  <span aria-hidden="true" className="relative inline-flex w-5 h-5 items-center justify-center">
                    <span className={`material-symbols-outlined text-[20px] absolute inset-0 flex items-center justify-center transition-[opacity,transform,filter] duration-200 ease-[cubic-bezier(0.2,0,0,1)] ${showPassword ? 'opacity-100 scale-100 blur-0' : 'opacity-0 scale-25 blur-[4px]'}`}>
                      visibility_off
                    </span>
                    <span className={`material-symbols-outlined text-[20px] absolute inset-0 flex items-center justify-center transition-[opacity,transform,filter] duration-200 ease-[cubic-bezier(0.2,0,0,1)] ${showPassword ? 'opacity-0 scale-25 blur-[4px]' : 'opacity-100 scale-100 blur-0'}`}>
                      visibility
                    </span>
                  </span>
                </button>
              </div>
            </div>

            <Button className="w-full mt-space-xs" type="submit" variant="primary">
              <span aria-hidden="true" className="material-symbols-outlined text-[20px]">login</span>
              <span>Sign In to Admin Portal</span>
            </Button>
          </form>
        </Card>
      </main>
    </div>
  )
}
