import { useState } from 'react'
import { FilePlus2, UserRound } from 'lucide-react'
import LeadFormBuilder from './LeadFormBuilder.jsx'
import LeadsList from './LeadsList.jsx'

export default function LeadsView({ organization, showToast, leads, pageInfo, summaries, loading, error, summaryError, onPage, onReload }) {
  const [activeTab, setActiveTab] = useState('leads')

  return <div className="crm-content leads-page">
    <div className="dashboard-heading leads-heading">
      <div>
        <div className="eyebrow"><UserRound size={14} /> SALES PIPELINE</div>
        <h1>Leads</h1>
        <p>Keep track of new opportunities for {organization?.name || 'your organization'}.</p>
      </div>
    </div>

    <div className="leads-tabs" role="tablist" aria-label="Leads workspace">
      <button type="button" role="tab" id="leads-list-tab" aria-controls="leads-list-panel" aria-selected={activeTab === 'leads'} className={activeTab === 'leads' ? 'active' : ''} onClick={() => setActiveTab('leads')}><UserRound size={16} /> Leads</button>
      <button type="button" role="tab" id="leads-builder-tab" aria-controls="leads-builder-panel" aria-selected={activeTab === 'form-builder'} className={activeTab === 'form-builder' ? 'active' : ''} onClick={() => setActiveTab('form-builder')}><FilePlus2 size={16} /> Forms</button>
    </div>

    <LeadsList leads={leads} pageInfo={pageInfo} summaries={summaries} loading={loading} error={error} summaryError={summaryError} onPage={onPage} onReload={onReload} hidden={activeTab !== 'leads'} />

    <div id="leads-builder-panel" className="leads-tab-content" role="tabpanel" aria-labelledby="leads-builder-tab" hidden={activeTab !== 'form-builder'}>
      <div className="form-builder-intro"><div><span className="eyebrow"><FilePlus2 size={14} /> LEAD GENERATION</span><h2>Lead forms</h2><p>Create and manage forms to collect new leads from your website.</p></div></div>
      <LeadFormBuilder organizationId={organization?.id} organizationName={organization?.name} showToast={showToast} />
    </div>
  </div>
}
