package io.github.hajdragon.mjolnir;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The flying hammer. Its item is only a copy for rendering; the real one is in {@link InFlight}. */
public class ThrownMjolnir extends ThrowableItemProjectile {
	private static final EntityDataAccessor<Boolean> RETURNING = SynchedEntityData.defineId(ThrownMjolnir.class, EntityDataSerializers.BOOLEAN);
	private static final double RANGE = 32.0;
	// Water slows the hammer, so it might never cover the full range.
	private static final int MAX_OUTWARD_TICKS = 60;
	private static final double RETURN_SPEED = 2.0;

	private Vec3 origin = Vec3.ZERO;

	public ThrownMjolnir(EntityType<? extends ThrownMjolnir> type, Level level) {
		super(type, level);
	}

	public ThrownMjolnir(ServerLevel level, LivingEntity owner, ItemStack stack) {
		super(Mjolnir.ENTITY, owner, level, stack);
		this.origin = this.position();
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(RETURNING, false);
	}

	public boolean isReturning() {
		return this.entityData.get(RETURNING);
	}

	@Override
	public void tick() {
		if (!this.level().isClientSide()) {
			if (!(this.getOwner() instanceof ServerPlayer owner) || !owner.isAlive() || owner.level() != this.level() || !InFlight.isCurrent(owner, this)) {
				this.discard();
				return;
			}

			if (this.tickCount > MAX_OUTWARD_TICKS || this.position().distanceToSqr(this.origin) >= RANGE * RANGE) {
				this.entityData.set(RETURNING, true);
			}

			if (this.isReturning()) {
				Vec3 toOwner = owner.getEyePosition().subtract(this.position());

				if (toOwner.length() <= RETURN_SPEED) {
					this.playSound(SoundEvents.ITEM_PICKUP, 1.0F, 0.6F);
					this.discard();
					InFlight.giveBack(owner);
					return;
				}

				this.setDeltaMovement(toOwner.normalize().scale(RETURN_SPEED));
			}
		}

		if (this.isReturning()) {
			// Flies straight through blocks and entities so that nothing can stop it.
			this.baseTick();
			this.setPos(this.position().add(this.getDeltaMovement()));
		} else {
			super.tick();
		}
	}

	@Override
	protected void onHit(HitResult hitResult) {
		super.onHit(hitResult);

		if (!this.level().isClientSide()) {
			this.entityData.set(RETURNING, true);
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult hitResult) {
		super.onHitEntity(hitResult);

		if (this.level() instanceof ServerLevel level) {
			hitResult.getEntity().hurtServer(level, this.damageSources().thrown(this, this.getOwner()), Mjolnir.DAMAGE);
			this.playSound(SoundEvents.TRIDENT_HIT, 1.0F, 0.7F);
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult hitResult) {
		super.onHitBlock(hitResult);

		if (!this.level().isClientSide()) {
			this.playSound(SoundEvents.TRIDENT_HIT_GROUND, 1.0F, 0.7F);
		}
	}

	@Override
	protected boolean canHitEntity(Entity entity) {
		return super.canHitEntity(entity) && !this.ownedBy(entity);
	}

	@Override
	public boolean canUsePortal(boolean ignorePassenger) {
		return false;
	}

	@Override
	protected Item getDefaultItem() {
		return Mjolnir.ITEM;
	}

	@Override
	protected double getDefaultGravity() {
		return 0.0;
	}

	@Override
	protected float getAirDrag() {
		return 1.0F;
	}
}
