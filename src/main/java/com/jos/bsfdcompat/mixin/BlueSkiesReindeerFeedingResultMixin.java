package com.jos.bsfdcompat.mixin;

import com.legacy.blue_skies.entities.passive.ReindeerEntity;
import com.legacy.blue_skies.entities.util.base.SkiesMountEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.entity.Entity;

/** Complements the reindeer mixin by preserving the animal interaction result. */
@Mixin(SkiesMountEntity.class)
public abstract class BlueSkiesReindeerFeedingResultMixin {
    @Unique
    private InteractionResult bsfdcompat$animalInteractionResult;

    @Redirect(
            method = "mobInteract",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/player/Player;startRiding(Lnet/minecraft/world/entity/Entity;)Z"),
            require = 1
    )
    private boolean bsfdcompat$preventBabyRiding(Player player, Entity mount) {
        if (mount instanceof ReindeerEntity reindeer && reindeer.isBaby()) {
            return false;
        }
        return player.startRiding(mount);
    }

    @Redirect(
            method = "mobInteract",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/InteractionResult;consumesAction()Z",
                    ordinal = 0),
            require = 1
    )
    private boolean bsfdcompat$captureAnimalResult(InteractionResult result,
                                                 Player player, InteractionHand hand) {
        bsfdcompat$animalInteractionResult = result;
        if ((Object) this instanceof ReindeerEntity reindeer
                && !result.consumesAction()
                && reindeer.isFood(player.getItemInHand(hand))) {
            bsfdcompat$animalInteractionResult = InteractionResult.sidedSuccess(
                    reindeer.level().isClientSide);
            return true;
        }
        return result.consumesAction();
    }

    @Inject(method = "mobInteract", at = @At("RETURN"), cancellable = true, require = 1)
    private void bsfdcompat$preserveAnimalResult(Player player, InteractionHand hand,
                                               CallbackInfoReturnable<InteractionResult> cir) {
        if ((Object) this instanceof ReindeerEntity
                && bsfdcompat$animalInteractionResult != null
                && bsfdcompat$animalInteractionResult.consumesAction()) {
            cir.setReturnValue(bsfdcompat$animalInteractionResult);
        }
    }
}
