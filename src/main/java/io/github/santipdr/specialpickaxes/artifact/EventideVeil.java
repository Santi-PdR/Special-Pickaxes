package io.github.santipdr.specialpickaxes.artifact;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import java.util.HashSet;
import java.util.UUID;

/** Player-owned stealth, not a world domain. No tick scanner, invulnerability or entity freezing. */
public final class EventideVeil {
    public static final int DURATION=400;
    private static final HashSet<UUID> STARTING=new HashSet<>();
    private EventideVeil(){}
    private static LivingEntity brainTarget(Mob mob){
        var brain=mob.getBrain();
        return brain.checkMemory(MemoryModuleType.ATTACK_TARGET,MemoryStatus.REGISTERED)
                ?brain.getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null):null;
    }
    private static boolean pursuing(Mob mob,ServerPlayer p){return mob.getTarget()==p||brainTarget(mob)==p;}
    public static boolean active(ServerPlayer p){
        if(!p.isAlive()||p.isRemoved()||p.isSpectator()||!p.hasEffect(MobEffects.INVISIBILITY)
                ||!p.getPersistentData().contains(ArtifactState.ROOT,net.minecraft.nbt.Tag.TAG_COMPOUND))return false;
        // Read-only hot path: ordinary target changes must not migrate/write artifact NBT.
        var root=p.getPersistentData().getCompound(ArtifactState.ROOT);
        if(!root.contains(ArtifactKind.EVENTIDE.id,net.minecraft.nbt.Tag.TAG_COMPOUND))return false;
        var data=root.getCompound(ArtifactKind.EVENTIDE.id);
        return data.getString("veilDimension").equals(p.serverLevel().dimension().location().toString())
                &&PersistedCooldown.active(ArtifactState.now(p),data.getLong("veilUntil"),DURATION);
    }
    /** Native AI target hook only. Direct hits, projectiles, area damage and PvP still work normally. */
    public static void changingTarget(LivingChangeTargetEvent event){
        if(event.getNewTarget() instanceof ServerPlayer p&&event.getEntity() instanceof Mob mob
                &&mob.level()==p.level()&&active(p)){
            var old=mob.getTarget();if(old==null)old=brainTarget(mob);
            event.setNewTarget(old==p?null:old);
        }
    }
    public static boolean start(ServerPlayer p,ItemStack tool){
        if(!STARTING.add(p.getUUID()))return false;
        try{
            var context=HeldUtilityContext.capture(p,tool);
            if(!context.valid()||!(tool.getItem() instanceof ArtifactItem item)
                    ||ArtifactSkills.feedbackKind(tool,item.kind)!=ArtifactKind.EVENTIDE)return false;
            if(!WorldSafety.allowed(p,ArtifactKind.EVENTIDE,p.blockPosition())||!context.valid())return false;
            var pursuers=EntitySelection.nearest(p.serverLevel(),Mob.class,p.getBoundingBox().inflate(24),
                    mob->mob.isAlive()&&!mob.isAlliedTo(p)&&mob.distanceToSqr(p)<=24*24&&pursuing(mob,p),p.position(),32);
            boolean applied=p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY,DURATION,0,false,false,true));
            if(!context.valid())return applied;
            if(!p.hasEffect(MobEffects.INVISIBILITY))return false;
            var data=ArtifactState.of(p,ArtifactKind.EVENTIDE);
            data.putLong("veilUntil",ArtifactState.now(p)+DURATION);data.putString("veilDimension",p.serverLevel().dimension().location().toString());
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,DURATION,0,false,false,true));
            // Once granted, a partial callback interruption is still a paid activation, not a free retry.
            for(var mob:pursuers){
                if(!context.valid())return true;
                if(!mob.isAlive()||mob.level()!=context.level()||mob.isAlliedTo(p)||mob.distanceToSqr(p)>24*24||!pursuing(mob,p))continue;
                var position=mob.position();
                if(!WorldSafety.allowed(p,ArtifactKind.EVENTIDE,mob.blockPosition())||!context.valid())continue;
                if(!mob.isAlive()||mob.level()!=context.level()||!mob.position().equals(position)||mob.distanceToSqr(p)>24*24||mob.isAlliedTo(p))continue;
                if(mob.getTarget()==p)mob.setTarget(null);
                if(!context.valid())return true;
                if(!mob.isAlive()||mob.level()!=context.level()||!mob.position().equals(position)||mob.distanceToSqr(p)>24*24)continue;
                if(brainTarget(mob)==p)mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
                if(mob.getTarget()==null&&brainTarget(mob)==null)mob.getNavigation().stop();
            }
            if(context.valid())AbilityVfx.twilightHorizon(p,p.blockPosition(),p.getDirection(),4,false,true);
            return true;
        }finally{STARTING.remove(p.getUUID());}
    }
}
