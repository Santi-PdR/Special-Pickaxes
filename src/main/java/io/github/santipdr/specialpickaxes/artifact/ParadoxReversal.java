package io.github.santipdr.specialpickaxes.artifact;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import java.util.HashSet;
import java.util.UUID;

/** Instant causal reversal, not another lattice, a persistent field, or a mining-speed modifier. */
public final class ParadoxReversal {
    private static final HashSet<UUID> STARTING=new HashSet<>();
    private ParadoxReversal(){}
    private static boolean incoming(ServerPlayer player,Projectile shot){
        var owner=shot.getOwner();var velocity=shot.getDeltaMovement();double speed=velocity.lengthSqr();
        return shot.isAlive()&&!shot.isRemoved()&&shot.level()==player.level()&&shot.distanceToSqr(player)<=16*16
                &&Double.isFinite(speed)&&speed>1.0E-6&&!(owner instanceof Player)
                &&(owner==null||owner.isAlive()&&!owner.isRemoved()&&owner.level()==player.level()&&!owner.isAlliedTo(player))
                &&velocity.dot(player.getEyePosition().subtract(shot.position()))>0;
    }
    public static boolean start(ServerPlayer player,ItemStack tool){
        if(!STARTING.add(player.getUUID()))return false;
        try{
            var context=HeldUtilityContext.capture(player,tool);
            if(!context.valid()||!(tool.getItem() instanceof ArtifactItem item)
                    ||ArtifactSkills.feedbackKind(tool,item.kind)!=ArtifactKind.CRUCIBLE)return false;
            if(!WorldSafety.allowed(player,ArtifactKind.CRUCIBLE,player.blockPosition())||!context.valid())return false;
            var shots=EntitySelection.nearest(player.serverLevel(),Projectile.class,player.getBoundingBox().inflate(16),
                    shot->incoming(player,shot),player.position(),32);
            boolean committed=false;
            for(var shot:shots){
                if(!context.valid())return committed;
                if(!incoming(player,shot))continue;
                var owner=shot.getOwner();var position=shot.position();var velocity=shot.getDeltaMovement();
                if(!WorldSafety.allowed(player,ArtifactKind.CRUCIBLE,shot.blockPosition())||!context.valid())continue;
                if(shot.getOwner()!=owner||!shot.position().equals(position)||!shot.getDeltaMovement().equals(velocity)||!incoming(player,shot))continue;
                Vec3 direction=owner==null?shot.getDeltaMovement().scale(-1).normalize():owner.getEyePosition().subtract(shot.position()).normalize();
                double speed=Math.min(4,Math.max(.8,shot.getDeltaMovement().length()));
                if(!Double.isFinite(direction.lengthSqr())||direction.lengthSqr()<.5)continue;
                // Reuse the same native projectile and payload: no cloned arrows, loot or explosions.
                committed=true;
                shot.setOwner(player);shot.setDeltaMovement(direction.scale(speed));
                if(shot instanceof AbstractHurtingProjectile fireball){
                    fireball.xPower=direction.x*.1;fireball.yPower=direction.y*.1;fireball.zPower=direction.z*.1;
                }
                shot.hasImpulse=true;shot.hurtMarked=true;
            }
            if(!context.valid())return committed;
            AbilityVfx.paradoxKnot(player,player.blockPosition(),true);return true;
        }finally{STARTING.remove(player.getUUID());}
    }
}
