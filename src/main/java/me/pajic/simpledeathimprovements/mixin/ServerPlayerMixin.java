package me.pajic.simpledeathimprovements.mixin;
import me.pajic.simpledeathimprovements.Main;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {
    @Inject(method="restoreFrom",at=@At("TAIL"))
    private void restore(ServerPlayer old,boolean keep,CallbackInfo ci) {
        if(keep || old.isSpectator() || old.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY))return;
        var c=Main.CONFIG;
        if (!c.keepArmorOnDeath && !c.keepHotbarOnDeath)return;
        var src=old.getInventory();
        var dst=((ServerPlayer)(Object)this).getInventory();
        for(int i=0;i<src.getContainerSize();i++) {
            if ((c.keepHotbarOnDeath && (i<9 || i==40)) || (c.keepArmorOnDeath && i>=36 && i<40)) {
                if(!src.getItem(i).isEmpty() && dst.getItem(i).isEmpty())
                    dst.setItem(i,src.removeItemNoUpdate(i));
            }
        }
    }
}
