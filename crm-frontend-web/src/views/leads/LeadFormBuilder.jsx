import { useEffect, useState } from 'react'
import { leadFormModel } from '../../models/leadFormModel.js'
import LeadFormEditor from './LeadFormEditor.jsx'
import LeadFormsList from './LeadFormsList.jsx'

const initialFormFields = [
  { id: 1, fieldName: 'name', isCoreLeadField: true, label: 'Full name', type: 'text', placeholder: 'Enter your name', required: true },
  { id: 2, fieldName: 'email', isCoreLeadField: true, label: 'Email address', type: 'email', placeholder: 'you@company.com', required: true },
  { id: 3, fieldName: 'companyName', isCoreLeadField: true, label: 'Company', type: 'text', placeholder: 'Your company name', required: false },
]

const leadFieldNamesByLabel = {
  'full name': 'name',
  name: 'name',
  'work email': 'email',
  'email address': 'email',
  email: 'email',
  'phone number': 'phone',
  phone: 'phone',
  company: 'companyName',
  'company name': 'companyName',
  'job title': 'jobTitle',
  website: 'website',
  budget: 'budget',
}

const coreLeadFieldNames = new Set(['name', 'email', 'phone', 'companyName', 'jobTitle', 'website', 'budget'])
const reservedLeadFieldNames = new Set([
  'name', 'fullname',
  'email', 'workemail', 'emailaddress',
  'phone', 'phonenumber',
  'company', 'companyname',
  'jobtitle', 'website', 'budget',
])

function normalizeFieldName(value) {
  return value.replace(/[^A-Za-z0-9]/g, '').toLowerCase()
}

const apiFieldTypes = {
  text: 'TEXT',
  email: 'EMAIL',
  tel: 'PHONE',
  number: 'NUMERIC',
  textarea: 'LONG_TEXT',
  select: 'DROP_DOWN',
}

const builderFieldTypes = Object.fromEntries(
  Object.entries(apiFieldTypes).map(([builderType, apiType]) => [apiType, builderType]),
)

function mapApiFields(apiFields) {
  const usedFieldNames = new Set()

  return apiFields.map((field, index) => {
    const type = builderFieldTypes[field.type] || 'text'
    const oldGeneratedName = /^field_\d+$/.test(field.fieldName || '')
    const labelKey = (field.fieldLabel || '').trim().toLowerCase()
    let fieldName = oldGeneratedName || !field.fieldName
      ? leadFieldNamesByLabel[labelKey] || `extra_${index + 1}`
      : field.fieldName

    if (usedFieldNames.has(fieldName)) {
      let suffix = index + 1
      fieldName = `extra_${suffix}`
      while (usedFieldNames.has(fieldName)) {
        fieldName = `extra_${++suffix}`
      }
    }
    usedFieldNames.add(fieldName)

    return {
      id: index + 1,
      fieldName,
      isCoreLeadField: reservedLeadFieldNames.has(normalizeFieldName(fieldName)),
      label: field.fieldLabel || '',
      type,
      placeholder: field.defaultValue || '',
      required: Boolean(field.required),
      ...(type === 'select' ? { options: Array.isArray(field.options) ? field.options : [] } : {}),
    }
  })
}

function toLocalDateTime(value) {
  if (!value) return ''

  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return ''

  return new Date(date.getTime() - date.getTimezoneOffset() * 60000)
    .toISOString()
    .slice(0, 16)
}

export default function LeadFormBuilder({ organizationId, organizationName, showToast }) {
  const [formId, setFormId] = useState(null)
  const [formName, setFormName] = useState('Lead capture form')
  const [formTitle, setFormTitle] = useState('Lead capture form')
  const [fields, setFields] = useState(initialFormFields)
  const [active, setActive] = useState(true)
  const [expiresAt, setExpiresAt] = useState('')
  const [selectedFieldId, setSelectedFieldId] = useState(initialFormFields[0].id)
  const [nextFieldId, setNextFieldId] = useState(4)
  const [savedForms, setSavedForms] = useState([])
  const [loadingForms, setLoadingForms] = useState(false)
  const [loadingForm, setLoadingForm] = useState(false)
  const [updatingFormId, setUpdatingFormId] = useState(null)
  const [saving, setSaving] = useState(false)
  const [deleting, setDeleting] = useState(false)
  const [previewMode, setPreviewMode] = useState(false)
  const [submitted, setSubmitted] = useState(false)
  const [isDirty, setIsDirty] = useState(false)
  const [formsError, setFormsError] = useState(null)
  const [formError, setFormError] = useState(null)
  const [builderOpen, setBuilderOpen] = useState(false)
  const selectedField = fields.find((field) => field.id === selectedFieldId)
  const currentSavedForm = savedForms.find((form) => form.formId === formId)

  useEffect(() => {
    let current = true
    setFormId(null)
    setSavedForms([])
    setFormsError(null)
    setFormError(null)
    setFormName('Lead capture form')
    setFormTitle('Lead capture form')
    setFields(initialFormFields)
    setActive(true)
    setExpiresAt('')
    setSelectedFieldId(initialFormFields[0].id)
    setNextFieldId(4)
    setIsDirty(false)
    setBuilderOpen(false)

    if (!organizationId) {
      setLoadingForms(false)
      return () => {
        current = false
      }
    }

    setLoadingForms(true)
    leadFormModel.getForms(organizationId)
      .then((result) => {
        if (!current) return
        if (!Array.isArray(result)) throw new Error('The server returned an invalid forms list.')
        setSavedForms(result)
      })
      .catch((error) => {
        if (current) setFormsError(error.message || 'Could not load saved forms.')
      })
      .finally(() => {
        if (current) setLoadingForms(false)
      })

    return () => {
      current = false
    }
  }, [organizationId])

  function markDirty() {
    setIsDirty(true)
  }

  async function refreshSavedForms() {
    if (!organizationId) return

    setLoadingForms(true)
    setFormsError(null)
    try {
      const result = await leadFormModel.getForms(organizationId)
      if (!Array.isArray(result)) throw new Error('The server returned an invalid forms list.')
      setSavedForms(result)
    } catch (error) {
      setFormsError(error.message || 'Could not load saved forms.')
    } finally {
      setLoadingForms(false)
    }
  }

  async function openSavedForm(id) {
    if (!id || !organizationId) return

    setLoadingForm(true)
    setFormError(null)
    try {
      const form = await leadFormModel.getForm(organizationId, id)
      if (!form || typeof form !== 'object') throw new Error('The server returned an invalid form.')
      const nextFields = mapApiFields(Array.isArray(form.fields) ? form.fields : [])
      setFormId(form.id || id)
      setFormName(form.formName || '')
      setFormTitle(form.title || form.formName || '')
      setFields(nextFields)
      setActive(Boolean(form.active))
      setExpiresAt(toLocalDateTime(form.expiresAt))
      setSelectedFieldId(nextFields[0]?.id ?? null)
      setNextFieldId(nextFields.length + 1)
      setIsDirty(false)
      setPreviewMode(false)
      setSubmitted(false)
      setBuilderOpen(true)
    } catch (error) {
      const message = error.message || 'Could not load this form.'
      setFormsError(message)
      showToast?.(message, 'error')
    } finally {
      setLoadingForm(false)
    }
  }

  function addField(fieldType) {
    let fieldName = fieldType.fieldName
    if (!fieldName) {
      let suffix = nextFieldId
      fieldName = `extra_${suffix}`
      while (fields.some((field) => field.fieldName === fieldName)) {
        fieldName = `extra_${++suffix}`
      }
    }
    const newField = {
      id: nextFieldId,
      fieldName,
      isCoreLeadField: Boolean(fieldType.fieldName),
      label: fieldType.label,
      type: fieldType.type,
      placeholder: fieldType.placeholder,
      required: Boolean(fieldType.required),
      ...(fieldType.options && { options: [...fieldType.options] }),
    }
    setFields((currentFields) => [...currentFields, newField])
    setSelectedFieldId(newField.id)
    setNextFieldId((id) => id + 1)
    markDirty()
  }

  function updateSelectedField(property, value) {
    setFields((currentFields) => currentFields.map((field) => field.id === selectedFieldId
      ? { ...field, [property]: value }
      : field))
    markDirty()
  }

  function removeSelectedField() {
    const selectedIndex = fields.findIndex((field) => field.id === selectedFieldId)
    const remainingFields = fields.filter((field) => field.id !== selectedFieldId)
    setFields(remainingFields)
    setSelectedFieldId(remainingFields[Math.min(selectedIndex, remainingFields.length - 1)]?.id ?? null)
    markDirty()
  }

  function startNewForm() {
    setFormId(null)
    setFormName('Untitled form')
    setFormTitle('Untitled form')
    setFields([])
    setActive(true)
    setExpiresAt('')
    setSelectedFieldId(null)
    setNextFieldId(1)
    setPreviewMode(false)
    setSubmitted(false)
    setIsDirty(false)
    setFormError(null)
    setBuilderOpen(true)
  }

  async function toggleFormActive(form) {
    if (!organizationId || !form?.formId || updatingFormId) return

    setUpdatingFormId(form.formId)
    try {
      const details = await leadFormModel.getForm(organizationId, form.formId)
      await leadFormModel.updateForm(organizationId, form.formId, {
        formName: details.formName,
        title: details.title || details.formName,
        fields: details.fields || [],
        active: !form.active,
        expiresAt: details.expiresAt || null,
      })
      await refreshSavedForms()
    } catch (error) {
      const message = error.message || 'Could not update this form.'
      showToast?.(message, 'error')
    } finally {
      setUpdatingFormId(null)
    }
  }

  async function saveForm() {
    if (!organizationId) {
      setFormError('Choose an organization before saving a form.')
      return
    }
    if (!formName.trim()) {
      setFormError('Enter a form name.')
      return
    }
    if (!formTitle.trim()) {
      setFormError('Enter a form title.')
      return
    }
    if (fields.length === 0) {
      setFormError('Add at least one field before saving this form.')
      return
    }

    const extraFieldNames = new Set()
    for (const field of fields) {
      if (field.isCoreLeadField) continue

      const fieldName = field.fieldName?.trim() || ''
      if (!fieldName) {
        setFormError('Enter a field name for each extra field.')
        return
      }
      if (!/^[A-Za-z][A-Za-z0-9_]*$/.test(fieldName)) {
        setFormError('Extra field names must start with a letter and contain only letters, numbers, and underscores.')
        return
      }

      const normalizedName = normalizeFieldName(fieldName)
      if (reservedLeadFieldNames.has(normalizedName)) {
        setFormError('Extra field names cannot use a built-in Lead field name.')
        return
      }
      if (extraFieldNames.has(normalizedName)) {
        setFormError('Extra field names must be unique.')
        return
      }
      extraFieldNames.add(normalizedName)
    }

    const request = {
      formName: formName.trim(),
      title: formTitle.trim(),
      fields: fields.map((field, index) => ({
        fieldName: field.fieldName?.trim() || `field_${index + 1}`,
        fieldLabel: field.label.trim(),
        required: Boolean(field.required),
        defaultValue: field.placeholder || '',
        type: apiFieldTypes[field.type] || 'TEXT',
        ...(field.type === 'select'
          ? { options: (field.options || []).map((option) => option.trim()).filter(Boolean) }
          : {}),
      })),
      active,
      expiresAt: expiresAt ? new Date(expiresAt).toISOString() : null,
    }

    setSaving(true)
    setFormError(null)
    try {
      const result = formId
        ? await leadFormModel.updateForm(organizationId, formId, request)
        : await leadFormModel.createForm(organizationId, request)
      const savedId = result.id || result.formId || formId
      if (!savedId) throw new Error('The server did not return the saved form ID.')

      setFormId(savedId)
      setIsDirty(false)
      showToast?.(formId ? 'Form changes saved.' : 'Form created.')
      await refreshSavedForms()
    } catch (error) {
      const message = error.message || 'Could not save this form.'
      setFormError(message)
      showToast?.(message, 'error')
    } finally {
      setSaving(false)
    }
  }

  async function deleteForm() {
    if (!organizationId || !formId) return
    if (!window.confirm(`Delete "${formName}"? This cannot be undone.`)) return

    setDeleting(true)
    setFormError(null)
    try {
      await leadFormModel.deleteForm(organizationId, formId)
      startNewForm()
      showToast?.('Form deleted.')
      setBuilderOpen(false)
      setFormId(null)
      await refreshSavedForms()
    } catch (error) {
      const message = error.message || 'Could not delete this form.'
      setFormError(message)
      showToast?.(message, 'error')
    } finally {
      setDeleting(false)
    }
  }

  if (!builderOpen) {
    return <LeadFormsList
      savedForms={savedForms}
      loadingForms={loadingForms}
      formsError={formsError}
      loadingForm={loadingForm}
      updatingFormId={updatingFormId}
      onRetry={refreshSavedForms}
      onCreate={startNewForm}
      onOpen={openSavedForm}
      onToggleActive={toggleFormActive}
    />
  }

  return <LeadFormEditor
    organizationId={organizationId}
    organizationName={organizationName}
    formId={formId}
    formName={formName}
    setFormName={setFormName}
    formTitle={formTitle}
    setFormTitle={setFormTitle}
    fields={fields}
    active={active}
    setActive={setActive}
    expiresAt={expiresAt}
    setExpiresAt={setExpiresAt}
    selectedFieldId={selectedFieldId}
    selectedField={selectedField}
    currentSavedForm={currentSavedForm}
    loadingForms={loadingForms}
    loadingForm={loadingForm}
    formsError={formsError}
    formError={formError}
    refreshSavedForms={refreshSavedForms}
    saving={saving}
    deleting={deleting}
    isDirty={isDirty}
    previewMode={previewMode}
    setPreviewMode={setPreviewMode}
    submitted={submitted}
    setSubmitted={setSubmitted}
    markDirty={markDirty}
    onBack={() => setBuilderOpen(false)}
    saveForm={saveForm}
    deleteForm={deleteForm}
    startNewForm={startNewForm}
    addField={addField}
    setSelectedFieldId={setSelectedFieldId}
    updateSelectedField={updateSelectedField}
    removeSelectedField={removeSelectedField}
  />
}
