const APPLE_SEARCH_URL = 'https://itunes.apple.com/search'

function searchStore(term, country, signal) {
  return new Promise((resolve, reject) => {
    if (signal?.aborted) {
      reject(new DOMException('Search cancelled', 'AbortError'))
      return
    }

    const callbackName = `__musicLogAppleSearch_${Date.now()}_${Math.random()
      .toString(36)
      .slice(2)}`
    const script = document.createElement('script')
    const params = new URLSearchParams({
      term,
      country,
      media: 'music',
      entity: 'song',
      limit: '200',
      callback: callbackName,
    })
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
      if (Array.isArray(response?.results)) {
        finish(resolve, response.results)
        return
      }

      finish(
        reject,
        new Error(response?.errorMessage || 'iTunes Search API returned an invalid response'),
      )
    }
    script.onerror = () => finish(reject, new Error('iTunes Search API request failed'))
    script.src = `${APPLE_SEARCH_URL}?${params.toString()}`
    timeoutId = window.setTimeout(
      () => finish(reject, new Error('iTunes Search API request timed out')),
      12000,
    )
    signal?.addEventListener('abort', handleAbort, { once: true })
    document.head.appendChild(script)
  })
}

export async function searchAppleMusic(term, { signal } = {}) {
  let koreanStoreError

  try {
    const results = await searchStore(term, 'kr', signal)
    if (results.length) return { results, country: 'kr' }
  } catch (error) {
    if (error.name === 'AbortError') throw error
    koreanStoreError = error
  }

  try {
    const results = await searchStore(term, 'us', signal)
    if (!results.length && koreanStoreError) throw koreanStoreError
    return { results, country: 'us' }
  } catch (error) {
    if (error.name === 'AbortError') throw error
    throw koreanStoreError || error
  }
}
