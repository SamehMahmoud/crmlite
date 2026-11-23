import { apiRequest } from './apiModel.js'

export const leadModel = {
  getLeads(organizationId, page = 0, pageSize = 12) {
    const query = new URLSearchParams({ page, pageSize })
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/leads?${query}`)
  },
  getSummaries(organizationId) {
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/summaries/leads`)
  },
}
