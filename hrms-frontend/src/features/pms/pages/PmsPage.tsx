import { useAuth } from '../../../hooks/useAuth'
import { GoalsSection } from '../components/GoalsSection'
import { TeamGoalsSection } from '../components/TeamGoalsSection'
import { CyclesSection } from '../components/CyclesSection'
import { MyAppraisalsSection } from '../components/MyAppraisalsSection'
import { TeamAppraisalsSection } from '../components/TeamAppraisalsSection'
import { HrCalibrationSection } from '../components/HrCalibrationSection'
import { FeedbackSection } from '../components/FeedbackSection'

export function PmsPage() {
  const { user } = useAuth()
  const isManager = user?.role === 'MANAGER'
  const isHrOrAdmin = user?.role === 'ADMIN' || user?.role === 'HR'

  return (
    <div className="space-y-8">
      <h1 className="text-2xl font-semibold text-gray-900 dark:text-gray-100">Performance & Goals</h1>

      {isHrOrAdmin && (
        <section className="space-y-3">
          <h2 className="text-lg font-medium text-gray-900 dark:text-gray-100">Appraisal Cycles</h2>
          <CyclesSection />
        </section>
      )}

      <section className="space-y-3">
        <h2 className="text-lg font-medium text-gray-900 dark:text-gray-100">Your Goals / OKRs</h2>
        <GoalsSection />
      </section>

      {(isManager || isHrOrAdmin) && (
        <section className="space-y-3">
          <h2 className="text-lg font-medium text-gray-900 dark:text-gray-100">Team Goals</h2>
          <TeamGoalsSection />
        </section>
      )}

      <section className="space-y-3">
        <h2 className="text-lg font-medium text-gray-900 dark:text-gray-100">Your Appraisals</h2>
        <MyAppraisalsSection />
      </section>

      {isManager && (
        <section className="space-y-3">
          <h2 className="text-lg font-medium text-gray-900 dark:text-gray-100">Team Appraisals</h2>
          <TeamAppraisalsSection />
        </section>
      )}

      {isHrOrAdmin && (
        <section className="space-y-3">
          <h2 className="text-lg font-medium text-gray-900 dark:text-gray-100">HR Calibration</h2>
          <HrCalibrationSection />
        </section>
      )}

      <section className="space-y-3">
        <h2 className="text-lg font-medium text-gray-900 dark:text-gray-100">Feedback</h2>
        <FeedbackSection />
      </section>
    </div>
  )
}
