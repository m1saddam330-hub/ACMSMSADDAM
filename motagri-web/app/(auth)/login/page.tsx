'use client'
import { createClient } from '@/lib/supabase/client'
import { useRouter } from 'next/navigation'
import { useState } from 'react'
export default function LoginPage() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState<string | null>(null)
  const router = useRouter()
  const signIn = async (e: React.FormEvent) => {
    e.preventDefault()
    const { error } = await createClient().auth.signInWithPassword({ email, password })
    if (error) setError(error.message); else router.push('/')
  }
  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50">
      <form onSubmit={signIn} className="bg-white p-8 rounded-xl shadow-md w-full max-w-md space-y-4">
        <h1 className="text-2xl font-bold text-center">دفتر متجري</h1>
        <input type="email" value={email} onChange={(e) => setEmail(e.target.value)}
          placeholder="البريد" required className="w-full p-3 border rounded-lg" />
        <input type="password" value={password} onChange={(e) => setPassword(e.target.value)}
          placeholder="كلمة المرور" required className="w-full p-3 border rounded-lg" />
        {error && <p className="text-red-500 text-sm">{error}</p>}
        <button className="w-full bg-blue-600 text-white p-3 rounded-lg">دخول</button>
      </form>
    </div>
  )
}