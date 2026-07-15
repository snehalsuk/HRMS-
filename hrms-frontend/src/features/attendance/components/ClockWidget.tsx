import { useEffect, useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { isAxiosError } from 'axios'
import { Card } from '../../../components/Card'
import { Button } from '../../../components/Button'
import { Badge } from '../../../components/Badge'
import { Spinner } from '../../../components/Spinner'
import { attendanceApi } from '../api/attendanceApi'

function formatDuration(ms: number) {
  const totalSeconds = Math.max(0, Math.floor(ms / 1000))
  const hours = Math.floor(totalSeconds / 3600)
  const minutes = Math.floor((totalSeconds % 3600) / 60)
  const seconds = totalSeconds % 60
  return [hours, minutes, seconds].map((n) => String(n).padStart(2, '0')).join(':')
}

function formatTime(value: string | null) {
  if (!value) return '—'
  return new Date(value).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' })
}

function getGeolocation(): Promise<{ latitude: number; longitude: number } | undefined> {
  return new Promise((resolve) => {
    if (!navigator.geolocation) {
      resolve(undefined)
      return
    }
    navigator.geolocation.getCurrentPosition(
      (position) => resolve({ latitude: position.coords.latitude, longitude: position.coords.longitude }),
      () => resolve(undefined),
      { timeout: 3000 },
    )
  })
}

export function ClockWidget() {
  const queryClient = useQueryClient()
  const [now, setNow] = useState(() => Date.now())
  const [error, setError] = useState<string | null>(null)

  const { data: today, isLoading } = useQuery({
    queryKey: ['attendance', 'today'],
    queryFn: attendanceApi.today,
    refetchInterval: 60_000,
  })

  useEffect(() => {
    const interval = setInterval(() => setNow(Date.now()), 1000)
    return () => clearInterval(interval)
  }, [])

  const invalidate = () => {
    queryClient.invalidateQueries({ queryKey: ['attendance'] })
  }

  const clockInMutation = useMutation({
    mutationFn: async () => attendanceApi.clockIn(await getGeolocation()),
    onSuccess: invalidate,
    onError: (err) => setError(extractError(err)),
  })

  const clockOutMutation = useMutation({
    mutationFn: async () => attendanceApi.clockOut(await getGeolocation()),
    onSuccess: invalidate,
    onError: (err) => setError(extractError(err)),
  })

  const isClockedIn = !!today?.clockIn && !today?.clockOut
  const elapsedMs = isClockedIn && today?.clockIn ? now - new Date(today.clockIn).getTime() : 0

  return (
    <Card>
      <div className="flex flex-col items-center gap-4 text-center">
        <h2 className="text-sm font-medium text-gray-500 dark:text-gray-400">Time Clock</h2>

        {isLoading ? (
          <Spinner />
        ) : (
          <>
            <div className="text-4xl font-mono font-semibold text-gray-900 dark:text-gray-100">
              {isClockedIn ? formatDuration(elapsedMs) : '00:00:00'}
            </div>

            {today?.status && (
              <Badge tone={today.status === 'LATE' ? 'yellow' : today.status === 'HALF_DAY' ? 'red' : 'green'}>
                {today.status}
              </Badge>
            )}

            <p className="text-sm text-gray-500 dark:text-gray-400">
              In: {formatTime(today?.clockIn ?? null)} · Out: {formatTime(today?.clockOut ?? null)}
            </p>

            {error && (
              <p role="alert" className="text-sm text-red-600 dark:text-red-400">
                {error}
              </p>
            )}

            {!today?.clockOut ? (
              isClockedIn ? (
                <Button
                  variant="danger"
                  isLoading={clockOutMutation.isPending}
                  onClick={() => {
                    setError(null)
                    clockOutMutation.mutate()
                  }}
                >
                  Clock Out
                </Button>
              ) : (
                <Button
                  isLoading={clockInMutation.isPending}
                  onClick={() => {
                    setError(null)
                    clockInMutation.mutate()
                  }}
                >
                  Clock In
                </Button>
              )
            ) : (
              <p className="text-sm text-gray-500 dark:text-gray-400">You've completed your shift for today.</p>
            )}
          </>
        )}
      </div>
    </Card>
  )
}

function extractError(err: unknown): string {
  if (isAxiosError(err) && err.response?.data?.message) {
    return err.response.data.message
  }
  return 'Something went wrong. Please try again.'
}
