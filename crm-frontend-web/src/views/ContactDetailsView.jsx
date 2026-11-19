import { ArrowLeft, CalendarDays, CalendarPlus, ContactRound, MapPin, Plus, RotateCw, X } from 'lucide-react'
import { useEffect, useState } from 'react'

function fullName(contact) {
  return [contact.firstName, contact.lastName].filter(Boolean).join(' ') || 'Unnamed contact'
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

export default function ContactDetailsView({ contact, loading, error, contactAssignees = [], contactAssigneesLoading = false, contactAssigneesError, onLoadContactAssignees, onBack, onRetry }) {
  const [activityModalOpen, setActivityModalOpen] = useState(false)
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
  const otherInfo = contact.otherContactInfo && typeof contact.otherContactInfo === 'object'
    ? Object.entries(contact.otherContactInfo)
    : []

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
      <button className="activity-add-button" type="button" onClick={openActivityModal}><CalendarPlus size={16} /> Add activity</button>
    </section>

    <section className="contact-details-section">
      <h2>Contact information</h2>
      <dl className="contact-details-grid">
        <DetailField label="First name" value={contact.firstName} />
        <DetailField label="Last name" value={contact.lastName} />
        <DetailField label="Title" value={contact.preNameTitle} />
        <DetailField label="Gender" value={contact.gender} />
        <DetailField label="Birth date" value={formatDate(contact.birthDate)} />
        <DetailField label="Email" value={contact.email} />
        <DetailField label="Phone" value={contact.phone} />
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
