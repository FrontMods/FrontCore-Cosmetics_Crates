package TomerDev.frontcore_cosmetics.mixin.client;

import TomerDev.frontcore_cosmetics.cosmetic.CustomGunSkinDisplayNames;
import dev.tomerdev.mercfrontcore.client.screen.OwnedGunSkinSelectScreen;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(OwnedGunSkinSelectScreen.class)
public abstract class OwnedGunSkinSelectScreenMixin {
    @Shadow
    @Final
    private ResourceLocation gunId;

    @ModifyArg(
        method = "init",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"),
        remap = false
    )
    private String frontcorecosmetics$useDisplayNameInList(String value) {
        return CustomGunSkinDisplayNames.get(gunId, value);
    }

    @ModifyArg(
        method = "mouseClicked(DDI)Z",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"),
        remap = false
    )
    private String frontcorecosmetics$useDisplayNameInInspectTitle(String value) {
        return CustomGunSkinDisplayNames.get(gunId, value);
    }
}
