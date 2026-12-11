DO $migration$
BEGIN
 IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=current_schema() AND table_name='promotion' AND column_name='id' AND data_type='bigint') THEN
  ALTER TABLE promotion DROP CONSTRAINT IF EXISTS promotion_dish_id_check;
  ALTER TABLE promotion ALTER COLUMN id DROP IDENTITY;
  ALTER TABLE promotion ALTER COLUMN id TYPE uuid USING ('0000000000000004'||lpad(to_hex(id),16,'0'))::uuid;
  ALTER TABLE promotion ALTER COLUMN id SET DEFAULT gen_random_uuid();
  ALTER TABLE promotion ALTER COLUMN dish_id TYPE uuid USING ('0000000000000003'||lpad(to_hex(dish_id),16,'0'))::uuid;
 END IF;
END;
$migration$;

CREATE EXTENSION IF NOT EXISTS btree_gist;
CREATE TABLE IF NOT EXISTS promotion (
 id uuid DEFAULT gen_random_uuid() PRIMARY KEY,
 dish_id uuid NOT NULL,
 percent integer NOT NULL CHECK(percent BETWEEN 1 AND 99),
 starts_at timestamptz NOT NULL,
 ends_at timestamptz NOT NULL CHECK(ends_at > starts_at),
 EXCLUDE USING gist (dish_id WITH =, tstzrange(starts_at,ends_at,'[)') WITH &&)
);
