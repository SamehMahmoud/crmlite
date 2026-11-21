import { ArrowLeft, Building2, Globe2, Mail, Pencil, Phone, Plus, Trash2 } from 'lucide-react'

const companyFields = [
  ['name', 'Company name', 100],
  ['commercialNumber', 'Commercial number', 50],
  ['taxNumber', 'Tax number', 50],
  ['businessCategory', 'Business category', 50],
  ['sicCode', 'SIC code', 50],
  ['phone', 'Phone', 50],
  ['fax', 'Fax', 50],
  ['email', 'Email', 100],
  ['website', 'Website', 100],
]

function CompanyForm({ company, saving, error, onCancel, onSubmit }) {
  const editing = Boolean(company?.id)

  return <div className="crm-content contact-create-screen company-form-screen">
    <button className="contact-back-button" type="button" onClick={onCancel} disabled={saving}><ArrowLeft size={17} /> Back to companies</button>
    <header className="contact-create-heading">
      <div className="eyebrow"><Building2 size={14} /> COMPANIES</div>
      <h1>{editing ? 'Edit company' : 'Add a company'}</h1>
      <p>{editing ? 'Update the company information.' : 'Add a company to your organization.'}</p>
    </header>
    <form onSubmit={onSubmit} className="contact-create-form">
      <section className="contact-create-panel" aria-labelledby="company-form-title">
        <div className="contact-create-panel-heading"><h2 id="company-form-title">Company information</h2><p>Name is required. Other fields are optional.</p></div>
        <div className="contact-form-grid">
          {companyFields.map(([name, label, maxLength]) => <label className="contact-field" key={name}>
            <span>{label}{name === 'name' && <small>Required</small>}</span>
            <input
              name={name}
              type={name === 'email' ? 'email' : name === 'phone' || name === 'fax' ? 'tel' : 'text'}
              maxLength={maxLength}
              required={name === 'name'}
              defaultValue={company?.[name] ?? ''}
            />
          </label>)}
        </div>
      </section>
      {error && <div role="alert" className="notice error contact-create-error">{error}</div>}
      <div className="contact-create-actions">
        <button className="invite-cancel" type="button" onClick={onCancel} disabled={saving}>Cancel</button>
        <button className="primary-action" type="submit" disabled={saving}><Plus size={16} /> {saving ? 'Saving…' : editing ? 'Save changes' : 'Save company'}</button>
      </div>
    </form>
  </div>
}

function CompanyRow({ company, deleting, deletingAny, onEdit, onDelete }) {
  return <tr>
    <td><div className="company-name-cell"><span className="company-avatar"><Building2 size={17} /></span><span><strong>{company.name}</strong><small>{company.businessCategory || 'Company'}</small></span></div></td>
    <td>{company.email ? <a className="company-contact-link" href={`mailto:${company.email}`}><Mail size={15} /> {company.email}</a> : <span className="contact-table-muted">—</span>}</td>
    <td>{company.phone ? <a className="company-contact-link" href={`tel:${company.phone.replace(/[^\d+*#,;]/g, '')}`}><Phone size={15} /> {company.phone}</a> : <span className="contact-table-muted">—</span>}</td>
    <td>{company.commercialNumber || <span className="contact-table-muted">—</span>}</td>
    <td>{company.website ? <a className="company-contact-link" href={/^https?:\/\//i.test(company.website) ? company.website : `https://${company.website}`} target="_blank" rel="noreferrer"><Globe2 size={15} /> Website</a> : <span className="contact-table-muted">—</span>}</td>
    <td><div className="company-row-actions">
      <button type="button" aria-label={`Edit ${company.name}`} disabled={deletingAny} onClick={() => onEdit(company)}><Pencil size={15} /> Edit</button>
      <button type="button" aria-label={`Delete ${company.name}`} className="company-delete-button" onClick={() => {
        if (window.confirm(`Delete ${company.name}?`)) onDelete(company)
      }} disabled={deletingAny}>{deleting ? 'Deleting…' : <><Trash2 size={15} /> Delete</>}</button>
    </div></td>
  </tr>
}

export default function CompaniesView({ organization, companies, pageInfo, loading, error, companyFormOpen, activeCompany, saving, formError, deletingCompanyId, onOpenCreate, onOpenEdit, onCloseForm, onSave, onDelete, onPage, onReload }) {
  const totalCompanies = pageInfo?.totalElements || 0
  const currentPage = pageInfo?.page || 0
  const totalPages = pageInfo?.totalPages || 0

  if (companyFormOpen) {
    return <CompanyForm company={activeCompany} saving={saving} error={formError} onCancel={onCloseForm} onSubmit={onSave} />
  }

  return <div className="crm-content">
    <div className="dashboard-heading">
      <div><div className="eyebrow"><Building2 size={14} /> COMPANIES</div><h1>Companies</h1><p>Businesses in {organization?.name || 'your organization'}.</p></div>
      <button className="primary-action" type="button" onClick={onOpenCreate}><Plus size={17} /> Add company</button>
    </div>

    <section className="members-panel companies-panel" aria-labelledby="companies-list-title">
      <div className="members-panel-heading">
        <div><h2 id="companies-list-title">All companies</h2><p>Browse and manage your organization's companies</p></div>
        {!loading && !error && <span className="member-count">{totalCompanies} {totalCompanies === 1 ? 'company' : 'companies'}</span>}
      </div>
      {error && <div className="members-error" role="alert"><span>{error}</span><button type="button" onClick={onReload}>Retry</button></div>}
      {loading ? <div className="members-loading" role="status">Loading companies…</div> : !error && (companies.length
        ? <div className="company-table-wrap"><table className="company-table"><thead><tr><th>Company</th><th>Email</th><th>Phone</th><th>Commercial number</th><th>Website</th><th>Actions</th></tr></thead><tbody>{companies.map((company) => <CompanyRow key={company.id} company={company} deleting={deletingCompanyId === company.id} deletingAny={Boolean(deletingCompanyId)} onEdit={onOpenEdit} onDelete={onDelete} />)}</tbody></table></div>
        : <div className="members-empty"><span className="empty-icon"><Building2 size={24} /></span><strong>No companies yet</strong><p>Add a company to start building your business directory.</p><button className="text-action" type="button" onClick={onOpenCreate}><Plus size={15} /> Add your first company</button></div>)}
      {!loading && !error && totalPages > 1 && <div className="contacts-pagination"><button type="button" disabled={!pageInfo?.hasPrevious} onClick={() => onPage(currentPage - 1)}>Previous</button><span>Page {currentPage + 1} of {totalPages}</span><button type="button" disabled={!pageInfo?.hasNext} onClick={() => onPage(currentPage + 1)}>Next</button></div>}
    </section>
  </div>
}
