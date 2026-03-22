import { useState, useEffect } from 'react'

const API_BASE = '/api/traffic'

export default function App() {
  const [total, setTotal] = useState(null)
  const [sensors, setSensors] = useState(null)
  const [selectedSensor, setSelectedSensor] = useState(null)
  const [sensorCount, setSensorCount] = useState(null)
  const [loading, setLoading] = useState({ total: false, sensors: false, sensor: false })
  const [error, setError] = useState({ total: null, sensors: null, sensor: null })

  async function fetchTotal() {
    setLoading((l) => ({ ...l, total: true }))
    setError((e) => ({ ...e, total: null }))
    try {
      const res = await fetch(`${API_BASE}/total`)
      if (!res.ok) throw new Error(res.statusText)
      const data = await res.json()
      setTotal(data.total)
    } catch (err) {
      setError((e) => ({ ...e, total: err.message }))
      setTotal(null)
    } finally {
      setLoading((l) => ({ ...l, total: false }))
    }
  }

  async function fetchSensors() {
    setLoading((l) => ({ ...l, sensors: true }))
    setError((e) => ({ ...e, sensors: null }))
    try {
      const res = await fetch(`${API_BASE}/sensors`)
      if (!res.ok) throw new Error(res.statusText)
      const data = await res.json()
      setSensors(data)
    } catch (err) {
      setError((e) => ({ ...e, sensors: err.message }))
      setSensors(null)
    } finally {
      setLoading((l) => ({ ...l, sensors: false }))
    }
  }

  async function fetchSensorCount(id) {
    if (!id) return
    setSelectedSensor(id)
    setLoading((l) => ({ ...l, sensor: true }))
    setError((e) => ({ ...e, sensor: null }))
    setSensorCount(null)
    try {
      const res = await fetch(`${API_BASE}/sensor/${encodeURIComponent(id)}`)
      if (!res.ok) {
        if (res.status === 404) {
          setError((e) => ({ ...e, sensor: 'Capteur non trouvé' }))
          return
        }
        throw new Error(res.statusText)
      }
      const data = await res.json()
      setSensorCount(data.count)
    } catch (err) {
      setError((e) => ({ ...e, sensor: err.message }))
      setSensorCount(null)
    } finally {
      setLoading((l) => ({ ...l, sensor: false }))
    }
  }

  return (
    <>
      <h1>BXL Traffic — Bruxelles Mobility</h1>

      <section>
        <h2>Total trafic</h2>
        {loading.total && <p className="loading">Chargement…</p>}
        {error.total && <p className="error">{error.total}</p>}
        {!loading.total && !error.total && total !== null && (
          <p className="total-value">{total.toLocaleString('fr-BE')}</p>
        )}
        {!loading.total && !error.total && total === null && (
          <p className="empty">Cliquez sur « Actualiser » pour charger le total.</p>
        )}
        <button onClick={fetchTotal} disabled={loading.total}>
          Actualiser
        </button>
      </section>

      <section>
        <h2>Capteurs</h2>
        {loading.sensors && <p className="loading">Chargement…</p>}
        {error.sensors && <p className="error">{error.sensors}</p>}
        {!loading.sensors && !error.sensors && sensors && (
          <ul className="sensors-list">
            {sensors.map((id) => (
              <li
                key={id}
                className={selectedSensor === id ? 'selected' : ''}
                onClick={() => fetchSensorCount(id)}
              >
                {id}
              </li>
            ))}
          </ul>
        )}
        {!loading.sensors && !error.sensors && sensors === null && (
          <p className="empty">Cliquez sur « Charger la liste » pour afficher les capteurs.</p>
        )}
        <button onClick={fetchSensors} disabled={loading.sensors}>
          Charger la liste
        </button>
      </section>

      <section>
        <h2>Détail capteur</h2>
        {selectedSensor && (
          <p className="sensor-detail">
            <strong>Capteur :</strong> {selectedSensor}
          </p>
        )}
        {loading.sensor && <p className="loading">Chargement…</p>}
        {error.sensor && <p className="error">{error.sensor}</p>}
        {!loading.sensor && !error.sensor && sensorCount !== null && (
          <p className="total-value">{sensorCount.toLocaleString('fr-BE')}</p>
        )}
        {!loading.sensor && !error.sensor && selectedSensor && sensorCount === null && !error.sensor && (
          <p className="empty">Aucune donnée pour ce capteur.</p>
        )}
        {!selectedSensor && (
          <p className="empty">Cliquez sur un capteur dans la liste ci-dessus.</p>
        )}
      </section>
    </>
  )
}
