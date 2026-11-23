import { useMemo, useState } from 'react'
import { BadgeCheck, CircleDot, Globe2, Mail, Phone, Search, Target, UserRound } from 'lucide-react'

const statusLabels = {
  NEW: 'New',
  CONTACTED: 'Contacted',
  QUALIFIED: 'Qualified',
  DISQUALIFIED: 'Disqualified',
  CONVERTED: 'Converted',
}

const sourceLabels = {
  MANUAL: 'Manual entry',
  LANDING_PAGE: 'Landing page',
  API: 'API',
  IMPORT: 'Import',
}

function LeadStatus({ status }) {
  const Icon = status === 'QUALIFIED' || status === 'CONVERTED' ? BadgeCheck : CircleDot
  const label = statusLabels[status] || status || 'Unknown'
  return <span className={`lead-status ${(status || 'unknown').toLowerCase()}`}><Icon size={14} />{label}</span>
}

function formatDate(value) {
  if (!value) return '—'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return '—'
  return new Intl.DateTimeFormat(undefined, { month: 'short', day: 'numeric', year: 'numeric' }).format(date)
}

function summaryTotal(summaries, fallback) {
  return summaries.length
    ? summaries.reduce((total, summary) => total + Number(summary.total || 0), 0)
    : fallback
}

export default function LeadsView({ organization, leads, pageInfo, summaries, loading, error, summaryError, onPage, onReload }) {
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState('ALL')

  const filteredLeads = useMemo(() => {
    const normalizedSearch = search.trim().toLowerCase()
    return leads.filter((lead) => {
      const matchesStatus = statusFilter === 'ALL' || lead.status === statusFilter
      const searchableText = [
        lead.name,
        lead.jobTitle,
        lead.companyName,
        lead.email,
        lead.phone,
        lead.website,
        sourceLabels[lead.sourceType],
      ].filter(Boolean).join(' ').toLowerCase()
      return matchesStatus && (!normalizedSearch || searchableText.includes(normalizedSearch))
    })
  }, [leads, search, statusFilter])

  const summaryByStatus = new Map(summaries.map(({ status, total }) => [status, Number(total) || 0]))
  const totalLeads = summaryTotal(summaries, pageInfo?.totalElements || leads.length)
  const newCount = summaryByStatus.get('NEW') || 0
  const inProgressCount = (summaryByStatus.get('CONTACTED') || 0) + (summaryByStatus.get('QUALIFIED') || 0)
  const convertedCount = summaryByStatus.get('CONVERTED') || 0
  const currentPage = pageInfo?.page || 0
  const totalPages = pageInfo?.totalPages || 0

  return <div className="crm-content leads-page">
    <div className="dashboard-heading leads-heading">
      <div>
        <div className="eyebrow"><UserRound size={14} /> SALES PIPELINE</div>
        <h1>Leads</h1>
        <p>Keep track of new opportunities for {organization?.name || 'your organization'}.</p>
      </div>
    </div>

    {summaryError && <div className="members-error" role="alert"><span>{summaryError}</span><button type="button" onClick={onReload}>Retry</button></div>}

    <section className="leads-metrics" aria-label="Lead summary">
      <article className="leads-metric-card"><span className="leads-metric-icon total"><UserRound size={18} /></span><div><small>Total leads</small><strong>{loading ? '—' : totalLeads}</strong><span>Across all statuses</span></div></article>
      <article className="leads-metric-card"><span className="leads-metric-icon new"><CircleDot size={18} /></span><div><small>New</small><strong>{loading ? '—' : newCount}</strong><span>Ready for a first touch</span></div></article>
      <article className="leads-metric-card"><span className="leads-metric-icon progress"><Target size={18} /></span><div><small>In progress</small><strong>{loading ? '—' : inProgressCount}</strong><span>Contacted or qualified</span></div></article>
      <article className="leads-metric-card"><span className="leads-metric-icon converted"><BadgeCheck size={18} /></span><div><small>Converted</small><strong>{loading ? '—' : convertedCount}</strong><span>Moved forward</span></div></article>
    </section>

    <section className="members-panel leads-panel" aria-labelledby="leads-list-title">
      <div className="leads-toolbar">
        <div className="leads-panel-title"><h2 id="leads-list-title">All leads</h2><p>Search and organize your prospects</p></div>
        <div className="leads-controls">
          <label className="leads-search"><Search size={17} /><input type="search" aria-label="Search leads on this page" placeholder="Search this page..." value={search} onChange={(event) => setSearch(event.target.value)} /></label>
          <label className="leads-status-filter"><span className="sr-only">Filter by status</span><select aria-label="Filter by status" value={statusFilter} onChange={(event) => setStatusFilter(event.target.value)}><option value="ALL">All statuses</option>{Object.entries(statusLabels).map(([value, label]) => <option value={value} key={value}>{label}</option>)}</select></label>
        </div>
      </div>

      <div className="leads-results-count">Showing <strong>{filteredLeads.length}</strong> of {leads.length} leads on this page</div>
      {error && <div className="members-error" role="alert"><span>{error}</span><button type="button" onClick={onReload}>Retry</button></div>}
      {loading
        ? <div className="members-loading" role="status">Loading leads…</div>
        : !error && filteredLeads.length
          ? <div className="leads-table-wrap">
            <table className="leads-table">
              <thead><tr><th>Lead</th><th>Contact details</th><th>Source</th><th>Status</th><th>Added</th></tr></thead>
              <tbody>{filteredLeads.map((lead) => {
                const name = lead.name || 'Unnamed lead'
                const initials = name.split(/\s+/).slice(0, 2).map((part) => part[0]).join('').toUpperCase()
                const companyAndTitle = [lead.jobTitle, lead.companyName].filter(Boolean).join(' · ')
                return <tr key={lead.id}>
                  <td><div className="lead-identity"><span className="lead-avatar">{initials || '?'}</span><span><strong>{name}</strong><small>{companyAndTitle || 'No title or company added'}</small></span></div></td>
                  <td><div className="lead-contact-details">
                    {lead.email ? <a href={`mailto:${lead.email}`}><Mail size={14} />{lead.email}</a> : <span className="lead-contact-missing"><Mail size={14} />No email</span>}
                    {lead.phone ? <a href={`tel:${lead.phone.replace(/[^\d+*#,;]/g, '')}`}><Phone size={14} />{lead.phone}</a> : <span className="lead-contact-missing"><Phone size={14} />No phone</span>}
                    {lead.website && <a href={/^https?:\/\//i.test(lead.website) ? lead.website : `https://${lead.website}`} target="_blank" rel="noreferrer"><Globe2 size={14} />{lead.website}</a>}
                  </div></td>
                  <td><span className="lead-source">{sourceLabels[lead.sourceType] || lead.sourceType || '—'}</span></td>
                  <td><LeadStatus status={lead.status} /></td>
                  <td className="lead-date">{formatDate(lead.createdAt)}</td>
                </tr>
              })}</tbody>
            </table>
          </div>
          : !error && <div className="leads-empty"><span className="empty-icon"><Search size={22} /></span><strong>{leads.length ? 'No leads match your search' : 'No leads yet'}</strong><p>{leads.length ? 'Try a different name or status filter.' : 'Leads for this organization will appear here.'}</p>{(search || statusFilter !== 'ALL') && <button type="button" className="text-action" onClick={() => { setSearch(''); setStatusFilter('ALL') }}>Clear filters</button>}</div>}

      {!loading && !error && totalPages > 1 && <div className="contacts-pagination"><button type="button" disabled={!pageInfo?.hasPrevious} onClick={() => onPage(currentPage - 1)}>Previous</button><span>Page {currentPage + 1} of {totalPages}</span><button type="button" disabled={!pageInfo?.hasNext} onClick={() => onPage(currentPage + 1)}>Next</button></div>}
    </section>
  </div>
}
