import { createClient } from '@/lib/supabase/server'
export default async function CustomersPage() {
  const sb = createClient()
  const { data: { user } } = await sb.auth.getUser()
  const { data: m } = await sb.from('store_members')
    .select('store_id').eq('user_id', user!.id).single()
  const { data: customers } = await sb.from('customers')
    .select('*').eq('store_id', m?.store_id)
  return (
    <div className="p-8">
      <h1 className="text-2xl font-bold mb-6">العملاء</h1>
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        {customers?.map(c => (
          <div key={c.id} className="bg-white p-4 rounded-xl shadow-sm">
            <p className="font-bold">{c.name}</p>
            <p className="text-sm text-gray-500">{c.phone ?? '—'}</p>
            <p className="text-lg mt-2">{Number(c.balance).toFixed(2)} ر.س</p>
          </div>
        ))}
      </div>
    </div>
  )
}