CREATE OR REPLACE FUNCTION total_sales_today(p_store_id UUID)
RETURNS NUMERIC AS $$
  SELECT COALESCE(SUM(total),0)::NUMERIC FROM invoices
  WHERE store_id=p_store_id AND type='sale'
    AND date::date=CURRENT_DATE AND deleted_at IS NULL;
$$ LANGUAGE SQL STABLE;

CREATE OR REPLACE FUNCTION sales_by_day(p_store_id UUID, p_from TIMESTAMPTZ)
RETURNS TABLE(date TEXT, total NUMERIC) AS $$
  SELECT date::date::text, SUM(total)::NUMERIC FROM invoices
  WHERE store_id=p_store_id AND type='sale' AND date>=p_from AND deleted_at IS NULL
  GROUP BY date::date ORDER BY 1;
$$ LANGUAGE SQL STABLE;