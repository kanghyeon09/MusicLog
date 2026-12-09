import { useRef, useState } from 'react'

const VISIBILITY_OPTIONS = [
  { value: 'public', label: '공개' },
  { value: 'friends', label: '친구만' },
  { value: 'private', label: '비공개' },
]

function getLocalDate() {
  const now = new Date()
  return new Date(now.getTime() - now.getTimezoneOffset() * 60000).toISOString().slice(0, 10)
}

function PlusIcon() {
  return (
    <svg viewBox="0 0 40 40" aria-hidden="true">
      <path d="M20 5v30M5 20h30" />
    </svg>
  )
}

function RecordComposer({ track, initialRecord = null, onAddMusic, onClose, onSave, hidden = false }) {
  const [title, setTitle] = useState(() => initialRecord?.title || '')
  const [date, setDate] = useState(() => initialRecord?.date || getLocalDate())
  const [emotion, setEmotion] = useState(() => initialRecord?.emotion || '')
  const [comment, setComment] = useState(() => initialRecord?.comment || '')
  const [visibility, setVisibility] = useState(() => initialRecord?.visibility || 'public')
  const [visibilityOpen, setVisibilityOpen] = useState(false)
  const [photo, setPhoto] = useState(() => initialRecord?.photo || '')
  const photoInputRef = useRef(null)

  const handlePhotoChange = (event) => {
    const file = event.target.files?.[0]
    if (!file) return

    const reader = new FileReader()
    reader.onload = () => setPhoto(typeof reader.result === 'string' ? reader.result : '')
    reader.readAsDataURL(file)
    event.target.value = ''
  }

  const handleSubmit = (event) => {
    event.preventDefault()
    if (!track) return

    onSave({
      id: initialRecord?.id || `${Date.now()}-${Math.random().toString(36).slice(2)}`,
      track,
      title: title.trim(),
      date,
      emotion: emotion.trim(),
      comment: comment.trim(),
      visibility,
      photo,
    })
  }

  const visibilityLabel = VISIBILITY_OPTIONS.find((option) => option.value === visibility)?.label

  return (
    <main className={`record-composer-page${hidden ? ' is-hidden' : ''}`}>
      <section aria-labelledby="record-composer-title" className="record-composer">
        <header className="record-composer__header">
          <button className="record-composer__back" onClick={onClose} type="button">
            ← 홈
          </button>
          <h2 id="record-composer-title">{initialRecord ? '기록 수정' : '기록 추가'}</h2>
          <span aria-hidden="true" className="record-composer__header-spacer" />
        </header>

        <form className="record-composer__form" onSubmit={handleSubmit}>
          <div className="record-composer__media">
            <div className="record-music-select">
              <button
                aria-label={track ? '음원 변경' : '음악 추가'}
                className={`record-music-select__button${track?.artworkUrl100 ? ' has-artwork' : ''}`}
                onClick={onAddMusic}
                type="button"
              >
                {track?.artworkUrl100 ? (
                  <img alt="선택한 앨범 커버" src={track.artworkUrl100} />
                ) : <span>음악 추가</span>}
                <span className="record-music-select__plus"><PlusIcon /></span>
              </button>
              {track && (
                <p className="record-music-select__caption">
                  {track.trackName}<br />{track.artistName}
                </p>
              )}
            </div>

            <div className="record-visibility">
              <button
                aria-expanded={visibilityOpen}
                aria-haspopup="listbox"
                className="record-visibility__button"
                onClick={() => setVisibilityOpen((open) => !open)}
                type="button"
              >
                {visibilityLabel} <span aria-hidden="true">⌄</span>
              </button>
              {visibilityOpen && (
                <div aria-label="공개 범위" className="record-visibility__menu" role="listbox">
                  {VISIBILITY_OPTIONS.map((option) => (
                    <button
                      aria-selected={visibility === option.value}
                      key={option.value}
                      onClick={() => {
                        setVisibility(option.value)
                        setVisibilityOpen(false)
                      }}
                      role="option"
                      type="button"
                    >
                      {option.label}
                    </button>
                  ))}
                </div>
              )}
            </div>

            <input
              accept="image/*"
              className="record-photo-input"
              onChange={handlePhotoChange}
              ref={photoInputRef}
              type="file"
            />
            <button
              aria-label={photo ? '사진 변경' : '사진 추가'}
              className={`record-photo-select${photo ? ' has-photo' : ''}`}
              onClick={() => photoInputRef.current?.click()}
              type="button"
            >
              {photo ? <img alt="추가할 사진 미리보기" src={photo} /> : (
                <span className="record-photo-select__empty">
                  <strong>사진 추가</strong>
                  <span><PlusIcon /></span>
                </span>
              )}
            </button>
          </div>

          <div className="record-composer__fields">
            <input
              aria-label="제목"
              maxLength={80}
              onChange={(event) => setTitle(event.target.value)}
              placeholder="제목"
              required
              value={title}
            />
            <input
              aria-label="날짜"
              onChange={(event) => setDate(event.target.value)}
              required
              type="date"
              value={date}
            />
            <input
              aria-label="감정"
              maxLength={40}
              onChange={(event) => setEmotion(event.target.value)}
              placeholder="감정"
              value={emotion}
            />
            <textarea
              aria-label="코멘트"
              maxLength={1000}
              onChange={(event) => setComment(event.target.value)}
              placeholder="코멘트"
              value={comment}
            />
            <button className="record-composer__submit" disabled={!track} type="submit">
              {initialRecord ? '수정 완료' : '업로드'}
            </button>
          </div>
        </form>
      </section>
    </main>
  )
}

export default RecordComposer
