package com.serilum.configurabledespawntimer.mixin;

import com.serilum.configurabledespawntimer.config.ConfigHandler;
import com.serilum.configurabledespawntimer.util.Reference;
import com.serilum.configurabledespawntimer.util.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ItemEntity.class, priority = 1001)
public abstract class ItemEntityMixin {
	@Shadow private static @Final int LIFETIME;
	@Shadow private static @Final int INFINITE_LIFETIME;
	@Shadow private int age;

	@Inject(method = "tick()V", at = @At(value = "HEAD"))
	public void tickStart(CallbackInfo ci) {
		ItemEntity itemEntity = (ItemEntity)(Object)this;
		if (itemEntity.level().isClientSide()) {
			return;
		}

		if (shouldSetAge(itemEntity)) {
			this.age = getAgeToSet(itemEntity);
		}
	}

	@Inject(method = "tick()V", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/entity/item/ItemEntity;updateInWaterStateAndDoFluidPushing()Z"))
	public void tick(CallbackInfo ci) {
		if (this.age == INFINITE_LIFETIME) {
			if (!((ItemEntity)(Object)this).getTags().contains(Reference.MOD_ID + ".infinite_lifetime")) {
				++this.age;
			}
		}
	}

	@Inject(method = "addAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V", at = @At(value = "TAIL"))
	public void addAdditionalSaveData(CompoundTag compoundTag, CallbackInfo ci) {
		compoundTag.putInt("ActualAge", this.age);
	}

	@Inject(method = "readAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V", at = @At(value = "TAIL"))
	public void readAdditionalSaveData(CompoundTag compoundTag, CallbackInfo ci) {
		if (compoundTag.contains("ActualAge")) {
			this.age = compoundTag.getInt("ActualAge");
		}
	}

	@Unique
	private static boolean shouldSetAge(ItemEntity itemEntity) {
		if (itemEntity.getAge() == 5999 && itemEntity.hasPickUpDelay()) {
			return false;
		}

		if (itemEntity.getTags().contains(Reference.MOD_ID + ".set")) {
			return false;
		}
		itemEntity.addTag(Reference.MOD_ID + ".set");

		if (itemEntity.getAge() == INFINITE_LIFETIME) {
			itemEntity.addTag(Reference.MOD_ID + ".infinite_lifetime");
			return false;
		}

		return true;
	}

	@Unique
	private static int getAgeToSet(ItemEntity itemEntity) {
		if (ConfigHandler.preventDespawnForPlayerItems) {
			if (itemEntity.getTags().contains(Reference.MOD_ID + ".player_drop")) {
				itemEntity.addTag(Reference.MOD_ID + ".infinite_lifetime");
				return INFINITE_LIFETIME;
			}
		}

		Item item = itemEntity.getItem().getItem();
		if (Util.itemSpecificDespawnTime.containsKey(item)) {
			int despawnTime = Util.itemSpecificDespawnTime.get(item);
			if (despawnTime == 0) {
				itemEntity.addTag(Reference.MOD_ID + ".infinite_lifetime");
				return INFINITE_LIFETIME;
			}
			return (despawnTime * -1) + LIFETIME;
		}

		return (ConfigHandler.globalItemDespawnTimeInTicks * -1) + LIFETIME;
	}
}
