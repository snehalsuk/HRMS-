import { HeadcountChart } from './HeadcountChart'
import { AttendanceTrendChart } from './AttendanceTrendChart'
import { LeaveUsageChart } from './LeaveUsageChart'
import { PayrollCostChart } from './PayrollCostChart'

export function OrgAnalyticsSection() {
  return (
    <div className="space-y-3">
      <h2 className="text-lg font-medium text-gray-900 dark:text-gray-100">Organization Overview</h2>
      <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
        <HeadcountChart />
        <AttendanceTrendChart />
        <LeaveUsageChart />
        <PayrollCostChart />
      </div>
    </div>
  )
}
