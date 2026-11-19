import { apiRequest } from './apiModel.js'

export const contactModel = {
  getContacts(organizationId, page = 0, pageSize = 12) {
    const query = new URLSearchParams({ page, pageSize })
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/contacts?${query}`)
  },
  getContact(organizationId, contactId) {
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/contacts/${encodeURIComponent(contactId)}`)
  },
  createContact(organizationId, contact) {
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/contacts`, {
      method: 'POST',
      payload: contact,
    })
  },
}
