import { ArrowLeft, Building2, ContactRound, Mail, Phone, Plus } from 'lucide-react'
import { useState } from 'react'
import ContactDetailsView from './ContactDetailsView.jsx'
import ContactCompanyField from './ContactCompanyField.jsx'

function AddressFields({ title, prefix }) {
  return <fieldset className="contact-form-section">
    <legend>{title}</legend>
    <div className="contact-form-grid">
      <label className="contact-field"><span>Country</span><input name={`${prefix}.country`} maxLength="50" autoComplete="country-name" /></label>
      <label className="contact-field"><span>State / province</span><input name={`${prefix}.state`} maxLength="50" autoComplete="address-level1" /></label>
      <label className="contact-field"><span>City</span><input name={`${prefix}.city`} maxLength="100" autoComplete="address-level2" /></label>
      <label className="contact-field"><span>District</span><input name={`${prefix}.district`} maxLength="50" /></label>
      <label className="contact-field"><span>Street</span><input name={`${prefix}.street`} maxLength="50" autoComplete="street-address" /></label>
      <label className="contact-field"><span>Building number</span><input name={`${prefix}.buildingNumber`} maxLength="10" /></label>
      <label className="contact-field"><span>Floor number</span><input name={`${prefix}.floorNumber`} maxLength="10" /></label>
      <label className="contact-field"><span>Flat number</span><input name={`${prefix}.flatNumber`} maxLength="10" /></label>
      <label className="contact-field"><span>Postal code</span><input name={`${prefix}.postalCode`} maxLength="20" autoComplete="postal-code" /></label>
      <label className="contact-field"><span>Latitude</span><input name={`${prefix}.latitude`} type="number" step="any" /></label>
      <label className="contact-field"><span>Longitude</span><input name={`${prefix}.longitude`} type="number" step="any" /></label>
    </div>
  </fieldset>
}

function ContactCreateView({ busy, error, onClose, onSubmit, companies, companiesLoading, companiesError, onLoadCompanies, onCreateCompany }) {
  const [companyId, setCompanyId] = useState('')

  return <div className="crm-content contact-create-screen">
    <button className="contact-back-button" type="button" onClick={onClose} disabled={busy}><ArrowLeft size={17} /> Back to contacts</button>
    <header className="contact-create-heading">
      <div className="eyebrow"><ContactRound size={14} /> CONTACTS</div>
      <h1>Add a contact</h1>
      <p>Save a person to the organization contact list.</p>
    </header>
    <form onSubmit={onSubmit} className="contact-create-form">
      <section className="contact-create-panel" aria-labelledby="contact-create-information-title">
        <div className="contact-create-panel-heading"><h2 id="contact-create-information-title">Contact information</h2><p>Enter the person's name and ways to reach them.</p></div>
        <div className="contact-form-grid">
          <label className="contact-field"><span>First name</span><input name="firstName" maxLength="50" autoComplete="given-name" /></label>
          <label className="contact-field"><span>Last name</span><input name="lastName" maxLength="50" autoComplete="family-name" required /></label>
          <label className="contact-field"><span>Title</span><input name="preNameTitle" maxLength="20" placeholder="e.g. Dr., Ms., Prof." autoComplete="honorific-prefix" /></label>
          <label className="contact-field"><span>Job title</span><input name="jobTitle" maxLength="100" placeholder="e.g. Operations Director" autoComplete="organization-title" /></label>
          <label className="contact-field"><span>Gender <small>Optional</small></span><select name="gender" defaultValue=""><option value="">Select gender</option><option value="Male">Male</option><option value="Female">Female</option></select></label>
          <label className="contact-field"><span>Birth date</span><input name="birthDate" type="date" /></label>
          <label className="contact-field"><span>Email</span><input name="email" type="email" maxLength="100" autoComplete="email" /></label>
          <label className="contact-field"><span>Phone</span><input name="phone" type="tel" maxLength="40" autoComplete="tel" /></label>
          <ContactCompanyField companies={companies} loading={companiesLoading} error={companiesError} value={companyId} disabled={busy} onChange={setCompanyId} onLoadCompanies={onLoadCompanies} onCreateCompany={onCreateCompany} />
        </div>
      </section>
      <section className="contact-create-panel" aria-labelledby="contact-create-address-title">
        <div className="contact-create-panel-heading"><h2 id="contact-create-address-title">Addresses</h2><p>Both addresses are optional. Add a country when entering address details.</p></div>
        <div className="contact-address-sections">
          <AddressFields title="Primary address" prefix="primaryAddress" />
          <AddressFields title="Secondary address" prefix="secondaryAddress" />
        </div>
      </section>
      <section className="contact-create-panel" aria-labelledby="contact-create-other-title">
        <div className="contact-create-panel-heading"><h2 id="contact-create-other-title">Additional details</h2><p>Add other ways to reach them or useful context.</p></div>
        <div className="contact-create-extras-grid">
          <label className="contact-field"><span>Other contact information <small>One item per line: Label: value</small></span><textarea name="otherContactInfo" rows="4" placeholder={'LinkedIn: https://…\nWork email: name@company.com'} /></label>
          <label className="contact-field"><span>Notes <small>One note per line</small></span><textarea name="notes" rows="4" placeholder="Add context or follow-ups…" /></label>
        </div>
      </section>
      {error && <div role="alert" className="notice error contact-create-error">{error}</div>}
      <div className="contact-create-actions"><button className="invite-cancel" type="button" onClick={onClose} disabled={busy}>Cancel</button><button className="primary-action" type="submit" disabled={busy}><Plus size={16} /> {busy ? 'Saving…' : 'Save contact'}</button></div>
    </form>
  </div>
}

function fullName(contact) {
  return [contact.preNameTitle, contact.firstName, contact.lastName].filter(Boolean).join(' ') || 'Unnamed contact'
}

function phoneHref(phone) {
  return `tel:${phone.replace(/[^\d+*#,;]/g, '')}`
}

function contactSubtitle(contact) {
  return [contact.jobTitle, contact.companyName].filter(Boolean).join(' · ')
}

function ContactCard({ contact, onOpenContact }) {
  const name = fullName(contact)
  const initials = name.split(/\s+/).slice(0, 2).map((part) => part[0]).join('').toUpperCase()
  const openFromCard = (event) => {
    if (event.target.closest('a')) return
    onOpenContact(contact.id)
  }

  return <article className="contact-card" role="button" tabIndex={0} aria-label={`View ${name}`} onClick={openFromCard} onKeyDown={(event) => {
    if (event.target === event.currentTarget && (event.key === 'Enter' || event.key === ' ')) {
      event.preventDefault()
      onOpenContact(contact.id)
    }
  }}>
    <header className="contact-card-header">
      <span className="contact-avatar">{initials || '?'}</span>
      <div className="contact-card-name"><h3>{name}</h3><span>{contactSubtitle(contact) || 'Contact'}</span></div>
    </header>
    <div className="contact-card-summary">
      <span>{contact.email ? <><a href={`mailto:${contact.email}`} aria-label={`Email ${name}`}><Mail size={15} /></a>{contact.email}</> : 'No email'}</span>
      <span>{contact.phone ? <><a href={phoneHref(contact.phone)} aria-label={`Call ${name}`}><Phone size={15} /></a>{contact.phone}</> : 'No phone'}</span>
      {contact.companyName && <span><Building2 size={15} /> {contact.companyName}</span>}
    </div>
  </article>
}

function ContactTable({ contacts, onOpenContact }) {
  return <div className="contact-table-wrap">
    <table className="contact-table">
      <thead><tr><th>Contact</th><th>Company</th><th>Email</th><th>Phone</th></tr></thead>
      <tbody>{contacts.map((contact) => {
        const name = fullName(contact)
        const initials = name.split(/\s+/).slice(0, 2).map((part) => part[0]).join('').toUpperCase()
        return <tr key={contact.id} className="contact-table-row" role="button" tabIndex={0} aria-label={`View ${name}`} onClick={(event) => {
          if (!event.target.closest('a')) onOpenContact(contact.id)
        }} onKeyDown={(event) => {
          if (event.target === event.currentTarget && (event.key === 'Enter' || event.key === ' ')) {
            event.preventDefault()
            onOpenContact(contact.id)
          }
        }}>
            <td><div className="contact-table-identity"><span className="contact-avatar">{initials || '?'}</span><span><strong>{name}</strong><small>{contactSubtitle(contact) || 'Contact'}</small></span></div></td>
          <td>{contact.companyName || <span className="contact-table-muted">—</span>}</td>
          <td>{contact.email ? <span className="contact-table-email"><a href={`mailto:${contact.email}`} aria-label={`Email ${name}`} onClick={(event) => event.stopPropagation()}><Mail size={16} /></a><span>{contact.email}</span></span> : <span className="contact-table-muted">—</span>}</td>
          <td>{contact.phone ? <span className="contact-table-phone"><a href={phoneHref(contact.phone)} aria-label={`Call ${name}`} onClick={(event) => event.stopPropagation()}><Phone size={16} /></a><span>{contact.phone}</span></span> : <span className="contact-table-muted">—</span>}</td>
        </tr>
      })}</tbody>
    </table>
  </div>
}

export default function ContactsView({ organization, contacts, pageInfo, loading, error, activeContactId, activeContact, detailsLoading, detailsError, contactAssignees, contactAssigneesLoading, contactAssigneesError, companyOptions, companyOptionsLoading, companyOptionsError, onLoadCompanyOptions, onCreateCompany, onLoadContactAssignees, createOpen, saving, createError, onOpenContact, onBackToContacts, onRetryContact, onPatchContact, onUpdateContactAddress, onOpenCreate, onCloseCreate, onCreate, onPage, onReload }) {
  const totalContacts = pageInfo?.totalElements || 0
  const currentPage = pageInfo?.page || 0
  const totalPages = pageInfo?.totalPages || 0

  if (createOpen) {
    return <ContactCreateView busy={saving} error={createError} companies={companyOptions} companiesLoading={companyOptionsLoading} companiesError={companyOptionsError} onLoadCompanies={onLoadCompanyOptions} onCreateCompany={onCreateCompany} onClose={onCloseCreate} onSubmit={onCreate} />
  }

  if (activeContactId) {
    return <ContactDetailsView contact={activeContact} loading={detailsLoading} error={detailsError} companies={companyOptions} companiesLoading={companyOptionsLoading} companiesError={companyOptionsError} onLoadCompanies={onLoadCompanyOptions} onCreateCompany={onCreateCompany} contactAssignees={contactAssignees} contactAssigneesLoading={contactAssigneesLoading} contactAssigneesError={contactAssigneesError} onLoadContactAssignees={onLoadContactAssignees} onPatchContact={onPatchContact} onUpdateContactAddress={onUpdateContactAddress} onBack={onBackToContacts} onRetry={onRetryContact} />
  }

  return <div className="crm-content">
    <div className="dashboard-heading">
      <div><div className="eyebrow"><ContactRound size={14} /> CONTACTS</div><h1>Contacts</h1><p>People in {organization?.name || 'your organization'}.</p></div>
      <button className="primary-action" type="button" onClick={onOpenCreate}><Plus size={17} /> Add contact</button>
    </div>

    <section className="members-panel contacts-panel" aria-labelledby="contacts-list-title">
      <div className="members-panel-heading contacts-panel-heading">
        <div><h2 id="contacts-list-title">All contacts</h2><p>Browse your organization's people</p></div>
        {!loading && !error && <span className="member-count">{totalContacts} {totalContacts === 1 ? 'contact' : 'contacts'}</span>}
      </div>
      {error && <div className="members-error" role="alert"><span>{error}</span><button type="button" onClick={onReload}>Retry</button></div>}
      {loading ? <div className="members-loading" role="status">Loading contacts…</div> : !error && (contacts.length ? <><ContactTable contacts={contacts} onOpenContact={onOpenContact} /><div className="contact-card-grid">{contacts.map((contact) => <ContactCard key={contact.id} contact={contact} onOpenContact={onOpenContact} />)}</div></> : <div className="members-empty"><span className="empty-icon"><ContactRound size={24} /></span><strong>No contacts yet</strong><p>Add a contact to start building your directory.</p><button className="text-action" type="button" onClick={onOpenCreate}><Plus size={15} /> Add your first contact</button></div>)}
      {!loading && !error && totalPages > 1 && <div className="contacts-pagination"><button type="button" disabled={!pageInfo?.hasPrevious} onClick={() => onPage(currentPage - 1)}>Previous</button><span>Page {currentPage + 1} of {totalPages}</span><button type="button" disabled={!pageInfo?.hasNext} onClick={() => onPage(currentPage + 1)}>Next</button></div>}
    </section>
  </div>
}
