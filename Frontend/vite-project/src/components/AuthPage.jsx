import { useState } from 'react'
import './AuthPage.css'

function AuthPage({ title, submitLabel, isRegister = false, onSubmitSuccess }) {
  const [error, setError] = useState('')
  const [isSubmitting, setIsSubmitting] = useState(false)

  const handleSubmit = async (event) => {
    event.preventDefault()
    setError('')

    const formData = new FormData(event.currentTarget)
    const loginId = String(formData.get('loginId') || '').trim()
    const password = String(formData.get('password') || '')
    const payload = { loginId, password }

    if (isRegister) {
      const passwordConfirm = String(formData.get('passwordConfirm') || '')
      const nickName = String(formData.get('nickName') || '').trim()
      if (password !== passwordConfirm) {
        setError('비밀번호 확인이 일치하지 않습니다.')
        return
      }
      Object.assign(payload, {
        passwordConfirm,
        nickName,
        defaultVisibility: 'PUBLIC',
      })
    }

    setIsSubmitting(true)
    try {
      const response = await fetch(`/api/users/${isRegister ? 'signup' : 'login'}`, {
        method: 'POST',
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      })
      const responseBody = await response.json().catch(() => ({}))

      if (!response.ok) {
        const fallbackMessage = response.status >= 500
          ? '백엔드 또는 데이터베이스 서버가 실행 중인지 확인해 주세요.'
          : '요청을 처리하지 못했습니다.'
        setError(responseBody.message || responseBody.detail || fallbackMessage)
        return
      }

      onSubmitSuccess?.(responseBody)
    } catch {
      setError('서버에 연결할 수 없습니다. 백엔드가 실행 중인지 확인해 주세요.')
    } finally {
      setIsSubmitting(false)
    }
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
                maxLength={50}
                name="loginId"
                placeholder="아이디"
                required
              />
              <input
                aria-label="비밀번호"
                autoComplete={isRegister ? 'new-password' : 'current-password'}
                maxLength={72}
                name="password"
                placeholder="비밀번호"
                minLength={isRegister ? 8 : undefined}
                required
                type="password"
              />
              {isRegister && (
                <>
                  <input
                    aria-label="비밀번호 확인"
                    autoComplete="new-password"
                    maxLength={72}
                    minLength={8}
                    name="passwordConfirm"
                    placeholder="비밀번호 확인"
                    required
                    type="password"
                  />
                  <input
                    aria-label="닉네임"
                    autoComplete="nickname"
                    maxLength={25}
                    name="nickName"
                    placeholder="닉네임"
                    required
                  />
                </>
              )}
            </div>

            {error && <p className="auth-form__message" role="alert">{error}</p>}

            <button className="auth-form__submit" disabled={isSubmitting} type="submit">
              {isSubmitting ? '처리 중...' : submitLabel}
            </button>
          </form>
        </section>
      </div>
    </main>
  )
}

export default AuthPage
