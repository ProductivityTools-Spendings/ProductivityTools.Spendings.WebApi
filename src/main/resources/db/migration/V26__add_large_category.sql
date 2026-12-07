INSERT INTO dictionary_category (name)
VALUES ('Large')
ON CONFLICT (name) DO NOTHING;
