package net.inventive_mods.client.features.locked_slots.mixins;


import net.inventive_mods.client.context.ContextManager;
import net.inventive_mods.client.context.Contexts;
import net.inventive_mods.client.features.locked_slots.LockedSlotsHandler;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class MixinLockedSlotsDrag {

    @Shadow
    @Nullable
    protected abstract SlotWidget getHoveredSlot();

    @Inject(method = "mouseDragged", at = @At("HEAD"))
    private void onMouseDragged(MouseButtonEvent event, double dx, double dy, CallbackInfoReturnable<Boolean> cir) {
        if (!ContextManager.isLockedSlots()) return;
        SlotWidget hoveredSlot = this.getHoveredSlot();
        if (hoveredSlot != null) LockedSlotsHandler.dragToggle(hoveredSlot.slot().index);
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"))
    private void onMouseReleased(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (ContextManager.isLockedSlots()) ContextManager.setContext(Contexts.INIT);
    }
}
