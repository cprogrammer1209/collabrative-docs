-- Database initialization script for Collaborative Editor

-- Create database if it doesn't exist (this is handled by docker-compose)
-- CREATE DATABASE IF NOT EXISTS collaborative_editor;

-- Create extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Create schemas for better organization
CREATE SCHEMA IF NOT EXISTS auth;
CREATE SCHEMA IF NOT EXISTS documents;
CREATE SCHEMA IF NOT EXISTS permissions;
CREATE SCHEMA IF NOT EXISTS exports;

-- Grant permissions
GRANT ALL PRIVILEGES ON SCHEMA auth TO postgres;
GRANT ALL PRIVILEGES ON SCHEMA documents TO postgres;
GRANT ALL PRIVILEGES ON SCHEMA permissions TO postgres;
GRANT ALL PRIVILEGES ON SCHEMA exports TO postgres;

-- Set default search path
ALTER DATABASE collaborative_editor SET search_path TO public, auth, documents, permissions, exports;
