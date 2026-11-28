import { apiRequest } from './apiModel.js'

function normalizeContact(contact) {
  const company = contact?.company || null
  return {
    ...contact,
    companyId: contact?.companyId ?? company?.id ?? null,
    companyName: contact?.companyName ?? company?.name ?? null,
  }
}

function normalizeContactPreview(contact) {
  return {
    id: contact?.id ?? null,
    firstName: contact?.firstName ?? null,
    lastName: contact?.lastName ?? null,
    phone: contact?.phone ?? null,
    email: contact?.email ?? null,
    jobTitle: contact?.jobTitle ?? null,
    preNameTitle: contact?.preNameTitle ?? null,
  }
}

const patchableContactFields = new Set([
  '/firstName',
  '/lastName',
  '/preNameTitle',
  '/jobTitle',
  '/gender',
  '/birthDate',
  '/phone',
  '/email',
  '/companyId',
  '/otherContactInfo',
  '/notes',
])

export const contactModel = {
  async getContacts(organizationId, page = 0, pageSize = 12) {
    const query = new URLSearchParams({ page, pageSize })
    const result = await apiRequest(`/organizations/${encodeURIComponent(organizationId)}/contacts?${query}`)
    return {
      ...result,
      content: Array.isArray(result?.content) ? result.content.map(normalizeContactPreview) : [],
    }
  },
  async getContact(organizationId, contactId) {
    const contact = normalizeContact(await apiRequest(`/organizations/${encodeURIComponent(organizationId)}/contacts/${encodeURIComponent(contactId)}`))
    const [primaryAddress, secondaryAddress] = await Promise.all([
      this.getContactAddress(organizationId, contactId, 'primary'),
      this.getContactAddress(organizationId, contactId, 'secondary'),
    ])
    return { ...contact, primaryAddress, secondaryAddress }
  },
  createContact(organizationId, contact) {
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/contacts`, {
      method: 'POST',
      payload: contact,
    })
  },
  patchContact(organizationId, contactId, operations) {
    if (!Array.isArray(operations) || operations.length === 0 || operations.some((operation) => operation?.op !== 'replace' || !patchableContactFields.has(operation.path))) {
      throw new Error('Only editable contact fields can be changed.')
    }
    return apiRequest(`/organizations/${encodeURIComponent(organizationId)}/contacts/${encodeURIComponent(contactId)}`, {
      method: 'PATCH',
      contentType: 'application/json-patch+json',
      payload: operations,
    })
  },
  getContactAddress(organizationId, contactId, slot) {
    const path = `/organizations/${encodeURIComponent(organizationId)}/contacts/${encodeURIComponent(contactId)}/address/${encodeURIComponent(slot)}`
    return apiRequest(path).then((address) => address?.id ? address : null)
  },
  createContactAddress(organizationId, contactId, slot, address) {
    const path = `/organizations/${encodeURIComponent(organizationId)}/contacts/${encodeURIComponent(contactId)}/address/${encodeURIComponent(slot)}`
    return apiRequest(path, { method: 'POST', payload: address })
  },
  updateContactAddress(organizationId, contactId, slot, address) {
    const path = `/organizations/${encodeURIComponent(organizationId)}/contacts/${encodeURIComponent(contactId)}/address/${encodeURIComponent(slot)}`
    return apiRequest(path, { method: 'PUT', payload: address })
  },
  deleteContactAddress(organizationId, contactId, slot) {
    const path = `/organizations/${encodeURIComponent(organizationId)}/contacts/${encodeURIComponent(contactId)}/address/${encodeURIComponent(slot)}`
    return apiRequest(path, { method: 'DELETE' })
  },
}
