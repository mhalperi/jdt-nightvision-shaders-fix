package io.github.fimlys.jdtnvfix.mixin;

import com.direwolf20.justdirethings.common.items.interfaces.Ability;
import com.direwolf20.justdirethings.common.items.interfaces.ToggleableTool;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Just Dire Things fakes helmet night vision by wrapping two calls inside the vanilla lightmap code.
 * Shader packs do not use the vanilla lightmap; Iris's {@code nightVision} uniform calls
 * {@link GameRenderer#getNightVisionScale} directly and lets mods inject at HEAD to supply a value.
 * Doing the same here makes the helmet's night vision visible to shaders.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererNightVisionMixin {
    @Inject(method = "getNightVisionScale", at = @At("HEAD"), cancellable = true)
    private static void jdtnvfix$nightVisionScale(LivingEntity entity, float partialTicks,
                                                   CallbackInfoReturnable<Float> cir) {
        ItemStack helmet = entity.getItemBySlot(EquipmentSlot.HEAD);
        if (helmet.getItem() instanceof ToggleableTool tool
                && tool.canUseAbilityAndDurability(helmet, Ability.NIGHTVISION)) {
            cir.setReturnValue(1.0f);
        }
    }
}
