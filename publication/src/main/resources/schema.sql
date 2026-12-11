CREATE OR REPLACE FUNCTION pg_temp.menu_category_ids(ids bigint[]) RETURNS uuid[] LANGUAGE sql IMMUTABLE AS $convert$
  SELECT ARRAY(SELECT ('0000000000000002'||lpad(to_hex(n),16,'0'))::uuid FROM unnest(ids) WITH ORDINALITY entry(n,pos) ORDER BY pos)
$convert$;
DO $migration$
BEGIN
 IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=current_schema() AND table_name='cafe_order' AND column_name='id' AND data_type='bigint') THEN
  ALTER TABLE order_item DROP CONSTRAINT order_item_order_id_fkey;
  ALTER TABLE menu_settings DROP CONSTRAINT menu_settings_id_check;
  ALTER TABLE menu_settings ALTER COLUMN id TYPE uuid USING '00000000-0000-4000-8000-000000000001'::uuid;
  ALTER TABLE menu_settings ADD CHECK (id='00000000-0000-4000-8000-000000000001'::uuid);
  ALTER TABLE menu_settings ALTER COLUMN category_order DROP DEFAULT;
  ALTER TABLE menu_settings ALTER COLUMN category_order TYPE uuid[] USING pg_temp.menu_category_ids(category_order);
  ALTER TABLE menu_settings ALTER COLUMN category_order SET DEFAULT '{}';
  UPDATE cafe_order o SET request_payload=o.table_number::text || '|{' || (
    SELECT string_agg((('0000000000000003'||lpad(to_hex(parts[1]::bigint),16,'0'))::uuid)::text || '=' || parts[2], ', ' ORDER BY pos)
    FROM regexp_matches(o.request_payload, '([0-9]+)=([^,}]+)', 'g') WITH ORDINALITY AS entry(parts,pos)
  ) || '}' WHERE request_payload ~ '[{][0-9]+=';
  ALTER TABLE cafe_order ALTER COLUMN id DROP IDENTITY;
  ALTER TABLE cafe_order ALTER COLUMN id TYPE uuid USING ('0000000000000005'||lpad(to_hex(id),16,'0'))::uuid;
  ALTER TABLE cafe_order ALTER COLUMN id SET DEFAULT gen_random_uuid();
  ALTER TABLE order_item ALTER COLUMN order_id TYPE uuid USING ('0000000000000005'||lpad(to_hex(order_id),16,'0'))::uuid;
  ALTER TABLE order_item ALTER COLUMN dish_id TYPE uuid USING ('0000000000000003'||lpad(to_hex(dish_id),16,'0'))::uuid;
  ALTER TABLE order_item ADD FOREIGN KEY (order_id) REFERENCES cafe_order(id);
 END IF;
END;
$migration$;

CREATE TABLE IF NOT EXISTS menu_settings (
 id uuid PRIMARY KEY CHECK(id='00000000-0000-4000-8000-000000000001'::uuid),
 category_order uuid[] NOT NULL DEFAULT '{}'
);
INSERT INTO menu_settings(id) VALUES('00000000-0000-4000-8000-000000000001'::uuid) ON CONFLICT DO NOTHING;
CREATE TABLE IF NOT EXISTS cafe_order (
 id uuid DEFAULT gen_random_uuid() PRIMARY KEY,
 request_id uuid UNIQUE NOT NULL,
 request_payload text NOT NULL,
 table_number integer NOT NULL CHECK(table_number BETWEEN 1 AND 999),
 total numeric(16,2) NOT NULL CHECK(total>=0),
 created_at timestamptz NOT NULL DEFAULT now()
);
CREATE TABLE IF NOT EXISTS order_item (
 order_id uuid NOT NULL REFERENCES cafe_order(id),
 dish_id uuid NOT NULL,
 name varchar(100) NOT NULL,
 quantity integer NOT NULL CHECK(quantity BETWEEN 1 AND 99),
 unit_price numeric(10,2) NOT NULL CHECK(unit_price>=0),
 PRIMARY KEY(order_id,dish_id)
);

ALTER TABLE cafe_order ADD COLUMN IF NOT EXISTS status varchar(12) NOT NULL DEFAULT 'NEW' CHECK(status IN ('NEW','ACCEPTED','COOKING','SERVED'));
