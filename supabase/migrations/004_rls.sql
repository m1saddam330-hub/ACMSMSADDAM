ALTER TABLE stores ENABLE ROW LEVEL SECURITY;
CREATE POLICY "store_access" ON stores FOR ALL
    USING (id IN (SELECT store_id FROM store_members WHERE user_id = auth.uid()));

DO $$
DECLARE t TEXT;
BEGIN
  FOR t IN SELECT tablename FROM pg_tables
           WHERE schemaname='public'
           AND tablename NOT IN ('currencies','exchange_rates','stores','store_members')
           AND EXISTS (SELECT 1 FROM information_schema.columns
                       WHERE table_name=t AND column_name='store_id')
  LOOP
    EXECUTE format('ALTER TABLE %I ENABLE ROW LEVEL SECURITY', t);
    EXECUTE format(
      'CREATE POLICY "store_%I" ON %I FOR ALL USING (store_id IN (SELECT store_id FROM store_members WHERE user_id=auth.uid()))',
      t, t);
  END LOOP;
END $$;