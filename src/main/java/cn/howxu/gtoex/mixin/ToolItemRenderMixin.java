package cn.howxu.gtoex.mixin;

import cn.howxu.gtoex.VajraWrench;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.client.renderer.item.ToolItemRenderer;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ToolItemRenderer.class, remap = false)
abstract class ToolItemRenderMixin {
    @Inject(method = "create", at = @At("HEAD"), cancellable = true)
    private static void gtoex$keepWrenchModel(Item item, GTToolType type, CallbackInfo ci) {
        if (item instanceof VajraWrench) ci.cancel();
    }
}
