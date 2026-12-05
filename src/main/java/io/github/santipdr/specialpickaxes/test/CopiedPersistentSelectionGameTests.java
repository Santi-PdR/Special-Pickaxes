package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import io.github.santipdr.specialpickaxes.network.RelicNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class CopiedPersistentSelectionGameTests {
    private static void select(GameTestHelper h,net.minecraft.server.level.ServerPlayer p,ArtifactKind replacement,java.util.function.BooleanSupplier active){
        var id=p.getMainHandItem().getTag().getUUID("controlIdentity");
        h.assertTrue(!RelicNetwork.acceptCopy(p,new RelicNetwork.CopyChoice(replacement,1,java.util.UUID.randomUUID()))&&active.getAsBoolean(),"wrong identity cannot stop active copied ability");
        h.assertTrue(RelicNetwork.acceptCopy(p,new RelicNetwork.CopyChoice(replacement,2,id))&&!active.getAsBoolean(),"accepted selection immediately stops persistent old ability: "+replacement);
    }
    private static void cleanup(net.minecraft.server.level.ServerPlayer p){DomainFields.stop(p);IcarianFlight.forget(p);ExodiumJudgment.stop(p);RelicNetwork.forget(p);MiningObservations.forget(p);}
    @GameTest(template="empty",batch="copy_selection_stasis_release")
    public static void allSelectionsReleaseCopiedStasisAndBoundaryImmediately(GameTestHelper h){
        int checked=0;
        for(var replacement:ArtifactKind.playableValues()){
            var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);var tool=p.getMainHandItem();tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.INTERREGNUM.id);
            try{
                h.assertTrue(DomainFields.start(p,tool,ArtifactKind.INTERREGNUM,p.blockPosition(),16,200)&&DomainFields.contains(p,p.blockPosition())&&DomainFields.remainingStasisTicks(p)>0,"copied field and boundary active");
                select(h,p,replacement,()->DomainFields.active(p));
                h.assertTrue(!DomainFields.contains(p,p.blockPosition())&&DomainFields.remainingStasisTicks(p)==0,"no stale containment or boundary lifetime after selection");checked++;
            }finally{cleanup(p);}
        }
        h.assertTrue(checked==13,"all selectable sources");h.succeed();
    }
    @GameTest(template="empty",batch="copy_selection_other_fields")
    public static void allSelectionsReleaseCopiedVeilAndGravityFields(GameTestHelper h){
        int checked=0;
        for(var source:java.util.List.of(ArtifactKind.EVENTIDE,ArtifactKind.CRUCIBLE))for(var replacement:ArtifactKind.playableValues()){
            var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);var tool=p.getMainHandItem();tool.getOrCreateTag().putString("copiedSkill",source.id);
            try{
                h.assertTrue(DomainFields.start(p,tool,source,p.blockPosition(),16,200),"copied persistent field starts: "+source);
                select(h,p,replacement,()->DomainFields.active(p));DomainFields.tick();
                h.assertTrue(!DomainFields.active(p)&&DomainFields.remainingStasisTicks(p)==0,"cancelled field never reappears on tick");checked++;
            }finally{cleanup(p);}
        }
        h.assertTrue(checked==26,"both remaining persistent field sources across all13destinations");h.succeed();
    }
    @GameTest(template="empty",batch="copy_selection_flight_landing")
    public static void allSelectionsStopCopiedThrustButPreserveLandingGuard(GameTestHelper h){
        int checked=0;
        for(var replacement:ArtifactKind.playableValues()){
            var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);var tool=p.getMainHandItem();tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.ICARUS.id);
            p.setPos(p.getX()+12288,h.getLevel().getMaxBuildHeight()-16,p.getZ()+12288);p.setOnGround(false);
            for(var at:BlockPos.betweenClosed(p.blockPosition().offset(-1,-1,-1),p.blockPosition().offset(1,5,1)))h.getLevel().setBlock(at,Blocks.AIR.defaultBlockState(),2);
            try{
                h.assertTrue(IcarianFlight.start(p,tool),"copied physical flight starts");IcarianFlight.tick();
                h.assertTrue(IcarianFlight.active(p)&&IcarianFlight.protectsFall(p),"flight established independent landing protection");
                select(h,p,replacement,()->IcarianFlight.active(p));
                h.assertTrue(IcarianFlight.protectsFall(p),"changing copy cannot discard airborne landing safety");checked++;
            }finally{cleanup(p);}
        }
        h.assertTrue(checked==13,"all selectable sources");h.succeed();
    }
    @GameTest(template="empty",batch="copy_selection_stellar_cancel")
    public static void allSelectionsCancelCopiedMarkWithoutDamagingTarget(GameTestHelper h){
        int checked=0;
        for(var replacement:ArtifactKind.playableValues()){
            var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);SeismicReworkGameTests.target(h,p);var tool=p.getMainHandItem();tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.EXODIUM.id);
            var mob=EntityType.ZOMBIE.create(h.getLevel());mob.setNoAi(true);mob.setNoGravity(true);mob.setPos(p.position().add(0,0,3));
            h.assertTrue(h.getLevel().addFreshEntity(mob),"indexed native target");p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,mob.getBoundingBox().getCenter());
            try{
                h.assertTrue(ExodiumJudgment.start(p,tool)&&mob.getHealth()==20,"copied mark starts before windup damage");
                select(h,p,replacement,()->ExodiumJudgment.active(p));ExodiumJudgment.tick();
                h.assertTrue(mob.getHealth()==20&&!WorkQueue.busy(p),"no damage or excavation on selection cancellation");checked++;
            }finally{mob.discard();cleanup(p);}
        }
        h.assertTrue(checked==13,"all selectable sources");h.succeed();
    }
    @GameTest(template="empty",batch="copy_selection_release_callback")
    public static void stasisReleaseCallbacksCannotRedirectOrReenterSelection(GameTestHelper h){
        for(int mutation=0;mutation<6;mutation++){
            var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);var tool=p.getMainHandItem();
            tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.INTERREGNUM.id);tool.getOrCreateTag().putInt("copiedMode",0);
            var id=tool.getTag().getUUID("controlIdentity");var origin=p.position();int selected=mutation;int[] calls={0};
            h.assertTrue(DomainFields.start(p,tool,ArtifactKind.INTERREGNUM,p.blockPosition(),16,200),"copied field starts");
            h.assertTrue(ArtifactPassives.grantCombatEffect(p,io.github.santipdr.specialpickaxes.SpecialPickaxes.DOMINION.get(),0,12),"native owned Dominion exists for release callback");
            java.util.function.Consumer<net.minecraftforge.event.entity.living.MobEffectEvent.Remove> change=e->{
                if(e.getEntity()!=p)return;calls[0]++;
                h.assertTrue(!RelicNetwork.acceptCopy(p,new RelicNetwork.CopyChoice(ArtifactKind.EVENTIDE,99,id)),"release callback cannot recursively select or consume its sequence");
                if(selected==0)p.setPos(origin.add(1,0,0));
                else if(selected==1)tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.CHOIR.id);
                else if(selected==2)tool.getOrCreateTag().putInt("copiedMode",1);
                else if(selected==4)p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,tool.copy());
                else if(selected==5)tool.getOrCreateTag().putUUID("controlIdentity",java.util.UUID.randomUUID());
            };
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,net.minecraftforge.event.entity.living.MobEffectEvent.Remove.class,change);
            try{
                boolean accepted=RelicNetwork.acceptCopy(p,new RelicNetwork.CopyChoice(ArtifactKind.PALIMPSEST,1,id));
                h.assertTrue(calls[0]==1&&accepted==(mutation==3)&&!DomainFields.active(p),"one native release, outer selection commits only unchanged context");
                if(mutation==0)h.assertTrue(p.position().equals(origin.add(1,0,0))&&tool.getTag().getString("copiedSkill").equals(ArtifactKind.INTERREGNUM.id),"external movement persists, no stale source write");
                if(mutation==1)h.assertTrue(tool.getTag().getString("copiedSkill").equals(ArtifactKind.CHOIR.id),"external source persists");
                if(mutation==2)h.assertTrue(tool.getTag().getString("copiedSkill").equals(ArtifactKind.INTERREGNUM.id)&&tool.getTag().getInt("copiedMode")==1,"external mode persists");
                if(mutation==3)h.assertTrue(tool.getTag().getString("copiedSkill").equals(ArtifactKind.PALIMPSEST.id),"unchanged release commits requested source");
                if(mutation==4){
                    h.assertTrue(p.getMainHandItem()!=tool&&p.getMainHandItem().getTag().getString("copiedSkill").equals(ArtifactKind.INTERREGNUM.id)&&tool.getTag().getString("copiedSkill").equals(ArtifactKind.INTERREGNUM.id),"equal replacement and detached old stack remain untouched");
                }
                if(mutation==5){
                    h.assertTrue(!tool.getTag().getUUID("controlIdentity").equals(id)&&tool.getTag().getString("copiedSkill").equals(ArtifactKind.INTERREGNUM.id),"external identity persists without stale source commit");
                }
                var currentIdentity=p.getMainHandItem().getTag().getUUID("controlIdentity");
                h.assertTrue(RelicNetwork.acceptCopy(p,new RelicNetwork.CopyChoice(ArtifactKind.HELLSPEC,2,currentIdentity)),"reentry guard clears and rejected nested sequence99 never starves next real choice2");
            }finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(change);cleanup(p);}
        }
        h.succeed();
    }

}
