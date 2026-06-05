import { useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { getStats, getTimeline } from '../api/urlApi'
import { LineChart, Line, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from 'recharts'

export default function AnalyticsPage() {
  const { code: paramCode } = useParams()
  const navigate = useNavigate()
  const [code, setCode] = useState(paramCode || '')
  const [stats, setStats] = useState(null)
  const [timeline, setTimeline] = useState([])
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function handleLoad(e) {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      const [statsData, timelineData] = await Promise.all([
        getStats(code),
        getTimeline(code),
      ])
      setStats(statsData)
      setTimeline(timelineData)
      navigate(`/analytics/${code}`, { replace: true })
    } catch (err) {
      setError(err.response?.data?.error || 'Could not load analytics')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div>
      <h1>Analytics</h1>
      <form onSubmit={handleLoad} style={{ display: 'flex', gap: '0.5rem', marginBottom: '1.5rem' }}>
        <input
          type="text"
          placeholder="Short code (e.g. abc123)"
          value={code}
          onChange={e => setCode(e.target.value)}
          required
          style={{ maxWidth: 220 }}
        />
        <button type="submit" disabled={loading}>{loading ? 'Loading…' : 'View Stats'}</button>
      </form>

      {error && <p style={{ color: 'red' }}>{error}</p>}

      {stats && (
        <div>
          <div style={{ display: 'flex', gap: '1rem', marginBottom: '1.5rem' }}>
            {[
              { label: 'Total clicks', value: stats.totalClicks },
              { label: 'Countries', value: stats.uniqueCountries },
              { label: 'Top referer', value: stats.topReferer || '—' },
            ].map(s => (
              <div key={s.label} style={{ flex: 1, padding: '1rem', background: '#fff', borderRadius: 8, border: '1px solid #ddd', textAlign: 'center' }}>
                <div style={{ fontSize: '2rem', fontWeight: 600 }}>{s.value}</div>
                <div style={{ color: '#666', fontSize: '0.85rem' }}>{s.label}</div>
              </div>
            ))}
          </div>

          {timeline.length > 0 && (
            <div style={{ background: '#fff', padding: '1rem', borderRadius: 8, border: '1px solid #ddd' }}>
              <h3 style={{ marginTop: 0 }}>Clicks over time</h3>
              <ResponsiveContainer width="100%" height={240}>
                <LineChart data={timeline}>
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis dataKey="date" />
                  <YAxis />
                  <Tooltip />
                  <Line type="monotone" dataKey="clicks" stroke="#0066cc" strokeWidth={2} dot={false} />
                </LineChart>
              </ResponsiveContainer>
            </div>
          )}
        </div>
      )}
    </div>
  )
}
