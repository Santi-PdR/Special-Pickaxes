package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class WorldbreakerChallengeGameTests {
    @GameTest(template="empty",batch="titan_native")
    public static void secondaryRedirectsHostilesWithoutDamageOrTerrainChanges(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);var at=SeismicReworkGameTests.target(h,p);
        var mob=EntityType.ZOMBIE.create(h.getLevel());mob.setPos(p.position().add(3,0,0));h.getLevel().addFreshEntity(mob);
        var cow=EntityType.COW.create(h.getLevel());cow.setPos(p.position().add(2,0,0));h.getLevel().addFreshEntity(cow);
        try{
            h.assertTrue(ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.WORLDBREAKER),"real secondary activates");
            h.assertTrue(mob.getTarget()==p&&mob.hasEffect(MobEffects.WEAKNESS)&&mob.getHealth()==20&&!mob.isNoAi(),"native hostile aggro, weakness and no forced damage/freeze");
            h.assertTrue(cow.getTarget()==null&&!cow.hasEffect(MobEffects.WEAKNESS)&&cow.getHealth()==cow.getMaxHealth(),"animal unchanged");
            h.assertTrue(p.getEffect(MobEffects.DAMAGE_RESISTANCE).getAmplifier()==3&&p.getEffect(MobEffects.ABSORPTION).getAmplifier()==9&&p.getAbsorptionAmount()==40,"native personal resistance IV and absorption X");
            h.assertTrue(!WorkQueue.busy(p)&&!DomainFields.active(p)&&h.getLevel().getBlockState(at).is(Blocks.STONE),"no excavation or invisible field");
        }finally{mob.discard();cow.discard();MiningObservations.forget(p);}h.succeed();
    }
    @GameTest(template="empty",batch="titan_limit")
    public static void fortyHostilesOnlyThirtyTwoChallenged(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);var mobs=new java.util.ArrayList<net.minecraft.world.entity.monster.Zombie>();
        try{
            for(int i=0;i<40;i++){var mob=EntityType.ZOMBIE.create(h.getLevel());mob.setPos(p.position().add(3+(i%4)*.2,0,(i/4)*.2));h.getLevel().addFreshEntity(mob);mobs.add(mob);}
            h.assertTrue(WorldbreakerChallenge.start(p,p.getMainHandItem()),"challenge starts");
            h.assertTrue(mobs.stream().filter(mob->mob.getTarget()==p).count()==32&&mobs.stream().filter(mob->mob.hasEffect(MobEffects.WEAKNESS)).count()==32,"bounded native target changes");
        }finally{mobs.forEach(net.minecraft.world.entity.Entity::discard);MiningObservations.forget(p);}h.succeed();
    }
    @GameTest(template="empty",batch="titan_claim")
    public static void targetClaimDenialPreservesMob(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);var mob=EntityType.ZOMBIE.create(h.getLevel());mob.setPos(p.position().add(3,0,0));h.getLevel().addFreshEntity(mob);
        java.util.function.Consumer<io.github.santipdr.specialpickaxes.ability.AbilityUseEvent> deny=e->{if(e.player==p&&e.target.equals(mob.blockPosition()))e.setCanceled(true);};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,io.github.santipdr.specialpickaxes.ability.AbilityUseEvent.class,deny);
        try{h.assertTrue(WorldbreakerChallenge.start(p,p.getMainHandItem())&&mob.getTarget()==null&&!mob.hasEffect(MobEffects.WEAKNESS)&&p.hasEffect(MobEffects.DAMAGE_RESISTANCE),"personal protection does not bypass target claim");}
        finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(deny);mob.discard();MiningObservations.forget(p);}h.succeed();
    }
    @GameTest(template="empty",batch="titan_target_veto")
    public static void nativeTargetVetoCannotBeBypassedByWeakness(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);var mob=EntityType.ZOMBIE.create(h.getLevel());mob.setPos(p.position().add(3,0,0));h.getLevel().addFreshEntity(mob);
        java.util.function.Consumer<net.minecraftforge.event.entity.living.LivingChangeTargetEvent> deny=e->{if(e.getEntity()==mob)e.setNewTarget(null);};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.LOWEST,false,net.minecraftforge.event.entity.living.LivingChangeTargetEvent.class,deny);
        try{h.assertTrue(WorldbreakerChallenge.start(p,p.getMainHandItem())&&mob.getTarget()==null&&!mob.hasEffect(MobEffects.WEAKNESS),"native target veto respected, no forced brain/weakness fallback");}
        finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(deny);mob.discard();MiningObservations.forget(p);}h.succeed();
    }
    @GameTest(template="empty",batch="titan_callback")
    public static void movedOriginCannotReenterOrCommit(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);int[] calls={0};
        java.util.function.Consumer<io.github.santipdr.specialpickaxes.ability.AbilityUseEvent> move=e->{if(e.player==p){calls[0]++;h.assertTrue(!WorldbreakerChallenge.start(p,p.getMainHandItem()),"recursive challenge blocked");p.setPos(p.position().add(1,0,0));}};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL,false,io.github.santipdr.specialpickaxes.ability.AbilityUseEvent.class,move);
        try{h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.WORLDBREAKER)&&calls[0]==1&&!p.hasEffect(MobEffects.DAMAGE_RESISTANCE)&&!ArtifactState.of(p,ArtifactKind.WORLDBREAKER).contains("alternateReady"),"relocated origin cannot protect or charge");}
        finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(move);MiningObservations.forget(p);}h.succeed();
    }
}
