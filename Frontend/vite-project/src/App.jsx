import { useEffect, useState } from 'react'
import Landing from './components/Landing.jsx'
import Login from './components/Login.jsx'
import Register from './components/Register.jsx'
import Home from './components/Home.jsx'

function App() {
  const [path, setPath] = useState(() => window.location.pathname)

  useEffect(() => {
    const syncPath = () => setPath(window.location.pathname)
    window.addEventListener('popstate', syncPath)
    return () => window.removeEventListener('popstate', syncPath)
  }, [])

  const navigate = (nextPath) => {
    window.history.pushState({}, '', nextPath)
    setPath(nextPath)
  }

  if (path === '/login') return <Login onLoginSuccess={() => navigate('/home')} />
  if (path === '/register') return <Register onRegisterSuccess={() => navigate('/home')} />
  if (path === '/home') return <Home />

  return <Landing onNavigate={navigate} />
}

export default App
