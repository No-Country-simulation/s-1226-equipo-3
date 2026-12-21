-- 1. Usuarios del CRM
CREATE TABLE usuarios (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    rol VARCHAR(20) NOT NULL DEFAULT 'VENDEDOR',
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_rol
        CHECK (rol IN ('ADMIN', 'VENDEDOR'))
);

-- 2. Etapas del embudo comercial
CREATE TABLE etapas (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL UNIQUE,
    orden INTEGER NOT NULL UNIQUE,

    CONSTRAINT chk_orden
        CHECK (orden > 0)
);

-- 3. Contactos
CREATE TABLE contactos (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    email VARCHAR(150),
    telefono VARCHAR(30),
    empresa VARCHAR(150),
    notas TEXT,

    usuario_id BIGINT REFERENCES usuarios(id)
        ON DELETE SET NULL,

    etapa_id BIGINT NOT NULL REFERENCES etapas(id),

    creado_en TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    actualizado_en TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 4. Interacciones
CREATE TABLE interacciones (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    contacto_id BIGINT NOT NULL REFERENCES contactos(id),
    usuario_id BIGINT REFERENCES usuarios(id)
        ON DELETE SET NULL,

    canal VARCHAR(20) NOT NULL,
    direccion VARCHAR(20) NOT NULL,
    descripcion TEXT,
    fecha TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_canal
        CHECK (canal IN ('EMAIL', 'WHATSAPP', 'LLAMADA', 'OTRO')),

    CONSTRAINT chk_direccion
        CHECK (direccion IN ('ENTRANTE', 'SALIENTE'))
);

-- 5. Etiquetas
CREATE TABLE etiquetas (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL UNIQUE
);

-- 6. Relación contactos-etiquetas
CREATE TABLE contacto_etiquetas (
    contacto_id BIGINT NOT NULL REFERENCES contactos(id)
        ON DELETE CASCADE,

    etiqueta_id BIGINT NOT NULL REFERENCES etiquetas(id)
        ON DELETE CASCADE,

    PRIMARY KEY (contacto_id, etiqueta_id)
);

-- Índices para consultas frecuentes
CREATE INDEX idx_contactos_usuario ON contactos(usuario_id);
CREATE INDEX idx_contactos_etapa ON contactos(etapa_id);
CREATE INDEX idx_interacciones_contacto ON interacciones(contacto_id);
CREATE INDEX idx_interacciones_usuario ON interacciones(usuario_id);
CREATE INDEX idx_contacto_etiquetas_etiqueta
    ON contacto_etiquetas(etiqueta_id);
