import { useQuery } from '@tanstack/react-query'
import { Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import { Card } from '../../../components/Card'
import { Spinner } from '../../../components/Spinner'
import { analyticsApi } from '../api/analyticsApi'

export function PayrollCostChart() {
  const { data, isLoading } = useQuery({
    queryKey: ['analytics', 'payroll-cost-trend'],
    queryFn: () => analyticsApi.payrollCostTrend(6),
  })

  return (
    <Card>
      <h3 className="text-sm font-medium text-gray-500 dark:text-gray-400">Payroll Cost — Last 6 Periods</h3>
      {isLoading ? (
        <Spinner />
      ) : !data || data.length === 0 ? (
        <p className="mt-4 text-sm text-gray-400">No payroll runs yet.</p>
      ) : (
        <div className="h-64">
          <ResponsiveContainer width="100%" height="100%">
            <BarChart data={data}>
              <CartesianGrid strokeDasharray="3 3" className="stroke-gray-100 dark:stroke-gray-800" />
              <XAxis dataKey="payPeriod" tick={{ fontSize: 11 }} />
              <YAxis tick={{ fontSize: 11 }} tickFormatter={(v) => `${(v / 1000).toFixed(0)}k`} />
              <Tooltip formatter={(value) => Number(value).toLocaleString()} />
              <Bar dataKey="totalNetPay" name="Net Pay" fill="#2563eb" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      )}
    </Card>
  )
}
