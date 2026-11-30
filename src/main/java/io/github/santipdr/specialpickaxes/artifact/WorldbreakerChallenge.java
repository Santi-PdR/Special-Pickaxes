package io.github.santipdr.specialpickaxes.artifact;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import java.util.*;

/** A native aggro challenge and personal bulwark, not an invisible world field or a mining job. */
public final class WorldbreakerChallenge {
    public static final int RANGE=32,LIMIT=32,DURATION=400;
    private static final Set<UUID> STARTING=new HashSet<>();
    private WorldbreakerChallenge(){}
    private static boolean eligible(HeldUtilityContext context,Mob mob){
        return context.valid()&&mob.isAlive()&&!mob.isRemoved()&&mob.level()==context.level()&&!mob.isAlliedTo(context.player())
                &&mob.distanceToSqr(context.origin())<=RANGE*RANGE&&EntitySelection.isHostileCandidate(mob,context.player())
                &&context.level().hasChunkAt(mob.blockPosition());
    }
    public static boolean start(ServerPlayer p,ItemStack tool){
        if(!STARTING.add(p.getUUID()))return false;
        try{
            var context=HeldUtilityContext.capture(p,tool);
            if(!context.valid()||!(tool.getItem() instanceof ArtifactItem item)||item.kind!=ArtifactKind.WORLDBREAKER
                    ||ArtifactSkills.feedbackKind(tool,item.kind)!=ArtifactKind.WORLDBREAKER)return false;
            if(!WorldSafety.allowed(p,ArtifactKind.WORLDBREAKER,p.blockPosition())||!context.valid())return false;
            var targets=EntitySelection.nearest(context.level(),Mob.class,p.getBoundingBox().inflate(RANGE),mob->eligible(context,mob),context.origin(),LIMIT);
            // Commit self protection first. All later interruption is still a paid activation.
            boolean applied=p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,DURATION,3,false,true,true));
            if(!context.valid())return applied;
            applied=p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,DURATION,9,false,true,true))||applied;
            if(!context.valid())return applied;
            for(var mob:targets){
                if(!context.valid())return true;
                if(!eligible(context,mob))continue;var position=mob.position();
                if(!WorldSafety.allowed(p,ArtifactKind.WORLDBREAKER,mob.blockPosition())||!eligible(context,mob)||!mob.position().equals(position))continue;
                // Forge LivingChangeTargetEvent may veto or redirect. Never force brain memory or disable AI.
                mob.setTarget(p);
                if(!eligible(context,mob)||!mob.position().equals(position)||mob.getTarget()!=p)continue;
                mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,200,4,false,true,true),p);
            }
            if(context.valid())AbilityVfx.titanChallenge(p);
            return true;
        }finally{STARTING.remove(p.getUUID());}
    }
}
