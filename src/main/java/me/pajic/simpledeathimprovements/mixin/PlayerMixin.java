package me.pajic.simpledeathimprovements.mixin;
import me.pajic.simpledeathimprovements.Main;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(Player.class)
public class PlayerMixin {
    @Unique private BlockPos sdiSafe;
    @Unique private String sdiDimension="";
    @Unique private boolean sdiValid(Player p,BlockPos pos){
        var w=p.level();
        return pos!=null && w.hasChunkAt(pos) && w.getBlockState(pos).entityCanStandOn(w,pos,p)
            && w.getBlockState(pos.above()).getCollisionShape(w,pos.above()).isEmpty()
            && w.getFluidState(pos.above()).isEmpty() && !w.getBlockState(pos.above()).is(net.minecraft.tags.BlockTags.FIRE);
    }
    @Inject(method="tick",at=@At("HEAD"))
    private void track(CallbackInfo ci){
        var p=(Player)(Object)this;
        if(p.level().isClientSide || !p.isAlive() || !p.onGround() || p.isInLava())return;
        var pos=p.getOnPos();
        if(sdiValid(p,pos)){sdiSafe=pos.immutable();sdiDimension=p.level().dimension().location().toString();}
    }
    @Inject(method="addAdditionalSaveData",at=@At("TAIL"))
    private void save(CompoundTag t,CallbackInfo ci){
        if(sdiSafe!=null){t.putLong("SDISafe",sdiSafe.asLong());t.putString("SDIDimension",sdiDimension);}
    }
    @Inject(method="readAdditionalSaveData",at=@At("TAIL"))
    private void load(CompoundTag t,CallbackInfo ci){
        if(t.contains("SDISafe")){sdiSafe=BlockPos.of(t.getLong("SDISafe"));sdiDimension=t.getString("SDIDimension");}
    }
    @Inject(method="drop(Lnet/minecraft/world/item/ItemStack;ZZ)Lnet/minecraft/world/entity/item/ItemEntity;",at=@At("RETURN"))
    private void protect(ItemStack stack,boolean scatter,boolean owner,CallbackInfoReturnable<ItemEntity> cir){
        var p=(Player)(Object)this;
        var entity=cir.getReturnValue();
        if(entity==null || !p.isDeadOrDying())return;
        var c=Main.CONFIG;
        if(c.noDeathItemDespawn)entity.setUnlimitedLifetime();
        if(c.noItemSplatterOnDeath)entity.setDeltaMovement(Vec3.ZERO);
        if(((c.tryItemLavaSaveOnDeath && p.isInLava()) ||
            (c.tryItemVoidSaveOnDeath && p.getY()<p.level().getMinBuildHeight()-64))
            && sdiDimension.equals(p.level().dimension().location().toString()) && sdiValid(p,sdiSafe))
            entity.setPos(sdiSafe.getX()+0.5,sdiSafe.getY()+1,sdiSafe.getZ()+0.5);
    }
    @Inject(method="getExperienceReward",at=@At("HEAD"),cancellable=true)
    private void xp(CallbackInfoReturnable<Integer> cir){
        var p=(Player)(Object)this;
        if(!Main.CONFIG.playerDropMoreXpOnDeath || p.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY))return;
        double n=p.experienceLevel;
        double xp=n<=16?n*n+6*n:n<=31?2.5*n*n-40.5*n+360:4.5*n*n-162.5*n+2220;
        xp+=(int)(p.experienceProgress*p.getXpNeededForNextLevel());
        cir.setReturnValue((int)(xp*Main.CONFIG.droppedExperiencePercent/100));
    }
}
