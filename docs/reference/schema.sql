-- Planned reference schema; not the implemented M0 Room schema.
-- Connected platform accounts; multiple accounts per platform are allowed
CREATE TABLE account (
  id            TEXT PRIMARY KEY,
  platform      TEXT NOT NULL CHECK (platform IN
                  ('telegram','email','zalo','whatsapp','messenger','sms','facebook_web')),
  display_name  TEXT NOT NULL,
  external_id   TEXT,                -- User ID / email address / phone number
  enabled       INTEGER NOT NULL DEFAULT 1,
  fidelity      TEXT NOT NULL CHECK (fidelity IN ('F1','F2','F3')),  -- Derived from active channel links
  settings_json TEXT NOT NULL DEFAULT '{}',
  created_at    INTEGER NOT NULL
);

-- One account connection path (A, B, W, or C)
CREATE TABLE channel_link (
  id          TEXT PRIMARY KEY,
  account_id  TEXT NOT NULL REFERENCES account(id) ON DELETE CASCADE,
  tier        TEXT NOT NULL CHECK (tier IN ('A','B','W','C')),
  auth_state  TEXT NOT NULL,         -- READY | AUTH_REQUIRED | ERROR | DISABLED
  enabled     INTEGER NOT NULL DEFAULT 1,
  last_event_ts INTEGER,             -- Measured for the Connections screen (K2)
  UNIQUE (account_id, tier)
);

CREATE TABLE contact (
  id           TEXT PRIMARY KEY,
  display_name TEXT NOT NULL,
  avatar_ref   TEXT,
  note         TEXT,
  birthday     TEXT,                 -- Optional MM-DD or YYYY-MM-DD
  follow_up_days INTEGER,            -- Follow-up reminder after N days
  created_at   INTEGER NOT NULL
);

CREATE TABLE identity (
  id           TEXT PRIMARY KEY,
  account_id   TEXT NOT NULL REFERENCES account(id) ON DELETE CASCADE,
  contact_id   TEXT REFERENCES contact(id) ON DELETE SET NULL,  -- NULL means not merged
  external_id  TEXT NOT NULL,
  display_name TEXT NOT NULL,
  phone_e164   TEXT,
  email        TEXT,
  avatar_ref   TEXT,
  merge_score  REAL,
  UNIQUE (account_id, external_id)
);

CREATE TABLE conversation (
  id               TEXT PRIMARY KEY,
  account_id       TEXT NOT NULL REFERENCES account(id) ON DELETE CASCADE,
  external_key     TEXT NOT NULL,    -- Chat ID, thread ID, or notification-derived key
  kind             TEXT NOT NULL CHECK (kind IN ('DM','GROUP','CHANNEL','EMAIL_THREAD','SMS_THREAD')),
  title            TEXT NOT NULL,
  title_norm       TEXT NOT NULL,
  avatar_ref       TEXT,
  last_message_id  TEXT,
  last_ts          INTEGER NOT NULL DEFAULT 0,
  last_preview     TEXT,
  unread_count     INTEGER NOT NULL DEFAULT 0,
  pinned           INTEGER NOT NULL DEFAULT 0,
  muted_until      INTEGER,
  archived         INTEGER NOT NULL DEFAULT 0,
  snoozed_until    INTEGER,
  priority         INTEGER NOT NULL DEFAULT 0,   -- 0 normal, 1 important, -1 low
  needs_reply      INTEGER NOT NULL DEFAULT 0,   -- Last incoming message remains unanswered after N hours
  can_send         INTEGER NOT NULL DEFAULT 1,
  can_send_media   INTEGER NOT NULL DEFAULT 1,
  source           TEXT NOT NULL,    -- DIRECT | NOTIFICATION
  link_id          TEXT REFERENCES channel_link(id),
  extra_json       TEXT NOT NULL DEFAULT '{}',
  UNIQUE (account_id, external_key)
);
CREATE INDEX idx_conv_inbox ON conversation (archived, pinned DESC, last_ts DESC);
CREATE INDEX idx_conv_platform ON conversation (account_id, archived, last_ts DESC);

CREATE TABLE participant (
  conversation_id TEXT NOT NULL REFERENCES conversation(id) ON DELETE CASCADE,
  identity_id     TEXT NOT NULL REFERENCES identity(id) ON DELETE CASCADE,
  role            TEXT NOT NULL DEFAULT 'MEMBER',
  PRIMARY KEY (conversation_id, identity_id)
);

CREATE TABLE message (
  id               TEXT PRIMARY KEY,
  conversation_id  TEXT NOT NULL REFERENCES conversation(id) ON DELETE CASCADE,
  external_id      TEXT,
  client_id        TEXT NOT NULL,    -- App-generated idempotency key
  sender_identity  TEXT REFERENCES identity(id),
  direction        TEXT NOT NULL CHECK (direction IN ('IN','OUT')),
  ts               INTEGER NOT NULL,
  seq              INTEGER NOT NULL,
  kind             TEXT NOT NULL,    -- TEXT | MEDIA | STICKER | LOCATION | CALL | SYSTEM | EMAIL
  body             TEXT,
  body_norm        TEXT,
  status           TEXT NOT NULL,    -- QUEUED | SENDING | SENT | HANDED_OFF | DELIVERED | READ | FAILED | RECEIVED | CANCELLED
  fail_reason      TEXT,
  reply_to_id      TEXT REFERENCES message(id),
  edited_ts        INTEGER,
  deleted          INTEGER NOT NULL DEFAULT 0,
  starred          INTEGER NOT NULL DEFAULT 0,
  source           TEXT NOT NULL,    -- DIRECT | NOTIFICATION
  link_id          TEXT REFERENCES channel_link(id),
  extra_json       TEXT NOT NULL DEFAULT '{}',
  UNIQUE (conversation_id, external_id),
  UNIQUE (client_id)
);
CREATE INDEX idx_msg_conv_ts ON message (conversation_id, ts DESC, seq DESC);
CREATE INDEX idx_msg_status ON message (status) WHERE status IN ('QUEUED','SENDING','FAILED');

CREATE TABLE attachment (
  id            TEXT PRIMARY KEY,
  message_id    TEXT NOT NULL REFERENCES message(id) ON DELETE CASCADE,
  kind          TEXT NOT NULL,       -- IMAGE | VIDEO | AUDIO | VOICE | FILE | STICKER
  mime          TEXT, name TEXT, size_bytes INTEGER, duration_ms INTEGER,
  width INTEGER, height INTEGER,
  remote_ref    TEXT,                -- For example, a TDLib file ID
  local_path    TEXT, thumb_path TEXT,
  state         TEXT NOT NULL,       -- REMOTE | DOWNLOADING | READY | FAILED | UPLOADING
  progress      REAL NOT NULL DEFAULT 0,
  sha256        TEXT
);
CREATE INDEX idx_att_message ON attachment (message_id);
CREATE INDEX idx_att_gallery ON attachment (kind, state);

CREATE TABLE reaction (
  message_id  TEXT NOT NULL REFERENCES message(id) ON DELETE CASCADE,
  identity_id TEXT NOT NULL REFERENCES identity(id) ON DELETE CASCADE,
  emoji       TEXT NOT NULL,
  ts          INTEGER NOT NULL,
  PRIMARY KEY (message_id, identity_id)
);

CREATE TABLE outbox (
  id              TEXT PRIMARY KEY,
  account_id      TEXT NOT NULL REFERENCES account(id) ON DELETE CASCADE,
  message_id      TEXT REFERENCES message(id) ON DELETE CASCADE,
  op              TEXT NOT NULL,     -- SEND | EDIT | DELETE | MARK_READ | REACT
  payload_json    TEXT NOT NULL,
  state           TEXT NOT NULL,     -- PENDING | IN_FLIGHT | DONE | FAILED_RETRYABLE | FAILED_PERMANENT
  attempts        INTEGER NOT NULL DEFAULT 0,
  next_attempt_at INTEGER NOT NULL,
  last_error      TEXT,
  created_at      INTEGER NOT NULL
);
CREATE INDEX idx_outbox_due ON outbox (state, next_attempt_at);

CREATE TABLE draft (
  conversation_id TEXT PRIMARY KEY REFERENCES conversation(id) ON DELETE CASCADE,
  body TEXT, attachments_json TEXT, updated_at INTEGER NOT NULL
);

CREATE TABLE scheduled_send (
  id TEXT PRIMARY KEY,
  conversation_id TEXT NOT NULL REFERENCES conversation(id) ON DELETE CASCADE,
  draft_json TEXT NOT NULL, send_at INTEGER NOT NULL,
  state TEXT NOT NULL                -- WAITING | SENT | CANCELLED | FAILED
);

-- Tasks, bills, reminders, notes, and parcel references
CREATE TABLE item (
  id                TEXT PRIMARY KEY,
  kind              TEXT NOT NULL CHECK (kind IN ('TASK','BILL','REMINDER','NOTE','PARCEL')),
  title             TEXT NOT NULL,
  title_norm        TEXT NOT NULL,
  body              TEXT,
  due_ts            INTEGER,
  amount_vnd        INTEGER,         -- Integer VND amount for bills
  recurrence        TEXT,            -- For example, MONTHLY
  state             TEXT NOT NULL,   -- OPEN | DONE | SNOOZED | DISMISSED
  origin            TEXT NOT NULL,   -- MANUAL | SUGGESTED_ACCEPTED | RULE
  source_message_id TEXT REFERENCES message(id) ON DELETE SET NULL,
  conversation_id   TEXT REFERENCES conversation(id) ON DELETE SET NULL,
  extra_json        TEXT NOT NULL DEFAULT '{}',
  created_at        INTEGER NOT NULL
);
CREATE INDEX idx_item_due ON item (state, due_ts);

CREATE TABLE rule (
  id TEXT PRIMARY KEY, enabled INTEGER NOT NULL DEFAULT 1, priority INTEGER NOT NULL DEFAULT 100,
  name TEXT NOT NULL, when_json TEXT NOT NULL, then_json TEXT NOT NULL
);

-- Potential missing-message interval; tier B has no recoverable history
CREATE TABLE gap (
  id TEXT PRIMARY KEY,
  link_id TEXT NOT NULL REFERENCES channel_link(id) ON DELETE CASCADE,
  from_ts INTEGER NOT NULL, to_ts INTEGER NOT NULL,
  reason TEXT NOT NULL               -- SERVICE_DOWN | LISTENER_DISCONNECTED | NO_NETWORK | PHONE_OFF
);

CREATE TABLE email_meta (
  message_id TEXT PRIMARY KEY REFERENCES message(id) ON DELETE CASCADE,
  rfc_msgid TEXT, in_reply_to TEXT, refs TEXT, subject TEXT,
  folder TEXT NOT NULL, imap_uid INTEGER, uidvalidity INTEGER, html_ref TEXT
);

-- Planned full-text search index
CREATE VIRTUAL TABLE message_fts USING fts5(body_norm, title_norm, content='', tokenize='unicode61');
