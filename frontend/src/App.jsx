import { Routes, Route, Link } from 'react-router-dom'
import HomePage from './pages/HomePage'
import AnalyticsPage from './pages/AnalyticsPage'

export default function App() {
  return (
    <div style={{ fontFamily: 'sans-serif', maxWidth: 800, margin: '0 auto', padding: '2rem' }}>
      <nav style={{ marginBottom: '2rem', display: 'flex', gap: '1rem' }}>
        <Link to="/">Home</Link>
        <Link to="/analytics">Analytics</Link>
      </nav>
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/analytics" element={<AnalyticsPage />} />
        <Route path="/analytics/:code" element={<AnalyticsPage />} />
      </Routes>
    </div>
  )
}
