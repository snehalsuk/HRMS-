import { useQuery } from '@tanstack/react-query'
import { Bar, BarChart, CartesianGrid, Legend, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { Card } from '../../../components/Card'
import { Spinner } from '../../../components/Spinner'
import { analyticsApi } from '../api/analyticsApi'

export function LeaveUsageChart() {
  const { data, isLoading } = useQuery({
    queryKey: ['analytics', 'leave-usage'],
    queryFn: () => analyticsApi.leaveUsage(),
  })

  return (
    <Card>
      <h3 className="text-sm font-medium text-gray-500 dark:text-gray-400">Leave Usage by Type (This Year)</h3>
      {isLoading ? (
        <Spinner />
      ) : !data || data.length === 0 ? (
        <p className="mt-4 text-sm text-gray-400">No leave activity recorded yet.</p>
      ) : (
        <div className="h-64">
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={data}>
              <CartesianGrid strokeDasharray="3 3" className="stroke-gray-100 dark:stroke-gray-800" />
              <XAxis dataKey="leaveTypeName" tick={{ fontSize: 11 }} />
              <YAxis allowDecimals={false} tick={{ fontSize: 11 }} />
              <Tooltip />
              <Legend />
              <Bar dataKey="used" name="Used" fill="#3b82f6" radius={[4, 4, 0, 0]} />
              <Bar dataKey="allocated" name="Allocated" fill="#d1d5db" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      )}
    </Card>
  )
}
