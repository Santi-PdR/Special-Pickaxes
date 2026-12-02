package io.github.santipdr.specialpickaxes.artifact;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import java.util.HashSet;
import java.util.UUID;

/** Held solar rescue, not a second excavation or an ore survey. No persistent entity jobs. */
public final class SolarRenewal {
    private static final HashSet<UUID> STARTING=new HashSet<>();
    private SolarRenewal(){}
    public static boolean start(ServerPlayer player,ItemStack tool){
        if(!STARTING.add(player.getUUID()))return false;
        try{
            var context=HeldUtilityContext.capture(player,tool);
            if(!context.valid()||!(tool.getItem() instanceof ArtifactItem item)
                    ||ArtifactSkills.feedbackKind(tool,item.kind)!=ArtifactKind.PALIMPSEST)return false;
            if(!WorldSafety.allowed(player,ArtifactKind.PALIMPSEST,player.blockPosition())||!context.valid())return false;
            var friends=EntitySelection.nearest(player.serverLevel(),ServerPlayer.class,player.getBoundingBox().inflate(24),
                    other->other!=player&&eligible(context,other),player.position(),32);
            // The first native heal is the commit boundary. A later callback may
            // invalidate the held context after granting health/effects: stop, but
            // report a paid activation so restoring the source cannot retry for free.
            if(!restore(context,player))return true;
            for(var friend:friends){
                if(!context.valid())return true;
                if(!eligible(context,friend))continue;
                var position=friend.position();
                if(!WorldSafety.allowed(player,ArtifactKind.PALIMPSEST,friend.blockPosition())||!context.valid())continue;
                if(friend.position().equals(position)&&eligible(context,friend)&&!restore(context,friend))return true;
            }
            if(!context.valid())return true;
            SolarRupture.clearLegacyGuide(tool);
            for(int radius:new int[]{4,12,24})AbilityVfx.solarWave(player,player.blockPosition(),radius,true);
            return true;
        }finally{STARTING.remove(player.getUUID());}
    }
    private static boolean eligible(HeldUtilityContext context,ServerPlayer target){
        return target.isAlive()&&!target.isRemoved()&&!target.isSpectator()&&target.serverLevel()==context.level()
                &&target.distanceToSqr(context.origin())<=24*24
                &&(target==context.player()||target.isAlliedTo(context.player()));
    }
    private static boolean restore(HeldUtilityContext context,ServerPlayer target){
        if(!context.valid()||!eligible(context,target))return false;
        var position=target.position();
        // Native healing and effect removal preserve Forge vetoes and modded health limits.
        target.heal(Math.max(0,target.getMaxHealth()-target.getHealth()));
        if(!context.valid()||!eligible(context,target)||!target.position().equals(position))return false;
        target.removeEffect(MobEffects.POISON);
        if(!context.valid()||!eligible(context,target)||!target.position().equals(position))return false;
        target.removeEffect(MobEffects.WITHER);
        if(!context.valid()||!eligible(context,target)||!target.position().equals(position))return false;
        target.clearFire();
        for(var effect:java.util.List.of(
                new MobEffectInstance(MobEffects.ABSORPTION,600,3,false,true,true),
                new MobEffectInstance(MobEffects.REGENERATION,200,3,false,true,true),
                new MobEffectInstance(MobEffects.FIRE_RESISTANCE,600,0,false,true,true))){
            if(!context.valid()||!eligible(context,target)||!target.position().equals(position))return false;
            target.addEffect(effect,context.player());
        }
        return context.valid()&&eligible(context,target)&&target.position().equals(position);
    }
}
