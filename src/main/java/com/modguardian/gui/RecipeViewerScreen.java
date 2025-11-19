
package com.modguardian.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.core.NonNullList;

import java.util.ArrayList;
import java.util.List;

public class RecipeViewerScreen extends Screen {
    private final ItemStack targetItem;
    private final Screen previousScreen;
    private List<Recipe<?>> recipes;
    private int currentRecipeIndex = 0;
    
    public RecipeViewerScreen(ItemStack targetItem, Screen previousScreen) {
        super(Component.literal("Recipe: " + targetItem.getHoverName().getString()));
        this.targetItem = targetItem;
        this.previousScreen = previousScreen;
        this.recipes = new ArrayList<>();
        loadRecipes();
    }
    
    private void loadRecipes() {
        if (minecraft == null || minecraft.level == null) {
            return;
        }
        
        // Find all recipes that produce this item
        minecraft.level.getRecipeManager().getRecipes().forEach(recipe -> {
            if (ItemStack.isSameItem(recipe.getResultItem(minecraft.level.registryAccess()), targetItem)) {
                recipes.add(recipe);
            }
        });
    }
    
    @Override
    protected void init() {
        super.init();
        
        // Back button
        this.addRenderableWidget(Button.builder(Component.literal("Back"), 
            button -> this.minecraft.setScreen(previousScreen))
            .bounds(this.width / 2 - 100, this.height - 30, 200, 20)
            .build());
        
        // Previous recipe button
        if (recipes.size() > 1) {
            this.addRenderableWidget(Button.builder(Component.literal("<"), 
                button -> {
                    currentRecipeIndex = (currentRecipeIndex - 1 + recipes.size()) % recipes.size();
                })
                .bounds(this.width / 2 - 150, this.height / 2 - 10, 40, 20)
                .build());
            
            // Next recipe button
            this.addRenderableWidget(Button.builder(Component.literal(">"), 
                button -> {
                    currentRecipeIndex = (currentRecipeIndex + 1) % recipes.size();
                })
                .bounds(this.width / 2 + 110, this.height / 2 - 10, 40, 20)
                .build());
        }
    }
    
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        
        // Render title
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
        
        if (recipes.isEmpty()) {
            guiGraphics.drawCenteredString(this.font, "No recipes found", 
                this.width / 2, this.height / 2, 0xFF0000);
        } else {
            renderCurrentRecipe(guiGraphics, mouseX, mouseY);
            
            // Render recipe counter
            String counter = String.format("Recipe %d / %d", currentRecipeIndex + 1, recipes.size());
            guiGraphics.drawCenteredString(this.font, counter, this.width / 2, 40, 0xFFFFFF);
        }
        
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }
    
    private void renderCurrentRecipe(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (currentRecipeIndex >= recipes.size()) {
            return;
        }
        
        Recipe<?> recipe = recipes.get(currentRecipeIndex);
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        
        // Render recipe type
        guiGraphics.drawString(this.font, "Type: " + recipe.getType().toString(), 
            centerX - 100, 60, 0xFFFFFF);
        
        // Render ingredients
        NonNullList<Ingredient> ingredients = recipe.getIngredients();
        
        if (recipe instanceof ShapedRecipe shapedRecipe) {
            // Render shaped recipe in grid
            int width = shapedRecipe.getWidth();
            int height = shapedRecipe.getHeight();
            
            int startX = centerX - (width * 18) / 2;
            int startY = centerY - 40;
            
            for (int i = 0; i < ingredients.size(); i++) {
                Ingredient ingredient = ingredients.get(i);
                ItemStack[] items = ingredient.getItems();
                
                if (items.length > 0) {
                    int row = i / width;
                    int col = i % width;
                    
                    int x = startX + col * 18;
                    int y = startY + row * 18;
                    
                    // Cycle through possible items
                    int index = (int) ((System.currentTimeMillis() / 1000) % items.length);
                    guiGraphics.renderItem(items[index], x, y);
                    
                    // Render hover tooltip
                    if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
                        guiGraphics.renderTooltip(this.font, items[index], mouseX, mouseY);
                    }
                }
            }
            
            // Render arrow
            guiGraphics.drawString(this.font, "=>", centerX + (width * 18) / 2 + 5, centerY - 25, 0xFFFFFF);
            
            // Render result
            guiGraphics.renderItem(recipe.getResultItem(minecraft.level.registryAccess()), 
                centerX + (width * 18) / 2 + 30, centerY - 30);
            
        } else {
            // Render shapeless recipe in a row
            int startX = centerX - (Math.min(ingredients.size(), 9) * 18) / 2;
            int startY = centerY - 20;
            
            for (int i = 0; i < ingredients.size(); i++) {
                Ingredient ingredient = ingredients.get(i);
                ItemStack[] items = ingredient.getItems();
                
                if (items.length > 0) {
                    int x = startX + (i % 9) * 18;
                    int y = startY + (i / 9) * 18;
                    
                    // Cycle through possible items
                    int index = (int) ((System.currentTimeMillis() / 1000) % items.length);
                    guiGraphics.renderItem(items[index], x, y);
                    
                    // Render hover tooltip
                    if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
                        guiGraphics.renderTooltip(this.font, items[index], mouseX, mouseY);
                    }
                }
            }
            
            // Render arrow
            guiGraphics.drawString(this.font, "=>", 
                startX + Math.min(ingredients.size(), 9) * 18 + 5, centerY - 15, 0xFFFFFF);
            
            // Render result
            guiGraphics.renderItem(recipe.getResultItem(minecraft.level.registryAccess()), 
                startX + Math.min(ingredients.size(), 9) * 18 + 30, centerY - 20);
        }
    }
    
    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
