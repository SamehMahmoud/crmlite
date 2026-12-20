import { useEffect, useState } from 'react'
import { ArrowLeft, ArrowRight, BadgeCheck, CircleDot, Globe2, History, Mail, Phone, Target } from 'lucide-react'

const statusLabels = {
  NEW: 'New',
  CONTACTED: 'Contacted',
  QUALIFIED: 'Qualified',
  DISQUALIFIED: 'Disqualified',
  CONVERTED: 'Converted',
}

const changeableStatuses = Object.entries(statusLabels).filter(([status]) => status !== 'CONVERTED')

function displayValue(value) {
  if (value === null || value === undefined || value === '') return '—'
  if (typeof value === 'object') return JSON.stringify(value)
  return String(value)
}

function formatDate(value) {
  if (!value) return '—'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return '—'
  return date.toLocaleString(undefined, { dateStyle: 'medium', timeStyle: 'short' })
}

function statusLabel(status) {
  return statusLabels[status] || status || 'Unknown'
}

function DetailField({ label, value }) {
  return <div className="contact-detail-field"><dt>{label}</dt><dd>{displayValue(value)}</dd></div>
}

function LinkField({ label, href, value, icon: Icon, external = false }) {
  return <div className="contact-detail-field"><dt>{label}</dt><dd>{href ? <a href={href} target={external ? '_blank' : undefined} rel={external ? 'noreferrer' : undefined}><Icon size={14} /> {value}</a> : '—'}</dd></div>
}

function LeadStatus({ status }) {
  const Icon = status === 'QUALIFIED' || status === 'CONVERTED' ? BadgeCheck : CircleDot
  const label = status ? status.replaceAll('_', ' ').toLowerCase().replace(/\b\w/g, (character) => character.toUpperCase()) : 'Unknown'
  return <span className={`lead-status ${(status || 'unknown').toLowerCase()}`}><Icon size={14} />{label}</span>
}

export default function LeadDetailsView({ lead, loading, error, statusHistory, statusHistoryPage, statusHistoryLoading, statusHistoryError, statusSaving, onChangeStatus, onHistoryPage, onBack, onRetry }) {
  const [nextStatus, setNextStatus] = useState('')
  const [statusUpdateError, setStatusUpdateError] = useState(null)

  useEffect(() => {
    setNextStatus('')
    setStatusUpdateError(null)
  }, [lead?.id, lead?.status])

  if (loading) {
    return <div className="crm-content contact-detail-screen lead-detail-screen">
      <button className="contact-back-button" type="button" onClick={onBack}><ArrowLeft size={17} /> Back to leads</button>
      <div className="members-loading" role="status">Loading lead details…</div>
    </div>
  }

  if (error || !lead) {
    return <div className="crm-content contact-detail-screen lead-detail-screen">
      <button className="contact-back-button" type="button" onClick={onBack}><ArrowLeft size={17} /> Back to leads</button>
      <div className="members-error" role="alert"><span>{error || 'Could not load lead details.'}</span><button type="button" onClick={onRetry}>Retry</button></div>
    </div>
  }

  const name = lead.name || 'Unnamed lead'
  const extraFields = lead.extraFields && typeof lead.extraFields === 'object' && !Array.isArray(lead.extraFields)
    ? Object.entries(lead.extraFields)
    : []
  const websiteHref = lead.website && (/^https?:\/\//i.test(lead.website) ? lead.website : `https://${lead.website}`)

  return <div className="crm-content contact-detail-screen lead-detail-screen">
    <button className="contact-back-button" type="button" onClick={onBack}><ArrowLeft size={17} /> Back to leads</button>

    <section className="contact-profile-header">
      <span className="contact-profile-avatar"><Target size={23} /></span>
      <div className="contact-profile-copy"><div className="eyebrow">LEAD DETAILS</div><h1>{name}</h1><p>{[lead.jobTitle, lead.companyName].filter(Boolean).join(' · ') || 'Lead'}</p></div>
      <LeadStatus status={lead.status} />
    </section>

    <section className="contact-details-section lead-status-management" aria-labelledby="lead-status-management-title">
      <h2 id="lead-status-management-title">Manage status</h2>
      <p className="lead-status-help">Update the lead’s place in your pipeline. Converted is reserved for a future conversion workflow.</p>
      <div className="lead-status-controls">
        <label htmlFor="lead-next-status">Move to</label>
        <select id="lead-next-status" value={nextStatus} disabled={statusSaving} onChange={(event) => { setNextStatus(event.target.value); setStatusUpdateError(null) }}>
          <option value="">Choose a status</option>
          {changeableStatuses.map(([value, label]) => <option value={value} key={value}>{label}</option>)}
        </select>
        <button type="button" className="lead-status-update" disabled={!nextStatus || nextStatus === lead.status || statusSaving} onClick={async () => {
          setStatusUpdateError(null)
          try {
            await onChangeStatus(lead.id, nextStatus)
            setNextStatus('')
          } catch (updateError) {
            setStatusUpdateError(updateError.message || 'Could not update the lead status.')
          }
        }}>{statusSaving ? 'Updating…' : 'Update status'}</button>
      </div>
      {nextStatus === lead.status && <p className="lead-status-inline-note">Choose a different status to make a change.</p>}
      {statusUpdateError && <p className="lead-status-error" role="alert">{statusUpdateError}</p>}
    </section>

    <section className="contact-details-section lead-status-history" aria-labelledby="lead-status-history-title">
      <div className="lead-status-history-heading"><h2 id="lead-status-history-title"><History size={18} /> Status history</h2>{statusHistoryPage?.totalElements > 0 && <span>{statusHistoryPage.totalElements} {statusHistoryPage.totalElements === 1 ? 'change' : 'changes'}</span>}</div>
      {statusHistoryError && <div className="members-error" role="alert"><span>{statusHistoryError}</span><button type="button" onClick={() => onHistoryPage(statusHistoryPage?.page || 0)}>Retry</button></div>}
      {statusHistoryLoading
        ? <div className="members-loading" role="status">Loading status history…</div>
        : !statusHistoryError && statusHistory?.length
          ? <ol className="lead-status-history-list">{statusHistory.map((entry) => <li key={entry.id}>
            <span className="lead-status-history-marker"><CircleDot size={15} /></span>
            <div className="lead-status-history-copy">
              <strong>{entry.oldStatus ? statusLabel(entry.oldStatus) : 'Initial status'} <ArrowRight size={14} /> {statusLabel(entry.newStatus)}</strong>
              <span>{formatDate(entry.changedAt)}{entry.changedBy ? ` · Changed by ${entry.changedBy}` : ' · Actor unavailable'}</span>
            </div>
          </li>)}</ol>
          : !statusHistoryError && <p className="contact-detail-empty">No status changes have been recorded for this lead yet.</p>}
      {!statusHistoryLoading && !statusHistoryError && statusHistoryPage?.totalPages > 1 && <div className="contacts-pagination lead-history-pagination"><button type="button" disabled={!statusHistoryPage.hasPrevious} onClick={() => onHistoryPage(statusHistoryPage.page - 1)}>Previous</button><span>Page {statusHistoryPage.page + 1} of {statusHistoryPage.totalPages}</span><button type="button" disabled={!statusHistoryPage.hasNext} onClick={() => onHistoryPage(statusHistoryPage.page + 1)}>Next</button></div>}
    </section>

    <section className="contact-details-section">
      <h2>Lead information</h2>
      <dl className="contact-details-grid">
        <DetailField label="Name" value={lead.name} />
        <DetailField label="Job title" value={lead.jobTitle} />
        <DetailField label="Company" value={lead.companyName} />
        <LinkField label="Email" href={lead.email ? `mailto:${lead.email}` : null} value={lead.email} icon={Mail} />
        <LinkField label="Phone" href={lead.phone ? `tel:${lead.phone.replace(/[^\d+*#,;]/g, '')}` : null} value={lead.phone} icon={Phone} />
        <LinkField label="Website" href={websiteHref} value={lead.website} icon={Globe2} external />
        <DetailField label="Status" value={lead.status} />
        <DetailField label="Lead source" value={lead.leadSource?.name} />
        <DetailField label="Budget" value={lead.budget} />
        <DetailField label="Created by" value={lead.createdByUsername || lead.createdBy} />
        <DetailField label="Created at" value={formatDate(lead.createdAt)} />
        <DetailField label="Assignee" value={lead.assigneeUsername || lead.assigneeUserId} />
      </dl>
    </section>

    <section className="contact-details-section">
      <h2>Additional fields</h2>
      {extraFields.length
        ? <dl className="contact-details-grid">{extraFields.map(([label, value]) => <DetailField key={label} label={label} value={value} />)}</dl>
        : <p className="contact-detail-empty">No additional fields.</p>}
    </section>
  </div>
}
