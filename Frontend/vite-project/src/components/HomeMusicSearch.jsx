import { useEffect, useRef, useState } from 'react'
import { getAlbumTracks, isSingleAlbum, searchAppleAlbums } from '../services/appleSearch.js'

function withAlbum(track, album) {
  return {
    ...track,
    artistName: track.artistName || album.artistName,
    collectionName: track.collectionName || album.collectionName,
    collectionId: track.collectionId || album.collectionId,
    artworkUrl100: track.artworkUrl100 || album.artworkUrl100,
  }
}

function HomeMusicSearch({ initialTerm, onBack, onAddTrack }) {
  const [screen, setScreen] = useState({ type: 'albums' })
  const [albums, setAlbums] = useState([])
  const [tracks, setTracks] = useState([])
  const [selectedTrack, setSelectedTrack] = useState(null)
  const storeCountryRef = useRef('kr')
  const [hasSearched, setHasSearched] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [request, setRequest] = useState(() => initialTerm.trim()
    ? { type: 'search', term: initialTerm, id: 0 }
    : null)
  const requestSequence = useRef(1)

  useEffect(() => {
    if (!request) return undefined

    const controller = new AbortController()
    setLoading(true)
    setError('')
    setHasSearched(true)

    let operation
    if (request.type === 'search') {
      operation = searchAppleAlbums(request.term, { signal: controller.signal }).then((result) => {
        setAlbums(result.albums)
        storeCountryRef.current = result.country
        setScreen({ type: 'albums' })
      })
    } else {
      operation = getAlbumTracks(request.album.collectionId, {
        country: storeCountryRef.current,
        signal: controller.signal,
      }).then((result) => {
        if (request.type === 'single') {
          setSelectedTrack(result[0] ? withAlbum(result[0], request.album) : null)
        } else {
          setTracks(result)
        }
      })
    }

    operation.catch((requestError) => {
      if (requestError.name !== 'AbortError') {
        setError('검색을 불러오지 못했습니다. 잠시 후 다시 시도해 주세요.')
      }
    }).finally(() => {
      if (!controller.signal.aborted) setLoading(false)
    })

    return () => controller.abort()
  }, [request])

  const openAlbum = (album) => {
    setSelectedTrack(null)
    if (isSingleAlbum(album)) {
      setRequest({ type: 'single', album, id: requestSequence.current++ })
      return
    }

    setScreen({ type: 'tracks', album })
    setTracks([])
    setRequest({ type: 'tracks', album, id: requestSequence.current++ })
  }

  const selectTrack = (track, album) => setSelectedTrack(withAlbum(track, album))

  const goBack = () => {
    if (screen.type === 'tracks') {
      setScreen({ type: 'albums' })
      setSelectedTrack(null)
      setTracks([])
      return
    }
    onBack()
  }

  return (
    <section aria-live="polite" className="home-content home-content--results">
      <div className="home-search-results-heading">
        <button className="home-search-back" onClick={goBack} type="button">
          ← {screen.type === 'tracks' ? '음반 목록' : '홈'}
        </button>
        <h1>{screen.type === 'tracks' ? screen.album.collectionName : '결과'}</h1>
      </div>

      {loading && <p className="home-search-status">검색 중...</p>}
      {error && <p className="home-search-status" role="alert">{error}</p>}
      {!loading && !error && screen.type === 'albums' && hasSearched && albums.length === 0 && (
        <p className="home-search-status">검색 결과가 없습니다.</p>
      )}
      {!loading && !error && screen.type === 'albums' && albums.length > 0 && (
        <>
          <p className="home-search-status">{albums.length}개 결과</p>
          <div className="home-search-results">
            {albums.map((album) => (
              <button
                className="home-search-result home-search-result--button"
                key={album.collectionId}
                onClick={() => openAlbum(album)}
                type="button"
              >
                {album.artworkUrl100 ? (
                  <img
                    alt={`${album.collectionName || '앨범'} 앨범 커버`}
                    className="home-search-result__artwork"
                    loading="lazy"
                    src={album.artworkUrl100}
                  />
                ) : <span className="home-search-result__artwork" />}
                <span className="home-search-result__details">
                  <span aria-hidden="true" className="home-search-result__artist-avatar">
                    {album.artistName?.slice(0, 2).toUpperCase() || '♪'}
                  </span>
                  <span className="home-search-result__text">
                    <strong>{album.collectionName || '제목 없는 앨범'}</strong>
                    <span>{album.artistName || '아티스트 정보 없음'}</span>
                  </span>
                </span>
              </button>
            ))}
          </div>
          {selectedTrack && (
            <section className="music-picker__selected-track" aria-live="polite">
              <p>선택한 음원: <strong>{selectedTrack.trackName}</strong></p>
              <button onClick={() => onAddTrack(selectedTrack)} type="button">
                이 음악으로 기록 추가
              </button>
            </section>
          )}
        </>
      )}
      {!loading && !error && screen.type === 'tracks' && (
        tracks.length ? (
          <>
            <div className="home-search-results">
              {tracks.map((track) => (
                <button
                  aria-pressed={selectedTrack?.trackId === track.trackId}
                  className="home-search-result home-search-result--button"
                  key={track.trackId}
                  onClick={() => selectTrack(track, screen.album)}
                  type="button"
                >
                  {track.artworkUrl100 || screen.album.artworkUrl100 ? (
                    <img
                      alt={`${screen.album.collectionName || '앨범'} 앨범 커버`}
                      className="home-search-result__artwork"
                      loading="lazy"
                      src={track.artworkUrl100 || screen.album.artworkUrl100}
                    />
                  ) : <span className="home-search-result__artwork" />}
                  <span className="home-search-result__details">
                    <span aria-hidden="true" className="home-search-result__artist-avatar">
                      {track.trackNumber || '♪'}
                    </span>
                    <span className="home-search-result__text">
                      <strong>{track.trackName}</strong>
                      <span>{track.artistName || screen.album.artistName}</span>
                    </span>
                  </span>
                </button>
              ))}
            </div>
            {selectedTrack && (
              <section className="music-picker__selected-track" aria-live="polite">
                <p>선택한 음원: <strong>{selectedTrack.trackName}</strong></p>
                <button onClick={() => onAddTrack(selectedTrack)} type="button">
                  이 음악으로 기록 추가
                </button>
              </section>
            )}
          </>
        ) : <p className="home-search-status">수록곡이 없습니다.</p>
      )}
    </section>
  )
}

export default HomeMusicSearch
