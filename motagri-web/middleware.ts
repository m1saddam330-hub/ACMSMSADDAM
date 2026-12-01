import { createServerClient } from '@supabase/ssr'
import { NextResponse, type NextRequest } from 'next/server'
export async function middleware(req: NextRequest) {
  const res = NextResponse.next()
  const sb = createServerClient(
    process.env.NEXT_PUBLIC_SUPABASE_URL!, process.env.NEXT_PUBLIC_SUPABASE_ANON_KEY!,
    { cookies: {
        getAll: () => req.cookies.getAll(),
        setAll: (l) => l.forEach(c => res.cookies.set(c.name, c.value, c.options)) } })
  const { data: { user } } = await sb.auth.getUser()
  const isAuth = req.nextUrl.pathname.startsWith('/login')
  if (!user && !isAuth) return NextResponse.redirect(new URL('/login', req.url))
  if (user && isAuth) return NextResponse.redirect(new URL('/', req.url))
  return res
}
export const config = { matcher: ['/((?!_next/static|_next/image|favicon.ico).*)'] }