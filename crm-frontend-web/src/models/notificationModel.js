import { apiRequest, apiStreamRequest } from './apiModel.js'

export const notificationModel = {
  getNotifications(organizationId, page = 0, pageSize = 12) {
    const query = new URLSearchParams({ page, pageSize })
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/notifications?${query}`)
  },
  markAsRead(organizationId, notificationId) {
    return apiRequest(
      `/organizations/${encodeURIComponent(organizationId)}/notifications/${encodeURIComponent(notificationId)}/read`,
      { method: 'PUT' },
    )
  },
  openStream(organizationId, { signal } = {}) {
    return apiStreamRequest(
      `/sse-stream/${encodeURIComponent(organizationId)}/subscribe`,
      { signal },
    )
  },
}
