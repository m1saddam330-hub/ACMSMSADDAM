import { createClient } from '@/lib/supabase/server'
import { redirect } from 'next/navigation'
export default async function DashboardPage() {
  const sb = createClient()
  const { data: { user } } = await sb.auth.getUser()
  if (!user) redirect('/login')
  const { data: m } = await sb.from('store_members')
    .select('store_id').eq('user_id', user.id).single()
  const today = new Date().toISOString().slice(0, 10)
  const { data: sales } = await sb.from('invoices').select('total')
    .eq('store_id', m?.store_id).eq('type', 'sale').gte('date', today)
  const total = sales?.reduce((s, i) => s + Number(i.total), 0) ?? 0
  return (
    <div className="p-8 space-y-6">
      <h1 className="text-3xl font-bold">نظرة عامة</h1>
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div className="bg-white p-6 rounded-xl shadow-sm">
          <p className="text-gray-500 text-sm">مبيعات اليوم</p>
          <p className="text-3xl font-bold mt-2">{total.toFixed(2)} ر.س</p>
        </div>
        <div className="bg-white p-6 rounded-xl shadow-sm">
          <p className="text-gray-500 text-sm">عدد الفواتير</p>
          <p className="text-3xl font-bold mt-2">{sales?.length ?? 0}</p>
        </div>
      </div>
    </div>
  )
}