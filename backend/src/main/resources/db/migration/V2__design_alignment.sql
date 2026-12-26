-- Design alignment migration (aditiva sobre V1, nunca editar V1)
-- Soporta el diseño inicial: tareas con canal sugerido / origen manual-auto,
-- tareas automáticas por regla, y columnas preparadas para nota interna (fase 2).

ALTER TABLE tasks
  ADD COLUMN suggested_channel VARCHAR(20),
  ADD COLUMN origin VARCHAR(20) NOT NULL DEFAULT 'MANUAL',
  ADD COLUMN rule_key VARCHAR(60);

ALTER TABLE tasks
  ADD CONSTRAINT chk_tasks_suggested_channel CHECK (suggested_channel IS NULL OR suggested_channel IN ('WHATSAPP', 'EMAIL'));
ALTER TABLE tasks
  ADD CONSTRAINT chk_tasks_origin CHECK (origin IN ('MANUAL', 'AUTO'));

CREATE INDEX ix_tasks_company_origin ON tasks (company_id, origin);
CREATE INDEX ix_tasks_company_rule_key ON tasks (company_id, rule_key);

-- Columna preparada para nota interna (fase 2: mensajes.kind = 'NOTE').
-- Hoy solo se añade la columna; sin uso funcional hasta FASE 2.
ALTER TABLE messages
  ADD COLUMN kind VARCHAR(20) NOT NULL DEFAULT 'MESSAGE';

ALTER TABLE messages
  ADD CONSTRAINT chk_messages_kind CHECK (kind IN ('MESSAGE', 'NOTE'));

CREATE INDEX ix_messages_conversation_kind ON messages (conversation_id, kind);
