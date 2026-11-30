package io.github.santipdr.specialpickaxes.artifact;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import java.util.function.Supplier;

/** Live-slot boundaries for native redesigned gear as well as copied passive profiles. */
public final class CuriosPassiveDispatch {
    private CuriosPassiveDispatch(){}
    private static boolean original(ArtifactKind kind){return kind==ArtifactKind.IRIDIUM||kind==ArtifactKind.SEAM_RIPPER;}
    public static void tick(ServerPlayer player,ItemStack stack,Supplier<ItemStack> current){
        if(!(stack.getItem() instanceof ArtifactItem item))return;
        // Protected originals keep their existing passive ordering and eligibility.
        if(original(item.kind))ArtifactPassives.tick(player,item.kind);
        else WorldbreakerCuriosPassives.tick(player,stack,current);
    }
    public static void hurt(ServerPlayer player,ItemStack stack,Supplier<ItemStack> current,LivingHurtEvent event,boolean shared){
        if(!(stack.getItem() instanceof ArtifactItem item))return;
        if(original(item.kind))ArtifactPassives.onCuriosDamage(player,event,item.kind,shared);
        else WorldbreakerCuriosPassives.hurt(player,stack,current,event,shared);
    }
}
