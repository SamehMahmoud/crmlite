import { useEffect } from 'react'
import { ArrowRight, BarChart3, Building2, CalendarDays, CheckSquare, ChevronDown, CircleHelp, ContactRound, LayoutDashboard, Mail, Plus, Settings, Sparkles, Users, UserRound, WalletCards, X } from 'lucide-react'
import CompaniesView from '../companies/CompaniesView.jsx'
import ContactsView from '../contacts/ContactsView.jsx'
import LeadsView from '../leads/LeadsView.jsx'
import NotificationMenu from '../../components/NotificationMenu.jsx'

function BrandIcon() {
  return <svg viewBox="0 0 32 32" aria-hidden="true"><path d="M10 10.5 16 7l6 3.5M10 21.5 16 25l6-3.5M9 12v8m14-8v8M12 16h8" /><circle cx="8" cy="10" r="2.5" /><circle cx="24" cy="10" r="2.5" /><circle cx="8" cy="22" r="2.5" /><circle cx="24" cy="22" r="2.5" /><circle cx="16" cy="16" r="3" /></svg>
}

function Brand() {
  return <div className="flex items-center gap-2.5"><div className="brand-mark"><BrandIcon /></div><span className="text-[17px] font-semibold tracking-[-0.04em] text-slate-900">CRM Lite</span></div>
}

function Field({ label, name, type = 'text', required = false, ...props }) {
  return <label className="block"><span className="mb-2 block text-[13px] font-medium text-slate-700">{label}</span><span className="input-wrap"><input name={name} type={type} required={required} {...props} /></span></label>
}

function relativeTime(date) {
  if (!date) return 'Recently'
  const seconds = Math.round((new Date(date).getTime() - Date.now()) / 1000)
  const units = [['year', 31536000], ['month', 2592000], ['week', 604800], ['day', 86400], ['hour', 3600], ['minute', 60]]
  const [unit, size] = units.find(([, size]) => Math.abs(seconds) >= size) || ['second', 1]
  return new Intl.RelativeTimeFormat(undefined, { numeric: 'auto' }).format(Math.round(seconds / size), unit)
}

function InvitationsPanel({ invitations, invitationError, accepting, onAccept, onReject }) {
  if (!invitations.length && !invitationError) return <div className="onboarding-empty"><span className="empty-icon"><Mail size={23} /></span><strong>No invitations yet</strong><p>When someone invites you to an organization, you’ll see it here.</p></div>
  return <section className="received-invitations" aria-labelledby="received-invitations-title">
    <div className="received-invitations-heading">
      <div><h2 id="received-invitations-title">Organization invitations</h2><p>Choose an organization to join.</p></div>
      {invitations.length > 0 && <span className="invitation-count">{invitations.length}</span>}
    </div>
    {invitationError && <div role="alert" className="notice error">Could not load invitations: {invitationError}</div>}
    {invitations.map((invitation) => <article className="onboarding-invitation" key={invitation.invitationId}>
      <span className="organization-icon"><Building2 size={20} /></span>
      <div className="invitation-info"><strong>{invitation.organizationName || 'Organization invitation'}</strong><span>Invited by {invitation.invitorUsername || 'a teammate'}</span><small>{relativeTime(invitation.createdAt)}</small></div>
      <div className="invitation-actions"><button type="button" disabled={accepting} onClick={() => onAccept(invitation)}>Accept</button><button type="button" className="reject-invitation" disabled={accepting} onClick={() => onReject(invitation)}>Reject</button></div>
    </article>)}
  </section>
}

function SentInvitations({ invitations, page, loading, error, revokingInvitationId, onPage, onRevoke }) {
  return <section className="members-panel">
    <div className="members-panel-heading"><div><h2>Pending invitations</h2><p>Invitations sent to people to join this organization</p></div>{!loading && !error && <span className="member-count">{invitations.length} {invitations.length === 1 ? 'invitation' : 'invitations'} on this page</span>}</div>
    {error && <div className="members-error" role="alert"><span>{error}</span><button type="button" onClick={() => onPage(page)}>Retry</button></div>}
    {loading ? <div className="members-loading" role="status">Loading sent invitations…</div> : !error && (invitations.length ? <div className="members-table-wrap"><table className="members-table"><thead><tr><th>Invitee</th><th>Role</th><th>Status</th><th>Sent</th><th>Expires</th><th>Actions</th></tr></thead><tbody>{invitations.map((invitation) => { const status = (invitation.status || 'PENDING').toLowerCase(); return <tr key={invitation.invitationId} className={`invitation-row-${status}`}><td><div className="member-identity"><span className="member-avatar invitation-avatar"><Mail size={16} /></span><span><strong>{invitation.inviteeEmail}</strong><small>{invitation.organizationName || 'Organization invitation'}</small></span></div></td><td><span className="member-role">{invitation.role?.toLowerCase() || 'member'}</span></td><td><span className={`invitation-status-pill ${status}`}>{invitation.status || 'Pending'}</span></td><td>{invitation.createdAt ? new Date(invitation.createdAt).toLocaleDateString() : '—'}</td><td>{invitation.expirationDate ? new Date(invitation.expirationDate).toLocaleDateString() : '—'}</td><td>{status === 'pending' && <button type="button" className="revoke-invitation" disabled={Boolean(revokingInvitationId)} onClick={() => onRevoke(invitation)}>{revokingInvitationId === invitation.invitationId ? 'Revoking…' : 'Revoke'}</button>}</td></tr> })}</tbody></table></div> : <div className="members-empty"><span className="empty-icon"><Mail size={23} /></span><strong>No invitations sent yet</strong><p>Invitations you send will appear here.</p></div>)}
    {!loading && !error && (page > 0 || invitations.length >= 10) && <div className="members-pagination"><button type="button" disabled={page === 0} onClick={() => onPage(page - 1)}>Previous</button><span>Page {page + 1}</span><button type="button" disabled={invitations.length < 10} onClick={() => onPage(page + 1)}>Next</button></div>}
  </section>
}

function InviteMemberModal({ onSubmit, onClose, busy }) {
  useEffect(() => {
    function closeOnEscape(event) { if (event.key === 'Escape') onClose() }
    window.addEventListener('keydown', closeOnEscape)
    return () => window.removeEventListener('keydown', closeOnEscape)
  }, [onClose])

  return <div className="invite-modal-backdrop" onMouseDown={(event) => { if (event.target === event.currentTarget) onClose() }}>
    <section className="invite-modal" role="dialog" aria-modal="true" aria-labelledby="invite-modal-title">
      <div className="invite-modal-heading"><span className="invite-modal-icon"><Mail size={19} /></span><button className="invite-modal-close" type="button" aria-label="Close invitation dialog" onClick={onClose}><X size={19} /></button></div>
      <h2 id="invite-modal-title">Invite a teammate</h2>
      <p className="invite-modal-description">Send an invitation to join your organization.</p>
      <form onSubmit={onSubmit} className="invite-modal-form">
        <Field label="Email address" name="inviteeReference" type="email" placeholder="teammate@company.com" required />
        <label className="block"><span className="mb-2 block text-[13px] font-medium text-slate-700">Role</span><span className="input-wrap"><select name="intendedRole" defaultValue="MEMBER" required><option value="MEMBER">Member</option><option value="ADMIN">Admin</option></select></span></label>
        <div className="invite-modal-actions"><button className="invite-cancel" type="button" onClick={onClose}>Cancel</button><button className="primary-action" type="submit" disabled={busy}>{busy ? 'Sending…' : 'Send invitation'} <ArrowRight size={16} /></button></div>
      </form>
    </section>
  </div>
}

function MembersDirectory({ organization, members, page, loading, error, deletingMemberId, onPage, onRemoveMember, onInvite, tab, onTabChange, invitations, invitationsPage, invitationsLoading, invitationsError, revokingInvitationId, onRevokeInvitation, onInvitationsPage }) {
  return <div className="crm-content">
    <div className="dashboard-heading"><div><div className="eyebrow"><Users size={14} /> ORGANIZATION</div><h1>Team</h1><p>Manage members and invitations for {organization?.name || 'your organization'}.</p></div><button className="primary-action" type="button" onClick={onInvite}><Plus size={17} /> Invite member</button></div>
    <div className="team-tabs" role="tablist" aria-label="Team sections"><button role="tab" aria-selected={tab === 'members'} className={tab === 'members' ? 'active' : ''} onClick={() => onTabChange('members')}>Members</button><button role="tab" aria-selected={tab === 'invitations'} className={tab === 'invitations' ? 'active' : ''} onClick={() => onTabChange('invitations')}>Pending invitations</button></div>
    {tab === 'invitations' ? <SentInvitations invitations={invitations} page={invitationsPage} loading={invitationsLoading} error={invitationsError} revokingInvitationId={revokingInvitationId} onRevoke={onRevokeInvitation} onPage={onInvitationsPage} /> : <section className="members-panel">
      <div className="members-panel-heading"><div><h2>Members</h2><p>Organization people and their access roles</p></div>{!loading && !error && <span className="member-count">{members.length} {members.length === 1 ? 'member' : 'members'} on this page</span>}</div>
      {error && <div className="members-error" role="alert"><span>{error}</span><button type="button" onClick={() => onPage(page)}>Retry</button></div>}
      {loading ? <div className="members-loading" role="status">Loading organization members…</div> : !error && (members.length ? <div className="members-table-wrap"><table className="members-table"><thead><tr><th>Member</th><th>Phone</th><th>Role</th><th>Joined</th><th>Actions</th></tr></thead><tbody>{members.map((member) => <tr key={member.userId}><td><div className="member-identity"><span className="member-avatar">{(member.username || member.email || '?').slice(0, 1).toUpperCase()}</span><span><strong>{member.username || 'Unnamed member'}</strong><small>{member.email}</small></span></div></td><td>{member.phone || '—'}</td><td><span className="member-role">{member.role?.toLowerCase() || 'member'}</span></td><td>{member.joinedAt ? new Date(member.joinedAt).toLocaleDateString() : '—'}</td><td><button type="button" className="delete-member" disabled={Boolean(deletingMemberId)} onClick={() => { if (window.confirm(`Remove ${member.username || member.email || 'this member'} from the organization?`)) onRemoveMember(member) }}>{deletingMemberId === member.userId ? 'Deleting…' : 'Delete'}</button></td></tr>)}</tbody></table></div> : <div className="members-empty"><span className="empty-icon"><UserRound size={24} /></span><strong>No members found</strong><p>Invite teammates to collaborate in this organization.</p><button className="text-action" onClick={onInvite}><Plus size={15} /> Invite a member</button></div>)}
      {!loading && !error && (page > 0 || members.length >= 10) && <div className="members-pagination"><button type="button" disabled={page === 0} onClick={() => onPage(page - 1)}>Previous</button><span>Page {page + 1}</span><button type="button" disabled={members.length < 10} onClick={() => onPage(page + 1)}>Next</button></div>}
    </section>}
  </div>
}

export default function OrganizationView({ controller }) {
  const { stage, organization, availableOrganizations, selectOrganization, userDetails, busy, receivedInvitations, invitationError, acceptingInvitations, onboardingTab, setOnboardingTab, acceptInvitation, rejectInvitation, members, membersPage, membersLoading, membersError, deletingMemberId, contacts, contactsPage, contactsLoading, contactsError, activeContactId, activeContact, contactDetailsLoading, contactDetailsError, contactAssignees, contactAssigneesLoading, contactAssigneesError, contactCreateOpen, contactSaving, contactCreateError, companyOptions, companyOptionsLoading, companyOptionsError, companies, companiesPage, companiesLoading, companiesError, leads, leadsPage, leadsMyLeads, leadsSummary, leadsSummaryOrganizationId, leadsLoading, leadsError, leadsSummaryError, companyFormOpen, activeCompany, companySaving, companyFormError, deletingCompanyId, teamTab, sentInvitations, sentInvitationsPage, sentInvitationsLoading, sentInvitationsError, revokingInvitationId, inviteModalOpen, loadWorkspace, createOrganization, inviteMember, finishInviting, signOut, showMembers, removeMember, showSentInvitations, revokeSentInvitation, showOverview, showLeads, showContacts, showCompanies, openCompanyCreate, openCompanyEdit, closeCompanyForm, saveCompany, deleteCompany, openContactDetails, closeContactDetails, loadContactAssignees, openContactCreate, closeContactCreate, createContact, patchContact, updateContactAddress, loadCompanyOptions, createCompanyForContact, startInviting, closeInviteModal } = controller
  const { showToast } = controller
  const { activeLeadId, activeLead, leadDetailsLoading, leadDetailsError, leadStatusHistory, leadStatusHistoryPage, leadStatusHistoryLoading, leadStatusHistoryError, leadStatusSaving, openLeadDetails, closeLeadDetails, loadLeadStatusHistory, changeLeadStatus } = controller
  const userName = [userDetails?.firstName, userDetails?.lastName].filter(Boolean).join(' ') || userDetails?.username || 'Account'
  const userEmail = userDetails?.email || userDetails?.username || 'Signed-in user'
  const userInitials = [userDetails?.firstName, userDetails?.lastName].filter(Boolean).map((name) => name[0]).join('').slice(0, 2).toUpperCase()
    || (userDetails?.username || userDetails?.email || 'U').slice(0, 1).toUpperCase()
  const newLeadsCount = Number(leadsSummary.find(({ status }) => status === 'NEW')?.total || 0)
  const showNewLeadsCount = Boolean(organization?.id)
    && leadsSummaryOrganizationId === organization.id
    && newLeadsCount > 0

  return <main className="min-h-screen bg-[#f5f6f4] text-slate-900">
    <div className={['home', 'team', 'contacts', 'companies', 'leads'].includes(stage) ? 'w-full' : 'mx-auto w-full max-w-3xl px-5 py-6'}>
      {!['home', 'team', 'contacts', 'companies', 'leads'].includes(stage) && <header className="org-header"><Brand /><div className="org-header-actions"><span className="org-header-workspace">Customer workspace</span><span className="org-header-divider" /><button className="org-signout" onClick={signOut}>Sign out <ArrowRight size={15} /></button></div></header>}

      {stage === 'loading' && <section className="org-card" aria-live="polite">
        <div className="eyebrow"><Sparkles size={14} /> YOUR CUSTOMER WORKSPACE</div>
        <h1>Finding your organization</h1>
        <p className="intro">We’re loading your organizations…</p>
        <div className="loading-indicator" role="status"><span /> Checking your workspace</div>
      </section>}

      {stage === 'organization-error' && <section className="org-card">
        <div className="eyebrow"><Sparkles size={14} /> YOUR CUSTOMER WORKSPACE</div>
        <h1>We couldn’t load your organizations</h1>
        <p className="intro">Try again to continue to your workspace.</p>
        <button className="submit-button mt-4" type="button" onClick={loadWorkspace}>Try again <ArrowRight size={16} /></button>
      </section>}

      {stage === 'organization-selection' && <section className="org-card organization-selection-card">
        <div className="eyebrow"><Building2 size={14} /> YOUR CUSTOMER WORKSPACE</div>
        <h1>Choose your workspace</h1>
        <p className="intro">Select the organization you want to use as your default workspace.</p>
        <div className="organization-selection-list" aria-label="Your organizations">
          {availableOrganizations.map((availableOrganization) => <button
            type="button"
            className="organization-selection-option"
            key={availableOrganization.id}
            onClick={() => selectOrganization(availableOrganization.id)}
          >
            <span className="organization-icon"><Building2 size={19} /></span>
            <span className="organization-selection-copy">
              <strong>{availableOrganization.name || 'Untitled organization'}</strong>
              <small>Open this workspace</small>
            </span>
            <ArrowRight size={17} />
          </button>)}
        </div>
      </section>}

      {stage === 'onboarding' && <section className="org-card onboarding-card">
        <div className="eyebrow"><Sparkles size={14} /> YOUR CUSTOMER WORKSPACE</div>
        <h1>Choose your workspace</h1>
        <p className="intro">Accept an invitation to join your team, or create a new organization.</p>
        <div className="onboarding-tabs" role="tablist" aria-label="Workspace options">
          <button type="button" role="tab" aria-selected={onboardingTab === 'invitations'} className={onboardingTab === 'invitations' ? 'active' : ''} onClick={() => setOnboardingTab('invitations')}>Invitations{receivedInvitations.length > 0 ? ` (${receivedInvitations.length})` : ''}</button>
          <button type="button" role="tab" aria-selected={onboardingTab === 'create'} className={onboardingTab === 'create' ? 'active' : ''} onClick={() => setOnboardingTab('create')}>Create organization</button>
        </div>
        {onboardingTab === 'invitations' && <InvitationsPanel invitations={receivedInvitations} invitationError={invitationError} accepting={acceptingInvitations} onAccept={acceptInvitation} onReject={rejectInvitation} />}
        {onboardingTab === 'create' && <><h2 className="create-org-heading">Create your organization</h2><p className="intro create-org-intro">You’ll be its owner and can invite your team next.</p>
        <form onSubmit={createOrganization} className="org-form">
          <Field label="Organization name" name="name" placeholder="Acme Studio" required maxLength="50" />
          <Field label="Organization email" name="email" type="email" placeholder="hello@company.com" required maxLength="50" />
          <Field label="Phone" name="phone" type="tel" placeholder="+1 (555) 000-0000" maxLength="50" />
          <Field label="Business category" name="businessCategory" placeholder="Consulting" maxLength="100" />
          <Field label="Website" name="website" type="url" placeholder="https://company.com" maxLength="255" />
          <Field label="Address" name="address" placeholder="Street address" maxLength="255" />
          <Field label="Country" name="country" placeholder="United States" maxLength="60" />
          <button className="submit-button col-span-full" type="submit" disabled={busy}>{busy ? 'Creating…' : 'Create organization'} <ArrowRight size={16} /></button>
        </form>
        </>}
      </section>}

      {stage === 'invite' && <section className="org-card">
        <div className="eyebrow"><Mail size={14} /> YOUR TEAM</div>
        <h1>Invite people to {organization?.name}</h1>
        <p className="intro">Send a teammate an invitation to join your organization.</p>
        <form onSubmit={inviteMember} className="space-y-[17px]">
          <Field label="User email" name="inviteeReference" type="email" placeholder="teammate@company.com" required />
          <label className="block"><span className="mb-2 block text-[13px] font-medium text-slate-700">Role</span><span className="input-wrap"><select name="intendedRole" defaultValue="MEMBER" required><option value="MEMBER">Member</option><option value="ADMIN">Admin</option></select></span></label>
          <button className="submit-button" type="submit" disabled={busy}>{busy ? 'Sending…' : 'Send invitation'} <ArrowRight size={16} /></button>
        </form>
        <button className="skip-button" type="button" onClick={finishInviting}>I’ll invite people later</button>
      </section>}

      {['home', 'team', 'contacts', 'companies', 'leads'].includes(stage) && <section className="crm-shell">
        <aside className="crm-sidebar">
          <Brand />
          <button className="workspace-picker"><span className="workspace-avatar">{(organization?.name || 'N').slice(0, 1).toUpperCase()}</span><span className="workspace-picker-copy"><strong>{organization?.name || 'Workspace'}</strong><small>CRM workspace</small></span><ChevronDown size={15} /></button>
          <span className="nav-label">WORKSPACE</span>
          <nav className="crm-nav" aria-label="Main navigation">
            <a className={stage === 'home' ? 'selected' : ''} href="#dashboard" onClick={(event) => { event.preventDefault(); showOverview() }}><LayoutDashboard size={17} /> Overview</a>
            <a className={stage === 'leads' ? 'selected' : ''} href="#leads" onClick={(event) => { event.preventDefault(); showLeads() }}><UserRound size={17} /> Leads{showNewLeadsCount && <span className="nav-count" aria-label={`${newLeadsCount} new leads`}>{newLeadsCount > 99 ? '99+' : newLeadsCount}</span>}</a>
            <a className={stage === 'contacts' ? 'selected' : ''} href="#contacts" onClick={(event) => { event.preventDefault(); showContacts() }}><ContactRound size={17} /> Contacts</a>
            <a className={stage === 'companies' ? 'selected' : ''} href="#companies" onClick={(event) => { event.preventDefault(); showCompanies() }}><Building2 size={17} /> Companies</a>
            <a href="#deals"><WalletCards size={17} /> Deals <span className="nav-soon">Soon</span></a>
            <a href="#tasks"><CheckSquare size={17} /> Tasks <span className="nav-soon">Soon</span></a>
            <a href="#reports"><BarChart3 size={17} /> Reports <span className="nav-soon">Soon</span></a>
            <a className={stage === 'team' ? 'selected' : ''} href="#team" onClick={(event) => { event.preventDefault(); showMembers() }}><Users size={17} /> Team</a>
          </nav>
          <div className="sidebar-bottom"><a href="#settings"><Settings size={17} /> Settings</a></div>
        </aside>
        <div className="crm-main" id="dashboard">
          <header className="crm-topbar">
            <div className="topbar-page"><span className="topbar-context">{organization?.name || 'Workspace'}</span><span className="topbar-divider">/</span><strong>{stage === 'team' ? 'Team' : stage === 'contacts' ? 'Contacts' : stage === 'companies' ? 'Companies' : stage === 'leads' ? 'Leads' : 'Overview'}</strong></div>
            <div className="topbar-actions">
              <button className="icon-button" aria-label="Help"><CircleHelp size={19} /></button>
              <NotificationMenu organizationId={organization?.id} />
              <span className="topbar-separator" />
              <button className="account-button" type="button" aria-label={`${userName} account`}><span className="user-avatar">{userInitials}</span><span className="account-copy"><strong>{userName}</strong><small>{userEmail}</small></span><ChevronDown size={15} /></button>
              <button className="topbar-signout" onClick={signOut}>Sign out</button>
            </div>
          </header>
          {stage === 'team' ? <MembersDirectory organization={organization} members={members} page={membersPage} loading={membersLoading} error={membersError} deletingMemberId={deletingMemberId} onPage={showMembers} onRemoveMember={removeMember} onInvite={startInviting} tab={teamTab} onTabChange={(tab) => tab === 'members' ? showMembers() : showSentInvitations()} invitations={sentInvitations} invitationsPage={sentInvitationsPage} invitationsLoading={sentInvitationsLoading} invitationsError={sentInvitationsError} revokingInvitationId={revokingInvitationId} onRevokeInvitation={revokeSentInvitation} onInvitationsPage={showSentInvitations} /> : stage === 'leads' ? <LeadsView organization={organization} showToast={showToast} leads={leads} pageInfo={leadsPage} myLeads={leadsMyLeads} activeLeadId={activeLeadId} activeLead={activeLead} leadDetailsLoading={leadDetailsLoading} leadDetailsError={leadDetailsError} statusHistory={leadStatusHistory} statusHistoryPage={leadStatusHistoryPage} statusHistoryLoading={leadStatusHistoryLoading} statusHistoryError={leadStatusHistoryError} statusSaving={leadStatusSaving} onLoadStatusHistory={loadLeadStatusHistory} onChangeLeadStatus={changeLeadStatus} summaries={leadsSummary} loading={leadsLoading} error={leadsError} summaryError={leadsSummaryError} onOpenLead={openLeadDetails} onCloseLead={closeLeadDetails} onRetryLead={() => openLeadDetails(activeLeadId)} onPage={showLeads} onReload={() => showLeads(leadsPage.page, leadsMyLeads)} /> : stage === 'contacts' ? <ContactsView organization={organization} contacts={contacts} pageInfo={contactsPage} loading={contactsLoading} error={contactsError} activeContactId={activeContactId} activeContact={activeContact} detailsLoading={contactDetailsLoading} detailsError={contactDetailsError} contactAssignees={contactAssignees} contactAssigneesLoading={contactAssigneesLoading} contactAssigneesError={contactAssigneesError} companyOptions={companyOptions} companyOptionsLoading={companyOptionsLoading} companyOptionsError={companyOptionsError} onLoadCompanyOptions={loadCompanyOptions} onCreateCompany={createCompanyForContact} onLoadContactAssignees={loadContactAssignees} createOpen={contactCreateOpen} saving={contactSaving} createError={contactCreateError} onOpenContact={openContactDetails} onBackToContacts={closeContactDetails} onRetryContact={() => openContactDetails(activeContactId)} onPatchContact={patchContact} onUpdateContactAddress={updateContactAddress} onOpenCreate={openContactCreate} onCloseCreate={closeContactCreate} onCreate={createContact} onPage={(page) => showContacts(page)} onReload={() => showContacts(contactsPage.page)} /> : stage === 'companies' ? <CompaniesView organization={organization} companies={companies} pageInfo={companiesPage} loading={companiesLoading} error={companiesError} companyFormOpen={companyFormOpen} activeCompany={activeCompany} saving={companySaving} formError={companyFormError} deletingCompanyId={deletingCompanyId} onOpenCreate={openCompanyCreate} onOpenEdit={openCompanyEdit} onCloseForm={closeCompanyForm} onSave={saveCompany} onDelete={deleteCompany} onPage={showCompanies} onReload={() => showCompanies(companiesPage.page)} /> : <div className="crm-content">
            <div className="dashboard-heading"><div><div className="eyebrow"><Sparkles size={14} /> YOUR CUSTOMER WORKSPACE</div><h1>Good to see you</h1><p>Here’s what’s happening with {organization?.name || 'your business'}.</p></div><button className="primary-action" type="button" onClick={() => { showContacts(); openContactCreate() }}><Plus size={16} /> Add contact</button></div>
            <div className="dashboard-cards">
              <article className="metric-card"><div className="metric-label"><span>Total contacts</span><span className="metric-icon green"><ContactRound size={17} /></span></div><strong>—</strong><small>Browse your contact directory</small></article>
              <article className="metric-card"><div className="metric-label"><span>Open deals</span><span className="metric-icon blue"><WalletCards size={17} /></span></div><strong>—</strong><small>Sales pipeline coming soon</small></article>
              <article className="metric-card"><div className="metric-label"><span>Tasks due</span><span className="metric-icon amber"><CheckSquare size={17} /></span></div><strong>—</strong><small>Task tracking coming soon</small></article>
              <article className="metric-card"><div className="metric-label"><span>Revenue</span><span className="metric-icon violet"><BarChart3 size={17} /></span></div><strong>—</strong><small>Reports coming soon</small></article>
            </div>
            <div className="dashboard-grid">
              <section className="dashboard-panel activity-panel"><div className="panel-heading"><div><h2>Recent activity</h2><p>Your latest customer updates will appear here.</p></div><button className="quiet-action" type="button" disabled>View all</button></div><div className="empty-state"><span className="empty-icon"><ContactRound size={22} /></span><strong>Your CRM starts here</strong><p>When you add contacts and deals, you’ll see updates and activity in this space.</p><button className="text-action" type="button" onClick={() => { showContacts(); openContactCreate() }}><Plus size={15} /> Add your first contact</button></div></section>
              <section className="dashboard-panel tasks-panel"><div className="panel-heading"><div><h2>Upcoming tasks</h2><p>Keep your next steps in view.</p></div><CalendarDays size={17} className="panel-muted-icon" /></div><div className="task-empty"><CheckSquare size={18} /><span>No tasks yet</span></div><button className="outline-action" type="button" disabled title="Task tracking is coming soon"><Plus size={15} /> Create a task</button></section>
            </div>
          </div>}
          {stage === 'team' && inviteModalOpen && <InviteMemberModal onSubmit={inviteMember} onClose={closeInviteModal} busy={busy} />}
        </div>
      </section>}
    </div>
  </main>
}
