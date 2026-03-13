-- ===========================================================================
-- PGVector Initialization for Enterprise Architect Sentinel
-- ===========================================================================
-- This script:
--   1. Enables the pgvector extension
--   2. Creates the vector_store table for Spring AI (auto-created if initialize-schema: true)
--   3. Creates HNSW index for high-performance ANN search
-- ===========================================================================

-- Enable pgvector extension
CREATE EXTENSION IF NOT EXISTS vector;

-- Note: Spring AI PGVector auto-creates the 'vector_store' table when
-- spring.ai.vectorstore.pgvector.initialize-schema: true
-- The schema is:
--   - id UUID PRIMARY KEY
--   - content TEXT
--   - metadata JSON
--   - embedding VECTOR(1024)  -- Claude Sonnet 4 dimension
--
-- This script creates additional indexes for performance

-- Wait for Spring AI to create the table, then add indexes
-- If you want manual control, set initialize-schema: false and uncomment below:

/*
CREATE TABLE IF NOT EXISTS vector_store (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    content TEXT,
    metadata JSON,
    embedding VECTOR(1024)
);
*/

-- Create HNSW index for Approximate Nearest Neighbor search
-- HNSW is superior to IVFFlat for most RAG use cases (faster queries, better recall)
-- Using cosine distance (<=>) as specified in config
CREATE INDEX IF NOT EXISTS vector_store_embedding_idx
ON vector_store USING hnsw (embedding vector_cosine_ops)
WITH (m = 16, ef_construction = 64);

-- Create GIN index on metadata for fast filtering
CREATE INDEX IF NOT EXISTS vector_store_metadata_idx
ON vector_store USING GIN (metadata jsonb_path_ops);

-- Grant necessary permissions
GRANT ALL PRIVILEGES ON TABLE vector_store TO sentinel;

-- Verify extension
DO $$
BEGIN
    RAISE NOTICE 'PGVector extension version: %', (SELECT extversion FROM pg_extension WHERE extname = 'vector');
    RAISE NOTICE 'Indexes created for Spring AI vector_store table';
    RAISE NOTICE 'Vector dimension: 1024 (Claude Sonnet 4)';
END $$;
