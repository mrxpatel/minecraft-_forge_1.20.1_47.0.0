
package com.modguardian.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {
    public static final String CATEGORY = "key.categories.modguardian";
    
    public static final KeyMapping OPEN_ITEM_BROWSER = new KeyMapping(
        "key.modguardian.open_item_browser",
        KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_I,
        CATEGORY
    );
}
