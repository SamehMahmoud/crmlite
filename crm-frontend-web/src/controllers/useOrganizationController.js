import { useEffect, useRef, useState } from 'react'
import { organizationModel } from '../models/organizationModel.js'
import { hasStoredSession, setAccessToken, setRefreshToken } from '../models/apiModel.js'

export function useOrganizationController() {
  const [stage, setStage] = useState(() => hasStoredSession() ? 'loading' : 'auth')
  const [organization, setOrganization] = useState(null)
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState(null)
  const [invitationMessage, setInvitationMessage] = useState(null)
  const [sentInvitationMessage, setSentInvitationMessage] = useState(null)
  const [receivedInvitations, setReceivedInvitations] = useState([])
  const [selectedInvitationIds, setSelectedInvitationIds] = useState([])
  const [invitationError, setInvitationError] = useState(null)
  const [acceptingInvitations, setAcceptingInvitations] = useState(false)
  const [members, setMembers] = useState([])
  const [membersPage, setMembersPage] = useState(0)
  const [membersLoading, setMembersLoading] = useState(false)
  const [membersError, setMembersError] = useState(null)
  const [teamTab, setTeamTab] = useState('members')
  const [sentInvitations, setSentInvitations] = useState([])
  const [sentInvitationsPage, setSentInvitationsPage] = useState(0)
  const [sentInvitationsLoading, setSentInvitationsLoading] = useState(false)
  const [sentInvitationsError, setSentInvitationsError] = useState(null)
  const [inviteModalOpen, setInviteModalOpen] = useState(false)
  const bootstrapStarted = useRef(false)
  const sessionExpired = useRef(false)

  useEffect(() => {
    function returnToSignIn() {
      sessionExpired.current = true
      organizationModel.clearDefaultOrganization()
      setOrganization(null)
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
      const [organizationResult, invitationResult] = await Promise.allSettled([
        organizationModel.getOrganizations(),
        organizationModel.getMyInvitations(),
      ])
      if (invitationResult.status === 'fulfilled') {
        setReceivedInvitations(invitationResult.value || [])
        setSelectedInvitationIds([])
      } else {
        setReceivedInvitations([])
        setInvitationError(invitationResult.reason.message || 'Could not load your invitations.')
      }
      if (organizationResult.status === 'rejected') throw organizationResult.reason
      const organizations = organizationResult.value
      if (organizations.length) {
        const selected = organizations.find(({ id }) => id === savedOrganization?.id) || organizations[0]
        organizationModel.saveDefaultOrganization(selected)
        setOrganization(selected)
        setStage('home')
      } else {
        organizationModel.clearDefaultOrganization()
        setStage('create-organization')
      }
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
      setReceivedInvitations((invitations) => invitations.filter((invitation) => !acceptedIds.includes(invitation.invitationId)))
      setSelectedInvitationIds((selected) => selected.filter((id) => !acceptedIds.includes(id)))
      setInvitationMessage({ type: 'success', text: `${acceptedIds.length} invitation${acceptedIds.length === 1 ? '' : 's'} accepted.` })
      await loadWorkspace()
    }
    if (failures.length) {
      setInvitationMessage({ type: 'error', text: failures[0].reason.message || 'Could not accept the selected invitation(s).' })
    }
    setAcceptingInvitations(false)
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
    setMessage(null)
    setStage('auth')
  }

  useEffect(() => {
    if (bootstrapStarted.current) return
    bootstrapStarted.current = true
    if (hasStoredSession()) loadWorkspace()
  }, [])

  return {
    stage, organization, busy, message, invitationMessage, sentInvitationMessage,
    receivedInvitations, selectedInvitationIds, invitationError, acceptingInvitations,
    members, membersPage, membersLoading, membersError,
    teamTab, sentInvitations, sentInvitationsPage, sentInvitationsLoading, sentInvitationsError, inviteModalOpen,
    loadWorkspace, createOrganization, inviteMember, finishInviting, signOut,
    dismissMessage, dismissInvitationMessage, dismissSentInvitationMessage,
    showMembers, showSentInvitations, showOverview, startInviting, closeInviteModal,
    toggleInvitation, acceptSelectedInvitations,
  }
}
