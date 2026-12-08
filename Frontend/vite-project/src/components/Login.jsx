import AuthPage from './AuthPage.jsx'

function Login({ onLoginSuccess }) {
  return (
    <AuthPage
      title="로그인"
      submitLabel="로그인"
      onSubmitSuccess={onLoginSuccess}
    />
  )
}

export default Login
