import { useEffect, useRef, useState } from 'react'
import { searchAppleMusic } from '../services/appleSearch.js'
import './Home.css'

function SearchIcon() {
  return (
    <svg viewBox="0 0 40 40" aria-hidden="true">
      <circle cx="17" cy="17" r="11" />
      <path d="m25 25 9 9" />
    </svg>
  )
}

function UsersIcon() {
  return (
    <svg viewBox="0 0 70 70" aria-hidden="true">
      <path d="M43.5 12.5a13 13 0 0 1 0 25.3" />
      <path d="M51 45c8.1 2.2 12.5 7.7 12.5 16" />
      <circle cx="26" cy="25" r="13" />
      <path d="M4 61c0-11.2 8.5-18 22-18s22 6.8 22 18" />
    </svg>
  )
}

function PlusIcon() {
  return (
    <svg viewBox="0 0 40 40" aria-hidden="true">
      <path d="M20 5v30M5 20h30" />
    </svg>
  )
}

function getArtistInitials(name = '') {
  return name
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((part) => part[0])
    .join('')
    .toUpperCase() || '♪'
}

function Home() {
  const [activeTab, setActiveTab] = useState('vinyl')
  const [showFriends, setShowFriends] = useState(false)
  const [searchValue, setSearchValue] = useState('')
  const [searchRequest, setSearchRequest] = useState(null)
  const [searchResults, setSearchResults] = useState([])
  const [searchStatus, setSearchStatus] = useState('idle')
  const searchSequence = useRef(0)

  useEffect(() => {
    if (!searchRequest) return undefined

    const controller = new AbortController()
    searchAppleMusic(searchRequest.term, { signal: controller.signal })
      .then(({ results }) => {
        setSearchResults(results)
        setSearchStatus(results.length ? 'success' : 'empty')
      })
      .catch((error) => {
        if (error.name !== 'AbortError') setSearchStatus('error')
      })

    return () => controller.abort()
  }, [searchRequest])

  const handleSearch = (event) => {
    event.preventDefault()
    const term = searchValue.trim()
    if (!term) return

    setSearchStatus('loading')
    setSearchResults([])
    setSearchRequest({ id: searchSequence.current++, term })
  }

  return (
    <main className={`home-page${showFriends ? ' home-page--friends-open' : ''}`}>
      <section className="home-main" aria-label="기록">
        <header className="home-header">
          <div className="home-avatar" aria-label="프로필" />

          <form className="home-search" onSubmit={handleSearch} role="search">
            <button aria-label="검색" className="home-search__submit" type="submit">
              <SearchIcon />
            </button>
            <input
              aria-label="음악 검색"
              onChange={(event) => setSearchValue(event.target.value)}
              placeholder="검색"
              type="search"
              value={searchValue}
            />
          </form>

          {!showFriends && (
            <button
              aria-expanded={false}
              aria-label="친구 패널 열기"
              className="home-friends-toggle"
              onClick={() => setShowFriends(true)}
              type="button"
            >
              <UsersIcon />
            </button>
          )}
        </header>

        {searchRequest ? (
          <section aria-live="polite" className="home-content home-content--results">
            <h1>결과</h1>
            {searchStatus === 'loading' && (
              <p className="home-search-status">검색 중...</p>
            )}
            {searchStatus === 'empty' && (
              <p className="home-search-status">검색 결과가 없습니다.</p>
            )}
            {searchStatus === 'error' && (
              <p className="home-search-status" role="alert">
                검색 요청에 실패했습니다. 잠시 후 다시 시도해 주세요.
              </p>
            )}
            {searchStatus === 'success' && (
              <>
                <p className="home-search-status">
                  {searchResults.length}개 결과
                  {searchResults.length === 200 && ' · 최대 200개까지 표시됩니다.'}
                </p>
                <div className="home-search-results">
                  {searchResults.map((result) => {
                    const title = result.trackName || result.collectionName || '제목 없음'

                    return (
                      <article
                        className="home-search-result"
                        key={result.trackId || result.collectionId}
                      >
                        {result.artworkUrl100 ? (
                          <img
                            alt={`${result.collectionName || title} 앨범 커버`}
                            className="home-search-result__artwork"
                            loading="lazy"
                            src={result.artworkUrl100}
                          />
                        ) : (
                          <div aria-hidden="true" className="home-search-result__artwork" />
                        )}
                        <div className="home-search-result__details">
                          <span aria-hidden="true" className="home-search-result__artist-avatar">
                            {getArtistInitials(result.artistName)}
                          </span>
                          <div className="home-search-result__text">
                            <h2>{title}</h2>
                            <p>{result.artistName || '아티스트 정보 없음'}</p>
                            {result.collectionName && <p>{result.collectionName}</p>}
                          </div>
                        </div>
                      </article>
                    )
                  })}
                </div>
              </>
            )}
          </section>
        ) : (
          <section className="home-content">
            <h1>기록</h1>

            <div aria-label="기록 보기 방식" className="home-tabs" role="group">
              <button
                aria-pressed={activeTab === 'vinyl'}
                className={activeTab === 'vinyl' ? 'is-active' : ''}
                onClick={() => setActiveTab('vinyl')}
                type="button"
              >
                바이닐
              </button>
              <button
                aria-pressed={activeTab === 'calendar'}
                className={activeTab === 'calendar' ? 'is-active' : ''}
                onClick={() => setActiveTab('calendar')}
                type="button"
              >
                캘린더
              </button>
            </div>

            <section className="home-empty-card" aria-label="기록이 없습니다">
              <p>아직 아무 기록도<br />없습니다.</p>
              <button aria-label="기록 추가" className="home-add-record" type="button">
                <PlusIcon />
              </button>
            </section>
          </section>
        )}
      </section>

      {showFriends && (
        <aside className="home-friends-panel" aria-label="친구">
          <button
            aria-label="친구 패널 닫기"
            className="home-friends-close"
            onClick={() => setShowFriends(false)}
            type="button"
          >
            ×
          </button>
          <p>아직 친구가 없습니다.</p>
        </aside>
      )}
    </main>
  )
}

export default Home
