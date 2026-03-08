package com.demo.recipe.data;

import com.demo.recipe.data.entity.IngredientEntity;
import com.demo.recipe.data.entity.RecipeEntity;
import com.demo.recipe.data.entity.RecipeIngredientEntity;
import com.demo.recipe.data.entity.RecipeIngredientId;
import com.demo.recipe.domain.Ingredient;
import com.demo.recipe.domain.Recipe;
import com.demo.recipe.domain.SearchCriteria;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DefaultRecipeDataServiceTest {

    @Mock
    private JpaRecipeRepository recipeRepository;

    @Mock
    private JpaIngredientRepository ingredientRepository;

    @Mock
    private JpaRecipeIngredientRepository recipeIngredientRepository;

    @InjectMocks
    private DefaultRecipeDataService recipeDataService;

    private UUID recipeId;
    private UUID ingredientId;
    private RecipeEntity recipeEntity;
    private IngredientEntity ingredientEntity;
    private RecipeIngredientEntity recipeIngredientEntity;

    @BeforeEach
    void setUp() {
        recipeId = UUID.randomUUID();
        ingredientId = UUID.randomUUID();

        recipeEntity = new RecipeEntity();
        recipeEntity.setId(recipeId);
        recipeEntity.setTitle("Test Recipe");
        recipeEntity.setDescription("Test Description");
        recipeEntity.setServings(BigDecimal.valueOf(4));
        recipeEntity.setInstructions("Test Instructions");
        recipeEntity.setIsVegetarian(true);

        ingredientEntity = new IngredientEntity();
        ingredientEntity.setId(ingredientId);
        ingredientEntity.setName("Tomato");

        recipeIngredientEntity = new RecipeIngredientEntity();
        recipeIngredientEntity.setId(new RecipeIngredientId(recipeId, ingredientId));
        recipeIngredientEntity.setRecipe(recipeEntity);
        recipeIngredientEntity.setIngredient(ingredientEntity);
        recipeIngredientEntity.setQuantity(BigDecimal.valueOf(2));
        recipeIngredientEntity.setUnit("cups");
    }

    @Test
    void getAllRecipes_shouldReturnAllRecipesWithIngredients() {
        when(recipeRepository.findAll()).thenReturn(List.of(recipeEntity));
        when(recipeIngredientRepository.findByIdRecipeId(recipeId)).thenReturn(List.of(recipeIngredientEntity));

        List<Recipe> result = recipeDataService.getAllRecipes();

        assertEquals(1, result.size());
        assertEquals("Test Recipe", result.get(0).getTitle());
        assertEquals(1, result.get(0).getIngredients().size());
        assertEquals("Tomato", result.get(0).getIngredients().get(0).getName());
        verify(recipeRepository).findAll();
    }

    @Test
    void getRecipeById_shouldReturnRecipeWhenFound() {
        when(recipeRepository.findById(recipeId)).thenReturn(Optional.of(recipeEntity));
        when(recipeIngredientRepository.findByIdRecipeId(recipeId)).thenReturn(List.of(recipeIngredientEntity));

        Recipe result = recipeDataService.getRecipeById(recipeId);

        assertNotNull(result);
        assertEquals(recipeId, result.getId());
        assertEquals("Test Recipe", result.getTitle());
        verify(recipeRepository).findById(recipeId);
    }

    @Test
    void getRecipeById_shouldThrowExceptionWhenNotFound() {
        when(recipeRepository.findById(recipeId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> recipeDataService.getRecipeById(recipeId));
        verify(recipeRepository).findById(recipeId);
    }

    @Test
    void createRecipe_shouldCreateRecipeWithIngredients() {
        Ingredient ingredient = new Ingredient();
        ingredient.setName("Tomato");
        ingredient.setQuantity(BigDecimal.valueOf(2));
        ingredient.setUnit("cups");

        Recipe recipe = new Recipe();
        recipe.setTitle("New Recipe");
        recipe.setDescription("New Description");
        recipe.setServings(BigDecimal.valueOf(4));
        recipe.setInstructions("New Instructions");
        recipe.setIsVegetarian(true);
        recipe.setIngredients(List.of(ingredient));

        RecipeEntity savedEntity = new RecipeEntity();
        savedEntity.setId(recipeId);
        savedEntity.setTitle("New Recipe");
        savedEntity.setDescription("New Description");
        savedEntity.setServings(BigDecimal.valueOf(4));
        savedEntity.setInstructions("New Instructions");
        savedEntity.setIsVegetarian(true);

        when(recipeRepository.save(any(RecipeEntity.class))).thenReturn(savedEntity);
        when(ingredientRepository.findAll()).thenReturn(List.of());
        when(ingredientRepository.save(any(IngredientEntity.class))).thenReturn(ingredientEntity);
        when(recipeIngredientRepository.save(any(RecipeIngredientEntity.class))).thenReturn(recipeIngredientEntity);

        Recipe result = recipeDataService.createRecipe(recipe);

        assertNotNull(result);
        assertEquals("New Recipe", result.getTitle());
        assertEquals(1, result.getIngredients().size());
        verify(recipeRepository).save(any(RecipeEntity.class));
        verify(ingredientRepository).save(any(IngredientEntity.class));
        verify(recipeIngredientRepository).save(any(RecipeIngredientEntity.class));
    }

    @Test
    void createRecipe_shouldReuseExistingIngredient() {
        Ingredient ingredient = new Ingredient();
        ingredient.setName("Tomato");
        ingredient.setQuantity(BigDecimal.valueOf(2));
        ingredient.setUnit("cups");

        Recipe recipe = new Recipe();
        recipe.setTitle("New Recipe");
        recipe.setDescription("New Description");
        recipe.setServings(BigDecimal.valueOf(4));
        recipe.setInstructions("New Instructions");
        recipe.setIsVegetarian(true);
        recipe.setIngredients(List.of(ingredient));

        RecipeEntity savedEntity = new RecipeEntity();
        savedEntity.setId(recipeId);
        savedEntity.setTitle("New Recipe");

        when(recipeRepository.save(any(RecipeEntity.class))).thenReturn(savedEntity);
        when(ingredientRepository.findAll()).thenReturn(List.of(ingredientEntity));
        when(recipeIngredientRepository.save(any(RecipeIngredientEntity.class))).thenReturn(recipeIngredientEntity);

        recipeDataService.createRecipe(recipe);

        verify(ingredientRepository, never()).save(any(IngredientEntity.class));
    }

    @Test
    void updateRecipe_shouldUpdateRecipeFields() {
        Recipe updatedRecipe = new Recipe();
        updatedRecipe.setTitle("Updated Title");
        updatedRecipe.setDescription("Updated Description");

        when(recipeRepository.findById(recipeId)).thenReturn(Optional.of(recipeEntity));
        when(recipeRepository.save(any(RecipeEntity.class))).thenReturn(recipeEntity);
        when(recipeIngredientRepository.findByIdRecipeId(recipeId)).thenReturn(List.of());

        Recipe result = recipeDataService.updateRecipe(recipeId, updatedRecipe);

        assertNotNull(result);
        verify(recipeRepository).save(any(RecipeEntity.class));
    }

    @Test
    void updateRecipe_shouldThrowExceptionWhenNotFound() {
        Recipe updatedRecipe = new Recipe();
        updatedRecipe.setTitle("Updated Title");

        when(recipeRepository.findById(recipeId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> recipeDataService.updateRecipe(recipeId, updatedRecipe));
    }

    @Test
    void updateRecipe_shouldReplaceIngredientsWhenProvided() {
        Ingredient newIngredient = new Ingredient();
        newIngredient.setName("Onion");
        newIngredient.setQuantity(BigDecimal.valueOf(1));
        newIngredient.setUnit("piece");

        Recipe updatedRecipe = new Recipe();
        updatedRecipe.setIngredients(List.of(newIngredient));

        IngredientEntity onionEntity = new IngredientEntity();
        onionEntity.setId(UUID.randomUUID());
        onionEntity.setName("Onion");

        when(recipeRepository.findById(recipeId)).thenReturn(Optional.of(recipeEntity));
        when(recipeRepository.save(any(RecipeEntity.class))).thenReturn(recipeEntity);
        when(ingredientRepository.findAll()).thenReturn(List.of());
        when(ingredientRepository.save(any(IngredientEntity.class))).thenReturn(onionEntity);
        when(recipeIngredientRepository.save(any(RecipeIngredientEntity.class))).thenReturn(recipeIngredientEntity);
        when(recipeIngredientRepository.findByIdRecipeId(recipeId)).thenReturn(List.of());

        recipeDataService.updateRecipe(recipeId, updatedRecipe);

        verify(recipeIngredientRepository).deleteByIdRecipeId(recipeId);
        verify(recipeIngredientRepository).save(any(RecipeIngredientEntity.class));
    }

    @Test
    void deleteRecipe_shouldDeleteWhenExists() {
        when(recipeRepository.existsById(recipeId)).thenReturn(true);

        recipeDataService.deleteRecipe(recipeId);

        verify(recipeRepository).deleteById(recipeId);
    }

    @Test
    void deleteRecipe_shouldThrowExceptionWhenNotFound() {
        when(recipeRepository.existsById(recipeId)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> recipeDataService.deleteRecipe(recipeId));
        verify(recipeRepository, never()).deleteById(any());
    }

    @Test
    void searchRecipes_shouldFilterByVegetarian() {
        SearchCriteria criteria = new SearchCriteria();
        criteria.setVegetarian(true);

        RecipeEntity nonVegetarianRecipe = new RecipeEntity();
        nonVegetarianRecipe.setId(UUID.randomUUID());
        nonVegetarianRecipe.setTitle("Non-Vegetarian");
        nonVegetarianRecipe.setIsVegetarian(false);
        nonVegetarianRecipe.setInstructions("Some instructions");

        when(recipeRepository.findAll()).thenReturn(List.of(recipeEntity, nonVegetarianRecipe));
        when(recipeIngredientRepository.findByIdRecipeId(any())).thenReturn(List.of());

        List<Recipe> result = recipeDataService.searchRecipes(criteria);

        assertEquals(1, result.size());
        assertEquals("Test Recipe", result.get(0).getTitle());
    }

    @Test
    void searchRecipes_shouldFilterByServings() {
        SearchCriteria criteria = new SearchCriteria();
        criteria.setServings(BigDecimal.valueOf(4));

        when(recipeRepository.findAll()).thenReturn(List.of(recipeEntity));
        when(recipeIngredientRepository.findByIdRecipeId(any())).thenReturn(List.of());

        List<Recipe> result = recipeDataService.searchRecipes(criteria);

        assertEquals(1, result.size());
    }

    @Test
    void searchRecipes_shouldFilterByInstructionsContaining() {
        SearchCriteria criteria = new SearchCriteria();
        criteria.setInstructions("Test");

        when(recipeRepository.findAll()).thenReturn(List.of(recipeEntity));
        when(recipeIngredientRepository.findByIdRecipeId(any())).thenReturn(List.of());

        List<Recipe> result = recipeDataService.searchRecipes(criteria);

        assertEquals(1, result.size());
    }

    @Test
    void searchRecipes_shouldFilterByIncludeIngredients() {
        SearchCriteria criteria = new SearchCriteria();
        criteria.setIncludeIngredients(List.of("Tomato"));

        when(recipeRepository.findAll()).thenReturn(List.of(recipeEntity));
        when(recipeIngredientRepository.findByIdRecipeId(recipeId)).thenReturn(List.of(recipeIngredientEntity));

        List<Recipe> result = recipeDataService.searchRecipes(criteria);

        assertEquals(1, result.size());
    }

    @Test
    void searchRecipes_shouldFilterByExcludeIngredients() {
        SearchCriteria criteria = new SearchCriteria();
        criteria.setExcludeIngredients(List.of("Tomato"));

        when(recipeRepository.findAll()).thenReturn(List.of(recipeEntity));
        when(recipeIngredientRepository.findByIdRecipeId(recipeId)).thenReturn(List.of(recipeIngredientEntity));

        List<Recipe> result = recipeDataService.searchRecipes(criteria);

        assertEquals(0, result.size());
    }

    @Test
    void searchRecipes_shouldExcludeWhenIngredientInBothIncludeAndExclude() {
        SearchCriteria criteria = new SearchCriteria();
        criteria.setIncludeIngredients(List.of("Tomato"));
        criteria.setExcludeIngredients(List.of("Tomato"));

        when(recipeRepository.findAll()).thenReturn(List.of(recipeEntity));
        when(recipeIngredientRepository.findByIdRecipeId(recipeId)).thenReturn(List.of(recipeIngredientEntity));

        List<Recipe> result = recipeDataService.searchRecipes(criteria);

        assertEquals(0, result.size());
    }
}