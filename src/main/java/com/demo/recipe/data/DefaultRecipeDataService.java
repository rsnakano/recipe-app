package com.demo.recipe.data;

import com.demo.recipe.data.entity.IngredientEntity;
import com.demo.recipe.data.entity.RecipeEntity;
import com.demo.recipe.data.entity.RecipeIngredientEntity;
import com.demo.recipe.data.entity.RecipeIngredientId;
import com.demo.recipe.domain.Ingredient;
import com.demo.recipe.domain.Recipe;
import com.demo.recipe.domain.SearchCriteria;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("defaultRecipeDataService")
@Transactional
public class DefaultRecipeDataService implements RecipeDataService {

    private final JpaRecipeRepository recipeRepository;
    private final JpaIngredientRepository ingredientRepository;
    private final JpaRecipeIngredientRepository recipeIngredientRepository;

    public DefaultRecipeDataService(JpaRecipeRepository recipeRepository,
                                    JpaIngredientRepository ingredientRepository,
                                    JpaRecipeIngredientRepository recipeIngredientRepository) {
        this.recipeRepository = recipeRepository;
        this.ingredientRepository = ingredientRepository;
        this.recipeIngredientRepository = recipeIngredientRepository;
    }

    @Override
    public List<Recipe> getAllRecipes() {
        return recipeRepository.findAll().stream()
                .map(this::toRecipeWithIngredients)
                .collect(Collectors.toList());
    }

    @Override
    public Recipe getRecipeById(UUID id) {
        RecipeEntity entity = recipeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Recipe not found with id: " + id));
        return toRecipeWithIngredients(entity);
    }

    @Override
    public Recipe createRecipe(Recipe recipe) {
        RecipeEntity recipeEntity = toRecipeEntity(recipe);
        RecipeEntity savedRecipe = recipeRepository.save(recipeEntity);

        List<Ingredient> savedIngredients = new ArrayList<>();
        if (recipe.getIngredients() != null) {
            for (Ingredient ingredient : recipe.getIngredients()) {
                IngredientEntity savedIngredient = findOrCreateIngredient(ingredient.getName());
                RecipeIngredientEntity recipeIngredient = toRecipeIngredientEntity(ingredient, savedRecipe, savedIngredient);
                recipeIngredientRepository.save(recipeIngredient);
                savedIngredients.add(ingredient);
            }
        }

        Recipe completeRecipe = toRecipe(savedRecipe);
        completeRecipe.setIngredients(savedIngredients);
        return completeRecipe;
    }

    @Override
    public List<Recipe> searchRecipes(SearchCriteria criteria) {
        List<RecipeEntity> allRecipes = recipeRepository.findAll();

        return allRecipes.stream()
                .filter(recipe -> matchesCriteria(recipe, criteria))
                .map(this::toRecipeWithIngredients)
                .collect(Collectors.toList());
    }

    @Override
    public Recipe updateRecipe(UUID id, Recipe updatedRecipe) {
        RecipeEntity recipeEntity = recipeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Recipe not found with id: " + id));

        if (updatedRecipe.getTitle() != null) {
            recipeEntity.setTitle(updatedRecipe.getTitle());
        }
        if (updatedRecipe.getDescription() != null) {
            recipeEntity.setDescription(updatedRecipe.getDescription());
        }
        if (updatedRecipe.getServings() != null) {
            recipeEntity.setServings(updatedRecipe.getServings());
        }
        if (updatedRecipe.getInstructions() != null) {
            recipeEntity.setInstructions(updatedRecipe.getInstructions());
        }
        if (updatedRecipe.getIsVegetarian() != null) {
            recipeEntity.setIsVegetarian(updatedRecipe.getIsVegetarian());
        }

        RecipeEntity savedRecipe = recipeRepository.save(recipeEntity);

        if (updatedRecipe.getIngredients() != null) {
            recipeIngredientRepository.deleteByIdRecipeId(id);

            for (Ingredient ingredient : updatedRecipe.getIngredients()) {
                IngredientEntity ingredientEntity = findOrCreateIngredient(ingredient.getName());

                RecipeIngredientEntity recipeIngredient = toRecipeIngredientEntity(ingredient, savedRecipe, ingredientEntity);
                recipeIngredientRepository.save(recipeIngredient);
            }
        }

        return toRecipeWithIngredients(savedRecipe);
    }

    @Override
    public void deleteRecipe(UUID id) {
        if (!recipeRepository.existsById(id)) {
            throw new EntityNotFoundException("Recipe not found with id: " + id);
        }
        recipeRepository.deleteById(id);
    }

    private IngredientEntity findOrCreateIngredient(String name) {
        return ingredientRepository.findAll().stream()
                .filter(ingredient -> ingredient.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseGet(() -> {
                    IngredientEntity newIngredient = toIngredientEntity(name);
                    return ingredientRepository.save(newIngredient);
                });
    }

    private boolean matchesCriteria(RecipeEntity recipe, SearchCriteria criteria) {
        if (criteria.isVegetarian() != Boolean.TRUE.equals(recipe.getIsVegetarian())) {
            return false;
        }

        if (criteria.getServings() != null && !criteria.getServings().equals(recipe.getServings())) {
            return false;
        }

        if (criteria.getInstructions() != null && !recipe.getInstructions().toLowerCase()
                .contains(criteria.getInstructions().toLowerCase())) {
            return false;
        }

        List<RecipeIngredientEntity> recipeIngredients = recipeIngredientRepository.findByIdRecipeId(recipe.getId());
        List<String> ingredientNames = recipeIngredients.stream()
                .map(recipeIngredient -> recipeIngredient.getIngredient().getName().toLowerCase())
                .collect(Collectors.toList());

        if (criteria.getIncludeIngredients() != null && !criteria.getIncludeIngredients().isEmpty()) {
            for (String include : criteria.getIncludeIngredients()) {
                if (ingredientNames.stream().noneMatch(name -> name.equalsIgnoreCase(include))) {
                    return false;
                }
            }
        }

        if (criteria.getExcludeIngredients() != null && !criteria.getExcludeIngredients().isEmpty()) {
            for (String exclude : criteria.getExcludeIngredients()) {
                if (ingredientNames.stream().anyMatch(name -> name.equalsIgnoreCase(exclude))) {
                    return false;
                }
            }
        }

        return true;
    }

    private static RecipeEntity toRecipeEntity(Recipe recipe) {
        RecipeEntity recipeEntity = new RecipeEntity();
        recipeEntity.setTitle(recipe.getTitle());
        recipeEntity.setDescription(recipe.getDescription());
        recipeEntity.setServings(recipe.getServings());
        recipeEntity.setInstructions(recipe.getInstructions());
        recipeEntity.setIsVegetarian(recipe.getIsVegetarian());
        return recipeEntity;
    }

    private static RecipeIngredientEntity toRecipeIngredientEntity(Ingredient ingredient, RecipeEntity savedRecipe, IngredientEntity savedIngredient) {
        RecipeIngredientEntity recipeIngredient = new RecipeIngredientEntity();
        recipeIngredient.setId(new RecipeIngredientId(savedRecipe.getId(), savedIngredient.getId()));
        recipeIngredient.setRecipe(savedRecipe);
        recipeIngredient.setIngredient(savedIngredient);
        recipeIngredient.setQuantity(ingredient.getQuantity());
        recipeIngredient.setUnit(ingredient.getUnit());
        return recipeIngredient;
    }

    private static IngredientEntity toIngredientEntity(String name) {
        IngredientEntity newIngredient = new IngredientEntity();
        newIngredient.setName(name);
        return newIngredient;
    }

    private Recipe toRecipeWithIngredients(RecipeEntity entity) {
        Recipe recipe = toRecipe(entity);

        List<RecipeIngredientEntity> recipeIngredients = recipeIngredientRepository.findByIdRecipeId(entity.getId());
        List<Ingredient> ingredients = recipeIngredients.stream()
                .map(recipeIngredient -> {
                    Ingredient ingredient = new Ingredient();
                    ingredient.setName(recipeIngredient.getIngredient().getName());
                    ingredient.setQuantity(recipeIngredient.getQuantity());
                    ingredient.setUnit(recipeIngredient.getUnit());
                    return ingredient;
                })
                .collect(Collectors.toList());

        recipe.setIngredients(ingredients);
        return recipe;
    }

    private Recipe toRecipe(RecipeEntity entity) {
        Recipe recipe = new Recipe();
        recipe.setId(entity.getId());
        recipe.setTitle(entity.getTitle());
        recipe.setDescription(entity.getDescription());
        recipe.setServings(entity.getServings());
        recipe.setInstructions(entity.getInstructions());
        recipe.setIsVegetarian(entity.getIsVegetarian());
        return recipe;
    }
}
