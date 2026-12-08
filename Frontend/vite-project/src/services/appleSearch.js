const ITUNES_API = 'https://itunes.apple.com'

function requestJsonp(endpoint, values, signal) {
  return new Promise((resolve, reject) => {
    if (signal?.aborted) {
      reject(new DOMException('Search cancelled', 'AbortError'))
      return
    }

    const callbackName = `__musicLogAppleSearch_${Date.now()}_${Math.random()
      .toString(36)
      .slice(2)}`
    const script = document.createElement('script')
    const params = new URLSearchParams({ ...values, callback: callbackName })
    let timeoutId
    let settled = false

    const cleanup = () => {
      delete window[callbackName]
      script.onerror = null
      script.remove()
      window.clearTimeout(timeoutId)
      signal?.removeEventListener('abort', handleAbort)
    }

    const finish = (handler, value) => {
      if (settled) return
      settled = true
      cleanup()
      handler(value)
    }

    const handleAbort = () => {
      finish(reject, new DOMException('Search cancelled', 'AbortError'))
    }

    window[callbackName] = (response) => {
      if (!Array.isArray(response?.results)) {
        finish(
          reject,
          new Error(response?.errorMessage || 'iTunes Search API returned an invalid response'),
        )
        return
      }

      finish(resolve, response)
    }
    script.onerror = () => finish(reject, new Error('iTunes Search API request failed'))
    script.src = `${ITUNES_API}${endpoint}?${params.toString()}`
    timeoutId = window.setTimeout(
      () => finish(reject, new Error('iTunes Search API request timed out')),
      12000,
    )
    signal?.addEventListener('abort', handleAbort, { once: true })
    document.head.appendChild(script)
  })
}

function searchRequest(term, country, entity, signal) {
  return requestJsonp(
    '/search',
    { term, country, media: 'music', entity, limit: '50' },
    signal,
  )
}

async function searchCatalogAtCountry(term, country, signal) {
  const [albumsResponse, artistsResponse] = await Promise.all([
    searchRequest(term, country, 'album', signal),
    searchRequest(term, country, 'musicArtist', signal),
  ])

  return {
    albums: albumsResponse.results,
    artists: artistsResponse.results,
    country,
  }
}

export async function searchAppleCatalog(term, { signal } = {}) {
  let koreanError

  try {
    const koreanResults = await searchCatalogAtCountry(term, 'kr', signal)
    if (koreanResults.albums.length || koreanResults.artists.length) return koreanResults
  } catch (error) {
    if (error.name === 'AbortError') throw error
    koreanError = error
  }

  try {
    const americanResults = await searchCatalogAtCountry(term, 'us', signal)
    if (!americanResults.albums.length && !americanResults.artists.length && koreanError) {
      throw koreanError
    }
    return americanResults
  } catch (error) {
    if (error.name === 'AbortError') throw error
    throw koreanError || error
  }
}

export async function searchAppleAlbums(term, { signal } = {}) {
  const catalog = await searchAppleCatalog(term, { signal })
  const normalizedTerm = term.trim().toLocaleLowerCase()
  const matchingArtist = catalog.artists.find(
    (artist) => artist.artistName?.trim().toLocaleLowerCase() === normalizedTerm,
  ) || catalog.artists.find((artist) => {
    const artistName = artist.artistName?.trim().toLocaleLowerCase() || ''
    return artistName.includes(normalizedTerm) || normalizedTerm.includes(artistName)
  }) || catalog.artists[0]

  let artistAlbums = []
  if (matchingArtist?.artistId) {
    artistAlbums = await getArtistAlbums(matchingArtist.artistId, {
      country: catalog.country,
      signal,
    })
  }

  const seenAlbumIds = new Set()
  const albums = [...artistAlbums, ...catalog.albums].filter((album) => {
    if (!album.collectionId || seenAlbumIds.has(album.collectionId)) return false
    seenAlbumIds.add(album.collectionId)
    return true
  })

  return { albums, country: catalog.country }
}

async function lookupAtCountry(id, entity, country, signal) {
  return requestJsonp(
    '/lookup',
    { id: String(id), entity, country, limit: '200' },
    signal,
  )
}

async function lookupWithFallback(id, entity, country, signal) {
  let firstResponse
  let firstError

  try {
    firstResponse = await lookupAtCountry(id, entity, country, signal)
    if (firstResponse.results.length > 1) return firstResponse
  } catch (error) {
    if (error.name === 'AbortError') throw error
    firstError = error
  }

  const fallbackCountry = country === 'kr' ? 'us' : 'kr'
  try {
    const fallbackResponse = await lookupAtCountry(id, entity, fallbackCountry, signal)
    if (fallbackResponse.results.length === 1 && firstError) throw firstError
    return fallbackResponse.results.length > 1 ? fallbackResponse : firstResponse || fallbackResponse
  } catch (error) {
    if (error.name === 'AbortError') throw error
    throw firstError || error
  }
}

export async function getArtistAlbums(artistId, { country = 'kr', signal } = {}) {
  const response = await lookupWithFallback(artistId, 'album', country, signal)
  return response.results.filter(
    (result) => result.wrapperType === 'collection' && result.collectionId,
  )
}

export async function getAlbumTracks(collectionId, { country = 'kr', signal } = {}) {
  const response = await lookupWithFallback(collectionId, 'song', country, signal)
  return response.results
    .filter((result) => result.wrapperType === 'track' && result.kind === 'song')
    .sort((left, right) => (left.trackNumber || 0) - (right.trackNumber || 0))
}

export function isSingleAlbum(album) {
  return Number(album?.trackCount) === 1 || album?.collectionType?.toLowerCase() === 'single'
}
