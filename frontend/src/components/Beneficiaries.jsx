import { useEffect, useState } from 'react'
import { api } from '../api.js'

const EMPTY = { nom: '', prenom: '', rib: '', personType: 'PHYSIQUE' }

export default function Beneficiaries() {
  const [items, setItems] = useState([])
  const [form, setForm] = useState(EMPTY)
  const [error, setError] = useState('')
  const [info, setInfo] = useState('')

  const load = () => api.listBeneficiaries().then(setItems).catch((e) => setError(e.message))
  useEffect(() => { load() }, [])

  const submit = async (e) => {
    e.preventDefault()
    setError(''); setInfo('')
    try {
      const id = await api.createBeneficiary(form)
      setInfo(`Bénéficiaire créé (id ${id})`)
      setForm(EMPTY)
      // la projection est asynchrone (eventual consistency)
      setTimeout(load, 400)
    } catch (err) {
      setError(err.message)
    }
  }

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value })

  return (
    <section>
      <h2>Nouveau bénéficiaire</h2>
      <form onSubmit={submit} className="form">
        <input placeholder="Nom" value={form.nom} onChange={set('nom')} required />
        <input placeholder="Prénom" value={form.prenom} onChange={set('prenom')} required />
        <input placeholder="RIB (24 chiffres)" value={form.rib} onChange={set('rib')} required maxLength={24} />
        <select value={form.personType} onChange={set('personType')}>
          <option value="PHYSIQUE">Personne physique</option>
          <option value="MORALE">Personne morale</option>
        </select>
        <button type="submit">Ajouter</button>
      </form>
      {error && <p className="error">{error}</p>}
      {info && <p className="ok">{info}</p>}

      <h2>Liste des bénéficiaires</h2>
      <table>
        <thead>
          <tr><th>Id</th><th>Nom</th><th>Prénom</th><th>RIB</th><th>Type</th></tr>
        </thead>
        <tbody>
          {items.map((b) => (
            <tr key={b.id}>
              <td title={b.id}>{b.id.slice(0, 8)}…</td>
              <td>{b.nom}</td><td>{b.prenom}</td><td>{b.rib}</td><td>{b.personType}</td>
            </tr>
          ))}
          {items.length === 0 && <tr><td colSpan="5">Aucun bénéficiaire</td></tr>}
        </tbody>
      </table>
    </section>
  )
}
