import { ArrowLeft, CalendarDays, CalendarPlus, ContactRound, MapPin, Pencil, Plus, RotateCw, Save, X } from 'lucide-react'
import { useEffect, useState } from 'react'
import { CompanyQuickCreateModal } from './ContactCompanyField.jsx'

function fullName(contact) {
  return [contact.preNameTitle, contact.firstName, contact.lastName].filter(Boolean).join(' ') || 'Unnamed contact'
}

function genderOptionValue(value) {
  const normalized = String(value ?? '').trim().toLowerCase()
  if (normalized === 'm' || normalized === 'male') return 'Male'
  if (normalized === 'f' || normalized === 'female') return 'Female'
  return ''
}

function genderDisplayValue(value) {
  return genderOptionValue(value) || value
}

function displayValue(value) {
  if (value === null || value === undefined || value === '') return '—'
  if (typeof value === 'object') return JSON.stringify(value)
  return String(value)
}

function formatDate(value, includeTime = false) {
  if (!value) return '—'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return '—'
  return date.toLocaleString(undefined, includeTime
    ? { dateStyle: 'medium', timeStyle: 'short' }
    : { dateStyle: 'long' })
}

function DetailField({ label, value }) {
  return <div className="contact-detail-field"><dt>{label}</dt><dd>{displayValue(value)}</dd></div>
}

function InlineEditField({ label, value, onSave, type = 'text', options, inputProps = {}, fromValue = (current) => current == null ? '' : String(current), toValue = (draft) => draft.trim() || null, formatValue = displayValue, multiline = false, footerAction = null }) {
  const [editing, setEditing] = useState(false)
  const [draft, setDraft] = useState('')
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState(null)
  const inputValue = fromValue(value)
  const changed = draft !== inputValue

  function startEditing() {
    setDraft(inputValue)
    setError(null)
    setEditing(true)
  }

  async function save(event) {
    event.preventDefault()
    if (!changed || saving) return
    setSaving(true)
    setError(null)
    try {
      await onSave(toValue(draft))
      setEditing(false)
    } catch (saveError) {
      setError(saveError.message || `Could not update ${label.toLowerCase()}.`)
    } finally {
      setSaving(false)
    }
  }

  return <div className="contact-detail-field">
    <dt>{label}</dt>
    <dd>
      {editing
        ? <form className="contact-inline-editor" onSubmit={save}>
          {multiline
            ? <textarea autoFocus rows="4" value={draft} onChange={(event) => setDraft(event.target.value)} {...inputProps} />
            : options
              ? <select autoFocus value={draft} onChange={(event) => setDraft(event.target.value)} {...inputProps}>{options.map(([optionValue, optionLabel]) => <option key={optionValue} value={optionValue}>{optionLabel}</option>)}</select>
              : <input autoFocus type={type} value={draft} onChange={(event) => setDraft(event.target.value)} {...inputProps} />}
          {footerAction}
          <div className="contact-inline-actions">
            {changed && <button className="contact-inline-save" type="submit" disabled={saving || Boolean(inputProps.required && !draft.trim())}><Save size={14} /> {saving ? 'Saving…' : 'Save'}</button>}
            <button className="contact-inline-cancel" type="button" onClick={() => { setEditing(false); setError(null) }} disabled={saving} aria-label={`Cancel editing ${label}`}><X size={15} /></button>
          </div>
          {error && <span className="contact-inline-error" role="alert">{error}</span>}
        </form>
        : <button className="contact-detail-value" type="button" onClick={startEditing} aria-label={`Edit ${label}`} title={`Edit ${label}`}>
          <span>{formatValue(value)}</span><Pencil size={13} aria-hidden="true" />
        </button>}
    </dd>
  </div>
}

const addressFields = [
  ['country', 'Country', 'text', 50],
  ['state', 'State / province', 'text', 50],
  ['city', 'City', 'text', 100],
  ['district', 'District', 'text', 50],
  ['street', 'Street', 'text', 50],
  ['buildingNumber', 'Building number', 'text', 10],
  ['floorNumber', 'Floor number', 'text', 10],
  ['flatNumber', 'Flat number', 'text', 10],
  ['postalCode', 'Postal code', 'text', 20],
  ['latitude', 'Latitude', 'number'],
  ['longitude', 'Longitude', 'number'],
]

function addressRequest(address) {
  return Object.fromEntries(addressFields.map(([field]) => {
    const value = address?.[field]
    return [field, value === '' || value === undefined ? null : value]
  }))
}

function AddressSection({ title, contactId, slot, address, onUpdateContactAddress }) {
  const [adding, setAdding] = useState(false)
  const [draft, setDraft] = useState(Object.fromEntries(addressFields.map(([field]) => [field, ''])))
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState(null)

  async function updateAddress(field, value) {
    const updated = addressRequest({ ...address, [field]: value })
    if (!updated.country?.trim()) throw new Error('Country is required when an address is present.')
    await onUpdateContactAddress(contactId, slot, updated)
  }

  async function createAddress(event) {
    event.preventDefault()
    if (!draft.country.trim()) {
      setError('Country is required when an address is present.')
      return
    }
    setSaving(true)
    setError(null)
    try {
      const values = Object.fromEntries(addressFields.map(([field]) => [field, draft[field] === '' ? null : field === 'latitude' || field === 'longitude' ? Number(draft[field]) : draft[field].trim()]))
      await onUpdateContactAddress(contactId, slot, values)
      setAdding(false)
    } catch (saveError) {
      setError(saveError.message || `Could not add the ${title.toLowerCase()}.`)
    } finally {
      setSaving(false)
    }
  }

  return <section className="contact-details-section">
    <h2><MapPin size={17} /> {title}</h2>
    {address
      ? <dl className="contact-details-grid">{addressFields.map(([field, label, type, maxLength]) => <InlineEditField
        key={field}
        label={label}
        value={address[field]}
        type={type}
        inputProps={maxLength ? { maxLength } : { step: 'any' }}
        fromValue={(value) => value == null ? '' : String(value)}
        toValue={(value) => value.trim() === '' ? null : type === 'number' ? Number(value) : value.trim()}
        onSave={(value) => updateAddress(field, value)}
      />)}</dl>
      : adding
        ? <form className="contact-address-add-form" onSubmit={createAddress}>
          <div className="contact-form-grid">{addressFields.map(([field, label, type, maxLength]) => <label className="contact-field" key={field}><span>{label}{field === 'country' && <small>Required</small>}</span><input type={type} maxLength={maxLength} step={type === 'number' ? 'any' : undefined} value={draft[field]} onChange={(event) => setDraft((current) => ({ ...current, [field]: event.target.value }))} required={field === 'country'} /></label>)}</div>
          {error && <div className="notice error" role="alert">{error}</div>}
          <div className="contact-inline-actions"><button className="contact-inline-save" type="submit" disabled={saving}><Save size={14} /> {saving ? 'Saving…' : 'Save address'}</button><button className="contact-inline-cancel" type="button" onClick={() => { setAdding(false); setError(null) }} disabled={saving}>Cancel</button></div>
        </form>
        : <div className="contact-address-empty"><p className="contact-detail-empty">No address added.</p><button className="contact-inline-add" type="button" onClick={() => setAdding(true)}><Plus size={14} /> Add address</button></div>}
  </section>
}

function otherContactInfoText(otherContactInfo) {
  if (!otherContactInfo || typeof otherContactInfo !== 'object' || Array.isArray(otherContactInfo)) return ''
  return Object.entries(otherContactInfo).map(([label, value]) => {
    const text = typeof value === 'string' ? value : JSON.stringify(value)
    return `${label}: ${text ?? ''}`
  }).join('\n')
}

function parseOtherContactInfo(value) {
  const result = {}
  for (const line of value.split(/\r?\n/).map((item) => item.trim()).filter(Boolean)) {
    const separator = line.indexOf(':')
    if (separator < 1 || !line.slice(separator + 1).trim()) {
      throw new Error('Format other contact information as “Label: value”, one item per line.')
    }
    result[line.slice(0, separator).trim()] = line.slice(separator + 1).trim()
  }
  return result
}

function AddActivityModal({ assignees, assigneesLoading, assigneesError, onLoadAssignees, onClose, onAdd }) {
  useEffect(() => {
    function closeOnEscape(event) {
      if (event.key === 'Escape') onClose()
    }
    window.addEventListener('keydown', closeOnEscape)
    return () => window.removeEventListener('keydown', closeOnEscape)
  }, [onClose])

  return <div className="invite-modal-backdrop" onMouseDown={(event) => { if (event.target === event.currentTarget) onClose() }}>
    <section className="activity-modal" role="dialog" aria-modal="true" aria-labelledby="activity-modal-title">
      <div className="invite-modal-heading">
        <span className="invite-modal-icon"><CalendarPlus size={19} /></span>
        <button className="invite-modal-close" type="button" aria-label="Close activity dialog" onClick={onClose}><X size={19} /></button>
      </div>
      <h2 id="activity-modal-title">Add an activity</h2>
      <p className="invite-modal-description">Schedule a call or meeting for this contact.</p>
      <form className="contact-form" onSubmit={onAdd}>
        <div className="activity-form-grid">
          <label className="contact-field"><span>Activity type</span><select name="type" defaultValue="CALLING" required><option value="CALLING">Calling</option><option value="MEETING">Meeting</option></select></label>
          <label className="contact-field"><span>Date</span><input name="date" type="date" required /></label>
          <label className="contact-field"><span>Time from</span><input name="timeFrom" type="time" required /></label>
          <label className="contact-field"><span>Time to</span><input name="timeTo" type="time" required /></label>
          <label className="contact-field"><span>Priority</span><select name="priority" defaultValue="MEDIUM" required><option value="HIGH">High</option><option value="MEDIUM">Medium</option><option value="LOW">Low</option></select></label>
          <label className="contact-field activity-description-field"><span>Assignee</span><select name="assigneeId" defaultValue="" required disabled={assigneesLoading || assignees.length === 0}><option value="" disabled>{assigneesLoading ? 'Loading organization users…' : 'Select a user'}</option>{assignees.map((user) => <option key={user.userId} value={user.userId}>{user.username || user.email || user.userId}{user.role ? ` · ${user.role.toLowerCase()}` : ''}</option>)}</select></label>
          <label className="contact-field activity-description-field"><span>Description</span><textarea name="description" rows="3" placeholder="Add details about this activity…" /></label>
        </div>
        {assigneesError && <div className="activity-assignee-message error" role="alert"><span>{assigneesError}</span><button type="button" onClick={onLoadAssignees}>Retry</button></div>}
        {!assigneesLoading && !assigneesError && assignees.length === 0 && <p className="activity-assignee-message">No organization users are available.</p>}
        <div className="activity-checkboxes">
          <label><input name="rejectableActivity" type="checkbox" /><span>Rejectable activity</span></label>
          <label><input name="remindContact" type="checkbox" /><span>Remind the contact</span></label>
        </div>
        <div className="invite-modal-actions"><button className="invite-cancel" type="button" onClick={onClose}>Cancel</button><button className="primary-action" type="submit" disabled={assigneesLoading || assignees.length === 0}><Plus size={16} /> Add activity</button></div>
      </form>
    </section>
  </div>
}

function formatActivityDate(value) {
  if (!value) return ''
  const date = new Date(`${value}T00:00:00`)
  return Number.isNaN(date.getTime()) ? value : date.toLocaleDateString(undefined, { dateStyle: 'medium' })
}

function formatActivityTime(value) {
  if (!value) return ''
  const date = new Date(`1970-01-01T${value}:00`)
  return Number.isNaN(date.getTime()) ? value : date.toLocaleTimeString(undefined, { hour: 'numeric', minute: '2-digit' })
}

export default function ContactDetailsView({ contact, loading, error, companies = [], companiesLoading = false, companiesError, onLoadCompanies, onCreateCompany, contactAssignees = [], contactAssigneesLoading = false, contactAssigneesError, onLoadContactAssignees, onPatchContact, onUpdateContactAddress, onBack, onRetry }) {
  const [activityModalOpen, setActivityModalOpen] = useState(false)
  const [companyCreateOpen, setCompanyCreateOpen] = useState(false)
  const [activities, setActivities] = useState([])

  if (loading) {
    return <div className="crm-content contact-detail-screen"><button className="contact-back-button" type="button" onClick={onBack}><ArrowLeft size={17} /> Back to contacts</button><div className="members-loading" role="status">Loading contact…</div></div>
  }

  if (error || !contact) {
    return <div className="crm-content contact-detail-screen">
      <button className="contact-back-button" type="button" onClick={onBack}><ArrowLeft size={17} /> Back to contacts</button>
      <div className="members-error" role="alert"><span>{error || 'Could not load contact details.'}</span><button type="button" onClick={onRetry}><RotateCw size={14} /> Retry</button></div>
    </div>
  }

  const name = fullName(contact)
  const notes = Array.isArray(contact.notes) ? contact.notes.filter((note) => typeof note === 'string' && note.trim()) : []
  const companyName = contact.companyName
    || contact.company?.name
    || companies.find((company) => company.id === (contact.companyId ?? contact.company?.id))?.name
    || (contact.companyId || contact.company?.id ? 'Company' : null)
  const companyId = contact.companyId ?? contact.company?.id ?? ''
  const companyOptionsForContact = [...companies]
  if (companyId && !companyOptionsForContact.some((company) => company.id === companyId)) {
    companyOptionsForContact.push({ id: companyId, name: companyName || 'Current company' })
  }

  function openActivityModal() {
    setActivityModalOpen(true)
    if (!contactAssigneesLoading) onLoadContactAssignees()
  }

  function addActivity(event) {
    event.preventDefault()
    const data = new FormData(event.currentTarget)
    const assigneeId = data.get('assigneeId')
    const assignee = contactAssignees.find((user) => user.userId === assigneeId)
    const activity = {
      id: `${Date.now()}-${Math.random()}`,
      type: data.get('type'),
      date: data.get('date'),
      timeFrom: data.get('timeFrom'),
      timeTo: data.get('timeTo'),
      priority: data.get('priority'),
      description: String(data.get('description') || '').trim(),
      rejectableActivity: data.get('rejectableActivity') === 'on',
      remindContact: data.get('remindContact') === 'on',
      assigneeId,
      assigneeName: assignee?.username || assignee?.email || assigneeId,
    }
    setActivities((current) => [activity, ...current])
    setActivityModalOpen(false)
  }

  return <div className="crm-content contact-detail-screen">
    <button className="contact-back-button" type="button" onClick={onBack}><ArrowLeft size={17} /> Back to contacts</button>

    <section className="contact-profile-header">
      <span className="contact-profile-avatar"><ContactRound size={23} /></span>
      <div className="contact-profile-copy"><div className="eyebrow">CONTACT DETAILS</div><h1>{name}</h1><p>{[contact.jobTitle, contact.companyName].filter(Boolean).join(' · ') || 'Contact'}</p></div>
    </section>

    <section className="contact-details-section">
      <h2>Contact information</h2>
      <dl className="contact-details-grid">
        <InlineEditField label="First name" value={contact.firstName} inputProps={{ maxLength: 50, autoComplete: 'given-name' }} onSave={(value) => onPatchContact(contact.id, '/firstName', value)} />
        <InlineEditField label="Last name" value={contact.lastName} inputProps={{ maxLength: 50, autoComplete: 'family-name', required: true }} toValue={(value) => value.trim()} onSave={(value) => onPatchContact(contact.id, '/lastName', value)} />
        <InlineEditField label="Title" value={contact.preNameTitle} inputProps={{ maxLength: 20, autoComplete: 'honorific-prefix' }} onSave={(value) => onPatchContact(contact.id, '/preNameTitle', value)} />
        <InlineEditField label="Job title" value={contact.jobTitle} inputProps={{ maxLength: 100, autoComplete: 'organization-title' }} onSave={(value) => onPatchContact(contact.id, '/jobTitle', value)} />
        <InlineEditField label="Gender" value={contact.gender} options={[[ '', 'Select gender' ], [ 'Male', 'Male' ], [ 'Female', 'Female' ]]} fromValue={genderOptionValue} toValue={(value) => value || null} formatValue={(value) => displayValue(genderDisplayValue(value))} onSave={(value) => onPatchContact(contact.id, '/gender', value)} />
        <InlineEditField label="Birth date" value={contact.birthDate} type="date" fromValue={(value) => value ? String(value).slice(0, 10) : ''} toValue={(value) => value ? `${value}T00:00:00Z` : null} formatValue={formatDate} onSave={(value) => onPatchContact(contact.id, '/birthDate', value)} />
        <InlineEditField label="Email" value={contact.email} type="email" inputProps={{ maxLength: 100, autoComplete: 'email' }} onSave={(value) => onPatchContact(contact.id, '/email', value)} />
        <InlineEditField label="Phone" value={contact.phone} type="tel" inputProps={{ maxLength: 40, autoComplete: 'tel' }} onSave={(value) => onPatchContact(contact.id, '/phone', value)} />
        <InlineEditField label="Company" value={companyId} options={[[ '', 'No company' ], ...companyOptionsForContact.map((company) => [company.id, company.name])]} inputProps={{ onFocus: () => { if (!companies.length && !companiesLoading) onLoadCompanies?.() } }} formatValue={() => displayValue(companyName)} toValue={(value) => value || null} onSave={(value) => onPatchContact(contact.id, '/companyId', value)} footerAction={onCreateCompany && <button className="contact-inline-add" type="button" onClick={() => setCompanyCreateOpen(true)}><Plus size={14} /> Create company</button>} />
        <DetailField label="Created by" value={contact.createdByUsername || contact.createdBy} />
        <DetailField label="Created at" value={formatDate(contact.createdAt, true)} />
      </dl>
      {companiesError && <p className="contact-company-error" role="alert">{companiesError} <button className="contact-company-retry" type="button" onClick={onLoadCompanies}>Retry</button></p>}
    </section>

    <section className="contact-details-section">
      <div className="contact-activities-heading">
        <h2><CalendarDays size={17} /> Activities</h2>
        <button className="contact-inline-add" type="button" onClick={openActivityModal}><Plus size={14} /> Add activity</button>
      </div>
      {activities.length
        ? <ul className="contact-activity-list">{activities.map((activity) => <li key={activity.id}>
          <span className={`contact-activity-type ${activity.type.toLowerCase()}`}>{activity.type === 'CALLING' ? 'Calling' : 'Meeting'}</span>
          <span className="contact-activity-date">{formatActivityDate(activity.date)}</span>
          <span className="contact-activity-time">{formatActivityTime(activity.timeFrom)} – {formatActivityTime(activity.timeTo)}</span>
          <span className={`contact-activity-priority ${activity.priority.toLowerCase()}`}>{activity.priority}</span>
          {activity.description && <span className="contact-activity-description">{activity.description}</span>}
          <span className="contact-activity-assignee">Assigned to {activity.assigneeName}</span>
          {(activity.rejectableActivity || activity.remindContact) && <span className="contact-activity-options">{activity.rejectableActivity && <small>Rejectable activity</small>}{activity.remindContact && <small>Reminder</small>}</span>}
        </li>)}</ul>
        : <p className="contact-detail-empty">No activities added yet.</p>}
    </section>

    <div className="contact-address-sections">
      <AddressSection title="Primary address" contactId={contact.id} slot="primary" address={contact.primaryAddress} onUpdateContactAddress={onUpdateContactAddress} />
      <AddressSection title="Secondary address" contactId={contact.id} slot="secondary" address={contact.secondaryAddress} onUpdateContactAddress={onUpdateContactAddress} />
    </div>

    <section className="contact-details-section">
      <h2>Notes</h2>
      <dl className="contact-details-grid"><InlineEditField label="Notes" value={notes.join('\n')} multiline formatValue={(value) => value || 'No notes added.'} toValue={(value) => value.split(/\r?\n/).map((note) => note.trim()).filter(Boolean)} onSave={(value) => onPatchContact(contact.id, '/notes', value)} /></dl>
    </section>

    <section className="contact-details-section">
      <h2>Other contact information</h2>
      <dl className="contact-details-grid"><InlineEditField label="Additional information" value={otherContactInfoText(contact.otherContactInfo)} multiline formatValue={(value) => value || 'No additional contact information.'} toValue={(value) => { const result = parseOtherContactInfo(value); return Object.keys(result).length ? result : null }} onSave={(value) => onPatchContact(contact.id, '/otherContactInfo', value)} /></dl>
    </section>
    {activityModalOpen && <AddActivityModal assignees={contactAssignees} assigneesLoading={contactAssigneesLoading} assigneesError={contactAssigneesError} onLoadAssignees={onLoadContactAssignees} onClose={() => setActivityModalOpen(false)} onAdd={addActivity} />}
    {companyCreateOpen && <CompanyQuickCreateModal
      onClose={() => setCompanyCreateOpen(false)}
      onCreate={async (company) => {
        const createdCompany = await onCreateCompany(company)
        await onPatchContact(contact.id, '/companyId', createdCompany.id)
      }}
    />}
  </div>
}
