package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class FaultsongQuakeGameTests {
    @GameTest(template="empty",batch="faultsong_quake_target_cap")
    public static void denseHostilesStillRespectThirtyTwoTargetLimit(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.CHOIR);
        var mobs=new java.util.ArrayList<net.minecraft.world.entity.monster.Zombie>();
        try{
            for(int i=0;i<40;i++){
                var mob=EntityType.ZOMBIE.create(h.getLevel());mob.setNoAi(true);
                mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);mob.setHealth(100);
                mob.setPos(p.getX()+2+(i%4)*.2,p.getY(),p.getZ()+(i/4)*.2);
                h.assertTrue(h.getLevel().addFreshEntity(mob),"dense target joins native entity index");mobs.add(mob);
            }
            h.assertTrue(FaultsongQuake.start(p,p.getMainHandItem()),"dense pulse starts");
            long hit=mobs.stream().filter(mob->mob.getHealth()<100).count();
            h.assertTrue(hit==32,"exact target cap32, actual="+hit);
            h.assertTrue(mobs.stream().filter(mob->mob.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)).count()==32&&!WorkQueue.busy(p),"no additional crowd-control targets or mining queue");
        }finally{mobs.forEach(net.minecraft.world.entity.Entity::discard);MiningObservations.forget(p);}
        h.succeed();
    }
    @GameTest(template="empty",batch="faultsong_quake_claim")
    public static void targetClaimCanDenyShockwaveWithoutMiningOrDamage(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.CHOIR);var zombie=EntityType.ZOMBIE.create(h.getLevel());
        zombie.setPos(p.getX()+4,p.getY(),p.getZ());h.getLevel().addFreshEntity(zombie);
        int[] denied={0};
        java.util.function.Consumer<io.github.santipdr.specialpickaxes.ability.AbilityUseEvent> deny=event->{
            if(event.player==p&&event.target.equals(zombie.blockPosition())){denied[0]++;event.setCanceled(true);}
        };
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,io.github.santipdr.specialpickaxes.ability.AbilityUseEvent.class,deny);
        try{
            h.assertTrue(FaultsongQuake.start(p,p.getMainHandItem()),"origin allowed: visible pulse may fire");
            h.assertTrue(denied[0]==1&&zombie.getHealth()==zombie.getMaxHealth()&&!zombie.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)&&!WorkQueue.busy(p),"denied target is not damaged, slowed or excavated");
        }finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(deny);zombie.discard();MiningObservations.forget(p);}
        h.succeed();
    }
    @GameTest(template="empty",batch="faultsong_quake_callback")
    public static void permissionCallbackCannotReenterOrApplyDamageAfterCasterMoves(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.CHOIR);int[] calls={0};
        java.util.function.Consumer<io.github.santipdr.specialpickaxes.ability.AbilityUseEvent> move=event->{
            if(event.player==p){calls[0]++;h.assertTrue(!FaultsongQuake.start(p,p.getMainHandItem()),"nested seismic pulse rejected");p.setPos(p.position().add(1,0,0));}
        };
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL,false,io.github.santipdr.specialpickaxes.ability.AbilityUseEvent.class,move);
        try{h.assertTrue(!FaultsongQuake.start(p,p.getMainHandItem())&&calls[0]==1&&!WorkQueue.busy(p),"moving callback aborts before effects");}
        finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(move);MiningObservations.forget(p);}
        h.succeed();
    }
    @GameTest(template="empty",batch="faultsong_real_fan")
    public static void primaryReachesBroadSeismicFrontInsteadOfTinyCross(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.CHOIR);
        p.setPos(p.getX()+8192,h.getLevel().getMaxBuildHeight()-24,p.getZ()+8192);
        var at=SeismicReworkGameTests.target(h,p);
        var cells=ResonantFault.geometry(at,p.getDirection(),ResonantFault.Form.FAN);
        for(var cell:cells){h.getLevel().setBlock(cell,Blocks.AIR.defaultBlockState(),2);PlayerPlacedBlocks.get(h.getLevel()).unmark(cell);}
        var far=at.relative(p.getDirection(),20).relative(p.getDirection().getClockWise(),16);
        h.getLevel().setBlock(at,Blocks.STONE.defaultBlockState(),2);h.getLevel().setBlock(far,Blocks.TERRACOTTA.defaultBlockState(),2);
        try{
            h.assertTrue(ArtifactActions.primary(p,p.getMainHandItem(),ArtifactKind.CHOIR),"real primary starts authored seismic fan");
            for(int i=0;i<2000&&WorkQueue.busy(p);i++)WorkQueue.tick();
            h.assertTrue(!WorkQueue.busy(p)&&h.getLevel().getBlockState(far).isAir(),"seismic front reaches forward20 and lateral16, not the old tiny cross");
        }finally{WorkQueue.cancel(p);MiningObservations.forget(p);}
        h.succeed();
    }
    @GameTest(template="empty",batch="faultsong_quake_identity")
    public static void quakeDamagesAndLaunchesHostilesWithoutExcavatingOrHarmingAnimals(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.CHOIR);var level=h.getLevel();
        var at=p.blockPosition().south(4);level.setBlock(at,Blocks.TERRACOTTA.defaultBlockState(),2);
        var zombie=EntityType.ZOMBIE.create(level);var cow=EntityType.COW.create(level);
        var remote=EntityType.ZOMBIE.create(level);
        try{
            zombie.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);zombie.setHealth(100);zombie.setPos(p.getX()+4,p.getY(),p.getZ());
            cow.setPos(p.getX()-4,p.getY(),p.getZ());float health=cow.getHealth();
            remote.setPos(p.getX()+30,p.getY(),p.getZ());
            h.assertTrue(level.addFreshEntity(zombie)&&level.addFreshEntity(cow)&&level.addFreshEntity(remote),"native fixture entities join loaded test area");
            h.assertTrue(level.hasChunkAt(zombie.blockPosition()),"hostile permission target is in a loaded chunk");
            h.assertTrue(ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.CHOIR),"real alternate fires quake instead of larger mining signature");
            h.assertTrue(zombie.getHealth()<100&&zombie.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)&&zombie.getDeltaMovement().y>0,"hostile damaged, staggered and launched: health="+zombie.getHealth()+" slow="+zombie.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)+" motion="+zombie.getDeltaMovement());
            h.assertTrue(cow.getHealth()==health&&!cow.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)&&remote.getHealth()==remote.getMaxHealth(),"animals and out of range hostiles untouched");
            h.assertTrue(!WorkQueue.busy(p)&&level.getBlockState(at).is(Blocks.TERRACOTTA),"secondary never starts excavation or edits terrain");
        }finally{zombie.discard();cow.discard();remote.discard();WorkQueue.cancel(p);MiningObservations.forget(p);}
        h.succeed();
    }
    @GameTest(template="empty",batch="faultsong_partial_hurt")
    public static void nativeDamageCallbackMovingCasterCannotMakeQuakeFree(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.CHOIR);var origin=p.position();var mob=net.minecraft.world.entity.EntityType.ZOMBIE.create(h.getLevel());mob.setNoAi(true);mob.setPos(origin.add(3,0,0));mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(100);mob.setHealth(100);h.getLevel().addFreshEntity(mob);int[] hits={0};
        java.util.function.Consumer<net.minecraftforge.event.entity.living.LivingHurtEvent> move=e->{if(e.getEntity()==mob){hits[0]++;p.setPos(origin.add(1,0,0));}};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,net.minecraftforge.event.entity.living.LivingHurtEvent.class,move);
        try{
            h.assertTrue(ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.CHOIR)&&hits[0]==1&&mob.getHealth()<100&&mob.isAlive(),"native partial damage remains a paid activation");
            h.assertTrue(!mob.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN),"invalidated caster applies no later slow");
            p.setPos(origin);float health=mob.getHealth();h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.CHOIR)&&mob.getHealth()==health&&hits[0]==1,"restoring caster does not replay damage before cooldown");
        }finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(move);mob.discard();MiningObservations.forget(p);}h.succeed();
    }
}
