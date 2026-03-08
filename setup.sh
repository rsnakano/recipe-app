#!/usr/bin/env sh

echo "\n[setup.sh] Creating the database...\n"
psql postgresql://postgres:postgres@localhost:5432/postgres << EOF
DROP DATABASE IF EXISTS recipe_db;
CREATE DATABASE recipe_db;
EOF

psql postgresql://postgres:postgres@localhost:5432/postgres << EOF
DROP USER IF EXISTS recipe_user;
CREATE USER recipe_user WITH PASSWORD 'recipe_user' CREATEDB;
ALTER DATABASE recipe_db OWNER TO recipe_user;
EOF

psql postgresql://postgres:postgres@localhost:5432/recipe_db << EOF
CREATE SCHEMA IF NOT EXISTS recipe_user AUTHORIZATION recipe_user;
ALTER USER recipe_user SET search_path TO recipe_user;
GRANT ALL ON SCHEMA recipe_user TO recipe_user;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp" SCHEMA recipe_user;
EOF

echo "\n[setup.sh] Creating tables...\n"
psql postgresql://recipe_user:recipe_user@localhost:5432/recipe_db << EOF
SET search_path TO recipe_user;

CREATE TABLE IF NOT EXISTS recipes (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    title VARCHAR(50) NOT NULL,
    description VARCHAR(255) NOT NULL,
    servings NUMERIC NOT NULL,
    instructions TEXT NOT NULL,
    is_vegetarian BOOLEAN DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS ingredients (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS recipe_ingredients (
    recipe_id UUID NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
    ingredient_id UUID NOT NULL REFERENCES ingredients(id) ON DELETE CASCADE,
    quantity NUMERIC NOT NULL,
    unit VARCHAR(20) NOT NULL,
    PRIMARY KEY (recipe_id, ingredient_id)
);

CREATE INDEX IF NOT EXISTS idx_recipe_ingredients_recipe_id ON recipe_ingredients(recipe_id);
CREATE INDEX IF NOT EXISTS idx_recipe_ingredients_ingredient_id ON recipe_ingredients(ingredient_id);
EOF