import AuthView from './views/auth/AuthView.jsx'
import { useAuthController } from './controllers/useAuthController.js'
import OrganizationView from './views/organization/OrganizationView.jsx'
import { useOrganizationController } from './controllers/useOrganizationController.js'
import ToastViewport from './components/ToastViewport.jsx'

export default function App() {
  const organizationController = useOrganizationController()
  const authController = useAuthController(organizationController.loadWorkspace)
  const isAuth = organizationController.stage === 'auth'
  const messages = isAuth
    ? [{ id: 'auth', ...authController.message, dismiss: authController.dismissMessage }]
    : [
      { id: 'organization', ...organizationController.message, dismiss: organizationController.dismissMessage },
      { id: 'invitation', ...organizationController.invitationMessage, dismiss: organizationController.dismissInvitationMessage },
      { id: 'sent-invitation', ...organizationController.sentInvitationMessage, dismiss: organizationController.dismissSentInvitationMessage },
    ]
  return <>
    {isAuth ? <AuthView controller={authController} /> : <OrganizationView controller={organizationController} />}
    <ToastViewport messages={messages} />
  </>
}
