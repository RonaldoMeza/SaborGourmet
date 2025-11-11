USE saborgourmet;

-- Password for both: "password" (BCrypt hash)
INSERT INTO usuario (correo, password, rol, estado) VALUES
  ('admin@saborgourmet.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOaumaSYpj0uJ8i4prnpo2G0o83r8f6Hm', 'ADMIN', 'ACTIVO')
ON DUPLICATE KEY UPDATE password=VALUES(password), rol=VALUES(rol), estado=VALUES(estado);

INSERT INTO usuario (correo, password, rol, estado) VALUES
  ('mozo1@saborgourmet.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOaumaSYpj0uJ8i4prnpo2G0o83r8f6Hm', 'MOZO', 'ACTIVO')
ON DUPLICATE KEY UPDATE password=VALUES(password), rol=VALUES(rol), estado=VALUES(estado);
