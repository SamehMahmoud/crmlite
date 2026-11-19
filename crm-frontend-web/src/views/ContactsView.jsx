import { useEffect } from 'react'
import { ContactRound, Mail, Phone, Plus, X } from 'lucide-react'
import ContactDetailsView from './ContactDetailsView.jsx'

function ContactModal({ busy, error, onClose, onSubmit }) {
  useEffect(() => {
    function closeOnEscape(event) {
      if (event.key === 'Escape' && !busy) onClose()
    }
    window.addEventListener('keydown', closeOnEscape)
    return () => window.removeEventListener('keydown', closeOnEscape)
  }, [busy, onClose])

  return <div className="invite-modal-backdrop" onMouseDown={(event) => { if (event.target === event.currentTarget && !busy) onClose() }}>
    <section className="contact-modal" role="dialog" aria-modal="true" aria-labelledby="contact-modal-title">
      <div className="invite-modal-heading"><span className="invite-modal-icon"><ContactRound size={19} /></span><button className="invite-modal-close" type="button" aria-label="Close contact dialog" onClick={onClose} disabled={busy}><X size={19} /></button></div>
      <h2 id="contact-modal-title">Add a contact</h2>
      <p className="invite-modal-description">Save a person to the organization contact list.</p>
      <form onSubmit={onSubmit} className="contact-form">
        <div className="contact-form-grid">
          <label className="contact-field"><span>First name</span><input name="firstName" maxLength="50" autoComplete="given-name" /></label>
          <label className="contact-field"><span>Last name</span><input name="lastName" maxLength="50" autoComplete="family-name" required /></label>
          <label className="contact-field"><span>Email</span><input name="email" type="email" maxLength="100" autoComplete="email" /></label>
          <label className="contact-field"><span>Phone</span><input name="phone" type="tel" maxLength="40" autoComplete="tel" /></label>
          <label className="contact-field contact-notes-field"><span>Notes <small>One note per line</small></span><textarea name="notes" rows="4" placeholder="Add context or follow-ups…" /></label>
        </div>
        {error && <div role="alert" className="notice error">{error}</div>}
        <div className="invite-modal-actions"><button className="invite-cancel" type="button" onClick={onClose} disabled={busy}>Cancel</button><button className="primary-action" type="submit" disabled={busy}><Plus size={16} /> {busy ? 'Saving…' : 'Save contact'}</button></div>
      </form>
    </section>
  </div>
}

function fullName(contact) {
  return [contact.firstName, contact.lastName].filter(Boolean).join(' ') || 'Unnamed contact'
}

function phoneHref(phone) {
  return `tel:${phone.replace(/[^\d+*#,;]/g, '')}`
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
      <div className="contact-card-name"><h3>{name}</h3><span>{contact.preNameTitle || 'Contact'}</span></div>
    </header>
    <div className="contact-card-summary">
      <span>{contact.email ? <><a href={`mailto:${contact.email}`} aria-label={`Email ${name}`}><Mail size={15} /></a>{contact.email}</> : 'No email'}</span>
      <span>{contact.phone ? <><a href={phoneHref(contact.phone)} aria-label={`Call ${name}`}><Phone size={15} /></a>{contact.phone}</> : 'No phone'}</span>
    </div>
  </article>
}

function ContactTable({ contacts, onOpenContact }) {
  return <div className="contact-table-wrap">
    <table className="contact-table">
      <thead><tr><th>Contact</th><th>Email</th><th>Phone</th></tr></thead>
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
          <td><div className="contact-table-identity"><span className="contact-avatar">{initials || '?'}</span><span><strong>{name}</strong><small>{contact.preNameTitle || 'Contact'}</small></span></div></td>
          <td>{contact.email ? <span className="contact-table-email"><a href={`mailto:${contact.email}`} aria-label={`Email ${name}`} onClick={(event) => event.stopPropagation()}><Mail size={16} /></a><span>{contact.email}</span></span> : <span className="contact-table-muted">—</span>}</td>
          <td>{contact.phone ? <span className="contact-table-phone"><a href={phoneHref(contact.phone)} aria-label={`Call ${name}`} onClick={(event) => event.stopPropagation()}><Phone size={16} /></a><span>{contact.phone}</span></span> : <span className="contact-table-muted">—</span>}</td>
        </tr>
      })}</tbody>
    </table>
  </div>
}

export default function ContactsView({ organization, contacts, pageInfo, loading, error, activeContactId, activeContact, detailsLoading, detailsError, contactAssignees, contactAssigneesLoading, contactAssigneesError, onLoadContactAssignees, createOpen, saving, createError, onOpenContact, onBackToContacts, onRetryContact, onOpenCreate, onCloseCreate, onCreate, onPage, onReload }) {
  const totalContacts = pageInfo?.totalElements || 0
  const currentPage = pageInfo?.page || 0
  const totalPages = pageInfo?.totalPages || 0

  if (activeContactId) {
    return <ContactDetailsView contact={activeContact} loading={detailsLoading} error={detailsError} contactAssignees={contactAssignees} contactAssigneesLoading={contactAssigneesLoading} contactAssigneesError={contactAssigneesError} onLoadContactAssignees={onLoadContactAssignees} onBack={onBackToContacts} onRetry={onRetryContact} />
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
    {createOpen && <ContactModal busy={saving} error={createError} onClose={onCloseCreate} onSubmit={onCreate} />}
  </div>
}
