import { apiRequest } from './apiModel.js'

const DEFAULT_ORGANIZATION_ID = 'crm_default_organization_id'
const DEFAULT_ORGANIZATION_NAME = 'crm_default_organization_name'

export const organizationModel = {
  getDefaultOrganization() {
    const id = localStorage.getItem(DEFAULT_ORGANIZATION_ID)
    if (!id) return null
    return { id, name: localStorage.getItem(DEFAULT_ORGANIZATION_NAME) || 'Your organization' }
  },
  saveDefaultOrganization(organization) {
    localStorage.setItem(DEFAULT_ORGANIZATION_ID, organization.id)
    localStorage.setItem(DEFAULT_ORGANIZATION_NAME, organization.name)
  },
  clearDefaultOrganization() {
    localStorage.removeItem(DEFAULT_ORGANIZATION_ID)
    localStorage.removeItem(DEFAULT_ORGANIZATION_NAME)
  },
  getOrganizations() {
    return apiRequest('/organizations')
  },
  getMyInvitations() {
    return apiRequest('/users/me/invitations')
  },
  getMembers(organizationId, page = 0, pageSize = 10) {
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/members?page=${page}&pageSize=${pageSize}`)
  },
  removeMember(organizationId, memberUserId) {
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/members/${encodeURIComponent(memberUserId)}`, { method: 'DELETE' })
  },
  getSentInvitations(organizationId, page = 0, pageSize = 10) {
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/invitations?page=${page}&pageSize=${pageSize}`)
  },
  revokeInvitation(organizationId, invitationId) {
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/invitations/${encodeURIComponent(invitationId)}/revoke`, { method: 'POST' })
  },
  acceptInvitation(invitationId) {
    return apiRequest(`/users/me/invitations/${encodeURIComponent(invitationId)}/accept`, { method: 'POST' })
  },
  rejectInvitation(invitationId) {
    return apiRequest(`/users/me/invitations/${encodeURIComponent(invitationId)}/reject`, { method: 'POST' })
  },
  createOrganization(organization) {
    return apiRequest('/organizations', { method: 'POST', payload: organization })
  },
  inviteMember(organizationId, invitation) {
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/invitations`, { method: 'POST', payload: invitation })
  },
}
