package com.serilum.configurabledespawntimer.mixin;

import com.serilum.configurabledespawntimer.util.Reference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(value = LivingEntity.class, priority = 1001)
public abstract class LivingEntityMixin {
	@Inject(method = "createItemStackToDrop(Lnet/minecraft/world/item/ItemStack;ZZ)Lnet/minecraft/world/entity/item/ItemEntity;", at = @At(value = "RETURN"))
	public void createItemStackToDrop(ItemStack itemStack, boolean randomly, boolean thrownFromHand, CallbackInfoReturnable<ItemEntity> cir) {
		if (!((Object)this instanceof Player)) {
			return;
		}

		ItemEntity itemEntity = cir.getReturnValue();
		if (itemEntity != null) {
			itemEntity.addTag(Reference.MOD_ID + ".player_drop");
		}
	}
}
