import { useQuery } from '@tanstack/react-query'
import { Area, AreaChart, CartesianGrid, Legend, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { Card } from '../../../components/Card'
import { Spinner } from '../../../components/Spinner'
import { analyticsApi } from '../api/analyticsApi'

function formatDate(value: string) {
  return new Date(value).toLocaleDateString(undefined, { month: 'short', day: 'numeric' })
}

export function AttendanceTrendChart() {
  const { data, isLoading } = useQuery({
    queryKey: ['analytics', 'attendance-trend'],
    queryFn: () => analyticsApi.attendanceTrend(14),
  })

  return (
    <Card>
      <h3 className="text-sm font-medium text-gray-500 dark:text-gray-400">Attendance — Last 14 Days</h3>
      {isLoading ? (
        <Spinner />
      ) : (
        <div className="h-64">
          <ResponsiveContainer width="100%" height="100%">
            <AreaChart data={data}>
              <CartesianGrid strokeDasharray="3 3" className="stroke-gray-100 dark:stroke-gray-800" />
              <XAxis dataKey="date" tickFormatter={formatDate} tick={{ fontSize: 11 }} />
              <YAxis allowDecimals={false} tick={{ fontSize: 11 }} />
              <Tooltip labelFormatter={(value) => formatDate(String(value))} />
              <Legend />
              <Area type="monotone" dataKey="present" name="Present" stackId="1" stroke="#22c55e" fill="#22c55e" fillOpacity={0.5} />
              <Area type="monotone" dataKey="late" name="Late" stackId="1" stroke="#f59e0b" fill="#f59e0b" fillOpacity={0.5} />
              <Area type="monotone" dataKey="halfDay" name="Half Day" stackId="1" stroke="#3b82f6" fill="#3b82f6" fillOpacity={0.5} />
              <Area type="monotone" dataKey="absent" name="Absent" stackId="1" stroke="#ef4444" fill="#ef4444" fillOpacity={0.5} />
            </AreaChart>
          </ResponsiveContainer>
        </div>
      )}
    </Card>
  )
}
