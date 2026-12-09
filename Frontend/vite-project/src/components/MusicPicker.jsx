import { useCallback, useEffect, useRef, useState } from 'react'
import { getAlbumTracks, isSingleAlbum, searchAppleAlbums } from '../services/appleSearch.js'

function AlbumCard({ album, onClick }) {
  return (
    <button className="music-picker-album" onClick={onClick} type="button">
      {album.artworkUrl100 ? (
        <img alt="" loading="lazy" src={album.artworkUrl100} />
      ) : (
        <span aria-hidden="true" className="music-picker-album__placeholder">♪</span>
      )}
      <span className="music-picker-album__text">
        <strong>{album.collectionName || '제목 없는 앨범'}</strong>
        <span>{album.artistName || '아티스트 정보 없음'}</span>
      </span>
    </button>
  )
}

function MusicPicker({ initialTerm = '', onBack, onSelectTrack }) {
  const [term, setTerm] = useState(initialTerm)
  const [screen, setScreen] = useState({ type: 'albums' })
  const [albums, setAlbums] = useState([])
  const [tracks, setTracks] = useState([])
  const [selectedTrack, setSelectedTrack] = useState(null)
  const [storeCountry, setStoreCountry] = useState('kr')
  const [hasSearched, setHasSearched] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const controllerRef = useRef(null)

  const perform = useCallback(async (operation) => {
    controllerRef.current?.abort()
    const controller = new AbortController()
    controllerRef.current = controller
    setLoading(true)
    setError('')

    try {
      await operation(controller.signal)
    } catch (requestError) {
      if (requestError.name !== 'AbortError') {
        setError('검색을 불러오지 못했습니다. 잠시 후 다시 시도해 주세요.')
      }
    } finally {
      if (!controller.signal.aborted) setLoading(false)
    }
  }, [])

  const search = useCallback(async (rawTerm) => {
    const query = rawTerm.trim()
    if (!query) return

    setScreen({ type: 'albums' })
    setHasSearched(true)
    setAlbums([])
    setTracks([])
    setSelectedTrack(null)
    await perform(async (signal) => {
      const result = await searchAppleAlbums(query, { signal })
      setAlbums(result.albums)
      setStoreCountry(result.country)
    })
  }, [perform])

  useEffect(() => {
    if (initialTerm.trim()) search(initialTerm)
  }, [initialTerm, search])

  useEffect(() => () => controllerRef.current?.abort(), [])

  const withAlbum = (track, album) => ({
    ...track,
    artistName: track.artistName || album.artistName,
    collectionName: track.collectionName || album.collectionName,
    collectionId: track.collectionId || album.collectionId,
    artworkUrl100: track.artworkUrl100 || album.artworkUrl100,
  })

  const openAlbum = (album) => {
    setSelectedTrack(null)
    if (isSingleAlbum(album)) {
      setScreen({ type: 'albums' })
      perform(async (signal) => {
        const result = await getAlbumTracks(album.collectionId, {
          country: storeCountry,
          signal,
        })
        setSelectedTrack(result[0] ? withAlbum(result[0], album) : null)
      })
      return
    }

    setScreen({ type: 'tracks', album })
    setTracks([])
    perform(async (signal) => {
      const result = await getAlbumTracks(album.collectionId, {
        country: storeCountry,
        signal,
      })
      setTracks(result)
    })
  }

  const addSelectedTrack = () => {
    if (selectedTrack) onSelectTrack(selectedTrack)
  }

  const goBack = () => {
    if (screen.type === 'tracks') {
      setScreen({ type: 'albums' })
      setSelectedTrack(null)
      return
    }
    onBack()
  }

  const submitSearch = (event) => {
    event.preventDefault()
    search(term)
  }

  return (
    <main className="record-music-search-page">
      <header className="record-music-search-page__header">
        <button className="music-picker__back" onClick={goBack} type="button">
          ← {screen.type === 'tracks' ? '음반 목록' : '기록 작성'}
        </button>
        <h1>{screen.type === 'tracks' ? screen.album.collectionName : '음원 검색'}</h1>
      </header>

      <form className="music-picker__search" onSubmit={submitSearch} role="search">
        <input
          aria-label="앨범 또는 아티스트 검색"
          onChange={(event) => setTerm(event.target.value)}
          placeholder="앨범 또는 아티스트 검색"
          type="search"
          value={term}
        />
        <button type="submit">검색</button>
      </form>

      <div aria-live="polite" className="record-music-search-page__body">
        {loading && <p className="music-picker__message">검색 중...</p>}
        {error && <p className="music-picker__message" role="alert">{error}</p>}

        {!loading && !error && screen.type === 'albums' && hasSearched && albums.length === 0 && (
          <p className="music-picker__message">검색 결과가 없습니다.</p>
        )}

        {!loading && !error && screen.type === 'albums' && albums.length > 0 && (
          <section className="music-picker__section">
            <h2>음반 {albums.length}개</h2>
            <div className="music-picker__album-list">
              {albums.map((album) => (
                <AlbumCard
                  album={album}
                  key={album.collectionId}
                  onClick={() => openAlbum(album)}
                />
              ))}
            </div>
          </section>
        )}

        {!loading && !error && screen.type === 'albums' && selectedTrack && (
          <section className="music-picker__selected-track" aria-live="polite">
            <p>선택한 음원: <strong>{selectedTrack.trackName}</strong></p>
            <button onClick={addSelectedTrack} type="button">이 음악으로 기록 추가</button>
          </section>
        )}

        {!loading && !error && screen.type === 'tracks' && (
          tracks.length ? (
            <>
              <ol className="music-picker__tracks">
                {tracks.map((track) => (
                  <li key={track.trackId}>
                    <button
                      aria-pressed={selectedTrack?.trackId === track.trackId}
                      className={selectedTrack?.trackId === track.trackId ? 'is-selected' : ''}
                      onClick={() => setSelectedTrack(withAlbum(track, screen.album))}
                      type="button"
                    >
                      {track.artworkUrl100 || screen.album.artworkUrl100 ? (
                        <img
                          alt=""
                          loading="lazy"
                          src={track.artworkUrl100 || screen.album.artworkUrl100}
                        />
                      ) : <span aria-hidden="true" className="music-picker__track-placeholder">♪</span>}
                      <span className="music-picker__track-number">{track.trackNumber || '♪'}</span>
                      <span className="music-picker__track-name">
                        <strong>{track.trackName}</strong>
                        <small>{track.artistName || screen.album.artistName}</small>
                      </span>
                      <span aria-hidden="true" className="music-picker__track-select">＋</span>
                    </button>
                  </li>
                ))}
              </ol>
              {selectedTrack && (
                <section className="music-picker__selected-track" aria-live="polite">
                  <p>선택한 음원: <strong>{selectedTrack.trackName}</strong></p>
                  <button onClick={addSelectedTrack} type="button">이 음악으로 기록 추가</button>
                </section>
              )}
            </>
          ) : <p className="music-picker__message">수록곡이 없습니다.</p>
        )}
      </div>
    </main>
  )
}

export default MusicPicker
