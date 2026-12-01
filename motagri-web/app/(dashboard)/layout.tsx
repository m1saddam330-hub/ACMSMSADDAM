import Link from 'next/link'
import { createClient } from '@/lib/supabase/server'
import { redirect } from 'next/navigation'
export default async function Layout({ children }: { children: React.ReactNode }) {
  const sb = createClient()
  const { data: { user } } = await sb.auth.getUser()
  if (!user) redirect('/login')
  const nav = [
    { href: '/', label: 'الرئيسية' }, { href: '/invoices', label: 'الفواتير' },
    { href: '/products', label: 'المنتجات' }, { href: '/customers', label: 'العملاء' } ]
  return (
    <div className="min-h-screen flex">
      <aside className="w-64 bg-slate-900 text-white p-6">
        <h2 className="text-xl font-bold mb-6">دفتر متجري</h2>
        <nav className="space-y-2">
          {nav.map(n => <Link key={n.href} href={n.href}
            className="block p-2 rounded-lg hover:bg-slate-800">{n.label}</Link>)}
        </nav>
      </aside>
      <main className="flex-1 bg-gray-50">{children}</main>
    </div>
  )
}