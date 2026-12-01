package com.jos.bsfdcompat.mixin;

import com.legacy.blue_skies.entities.passive.ReindeerEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Preserves the first parent interaction instead of running it a second time. */
@Mixin(ReindeerEntity.class)
public abstract class BlueSkiesReindeerInteractionMixin {
    @Unique
    private InteractionResult bsfdcompat$firstInteractionResult;

    @Redirect(
            method = "mobInteract",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/InteractionResult;consumesAction()Z",
                    ordinal = 0),
            require = 1
    )
    private boolean bsfdcompat$captureFirstResult(InteractionResult result) {
        bsfdcompat$firstInteractionResult = result;
        return result.consumesAction();
    }

    @Inject(
            method = "mobInteract",
            at = @At(value = "INVOKE",
                    target = "Lcom/legacy/blue_skies/entities/util/base/SkiesMountEntity;mobInteract(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
                    ordinal = 1),
            cancellable = true,
            require = 1
    )
    private void bsfdcompat$returnFirstResult(Player player, InteractionHand hand,
                                            CallbackInfoReturnable<InteractionResult> cir) {
        cir.setReturnValue(bsfdcompat$firstInteractionResult);
    }
}
