DO $migration$
BEGIN
 IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema=current_schema() AND table_name='app_user' AND column_name='id' AND data_type='bigint') THEN
  ALTER TABLE user_session DROP CONSTRAINT user_session_user_id_fkey;
  ALTER TABLE app_user ALTER COLUMN id DROP IDENTITY;
  ALTER TABLE app_user ALTER COLUMN id TYPE uuid USING ('0000000000000001'||lpad(to_hex(id),16,'0'))::uuid;
  ALTER TABLE app_user ALTER COLUMN id SET DEFAULT gen_random_uuid();
  ALTER TABLE user_session ALTER COLUMN user_id TYPE uuid USING ('0000000000000001'||lpad(to_hex(user_id),16,'0'))::uuid;
  ALTER TABLE user_session ADD FOREIGN KEY (user_id) REFERENCES app_user(id);
 END IF;
END;
$migration$;

CREATE TABLE IF NOT EXISTS app_user (
 id uuid DEFAULT gen_random_uuid() PRIMARY KEY,
 username varchar(80) UNIQUE NOT NULL,
 password_hash text NOT NULL,
 salt text NOT NULL,
 role varchar(20) NOT NULL CHECK(role IN ('MANAGER','CUSTOMER'))
);
CREATE TABLE IF NOT EXISTS user_session (
 token_hash char(64) PRIMARY KEY,
 user_id uuid NOT NULL REFERENCES app_user(id),
 expires_at timestamptz NOT NULL
);
CREATE INDEX IF NOT EXISTS session_expiry ON user_session(expires_at);
