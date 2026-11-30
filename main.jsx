import React, { useEffect, useState } from 'react'
import { createRoot } from 'react-dom/client'
import axios from 'axios'
import './styles.css'

const API = 'http://localhost:8080/api'
const api = axios.create({ baseURL: API })

function App() {
  const [token, setToken] = useState(localStorage.getItem('token'))
  const [mode, setMode] = useState('login')
  const [message, setMessage] = useState('')
  const [accounts, setAccounts] = useState([])
  const [selected, setSelected] = useState('')
  const [amount, setAmount] = useState('')
  const [toAccount, setToAccount] = useState('')
  const [transactions, setTransactions] = useState([])

  const authConfig = () => ({ headers: { Authorization: `Bearer ${token}` } })

  async function loadAccounts() {
    const res = await api.get('/banking/accounts', authConfig())
    setAccounts(res.data)
    if (!selected && res.data.length) setSelected(res.data[0].accountNumber)
  }

  useEffect(() => { if (token) loadAccounts().catch(() => logout()) }, [token])

  async function submitAuth(e) {
    e.preventDefault()
    setMessage('')
    const data = Object.fromEntries(new FormData(e.target))
    try {
      const endpoint = mode === 'login' ? '/auth/login' : '/auth/register'
      const res = await api.post(endpoint, data)
      localStorage.setItem('token', res.data.token)
      setToken(res.data.token)
      setMessage(`Welcome ${res.data.name}`)
    } catch (err) {
      setMessage(err.response?.data?.error || 'Request failed')
    }
  }

  function logout() {
    localStorage.removeItem('token')
    setToken(null)
    setAccounts([])
    setTransactions([])
  }

  async function createAccount() {
    try {
      await api.post('/banking/accounts', {}, authConfig())
      await loadAccounts()
      setMessage('Account created successfully')
    } catch (err) { setMessage(err.response?.data?.error || 'Failed') }
  }

  async function moneyAction(action) {
    try {
      await api.post(`/banking/accounts/${selected}/${action}`,
        { amount: Number(amount) }, authConfig())
      setAmount('')
      await loadAccounts()
      setMessage(`${action} successful`)
    } catch (err) { setMessage(err.response?.data?.error || 'Transaction failed') }
  }

  async function transfer() {
    try {
      await api.post(`/banking/accounts/${selected}/transfer`,
        { amount: Number(amount), toAccountNumber: toAccount }, authConfig())
      setAmount('')
      setToAccount('')
      await loadAccounts()
      setMessage('Transfer successful')
    } catch (err) { setMessage(err.response?.data?.error || 'Transfer failed') }
  }

  async function showHistory() {
    try {
      const res = await api.get(`/banking/accounts/${selected}/transactions`, authConfig())
      setTransactions(res.data)
    } catch (err) { setMessage('Could not load history') }
  }

  if (!token) return (
    <main className="auth">
      <section className="card">
        <h1>🏦 Mercy Bank</h1>
        <p className="muted">Banking Transaction Management System</p>
        <form onSubmit={submitAuth}>
          {mode === 'register' && <input name="name" placeholder="Full name" required />}
          <input name="email" type="email" placeholder="Email" required />
          <input name="password" type="password" placeholder="Password" required minLength="6" />
          <button>{mode === 'login' ? 'Login' : 'Create account'}</button>
        </form>
        <button className="secondary" onClick={() => setMode(mode === 'login' ? 'register' : 'login')}>
          {mode === 'login' ? 'New user? Register' : 'Already registered? Login'}
        </button>
        {message && <p className="message">{message}</p>}
      </section>
    </main>
  )

  const current = accounts.find(a => a.accountNumber === selected)

  return (
    <main className="dashboard">
      <header>
        <div><h1>🏦 Mercy Bank</h1><span>Secure banking dashboard</span></div>
        <button onClick={logout}>Logout</button>
      </header>

      <section className="grid">
        <div className="card">
          <h2>My Accounts</h2>
          <select value={selected} onChange={e => setSelected(e.target.value)}>
            {accounts.map(a => <option key={a.accountNumber} value={a.accountNumber}>{a.accountNumber}</option>)}
          </select>
          {current ? <h3>Balance: ₹ {Number(current.balance).toFixed(2)}</h3> : <p>No account yet.</p>}
          <button onClick={createAccount}>+ Create Account</button>
        </div>

        <div className="card">
          <h2>Deposit / Withdraw</h2>
          <input type="number" min="0.01" step="0.01" value={amount} onChange={e => setAmount(e.target.value)} placeholder="Amount" />
          <div className="row">
            <button onClick={() => moneyAction('deposit')}>Deposit</button>
            <button onClick={() => moneyAction('withdraw')}>Withdraw</button>
          </div>
        </div>

        <div className="card">
          <h2>Transfer Money</h2>
          <input value={toAccount} onChange={e => setToAccount(e.target.value)} placeholder="Destination account" />
          <input type="number" min="0.01" step="0.01" value={amount} onChange={e => setAmount(e.target.value)} placeholder="Amount" />
          <button onClick={transfer}>Transfer</button>
        </div>

        <div className="card">
          <h2>Transactions</h2>
          <button onClick={showHistory}>Load History</button>
          <div className="history">
            {transactions.map(t => (
              <div className="transaction" key={t.id}>
                <span>{t.type}<br/><small>{new Date(t.createdAt).toLocaleString()}</small></span>
                <b>₹ {Number(t.amount).toFixed(2)}</b>
              </div>
            ))}
          </div>
        </div>
      </section>
      {message && <div className="toast">{message}</div>}
    </main>
  )
}

createRoot(document.getElementById('root')).render(<App />)
