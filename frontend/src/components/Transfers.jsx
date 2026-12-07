import { useEffect, useState } from 'react'
import { api } from '../api.js'

const EMPTY = { beneficiaryId: '', sourceRib: '', amount: '', description: '', type: 'NORMAL' }

export default function Transfers() {
  const [transfers, setTransfers] = useState([])
  const [beneficiaries, setBeneficiaries] = useState([])
  const [form, setForm] = useState(EMPTY)
  const [error, setError] = useState('')
  const [info, setInfo] = useState('')

  const load = () => {
    api.listTransfers().then(setTransfers).catch((e) => setError(e.message))
    api.listBeneficiaries().then(setBeneficiaries).catch(() => {})
  }
  useEffect(() => { load() }, [])

  const submit = async (e) => {
    e.preventDefault()
    setError(''); setInfo('')
    try {
      const id = await api.createTransfer({ ...form, amount: Number(form.amount) })
      setInfo(`Virement créé (id ${id})`)
      setForm(EMPTY)
      setTimeout(load, 400)
    } catch (err) {
      setError(err.message)
    }
  }

  const act = (fn) => async () => {
    setError(''); setInfo('')
    try { await fn(); setTimeout(load, 400) } catch (err) { setError(err.message) }
  }

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value })
  const nameOf = (id) => {
    const b = beneficiaries.find((x) => x.id === id)
    return b ? `${b.prenom} ${b.nom}` : id?.slice(0, 8)
  }

  return (
    <section>
      <h2>Nouveau virement</h2>
      <form onSubmit={submit} className="form">
        <select value={form.beneficiaryId} onChange={set('beneficiaryId')} required>
          <option value="">— Bénéficiaire —</option>
          {beneficiaries.map((b) => (
            <option key={b.id} value={b.id}>{b.prenom} {b.nom}</option>
          ))}
        </select>
        <input placeholder="RIB débité (24 chiffres)" value={form.sourceRib} onChange={set('sourceRib')} required maxLength={24} />
        <input type="number" step="0.01" placeholder="Montant (DH)" value={form.amount} onChange={set('amount')} required />
        <input placeholder="Description" value={form.description} onChange={set('description')} />
        <select value={form.type} onChange={set('type')}>
          <option value="NORMAL">Normal</option>
          <option value="INSTANTANE">Instantané</option>
        </select>
        <button type="submit">Envoyer</button>
      </form>
      {error && <p className="error">{error}</p>}
      {info && <p className="ok">{info}</p>}

      <h2>Virements <button className="link" onClick={load}>↻ Actualiser</button></h2>
      <table>
        <thead>
          <tr><th>Date</th><th>Bénéficiaire</th><th>Montant</th><th>Type</th><th>État</th><th>Actions</th></tr>
        </thead>
        <tbody>
          {transfers.map((t) => (
            <tr key={t.id}>
              <td>{t.date ? new Date(t.date).toLocaleString('fr-FR') : ''}</td>
              <td>{nameOf(t.beneficiaryId)}</td>
              <td>{t.amount} DH</td>
              <td>{t.type}</td>
              <td><span className={`badge ${t.status}`}>{t.status}</span></td>
              <td>
                {t.status === 'PENDING' ? (
                  <>
                    <button onClick={act(() => api.execute(t.id))}>Exécuter</button>
                    <button onClick={act(() => api.reject(t.id, 'Rejeté par le client'))}>Rejeter</button>
                    <button onClick={act(() => api.cancel(t.id))}>Annuler</button>
                  </>
                ) : '—'}
              </td>
            </tr>
          ))}
          {transfers.length === 0 && <tr><td colSpan="6">Aucun virement</td></tr>}
        </tbody>
      </table>
    </section>
  )
}
