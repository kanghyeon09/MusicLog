import AuthPage from './AuthPage.jsx'

function Register({ onRegisterSuccess }) {
  return (
    <AuthPage
      title="회원가입"
      submitLabel="회원가입"
      isRegister
      onSubmitSuccess={onRegisterSuccess}
    />
  )
}

export default Register
