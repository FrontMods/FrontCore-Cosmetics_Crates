package TomerDev.frontcore_cosmetics.mixin.client;

import TomerDev.frontcore_cosmetics.cosmetic.CustomGunSkinDisplayNames;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.tomerdev.mercfrontcore.setup.CustomGunSkinIndex;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
public abstract class ItemStackHoverNameDisplayMixin {
    @ModifyReturnValue(method = "getHoverName", at = @At("RETURN"))
    private Component frontcorecosmetics$useDisplayNameInHoverName(Component original) {
        ItemStack stack = (ItemStack) (Object) this;
        if (original == null || stack.isEmpty()) {
            return original;
        }
        Optional<String> appliedSkin = CustomGunSkinIndex.getAppliedCustomSkinName(stack);
        if (appliedSkin.isEmpty()) {
            return original;
        }
        String skinId = appliedSkin.get();
        String displayName = CustomGunSkinDisplayNames.get(stack.getItem(), skinId);
        if (displayName.equals(skinId)) {
            return original;
        }
        return CustomGunSkinDisplayNames.replaceLiteral(
            original,
            " | " + skinId,
            " | " + displayName
        );
    }
}
