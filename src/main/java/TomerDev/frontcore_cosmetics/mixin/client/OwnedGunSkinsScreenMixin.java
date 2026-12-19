package TomerDev.frontcore_cosmetics.mixin.client;

import TomerDev.frontcore_cosmetics.cosmetic.CustomGunSkinDisplayNames;
import com.llamalad7.mixinextras.sugar.Local;
import dev.tomerdev.mercfrontcore.client.screen.OwnedGunSkinsScreen;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(OwnedGunSkinsScreen.class)
public abstract class OwnedGunSkinsScreenMixin {
    @ModifyArg(
        method = "init",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;",
            ordinal = 6
        ),
        remap = false
    )
    private String frontcorecosmetics$useDisplayNameInOverview(String value, @Local ResourceLocation gunId) {
        return CustomGunSkinDisplayNames.get(gunId, value);
    }
}
