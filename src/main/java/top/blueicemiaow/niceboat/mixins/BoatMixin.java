package top.blueicemiaow.niceboat.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.blueicemiaow.niceboat.api.Config;
import top.blueicemiaow.niceboat.tools.ConfigHelper;

@Mixin(AbstractBoat.class)
public abstract class BoatMixin extends Entity {
    @Shadow
    @Nullable
    public abstract LivingEntity getControllingPassenger();

    @Shadow
    private boolean inputLeft;

    @Shadow
    private boolean inputRight;

    @Shadow
    private boolean inputUp;

    @Shadow
    private boolean inputDown;

    @Inject(method = "controlBoat", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/vehicle/boat/AbstractBoat;setYRot(F)V", shift = At.Shift.AFTER))
    private void controlBoat(CallbackInfo ci) {
        if (ConfigHelper.getBehavior(Config.enable)
                && !(this.inputLeft || this.inputRight)
                && (this.inputUp || this.inputDown)
                && this.getControllingPassenger() instanceof Player player) {
            float angle = Mth.wrapDegrees(this.getYRot() - player.getYRot());
            float yaw = (float) ConfigHelper.getParameter(Config.yaw_max);
            float step = (float) ConfigHelper.getParameter(Config.step_length);
            float speed = (float) ConfigHelper.getParameter(Config.speed_coefficient) * angle;
            if (angle <= step && angle >= -step) {
                this.setYRot(this.getYRot() - angle);
            } else if (angle > step && angle < yaw) {
                this.setYRot(this.getYRot() - step - speed);
            } else if (angle < -step && angle > -yaw) {
                this.setYRot(this.getYRot() + step - speed);
            }
        }
    }

    @WrapOperation(method = "positionRider", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;setYRot(F)V"))
    private void positionRider(Entity entity, float f, Operation<Void> original) {
        if (ConfigHelper.getBehavior(Config.enable) && ConfigHelper.getBehavior(Config.unbind)) {
            return;
        }
        original.call(entity, f);
    }

    private BoatMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }
}
