CREATE TABLE production_projection (
    preparation_id TEXT PRIMARY KEY,
    plats JSONB NOT NULL CHECK (jsonb_typeof(plats) = 'array'),
    status TEXT NOT NULL CHECK (status IN ('A_PRODUIRE', 'PRODUCTION_TERMINEE'))
);
