import { useAuth } from '../../../hooks/useAuth'
import { MyPayslipsTable } from '../components/MyPayslipsTable'
import { PayrollRunPanel } from '../components/PayrollRunPanel'
import { SalaryStructuresSection } from '../components/SalaryStructuresSection'

export function PayrollPage() {
  const { user } = useAuth()
  const canManage = user?.role === 'ADMIN' || user?.role === 'HR'

  return (
    <div className="space-y-8">
      <h1 className="text-2xl font-semibold text-gray-900 dark:text-gray-100">Payroll</h1>

      <section className="space-y-3">
        <h2 className="text-lg font-medium text-gray-900 dark:text-gray-100">Your Payslips</h2>
        <MyPayslipsTable />
      </section>

      {canManage && (
        <section className="space-y-3">
          <h2 className="text-lg font-medium text-gray-900 dark:text-gray-100">Payroll Run</h2>
          <PayrollRunPanel />
        </section>
      )}

      {canManage && (
        <section className="space-y-3">
          <h2 className="text-lg font-medium text-gray-900 dark:text-gray-100">Salary Structures</h2>
          <SalaryStructuresSection />
        </section>
      )}
    </div>
  )
}
