# Recipe Demo App

## Setup Instructions

1. Run `mvn clean install -U` to build the project and download the dependencies
2. Run `sh setup.sh` to create the DB with corresponding user and tables
3. Setup the run configuration in your IDE to run the `RecipeAppApplication` class with Java 17
4. Run the application
5. Use the provided Postman collection in `./src/test/resources` to test the API

---

## Design Choices

### Database Schema

#### `recipes`

| Column | Type | Constraint |
|--------|------|------------|
| `id` | UUID | PRIMARY KEY |
| `title` | VARCHAR(50) | |
| `description` | VARCHAR(255) | |
| `servings` | NUMERIC | |
| `instructions` | TEXT | |
| `is_vegetarian` | BOOLEAN | |

#### `recipe_ingredients`

| Column | Type | Constraint |
|--------|------|------------|
| `recipe_id` | UUID | COMPOSITE PRIMARY KEY |
| `ingredient_id` | UUID | COMPOSITE PRIMARY KEY |
| `quantity` | NUMERIC | |
| `unit` | VARCHAR(20) | |

#### `ingredients`

| Column | Type | Constraint |
|--------|------|------------|
| `id` | UUID | PRIMARY KEY |
| `name` | VARCHAR(50) | |

### Concessions

- `is_vegetarian` could be tags in the future for more general categorization
- No Liquibase implementation — can be used for migration files ensuring DB integrity and consistency in production
- Instructions filter is a straightforward string-matcher — could implement more complex matching methods in the future
- Skipped creating a middle service layer — went straight for controller (web layer) → data service

### Assumptions

- If an ingredient is in both `include_ingredients` and `exclude_ingredients` filters, it will be **excluded**

---

## API Design

### `GET /recipes`

Returns all recipes.

---

### `GET /recipes/{id}`

Returns a single recipe by ID.

---

### `POST /recipes`

Creates a new recipe.

**Request Body:**
```json
{
  "title": "string",
  "description": "string",
  "servings": 2,
  "instructions": "string",
  "is_vegetarian": true,
  "ingredients": [
    {
      "name": "string",
      "quantity": 2,
      "unit": "string"
    }
  ]
}
```

**Response Body:**
```json
{
  "id": "string",
  "title": "string",
  "description": "string",
  "servings": 2,
  "instructions": "string",
  "is_vegetarian": true,
  "ingredients": [
    {
      "name": "string",
      "quantity": 2,
      "unit": "string"
    }
  ]
}
```

---

### `POST /recipes/search`

Searches recipes by criteria.

**Request Body:**
```json
{
  "is_vegetarian": true,
  "include_ingredients": ["string"],
  "exclude_ingredients": ["string"],
  "servings": 2,
  "instructions": "string"
}
```

**Response Body:**
```json
[
  {
    "id": "string",
    "title": "string",
    "description": "string",
    "servings": 2,
    "instructions": "string",
    "is_vegetarian": true,
    "ingredients": [
      {
        "name": "string",
        "quantity": 2,
        "unit": "string"
      }
    ]
  }
]
```

---

### `PATCH /recipes/{id}`

Updates an existing recipe.

**Request Body:**
```json
{
  "title": "string",
  "description": "string",
  "servings": 2,
  "instructions": "string",
  "is_vegetarian": true
}
```

**Response Body:**
```json
{
  "id": "string",
  "title": "string",
  "description": "string",
  "servings": 2,
  "instructions": "string",
  "is_vegetarian": true,
  "ingredients": [
    {
      "name": "string",
      "quantity": 2,
      "unit": "string"
    }
  ]
}
```

---

### `DELETE /recipes/{id}`

Deletes a recipe by ID. Returns `204 No Content`.