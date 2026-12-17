import { useEffect, useRef, useState } from 'react'
import { Apple, ArrowRight, BookOpen, CalendarDays, ChevronLeft, ChevronRight, CircleHelp, ClipboardList, Flame, LogOut, Plus, Target, Trash2, X } from 'lucide-react'

const sampleLog = [
  { id: 'chicken', name: 'Chicken breast', grams: 100, calories: 165, tone: 'rose' },
  { id: 'banana', name: 'Banana', grams: 118, calories: 105, tone: 'sand' },
  { id: 'rice', name: 'White rice, cooked', grams: 240, calories: 312, tone: 'lavender' },
  { id: 'avocado', name: 'Avocado', grams: 171, calories: 274, tone: 'green' },
]
const commonFoods = [
  { id: 'oats', name: 'Oatmeal (dry)', grams: 60, calories: 228, tone: 'sand' },
  { id: 'milk', name: 'Milk (2%)', grams: 200, calories: 100, tone: 'lavender' },
  { id: 'banana', name: 'Banana', grams: 120, calories: 107, tone: 'sand' },
  { id: 'almonds', name: 'Almonds', grams: 10, calories: 58, tone: 'sand' },
  { id: 'yogurt', name: 'Greek yogurt (2%)', grams: 170, calories: 124, tone: 'lavender' },
  { id: 'blueberries', name: 'Blueberries', grams: 100, calories: 57, tone: 'lavender' },
  { id: 'chicken', name: 'Chicken breast (cooked)', grams: 150, calories: 248, tone: 'rose' },
  { id: 'rice', name: 'Brown rice (cooked)', grams: 180, calories: 200, tone: 'lavender' },
  { id: 'broccoli', name: 'Broccoli', grams: 150, calories: 53, tone: 'green' },
  { id: 'olive-oil-10', name: 'Olive oil', grams: 10, calories: 90, tone: 'green' },
  { id: 'apple', name: 'Apple', grams: 150, calories: 78, tone: 'rose' },
  { id: 'peanut-butter', name: 'Peanut butter', grams: 20, calories: 118, tone: 'sand' },
  { id: 'salmon', name: 'Salmon (cooked)', grams: 130, calories: 270, tone: 'rose' },
  { id: 'sweet-potato', name: 'Sweet potato (baked)', grams: 200, calories: 180, tone: 'sand' },
  { id: 'salad', name: 'Green salad', grams: 100, calories: 20, tone: 'green' },
  { id: 'olive-oil-5', name: 'Olive oil', grams: 5, calories: 45, tone: 'green' },
  { id: 'bread', name: 'Whole-grain bread', grams: 60, calories: 224, tone: 'sand' },
]
const tones = { sand: 'bg-[#fbefd8]', rose: 'bg-[#fbe5df]', lavender: 'bg-[#eeebf9]', green: 'bg-[#e9efdc]' }
const fmt = (value) => new Intl.NumberFormat().format(value)
const dateKey = (date) => `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
const moveDate = (date, days) => { const next = new Date(date); next.setDate(next.getDate() + days); return next }
const inputClass = 'input h-12 w-full rounded-xl border-[#a79a90] bg-[#fefdfb] text-sm text-ink placeholder:text-[#736861] focus:border-brand'
const primary = 'btn min-h-11 rounded-xl border-transparent bg-brand px-5 text-sm font-bold text-white shadow-none hover:bg-[#a6371b]'
const secondary = 'btn min-h-11 rounded-xl border border-[#cfbfb3] bg-white px-4 text-sm font-bold text-ink shadow-none hover:bg-[#faf2ea]'
const iconButton = 'btn btn-square min-h-11 min-w-11 rounded-xl border-0 bg-transparent text-ink shadow-none hover:bg-[#f7eee6]'
const panel = 'card rounded-[22px] border border-line bg-white shadow-[0_3px_10px_#33251d04]'

function restore(key, fallback) {
  try {
    const stored = JSON.parse(sessionStorage.getItem(`daybite-${key}`)) ?? fallback
    if (key !== 'logs') return stored
    // Remove the retired sample by its legacy log ID. User-added entries use UUIDs.
    return Object.fromEntries(Object.entries(stored).map(([day, entries]) => [
      day, entries.filter(food => food.id !== 'oats'),
    ]))
  } catch { return fallback }
}

function useSession(key, fallback) {
  const [value, setValue] = useState(() => restore(key, fallback))
  useEffect(() => { try { sessionStorage.setItem(`daybite-${key}`, JSON.stringify(value)) } catch { /* Session still works in memory. */ } }, [key, value])
  return [value, setValue]
}

function Bowl() {
  return <svg aria-hidden="true" viewBox="0 0 32 32" fill="none" className="size-7">
    <path d="M5 15.8h22c-.8 5.7-4.4 9.1-11 9.1S5.8 21.5 5 15.8ZM12 27h8M15.5 15.5c-1.2-4.9 1.7-8.5 6.8-9.9.4 4.8-1.6 8.2-6.8 9.9ZM14.8 14.6c-3.9-.5-6.2-3-6.6-6.5 3.4-.1 5.6 1 6.8 3.1" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" />
  </svg>
}

function FoodIcon({ id }) {
  const pictures = {
    oats: <><path fill="#f8cd76" stroke="#825330" d="M3 12h18c-1 5-4 7-9 7s-8-2-9-7Z"/><path stroke="#825330" d="M7 10c1-2 3-2 4 0m1-1c1-2 3-2 4 0m-5 11h3"/></>,
    chicken: <><path fill="#e9a08c" stroke="#90452f" d="M8 14c-2-4 1-8 5-9 3-1 6 1 6 4 1 4-4 8-8 7l-3 3a2 2 0 0 1-3-3l3-2Z"/><path stroke="#90452f" d="M12 9c1-1 2-2 4-2"/></>,
    banana: <path fill="#f9cf63" stroke="#785122" d="M20 5c2 7-2 14-9 14-4 0-7-2-7-5 5 3 12 0 13-8l3-1Z"/>,
    rice: <><path fill="#c2b8ef" stroke="#62538b" d="M3 12h18c-1 5-4 7-9 7s-8-2-9-7Z"/><path stroke="#62538b" d="M6 12c0-2 1-3 3-3 1-4 5-4 6-1 2 0 4 2 4 4m-9 8h4"/></>,
    avocado: <><path fill="#aeca7e" stroke="#476135" d="M13 4c-3-1-4 3-6 6-1 2-3 4-2 7 2 5 12 5 14-1 1-3-3-11-6-12Z"/><circle fill="#a76e4e" stroke="#70442d" cx="12" cy="15" r="3"/></>,
    apple: <><path fill="#ecab9a" stroke="#90452f" d="M12 9c-4-4-9 0-7 6 1 4 3 6 7 4 4 2 6 0 7-4 2-6-3-10-7-6Z"/><path stroke="#476135" d="M12 9c0-3 1-4 4-5"/></>,
    yogurt: <><path fill="#c2b8ef" stroke="#62538b" d="M6 9h12l-2 11H8L6 9Z"/><path stroke="#62538b" d="M5 9h14m-8-3 2-3"/></>,
    egg: <path fill="#ffe2a4" stroke="#785122" d="M12 4c-4 0-7 6-7 10a7 7 0 0 0 14 0c0-4-3-10-7-10Z"/>,
  }
  return pictures[id] ? <svg aria-hidden="true" viewBox="0 0 24 24" fill="none" strokeWidth="1.35" strokeLinecap="round" strokeLinejoin="round" className="size-6">{pictures[id]}</svg> : <Apple aria-hidden="true" size={20} className="text-[#526637]" />
}

function CalorieRing({ total, target }) {
  const percent = Math.round(total / target * 100)
  return <div className="relative isolate flex min-h-65 items-center justify-center overflow-hidden border-t border-[#e9c3af] bg-[#fbe2d1] lg:border-t-0 lg:border-l">
    <svg aria-hidden="true" viewBox="0 0 440 320" preserveAspectRatio="xMidYMid slice" className="pointer-events-none absolute inset-0 size-full" fill="none">
      {[107, 130, 153, 176, 199, 222, 245].map(r => <circle key={r} cx="220" cy="160" r={r} stroke="#edc5ad" strokeWidth="1" />)}
      <path d="M55 73v18m-9-9h18m320 145v18m-9-9h18M369 63v12m-6-6h12M76 233v12m-6-6h12" stroke="#c77d58" strokeWidth="1.5" strokeLinecap="round"/>
      <circle cx="344" cy="126" r="2.5" fill="#cc825e"/><circle cx="113" cy="233" r="2.5" fill="#cc825e"/>
    </svg>
    <div className="relative flex size-[212px] flex-col items-center justify-center rounded-full bg-[#fff6ec] text-center shadow-[0_5px_16px_#78452e12]">
      <svg aria-hidden="true" viewBox="0 0 200 200" className="absolute inset-0 size-full -rotate-90" fill="none">
        <circle cx="100" cy="100" r="88" stroke="#f1dac9" strokeWidth="9" />
        {percent > 0 && <circle cx="100" cy="100" r="88" pathLength="100" stroke="#ce4d28" strokeWidth="9" strokeLinecap="round" strokeDasharray={`${Math.min(percent, 100)} 100`} />}
      </svg>
      <Flame size={21} className="mb-1 text-[#b34222]" aria-hidden="true" />
      <strong className="text-[42px] leading-none font-extrabold tracking-[-.065em] tabular-nums">{fmt(total)}</strong>
      <span className="mt-2 text-sm font-semibold text-muted">kcal logged</span>
      <span className="mt-2 text-sm font-bold text-[#a33620]">{fmt(percent)}% of target</span>
    </div>
  </div>
}

function AuthDialog({ mode, close, changeMode, enter }) {
  const ref = useRef(null)
  const [error, setError] = useState('')
  const signup = mode === 'signup'
  useEffect(() => { ref.current.showModal() }, [])
  function submit(event) {
    event.preventDefault()
    const data = new FormData(event.currentTarget)
    if (signup && data.get('password') !== data.get('confirm')) { setError('Passwords don’t match.'); event.currentTarget.elements.confirm.focus(); return }
    enter()
  }
  return <dialog ref={ref} className="modal p-4 backdrop:bg-[#30231f]/60" aria-labelledby="auth-title" aria-describedby="auth-note" onClose={close}>
    <div className="modal-box max-h-[90dvh] max-w-md overflow-y-auto rounded-3xl border border-line bg-paper p-6 text-ink sm:p-8">
      <div className="flex items-center justify-between gap-2">
        <h2 id="auth-title" className="text-2xl font-extrabold">{signup ? 'Sign up' : 'Sign in'}</h2>
        <button type="button" className={iconButton} aria-label="Close" onClick={() => ref.current.close()}><X size={20}/></button>
      </div>
      <p id="auth-note" className="mt-2 text-sm leading-relaxed text-muted">This is a demo, not a real account. Use a sample email and password to preview the goals dashboard. Neither is saved or sent.</p>
      <form className="mt-5 grid gap-4" onSubmit={submit} onChange={() => setError('')}>
        <label className="grid gap-2 text-sm font-bold">Email <input className={inputClass} name="email" type="email" placeholder="you@example.com" required autoFocus /></label>
        <label className="grid gap-2 text-sm font-bold">Password <input className={inputClass} name="password" type="password" minLength={8} placeholder="At least 8 characters" autoComplete={signup ? 'new-password' : 'current-password'} required /></label>
        {signup && <label className="grid gap-2 text-sm font-bold">Confirm password <input className={inputClass} name="confirm" type="password" autoComplete="new-password" aria-invalid={!!error} aria-describedby={error ? 'auth-error' : undefined} required /></label>}
        {error && <p id="auth-error" role="alert" className="text-sm font-bold text-brand">{error}</p>}
        <button className={`${primary} mt-1`} type="submit">{signup ? 'Sign up for demo' : 'Sign in to demo'}<ArrowRight size={17}/></button>
      </form>
      <button className="mt-3 min-h-11 text-sm font-bold text-brand underline underline-offset-4" onClick={() => { setError(''); changeMode() }}>{signup ? 'Switch to sign in' : 'Switch to sign up'}</button>
    </div>
    <form method="dialog" className="modal-backdrop"><button tabIndex={-1} aria-label="Close dialog">close</button></form>
  </dialog>
}

function Goals({ today, logs, targets, focusRef }) {
  const weekStart = moveDate(today, -((today.getDay() + 6) % 7))
  const monthStart = new Date(today.getFullYear(), today.getMonth(), 1)
  const monthLength = new Date(today.getFullYear(), today.getMonth() + 1, 0).getDate()
  const short = (date) => date.toLocaleDateString(undefined, { month: 'short', day: 'numeric' })
  return <section id="goals" tabIndex={-1} ref={focusRef} className={`${panel} mb-6 scroll-mt-5 p-5 sm:p-7`} aria-labelledby="goals-title">
    <div className="flex items-center gap-3"><Target size={22} className="text-brand" aria-hidden="true"/><h2 id="goals-title" className="text-xl font-extrabold tracking-tight">Weekly &amp; monthly goals</h2></div>
    <p className="mt-2 text-sm text-muted">A day counts when you log food and stay at or below that day’s target.</p>
    <div className="mt-5 grid gap-4 sm:grid-cols-2">
      {[['This week', weekStart, 7], ['This month', monthStart, monthLength]].map(([label, start, length]) => {
        const end = moveDate(start, length - 1)
        const days = Array.from({ length }, (_, index) => dateKey(moveDate(start, index)))
        const count = days.filter(key => key <= dateKey(today) && logs[key]?.length && logs[key].reduce((sum, food) => sum + food.calories, 0) <= (targets[key] ?? 2000)).length
        const reached = count === length
        return <article key={label} className="rounded-2xl border border-line bg-paper p-4">
          <div className="flex flex-wrap items-center justify-between gap-2"><h3 className="font-extrabold">{label}</h3><span className={`badge h-auto rounded-full border-0 px-3 py-1 text-xs font-bold ${reached ? 'bg-[#e7efdc] text-[#3c572a]' : 'bg-[#fae5d8] text-[#8d351e]'}`}>{reached ? 'Reached' : 'Not reached'}</span></div>
          <p className="mt-1 text-sm text-muted">{short(start)} – {short(end)}</p>
          <progress aria-label={`${label}: days within calorie target`} className="progress mt-4 block h-2 w-full text-brand" value={count} max={length}/>
          <p className="mt-2 text-sm font-bold">{count} of {length} days within target</p>
        </article>
      })}
    </div>
  </section>
}

export default function App() {
  const today = new Date()
  const todayKey = dateKey(today)
  const [date, setDate] = useState(() => new Date())
  const [guestLogs, setGuestLogs] = useSession('logs', { [todayKey]: sampleLog })
  const [demoLogs, setDemoLogs] = useSession('demo-logs', {})
  const [targets, setTargets] = useSession('targets', {})
  const [signedIn, setSignedIn] = useSession('demo', false)
  const [logs, setLogs] = signedIn ? [demoLogs, setDemoLogs] : [guestLogs, setGuestLogs]
  const key = signedIn ? dateKey(date) : todayKey
  const [auth, setAuth] = useState(null)
  const [catalog, setCatalog] = useState(false)
  const [status, setStatus] = useState('')
  const [form, setForm] = useState({ name: '', grams: '', calories: '' })
  const nameRef = useRef(null)
  const diaryRef = useRef(null)
  const goalsRef = useRef(null)
  const openerRef = useRef(null)
  const rows = logs[key] ?? []
  const target = targets[key] ?? 2000
  const total = rows.reduce((sum, food) => sum + food.calories, 0)
  const remaining = target - total
  const shown = catalog ? commonFoods : rows
  const dateText = date.toLocaleDateString(undefined, { month: 'short', day: 'numeric', year: 'numeric' })

  function addFood(event) {
    event.preventDefault()
    const name = form.name.trim()
    if (!name) { nameRef.current.setCustomValidity('Enter a product name.'); nameRef.current.reportValidity(); return }
    const reference = commonFoods.find(food => food.name.toLowerCase() === name.toLowerCase())
    setLogs(previous => ({ ...previous, [key]: [...(previous[key] ?? []), { id: crypto.randomUUID(), icon: reference?.id, tone: reference?.tone ?? 'green', name, grams: Number(form.grams), calories: Number(form.calories) }] }))
    setForm({ name: '', grams: '', calories: '' })
    setCatalog(false)
    setStatus(`${name} added to your food log.`)
    nameRef.current.focus()
  }

  function remove(food, event) {
    const row = event.currentTarget.closest('tr')
    const adjacent = row.nextElementSibling ?? row.previousElementSibling
    if (adjacent) adjacent.querySelector('button')?.focus()
    else diaryRef.current?.focus()
    setLogs(previous => ({ ...previous, [key]: (previous[key] ?? []).filter(row => row.id !== food.id) }))
    setStatus(`${food.name} removed from your food log.`)
  }

  function launch(mode, event) { openerRef.current = event.currentTarget; setAuth(mode) }
  function dismiss() { setAuth(null); requestAnimationFrame(() => openerRef.current?.focus()) }

  return <div className="min-h-screen bg-paper text-ink">
    <a href="#main" className="sr-only z-50 rounded-lg bg-white p-3 font-bold text-brand focus:not-sr-only focus:absolute focus:top-2 focus:left-2">Skip to content</a>
    <header className="border-b border-line bg-[#fefcf9]">
      <nav aria-label="Main navigation" className="navbar mx-auto flex min-h-[76px] max-w-[1256px] flex-wrap justify-between gap-x-4 gap-y-2 px-4 py-3 sm:px-7">
        <a href="#main" className="flex min-h-11 items-center gap-2.5 rounded-xl text-[26px] leading-none font-extrabold tracking-[-.07em]">
          <span className="grid size-10 place-items-center rounded-[13px] bg-brand text-white"><Bowl/></span>daybite<span className="-ml-2.5 text-brand">.</span>
        </a>
        <div className="flex flex-wrap items-center gap-1.5 sm:gap-3">
          {signedIn ? <>
            <button className="btn min-h-11 rounded-xl border-0 bg-transparent px-3 text-sm font-bold text-ink shadow-none hover:bg-[#f7eee6]" onClick={() => { goalsRef.current?.scrollIntoView(); goalsRef.current?.focus({preventScroll:true}) }}><Target size={16}/> My goals</button>
            <button className={secondary} onClick={() => { setSignedIn(false); setDate(new Date()); setStatus('Signed out of the demo.'); requestAnimationFrame(() => document.getElementById('signin-button')?.focus()) }}><LogOut size={16}/> Sign out</button>
          </> : <>
            <button id="signin-button" className="btn min-h-11 rounded-xl border-0 bg-transparent px-3 text-sm font-bold text-ink shadow-none hover:bg-[#f7eee6] sm:px-4" onClick={event => launch('signin', event)}>Sign in</button>
            <button className={primary} onClick={event => launch('signup', event)}>Sign up <ArrowRight size={16}/></button>
          </>}
        </div>
      </nav>
    </header>

    <main id="main" className="mx-auto max-w-[1256px] px-4 pt-9 pb-8 sm:px-7 sm:pt-11">
      <div className="mb-7 flex flex-wrap items-end justify-between gap-4">
        <div>
          <div className="mb-2.5 flex items-center gap-2 text-xs font-extrabold tracking-[.19em] text-brand uppercase"><span className="size-2 rounded-full bg-[#c54b2a]"/> {signedIn ? 'Demo dashboard' : 'Nutrition journal'}</div>
          <h1 tabIndex={-1} ref={diaryRef} className="text-[clamp(2.35rem,6vw,3.55rem)] leading-[1.06] font-extrabold tracking-[-.065em]">Your calorie diary<span className="text-brand">.</span></h1>
          <p className="mt-3 text-sm leading-relaxed text-muted sm:text-base">Log your meals, set a daily target, and see how your day adds up.</p>
        </div>
        {signedIn && <div className="flex max-w-full items-center rounded-xl border border-line bg-white shadow-[0_2px_5px_#33251d05]">
          <button className={iconButton} aria-label="Previous day" onClick={() => setDate(moveDate(date, -1))}><ChevronLeft size={18}/></button>
          <div className="flex min-h-11 items-center gap-2 border-x border-line px-3 text-sm font-bold sm:px-4" aria-live="polite"><CalendarDays className="hidden text-brand min-[360px]:block" size={16} aria-hidden="true"/><time dateTime={key}>{key === todayKey ? `Today, ${date.toLocaleDateString(undefined, { month: 'short', day: 'numeric' })}` : dateText}</time></div>
          <button className={`${iconButton} disabled:bg-white disabled:text-[#766960]`} aria-label="Next day" disabled={key >= todayKey} onClick={() => setDate(moveDate(date, 1))}><ChevronRight size={18}/></button>
        </div>}
      </div>

      {signedIn && <Goals today={today} logs={logs} targets={targets} focusRef={goalsRef}/>}

      <div className="grid gap-6 lg:grid-cols-[minmax(0,2fr)_minmax(0,1fr)]">
        <section aria-labelledby="target-title" className="grid min-w-0 overflow-hidden rounded-[24px] border border-[#ebcbb9] bg-[#fdefe4] lg:grid-cols-[minmax(0,1fr)_minmax(232px,38%)]">
          <div className="min-w-0 self-center px-5 py-6 sm:px-8 sm:py-7">
            <div className="flex items-center gap-2">
              <span className="grid size-8 place-items-center rounded-lg bg-[#f7d5c2] text-brand"><Target size={17} aria-hidden="true"/></span>
              <h2 id="target-title" className="text-xs font-extrabold tracking-[.15em] text-[#8f361f] uppercase">Daily calorie target</h2>
            </div>
            <div className="mt-3 flex flex-wrap items-baseline gap-2"><strong className="text-[clamp(2.8rem,6vw,3.75rem)] leading-none font-extrabold tracking-[-.075em] tabular-nums">{fmt(target)}</strong><span className="text-base font-bold text-muted">kcal / day</span></div>
            <p id="target-help" className="mt-2 text-sm text-muted">Adjust the slider to set your calorie budget for this day.</p>
            <input name="target" aria-label="Daily calorie target in kilocalories" aria-describedby="target-help" aria-valuetext={`${fmt(target)} kilocalories`} type="range" min="1000" max="4000" step="50" value={target} onChange={event => setTargets(previous => ({ ...previous, [key]: Number(event.target.value) }))} className="range range-sm mt-3 h-4 w-full text-brand [--range-bg:#e1b39a] [--range-fill:1] [--range-thumb:#b43e20]"/>
            <div className="-mt-1 flex justify-between text-xs font-bold text-muted" aria-hidden="true"><span>1,000 kcal</span><span>4,000 kcal</span></div>
            <div className="mt-4 flex flex-wrap items-center gap-x-3 gap-y-1 border-t border-[#edcbb7] pt-3 text-sm" aria-live="polite"><span className="inline-flex items-center gap-2 rounded-full bg-[#f7dac8] px-3 py-1.5 font-extrabold text-[#843019]"><span className="size-2 rounded-full bg-brand" aria-hidden="true"/>{fmt(Math.abs(remaining))} kcal {remaining >= 0 ? 'remaining' : 'over target'}</span></div>
          </div>
          <CalorieRing total={total} target={target}/>
        </section>

        <section aria-labelledby="add-title" className={`${panel} min-w-0 p-5 sm:p-6`}>
          <div className="flex items-start gap-3">
            <span className="grid size-10 shrink-0 place-items-center rounded-xl bg-[#fae8de] text-brand"><Plus size={21} aria-hidden="true"/></span>
            <div><h2 id="add-title" className="text-xl font-extrabold tracking-[-.035em]">Add food</h2><p className="mt-0.5 text-sm text-muted">Record what you ate.</p></div>
          </div>
          <form className="mt-5 grid gap-4" onSubmit={addFood}>
            <label className="grid gap-2 text-sm font-bold">Product name<input ref={nameRef} className={inputClass} placeholder="e.g. Greek yogurt" value={form.name} onChange={event => { event.target.setCustomValidity(''); setForm({ ...form, name: event.target.value }) }} required maxLength={75}/></label>
            <div className="grid gap-3 min-[360px]:grid-cols-2">
              <label className="grid gap-2 text-sm font-bold">Weight (g)<input className={inputClass} type="number" min="1" max="10000" inputMode="numeric" placeholder="e.g. 150" value={form.grams} onChange={event => setForm({ ...form, grams: event.target.value })} required /></label>
              <label className="grid gap-2 text-sm font-bold">Calories (kcal)<input className={inputClass} type="number" min="0" max="30000" inputMode="numeric" placeholder="e.g. 100" value={form.calories} onChange={event => setForm({ ...form, calories: event.target.value })} required /></label>
            </div>
            <button className={`${primary} h-12 w-full`} type="submit"><Plus size={18}/> Add to food log</button>
          </form>
          <p className="mt-4 flex items-start gap-2 text-sm leading-relaxed text-muted"><CircleHelp size={16} aria-hidden="true" className="mt-0.5 shrink-0 text-brand"/>Use the calories for your portion, not the value per 100 g.</p>
        </section>

        <section aria-labelledby="log-title" className={`${panel} min-w-0 lg:col-span-2`}>
          <div className="flex flex-wrap items-start justify-between gap-3 px-5 pt-5 pb-4 sm:px-6 sm:pt-6">
            <div className="flex items-start gap-3">
              <span className="grid size-10 shrink-0 place-items-center rounded-xl bg-[#fae8de] text-brand">{catalog ? <BookOpen size={20} aria-hidden="true"/> : <ClipboardList size={20} aria-hidden="true"/>}</span>
              <div><h2 id="log-title" className="text-xl font-extrabold tracking-[-.035em]">{catalog ? 'Common foods' : 'Food log'}</h2><p className="mt-0.5 text-sm text-muted">{catalog ? 'Approximate values for typical portions.' : 'Everything you’ve logged for this day.'}</p></div>
            </div>
            <span className="badge h-auto rounded-full border-0 bg-[#f5ede4] px-3 py-1.5 text-xs font-extrabold text-[#674737]">{shown.length} {shown.length === 1 ? 'item' : 'items'}</span>
          </div>
          {shown.length ? <table className="table w-full table-fixed text-sm">
            <thead className="border-y border-line bg-[#faf6f0] text-ink">
              <tr><th scope="col" className="w-[44%] py-2.5 pl-3 text-sm font-bold sm:pl-6">Product</th><th scope="col" className="w-[19%] px-0 text-right text-sm font-bold">Weight</th><th scope="col" className="w-[22%] px-0 text-right text-sm font-bold">Calories</th><th scope="col" className="w-[15%] px-0"><span className="sr-only">Actions</span></th></tr>
            </thead>
            <tbody>
              {shown.map(food => <tr key={food.id} className="border-b border-line">
                <th scope="row" className="py-2 pl-3 text-left text-sm font-bold sm:pl-6"><div className="flex min-w-0 items-center gap-2.5"><span className={`hidden size-9 shrink-0 place-items-center rounded-[10px] min-[425px]:grid ${tones[food.tone]}`}><FoodIcon id={food.icon ?? food.id}/></span><span className="min-w-0 wrap-anywhere">{food.name}</span></div></th>
                <td className="px-0 text-right text-sm text-muted tabular-nums">{fmt(food.grams)} g</td>
                <td className="px-0 text-right text-sm font-bold tabular-nums">{fmt(food.calories)} <span className="font-medium text-muted">kcal</span></td>
                <td className="px-0 py-1 text-center"><button type="button" className={`${iconButton} text-muted`} aria-label={catalog ? `Use ${food.name}, ${fmt(food.grams)} grams, in form` : `Remove ${food.name}`} onClick={event => { if (catalog) { nameRef.current.setCustomValidity(''); setForm({ name: food.name, grams: String(food.grams), calories: String(food.calories) }); nameRef.current.focus() } else remove(food, event) }}>{catalog ? <Plus size={17}/> : <Trash2 size={16}/>}</button></td>
              </tr>)}
            </tbody>
          </table> : <div className="border-y border-line bg-[#faf6f0] px-5 py-8 text-center text-sm text-muted">No foods logged for this date yet. Add a product to get started.</div>}
          <div className="flex min-h-16 flex-wrap items-center justify-between gap-x-3 px-5 py-1 sm:px-6">
            <button className="flex min-h-11 items-center gap-2 rounded-lg text-left text-sm font-bold text-brand underline-offset-4 hover:underline" aria-pressed={catalog} onClick={() => setCatalog(!catalog)}><BookOpen size={17} aria-hidden="true"/>{catalog ? 'Back to food log' : 'Browse common foods'}</button>
            {!catalog && <p className="text-sm font-bold">Total <span className="ml-1.5 text-brand tabular-nums">{fmt(total)} kcal</span></p>}
          </div>
        </section>
      </div>

      <footer className="mt-8 flex flex-wrap justify-between gap-2 border-t border-line pt-5 text-sm text-muted">
        <span>daybite · A daily nutrition journal</span><span>Demo data stays in this browser tab. Calorie needs vary by person.</span>
      </footer>
    </main>
    <p className="sr-only" role="status">{status}</p>
    {auth && <AuthDialog mode={auth} close={dismiss} changeMode={() => setAuth(auth === 'signup' ? 'signin' : 'signup')} enter={() => { setSignedIn(true); setCatalog(false); setAuth(null); setStatus('Signed in to the demo. Weekly and monthly goals are now available.'); requestAnimationFrame(() => diaryRef.current?.focus()) }}/>}
  </div>
}
