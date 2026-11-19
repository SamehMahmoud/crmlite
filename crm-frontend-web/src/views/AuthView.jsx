import { ArrowRight, ChevronDown, Eye, EyeOff, LockKeyhole, Mail, Sparkles, UserRound } from 'lucide-react'

function BrandIcon() {
  return <svg viewBox="0 0 32 32" aria-hidden="true"><path d="M10 10.5 16 7l6 3.5M10 21.5 16 25l6-3.5M9 12v8m14-8v8M12 16h8" /><circle cx="8" cy="10" r="2.5" /><circle cx="24" cy="10" r="2.5" /><circle cx="8" cy="22" r="2.5" /><circle cx="24" cy="22" r="2.5" /><circle cx="16" cy="16" r="3" /></svg>
}

function Brand() {
  return <div className="flex items-center gap-2.5">
    <div className="brand-mark"><BrandIcon /></div>
    <span className="text-[17px] font-semibold tracking-[-0.04em] text-slate-900">CRM Lite</span>
  </div>
}

function Field({ label, icon: Icon, trailing, ...props }) {
  return <label className="block">
    <span className="mb-2 block text-[13px] font-medium text-slate-700">{label}</span>
    <span className="input-wrap">
      {Icon && <Icon size={17} className="shrink-0 text-slate-400" />}
      <input {...props} />
      {trailing}
    </span>
  </label>
}

export default function AuthView({ controller }) {
  const { mode, isRegister, showPassword, setShowPassword, busy, submit, switchMode } = controller

  return <main className="min-h-screen bg-[#f5f6f4] text-slate-900">
    <div className="auth-layout">
      <section className="form-side">
        <header className="flex items-center justify-between">
          <Brand />
          <button className="help-link" type="button">Need help? <ArrowRight size={14} /></button>
        </header>

        <div className="form-content">
          <div className="eyebrow"><Sparkles size={14} /> YOUR CUSTOMER WORKSPACE</div>
          <h1>{isRegister ? 'Make room for better' : 'Good to have you'}<br />{isRegister ? 'customer relationships.' : 'relationships.'}</h1>
          <p className="intro">{isRegister ? 'Bring your team and customers together. Your next chapter starts here.' : 'Sign in to pick up right where your team left off.'}</p>

          <div className="auth-tabs" role="tablist" aria-label="Account access">
            <button role="tab" aria-selected={!isRegister} className={!isRegister ? 'active' : ''} onClick={() => switchMode('login')}>Sign in</button>
            <button role="tab" aria-selected={isRegister} className={isRegister ? 'active' : ''} onClick={() => switchMode('register')}>Create account</button>
          </div>

          <form onSubmit={submit} className="space-y-[17px]">
            {isRegister && <div className="grid grid-cols-2 gap-3">
              <Field label="First name" name="firstName" placeholder="Alex" autoComplete="given-name" minLength="3" required />
              <Field label="Last name" name="lastName" placeholder="Morgan" autoComplete="family-name" minLength="3" required />
            </div>}
            {isRegister ? <>
              <Field label="Work email" name="email" type="email" icon={Mail} placeholder="you@company.com" autoComplete="email" required />
              <Field label="Username" name="username" icon={UserRound} placeholder="Choose a username" autoComplete="username" minLength="2" required />
              <Field label="Phone number" name="phone" type="tel" placeholder="+1 (555) 000-0000" autoComplete="tel" required />
            </> : <Field label="Email or username" name="identity" icon={Mail} placeholder="you@company.com" autoComplete="username" required />}
            <Field label="Password" name="password" icon={LockKeyhole} type={showPassword ? 'text' : 'password'} placeholder={isRegister ? 'At least 8 characters' : 'Enter your password'} autoComplete={isRegister ? 'new-password' : 'current-password'} minLength={isRegister ? 8 : undefined} required trailing={<button type="button" className="password-toggle" aria-label={showPassword ? 'Hide password' : 'Show password'} onClick={() => setShowPassword(!showPassword)}>{showPassword ? <EyeOff size={17} /> : <Eye size={17} />}</button>} />
            {isRegister && <p className="-mt-2 text-[11px] leading-relaxed text-slate-500">Use an uppercase and lowercase letter, a number, and a symbol.</p>}
            {!isRegister && <div className="flex items-center justify-between pt-0.5 text-[12px]">
              <label className="flex cursor-pointer items-center gap-2 text-slate-600"><input className="accent-[#43645a]" type="checkbox" /> Keep me signed in</label>
              <button type="button" className="text-[#43645a] hover:text-[#304c44]">Forgot password?</button>
            </div>}
            <button className="submit-button" type="submit" disabled={busy}>
              {busy ? 'Please wait…' : isRegister ? 'Create your account' : 'Sign in to your workspace'} <ArrowRight size={16} />
            </button>
          </form>

          <p className="switch-prompt">{isRegister ? 'Already have an account?' : 'New to CRM Lite?'} <button onClick={() => switchMode(isRegister ? 'login' : 'register')}>{isRegister ? 'Sign in' : 'Create an account'}</button></p>
        </div>

        <footer className="form-footer"><span>© 2026 CRM Lite</span><div><button type="button">Privacy</button><button type="button">Terms</button><button type="button" className="language"><span>EN</span><ChevronDown size={13} /></button></div></footer>
      </section>

      <aside className="story-side">
        <div className="story-image" aria-hidden="true"><div className="orb orb-one" /><div className="orb orb-two" /><div className="image-grid" /></div>
        <div className="story-content">
          <div className="story-top"><span className="live-dot" /> BUILT FOR THE WAY YOU GROW</div>
          <div className="story-copy">
            <div className="quote-mark">“</div>
            <blockquote>Every great relationship<br />starts with <em>being present.</em></blockquote>
            <p>Keep every conversation, customer, and opportunity moving in the same direction.</p>
            <div className="story-rule" />
            <div className="proof"><div className="avatar-stack"><span>AM</span><span>JL</span><span>SK</span><span>+2k</span></div><div><div className="stars">★★★★★</div><div className="proof-label">Teams growing together</div></div></div>
          </div>
          <div className="story-bottom"><span>RELATIONSHIPS, IN FOCUS.</span><span>01 — 03</span></div>
        </div>
      </aside>
    </div>
  </main>
}
