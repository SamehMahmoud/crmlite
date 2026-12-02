import { ExternalLink, FilePlus2, Link2, Pencil } from 'lucide-react'
import { useState } from 'react'

function formatLeadCount(value) {
  const count = Number(value)
  if (!Number.isFinite(count) || count < 0) return '0'
  return String(count)
}

function formatExpiration(value) {
  if (!value) return 'No expiration'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return 'No expiration'
  return date.toLocaleDateString()
}

function isExpired(value) {
  if (!value) return false
  const expiration = new Date(value).getTime()
  return Number.isFinite(expiration) && expiration <= Date.now()
}

export default function LeadFormsList({
  savedForms,
  loadingForms,
  formsError,
  loadingForm,
  updatingFormId,
  onRetry,
  onCreate,
  onOpen,
  onToggleActive,
}) {
  const [visibleUrlFormId, setVisibleUrlFormId] = useState(null)

  return <section className="members-panel forms-management" aria-label="Lead forms">
    {formsError && <div className="members-error" role="alert"><span>{formsError}</span><button type="button" onClick={onRetry} disabled={loadingForms}>Retry</button></div>}
    {loadingForms
      ? <div className="members-loading" role="status">Loading forms…</div>
      : !savedForms.length
        ? !formsError && <div className="leads-empty forms-empty">
          <span className="empty-icon"><FilePlus2 size={22} /></span>
          <strong>No forms yet</strong>
          <p>Create a form to start collecting leads from your website.</p>
          <button type="button" className="primary-action" onClick={onCreate}><FilePlus2 size={16} /> Create a form</button>
        </div>
        : <>
          <div className="forms-panel-heading">
            <div className="forms-panel-heading-copy">
              <h2>Saved forms</h2>
              <p>{savedForms.length} {savedForms.length === 1 ? 'form' : 'forms'} · Manage your lead capture forms</p>
            </div>
            <div className="forms-panel-heading-actions">
              <button type="button" className="primary-action forms-create-action" onClick={onCreate}><FilePlus2 size={15} /> Create form</button>
            </div>
          </div>
          <div className="forms-list">{savedForms.map((form) => {
            const name = form.formName || 'Untitled form'
            const createdBy = form.createdByUsername || form.createdByUserId || 'Unknown'
            const leadCount = formatLeadCount(form.leadGenerationCount)
            const urlExpired = form.url === 'expired'
              || ((form.url === null || form.url === undefined) && isExpired(form.expirationDate))
            const hasShareUrl = typeof form.url === 'string' && Boolean(form.url.trim()) && !urlExpired
            const urlVisible = visibleUrlFormId === form.formId && hasShareUrl
            return <div className="forms-list-row" key={form.formId}>
              <div className="forms-main-column">
                <div className="forms-card-identity">
                  <strong className="forms-table-name">{name}</strong>
                  <small>Created by: {createdBy}</small>
                  <small>Expires {formatExpiration(form.expirationDate)}</small>
                </div>
                <div className="form-status-control">
                  <button
                    type="button"
                    role="switch"
                    aria-checked={Boolean(form.active)}
                    aria-label={`${form.active ? 'Deactivate' : 'Activate'} ${name}`}
                    className={`form-status-toggle${form.active ? ' active' : ''}`}
                    disabled={updatingFormId !== null}
                    onClick={() => onToggleActive(form)}
                  >
                    <span className="form-status-slider"><span /></span>
                  </button>
                  <span className={`form-status-label${form.active ? ' active' : ''}`}>{updatingFormId === form.formId ? 'Updating…' : form.active ? 'Active' : 'Inactive'}</span>
                </div>
              </div>
              <div className="forms-list-lead-count" aria-label={`${leadCount} generated leads`}>
                <strong>{leadCount}</strong>
                <span>{leadCount === '1' ? 'lead' : 'leads'}</span>
              </div>
              <div className="forms-list-actions">
                <div className="forms-share-control">
                  <button
                    type="button"
                    className="forms-row-edit"
                    disabled={!hasShareUrl}
                    title={urlExpired ? 'This form has expired.' : undefined}
                    aria-expanded={urlVisible}
                    aria-controls={`form-url-${form.formId}`}
                    onClick={() => setVisibleUrlFormId(urlVisible ? null : form.formId)}
                  >
                    <Link2 size={14} /> {urlExpired ? 'Expired' : hasShareUrl ? urlVisible ? 'Hide URL' : 'Show URL' : 'No URL'}
                  </button>
                </div>
                <button type="button" className="forms-row-edit" onClick={() => onOpen(form.formId)} disabled={loadingForm || updatingFormId !== null}><Pencil size={14} /> Edit</button>
              </div>
              <div className="forms-url-reveal" id={`form-url-${form.formId}`} hidden={!urlVisible}>
                <input
                  type="text"
                  aria-label={`URL for ${name}`}
                  readOnly
                  value={hasShareUrl ? form.url : ''}
                  onFocus={(event) => event.currentTarget.select()}
                />
                <a href={hasShareUrl ? form.url : undefined} target="_blank" rel="noreferrer" aria-disabled={!hasShareUrl}>
                  Open form <ExternalLink size={13} />
                </a>
              </div>
            </div>
          })}</div>
        </>}
  </section>
}
