# Recipe Demo App
## Setup Instructions


## Design Choices
### Database Schema
- recipes
  - id | UUID | PRIMARY KEY
  - title | VARCHAR(50)
  - description | VARCHAR (255)
  - servings | NUMERIC
  - instructions | TEXT
  - is_vegetarian | BOOLEAN

- recipe_ingredients
  - recipe_id | UUID | COMPOSITE PRIMARY KEY
  - ingredient_id | UUID | COMPOSITE PRIMARY KEY
  - quantity | NUMERIC
  - unit | VARCHAR(20)

- ingredients
  - id | UUID | PRIMARY KEY
  - name | VARCHAR(50)

Concessions made:
- `is_vegetarian` could be tags in the future for more general categorization
- No liquibase implementation, can be used for migration files ensuring DB integrity and consistency in production
- Instructions filter is a straightforward string-matcher, could implement more complex matching methods in the future
- Skipped creating a middle service layer, went straight for controller (web layer) -> data service  

Assumptions:
- if an ingredient is in both include and exclude filters, it will be excluded

### API Design
- GET /recipes
- GET /recipes/{id}
- POST /recipes
  - Request body
    - ```json
      {
        "title": "string",
        "description": "string",
        "servings": 2,
        "instructions": "string",
        "is_vegetarian": true,
        "ingredients": [{
          "name": "string",
          "quantity": 2,
          "unit": "string"
        }]
      }
        ```
  - Response body
    - ```json
      {
        "id": "string",
        "title": "string",
        "description": "string",
        "servings": 2,
        "instructions": "string",
        "is_vegetarian": true,
        "ingredients": [{
          "name": "string",
          "quantity": 2,
          "unit": "string"
        }]
      }
        ```
- POST /recipes/search
  - Request body
    - ```json
      {
        "is_vegetarian": true,
        "include_ingredients": ["string"],
        "exclude_ingredients": ["string"],
        "servings": 2,
        "instructions": "string"
      }
        ```
  - Response body
    - ```json
      [{
        "id": "string",
        "title": "string",
        "description": "string",
        "servings": 2,
        "instructions": "string",
        "is_vegetarian": true,
        "ingredients": [{
          "name": "string",
          "quantity": 2,
          "unit": "string"
        }]
      }]
        ```
- PATCH /recipes/{id}
  - Request body 
    - ```json
      {
        "title": "string",
        "description": "string",
        "servings": 2,
        "instructions": "string",
        "is_vegetarian": true
      }
      ```
  - Response body
    - ```json
      {
        "id": "string",
        "title": "string",
        "description": "string",
        "servings": 2,
        "instructions": "string",
        "is_vegetarian": true,
        "ingredients": [{
          "name": "string",
          "quantity": 2,
          "unit": "string"
        }]
      }
      ```
- DELETE /recipes/{id}