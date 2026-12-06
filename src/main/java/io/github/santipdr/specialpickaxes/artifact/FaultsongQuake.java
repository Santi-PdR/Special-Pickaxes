package io.github.santipdr.specialpickaxes.artifact;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import java.util.HashSet;
import java.util.UUID;

/** Held seismic crowd control. No excavation, explosion, terrain edits or player targets. */
public final class FaultsongQuake {
    private static final HashSet<UUID> STARTING=new HashSet<>();
    private FaultsongQuake(){}
    private static boolean eligible(HeldUtilityContext context,Mob mob){
        return mob.isAlive()&&!mob.isRemoved()&&mob.level()==context.level()&&!mob.isAlliedTo(context.player())
                &&mob.distanceToSqr(context.origin())<=24*24&&EntitySelection.isHostileCandidate(mob,context.player());
    }
    public static boolean start(ServerPlayer player,ItemStack tool){
        if(!STARTING.add(player.getUUID()))return false;
        try{
            var context=HeldUtilityContext.capture(player,tool);
            if(!context.valid()||!(tool.getItem() instanceof ArtifactItem item)
                    ||ArtifactSkills.feedbackKind(tool,item.kind)!=ArtifactKind.CHOIR)return false;
            if(!WorldSafety.allowed(player,ArtifactKind.CHOIR,player.blockPosition())||!context.valid())return false;
            var level=player.serverLevel();var origin=player.position();
            // Broadphase scan and result count are both bounded; never loads remote chunks.
            var targets=EntitySelection.nearest(level,Mob.class,player.getBoundingBox().inflate(24),
                    mob->eligible(context,mob),origin,32);
            boolean committed=false;
            for(var mob:targets){
                if(!context.valid())return committed;
                if(!eligible(context,mob))continue;
                var position=mob.position();
                if(!WorldSafety.allowed(player,ArtifactKind.CHOIR,mob.blockPosition())||!context.valid())continue;
                if(!eligible(context,mob)||!mob.position().equals(position))continue;
                // A native hurt attempt may grant damage before a listener invalidates
                // the caster. Later interruption must not make that attack free.
                committed=true;
                if(!mob.hurt(player.damageSources().playerAttack(player),24))continue;
                // Damage listeners may disarm/move the caster or teleport/remove the target.
                if(!context.valid())return committed;
                if(!eligible(context,mob)||!mob.position().equals(position))continue;
                mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,100,4,false,true,true),player);
                if(!context.valid())return committed;
                if(eligible(context,mob)&&mob.position().equals(position)){
                    var away=mob.position().subtract(origin).multiply(1,0,1).normalize();
                    // Native knockback listeners can veto/reduce/redirect this
                    // extra impulse too, independently of the earlier damage hook.
                    var impulse=new net.minecraftforge.event.entity.living.LivingKnockBackEvent(mob,.9F,-away.x,-away.z);
                    boolean cancelled=net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(impulse);
                    if(!context.valid())return committed;
                    if(cancelled||!eligible(context,mob)||!mob.position().equals(position))continue;
                    double strength=impulse.getStrength(),x=impulse.getRatioX(),z=impulse.getRatioZ();
                    if(!Double.isFinite(strength)||!Double.isFinite(x)||!Double.isFinite(z)||strength<=0)continue;
                    var direction=new net.minecraft.world.phys.Vec3(-x,0,-z).normalize();
                    // Keep authored maximums even if an external listener boosts strength.
                    double resistance=mob.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE);
                    double force=Double.isFinite(resistance)?(1-net.minecraft.util.Mth.clamp(resistance,0,1))*Math.min(1,strength/.9F):0;
                    if(force>0){mob.push(direction.x*.9*force,.65*force,direction.z*.9*force);mob.hasImpulse=true;}
                }
            }
            if(!context.valid())return committed;
            AbilityVfx.seismicQuake(player);
            level.playSound(null,player.blockPosition(),SoundEvents.GENERIC_EXPLODE,SoundSource.PLAYERS,1.5F,.55F);
            return true;
        }finally{STARTING.remove(player.getUUID());}
    }
}
