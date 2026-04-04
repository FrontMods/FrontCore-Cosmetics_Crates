package TomerDev.frontcore_cosmetics.mixin.client;

import TomerDev.frontcore_cosmetics.client.screen.FrontCoreAddonScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftScreenScaleMixin {
    @Inject(method = "setScreen", at = @At("TAIL"), require = 0)
    private void frontcorecosmetics$reconcileAddonGuiScale(Screen screen, CallbackInfo ci) {
        Minecraft client = (Minecraft) (Object) this;
        client.execute(() -> FrontCoreAddonScreen.reconcileGuiScale(client));
    }
}
