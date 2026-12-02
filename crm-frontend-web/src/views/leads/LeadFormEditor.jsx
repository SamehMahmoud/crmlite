import { AlignLeft, ArrowLeft, Building2, Eye, EyeOff, FilePlus2, Globe, List, Mail, Phone, Plus, Save, Settings2, Trash2, Type, UserRound } from 'lucide-react'

const leadFieldOptions = [
  { fieldName: 'name', label: 'Full name', type: 'text', icon: UserRound, placeholder: 'Enter your name', required: true },
  { fieldName: 'email', label: 'Email address', type: 'email', icon: Mail, placeholder: 'you@company.com', required: true },
  { fieldName: 'phone', label: 'Phone number', type: 'tel', icon: Phone, placeholder: 'Enter a phone number' },
  { fieldName: 'companyName', label: 'Company', type: 'text', icon: Building2, placeholder: 'Your company name' },
  { fieldName: 'jobTitle', label: 'Job title', type: 'text', icon: Type, placeholder: 'Enter a job title' },
  { fieldName: 'website', label: 'Website', type: 'text', icon: Globe, placeholder: 'https://example.com' },
  { fieldName: 'budget', label: 'Budget', type: 'number', icon: Type, placeholder: 'Enter a budget' },
]

const extraFieldTypes = [
  { type: 'text', label: 'Short text', icon: Type, placeholder: 'Type your answer' },
  { type: 'number', label: 'Numeric', icon: Type, placeholder: 'Enter a number' },
  { type: 'textarea', label: 'Long text', icon: AlignLeft, placeholder: 'Type your answer' },
  { type: 'select', label: 'Dropdown', icon: List, placeholder: 'Choose an option', options: ['Option 1', 'Option 2'] },
]

export default function LeadFormEditor({
  organizationId,
  organizationName,
  formId,
  formName,
  setFormName,
  formTitle,
  setFormTitle,
  fields,
  active,
  setActive,
  expiresAt,
  setExpiresAt,
  selectedFieldId,
  selectedField,
  currentSavedForm,
  loadingForms,
  loadingForm,
  formsError,
  formError,
  refreshSavedForms,
  saving,
  deleting,
  isDirty,
  previewMode,
  setPreviewMode,
  submitted,
  setSubmitted,
  markDirty,
  onBack,
  saveForm,
  deleteForm,
  startNewForm,
  addField,
  setSelectedFieldId,
  updateSelectedField,
  removeSelectedField,
}) {
  const availableLeadFields = leadFieldOptions.filter((option) => !fields.some((field) => field.fieldName === option.fieldName))
  const selectedFieldIsLeadField = Boolean(selectedField?.isCoreLeadField)

  function renderFieldInput(field) {
    if (field.type === 'select') {
      return <select key={`${field.id}-${previewMode}`} aria-label={field.label || 'Form field'} required={previewMode && field.required} tabIndex={previewMode ? 0 : -1} disabled={!previewMode} defaultValue="">
        <option value="" disabled>{field.placeholder || 'Choose an option'}</option>
        {(field.options || []).map((option, index) => {
          const value = option.trim()
          return value && <option key={`${index}-${value}`} value={value}>{value}</option>
        })}
      </select>
    }
    if (field.type === 'textarea') {
      return <textarea aria-label={field.label || 'Form field'} required={previewMode && field.required} tabIndex={previewMode ? 0 : -1} placeholder={field.placeholder} readOnly={!previewMode} />
    }
    return <input aria-label={field.label || 'Form field'} required={previewMode && field.required} tabIndex={previewMode ? 0 : -1} type={field.type} step={field.type === 'number' ? 'any' : undefined} placeholder={field.placeholder} readOnly={!previewMode} />
  }

  return <section className="form-builder" aria-label="Form builder">
    <div className="form-builder-toolbar">
      <label className="form-builder-name">
        <span>FORM NAME</span>
        <input aria-label="Form name" maxLength="50" value={formName} onChange={(event) => { setFormName(event.target.value); markDirty() }} />
        <small>This name appears in the form preview and saved form list.</small>
      </label>
      <div className="form-builder-toolbar-actions">
        <span className={`form-draft-badge${formId && active ? ' form-active-badge' : ''}`}><span />{formId ? (isDirty ? 'Unsaved changes' : active ? 'Active' : 'Inactive') : 'New form'}</span>
        <button type="button" className="form-builder-secondary" onClick={onBack} disabled={saving || deleting}><ArrowLeft size={15} /> Back to Forms</button>
        <button type="button" className="form-builder-secondary" onClick={startNewForm} disabled={saving || deleting}><FilePlus2 size={16} /> New form</button>
        {formId && <button type="button" className="form-builder-secondary form-delete-saved" onClick={deleteForm} disabled={saving || deleting}>{deleting ? 'Deleting…' : <><Trash2 size={15} /> Delete</>}</button>}
        <button type="button" className="primary-action" onClick={saveForm} disabled={saving || deleting || loadingForm || !organizationId}>
          <Save size={16} /> {saving ? 'Saving…' : formId ? 'Save changes' : 'Create form'}
        </button>
        <button type="button" className="primary-action" onClick={() => { setPreviewMode((current) => !current); setSubmitted(false) }}>
          {previewMode ? <><EyeOff size={16} /> Back to editor</> : <><Eye size={16} /> Preview</>}
        </button>
      </div>
    </div>

    <div className="form-builder-config">
      <label className="form-required-setting">
        <input type="checkbox" checked={active} onChange={(event) => { setActive(event.target.checked); markDirty() }} />
        <span><strong>Active form</strong><small>Allow this form to collect leads</small></span>
      </label>
      <label className="form-setting-control form-builder-expiry">
        <span>Expiration date <small>Optional</small></span>
        <input type="datetime-local" value={expiresAt} onChange={(event) => { setExpiresAt(event.target.value); markDirty() }} />
      </label>
      {formsError && <div className="form-builder-message error" role="alert"><span>{formsError}</span><button type="button" onClick={refreshSavedForms} disabled={loadingForms}>Retry</button></div>}
      {formError && <div className="form-builder-message error" role="alert">{formError}</div>}
      {!organizationId && <div className="form-builder-message error" role="alert">Select an organization to manage lead forms.</div>}
      {currentSavedForm?.formUrlPage && <a className="form-builder-hosted-link" href={currentSavedForm.formUrlPage} target="_blank" rel="noreferrer">Open hosted form</a>}
    </div>

    <div className={`form-builder-layout${previewMode ? ' preview-mode' : ''}`}>
      {!previewMode && <aside className="form-builder-panel form-builder-fields">
        <div className="form-builder-panel-heading"><span className="form-builder-panel-icon"><Plus size={16} /></span><div><h2>Add fields</h2><p>Choose what to ask</p></div></div>
        <h3 className="form-field-group-title">Lead fields</h3>
        <div className="form-field-options">{availableLeadFields.map((fieldType) => {
          const Icon = fieldType.icon
          return <button type="button" key={fieldType.fieldName} onClick={() => addField(fieldType)}><Icon size={16} /><span>{fieldType.optionLabel || fieldType.label}</span><Plus size={15} /></button>
        })}</div>
        <h3 className="form-field-group-title">Extra fields</h3>
        <p className="form-field-group-help">Saved as extra lead attributes.</p>
        <div className="form-field-options">{extraFieldTypes.map((fieldType) => {
          const Icon = fieldType.icon
          return <button type="button" key={`extra-${fieldType.type}`} onClick={() => addField(fieldType)}><Icon size={16} /><span>{fieldType.optionLabel || fieldType.label}</span><Plus size={15} /></button>
        })}</div>
        <div className="form-builder-tip"><span>TIP</span><p>Keep forms short to make it easier for people to get in touch.</p></div>
      </aside>}

      <div className="form-builder-canvas">
        <div className="form-canvas-label"><span>{previewMode ? 'LIVE PREVIEW' : 'FORM PREVIEW'}</span><span className="form-canvas-dot" />{isDirty ? 'Unsaved changes' : formId ? 'Saved form' : 'New form'}</div>
        <div className="form-preview-card">
          <div className="form-preview-brand">
            <span className="form-preview-brand-mark">{(organizationName || 'Your business').slice(0, 1).toUpperCase()}</span>
            <span>{organizationName || 'Your business'}</span>
          </div>
          <div className="form-preview-heading">
            {previewMode
              ? <h2>{formTitle || 'Form title'}</h2>
              : <input aria-label="Form title" maxLength="50" placeholder="Enter a form title" value={formTitle} onChange={(event) => { setFormTitle(event.target.value); markDirty() }} />}
          </div>
          <div className="form-preview-fields">
            {fields.map((field) => <div
              className={`form-preview-field${!previewMode && selectedFieldId === field.id ? ' selected' : ''}${previewMode ? ' preview-field-readonly' : ''}`}
              key={field.id}
            >
              {!previewMode
                ? <button type="button" className="form-preview-field-select" onClick={() => setSelectedFieldId(field.id)} aria-pressed={selectedFieldId === field.id}>
                  <span className="form-preview-field-label">{field.label || 'Untitled field'}{field.required && <span> *</span>}</span>
                  {selectedFieldId === field.id && <span className="form-field-selected-tag"><Settings2 size={12} /> Selected</span>}
                </button>
                : <span className="form-preview-field-label">{field.label || 'Untitled field'}{field.required && <span> *</span>}</span>}
              {renderFieldInput(field)}
            </div>)}
            {!fields.length && <div className="form-builder-empty"><span><Plus size={18} /></span><strong>Your form is ready to build</strong><p>Add a field from the left to get started.</p></div>}
          </div>
          <button type="button" className="form-preview-submit" disabled={!previewMode || !fields.length} onClick={() => setSubmitted(true)}>Submit form</button>
          {submitted && <p className="form-preview-confirmation" role="status">Preview submitted — no data was sent.</p>}
          <div className="form-preview-footer"><span>Powered by CRM Lite</span><span>Privacy</span></div>
        </div>
      </div>

      {!previewMode && <aside className="form-builder-panel form-field-settings">
        {selectedField
          ? <>
            <div className="form-builder-panel-heading"><span className="form-builder-panel-icon settings"><Settings2 size={16} /></span><div><h2>Field settings</h2><p>Customize this field</p></div></div>
            <label className="form-setting-control"><span>Label</span><input value={selectedField.label} onChange={(event) => updateSelectedField('label', event.target.value)} /></label>
            {!selectedFieldIsLeadField && <>
              <label className="form-setting-control"><span>Field name</span><input value={selectedField.fieldName || ''} placeholder="e.g. favoriteColor" onChange={(event) => updateSelectedField('fieldName', event.target.value)} /></label>
              <small className="form-setting-hint">This name becomes a key in the lead’s extra fields.</small>
            </>}
            <label className="form-setting-control"><span>Default value / placeholder</span><input value={selectedField.placeholder} onChange={(event) => updateSelectedField('placeholder', event.target.value)} /></label>
            {selectedField.type === 'select' && <>
              <label className="form-setting-control form-select-options-control"><span>Options <small>One per line</small></span><textarea aria-label="Dropdown options, one per line" value={(selectedField.options || []).join('\n')} onChange={(event) => updateSelectedField('options', event.target.value.split('\n'))} rows="5" /></label>
              <small className="form-setting-hint">Add one choice per line.</small>
            </>}
            <label className="form-required-setting"><input type="checkbox" checked={selectedField.required} onChange={(event) => updateSelectedField('required', event.target.checked)} /><span><strong>Required field</strong><small>People must fill this out</small></span></label>
            <div className="form-setting-type"><span>FIELD TYPE</span><strong>{leadFieldOptions.find(({ fieldName }) => fieldName === selectedField.fieldName)?.label || extraFieldTypes.find(({ type }) => type === selectedField.type)?.label || 'Short text'}</strong></div>
            <button type="button" className="form-delete-field" onClick={removeSelectedField}><Trash2 size={15} /> Remove field</button>
          </>
          : <div className="form-settings-empty"><span className="form-builder-panel-icon settings"><Settings2 size={16} /></span><h2>Form settings</h2><p>Select a field to edit it, or add a new field to your form.</p></div>}
      </aside>}
    </div>
  </section>
}
