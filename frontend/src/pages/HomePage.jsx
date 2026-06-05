import { useState } from 'react'
import { shortenUrl } from '../api/urlApi'

export default function HomePage() {
  const [url, setUrl] = useState('')
  const [result, setResult] = useState(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [copied, setCopied] = useState(false)

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setResult(null)
    setLoading(true)
    try {
      const data = await shortenUrl(url)
      setResult(data)
    } catch (err) {
      setError(err.response?.data?.error || 'Something went wrong')
    } finally {
      setLoading(false)
    }
  }

  function handleCopy() {
    navigator.clipboard.writeText(result.shortUrl)
    setCopied(true)
    setTimeout(() => setCopied(false), 2000)
  }

  return (
    <div>
      <h1>URL Shortener</h1>
      <form onSubmit={handleSubmit} style={{ display: 'flex', gap: '0.5rem' }}>
        <input
          type="url"
          placeholder="https://example.com/very/long/url"
          value={url}
          onChange={e => setUrl(e.target.value)}
          required
        />
        <button type="submit" disabled={loading}>
          {loading ? 'Shortening…' : 'Shorten'}
        </button>
      </form>

      {error && <p style={{ color: 'red', marginTop: '1rem' }}>{error}</p>}

      {result && (
        <div style={{ marginTop: '1.5rem', padding: '1rem', background: '#fff', borderRadius: 8, border: '1px solid #ddd' }}>
          <p style={{ marginBottom: '0.5rem' }}>Your short URL:</p>
          <div style={{ display: 'flex', gap: '0.5rem', alignItems: 'center' }}>
            <a href={result.shortUrl} target="_blank" rel="noreferrer">{result.shortUrl}</a>
            <button onClick={handleCopy} style={{ background: copied ? '#28a745' : '#0066cc' }}>
              {copied ? 'Copied!' : 'Copy'}
            </button>
          </div>
          <p style={{ marginTop: '0.75rem', fontSize: '0.85rem', color: '#666' }}>
            Original: {result.originalUrl}
          </p>
        </div>
      )}
    </div>
  )
}
