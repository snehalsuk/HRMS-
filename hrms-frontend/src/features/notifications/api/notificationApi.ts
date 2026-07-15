import { api } from '../../../utils/axiosInstance'
import type { ApiResponse, AppNotification, PageResponse } from '../../../types'

export const notificationApi = {
  list: (page = 0, size = 8) =>
    api
      .get<ApiResponse<PageResponse<AppNotification>>>('/notifications', { params: { page, size } })
      .then((res) => res.data.data),

  unreadCount: () => api.get<ApiResponse<number>>('/notifications/unread-count').then((res) => res.data.data),

  markAsRead: (id: number) => api.post<ApiResponse<null>>(`/notifications/${id}/read`).then((res) => res.data.data),

  markAllAsRead: () => api.post<ApiResponse<null>>('/notifications/read-all').then((res) => res.data.data),
}
