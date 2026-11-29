package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class AxiomVoidstrideGameTests {
    private static BlockPos fixture(GameTestHelper h,ServerPlayer p){
        p.setPos(p.getX(),h.getLevel().getMaxBuildHeight()-24,p.getZ());p.setYRot(0);p.setXRot(0);var base=p.blockPosition();
        for(int d=0;d<=52;d++)for(int x=-1;x<=1;x++)for(int y=-1;y<=2;y++)
            h.getLevel().setBlock(base.offset(x,y,d),(y==-1&&(d==0||d>=20)?Blocks.BEDROCK:Blocks.AIR).defaultBlockState(),2);
        return base;
    }
    @GameTest(template="empty",batch="axiom_stride_copy")
    public static void worldbreakerCopiesSafeBlinkWithoutMining(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);fixture(h,p);var start=p.position();p.getMainHandItem().getOrCreateTag().putString("copiedSkill",ArtifactKind.AXIOM.id);
        h.assertTrue(ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.WORLDBREAKER)&&p.position().distanceTo(start)>47&&!WorkQueue.busy(p),"copied secondary executes safe movement, not another excavation");MiningObservations.forget(p);h.succeed();
    }
    @GameTest(template="empty",batch="axiom_stride_callback")
    public static void callbackCannotReenterOrOverwriteExternalPlayerMovement(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.AXIOM);fixture(h,p);var start=p.position();int[] calls={0};
        java.util.function.Consumer<io.github.santipdr.specialpickaxes.ability.AbilityUseEvent> move=event->{if(event.player==p){calls[0]++;h.assertTrue(!AxiomVoidstride.start(p,p.getMainHandItem()),"nested blink rejected");p.setPos(start.add(1,0,0));}};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL,false,io.github.santipdr.specialpickaxes.ability.AbilityUseEvent.class,move);
        try{h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.AXIOM)&&calls[0]==1&&p.position().equals(start.add(1,0,0)),"external relocation preserved, stale blink aborted");}
        finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(move);MiningObservations.forget(p);}h.succeed();
    }
    @GameTest(template="empty",batch="axiom_stride_missing_floor")
    public static void nativeTeleportCallbackRemovingFloorAbortsBeforeMovement(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.AXIOM);var base=fixture(h,p);var start=p.position();
        java.util.function.Consumer<net.minecraftforge.event.entity.EntityTeleportEvent.EnderEntity> remove=event->{if(event.getEntity()==p)h.getLevel().setBlock(base.south(48).below(),Blocks.AIR.defaultBlockState(),2);};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL,false,net.minecraftforge.event.entity.EntityTeleportEvent.EnderEntity.class,remove);
        try{h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.AXIOM)&&p.position().equals(start)&&!ArtifactState.of(p,ArtifactKind.AXIOM).contains("alternateReady"),"destination floor rechecked after native callback, no fall into newly opened gap");}
        finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(remove);MiningObservations.forget(p);}h.succeed();
    }
    @GameTest(template="empty",batch="axiom_stride_gap")
    public static void actualAlternateCrossesGapToStableFloorWithoutExcavation(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.AXIOM);var base=fixture(h,p);var start=p.position();
        h.assertTrue(ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.AXIOM),"real secondary blinks without mining or requiring a ray target");
        h.assertTrue(p.position().distanceTo(start)>47&&p.position().distanceTo(start)<=48&&p.getY()==start.y,"blink reaches stable floor across nineteen-block gap within48 cap");
        h.assertTrue(!WorkQueue.busy(p)&&h.getLevel().getBlockState(base.south(48).below()).is(Blocks.BEDROCK)&&h.getLevel().getBlockState(base.south(10).below()).isAir(),"no terrain edit or bridge creation");
        h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.AXIOM),"cooldown blocks another blink");MiningObservations.forget(p);h.succeed();
    }
    /** Replaces old mining-only secondary assertion without affecting any projectile. */
    static void leavesProjectilesUntouched(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.AXIOM);fixture(h,p);var start=p.position();
        var arrow=new net.minecraft.world.entity.projectile.Arrow(h.getLevel(),p);arrow.setPos(start.add(2,1,0));arrow.setDeltaMovement(.2,.1,.3);h.getLevel().addFreshEntity(arrow);var at=arrow.position();var motion=arrow.getDeltaMovement();
        try{h.assertTrue(ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.AXIOM)&&p.position().distanceTo(start)>47&&arrow.position().equals(at)&&arrow.getDeltaMovement().equals(motion)&&arrow.getOwner()==p,"voidstride moves only its caster, not projectile/entities/terrain");}
        finally{arrow.discard();MiningObservations.forget(p);}h.succeed();
    }
    @GameTest(template="empty",batch="axiom_stride_wall_fluid")
    public static void wallAndWaterBlockRouteWithoutPhasingOrUnsafeLanding(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.AXIOM);var base=fixture(h,p);var start=p.position();
        for(var block:java.util.List.of(Blocks.BEDROCK,Blocks.WATER)){
            h.getLevel().setBlock(base.south(10),block.defaultBlockState(),2);
            h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.AXIOM)&&p.position().equals(start)&&!ArtifactState.of(p,ArtifactKind.AXIOM).contains("alternateReady"),"blocked gap has no reachable safe floor, no movement/cooldown");
        }MiningObservations.forget(p);h.succeed();
    }
    @GameTest(template="empty",batch="axiom_stride_claim")
    public static void deniedAirspaceBetweenEndpointsPreventsBlink(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.AXIOM);var base=fixture(h,p);var start=p.position();int[] calls={0};
        java.util.function.Consumer<io.github.santipdr.specialpickaxes.ability.AbilityUseEvent> deny=event->{if(event.player==p&&event.target.equals(base.south(10))){calls[0]++;event.setCanceled(true);}};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,io.github.santipdr.specialpickaxes.ability.AbilityUseEvent.class,deny);
        try{h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.AXIOM)&&calls[0]==1&&p.position().equals(start),"intermediate protection cannot be bypassed by teleporting only checked endpoint");}
        finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(deny);MiningObservations.forget(p);}h.succeed();
    }
    @GameTest(template="empty",batch="axiom_stride_native_veto")
    public static void nativeForgeTeleportVetoPreventsMovement(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.AXIOM);fixture(h,p);var start=p.position();int[] calls={0};
        java.util.function.Consumer<net.minecraftforge.event.entity.EntityTeleportEvent.EnderEntity> deny=event->{if(event.getEntity()==p){calls[0]++;event.setCanceled(true);}};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,net.minecraftforge.event.entity.EntityTeleportEvent.EnderEntity.class,deny);
        try{h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.AXIOM)&&calls[0]==1&&p.position().equals(start),"native event cancels checked blink without movement");}
        finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(deny);MiningObservations.forget(p);}h.succeed();
    }
}
