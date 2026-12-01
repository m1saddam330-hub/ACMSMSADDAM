import { createClient } from '@/lib/supabase/server'
export default async function InvoicesPage() {
  const sb = createClient()
  const { data: { user } } = await sb.auth.getUser()
  const { data: m } = await sb.from('store_members')
    .select('store_id').eq('user_id', user!.id).single()
  const { data: invoices } = await sb.from('invoices')
    .select('*').eq('store_id', m?.store_id)
    .order('date', { ascending: false }).limit(100)
  return (
    <div className="p-8">
      <h1 className="text-2xl font-bold mb-6">الفواتير</h1>
      <div className="bg-white rounded-xl shadow-sm overflow-hidden">
        <table className="w-full">
          <thead className="bg-gray-50"><tr>
            <th className="p-3 text-right">رقم</th>
            <th className="p-3 text-right">التاريخ</th>
            <th className="p-3 text-right">الإجمالي</th>
          </tr></thead>
          <tbody>
            {invoices?.map(i => (
              <tr key={i.id} className="border-t">
                <td className="p-3">{i.invoice_no}</td>
                <td className="p-3">{i.date?.slice(0,10)}</td>
                <td className="p-3">{Number(i.total).toFixed(2)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}