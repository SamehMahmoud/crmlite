import { ArrowLeft, BadgeCheck, CircleDot, Globe2, Mail, Phone, Target } from 'lucide-react'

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

export default function LeadDetailsView({ lead, loading, error, onBack, onRetry }) {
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
        <DetailField label="Source" value={lead.leadSourceName} />
        <DetailField label="Source type" value={lead.leadSourceType} />
        <DetailField label="Budget" value={lead.budget} />
        <DetailField label="Created by" value={lead.createdByUsername || lead.createdBy} />
        <DetailField label="Created at" value={formatDate(lead.createdAt)} />
        <DetailField label="Assignee" value={lead.assigneeUsername || lead.assigneeUserId} />
        <DetailField label="Lead source ID" value={lead.leadSourceId} />
        <DetailField label="Lead ID" value={lead.id} />
        <DetailField label="Organization ID" value={lead.orgId} />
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
