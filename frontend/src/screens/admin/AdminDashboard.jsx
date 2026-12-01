import { useEffect, useRef, useState } from 'react'
import Badge from '../../components/ui/Badge'
import Button from '../../components/ui/Button'
import Card from '../../components/ui/Card'

const INSTITUTION_CODE = 'STJUDE-MNL-2025'

const KPIS = [
  { label: 'Active Teachers', value: '12', hint: 'Across all departments', icon: 'group' },
  { label: 'Active Students', value: '340', hint: 'Enrolled this term', icon: 'school' },
  { label: 'Pending Faculty PINs', value: '3', hint: 'Awaiting first use', icon: 'pending_actions' },
  { label: 'Total Classrooms', value: '8', hint: 'Active sections', icon: 'meeting_room' },
]

const INITIAL_PINS = [
  { code: 'FAC-2025-DEPED', department: 'Senior High - STEM', issued: 'Nov 02, 2026', status: 'Used' },
  { code: 'FAC-2025-STEM-02', department: 'Senior High - STEM', issued: 'Nov 18, 2026', status: 'Pending' },
  { code: 'FAC-2024-HUMSS', department: 'Senior High - HUMSS', issued: 'Aug 14, 2025', status: 'Expired' },
]

const PIN_TONES = { Used: 'mastered', Pending: 'nudge', Expired: 'help' }

const DEPARTMENTS = [
  { name: 'Senior High - STEM', code: 'SHS-STEM', teachers: 5, students: 140, status: 'Active' },
  { name: 'Senior High - HUMSS', code: 'SHS-HUMSS', teachers: 3, students: 96, status: 'Active' },
  { name: 'Junior High - Science', code: 'JHS-SCI', teachers: 4, students: 104, status: 'Active' },
]

const thClass = 'px-space-md py-space-sm text-left font-label-md text-label-md font-semibold uppercase tracking-wide text-on-surface-variant'
const tdClass = 'px-space-md py-space-sm font-body-md text-body-md text-on-surface'

export default function AdminDashboard() {
  const [pins, setPins] = useState(INITIAL_PINS)
  const [nextPin, setNextPin] = useState(1)
  const [toast, setToast] = useState(null)
  const toastTimer = useRef(null)

  useEffect(() => () => clearTimeout(toastTimer.current), [])

  function notify(message) {
    setToast(message)
    clearTimeout(toastTimer.current)
    toastTimer.current = setTimeout(() => setToast(null), 3500)
  }

  async function copyCode() {
    try {
      await navigator.clipboard.writeText(INSTITUTION_CODE)
      notify('Institution code copied to clipboard.')
    } catch {
      notify('Could not copy automatically. Select the code and copy it manually.')
    }
  }

  function generatePin() {
    const code = `FAC-2026-${String(nextPin).padStart(4, '0')}`
    setPins((current) => [
      ...current,
      { code, department: 'Unassigned', issued: 'Today', status: 'Pending' },
    ])
    setNextPin((value) => value + 1)
    notify(`Generated ${code}. Send it to the faculty member.`)
  }

  return (
    <div className="flex flex-col w-full">
      <div className="w-full max-w-[1120px] mx-auto px-space-md lg:px-space-xl py-space-lg flex flex-col gap-space-xl">
        <div className="flex flex-col md:flex-row md:items-end justify-between gap-space-md">
          <div className="flex flex-col gap-space-xs">
            <div className="flex items-center gap-space-sm">
              <div className="w-11 h-11 rounded-xl bg-primary text-on-primary flex items-center justify-center shadow-sm">
                <span aria-hidden="true" className="material-symbols-outlined text-[24px]">admin_panel_settings</span>
              </div>
              <div className="flex flex-col gap-space-xs">
                <span className="font-label-md text-label-md text-primary font-bold uppercase tracking-wide">
                  Dr. Santos · School Administrator
                </span>
                <h1 className="font-headline-lg text-headline-lg text-on-surface tracking-tight">
                  School Provisioning &amp; Access Management
                </h1>
              </div>
            </div>
            <p className="font-body-md text-body-md text-on-surface-variant max-w-2xl">
              Manage institution codes, faculty activation PINs, and department-level access.
            </p>
          </div>
          <Badge tone="ai" dot={false}>Demo data</Badge>
        </div>

        <section aria-label="Provisioning summary" className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-space-md">
          {KPIS.map((kpi) => (
            <Card key={kpi.label} className="p-space-lg flex flex-col gap-space-sm" variant="elevated">
              <div className="flex items-start justify-between gap-space-sm">
                <span className="font-label-md text-label-md text-on-surface-variant font-semibold">
                  {kpi.label}
                </span>
                <span aria-hidden="true" className="material-symbols-outlined text-[20px] text-primary">
                  {kpi.icon}
                </span>
              </div>
              <span className="font-headline-md text-headline-md text-on-surface font-bold tabular-nums">
                {kpi.value}
              </span>
              <span className="font-body-sm text-body-sm text-on-surface-variant">{kpi.hint}</span>
            </Card>
          ))}
        </section>

        <section className="grid grid-cols-1 xl:grid-cols-12 gap-space-lg items-start">
          <Card className="xl:col-span-5 p-space-lg flex flex-col gap-space-md" variant="elevated">
            <div className="flex items-center gap-space-sm">
              <div className="w-10 h-10 rounded-xl bg-primary-fixed text-primary flex items-center justify-center">
                <span aria-hidden="true" className="material-symbols-outlined text-[22px]">apartment</span>
              </div>
              <div>
                <h2 className="font-headline-sm text-headline-sm text-on-surface">Institution Code</h2>
                <p className="font-body-sm text-body-sm text-on-surface-variant">
                  Issued to St. Jude Academy Manila
                </p>
              </div>
            </div>

            <div className="rounded-2xl bg-surface-container-low border border-outline-variant/60 p-space-lg">
              <p className="font-label-md text-label-md text-on-surface-variant uppercase tracking-wide">
                Active code
              </p>
              <p className="mt-space-xs font-mono text-headline-md tracking-[0.08em] text-on-surface select-all break-all">
                {INSTITUTION_CODE}
              </p>
            </div>

            <Button onClick={copyCode} variant="primary">
              <span aria-hidden="true" className="material-symbols-outlined text-[20px]">content_copy</span>
              <span>Copy Code</span>
            </Button>

            <p className="font-body-sm text-body-sm text-on-surface-variant">
              Share this code with faculty during account activation. Rotate it only after every department has
              been notified.
            </p>
          </Card>

          <Card className="xl:col-span-7 p-space-lg flex flex-col gap-space-md" variant="elevated">
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-space-md">
              <div>
                <h2 className="font-headline-sm text-headline-sm text-on-surface">Faculty PIN Management</h2>
                <p className="font-body-sm text-body-sm text-on-surface-variant">
                  Issue single-use PINs for teacher account activation.
                </p>
              </div>
              <Button onClick={generatePin} variant="secondary">
                <span aria-hidden="true" className="material-symbols-outlined text-[20px]">add</span>
                <span>Generate New Faculty PIN</span>
              </Button>
            </div>

            <div className="overflow-x-auto rounded-xl border border-outline-variant/60">
              <table className="w-full min-w-[560px] border-collapse">
                <thead className="bg-surface-container-low">
                  <tr>
                    <th className={thClass} scope="col">PIN</th>
                    <th className={thClass} scope="col">Department</th>
                    <th className={thClass} scope="col">Issued</th>
                    <th className={thClass} scope="col">Status</th>
                  </tr>
                </thead>
                <tbody>
                  {pins.map((pin) => (
                    <tr key={pin.code} className="border-t border-outline-variant/50">
                      <td className={`${tdClass} font-mono font-semibold`}>{pin.code}</td>
                      <td className={tdClass}>{pin.department}</td>
                      <td className={tdClass}>{pin.issued}</td>
                      <td className={tdClass}>
                        <Badge tone={PIN_TONES[pin.status] || 'neutral'}>{pin.status}</Badge>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </Card>
        </section>

        <Card className="p-space-lg flex flex-col gap-space-md" variant="elevated">
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-space-md">
            <div>
              <h2 className="font-headline-sm text-headline-sm text-on-surface">Departments</h2>
              <p className="font-body-sm text-body-sm text-on-surface-variant">
                Department-level access groups under this institution.
              </p>
            </div>
            <Button onClick={() => notify('Not implemented in this demo')} variant="primary">
              <span aria-hidden="true" className="material-symbols-outlined text-[20px]">add</span>
              <span>Add Department</span>
            </Button>
          </div>

          <div className="overflow-x-auto rounded-xl border border-outline-variant/60">
            <table className="w-full min-w-[640px] border-collapse">
              <thead className="bg-surface-container-low">
                <tr>
                  <th className={thClass} scope="col">Department</th>
                  <th className={thClass} scope="col">Code</th>
                  <th className={thClass} scope="col">Teachers</th>
                  <th className={thClass} scope="col">Students</th>
                  <th className={thClass} scope="col">Status</th>
                </tr>
              </thead>
              <tbody>
                {DEPARTMENTS.map((department) => (
                  <tr key={department.code} className="border-t border-outline-variant/50">
                    <td className={`${tdClass} font-semibold`}>{department.name}</td>
                    <td className={`${tdClass} font-mono`}>{department.code}</td>
                    <td className={`${tdClass} tabular-nums`}>{department.teachers}</td>
                    <td className={`${tdClass} tabular-nums`}>{department.students}</td>
                    <td className={tdClass}>
                      <Badge tone="mastered">{department.status}</Badge>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </Card>
      </div>

      {toast && (
        <div className="fixed bottom-6 right-6 z-50" role="status" aria-live="polite">
          <div className="bg-inverse-surface text-inverse-on-surface px-space-md py-3 rounded-xl shadow-xl flex items-center gap-2">
            <span aria-hidden="true" className="material-symbols-outlined text-secondary-fixed text-[20px]">
              check_circle
            </span>
            <span className="font-label-md text-label-md">{toast}</span>
          </div>
        </div>
      )}
    </div>
  )
}
