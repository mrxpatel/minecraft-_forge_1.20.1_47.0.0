
package com.modguardian.client;

import com.modguardian.gui.ItemBrowserScreen;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ClientKeyHandler {
    
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            Minecraft mc = Minecraft.getInstance();
            
            while (KeyBindings.OPEN_ITEM_BROWSER.consumeClick()) {
                if (mc.screen == null) {
                    mc.setScreen(new ItemBrowserScreen());
                }
            }
        }
    }
}
