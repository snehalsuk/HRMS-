import { useEffect, useRef, useState } from 'react'
import { useQuery, useQueryClient } from '@tanstack/react-query'
import { useNavigate } from 'react-router-dom'
import { Bell, CheckCheck } from 'lucide-react'
import clsx from 'clsx'
import { notificationApi } from '../api/notificationApi'
import type { AppNotification } from '../../../types'

function timeAgo(iso: string) {
  const diffMs = Date.now() - new Date(iso).getTime()
  const minutes = Math.floor(diffMs / 60_000)
  if (minutes < 1) return 'just now'
  if (minutes < 60) return `${minutes}m ago`
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return `${hours}h ago`
  const days = Math.floor(hours / 24)
  return `${days}d ago`
}

export function NotificationBell() {
  const [open, setOpen] = useState(false)
  const containerRef = useRef<HTMLDivElement>(null)
  const queryClient = useQueryClient()
  const navigate = useNavigate()

  const { data: unreadCount } = useQuery({
    queryKey: ['notifications', 'unread-count'],
    queryFn: notificationApi.unreadCount,
    refetchInterval: 30_000,
    retry: false,
  })

  const { data: page, isLoading } = useQuery({
    queryKey: ['notifications', 'list'],
    queryFn: () => notificationApi.list(),
    enabled: open,
    retry: false,
  })

  useEffect(() => {
    function handleClickOutside(event: MouseEvent) {
      if (containerRef.current && !containerRef.current.contains(event.target as Node)) {
        setOpen(false)
      }
    }
    document.addEventListener('mousedown', handleClickOutside)
    return () => document.removeEventListener('mousedown', handleClickOutside)
  }, [])

  const invalidate = () => queryClient.invalidateQueries({ queryKey: ['notifications'] })

  const handleSelect = async (notification: AppNotification) => {
    if (!notification.read) {
      await notificationApi.markAsRead(notification.id)
      invalidate()
    }
    setOpen(false)
    if (notification.link) {
      navigate(notification.link)
    }
  }

  const handleMarkAllRead = async () => {
    await notificationApi.markAllAsRead()
    invalidate()
  }

  const count = unreadCount ?? 0

  return (
    <div className="relative" ref={containerRef}>
      <button
        onClick={() => setOpen((prev) => !prev)}
        aria-label="Notifications"
        className="relative rounded-md p-2 text-gray-500 hover:bg-gray-100 dark:hover:bg-gray-800"
      >
        <Bell className="h-5 w-5" />
        {count > 0 && (
          <span className="absolute -top-0.5 -right-0.5 flex h-4 min-w-4 items-center justify-center rounded-full bg-red-500 px-1 text-[10px] font-semibold text-white">
            {count > 99 ? '99+' : count}
          </span>
        )}
      </button>

      {open && (
        <div className="absolute right-0 z-30 mt-2 w-80 rounded-lg border border-gray-200 bg-white shadow-lg dark:border-gray-800 dark:bg-gray-900">
          <div className="flex items-center justify-between border-b border-gray-100 px-4 py-2 dark:border-gray-800">
            <span className="text-sm font-semibold text-gray-900 dark:text-gray-100">Notifications</span>
            {count > 0 && (
              <button
                onClick={handleMarkAllRead}
                className="flex items-center gap-1 text-xs text-brand-600 hover:underline dark:text-brand-400"
              >
                <CheckCheck className="h-3.5 w-3.5" />
                Mark all read
              </button>
            )}
          </div>

          <div className="max-h-96 overflow-y-auto">
            {isLoading && <p className="px-4 py-6 text-center text-sm text-gray-400">Loading…</p>}
            {!isLoading && (page?.content.length ?? 0) === 0 && (
              <p className="px-4 py-6 text-center text-sm text-gray-400">You're all caught up.</p>
            )}
            {page?.content.map((notification) => (
              <button
                key={notification.id}
                onClick={() => handleSelect(notification)}
                className={clsx(
                  'block w-full border-b border-gray-50 px-4 py-3 text-left text-sm last:border-b-0 hover:bg-gray-50 dark:border-gray-800/60 dark:hover:bg-gray-800/60',
                  !notification.read && 'bg-brand-50/50 dark:bg-brand-900/10',
                )}
              >
                <div className="flex items-start justify-between gap-2">
                  <span className="font-medium text-gray-900 dark:text-gray-100">{notification.title}</span>
                  {!notification.read && <span className="mt-1 h-2 w-2 flex-shrink-0 rounded-full bg-brand-500" />}
                </div>
                <p className="mt-0.5 line-clamp-2 text-gray-600 dark:text-gray-400">{notification.message}</p>
                <p className="mt-1 text-xs text-gray-400">{timeAgo(notification.createdAt)}</p>
              </button>
            ))}
          </div>
        </div>
      )}
    </div>
  )
}
