import './AuthPage.css'

function AuthPage({ title, submitLabel, isRegister = false, onSubmitSuccess }) {
  const handleSubmit = (event) => {
    event.preventDefault()
    onSubmitSuccess?.()
  }

  return (
    <main className="auth-screen">
      <div className="auth-stage">
        <section
          className={`auth-panel${isRegister ? ' auth-panel--register' : ''}`}
          aria-labelledby="auth-title"
        >
          <h1 id="auth-title" className="auth-panel__title">
            {title}
          </h1>

          <form className="auth-form" onSubmit={handleSubmit}>
            <div className="auth-form__fields">
              <input
                aria-label="아이디"
                autoComplete="username"
                name="username"
                placeholder="아이디"
                required
              />
              <input
                aria-label="비밀번호"
                autoComplete={isRegister ? 'new-password' : 'current-password'}
                name="password"
                placeholder="비밀번호"
                required
                type="password"
              />
              {isRegister && (
                <>
                  <input
                    aria-label="비밀번호 확인"
                    autoComplete="new-password"
                    name="passwordConfirm"
                    placeholder="비밀번호 확인"
                    required
                    type="password"
                  />
                  <input
                    aria-label="닉네임"
                    autoComplete="nickname"
                    name="nickname"
                    placeholder="닉네임"
                    required
                  />
                </>
              )}
            </div>

            <button className="auth-form__submit" type="submit">
              {submitLabel}
            </button>
          </form>
        </section>
      </div>
    </main>
  )
}

export default AuthPage
