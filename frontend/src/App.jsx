import { BrowserRouter, Routes, Route, Navigate, useLocation } from 'react-router-dom'
import { Suspense, lazy, useState } from 'react'
import { getSession } from './api/client'
import Sidebar from './components/layout/Sidebar'
import TopBar from './components/layout/TopBar'
import StudentShell from './components/layout/StudentShell'
// Public & auth
import LandingPage from './screens/public/LandingPage'
const LoginScreen = lazy(() => import('./screens/public/LoginScreen'))
const AccountActivationScreen = lazy(() => import('./screens/public/AccountActivationScreen'))
const ForgotPasswordScreen = lazy(() => import('./screens/public/ForgotPasswordScreen'))
const ResetPasswordScreen = lazy(() => import('./screens/public/ResetPasswordScreen'))
// Student view (/student/*)
const StudentDashboard = lazy(() => import('./screens/student/StudentDashboard'))
const StudentMyActivities = lazy(() => import('./screens/student/StudentMyActivities'))
const StudentLiveQuiz = lazy(() => import('./screens/student/StudentLiveQuiz'))
const StudentDiagnosticReport = lazy(() => import('./screens/student/StudentDiagnosticReport'))
const StudentProgressHistory = lazy(() => import('./screens/student/StudentProgressHistory'))
// Teacher view (/teacher/*) — wrapped in the Sidebar + TopBar shell
const TeacherDashboard = lazy(() => import('./screens/teacher/TeacherDashboard'))
const StudentsMasteryRoster = lazy(() => import('./screens/teacher/StudentsMasteryRoster'))
const ActivitiesQuizManagement = lazy(() => import('./screens/teacher/ActivitiesQuizManagement'))
const ClassReportsLearningAnalytics = lazy(() => import('./screens/teacher/ClassReportsLearningAnalytics'))
const TeacherClassroomSettings = lazy(() => import('./screens/teacher/TeacherClassroomSettings'))
// Admin demo (/admin/*, dev only)
const AdminDashboard = lazy(() => import('./screens/admin/AdminDashboard'))
const AdminLoginScreen = lazy(() => import('./screens/admin/AdminLoginScreen'))
// Shared
const ForbiddenScreen = lazy(() => import('./screens/shared/ForbiddenScreen'))
const ProfileScreen = lazy(() => import('./screens/shared/ProfileScreen'))
import Button from './components/ui/Button'
import Card from './components/ui/Card'

const IS_DEMO = import.meta.env.VITE_DEMO_MODE === 'true'

function RequireAuth({ role, children }) {
  const location = useLocation()
  const session = getSession()

  if (!session?.token) {
    return <Navigate replace state={{ from: location.pathname }} to="/login" />
  }

  const userRole = session.user?.role
  if (role && userRole && userRole !== role) {
    return (
      <Navigate
        replace
        state={{ from: location.pathname, requiredRole: role, currentRole: userRole }}
        to="/forbidden"
      />
    )
  }

  return children
}

/** Inline notice for admin routes: no redirects, never touches the user's session. */
function AdminNotice({ message, backPath }) {
  return (
    <div className="bg-surface font-body-md text-on-surface min-h-dvh flex items-center justify-center p-4">
      <Card variant="elevated" className="max-w-md p-6 text-center flex flex-col items-center gap-3">
        <span aria-hidden="true" className="material-symbols-outlined text-error text-[32px]">admin_panel_settings</span>
        <h1 className="font-headline-sm text-headline-sm font-bold text-on-surface">Admin Panel</h1>
        <p className="font-body-sm text-body-sm text-on-surface-variant">{message}</p>
        {backPath && <Button to={backPath} variant="secondary">Back to my dashboard</Button>}
      </Card>
    </div>
  )
}

/** Admin demo guard: checks demo mode + mock token; never wipes or redirects a standard session. */
function RequireAdmin({ children }) {
  const session = getSession()
  const role = session?.user?.role

  if (!IS_DEMO) {
    return <AdminNotice message="You must be in Demo Mode to view the Admin panel." />
  }
  if (!session?.token || (role !== 'ADMIN' || session.token !== 'mock-admin-token')) {
    if (role === 'STUDENT' || role === 'TEACHER') {
      return (
        <AdminNotice
          backPath={role === 'TEACHER' ? '/teacher/dashboard' : '/student/dashboard'}
          message={`You are currently logged in as a ${role === 'TEACHER' ? 'Teacher' : 'Student'}. Log out to view the Admin panel.`}
        />
      )
    }
    return <Suspense fallback={null}><AdminLoginScreen /></Suspense>
  }

  return children
}

function AppShell({ children }) {
  const [navOpen, setNavOpen] = useState(false)
  const { pathname } = useLocation()
  const session = getSession()
  const role = session?.token ? session?.user?.role : null
  const inAdminApp = IS_DEMO && role === 'ADMIN' && pathname.startsWith('/admin/')
  const inTeacherApp =
    role === 'TEACHER' && (pathname.startsWith('/teacher/') || pathname === '/profile')
  const inStudentApp =
    role === 'STUDENT' && (pathname.startsWith('/student/') || pathname === '/profile')

  if (inStudentApp) {
    return <StudentShell>{children}</StudentShell>
  }

  if (!inTeacherApp && !inAdminApp) return children

  return (
    <>
      <Sidebar open={navOpen} onClose={() => setNavOpen(false)} role={role} />
      {navOpen && (
        <div
          className="fixed inset-0 bg-inverse-surface/40 backdrop-blur-xs z-40 lg:hidden transition-opacity duration-300"
          onClick={() => setNavOpen(false)}
        ></div>
      )}
      <div className="lg:pl-[250px]">
        <TopBar onMenu={() => setNavOpen(true)} role={role} />
        <main className="relative pt-[72px] bg-surface min-h-screen">{children}</main>
      </div>
    </>
  )
}

export default function App() {
  return (
    <BrowserRouter>
      <AppShell>
        <Suspense fallback={<div className="min-h-screen bg-surface" />}>
          <Routes>
          {/* Public & auth (own header/footer) */}
          <Route element={<LandingPage />} index path="/" />
          <Route element={<LoginScreen />} path="/login" />
          <Route element={<AccountActivationScreen />} path="/register" />
          <Route element={<ForgotPasswordScreen />} path="/forgot-password" />
          <Route element={<ResetPasswordScreen />} path="/reset-password" />
          <Route element={<Navigate replace to="/register" />} path="/activate" />

          {/* Student view */}
          <Route element={<RequireAuth role="STUDENT"><StudentDashboard /></RequireAuth>} path="/student/dashboard" />
          <Route element={<RequireAuth role="STUDENT"><StudentMyActivities /></RequireAuth>} path="/student/activities" />
          <Route element={<RequireAuth role="STUDENT"><StudentLiveQuiz /></RequireAuth>} path="/student/quiz" />
          <Route element={<RequireAuth role="STUDENT"><StudentDiagnosticReport /></RequireAuth>} path="/student/feedback" />
          <Route element={<RequireAuth role="STUDENT"><StudentProgressHistory /></RequireAuth>} path="/student/progress" />
          <Route element={<Navigate replace to="/student/feedback" />} path="/student/diagnostic-report" />
          <Route element={<Navigate replace to="/student/dashboard" />} path="/student" />
          <Route element={<Navigate replace to="/student/dashboard" />} path="/home" />

          {/* Teacher view (Sidebar + TopBar shell) */}
          <Route element={<RequireAuth role="TEACHER"><TeacherDashboard /></RequireAuth>} path="/teacher/dashboard" />
          <Route element={<RequireAuth role="TEACHER"><StudentsMasteryRoster /></RequireAuth>} path="/teacher/students" />
          <Route element={<RequireAuth role="TEACHER"><ActivitiesQuizManagement /></RequireAuth>} path="/teacher/activities" />
          <Route element={<RequireAuth role="TEACHER"><ClassReportsLearningAnalytics /></RequireAuth>} path="/teacher/reports" />
          <Route element={<RequireAuth role="TEACHER"><TeacherClassroomSettings /></RequireAuth>} path="/teacher/settings" />
          <Route element={<Navigate replace to="/teacher/dashboard" />} path="/teacher" />

          {/* Admin demo (VITE_DEMO_MODE=true; a notice card shows otherwise) */}
          <Route
            element={
              IS_DEMO
                ? <Suspense fallback={null}><AdminLoginScreen /></Suspense>
                : <AdminNotice message="You must be in Demo Mode to view the Admin panel." />
            }
            path="/admin/login"
          />
          <Route element={<RequireAdmin><Suspense fallback={null}><AdminDashboard /></Suspense></RequireAdmin>} path="/admin/dashboard" />

          {/* Shared pages */}
          <Route element={<ForbiddenScreen />} path="/forbidden" />
          <Route element={<RequireAuth><ProfileScreen /></RequireAuth>} path="/profile" />

          {/* Legacy flat teacher paths */}
          <Route element={<Navigate replace to="/teacher/dashboard" />} path="/dashboard" />
          <Route element={<Navigate replace to="/teacher/students" />} path="/students" />
          <Route element={<Navigate replace to="/teacher/activities" />} path="/activities" />
          <Route element={<Navigate replace to="/teacher/reports" />} path="/reports" />
          <Route element={<Navigate replace to="/teacher/settings" />} path="/settings" />

          <Route element={<Navigate replace to="/" />} path="*" />
          </Routes>
        </Suspense>
      </AppShell>
    </BrowserRouter>
  )
}
