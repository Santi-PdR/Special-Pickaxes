package io.github.santipdr.specialpickaxes.artifact;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
import java.util.*;

/** One marked hostile, one delayed native damage event. No explosion, terrain write or projectile entity. */
public final class ExodiumJudgment {
    public static final int WINDUP=12,MAX_JOBS=32;
    private static final Map<UUID,Cast> JOBS=new HashMap<>();
    private static final Set<UUID> STARTING=new HashSet<>();
    private static boolean ticking;
    private static final class Cast {
        final ServerPlayer player;final ServerLevel level;final ItemStack tool;final HeldSkillLease skill;final Vec3 origin;final Mob target;final long start;
        long lastTick=Long.MIN_VALUE;
        Cast(ServerPlayer p,ItemStack t,Mob target){player=p;level=p.serverLevel();tool=t;skill=HeldSkillLease.capture(t);origin=p.position();this.target=target;start=ArtifactState.now(p);}
    }
    private ExodiumJudgment(){}
    private static boolean caster(ServerPlayer p,ItemStack tool){
        return p.isAlive()&&!p.isRemoved()&&!p.isSpectator()&&p.mayBuild()&&p.getMainHandItem()==tool&&!tool.isEmpty()
                &&tool.getItem() instanceof ArtifactItem item&&ArtifactSkills.feedbackKind(tool,item.kind)==ArtifactKind.EXODIUM;
    }
    private static boolean hostile(ServerPlayer p,Mob mob){
        return mob.isAlive()&&!mob.isRemoved()&&mob.level()==p.level()&&!mob.isAlliedTo(p)
                &&mob.distanceToSqr(p)<=48*48&&EntitySelection.isHostileCandidate(mob,p);
    }
    private static boolean visible(ServerPlayer p,Mob mob){
        var from=p.getEyePosition();var to=mob.getBoundingBox().getCenter();
        return ArtifactActions.loadedRayEnd(p.serverLevel(),from,to).equals(to)
                &&p.serverLevel().clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.ANY,p)).getType()==HitResult.Type.MISS;
    }
    private static Mob aimed(ServerPlayer p){
        var from=p.getEyePosition();var look=p.getLookAngle();if(!Double.isFinite(look.lengthSqr())||look.lengthSqr()<.5)return null;
        var end=ArtifactActions.loadedRayEnd(p.serverLevel(),from,from.add(look.scale(48)));
        var block=p.serverLevel().clip(new ClipContext(from,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.ANY,p));
        final Vec3 to=block.getType()==HitResult.Type.MISS?end:block.getLocation();
        return EntitySelection.nearest(p.serverLevel(),Mob.class,new AABB(from,to).inflate(2),
                mob->hostile(p,mob)&&mob.getBoundingBox().inflate(.3).clip(from,to).isPresent(),from,32).stream()
                .min(Comparator.comparingDouble(mob->mob.getBoundingBox().inflate(.3).clip(from,to).orElse(to).distanceToSqr(from))).orElse(null);
    }
    public static boolean start(ServerPlayer p,ItemStack tool){
        if(!STARTING.add(p.getUUID()))return false;
        try{
            if(!caster(p,tool)||active(p)||JOBS.size()>=MAX_JOBS)return false;
            var context=HeldUtilityContext.capture(p,tool);
            if(!WorldSafety.allowed(p,ArtifactKind.EXODIUM,p.blockPosition())||!context.valid())return false;
            var mob=aimed(p);if(mob==null||!visible(p,mob))return false;var position=mob.position();
            if(!WorldSafety.allowed(p,ArtifactKind.EXODIUM,mob.blockPosition())||!context.valid()||!caster(p,tool)
                    ||!mob.position().equals(position)||!hostile(p,mob)||!visible(p,mob)||active(p)||JOBS.size()>=MAX_JOBS)return false;
            JOBS.put(p.getUUID(),new Cast(p,tool,mob));return true;
        }finally{STARTING.remove(p.getUUID());}
    }
    public static boolean active(ServerPlayer p){return JOBS.containsKey(p.getUUID());}
    public static void stop(ServerPlayer p){JOBS.remove(p.getUUID());}
    public static void clear(){JOBS.clear();}
    private static boolean valid(Cast c){
        long age=ArtifactState.now(c.player)-c.start;
        return JOBS.get(c.player.getUUID())==c&&c.skill.valid()&&caster(c.player,c.tool)&&c.player.serverLevel()==c.level
                &&c.player.position().distanceToSqr(c.origin)<=32*32&&age>=0&&age<=40
                &&hostile(c.player,c.target)&&c.level.hasChunkAt(c.target.blockPosition());
    }
    public static void tick(){
        if(ticking)return;ticking=true;
        try{for(var c:List.copyOf(JOBS.values()))advance(c);}finally{ticking=false;}
    }
    private static void advance(Cast c){
        var p=c.player;if(!valid(c)){JOBS.remove(p.getUUID(),c);return;}
        long now=ArtifactState.now(p);if(c.lastTick==now)return;c.lastTick=now;int age=(int)(now-c.start);
        if(age<WINDUP){
            var at=c.target.position().add(0,Math.min(c.level.getMaxBuildHeight()-c.target.getY()-.2,12*(1-age/(double)WINDUP))+.3,0);
            AbilityVfx.stellarDescent(p,at,false);return;
        }
        var context=HeldUtilityContext.capture(p,c.tool);var position=c.target.position();
        if(!WorldSafety.allowed(p,ArtifactKind.EXODIUM,p.blockPosition())||!context.valid()||!valid(c)||!visible(p,c.target)||!WorldSafety.allowed(p,ArtifactKind.EXODIUM,c.target.blockPosition())||!context.valid()
                ||!valid(c)||!c.target.position().equals(position)||!visible(p,c.target)){JOBS.remove(p.getUUID(),c);return;}
        // Native hurt/armor/Forge cancellation/loot attribution; never a synthetic explosion or forced death.
        JOBS.remove(p.getUUID(),c);
        boolean hit=c.target.hurt(p.damageSources().playerAttack(p),64);
        if(hit&&context.valid())AbilityVfx.stellarDescent(p,position.add(0,.8,0),true);
    }
}
