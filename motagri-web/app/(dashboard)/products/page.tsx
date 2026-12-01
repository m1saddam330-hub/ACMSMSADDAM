import { createClient } from '@/lib/supabase/server'
export default async function ProductsPage() {
  const sb = createClient()
  const { data: { user } } = await sb.auth.getUser()
  const { data: m } = await sb.from('store_members')
    .select('store_id').eq('user_id', user!.id).single()
  const { data: products } = await sb.from('products')
    .select('*').eq('store_id', m?.store_id).is('deleted_at', null)
  return (
    <div className="p-8">
      <h1 className="text-2xl font-bold mb-6">المنتجات</h1>
      <div className="bg-white rounded-xl shadow-sm overflow-hidden">
        <table className="w-full">
          <thead className="bg-gray-50"><tr>
            <th className="p-3 text-right">الاسم</th>
            <th className="p-3 text-right">البيع</th>
          </tr></thead>
          <tbody>
            {products?.map(p => (
              <tr key={p.id} className="border-t">
                <td className="p-3">{p.name}</td>
                <td className="p-3">{Number(p.sale_price).toFixed(2)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}