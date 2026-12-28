package net.inventive_mods.client.util.mouse.mixins;

import net.inventive_mods.client.util.mouse.MouseLocation;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class MixinMouseHandler {

    @Shadow
    @Nullable
    protected abstract SlotWidget getHoveredSlot();

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void mouseOverSlot(CallbackInfo ci) {
        SlotWidget hoveredSlot = this.getHoveredSlot();
        MouseLocation.setHoveredSlot(hoveredSlot == null ? null : hoveredSlot.slot());
    }
}
