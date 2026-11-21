import { ArrowLeft, CalendarDays, CalendarPlus, ContactRound, MapPin, Pencil, Plus, RotateCw, Save, X } from 'lucide-react'
import { useEffect, useState } from 'react'
import ContactCompanyField from './ContactCompanyField.jsx'

function fullName(contact) {
  return [contact.firstName, contact.lastName].filter(Boolean).join(' ') || 'Unnamed contact'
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

function AddressSection({ title, address }) {
  const fields = [
    ['Country', address?.country],
    ['State / province', address?.state],
    ['City', address?.city],
    ['District', address?.district],
    ['Street', address?.street],
    ['Building number', address?.buildingNumber],
    ['Floor number', address?.floorNumber],
    ['Flat number', address?.flatNumber],
    ['Postal code', address?.postalCode],
    ['Latitude', address?.latitude],
    ['Longitude', address?.longitude],
  ]

  return <section className="contact-details-section">
    <h2><MapPin size={17} /> {title}</h2>
    {address
      ? <dl className="contact-details-grid">{fields.map(([label, value]) => <DetailField key={label} label={label} value={value} />)}</dl>
      : <p className="contact-detail-empty">No address added.</p>}
  </section>
}

const addressInputFields = [
  ['country', 'Country', 50],
  ['state', 'State / province', 50],
  ['city', 'City', 100],
  ['district', 'District', 50],
  ['street', 'Street', 50],
  ['buildingNumber', 'Building number', 10],
  ['floorNumber', 'Floor number', 10],
  ['flatNumber', 'Flat number', 10],
  ['postalCode', 'Postal code', 20],
]

function AddressEditorFields({ title, prefix, address, disabled }) {
  return <fieldset className="contact-form-section" disabled={disabled}>
    <legend>{title}</legend>
    <div className="contact-form-grid">
      {addressInputFields.map(([name, label, maxLength]) => <label className="contact-field" key={name}>
        <span>{label}{name === 'country' && <small>Required if address is filled</small>}</span>
        <input name={`${prefix}.${name}`} maxLength={maxLength} defaultValue={address?.[name] ?? ''} />
      </label>)}
      <label className="contact-field"><span>Latitude</span><input name={`${prefix}.latitude`} type="number" step="any" defaultValue={address?.latitude ?? ''} /></label>
      <label className="contact-field"><span>Longitude</span><input name={`${prefix}.longitude`} type="number" step="any" defaultValue={address?.longitude ?? ''} /></label>
    </div>
  </fieldset>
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

function createAddressValue(data, prefix, currentAddress) {
  const fields = [...addressInputFields.map(([name]) => name), 'latitude', 'longitude']
  const values = Object.fromEntries(fields.map((field) => [field, String(data.get(`${prefix}.${field}`) || '').trim()]))
  const hasValues = Object.values(values).some(Boolean)
  if (!currentAddress && !hasValues) return undefined
  if (currentAddress && !hasValues) return null
  if (!values.country) {
    throw new Error(`Add a country to the ${prefix === 'primaryAddress' ? 'primary' : 'secondary'} address.`)
  }

  const changed = fields.some((field) => {
    const current = currentAddress?.[field] === null || currentAddress?.[field] === undefined
      ? ''
      : String(currentAddress[field])
    return values[field] !== current
  })
  if (!changed) return undefined

  return Object.fromEntries(fields.map((field) => [
    field,
    values[field] === '' ? null : ['latitude', 'longitude'].includes(field) ? Number(values[field]) : values[field],
  ]))
}

function ContactEditView({ contact, companies, companiesLoading, companiesError, onLoadCompanies, onCreateCompany, onCancel, onSave, onSaveAddress }) {
  const [savingSection, setSavingSection] = useState(null)
  const [formErrors, setFormErrors] = useState({})
  const [savedSections, setSavedSections] = useState({})
  const companyIdFromContact = contact.companyId ?? contact.company?.id ?? ''
  const companyFromContact = companyIdFromContact
    ? {
      id: companyIdFromContact,
      name: contact.company?.name
        || contact.companyName
        || companies.find((company) => company.id === companyIdFromContact)?.name
        || 'Current company',
    }
    : null
  const [companyId, setCompanyId] = useState(companyIdFromContact)
  const busySaving = Boolean(savingSection)
  const currentGenderValue = genderOptionValue(contact.gender)
  const currentGenderIsKnown = Boolean(currentGenderValue)

  async function saveSection(section, save) {
    setSavingSection(section)
    setFormErrors((current) => ({ ...current, [section]: null }))
    setSavedSections((current) => ({ ...current, [section]: null }))
    try {
      await save()
      setSavedSections((current) => ({ ...current, [section]: 'Saved.' }))
    } catch (error) {
      setFormErrors((current) => ({ ...current, [section]: error.message || 'Could not save these changes.' }))
    } finally {
      setSavingSection(null)
    }
  }

  function submitContactInformation(event) {
    event.preventDefault()
    const data = new FormData(event.currentTarget)
    let otherContactInfo
    try {
      otherContactInfo = parseOtherContactInfo(String(data.get('otherContactInfo') || ''))
    } catch (error) {
      setFormErrors((current) => ({ ...current, contact: error.message }))
      return
    }
    const notes = String(data.get('notes') || '').split(/\r?\n/).map((note) => note.trim()).filter(Boolean)
    const selectedGender = String(data.get('gender') || '')
    const unknownExistingGender = contact.gender && !currentGenderIsKnown ? contact.gender : null
    const payload = {
      firstName: String(data.get('firstName') || '').trim() || null,
      lastName: String(data.get('lastName') || '').trim(),
      preNameTitle: String(data.get('preNameTitle') || '').trim() || null,
      gender: selectedGender || unknownExistingGender,
      birthDate: data.get('birthDate') ? `${data.get('birthDate')}T00:00:00Z` : null,
      companyId: String(data.get('companyId') || '').trim() || null,
      email: String(data.get('email') || '').trim() || null,
      phone: String(data.get('phone') || '').trim() || null,
      otherContactInfo: Object.keys(otherContactInfo).length ? otherContactInfo : null,
      notes,
    }
    void saveSection('contact', () => onSave(contact.id, payload))
  }

  function submitAddress(event, slot, prefix) {
    event.preventDefault()
    let address
    try {
      address = createAddressValue(new FormData(event.currentTarget), prefix, contact[prefix])
    } catch (error) {
      setFormErrors((current) => ({ ...current, [slot]: error.message }))
      return
    }
    if (address === undefined) {
      setFormErrors((current) => ({ ...current, [slot]: null }))
      setSavedSections((current) => ({ ...current, [slot]: 'No changes to save.' }))
      return
    }
    void saveSection(slot, () => onSaveAddress(contact.id, slot, address))
  }

  function saveControls(section, showCancelEdit = false) {
    return <>
      {formErrors[section] && <div role="alert" className="notice error contact-create-error">{formErrors[section]}</div>}
      {savedSections[section] && <p className="contact-save-status" role="status">{savedSections[section]}</p>}
      <div className="contact-create-actions">{showCancelEdit && <button className="invite-cancel" type="button" onClick={onCancel} disabled={busySaving}>Cancel edit</button>}<button className="primary-action" type="submit" disabled={busySaving}><Save size={16} /> {savingSection === section ? 'Saving…' : 'Save changes'}</button></div>
    </>
  }

  return <div className="crm-content contact-create-screen contact-edit-screen">
    <button className="contact-back-button" type="button" onClick={onCancel} disabled={busySaving}><ArrowLeft size={17} /> Back to contact</button>
    <header className="contact-create-heading">
      <div className="eyebrow"><ContactRound size={14} /> CONTACTS</div>
      <h1>Edit contact</h1>
      <p>Save contact information and each address separately.</p>
    </header>
    <div className="contact-create-form">
      <form className="contact-info-form" onSubmit={submitContactInformation}>
        <section className="contact-create-panel" aria-labelledby="edit-contact-info-title">
          <div className="contact-create-panel-heading"><h2 id="edit-contact-info-title">Contact information</h2><p>Update the person's name and ways to reach them.</p></div>
          <fieldset className="contact-edit-fields" disabled={busySaving}>
            <div className="contact-form-grid">
              <label className="contact-field"><span>First name</span><input name="firstName" maxLength="50" autoComplete="given-name" defaultValue={contact.firstName ?? ''} /></label>
              <label className="contact-field"><span>Last name</span><input name="lastName" maxLength="50" autoComplete="family-name" defaultValue={contact.lastName ?? ''} required /></label>
              <label className="contact-field"><span>Title</span><input name="preNameTitle" maxLength="20" autoComplete="honorific-prefix" defaultValue={contact.preNameTitle ?? ''} /></label>
              <label className="contact-field"><span>Gender <small>{currentGenderIsKnown || !contact.gender ? 'Optional' : 'Choose Male or Female to replace the saved value'}</small></span><select name="gender" defaultValue={currentGenderValue}>
                <option value="">Select gender</option>
                <option value="Male">Male</option>
                <option value="Female">Female</option>
              </select></label>
              <label className="contact-field"><span>Birth date</span><input name="birthDate" type="date" defaultValue={contact.birthDate ? String(contact.birthDate).slice(0, 10) : ''} /></label>
              <label className="contact-field"><span>Email</span><input name="email" type="email" maxLength="100" autoComplete="email" defaultValue={contact.email ?? ''} /></label>
              <label className="contact-field"><span>Phone</span><input name="phone" type="tel" maxLength="40" autoComplete="tel" defaultValue={contact.phone ?? ''} /></label>
              <ContactCompanyField companies={companies} selectedCompany={companyFromContact} loading={companiesLoading} error={companiesError} value={companyId} disabled={busySaving} onChange={setCompanyId} onLoadCompanies={onLoadCompanies} onCreateCompany={onCreateCompany} />
            </div>
          </fieldset>
        </section>
        <section className="contact-create-panel" aria-labelledby="edit-contact-extra-title">
          <div className="contact-create-panel-heading"><h2 id="edit-contact-extra-title">Additional details</h2><p>These details are saved with the Contact information button below.</p></div>
          <fieldset className="contact-edit-fields" disabled={busySaving}>
            <div className="contact-create-extras-grid">
              <label className="contact-field"><span>Other contact information <small>One item per line: Label: value</small></span><textarea name="otherContactInfo" rows="4" defaultValue={otherContactInfoText(contact.otherContactInfo)} placeholder={'LinkedIn: https://…\nWork email: name@company.com'} /></label>
              <label className="contact-field"><span>Notes <small>One note per line</small></span><textarea name="notes" rows="4" defaultValue={Array.isArray(contact.notes) ? contact.notes.join('\n') : ''} placeholder="Add context or follow-ups…" /></label>
            </div>
          </fieldset>
        </section>
        {saveControls('contact', true)}
      </form>
      <section className="contact-create-panel" aria-labelledby="edit-contact-address-title">
        <div className="contact-create-panel-heading"><h2 id="edit-contact-address-title">Addresses</h2><p>Save each address separately. Add a country when entering address details.</p></div>
        <div className="contact-address-sections">
          <form className="contact-address-editor" onSubmit={(event) => submitAddress(event, 'primary', 'primaryAddress')}>
            <AddressEditorFields title="Primary address" prefix="primaryAddress" address={contact.primaryAddress} disabled={busySaving} />
            {saveControls('primary')}
          </form>
          <form className="contact-address-editor" onSubmit={(event) => submitAddress(event, 'secondary', 'secondaryAddress')}>
            <AddressEditorFields title="Secondary address" prefix="secondaryAddress" address={contact.secondaryAddress} disabled={busySaving} />
            {saveControls('secondary')}
          </form>
        </div>
      </section>
    </div>
  </div>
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

export default function ContactDetailsView({ contact, loading, error, companies = [], companiesLoading = false, companiesError, onLoadCompanies, onCreateCompany, contactAssignees = [], contactAssigneesLoading = false, contactAssigneesError, onLoadContactAssignees, onUpdateContact, onUpdateContactAddress, onBack, onRetry }) {
  const [activityModalOpen, setActivityModalOpen] = useState(false)
  const [activities, setActivities] = useState([])
  const [editing, setEditing] = useState(false)

  if (loading) {
    return <div className="crm-content contact-detail-screen"><button className="contact-back-button" type="button" onClick={onBack}><ArrowLeft size={17} /> Back to contacts</button><div className="members-loading" role="status">Loading contact…</div></div>
  }

  if (error || !contact) {
    return <div className="crm-content contact-detail-screen">
      <button className="contact-back-button" type="button" onClick={onBack}><ArrowLeft size={17} /> Back to contacts</button>
      <div className="members-error" role="alert"><span>{error || 'Could not load contact details.'}</span><button type="button" onClick={onRetry}><RotateCw size={14} /> Retry</button></div>
    </div>
  }

  if (editing) {
    return <ContactEditView contact={contact} companies={companies} companiesLoading={companiesLoading} companiesError={companiesError} onLoadCompanies={onLoadCompanies} onCreateCompany={onCreateCompany} onSave={onUpdateContact} onSaveAddress={onUpdateContactAddress} onCancel={() => setEditing(false)} />
  }

  const name = fullName(contact)
  const notes = Array.isArray(contact.notes) ? contact.notes.filter((note) => typeof note === 'string' && note.trim()) : []
  const otherInfo = contact.otherContactInfo && typeof contact.otherContactInfo === 'object'
    ? Object.entries(contact.otherContactInfo)
    : []
  const companyName = contact.companyName
    || contact.company?.name
    || companies.find((company) => company.id === (contact.companyId ?? contact.company?.id))?.name
    || (contact.companyId || contact.company?.id ? 'Company' : null)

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
      <div className="contact-profile-copy"><div className="eyebrow">CONTACT DETAILS</div><h1>{name}</h1><p>{contact.preNameTitle || 'Contact'}</p></div>
      <div className="contact-profile-actions">
        <button className="contact-edit-button" type="button" onClick={() => setEditing(true)}><Pencil size={16} /> Edit contact</button>
        <button className="activity-add-button" type="button" onClick={openActivityModal}><CalendarPlus size={16} /> Add activity</button>
      </div>
    </section>

    <section className="contact-details-section">
      <h2>Contact information</h2>
      <dl className="contact-details-grid">
        <DetailField label="First name" value={contact.firstName} />
        <DetailField label="Last name" value={contact.lastName} />
        <DetailField label="Title" value={contact.preNameTitle} />
        <DetailField label="Gender" value={genderDisplayValue(contact.gender)} />
        <DetailField label="Birth date" value={formatDate(contact.birthDate)} />
        <DetailField label="Email" value={contact.email} />
        <DetailField label="Phone" value={contact.phone} />
        <DetailField label="Company" value={companyName} />
        <DetailField label="Created by" value={contact.createdBy} />
        <DetailField label="Created at" value={formatDate(contact.createdAt, true)} />
      </dl>
    </section>

    <section className="contact-details-section">
      <div className="contact-activities-heading"><h2><CalendarDays size={17} /> Activities</h2></div>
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
      <AddressSection title="Primary address" address={contact.primaryAddress} />
      <AddressSection title="Secondary address" address={contact.secondaryAddress} />
    </div>

    <section className="contact-details-section">
      <h2>Notes</h2>
      {notes.length
        ? <ul className="contact-detail-notes">{notes.map((note, index) => <li key={`${contact.id}-detail-note-${index}`}>{note}</li>)}</ul>
        : <p className="contact-detail-empty">No notes added.</p>}
    </section>

    <section className="contact-details-section">
      <h2>Other contact information</h2>
      {otherInfo.length
        ? <dl className="contact-details-grid">{otherInfo.map(([label, value]) => <DetailField key={label} label={label} value={value} />)}</dl>
        : <p className="contact-detail-empty">No additional contact information.</p>}
    </section>
    {activityModalOpen && <AddActivityModal assignees={contactAssignees} assigneesLoading={contactAssigneesLoading} assigneesError={contactAssigneesError} onLoadAssignees={onLoadContactAssignees} onClose={() => setActivityModalOpen(false)} onAdd={addActivity} />}
  </div>
}
