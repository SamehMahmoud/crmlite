import { apiRequest } from './apiModel.js'

export const leadModel = {
  getLeads(organizationId, page = 0, pageSize = 12, myLeads = false) {
    const query = new URLSearchParams({ page, pageSize, myleads: myLeads })
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/leads?${query}`)
  },
  getLead(organizationId, leadId) {
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/leads/${encodeURIComponent(leadId)}`)
  },
  getSummaries(organizationId) {
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/summaries/leads`)
  },
}
