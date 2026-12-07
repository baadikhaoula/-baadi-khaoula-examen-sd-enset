// Toutes les requêtes passent par la passerelle (gateway-service)
export const API = import.meta.env.VITE_API_URL || 'http://localhost:9999'

async function request(path, options = {}) {
  const res = await fetch(`${API}${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  })
  const text = await res.text()
  let data = null
  try { data = text ? JSON.parse(text) : null } catch { data = text }
  if (!res.ok) {
    throw new Error((data && data.error) || (typeof data === 'string' ? data : `Erreur HTTP ${res.status}`))
  }
  return data
}

export const api = {
  listBeneficiaries: () => request('/queries/beneficiaries/all'),
  createBeneficiary: (b) => request('/commands/beneficiaries/create', { method: 'POST', body: JSON.stringify(b) }),
  beneficiaryEvents: (id) => request(`/commands/beneficiaries/events/${id}`),

  listTransfers: () => request('/queries/transfers/all'),
  createTransfer: (t) => request('/commands/transfers/create', { method: 'POST', body: JSON.stringify(t) }),
  execute: (id) => request(`/commands/transfers/${id}/execute`, { method: 'PUT' }),
  reject: (id, reason) => request(`/commands/transfers/${id}/reject`, { method: 'PUT', body: JSON.stringify({ reason }) }),
  cancel: (id) => request(`/commands/transfers/${id}/cancel`, { method: 'PUT' }),
  transferEvents: (id) => request(`/commands/transfers/events/${id}`),

  chat: (message) => request('/chat/ask', { method: 'POST', body: JSON.stringify({ message }) }),
}
