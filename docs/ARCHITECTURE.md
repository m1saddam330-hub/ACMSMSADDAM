# Architecture

Local-First: SQLite/SQLCipher + Supabase sync.
Layers: UI → ViewModel → Repository → Room/Supabase.
Every operation in a single Transaction.
Double-entry accounting enforced.