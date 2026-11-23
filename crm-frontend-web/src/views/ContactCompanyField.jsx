import { useEffect, useState } from 'react'
import { createPortal } from 'react-dom'
import { Building2, Plus, X } from 'lucide-react'

const companyFields = [
  ['commercialNumber', 'Commercial number', 50],
  ['taxNumber', 'Tax number', 50],
  ['businessCategory', 'Business category', 50],
  ['sicCode', 'SIC code', 50],
  ['phone', 'Phone', 50],
  ['fax', 'Fax', 50],
  ['email', 'Email', 100],
  ['website', 'Website', 100],
]

export function CompanyQuickCreateModal({ onClose, onCreate }) {
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState(null)

  useEffect(() => {
    function closeOnEscape(event) {
      if (event.key === 'Escape' && !saving) onClose()
    }
    window.addEventListener('keydown', closeOnEscape)
    return () => window.removeEventListener('keydown', closeOnEscape)
  }, [onClose, saving])

  async function submit(event) {
    event.preventDefault()
    const data = new FormData(event.currentTarget)
    const optionalFields = companyFields.map(([name]) => name)
    const company = {
      name: String(data.get('name') || '').trim(),
      ...Object.fromEntries(optionalFields.map((field) => [field, String(data.get(field) || '').trim() || null])),
    }
    setSaving(true)
    setError(null)
    try {
      await onCreate(company)
      onClose()
    } catch (createError) {
      setError(createError.message || 'Could not create this company.')
    } finally {
      setSaving(false)
    }
  }

  return createPortal(<div className="invite-modal-backdrop" onMouseDown={(event) => { if (event.target === event.currentTarget && !saving) onClose() }}>
    <section className="invite-modal company-quick-modal" role="dialog" aria-modal="true" aria-labelledby="contact-company-modal-title">
      <div className="invite-modal-heading">
        <span className="invite-modal-icon"><Building2 size={19} /></span>
        <button className="invite-modal-close" type="button" aria-label="Close company form" onClick={onClose} disabled={saving}><X size={19} /></button>
      </div>
      <h2 id="contact-company-modal-title">Create a company</h2>
      <p className="invite-modal-description">The company will be added to this organization and selected for the contact.</p>
      <form className="invite-modal-form" onSubmit={submit}>
        <div className="contact-form-grid">
          <label className="contact-field"><span>Company name <small>Required</small></span><input name="name" maxLength="100" autoFocus required /></label>
          {companyFields.map(([name, label, maxLength]) => <label className="contact-field" key={name}>
            <span>{label}</span>
            <input name={name} type={name === 'email' ? 'email' : name === 'phone' || name === 'fax' ? 'tel' : 'text'} maxLength={maxLength} />
          </label>)}
        </div>
        {error && <div className="notice error" role="alert">{error}</div>}
        <div className="invite-modal-actions">
          <button className="invite-cancel" type="button" onClick={onClose} disabled={saving}>Cancel</button>
          <button className="primary-action" type="submit" disabled={saving}><Plus size={16} /> {saving ? 'Creating…' : 'Create company'}</button>
        </div>
      </form>
    </section>
  </div>, document.body)
}

export default function ContactCompanyField({ companies = [], selectedCompany, loading = false, error, value = '', disabled = false, onChange, onLoadCompanies, onCreateCompany }) {
  const [quickCreateOpen, setQuickCreateOpen] = useState(false)
  const availableCompanies = [...companies]
  if (selectedCompany?.id && !availableCompanies.some(({ id }) => id === selectedCompany.id)) {
    availableCompanies.push(selectedCompany)
  } else if (value && !availableCompanies.some(({ id }) => id === value)) {
    availableCompanies.push({ id: value, name: selectedCompany?.name || 'Current company' })
  }

  async function createCompany(company) {
    const created = await onCreateCompany(company)
    onChange(created.id)
  }

  return <div className="contact-company-field">
    <label className="contact-field" htmlFor="contact-company-select">
      <span>Company <small>Optional</small></span>
      <select id="contact-company-select" name="companyId" value={value} disabled={disabled || loading} onFocus={() => { if (!companies.length && !loading) onLoadCompanies?.() }} onChange={(event) => onChange(event.target.value)}>
        <option value="">No company</option>
        {availableCompanies.map((company) => <option key={company.id} value={company.id}>{company.name}</option>)}
      </select>
    </label>
    <div className="contact-company-actions">
      {loading && <span role="status">Loading companies…</span>}
      {error && <span className="contact-company-error" role="alert">{error}</span>}
      {error && <button type="button" className="contact-company-retry" disabled={disabled} onClick={onLoadCompanies}>Retry</button>}
      <button type="button" className="contact-company-create" disabled={disabled} onClick={() => setQuickCreateOpen(true)}><Plus size={14} /> Create company</button>
    </div>
    {quickCreateOpen && <CompanyQuickCreateModal onClose={() => setQuickCreateOpen(false)} onCreate={createCompany} />}
  </div>
}
