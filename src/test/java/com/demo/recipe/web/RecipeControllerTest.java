package com.demo.recipe.web;

import com.demo.recipe.data.RecipeDataService;
import com.demo.recipe.domain.Ingredient;
import com.demo.recipe.domain.Recipe;
import com.demo.recipe.domain.SearchCriteria;
import com.demo.recipe.web.dto.CreateRecipeRequest;
import com.demo.recipe.web.dto.SearchRecipeRequest;
import com.demo.recipe.web.dto.UpdateRecipeRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RecipeController.class)
class RecipeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean(name = "defaultRecipeDataService")
    private RecipeDataService recipeDataService;

    private UUID recipeId;
    private Recipe recipe;
    private Ingredient ingredient;

    @BeforeEach
    void setUp() {
        recipeId = UUID.randomUUID();

        ingredient = new Ingredient();
        ingredient.setName("Tomato");
        ingredient.setQuantity(BigDecimal.valueOf(2));
        ingredient.setUnit("cups");

        recipe = new Recipe();
        recipe.setId(recipeId);
        recipe.setTitle("Test Recipe");
        recipe.setDescription("Test Description");
        recipe.setServings(BigDecimal.valueOf(4));
        recipe.setInstructions("Test Instructions");
        recipe.setIsVegetarian(true);
        recipe.setIngredients(List.of(ingredient));
    }

    @Test
    void getAllRecipes_shouldReturnListOfRecipes() throws Exception {
        when(recipeDataService.getAllRecipes()).thenReturn(List.of(recipe));

        mockMvc.perform(get("/recipes")
                        .header("trace-id", "test-trace-id"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(recipeId.toString()))
                .andExpect(jsonPath("$[0].title").value("Test Recipe"))
                .andExpect(jsonPath("$[0].ingredients[0].name").value("Tomato"));

        verify(recipeDataService).getAllRecipes();
    }

    @Test
    void getRecipeById_shouldReturnRecipe() throws Exception {
        when(recipeDataService.getRecipeById(recipeId)).thenReturn(recipe);

        mockMvc.perform(get("/recipes/{id}", recipeId)
                        .header("trace-id", "test-trace-id"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(recipeId.toString()))
                .andExpect(jsonPath("$.title").value("Test Recipe"))
                .andExpect(jsonPath("$.description").value("Test Description"))
                .andExpect(jsonPath("$.servings").value(4))
                .andExpect(jsonPath("$.instructions").value("Test Instructions"))
                .andExpect(jsonPath("$.isVegetarian").value(true));

        verify(recipeDataService).getRecipeById(recipeId);
    }

    @Test
    void createRecipe_shouldCreateAndReturnRecipe() throws Exception {
        CreateRecipeRequest request = new CreateRecipeRequest();
        request.setTitle("New Recipe");
        request.setDescription("New Description");
        request.setServings(BigDecimal.valueOf(4));
        request.setInstructions("New Instructions");
        request.setIsVegetarian(true);
        request.setIngredients(List.of(ingredient));

        when(recipeDataService.createRecipe(any(Recipe.class))).thenReturn(recipe);

        mockMvc.perform(post("/recipes")
                        .header("trace-id", "test-trace-id")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(recipeId.toString()))
                .andExpect(jsonPath("$.title").value("Test Recipe"));

        verify(recipeDataService).createRecipe(any(Recipe.class));
    }

    @Test
    void searchRecipes_shouldReturnMatchingRecipes() throws Exception {
        SearchRecipeRequest request = new SearchRecipeRequest();
        request.setVegetarian(true);
        request.setServings(BigDecimal.valueOf(4));

        when(recipeDataService.searchRecipes(any(SearchCriteria.class))).thenReturn(List.of(recipe));

        mockMvc.perform(post("/recipes/search")
                        .header("trace-id", "test-trace-id")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(recipeId.toString()))
                .andExpect(jsonPath("$[0].isVegetarian").value(true));

        verify(recipeDataService).searchRecipes(any(SearchCriteria.class));
    }

    @Test
    void updateRecipe_shouldUpdateAndReturnRecipe() throws Exception {
        UpdateRecipeRequest request = new UpdateRecipeRequest();
        request.setTitle("Updated Title");
        request.setDescription("Updated Description");

        Recipe updatedRecipe = new Recipe();
        updatedRecipe.setId(recipeId);
        updatedRecipe.setTitle("Updated Title");
        updatedRecipe.setDescription("Updated Description");
        updatedRecipe.setServings(BigDecimal.valueOf(4));
        updatedRecipe.setInstructions("Test Instructions");
        updatedRecipe.setIsVegetarian(true);
        updatedRecipe.setIngredients(List.of(ingredient));

        when(recipeDataService.updateRecipe(eq(recipeId), any(Recipe.class))).thenReturn(updatedRecipe);

        mockMvc.perform(patch("/recipes/{id}", recipeId)
                        .header("trace-id", "test-trace-id")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(recipeId.toString()))
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.description").value("Updated Description"));

        verify(recipeDataService).updateRecipe(eq(recipeId), any(Recipe.class));
    }

    @Test
    void deleteRecipe_shouldReturnNoContent() throws Exception {
        doNothing().when(recipeDataService).deleteRecipe(recipeId);

        mockMvc.perform(delete("/recipes/{id}", recipeId)
                        .header("trace-id", "test-trace-id"))
                .andExpect(status().isNoContent());

        verify(recipeDataService).deleteRecipe(recipeId);
    }

    @Test
    void getAllRecipes_shouldReturnEmptyListWhenNoRecipes() throws Exception {
        when(recipeDataService.getAllRecipes()).thenReturn(List.of());

        mockMvc.perform(get("/recipes")
                        .header("trace-id", "test-trace-id"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void searchRecipes_shouldReturnEmptyListWhenNoMatches() throws Exception {
        SearchRecipeRequest request = new SearchRecipeRequest();
        request.setVegetarian(true);

        when(recipeDataService.searchRecipes(any(SearchCriteria.class))).thenReturn(List.of());

        mockMvc.perform(post("/recipes/search")
                        .header("trace-id", "test-trace-id")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }
}