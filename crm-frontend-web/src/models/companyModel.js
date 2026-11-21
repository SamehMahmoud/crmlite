import { apiRequest } from './apiModel.js'

export const companyModel = {
  getCompanies(organizationId, page = 0, pageSize = 12) {
    const query = new URLSearchParams({ page, pageSize })
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/companies?${query}`)
  },
  getCompany(organizationId, companyId) {
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/companies/${encodeURIComponent(companyId)}`)
  },
  createCompany(organizationId, company) {
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/companies`, {
      method: 'POST',
      payload: company,
    })
  },
  updateCompany(organizationId, companyId, company) {
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/companies/${encodeURIComponent(companyId)}`, {
      method: 'PUT',
      payload: company,
    })
  },
  deleteCompany(organizationId, companyId) {
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/companies/${encodeURIComponent(companyId)}`, {
      method: 'DELETE',
    })
  },
}
