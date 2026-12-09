import { useEffect, useState } from 'react'
import Landing from './components/Landing.jsx'
import Login from './components/Login.jsx'
import Register from './components/Register.jsx'
import Home from './components/Home.jsx'

function App() {
  const [path, setPath] = useState(() => window.location.pathname)
  const [authChecking, setAuthChecking] = useState(false)
  const [currentUser, setCurrentUser] = useState(null)

  useEffect(() => {
    const syncPath = () => setPath(window.location.pathname)
    window.addEventListener('popstate', syncPath)
    return () => window.removeEventListener('popstate', syncPath)
  }, [])

  useEffect(() => {
    if (path !== '/home') {
      setAuthChecking(false)
      return undefined
    }

    const controller = new AbortController()
    setAuthChecking(true)
    fetch('/api/users/me', { credentials: 'include', signal: controller.signal })
      .then((response) => {
        if (!response.ok) throw new Error('Not authenticated')
        return response.json()
      })
      .then((user) => setCurrentUser(user))
      .catch((error) => {
        if (error.name === 'AbortError') return
        setCurrentUser(null)
        window.history.replaceState({}, '', '/login')
        setPath('/login')
      })
      .finally(() => {
        if (!controller.signal.aborted) setAuthChecking(false)
      })

    return () => controller.abort()
  }, [path])

  const navigate = (nextPath) => {
    window.history.pushState({}, '', nextPath)
    setPath(nextPath)
  }

  if (path === '/login') {
    return <Login onLoginSuccess={(user) => { setCurrentUser(user); navigate('/home') }} />
  }
  if (path === '/register') {
    return <Register onRegisterSuccess={(user) => { setCurrentUser(user); navigate('/home') }} />
  }
  if (path === '/home') {
    if (authChecking) return <main aria-live="polite" className="auth-screen">로그인 확인 중...</main>
    return <Home user={currentUser} />
  }

  return <Landing onNavigate={navigate} />
}

export default App
