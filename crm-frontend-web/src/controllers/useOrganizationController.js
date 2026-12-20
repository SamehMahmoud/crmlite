import { useEffect, useRef, useState } from 'react'
import { authModel } from '../models/authModel.js'
import { companyModel } from '../models/companyModel.js'
import { contactModel } from '../models/contactModel.js'
import { leadModel } from '../models/leadModel.js'
import { organizationModel } from '../models/organizationModel.js'
import { hasStoredSession, setAccessToken, setRefreshToken } from '../models/apiModel.js'

export function useOrganizationController() {
  const [stage, setStage] = useState(() => hasStoredSession() ? 'loading' : 'auth')
  const [organization, setOrganization] = useState(null)
  const [availableOrganizations, setAvailableOrganizations] = useState([])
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
  const [companies, setCompanies] = useState([])
  const [companiesPage, setCompaniesPage] = useState({ page: 0, pageSize: 12, totalElements: 0, totalPages: 0, hasNext: false, hasPrevious: false })
  const [companiesLoading, setCompaniesLoading] = useState(false)
  const [companiesError, setCompaniesError] = useState(null)
  const [leads, setLeads] = useState([])
  const [leadsPage, setLeadsPage] = useState({ page: 0, pageSize: 12, totalElements: 0, totalPages: 0, hasNext: false, hasPrevious: false })
  const [leadsMyLeads, setLeadsMyLeads] = useState(false)
  const [activeLeadId, setActiveLeadId] = useState(null)
  const [activeLead, setActiveLead] = useState(null)
  const [leadDetailsLoading, setLeadDetailsLoading] = useState(false)
  const [leadDetailsError, setLeadDetailsError] = useState(null)
  const [leadStatusHistory, setLeadStatusHistory] = useState([])
  const [leadStatusHistoryPage, setLeadStatusHistoryPage] = useState({ page: 0, pageSize: 10, totalElements: 0, totalPages: 0, hasNext: false, hasPrevious: false })
  const [leadStatusHistoryLoading, setLeadStatusHistoryLoading] = useState(false)
  const [leadStatusHistoryError, setLeadStatusHistoryError] = useState(null)
  const [leadStatusSaving, setLeadStatusSaving] = useState(false)
  const [leadsSummary, setLeadsSummary] = useState([])
  const [leadsSummaryOrganizationId, setLeadsSummaryOrganizationId] = useState(null)
  const [leadsLoading, setLeadsLoading] = useState(false)
  const [leadsError, setLeadsError] = useState(null)
  const [leadsSummaryError, setLeadsSummaryError] = useState(null)
  const [companyOptions, setCompanyOptions] = useState([])
  const [companyOptionsLoading, setCompanyOptionsLoading] = useState(false)
  const [companyOptionsError, setCompanyOptionsError] = useState(null)
  const [companyFormOpen, setCompanyFormOpen] = useState(false)
  const [activeCompany, setActiveCompany] = useState(null)
  const [companySaving, setCompanySaving] = useState(false)
  const [companyFormError, setCompanyFormError] = useState(null)
  const [deletingCompanyId, setDeletingCompanyId] = useState(null)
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
  const companiesRequest = useRef(0)
  const leadsRequest = useRef(0)
  const leadDetailsRequest = useRef(0)
  const leadStatusHistoryRequest = useRef(0)
  const companyOptionsRequest = useRef(0)
  const contactDetailsRequest = useRef(0)
  const contactAssigneesRequest = useRef(0)

  useEffect(() => {
    function returnToSignIn() {
      sessionExpired.current = true
      organizationModel.clearDefaultOrganization()
      setOrganization(null)
      setAvailableOrganizations([])
      setUserDetails(null)
      setStage('auth')
    }
    window.addEventListener('crm:session-expired', returnToSignIn)
    return () => window.removeEventListener('crm:session-expired', returnToSignIn)
  }, [])

  useEffect(() => {
    const organizationId = organization?.id
    if (!organizationId) return undefined

    let active = true
    leadModel.getSummaries(organizationId).then((summaries) => {
      if (!active) return
      if (!Array.isArray(summaries)) {
        setLeadsSummaryError('The server returned an invalid lead summary.')
        return
      }
      setLeadsSummary(summaries)
      setLeadsSummaryOrganizationId(organizationId)
      setLeadsSummaryError(null)
    }).catch((error) => {
      if (active) setLeadsSummaryError(error.message || 'Could not load lead summaries.')
    })

    return () => { active = false }
  }, [organization?.id])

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
      const [organizationsResult, invitationResult, userDetailsResult] = await Promise.allSettled([
        organizationModel.getOrganizations(),
        organizationModel.getMyInvitations(),
        authModel.getDetails(),
      ])
      setUserDetails(userDetailsResult.status === 'fulfilled' ? userDetailsResult.value : null)
      if (sessionExpired.current) {
        setStage('auth')
        return
      }
      if (organizationsResult.status !== 'fulfilled') throw organizationsResult.reason
      const organizations = organizationsResult.value
      if (!Array.isArray(organizations)) throw new Error('The server returned an invalid organizations list.')

      let invitations = []
      if (invitationResult.status === 'fulfilled') {
        invitations = invitationResult.value || []
        setReceivedInvitations(invitations)
        setSelectedInvitationIds([])
      } else {
        setReceivedInvitations([])
        setInvitationError(invitationResult.reason.message || 'Could not load your invitations.')
      }
      setAvailableOrganizations(organizations)
      if (savedOrganization?.id) {
        const selected = organizations.find(({ id }) => id === savedOrganization.id)
        if (selected) {
          organizationModel.saveDefaultOrganization(selected)
          setOrganization(selected)
          setAvailableOrganizations([])
          setStage('home')
          return
        }
      }
      organizationModel.clearDefaultOrganization()
      setOrganization(null)
      if (organizations.length) {
        setStage('organization-selection')
        return
      }
      setAvailableOrganizations([])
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

  function selectOrganization(organizationId) {
    const selected = availableOrganizations.find(({ id }) => id === organizationId)
    if (!selected) {
      setMessage({ type: 'error', text: 'That organization is no longer available. Try again.' })
      return
    }

    organizationModel.saveDefaultOrganization(selected)
    setOrganization(selected)
    setAvailableOrganizations([])
    setStage('home')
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
  async function loadCompanyOptions() {
    if (!organization?.id) return
    const requestId = ++companyOptionsRequest.current
    const pageSize = 100
    let page = 0
    const allCompanies = []
    setCompanyOptionsLoading(true)
    setCompanyOptionsError(null)
    try {
      while (true) {
        const result = await companyModel.getCompanies(organization.id, page, pageSize)
        allCompanies.push(...(Array.isArray(result?.content) ? result.content : []))
        if (!result?.hasNext || requestId !== companyOptionsRequest.current) break
        page += 1
      }
      if (requestId === companyOptionsRequest.current) {
        setCompanyOptions((current) => {
          const fetchedIds = new Set(allCompanies.map(({ id }) => id))
          const localAdditions = current.filter(({ id }) => !fetchedIds.has(id))
          return [...allCompanies, ...localAdditions].sort((first, second) => first.name.localeCompare(second.name))
        })
      }
    } catch (error) {
      if (requestId === companyOptionsRequest.current) setCompanyOptionsError(error.message || 'Could not load companies.')
    } finally {
      if (requestId === companyOptionsRequest.current) setCompanyOptionsLoading(false)
    }
  }
  async function showCompanies(page = 0) {
    if (!organization?.id) return
    const requestId = ++companiesRequest.current
    setCompanyFormOpen(false)
    setActiveCompany(null)
    setCompanyFormError(null)
    setStage('companies')
    setCompaniesLoading(true)
    setCompaniesError(null)
    try {
      const result = await companyModel.getCompanies(organization.id, page, companiesPage.pageSize)
      if (requestId !== companiesRequest.current) return
      setCompanies(Array.isArray(result?.content) ? result.content : [])
      setCompaniesPage({
        page: result?.page ?? page,
        pageSize: result?.pageSize ?? companiesPage.pageSize,
        totalElements: result?.totalElements ?? 0,
        totalPages: result?.totalPages ?? 0,
        hasNext: Boolean(result?.hasNext),
        hasPrevious: Boolean(result?.hasPrevious),
      })
    } catch (error) {
      if (requestId === companiesRequest.current) setCompaniesError(error.message || 'Could not load companies.')
    } finally {
      if (requestId === companiesRequest.current) setCompaniesLoading(false)
    }
  }
  function openCompanyCreate() {
    setActiveCompany(null)
    setCompanyFormError(null)
    setCompanyFormOpen(true)
  }
  function openCompanyEdit(company) {
    setActiveCompany(company)
    setCompanyFormError(null)
    setCompanyFormOpen(true)
  }
  function closeCompanyForm() {
    if (companySaving) return
    setCompanyFormOpen(false)
    setActiveCompany(null)
    setCompanyFormError(null)
  }
  async function saveCompany(event) {
    event.preventDefault()
    if (!organization?.id) return
    const data = new FormData(event.currentTarget)
    const optionalFields = ['commercialNumber', 'taxNumber', 'businessCategory', 'sicCode', 'phone', 'fax', 'email', 'website']
    const request = {
      name: String(data.get('name') || '').trim(),
      ...Object.fromEntries(optionalFields.map((field) => [field, String(data.get(field) || '').trim() || null])),
    }

    setCompanySaving(true)
    setCompanyFormError(null)
    try {
      if (activeCompany?.id) {
        await companyModel.updateCompany(organization.id, activeCompany.id, request)
      } else {
        await companyModel.createCompany(organization.id, request)
      }
      setCompanyFormOpen(false)
      setActiveCompany(null)
      await showCompanies(activeCompany?.id ? companiesPage.page : 0)
      setMessage({ type: 'success', text: activeCompany?.id ? 'Company updated.' : 'Company added.' })
    } catch (error) {
      setCompanyFormError(error.message || 'Could not save this company.')
    } finally {
      setCompanySaving(false)
    }
  }
  async function deleteCompany(company) {
    if (!organization?.id || !company?.id) return
    setDeletingCompanyId(company.id)
    setCompaniesError(null)
    try {
      await companyModel.deleteCompany(organization.id, company.id)
      const page = companies.length === 1 && companiesPage.page > 0 ? companiesPage.page - 1 : companiesPage.page
      await showCompanies(page)
      setMessage({ type: 'success', text: 'Company deleted.' })
    } catch (error) {
      setCompaniesError(error.message || 'Could not delete this company.')
    } finally {
      setDeletingCompanyId(null)
    }
  }
  async function openContactDetails(contactId) {
    if (!organization?.id) return
    void loadCompanyOptions()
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
    void loadCompanyOptions()
  }
  async function createCompanyForContact(request) {
    if (!organization?.id) throw new Error('Choose an organization before creating a company.')
    const createdCompany = await companyModel.createCompany(organization.id, request)
    setCompanyOptions((current) => [...current.filter(({ id }) => id !== createdCompany.id), createdCompany]
      .sort((first, second) => first.name.localeCompare(second.name)))
    setCompanyOptionsError(null)
    setMessage({ type: 'success', text: 'Company created and selected.' })
    return createdCompany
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
    const addressFields = ['country', 'state', 'city', 'district', 'street', 'buildingNumber', 'floorNumber', 'flatNumber', 'postalCode', 'latitude', 'longitude']
    function readAddress(prefix) {
      const values = Object.fromEntries(addressFields.map((field) => [field, String(data.get(`${prefix}.${field}`) || '').trim()]))
      if (!Object.values(values).some(Boolean)) return { address: null }
      if (!values.country) return { error: `Add a country to the ${prefix === 'primaryAddress' ? 'primary' : 'secondary'} address.` }
      return { address: {
        ...values,
        latitude: values.latitude ? Number(values.latitude) : null,
        longitude: values.longitude ? Number(values.longitude) : null,
      } }
    }
    const primaryAddress = readAddress('primaryAddress')
    const secondaryAddress = readAddress('secondaryAddress')
    if (primaryAddress.error || secondaryAddress.error) {
      setContactCreateError(primaryAddress.error || secondaryAddress.error)
      return
    }
    const otherContactInfo = {}
    const otherContactInfoText = String(data.get('otherContactInfo') || '')
    for (const line of otherContactInfoText.split(/\r?\n/).map((value) => value.trim()).filter(Boolean)) {
      const separator = line.indexOf(':')
      if (separator < 1 || !line.slice(separator + 1).trim()) {
        setContactCreateError('Format other contact information as “Label: value”, one item per line.')
        return
      }
      otherContactInfo[line.slice(0, separator).trim()] = line.slice(separator + 1).trim()
    }
    const payload = {
      firstName: data.get('firstName') || null,
      lastName: data.get('lastName'),
      preNameTitle: data.get('preNameTitle') || null,
      jobTitle: data.get('jobTitle') || null,
      gender: data.get('gender') || null,
      companyId: String(data.get('companyId') || '').trim() || null,
      birthDate: data.get('birthDate') ? `${data.get('birthDate')}T00:00:00Z` : null,
      email: data.get('email') || null,
      phone: data.get('phone') || null,
      otherContactInfo: Object.keys(otherContactInfo).length ? otherContactInfo : null,
      notes,
    }
    setContactSaving(true)
    setContactCreateError(null)
    let createdContact = null
    try {
      createdContact = await contactModel.createContact(organization.id, payload)
      for (const [slot, addressResult] of [['primary', primaryAddress], ['secondary', secondaryAddress]]) {
        if (!addressResult.address) continue
        try {
          await contactModel.createContactAddress(organization.id, createdContact.id, slot, addressResult.address)
        } catch (error) {
          throw new Error(`Contact was created, but its ${slot} address could not be saved: ${error.message}`)
        }
      }
      setContactCreateOpen(false)
      await showContacts(0)
      setMessage({ type: 'success', text: 'Contact added.' })
    } catch (error) {
      if (createdContact) {
        setContactCreateOpen(false)
        await showContacts(0)
        setMessage({ type: 'error', text: error.message || 'Contact was created, but its address could not be saved.' })
      } else {
        setContactCreateError(error.message || 'Could not save this contact.')
      }
    } finally {
      setContactSaving(false)
    }
  }
  function cacheUpdatedContact(contactId, updatedContact) {
    if (!updatedContact) return
    setActiveContact(updatedContact)
    setContacts((current) => current.map((contact) => contact.id === contactId
      ? { ...contact, ...updatedContact }
      : contact))
  }
  async function patchContact(contactId, path, value) {
    if (!organization?.id || !contactId) return
    await contactModel.patchContact(organization.id, contactId, [{ op: 'replace', path, value }])
    const updatedContact = await contactModel.getContact(organization.id, contactId)
    cacheUpdatedContact(contactId, updatedContact)
    setMessage({ type: 'success', text: 'Contact field updated.' })
    return updatedContact
  }
  async function updateContactAddress(contactId, slot, address) {
    if (!organization?.id || !contactId) return
    const currentContact = activeContact?.id === contactId
      ? activeContact
      : await contactModel.getContact(organization.id, contactId)
    const field = slot === 'primary' ? 'primaryAddress' : 'secondaryAddress'

    if (address === null) {
      if (currentContact[field]) await contactModel.deleteContactAddress(organization.id, contactId, slot)
    } else if (currentContact[field]) {
      await contactModel.updateContactAddress(organization.id, contactId, slot, address)
    } else {
      await contactModel.createContactAddress(organization.id, contactId, slot, address)
    }

    const updatedContact = await contactModel.getContact(organization.id, contactId)
    cacheUpdatedContact(contactId, updatedContact)
    const addressName = slot === 'primary' ? 'Primary' : 'Secondary'
    setMessage({ type: 'success', text: `${addressName} address updated.` })
    return updatedContact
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
  async function showLeads(page = 0, myLeads = leadsMyLeads) {
    if (!organization?.id) return
    setLeadsMyLeads(myLeads)
    const requestId = ++leadsRequest.current
    setStage('leads')
    setLeadsLoading(true)
    setLeadsError(null)
    setLeadsSummaryError(null)
    try {
      const [leadsResult, summaryResult] = await Promise.allSettled([
        leadModel.getLeads(organization.id, page, leadsPage.pageSize, myLeads),
        leadModel.getSummaries(organization.id),
      ])
      if (requestId !== leadsRequest.current) return

      if (leadsResult.status === 'fulfilled') {
        const result = leadsResult.value
        setLeads(Array.isArray(result?.content) ? result.content : [])
        setLeadsPage({
          page: result?.page ?? result?.number ?? page,
          pageSize: result?.pageSize ?? result?.size ?? leadsPage.pageSize,
          totalElements: result?.totalElements ?? 0,
          totalPages: result?.totalPages ?? 0,
          hasNext: Boolean(result?.hasNext ?? (result?.last === false)),
          hasPrevious: Boolean(result?.hasPrevious ?? (result?.first === false)),
        })
      } else {
        setLeadsError(leadsResult.reason.message || 'Could not load leads.')
      }

      if (summaryResult.status === 'fulfilled' && Array.isArray(summaryResult.value)) {
        setLeadsSummary(summaryResult.value)
        setLeadsSummaryOrganizationId(organization.id)
      } else if (summaryResult.status === 'rejected') {
        setLeadsSummaryError(summaryResult.reason.message || 'Could not load lead summaries.')
      } else {
        setLeadsSummaryError('The server returned an invalid lead summary.')
      }
    } finally {
      if (requestId === leadsRequest.current) setLeadsLoading(false)
    }
  }
  async function openLeadDetails(leadId) {
    if (!organization?.id || !leadId) return
    const requestId = ++leadDetailsRequest.current
    setActiveLeadId(leadId)
    setActiveLead(null)
    setLeadDetailsLoading(true)
    setLeadDetailsError(null)
    setLeadStatusHistory([])
    setLeadStatusHistoryPage({ page: 0, pageSize: 10, totalElements: 0, totalPages: 0, hasNext: false, hasPrevious: false })
    setLeadStatusHistoryError(null)
    void loadLeadStatusHistory(leadId, 0)
    try {
      const result = await leadModel.getLead(organization.id, leadId)
      if (requestId === leadDetailsRequest.current) setActiveLead(result)
    } catch (error) {
      if (requestId === leadDetailsRequest.current) setLeadDetailsError(error.message || 'Could not load lead details.')
    } finally {
      if (requestId === leadDetailsRequest.current) setLeadDetailsLoading(false)
    }
  }
  async function loadLeadStatusHistory(leadId, page = 0) {
    if (!organization?.id || !leadId) return
    const requestId = ++leadStatusHistoryRequest.current
    setLeadStatusHistoryLoading(true)
    setLeadStatusHistoryError(null)
    try {
      const result = await leadModel.getStatusHistory(organization.id, leadId, page, leadStatusHistoryPage.pageSize)
      if (requestId !== leadStatusHistoryRequest.current) return
      setLeadStatusHistory(Array.isArray(result?.content) ? result.content : [])
      setLeadStatusHistoryPage({
        page: result?.page ?? result?.number ?? page,
        pageSize: result?.pageSize ?? result?.size ?? leadStatusHistoryPage.pageSize,
        totalElements: result?.totalElements ?? 0,
        totalPages: result?.totalPages ?? 0,
        hasNext: Boolean(result?.hasNext ?? (result?.last === false)),
        hasPrevious: Boolean(result?.hasPrevious ?? (result?.first === false)),
      })
    } catch (error) {
      if (requestId === leadStatusHistoryRequest.current) {
        setLeadStatusHistoryError(error.message || 'Could not load lead status history.')
      }
    } finally {
      if (requestId === leadStatusHistoryRequest.current) setLeadStatusHistoryLoading(false)
    }
  }
  async function changeLeadStatus(leadId, status) {
    if (!organization?.id || !leadId || !status) return
    const detailRequestId = leadDetailsRequest.current
    setLeadStatusSaving(true)
    try {
      const result = await leadModel.changeStatus(organization.id, leadId, status)
      const updatedStatus = result?.newStatus || status
      setActiveLead((current) => current?.id === leadId ? { ...current, status: updatedStatus } : current)
      setLeads((current) => current.map((lead) => lead.id === leadId ? { ...lead, status: updatedStatus } : lead))
      showToast('Lead status updated.')
      if (detailRequestId === leadDetailsRequest.current) {
        await Promise.all([
          loadLeadStatusHistory(leadId, 0),
          showLeads(leadsPage.page, leadsMyLeads),
        ])
      }
      return result
    } finally {
      setLeadStatusSaving(false)
    }
  }
  function closeLeadDetails() {
    ++leadDetailsRequest.current
    ++leadStatusHistoryRequest.current
    setActiveLeadId(null)
    setActiveLead(null)
    setLeadDetailsLoading(false)
    setLeadDetailsError(null)
    setLeadStatusHistory([])
    setLeadStatusHistoryError(null)
    setLeadStatusHistoryLoading(false)
  }
  function startInviting() {
    setSentInvitationMessage(null)
    setInviteModalOpen(true)
  }
  function closeInviteModal() { setInviteModalOpen(false) }
  function dismissMessage() { setMessage(null) }
  function dismissInvitationMessage() { setInvitationMessage(null) }
  function dismissSentInvitationMessage() { setSentInvitationMessage(null) }
  function showToast(text, type = 'success') { setMessage({ type, text }) }
  function signOut() {
    setAccessToken(null)
    setRefreshToken(null)
    organizationModel.clearDefaultOrganization()
    setOrganization(null)
    setAvailableOrganizations([])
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
    stage, organization, availableOrganizations, selectOrganization, userDetails, busy, message, invitationMessage, sentInvitationMessage, onboardingTab, setOnboardingTab,
    receivedInvitations, selectedInvitationIds, invitationError, acceptingInvitations,
    members, membersPage, membersLoading, membersError, deletingMemberId,
    contacts, contactsPage, contactsLoading, contactsError, activeContactId, activeContact, contactDetailsLoading, contactDetailsError, contactAssignees, contactAssigneesLoading, contactAssigneesError, contactCreateOpen, contactSaving, contactCreateError,
    companies, companiesPage, companiesLoading, companiesError, leads, leadsPage, leadsMyLeads, activeLeadId, activeLead, leadDetailsLoading, leadDetailsError, leadStatusHistory, leadStatusHistoryPage, leadStatusHistoryLoading, leadStatusHistoryError, leadStatusSaving, leadsSummary, leadsSummaryOrganizationId, leadsLoading, leadsError, leadsSummaryError, companyOptions, companyOptionsLoading, companyOptionsError, companyFormOpen, activeCompany, companySaving, companyFormError, deletingCompanyId,
    teamTab, sentInvitations, sentInvitationsPage, sentInvitationsLoading, sentInvitationsError, revokingInvitationId, inviteModalOpen,
    loadWorkspace, createOrganization, inviteMember, finishInviting, signOut,
    dismissMessage, dismissInvitationMessage, dismissSentInvitationMessage, showToast,
    showMembers, removeMember, showSentInvitations, revokeSentInvitation, showOverview, showLeads, openLeadDetails, closeLeadDetails, loadLeadStatusHistory, changeLeadStatus, showContacts, showCompanies, openCompanyCreate, openCompanyEdit, closeCompanyForm, saveCompany, deleteCompany, openContactDetails, closeContactDetails, loadContactAssignees,
    openContactCreate, closeContactCreate, createContact, patchContact, updateContactAddress, loadCompanyOptions, createCompanyForContact, startInviting, closeInviteModal,
    toggleInvitation, acceptSelectedInvitations, acceptInvitation, rejectInvitation,
  }
}
