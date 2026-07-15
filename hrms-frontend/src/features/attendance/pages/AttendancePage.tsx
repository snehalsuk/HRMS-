import { ClockWidget } from '../components/ClockWidget'
import { TimesheetTable } from '../components/TimesheetTable'

export function AttendancePage() {
  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-semibold text-gray-900 dark:text-gray-100">Attendance</h1>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        <div className="lg:col-span-1">
          <ClockWidget />
        </div>
        <div className="lg:col-span-2">
          <TimesheetTable />
        </div>
      </div>
    </div>
  )
}
