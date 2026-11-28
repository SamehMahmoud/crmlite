import { useState } from 'react'
import { AlignLeft, Eye, EyeOff, FilePlus2, List, Mail, Phone, Plus, Settings2, Trash2, Type, UserRound } from 'lucide-react'

const initialFormFields = [
  { id: 1, label: 'Full name', type: 'text', placeholder: 'Enter your name', required: true },
  { id: 2, label: 'Work email', type: 'email', placeholder: 'you@company.com', required: true },
  { id: 3, label: 'Company', type: 'text', placeholder: 'Your company name', required: false },
]

const formFieldTypes = [
  { type: 'text', label: 'Short text', icon: Type, placeholder: 'Type your answer' },
  { type: 'email', label: 'Email address', icon: Mail, placeholder: 'you@company.com' },
  { type: 'tel', label: 'Phone number', icon: Phone, placeholder: 'Enter a phone number' },
  { type: 'textarea', label: 'Long text', icon: AlignLeft, placeholder: 'Type your answer' },
  { type: 'select', label: 'Dropdown', icon: List, placeholder: 'Choose an option', options: ['Option 1', 'Option 2'] },
]

export default function LeadFormBuilder({ organizationName }) {
  const [formName, setFormName] = useState('Lead capture form')
  const [formTitle, setFormTitle] = useState('Lead capture form')
  const [formDescription, setFormDescription] = useState('Tell us a little about yourself and our team will be in touch.')
  const [fields, setFields] = useState(initialFormFields)
  const [selectedFieldId, setSelectedFieldId] = useState(initialFormFields[0].id)
  const [nextFieldId, setNextFieldId] = useState(4)
  const [previewMode, setPreviewMode] = useState(false)
  const [submitted, setSubmitted] = useState(false)
  const selectedField = fields.find((field) => field.id === selectedFieldId)

  function addField(fieldType) {
    const newField = {
      id: nextFieldId,
      label: fieldType.label,
      type: fieldType.type,
      placeholder: fieldType.placeholder,
      required: false,
      ...(fieldType.options && { options: [...fieldType.options] }),
    }
    setFields((currentFields) => [...currentFields, newField])
    setSelectedFieldId(newField.id)
    setNextFieldId((id) => id + 1)
  }

  function updateSelectedField(property, value) {
    setFields((currentFields) => currentFields.map((field) => field.id === selectedFieldId
      ? { ...field, [property]: value }
      : field))
  }

  function removeSelectedField() {
    const selectedIndex = fields.findIndex((field) => field.id === selectedFieldId)
    const remainingFields = fields.filter((field) => field.id !== selectedFieldId)
    setFields(remainingFields)
    setSelectedFieldId(remainingFields[Math.min(selectedIndex, remainingFields.length - 1)]?.id ?? null)
  }

  function startNewForm() {
    setFormName('Untitled form')
    setFormTitle('Untitled form')
    setFormDescription('Add a short description to let people know what this form is for.')
    setFields([])
    setSelectedFieldId(null)
    setPreviewMode(false)
    setSubmitted(false)
  }

  return <section className="form-builder" aria-label="Form builder">
    <div className="form-builder-toolbar">
      <label className="form-builder-name">
        <span>FORM NAME</span>
        <input aria-label="Form name" aria-describedby="form-name-help" value={formName} onChange={(event) => setFormName(event.target.value)} />
        <small id="form-name-help">Internal name for lead reporting; visitors won't see this.</small>
      </label>
      <div className="form-builder-toolbar-actions">
        <span className="form-draft-badge"><span /> Draft</span>
        <button type="button" className="form-builder-secondary" onClick={startNewForm}><FilePlus2 size={16} /> New form</button>
        <button type="button" className="primary-action" onClick={() => { setPreviewMode((current) => !current); setSubmitted(false) }}>
          {previewMode ? <><EyeOff size={16} /> Back to editor</> : <><Eye size={16} /> Preview</>}
        </button>
      </div>
    </div>

    <div className={`form-builder-layout${previewMode ? ' preview-mode' : ''}`}>
      {!previewMode && <aside className="form-builder-panel form-builder-fields">
        <div className="form-builder-panel-heading"><span className="form-builder-panel-icon"><Plus size={16} /></span><div><h2>Add fields</h2><p>Choose what to ask</p></div></div>
        <div className="form-field-options">{formFieldTypes.map((fieldType) => {
          const Icon = fieldType.icon
          return <button type="button" key={fieldType.type} onClick={() => addField(fieldType)}><Icon size={16} /><span>{fieldType.label}</span><Plus size={15} /></button>
        })}</div>
        <div className="form-builder-tip"><span>TIP</span><p>Keep forms short to make it easier for people to get in touch.</p></div>
      </aside>}

      <div className="form-builder-canvas">
        <div className="form-canvas-label"><span>{previewMode ? 'LIVE PREVIEW' : 'FORM PREVIEW'}</span><span className="form-canvas-dot" /> Changes stay in this browser</div>
        <div className="form-preview-card">
          <div className="form-preview-brand"><span className="form-preview-brand-mark"><UserRound size={16} /></span><span>{organizationName || 'Your business'}</span></div>
          <div className="form-preview-heading">
            {previewMode
              ? <h2>{formTitle || 'Untitled form'}</h2>
              : <input aria-label="Form title" placeholder="Enter a title" value={formTitle} onChange={(event) => setFormTitle(event.target.value)} />}
            {previewMode
              ? <p>{formDescription}</p>
              : <textarea aria-label="Form description" rows="2" value={formDescription} onChange={(event) => setFormDescription(event.target.value)} />}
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
              {field.type === 'select'
                ? <select key={`${field.id}-${previewMode}`} aria-label={field.label || 'Form field'} required={previewMode && field.required} tabIndex={previewMode ? 0 : -1} disabled={!previewMode} defaultValue="">
                  <option value="" disabled>{field.placeholder || 'Choose an option'}</option>
                  {(field.options || []).map((option, index) => option.trim() && <option key={`${index}-${option}`} value={option}>{option}</option>)}
                </select>
                : field.type === 'textarea'
                  ? <textarea aria-label={field.label || 'Form field'} required={previewMode && field.required} tabIndex={previewMode ? 0 : -1} placeholder={field.placeholder} readOnly={!previewMode} />
                  : <input aria-label={field.label || 'Form field'} required={previewMode && field.required} tabIndex={previewMode ? 0 : -1} type={field.type} placeholder={field.placeholder} readOnly={!previewMode} />}
            </div>)}
            {!fields.length && <div className="form-builder-empty"><span><Plus size={18} /></span><strong>Your form is ready to build</strong><p>Add a field from the left to get started.</p></div>}
          </div>
          <button type="button" className="form-preview-submit" disabled={!previewMode} onClick={() => setSubmitted(true)}>Submit form</button>
          {submitted && <p className="form-preview-confirmation" role="status">Preview submitted — no data was sent.</p>}
          <div className="form-preview-footer"><span>Powered by CRM Lite</span><span>Privacy</span></div>
        </div>
      </div>

      {!previewMode && <aside className="form-builder-panel form-field-settings">
        {selectedField
          ? <>
            <div className="form-builder-panel-heading"><span className="form-builder-panel-icon settings"><Settings2 size={16} /></span><div><h2>Field settings</h2><p>Customize this field</p></div></div>
            <label className="form-setting-control"><span>Label</span><input value={selectedField.label} onChange={(event) => updateSelectedField('label', event.target.value)} /></label>
            <label className="form-setting-control"><span>Placeholder</span><input value={selectedField.placeholder} onChange={(event) => updateSelectedField('placeholder', event.target.value)} /></label>
            {selectedField.type === 'select' && <label className="form-setting-control form-select-options-control"><span>Options <small>One per line</small></span><textarea aria-label="Dropdown options, one per line" value={(selectedField.options || []).join('\n')} onChange={(event) => updateSelectedField('options', event.target.value.split('\n'))} rows="5" /></label>}
            <label className="form-required-setting"><input type="checkbox" checked={selectedField.required} onChange={(event) => updateSelectedField('required', event.target.checked)} /><span><strong>Required field</strong><small>People must fill this out</small></span></label>
            <div className="form-setting-type"><span>FIELD TYPE</span><strong>{selectedField.type === 'select' ? 'Dropdown' : selectedField.type === 'textarea' ? 'Long text' : selectedField.type === 'tel' ? 'Phone number' : selectedField.type === 'email' ? 'Email address' : 'Short text'}</strong></div>
            <button type="button" className="form-delete-field" onClick={removeSelectedField}><Trash2 size={15} /> Remove field</button>
          </>
          : <div className="form-settings-empty"><span className="form-builder-panel-icon settings"><Settings2 size={16} /></span><h2>Form settings</h2><p>Select a field to edit it, or add a new field to your form.</p></div>}
      </aside>}
    </div>
  </section>
}
