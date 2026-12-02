package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class WorldloomCausewayGameTests {
    private static net.minecraft.core.BlockPos fixture(GameTestHelper h,net.minecraft.server.level.ServerPlayer p){
        p.setPos(p.position().add(0,40,0));var first=p.blockPosition().below().relative(p.getDirection());
        for(int d=0;d<8;d++)for(int y=0;y<=2;y++)h.getLevel().setBlock(first.relative(p.getDirection(),d).above(y),Blocks.AIR.defaultBlockState(),2);
        return first;
    }
    @GameTest(template="empty",batch="worldloom_causeway_gravity")
    public static void fallingMaterialCannotBecomeAnUnsafePaidBridge(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDLOOM);var first=fixture(h,p);
        p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Blocks.GRAVEL,8));
        h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.WORLDLOOM)&&!WorkQueue.busy(p)&&p.getOffhandItem().getCount()==8&&h.getLevel().getBlockState(first).isAir()&&!ArtifactState.of(p,ArtifactKind.WORLDLOOM).contains("alternateReady"),"gravity material rejected before payment, placement or cooldown");
        MiningObservations.forget(p);h.succeed();
    }
    @GameTest(template="empty",batch="worldloom_causeway_copy")
    public static void worldbreakerCopiesPaidConstructionNotAnotherExcavation(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);var first=fixture(h,p);var tool=p.getMainHandItem();
        tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.WORLDLOOM.id);
        p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Blocks.COBBLESTONE,3));
        try{
            h.assertTrue(ArtifactSkills.use(p,tool,ArtifactKind.WORLDBREAKER),"copied secondary builds without ray target");
            for(int i=0;i<100&&WorkQueue.busy(p);i++)WorkQueue.tick();
            h.assertTrue(!WorkQueue.busy(p)&&p.getOffhandItem().isEmpty(),"three placements paid exactly, no free tail");
            for(int i=0;i<3;i++)h.assertTrue(h.getLevel().getBlockState(first.relative(p.getDirection(),i)).is(Blocks.COBBLESTONE),"copy places real floor");
            h.assertTrue(h.getLevel().getBlockState(first.relative(p.getDirection(),3)).isAir(),"construction stops at exhausted offhand");
        }finally{WorkQueue.cancel(p);MiningObservations.forget(p);}
        h.succeed();
    }
    @GameTest(template="empty",batch="worldloom_causeway_callback")
    public static void claimCallbackCannotReenterOrMoveCasterAndScheduleStaleFloor(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDLOOM);var first=fixture(h,p);p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Blocks.COBBLESTONE,8));int[] calls={0};
        java.util.function.Consumer<io.github.santipdr.specialpickaxes.ability.AbilityUseEvent> move=event->{if(event.player==p){calls[0]++;h.assertTrue(!WorldloomCauseway.start(p,p.getMainHandItem()),"nested construction denied");p.setPos(p.position().add(1,0,0));}};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL,false,io.github.santipdr.specialpickaxes.ability.AbilityUseEvent.class,move);
        try{h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.WORLDLOOM)&&calls[0]==1&&!WorkQueue.busy(p)&&p.getOffhandItem().getCount()==8&&h.getLevel().getBlockState(first).isAir(),"moved caster spends no blocks or cooldown and starts no stale placement");}
        finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(move);WorkQueue.cancel(p);MiningObservations.forget(p);}
        h.succeed();
    }
    @GameTest(template="empty",batch="worldloom_causeway_callback_retag")
    public static void copiedCausewayRetagDuringPermissionOrPlacementCannotCommit(GameTestHelper h){
        int checked=0;
        for(boolean placement:new boolean[]{false,true})for(boolean mode:new boolean[]{false,true}){
            var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);var first=fixture(h,p);var tool=p.getMainHandItem();
            tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.WORLDLOOM.id);
            tool.getOrCreateTag().putInt("copiedMode",0);
            p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Blocks.COBBLESTONE,8));
            h.assertTrue(ArtifactSkills.use(p,tool,ArtifactKind.WORLDBREAKER),"copied construction queued before mutation");
            int[] calls={0};Runnable retag=()->{
                calls[0]++;
                if(mode)tool.getOrCreateTag().putInt("copiedMode",1);
                else tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.HELLSPEC.id);
            };
            java.util.function.Consumer<io.github.santipdr.specialpickaxes.ability.AbilityUseEvent> claim=e->{if(!placement&&e.player==p&&e.target.equals(first))retag.run();};
            java.util.function.Consumer<net.minecraftforge.event.level.BlockEvent.EntityPlaceEvent> place=e->{if(placement&&e.getEntity()==p&&e.getPos().equals(first))retag.run();};
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,io.github.santipdr.specialpickaxes.ability.AbilityUseEvent.class,claim);
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,net.minecraftforge.event.level.BlockEvent.EntityPlaceEvent.class,place);
            try{
                for(int n=0;n<20&&WorkQueue.busy(p);n++)WorkQueue.tick();
                h.assertTrue(calls[0]==1&&!WorkQueue.busy(p),"exact callback boundary reached and stale copy stops");
                h.assertTrue(h.getLevel().getBlockState(first).isAir()&&p.getOffhandItem().getCount()==8,"no placement or payment survives source/mode mutation");
                h.assertTrue(tool.getTag().getInt("copiedMode")== (mode?1:0),"external mode mutation is not rolled back");
                h.assertTrue(tool.getTag().getString("copiedSkill").equals(mode?ArtifactKind.WORLDLOOM.id:ArtifactKind.HELLSPEC.id),"external source mutation is not overwritten");
                checked++;
            }finally{
                net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(claim);net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(place);
                WorkQueue.cancel(p);MiningObservations.forget(p);
            }
        }
        h.assertTrue(checked==4,"source/mode changes across claim/place callbacks");h.succeed();
    }

}
