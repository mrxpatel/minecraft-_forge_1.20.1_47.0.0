
package com.modguardian.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ItemBrowserScreen extends Screen {
    private static final int ITEMS_PER_ROW = 9;
    private static final int ITEMS_PER_PAGE = 54;
    private static final int ITEM_SIZE = 18;
    
    private List<ItemStack> allItems;
    private List<ItemStack> filteredItems;
    private EditBox searchBox;
    private int currentPage = 0;
    private int scrollOffset = 0;
    private ItemStack hoveredItem = null;
    private ItemStack draggedItem = null;
    
    public ItemBrowserScreen() {
        super(Component.literal("Item Browser"));
        loadAllItems();
        this.filteredItems = new ArrayList<>(allItems);
    }
    
    private void loadAllItems() {
        allItems = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item != Items.AIR) {
                allItems.add(new ItemStack(item));
            }
        }
    }
    
    @Override
    protected void init() {
        super.init();
        
        // Search box
        this.searchBox = new EditBox(this.font, this.width / 2 - 100, 20, 200, 20, 
            Component.literal("Search items..."));
        this.searchBox.setResponder(this::onSearchChanged);
        this.addWidget(this.searchBox);
    }
    
    private void onSearchChanged(String search) {
        if (search.isEmpty()) {
            filteredItems = new ArrayList<>(allItems);
        } else {
            String lowerSearch = search.toLowerCase();
            filteredItems = allItems.stream()
                .filter(stack -> stack.getHoverName().getString().toLowerCase().contains(lowerSearch))
                .collect(Collectors.toList());
        }
        currentPage = 0;
        scrollOffset = 0;
    }
    
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        
        // Render title
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 5, 0xFFFFFF);
        
        // Render search box
        this.searchBox.render(guiGraphics, mouseX, mouseY, partialTick);
        
        // Render items grid
        int startX = this.width / 2 - (ITEMS_PER_ROW * ITEM_SIZE) / 2;
        int startY = 50;
        
        hoveredItem = null;
        
        int startIndex = currentPage * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, filteredItems.size());
        
        for (int i = startIndex; i < endIndex; i++) {
            ItemStack stack = filteredItems.get(i);
            int index = i - startIndex;
            int row = index / ITEMS_PER_ROW;
            int col = index % ITEMS_PER_ROW;
            
            int x = startX + col * ITEM_SIZE;
            int y = startY + row * ITEM_SIZE;
            
            // Check if mouse is over this item
            if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
                hoveredItem = stack;
                guiGraphics.fill(x, y, x + 16, y + 16, 0x80FFFFFF);
            }
            
            guiGraphics.renderItem(stack, x, y);
            guiGraphics.renderItemDecorations(this.font, stack, x, y);
        }
        
        // Render tooltip
        if (hoveredItem != null && draggedItem == null) {
            guiGraphics.renderTooltip(this.font, hoveredItem, mouseX, mouseY);
        }
        
        // Render dragged item
        if (draggedItem != null) {
            guiGraphics.renderItem(draggedItem, mouseX - 8, mouseY - 8);
        }
        
        // Render page info
        int totalPages = (int) Math.ceil(filteredItems.size() / (double) ITEMS_PER_PAGE);
        String pageInfo = String.format("Page %d / %d (%d items)", currentPage + 1, 
            Math.max(1, totalPages), filteredItems.size());
        guiGraphics.drawCenteredString(this.font, pageInfo, this.width / 2, this.height - 20, 0xFFFFFF);
        
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.searchBox.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        
        // Check if clicking on an item
        int startX = this.width / 2 - (ITEMS_PER_ROW * ITEM_SIZE) / 2;
        int startY = 50;
        
        int startIndex = currentPage * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, filteredItems.size());
        
        for (int i = startIndex; i < endIndex; i++) {
            ItemStack stack = filteredItems.get(i);
            int index = i - startIndex;
            int row = index / ITEMS_PER_ROW;
            int col = index % ITEMS_PER_ROW;
            
            int x = startX + col * ITEM_SIZE;
            int y = startY + row * ITEM_SIZE;
            
            if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) {
                if (button == 0) { // Left click - start drag
                    draggedItem = stack.copy();
                    return true;
                } else if (button == 1) { // Right click - show recipe
                    showRecipe(stack);
                    return true;
                }
            }
        }
        
        return super.mouseClicked(mouseX, mouseY, button);
    }
    
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (draggedItem != null && button == 0) {
            // Give item to player
            if (minecraft != null && minecraft.player != null) {
                ItemStack stackToGive = draggedItem.copy();
                stackToGive.setCount(64); // Give full stack
                minecraft.player.addItem(stackToGive);
            }
            draggedItem = null;
            return true;
        }
        
        return super.mouseReleased(mouseX, mouseY, button);
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int totalPages = (int) Math.ceil(filteredItems.size() / (double) ITEMS_PER_PAGE);
        
        if (delta > 0) {
            currentPage = Math.max(0, currentPage - 1);
        } else if (delta < 0) {
            currentPage = Math.min(totalPages - 1, currentPage + 1);
        }
        
        return true;
    }
    
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.searchBox.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }
        
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    
    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (this.searchBox.charTyped(codePoint, modifiers)) {
            return true;
        }
        
        return super.charTyped(codePoint, modifiers);
    }
    
    private void showRecipe(ItemStack stack) {
        // Open recipe viewer screen
        if (minecraft != null) {
            minecraft.setScreen(new RecipeViewerScreen(stack, this));
        }
    }
    
    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
