import { useEffect, useRef, useState } from 'react'
import { authModel } from '../models/authModel.js'
import { contactModel } from '../models/contactModel.js'
import { organizationModel } from '../models/organizationModel.js'
import { hasStoredSession, setAccessToken, setRefreshToken } from '../models/apiModel.js'

export function useOrganizationController() {
  const [stage, setStage] = useState(() => hasStoredSession() ? 'loading' : 'auth')
  const [organization, setOrganization] = useState(null)
  const [userDetails, setUserDetails] = useState(null)
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState(null)
  const [invitationMessage, setInvitationMessage] = useState(null)
  const [sentInvitationMessage, setSentInvitationMessage] = useState(null)
  const [receivedInvitations, setReceivedInvitations] = useState([])
  const [selectedInvitationIds, setSelectedInvitationIds] = useState([])
  const [onboardingTab, setOnboardingTab] = useState('invitations')
  const [invitationError, setInvitationError] = useState(null)
  const [acceptingInvitations, setAcceptingInvitations] = useState(false)
  const [members, setMembers] = useState([])
  const [membersPage, setMembersPage] = useState(0)
  const [membersLoading, setMembersLoading] = useState(false)
  const [membersError, setMembersError] = useState(null)
  const [deletingMemberId, setDeletingMemberId] = useState(null)
  const [contacts, setContacts] = useState([])
  const [contactsPage, setContactsPage] = useState({ page: 0, pageSize: 12, totalElements: 0, totalPages: 0, hasNext: false, hasPrevious: false })
  const [contactsLoading, setContactsLoading] = useState(false)
  const [contactsError, setContactsError] = useState(null)
  const [activeContactId, setActiveContactId] = useState(null)
  const [activeContact, setActiveContact] = useState(null)
  const [contactDetailsLoading, setContactDetailsLoading] = useState(false)
  const [contactDetailsError, setContactDetailsError] = useState(null)
  const [contactAssignees, setContactAssignees] = useState([])
  const [contactAssigneesLoading, setContactAssigneesLoading] = useState(false)
  const [contactAssigneesError, setContactAssigneesError] = useState(null)
  const [contactCreateOpen, setContactCreateOpen] = useState(false)
  const [contactSaving, setContactSaving] = useState(false)
  const [contactCreateError, setContactCreateError] = useState(null)
  const [teamTab, setTeamTab] = useState('members')
  const [sentInvitations, setSentInvitations] = useState([])
  const [sentInvitationsPage, setSentInvitationsPage] = useState(0)
  const [sentInvitationsLoading, setSentInvitationsLoading] = useState(false)
  const [sentInvitationsError, setSentInvitationsError] = useState(null)
  const [revokingInvitationId, setRevokingInvitationId] = useState(null)
  const [inviteModalOpen, setInviteModalOpen] = useState(false)
  const bootstrapStarted = useRef(false)
  const sessionExpired = useRef(false)
  const contactsRequest = useRef(0)
  const contactDetailsRequest = useRef(0)
  const contactAssigneesRequest = useRef(0)

  useEffect(() => {
    function returnToSignIn() {
      sessionExpired.current = true
      organizationModel.clearDefaultOrganization()
      setOrganization(null)
      setUserDetails(null)
      setStage('auth')
    }
    window.addEventListener('crm:session-expired', returnToSignIn)
    return () => window.removeEventListener('crm:session-expired', returnToSignIn)
  }, [])

  useEffect(() => {
    if (!sentInvitationMessage) return undefined
    const timeoutId = window.setTimeout(() => setSentInvitationMessage(null), 4000)
    return () => window.clearTimeout(timeoutId)
  }, [sentInvitationMessage])

  useEffect(() => {
    if (!message) return undefined
    const timeoutId = window.setTimeout(() => setMessage(null), 4000)
    return () => window.clearTimeout(timeoutId)
  }, [message])

  useEffect(() => {
    if (!invitationMessage) return undefined
    const timeoutId = window.setTimeout(() => setInvitationMessage(null), 4000)
    return () => window.clearTimeout(timeoutId)
  }, [invitationMessage])

  async function loadWorkspace() {
    sessionExpired.current = false
    setMessage(null)
    setInvitationError(null)
    setStage('loading')
    const savedOrganization = organizationModel.getDefaultOrganization()
    try {
      const [invitationResult, userDetailsResult] = await Promise.allSettled([
        organizationModel.getMyInvitations(),
        authModel.getDetails(),
      ])
      setUserDetails(userDetailsResult.status === 'fulfilled' ? userDetailsResult.value : null)
      if (sessionExpired.current) {
        setStage('auth')
        return
      }
      let invitations = []
      if (invitationResult.status === 'fulfilled') {
        invitations = invitationResult.value || []
        setReceivedInvitations(invitations)
        setSelectedInvitationIds([])
      } else {
        setReceivedInvitations([])
        setInvitationError(invitationResult.reason.message || 'Could not load your invitations.')
      }
      if (savedOrganization?.id) {
        const organizations = await organizationModel.getOrganizations()
        const selected = organizations.find(({ id }) => id === savedOrganization.id)
        if (selected) {
          organizationModel.saveDefaultOrganization(selected)
          setOrganization(selected)
          setStage('home')
          return
        }
      }
      organizationModel.clearDefaultOrganization()
      setOrganization(null)
      setOnboardingTab(invitations.length ? 'invitations' : 'create')
      setStage('onboarding')
    } catch (error) {
      if (sessionExpired.current) {
        setStage('auth')
        return
      }
      setMessage({ type: 'error', text: error.message })
      setStage('organization-error')
    }
  }

  function toggleInvitation(invitationId) {
    setSelectedInvitationIds((selected) => selected.includes(invitationId)
      ? selected.filter((id) => id !== invitationId)
      : [...selected, invitationId])
  }

  async function acceptSelectedInvitations() {
    if (!selectedInvitationIds.length) return
    setAcceptingInvitations(true)
    setInvitationMessage(null)
    const results = await Promise.allSettled(selectedInvitationIds.map((id) => organizationModel.acceptInvitation(id)))
    const acceptedIds = selectedInvitationIds.filter((_, index) => results[index].status === 'fulfilled')
    const failures = results.filter((result) => result.status === 'rejected')
    if (acceptedIds.length) {
      const firstAccepted = receivedInvitations.find(({ invitationId }) => acceptedIds.includes(invitationId))
      setReceivedInvitations((invitations) => invitations.filter((invitation) => !acceptedIds.includes(invitation.invitationId)))
      setSelectedInvitationIds((selected) => selected.filter((id) => !acceptedIds.includes(id)))
      setInvitationMessage({ type: 'success', text: `${acceptedIds.length} invitation${acceptedIds.length === 1 ? '' : 's'} accepted.` })
      const organizations = await organizationModel.getOrganizations()
      const selected = organizations.find(({ id }) => id === firstAccepted?.organizationId) || organizations[0]
      if (selected) {
        organizationModel.saveDefaultOrganization(selected)
        setOrganization(selected)
        setStage('home')
      } else {
        await loadWorkspace()
      }
    }
    if (failures.length) {
      setInvitationMessage({ type: 'error', text: failures[0].reason.message || 'Could not accept the selected invitation(s).' })
    }
    setAcceptingInvitations(false)
  }

  async function acceptInvitation(invitation) {
    setAcceptingInvitations(true)
    setInvitationMessage(null)
    try {
      await organizationModel.acceptInvitation(invitation.invitationId)
      const organizations = await organizationModel.getOrganizations()
      const selected = organizations.find(({ id }) => id === invitation.organizationId) || organizations[0]
      if (selected) {
        organizationModel.saveDefaultOrganization(selected)
        setOrganization(selected)
        setStage('home')
      } else {
        setReceivedInvitations((items) => items.filter(({ invitationId }) => invitationId !== invitation.invitationId))
        setInvitationMessage({ type: 'success', text: 'Invitation accepted.' })
      }
    } catch (error) {
      setInvitationMessage({ type: 'error', text: error.message })
    } finally {
      setAcceptingInvitations(false)
    }
  }

  async function rejectInvitation(invitation) {
    setAcceptingInvitations(true)
    setInvitationMessage(null)
    try {
      await organizationModel.rejectInvitation(invitation.invitationId)
      setReceivedInvitations((items) => items.filter(({ invitationId }) => invitationId !== invitation.invitationId))
      setSelectedInvitationIds((selected) => selected.filter((id) => id !== invitation.invitationId))
      setInvitationMessage({ type: 'success', text: 'Invitation rejected.' })
    } catch (error) {
      setInvitationMessage({ type: 'error', text: error.message || 'Could not reject the invitation.' })
    } finally {
      setAcceptingInvitations(false)
    }
  }

  async function createOrganization(event) {
    event.preventDefault()
    setBusy(true)
    setMessage(null)
    const data = new FormData(event.currentTarget)
    const payload = Object.fromEntries(['name', 'email', 'phone', 'businessCategory', 'website', 'address', 'country']
      .map((key) => [key, data.get(key) || '']))
    try {
      const created = await organizationModel.createOrganization(payload)
      organizationModel.saveDefaultOrganization(created)
      setOrganization(created)
      setStage('invite')
    } catch (error) {
      setMessage({ type: 'error', text: error.message })
    } finally {
      setBusy(false)
    }
  }

  async function inviteMember(event) {
    event.preventDefault()
    const form = event.currentTarget
    setBusy(true)
    setSentInvitationMessage(null)
    const data = new FormData(form)
    try {
      await organizationModel.inviteMember(organization.id, {
        inviteeReference: data.get('inviteeReference'),
        inviteeReferenceType: 'EMAIL',
        intendedRole: data.get('intendedRole'),
      })
      setSentInvitationMessage({ type: 'success', text: 'Invitation sent.' })
      form.reset()
      if (inviteModalOpen) {
        setInviteModalOpen(false)
        await showSentInvitations(0)
      }
    } catch (error) {
      setSentInvitationMessage({ type: 'error', text: error.message })
    } finally {
      setBusy(false)
    }
  }

  function finishInviting() { setStage('home') }
  async function showMembers(page = 0) {
    if (!organization?.id) return
    setStage('team')
    setTeamTab('members')
    setMembersLoading(true)
    setMembersError(null)
    try {
      const result = await organizationModel.getMembers(organization.id, page)
      setMembers(Array.isArray(result) ? result : [])
      setMembersPage(page)
    } catch (error) {
      setMembersError(error.message)
    } finally {
      setMembersLoading(false)
    }
  }
  async function showContacts(page = 0) {
    if (!organization?.id) return
    const requestId = ++contactsRequest.current
    ++contactDetailsRequest.current
    setActiveContactId(null)
    setActiveContact(null)
    setContactDetailsError(null)
    setStage('contacts')
    setContactsLoading(true)
    setContactsError(null)
    try {
      const result = await contactModel.getContacts(organization.id, page, contactsPage.pageSize)
      if (requestId !== contactsRequest.current) return
      setContacts(Array.isArray(result?.content) ? result.content : [])
      setContactsPage({
        page: result?.page ?? page,
        pageSize: result?.pageSize ?? contactsPage.pageSize,
        totalElements: result?.totalElements ?? 0,
        totalPages: result?.totalPages ?? 0,
        hasNext: Boolean(result?.hasNext),
        hasPrevious: Boolean(result?.hasPrevious),
      })
    } catch (error) {
      if (requestId === contactsRequest.current) setContactsError(error.message || 'Could not load contacts.')
    } finally {
      if (requestId === contactsRequest.current) setContactsLoading(false)
    }
  }
  async function openContactDetails(contactId) {
    if (!organization?.id) return
    const requestId = ++contactDetailsRequest.current
    setActiveContactId(contactId)
    setActiveContact(null)
    setContactDetailsLoading(true)
    setContactDetailsError(null)
    try {
      const result = await contactModel.getContact(organization.id, contactId)
      if (requestId === contactDetailsRequest.current) setActiveContact(result)
    } catch (error) {
      if (requestId === contactDetailsRequest.current) setContactDetailsError(error.message || 'Could not load contact details.')
    } finally {
      if (requestId === contactDetailsRequest.current) setContactDetailsLoading(false)
    }
  }
  function closeContactDetails() {
    ++contactDetailsRequest.current
    setActiveContactId(null)
    setActiveContact(null)
    setContactDetailsLoading(false)
    setContactDetailsError(null)
  }
  async function loadContactAssignees() {
    if (!organization?.id || contactAssigneesLoading) return
    const requestId = ++contactAssigneesRequest.current
    const pageSize = 100
    let page = 0
    const allMembers = []
    setContactAssigneesLoading(true)
    setContactAssignees([])
    setContactAssigneesError(null)
    try {
      while (true) {
        const result = await organizationModel.getMembers(organization.id, page, pageSize)
        const currentPage = Array.isArray(result) ? result : []
        allMembers.push(...currentPage)
        if (currentPage.length < pageSize) break
        page += 1
      }
      if (requestId === contactAssigneesRequest.current) setContactAssignees(allMembers)
    } catch (error) {
      if (requestId === contactAssigneesRequest.current) setContactAssigneesError(error.message || 'Could not load organization members.')
    } finally {
      if (requestId === contactAssigneesRequest.current) setContactAssigneesLoading(false)
    }
  }
  function openContactCreate() {
    setContactCreateError(null)
    setContactCreateOpen(true)
  }
  function closeContactCreate() {
    if (contactSaving) return
    setContactCreateOpen(false)
    setContactCreateError(null)
  }
  async function createContact(event) {
    event.preventDefault()
    if (!organization?.id) return
    const form = event.currentTarget
    const data = new FormData(form)
    const notes = String(data.get('notes') || '').split(/\r?\n/).map((note) => note.trim()).filter(Boolean)
    const payload = {
      firstName: data.get('firstName') || null,
      lastName: data.get('lastName'),
      email: data.get('email') || null,
      phone: data.get('phone') || null,
      notes,
    }
    setContactSaving(true)
    setContactCreateError(null)
    try {
      await contactModel.createContact(organization.id, payload)
      setContactCreateOpen(false)
      await showContacts(0)
      setMessage({ type: 'success', text: 'Contact added.' })
    } catch (error) {
      setContactCreateError(error.message || 'Could not save this contact.')
    } finally {
      setContactSaving(false)
    }
  }
  async function showSentInvitations(page = 0) {
    if (!organization?.id) return
    setStage('team')
    setTeamTab('invitations')
    setSentInvitationsLoading(true)
    setSentInvitationsError(null)
    try {
      const result = await organizationModel.getSentInvitations(organization.id, page)
      setSentInvitations(Array.isArray(result) ? result : [])
      setSentInvitationsPage(page)
    } catch (error) {
      setSentInvitationsError(error.message)
    } finally {
      setSentInvitationsLoading(false)
    }
  }
  async function removeMember(member) {
    if (!organization?.id || !member?.userId) return
    setDeletingMemberId(member.userId)
    setMessage(null)
    try {
      await organizationModel.removeMember(organization.id, member.userId)
      const remainingMembers = members.filter(({ userId }) => userId !== member.userId)
      setMembers(remainingMembers)
      if (!remainingMembers.length && membersPage > 0) {
        await showMembers(membersPage - 1)
      }
      setMessage({ type: 'success', text: `${member.username || member.email || 'Member'} removed from the organization.` })
    } catch (error) {
      setMessage({ type: 'error', text: error.message || 'Could not remove this member.' })
    } finally {
      setDeletingMemberId(null)
    }
  }
  async function revokeSentInvitation(invitation) {
    if (!organization?.id || !invitation?.invitationId) return
    setRevokingInvitationId(invitation.invitationId)
    setSentInvitationMessage(null)
    try {
      await organizationModel.revokeInvitation(organization.id, invitation.invitationId)
      setSentInvitations((items) => items.map((item) => item.invitationId === invitation.invitationId
        ? { ...item, status: 'REVOKED' }
        : item))
      setSentInvitationMessage({ type: 'success', text: 'Invitation revoked.' })
    } catch (error) {
      setSentInvitationMessage({ type: 'error', text: error.message || 'Could not revoke the invitation.' })
    } finally {
      setRevokingInvitationId(null)
    }
  }
  function showOverview() { setStage('home') }
  function startInviting() {
    setSentInvitationMessage(null)
    setInviteModalOpen(true)
  }
  function closeInviteModal() { setInviteModalOpen(false) }
  function dismissMessage() { setMessage(null) }
  function dismissInvitationMessage() { setInvitationMessage(null) }
  function dismissSentInvitationMessage() { setSentInvitationMessage(null) }
  function signOut() {
    setAccessToken(null)
    setRefreshToken(null)
    organizationModel.clearDefaultOrganization()
    setOrganization(null)
    setUserDetails(null)
    setMessage(null)
    setStage('auth')
  }

  useEffect(() => {
    if (bootstrapStarted.current) return
    bootstrapStarted.current = true
    if (hasStoredSession()) loadWorkspace()
  }, [])

  return {
    stage, organization, userDetails, busy, message, invitationMessage, sentInvitationMessage, onboardingTab, setOnboardingTab,
    receivedInvitations, selectedInvitationIds, invitationError, acceptingInvitations,
    members, membersPage, membersLoading, membersError, deletingMemberId,
    contacts, contactsPage, contactsLoading, contactsError, activeContactId, activeContact, contactDetailsLoading, contactDetailsError, contactAssignees, contactAssigneesLoading, contactAssigneesError, contactCreateOpen, contactSaving, contactCreateError,
    teamTab, sentInvitations, sentInvitationsPage, sentInvitationsLoading, sentInvitationsError, revokingInvitationId, inviteModalOpen,
    loadWorkspace, createOrganization, inviteMember, finishInviting, signOut,
    dismissMessage, dismissInvitationMessage, dismissSentInvitationMessage,
    showMembers, removeMember, showSentInvitations, revokeSentInvitation, showOverview, showContacts, openContactDetails, closeContactDetails, loadContactAssignees,
    openContactCreate, closeContactCreate, createContact, startInviting, closeInviteModal,
    toggleInvitation, acceptSelectedInvitations, acceptInvitation, rejectInvitation,
  }
}
