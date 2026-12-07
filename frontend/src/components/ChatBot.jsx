import { useRef, useState, useEffect } from 'react'
import { api } from '../api.js'

export default function ChatBot() {
  const [messages, setMessages] = useState([
    { role: 'bot', text: "Bonjour ! Posez-moi vos questions sur vos bénéficiaires et vos virements." },
  ])
  const [input, setInput] = useState('')
  const [loading, setLoading] = useState(false)
  const endRef = useRef(null)

  useEffect(() => { endRef.current?.scrollIntoView({ behavior: 'smooth' }) }, [messages])

  const send = async (e) => {
    e.preventDefault()
    const text = input.trim()
    if (!text || loading) return
    setMessages((m) => [...m, { role: 'user', text }])
    setInput('')
    setLoading(true)
    try {
      const res = await api.chat(text)
      setMessages((m) => [...m, { role: 'bot', text: res.answer }])
    } catch (err) {
      setMessages((m) => [...m, { role: 'bot', text: `⚠️ ${err.message}` }])
    } finally {
      setLoading(false)
    }
  }

  return (
    <section>
      <h2>Assistant conversationnel</h2>
      <div className="chat">
        {messages.map((m, i) => (
          <div key={i} className={`bubble ${m.role}`}>{m.text}</div>
        ))}
        {loading && <div className="bubble bot">…</div>}
        <div ref={endRef} />
      </div>
      <form onSubmit={send} className="form">
        <input
          style={{ flex: 1 }}
          placeholder="Ex : Combien de virements sont en attente ?"
          value={input}
          onChange={(e) => setInput(e.target.value)}
        />
        <button type="submit" disabled={loading}>Envoyer</button>
      </form>
    </section>
  )
}
