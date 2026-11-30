package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class ExodiumJudgmentGameTests {
    @GameTest(template="empty",batch="stellar_no_target")
    public static void noHostileMeansNoChargeOrExcavation(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.EXODIUM);var at=SeismicReworkGameTests.target(h,p);
        try{h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.EXODIUM)&&!ExodiumJudgment.active(p)&&!WorkQueue.busy(p)&&!ArtifactState.of(p,ArtifactKind.EXODIUM).contains("alternateReady")&&h.getLevel().getBlockState(at).is(Blocks.STONE),"stone is not a combat target and costs no cooldown");}
        finally{MiningObservations.forget(p);}h.succeed();
    }
    @GameTest(template="empty",batch="stellar_native",timeoutTicks=60)
    public static void realSecondaryHitsOnlyMarkedHostileAfterWindup(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.EXODIUM);var at=SeismicReworkGameTests.target(h,p);
        var mob=EntityType.ZOMBIE.create(h.getLevel());mob.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_HELMET));mob.setNoAi(true);mob.setNoGravity(true);mob.setPos(p.position().add(0,0,3));h.getLevel().addFreshEntity(mob);
        p.lookAt(EntityAnchorArgument.Anchor.EYES,mob.getBoundingBox().getCenter());
        h.assertTrue(ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.EXODIUM)&&ExodiumJudgment.active(p)&&mob.getHealth()==20,"secondary marks without instant damage");
        h.runAfterDelay(15,()->{try{h.assertTrue(!ExodiumJudgment.active(p)&&!mob.isAlive()&&!WorkQueue.busy(p)&&h.getLevel().getBlockState(at).is(Blocks.STONE),"one native lethal strike, no mining");}finally{mob.discard();ExodiumJudgment.stop(p);MiningObservations.forget(p);}h.succeed();});
    }
    @GameTest(template="empty",batch="stellar_cancel",timeoutTicks=60)
    public static void switchingToolCancelsPendingStrike(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.EXODIUM);SeismicReworkGameTests.target(h,p);
        var mob=EntityType.ZOMBIE.create(h.getLevel());mob.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_HELMET));mob.setNoAi(true);mob.setNoGravity(true);mob.setPos(p.position().add(0,0,3));h.getLevel().addFreshEntity(mob);p.lookAt(EntityAnchorArgument.Anchor.EYES,mob.getBoundingBox().getCenter());
        h.assertTrue(ExodiumJudgment.start(p,p.getMainHandItem()),"mark starts");p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,net.minecraft.world.item.ItemStack.EMPTY);
        h.runAfterDelay(15,()->{try{h.assertTrue(!ExodiumJudgment.active(p)&&mob.getHealth()==20,"tool change invalidates delayed hit");}finally{mob.discard();ExodiumJudgment.stop(p);MiningObservations.forget(p);}h.succeed();});
    }
    @GameTest(template="empty",batch="stellar_claim")
    public static void deniedTargetCannotReenterOrConsumeCooldown(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.EXODIUM);SeismicReworkGameTests.target(h,p);
        var mob=EntityType.ZOMBIE.create(h.getLevel());mob.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_HELMET));mob.setNoAi(true);mob.setNoGravity(true);mob.setPos(p.position().add(0,0,3));h.getLevel().addFreshEntity(mob);p.lookAt(EntityAnchorArgument.Anchor.EYES,mob.getBoundingBox().getCenter());int[] calls={0};
        java.util.function.Consumer<io.github.santipdr.specialpickaxes.ability.AbilityUseEvent> deny=e->{if(e.player==p){h.assertTrue(!ExodiumJudgment.start(p,p.getMainHandItem()),"permission recursion blocked");if(e.target.equals(mob.blockPosition())){calls[0]++;e.setCanceled(true);}}};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,io.github.santipdr.specialpickaxes.ability.AbilityUseEvent.class,deny);
        try{h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.EXODIUM)&&calls[0]==1&&!ExodiumJudgment.active(p)&&mob.getHealth()==20&&!ArtifactState.of(p,ArtifactKind.EXODIUM).contains("alternateReady"),"denied target is unchanged and uncharged");}
        finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(deny);mob.discard();ExodiumJudgment.stop(p);MiningObservations.forget(p);}h.succeed();
    }
}
