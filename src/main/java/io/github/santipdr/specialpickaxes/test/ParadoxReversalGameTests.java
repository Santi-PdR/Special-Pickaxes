package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class ParadoxReversalGameTests {
    @GameTest(template="empty",batch="paradox_reversal_callback")
    public static void permissionCallbackCannotReenterOrMoveProjectileIntoAnUncheckedTransaction(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.CRUCIBLE);var shooter=EntityType.SKELETON.create(h.getLevel());shooter.setPos(p.position().add(7,0,0));h.getLevel().addFreshEntity(shooter);
        var arrow=new Arrow(h.getLevel(),shooter);arrow.setPos(p.position().add(3,1,0));arrow.setDeltaMovement(-1,0,0);h.getLevel().addFreshEntity(arrow);int[] calls={0};
        java.util.function.Consumer<io.github.santipdr.specialpickaxes.ability.AbilityUseEvent> move=event->{if(event.player==p&&event.target.equals(arrow.blockPosition())){calls[0]++;h.assertTrue(!ParadoxReversal.start(p,p.getMainHandItem()),"recursive reversal denied");arrow.setPos(arrow.position().add(1,0,0));}};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL,false,io.github.santipdr.specialpickaxes.ability.AbilityUseEvent.class,move);
        try{h.assertTrue(ParadoxReversal.start(p,p.getMainHandItem())&&calls[0]==1&&arrow.getOwner()==shooter&&arrow.getDeltaMovement().x==-1,"moved target is skipped before ownership or momentum write");}
        finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(move);arrow.discard();shooter.discard();MiningObservations.forget(p);}
        h.succeed();
    }
    @GameTest(template="empty",batch="paradox_reversal_cap")
    public static void denseVolleyReturnsAtMostThirtyTwoOriginalProjectiles(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.CRUCIBLE);var shooter=EntityType.SKELETON.create(h.getLevel());shooter.setPos(p.position().add(7,0,0));h.getLevel().addFreshEntity(shooter);
        var arrows=new java.util.ArrayList<Arrow>();
        try{
            for(int i=0;i<40;i++){var arrow=new Arrow(h.getLevel(),shooter);arrow.setPos(p.position().add(3,1,i*.01));arrow.setDeltaMovement(-1,0,0);h.getLevel().addFreshEntity(arrow);arrows.add(arrow);}
            h.assertTrue(ParadoxReversal.start(p,p.getMainHandItem()),"dense incoming volley observed");
            long returned=arrows.stream().filter(arrow->arrow.getOwner()==p).count();
            h.assertTrue(returned==32&&arrows.stream().allMatch(net.minecraft.world.entity.Entity::isAlive),"exact cap32 and no projectile removal/cloning, actual="+returned);
        }finally{arrows.forEach(net.minecraft.world.entity.Entity::discard);shooter.discard();MiningObservations.forget(p);}
        h.succeed();
    }
    @GameTest(template="empty",batch="paradox_reversal_identity")
    public static void actualAlternateReturnsNativeIncomingProjectileWithoutMiningOrSlowingPickaxe(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.CRUCIBLE);var at=SeismicReworkGameTests.target(h,p);var level=h.getLevel();
        var shooter=EntityType.SKELETON.create(level);shooter.setPos(p.position().add(7,0,0));level.addFreshEntity(shooter);
        var incoming=new Arrow(level,shooter);incoming.setPos(p.position().add(3,1,0));incoming.setDeltaMovement(-1,0,0);incoming.setBaseDamage(7);
        var own=new Arrow(level,p);own.setPos(p.position().add(-3,1,0));own.setDeltaMovement(1,0,0);
        var outgoing=new Arrow(level,shooter);outgoing.setPos(p.position().add(4,1,0));outgoing.setDeltaMovement(1,0,0);
        level.addFreshEntity(incoming);level.addFreshEntity(own);level.addFreshEntity(outgoing);var id=incoming.getUUID();
        float speed=p.getMainHandItem().getDestroySpeed(Blocks.STONE.defaultBlockState());
        try{
            h.assertTrue(ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.CRUCIBLE),"real secondary executes causal reversal");
            h.assertTrue(incoming.getOwner()==p&&incoming.getDeltaMovement().x>0&&incoming.getBaseDamage()==7&&incoming.getUUID().equals(id)&&incoming.isAlive(),"same native arrow and damage payload returned toward shooter");
            h.assertTrue(own.getOwner()==p&&own.getDeltaMovement().x==1&&outgoing.getOwner()==shooter&&outgoing.getDeltaMovement().x==1,"player-owned and outgoing projectiles untouched");
            h.assertTrue(!WorkQueue.busy(p)&&!DomainFields.active(p)&&h.getLevel().getBlockState(at).is(Blocks.STONE)&&p.getMainHandItem().getDestroySpeed(Blocks.STONE.defaultBlockState())==speed,"no lattice, transmutation, field or mining-speed lock");
            h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.CRUCIBLE),"normal cooldown blocks replay");
        }finally{incoming.discard();own.discard();outgoing.discard();shooter.discard();MiningObservations.forget(p);}
        h.succeed();
    }
    @GameTest(template="empty",batch="paradox_reversal_claim")
    public static void projectileClaimVetoLeavesOwnerAndMotionIntact(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.CRUCIBLE);var shooter=EntityType.SKELETON.create(h.getLevel());shooter.setPos(p.position().add(7,0,0));h.getLevel().addFreshEntity(shooter);
        var arrow=new Arrow(h.getLevel(),shooter);arrow.setPos(p.position().add(3,1,0));arrow.setDeltaMovement(-1,0,0);h.getLevel().addFreshEntity(arrow);int[] calls={0};
        java.util.function.Consumer<io.github.santipdr.specialpickaxes.ability.AbilityUseEvent> deny=event->{if(event.player==p&&event.target.equals(arrow.blockPosition())){calls[0]++;event.setCanceled(true);}};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,io.github.santipdr.specialpickaxes.ability.AbilityUseEvent.class,deny);
        try{h.assertTrue(ParadoxReversal.start(p,p.getMainHandItem())&&calls[0]==1&&arrow.getOwner()==shooter&&arrow.getDeltaMovement().x==-1,"denied projectile is observed but not rewritten");}
        finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(deny);arrow.discard();shooter.discard();MiningObservations.forget(p);}
        h.succeed();
    }
    @GameTest(template="empty",batch="paradox_reversal_fireball")
    public static void nativeFireballAccelerationReversesWithVelocity(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.CRUCIBLE);var shooter=EntityType.BLAZE.create(h.getLevel());shooter.setPos(p.position().add(7,0,0));h.getLevel().addFreshEntity(shooter);
        var shot=EntityType.SMALL_FIREBALL.create(h.getLevel());shot.setOwner(shooter);shot.setPos(p.position().add(3,1,0));shot.setDeltaMovement(-1,0,0);shot.xPower=-.1;h.getLevel().addFreshEntity(shot);
        try{h.assertTrue(ParadoxReversal.start(p,p.getMainHandItem())&&shot.getOwner()==p&&shot.getDeltaMovement().x>0&&shot.xPower>0,"reversed fireball will not accelerate toward original victim on next tick");}
        finally{shot.discard();shooter.discard();MiningObservations.forget(p);}
        h.succeed();
    }
    @GameTest(template="empty",batch="paradox_reversal_partial_claim")
    public static void laterClaimMovingCasterCannotMakeAlreadyReturnedArrowFree(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.CRUCIBLE);var origin=p.position();var shooter=EntityType.SKELETON.create(h.getLevel());shooter.setPos(origin.add(7,0,0));h.getLevel().addFreshEntity(shooter);
        var first=new Arrow(h.getLevel(),shooter);first.setPos(origin.add(2,1,0));first.setDeltaMovement(-1,0,0);h.getLevel().addFreshEntity(first);
        var second=new Arrow(h.getLevel(),shooter);second.setPos(origin.add(4,1,0));second.setDeltaMovement(-1,0,0);h.getLevel().addFreshEntity(second);int[] moved={0};
        java.util.function.Consumer<io.github.santipdr.specialpickaxes.ability.AbilityUseEvent> move=e->{if(e.player==p&&e.target.equals(second.blockPosition())&&first.getOwner()==p){moved[0]++;p.setPos(origin.add(1,0,0));}};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,io.github.santipdr.specialpickaxes.ability.AbilityUseEvent.class,move);
        try{
            h.assertTrue(ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.CRUCIBLE)&&moved[0]==1&&first.getOwner()==p&&second.getOwner()==shooter,"first native arrow returned, second stopped by invalidated caster, activation paid");
            p.setPos(origin);h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.CRUCIBLE)&&second.getOwner()==shooter,"restored origin cannot bypass cooldown to reverse the rest");
        }finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(move);first.discard();second.discard();shooter.discard();MiningObservations.forget(p);}h.succeed();
    }
}
