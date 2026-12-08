import { useState } from 'react'
import HomeMusicSearch from './HomeMusicSearch.jsx'
import MusicPicker from './MusicPicker.jsx'
import RecordComposer from './RecordComposer.jsx'
import RecordDetail from './RecordDetail.jsx'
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

function RecordCard({ record, onOpen, onContextMenu }) {
  const artwork = record.track.artworkUrl100

  return (
    <article
      aria-label={`${record.title}, 기록 상세 보기`}
      className="home-record-tile"
      onClick={() => onOpen(record)}
      onContextMenu={(event) => onContextMenu(event, record)}
      onKeyDown={(event) => {
        if (event.key === 'Enter' || event.key === ' ') {
          event.preventDefault()
          onOpen(record)
        }
      }}
      role="button"
      tabIndex={0}
    >
      <div className="home-record-tile__image">
        {artwork && <img alt="" className="home-record-tile__artwork" src={artwork} />}
        {record.photo && (
          <img alt="기록에 추가한 사진" className="home-record-tile__photo" src={record.photo} />
        )}
        <div aria-hidden="true" className="home-record-tile__gradient" />
        <div className="home-record-tile__caption">
          <h2>{record.title}</h2>
          <p>{record.track.trackName} · {record.track.artistName}</p>
          <span>{record.date}{record.emotion && ` · ${record.emotion}`}</span>
        </div>
      </div>
    </article>
  )
}

function Home({ user }) {
  const [activeTab, setActiveTab] = useState('vinyl')
  const [showFriends, setShowFriends] = useState(false)
  const [homeView, setHomeView] = useState('home')
  const [searchValue, setSearchValue] = useState('')
  const [homeSearchTerm, setHomeSearchTerm] = useState('')
  const [selectedTrack, setSelectedTrack] = useState(null)
  const [editingRecordId, setEditingRecordId] = useState(null)
  const [detailRecordId, setDetailRecordId] = useState(null)
  const [contextMenu, setContextMenu] = useState(null)
  const [records, setRecords] = useState([])

  const handleHomeSearch = (event) => {
    event.preventDefault()
    const term = searchValue.trim()
    if (!term) return
    setHomeSearchTerm(term)
    setHomeView('homeSearch')
  }

  const openRecordComposer = (track = null) => {
    setEditingRecordId(null)
    setSelectedTrack(track)
    setHomeView('composer')
  }

  const handleSaveRecord = (record) => {
    if (editingRecordId) {
      setRecords((currentRecords) => currentRecords.map((item) => (
        item.id === editingRecordId ? record : item
      )))
    } else {
      setRecords((currentRecords) => [record, ...currentRecords])
    }
    setEditingRecordId(null)
    setActiveTab('vinyl')
    setHomeView('home')
    setSelectedTrack(null)
  }

  const openRecordContextMenu = (event, record) => {
    event.preventDefault()
    const menuWidth = 184
    const menuHeight = 112
    setContextMenu({
      recordId: record.id,
      x: Math.max(8, Math.min(event.clientX, window.innerWidth - menuWidth - 8)),
      y: Math.max(8, Math.min(event.clientY, window.innerHeight - menuHeight - 8)),
    })
  }

  const editRecord = (record) => {
    setContextMenu(null)
    setEditingRecordId(record.id)
    setSelectedTrack(record.track)
    setHomeView('composer')
  }

  const showRecordDetails = (record) => {
    setContextMenu(null)
    setDetailRecordId(record.id)
    setHomeView('detail')
  }

  const deleteRecord = (recordId) => {
    setRecords((currentRecords) => currentRecords.filter((record) => record.id !== recordId))
    setContextMenu(null)
  }

  const editingRecord = records.find((record) => record.id === editingRecordId) || null
  const detailRecord = records.find((record) => record.id === detailRecordId) || null
  const contextRecord = records.find((record) => record.id === contextMenu?.recordId) || null
  const showHome = homeView === 'home' || homeView === 'homeSearch'

  if (homeView === 'detail' && detailRecord) {
    return (
      <RecordDetail
        onBack={() => setHomeView('home')}
        record={detailRecord}
        user={user}
      />
    )
  }

  return (
    <main className={`home-page${showFriends ? ' home-page--friends-open' : ''}`}>
      {showHome && (
        <section className="home-main" aria-label="기록">
          <header className="home-header">
            <div className="home-avatar" aria-label="프로필" />

            <form className="home-search" onSubmit={handleHomeSearch} role="search">
              <button aria-label="음악 검색" className="home-search__submit" type="submit">
                <SearchIcon />
              </button>
              <input
                aria-label="앨범 또는 아티스트 검색"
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

          {homeView === 'homeSearch' ? (
            <HomeMusicSearch
              key={homeSearchTerm}
              initialTerm={homeSearchTerm}
              onAddTrack={openRecordComposer}
              onBack={() => setHomeView('home')}
            />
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

              {records.length === 0 ? (
                <section className="home-empty-card" aria-label="기록이 없습니다">
                  <p>아직 아무 기록도<br />없습니다.</p>
                  <button
                    aria-label="기록 추가"
                    className="home-add-record"
                    onClick={() => openRecordComposer()}
                    type="button"
                  >
                    <PlusIcon />
                  </button>
                </section>
              ) : (
                <div className="home-record-grid">
                  {records.map((record) => (
                    <RecordCard
                      key={record.id}
                      onOpen={showRecordDetails}
                      onContextMenu={openRecordContextMenu}
                      record={record}
                    />
                  ))}
                  <button
                    aria-label="기록 추가"
                    className="home-record-tile home-add-record-tile"
                    onClick={() => openRecordComposer()}
                    type="button"
                  >
                    <span className="home-add-record-tile__plus"><PlusIcon /></span>
                    <span>기록 추가</span>
                  </button>
                </div>
              )}
            </section>
          )}
        </section>
      )}

      {showFriends && showHome && (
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

      {(homeView === 'composer' || homeView === 'recordSearch') && (
        <RecordComposer
          hidden={homeView === 'recordSearch'}
          initialRecord={editingRecord}
          onAddMusic={() => setHomeView('recordSearch')}
          onClose={() => {
            setEditingRecordId(null)
            setHomeView('home')
          }}
          onSave={handleSaveRecord}
          track={selectedTrack}
        />
      )}

      {homeView === 'recordSearch' && (
        <MusicPicker
          initialTerm=""
          onBack={() => setHomeView('composer')}
          onSelectTrack={(track) => {
            setSelectedTrack(track)
            setHomeView('composer')
          }}
        />
      )}

      {contextMenu && contextRecord && (
        <div
          className="home-record-context-backdrop"
          onClick={() => setContextMenu(null)}
          onContextMenu={(event) => {
            event.preventDefault()
            setContextMenu(null)
          }}
        >
          <div
            aria-label="기록 메뉴"
            className="home-record-context-menu"
            onClick={(event) => event.stopPropagation()}
            role="menu"
            style={{ left: contextMenu.x, top: contextMenu.y }}
          >
            <button onClick={() => editRecord(contextRecord)} role="menuitem" type="button">수정</button>
            <button onClick={() => deleteRecord(contextRecord.id)} role="menuitem" type="button">삭제</button>
          </div>
        </div>
      )}
    </main>
  )
}

export default Home
