import { apiRequest } from './apiModel.js'

export const leadModel = {
  getLeads(organizationId, page = 0, pageSize = 12, myLeads = false) {
    const query = new URLSearchParams({ page, pageSize, myleads: myLeads })
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/leads?${query}`)
  },
  getLead(organizationId, leadId) {
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/leads/${encodeURIComponent(leadId)}`)
  },
  changeStatus(organizationId, leadId, status) {
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/leads/${encodeURIComponent(leadId)}/status`, {
      method: 'PATCH',
      payload: { status },
    })
  },
  getStatusHistory(organizationId, leadId, page = 0, pageSize = 10) {
    const query = new URLSearchParams({ page, pageSize })
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/leads/${encodeURIComponent(leadId)}/status-history?${query}`)
  },
  getSummaries(organizationId) {
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/summaries/leads`)
  },
}
