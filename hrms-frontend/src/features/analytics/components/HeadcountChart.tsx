import { useQuery } from '@tanstack/react-query'
import { Cell, Legend, Pie, PieChart, ResponsiveContainer, Tooltip } from 'recharts'
import { Card } from '../../../components/Card'
import { Spinner } from '../../../components/Spinner'
import { analyticsApi } from '../api/analyticsApi'

const COLORS = ['#3b82f6', '#22c55e', '#f59e0b', '#ec4899', '#8b5cf6', '#14b8a6', '#ef4444']

export function HeadcountChart() {
  const { data, isLoading } = useQuery({
    queryKey: ['analytics', 'headcount-by-department'],
    queryFn: analyticsApi.headcountByDepartment,
  })

  const total = data?.reduce((sum, d) => sum + d.count, 0) ?? 0

  return (
    <Card>
      <h3 className="text-sm font-medium text-gray-500 dark:text-gray-400">Headcount by Department</h3>
      {isLoading ? (
        <Spinner />
      ) : total === 0 ? (
        <p className="mt-4 text-sm text-gray-400">No department assignments yet.</p>
      ) : (
        <div className="h-64">
          <ResponsiveContainer width="100%" height="100%">
            <PieChart>
              <Pie
                data={data}
                dataKey="count"
                nameKey="departmentName"
                cx="50%"
                cy="50%"
                innerRadius={50}
                outerRadius={80}
                paddingAngle={2}
              >
                {data?.map((_, index) => <Cell key={index} fill={COLORS[index % COLORS.length]} />)}
              </Pie>
              <Tooltip />
              <Legend />
            </PieChart>
          </ResponsiveContainer>
        </div>
      )}
    </Card>
  )
}
