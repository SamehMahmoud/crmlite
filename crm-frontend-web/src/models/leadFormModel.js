import { apiRequest } from './apiModel.js'

function formsPath(organizationId) {
  return `/organizations/${encodeURIComponent(organizationId)}/forms`
}

export const leadFormModel = {
  getForms(organizationId) {
    return apiRequest(formsPath(organizationId))
  },
  getForm(organizationId, formId) {
    return apiRequest(`${formsPath(organizationId)}/${encodeURIComponent(formId)}`)
  },
  createForm(organizationId, form) {
    return apiRequest(formsPath(organizationId), {
      method: 'POST',
      payload: form,
    })
  },
  updateForm(organizationId, formId, form) {
    return apiRequest(`${formsPath(organizationId)}/${encodeURIComponent(formId)}`, {
      method: 'PUT',
      payload: form,
    })
  },
  deleteForm(organizationId, formId) {
    return apiRequest(`${formsPath(organizationId)}/${encodeURIComponent(formId)}`, {
      method: 'DELETE',
    })
  },
}
