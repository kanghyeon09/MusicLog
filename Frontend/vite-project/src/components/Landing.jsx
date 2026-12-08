import './Landing.css'

function Landing({ onNavigate }) {
  return (
    <main className="landing">
      <div className="landing__content">
        <h1 className="landing__title">MUSIC LOG</h1>

        <nav className="landing__nav" aria-label="Account">
          <button type="button" onClick={() => onNavigate('/login')}>
            Login
          </button>
          <button type="button" onClick={() => onNavigate('/register')}>
            Register
          </button>
        </nav>
      </div>
    </main>
  )
}

export default Landing
