# دفتر متجري

نظام محاسبي عربي متكامل يعمل دون اتصال مع مزامنة سحابية.

## التقنيات
- Android: Kotlin + Compose + Room + SQLCipher
- Sync: Supabase
- Web: Next.js 14 + TypeScript

## البدء
```bash
./gradlew assembleDebug
cd motagri-web && npm install && npm run dev
supabase start && supabase db reset
```