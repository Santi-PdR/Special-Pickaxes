package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class WorldloomResumeGameTests {
    private static BlockPos fixture(GameTestHelper h,net.minecraft.server.level.ServerPlayer p,boolean wide){
        p.setPos(p.getX()+4096,h.getLevel().getMaxBuildHeight()-24,p.getZ()+4096);p.setYRot(0);p.setXRot(0);p.setShiftKeyDown(wide);var floor=p.blockPosition().below();
        for(int depth=1;depth<=4;depth++)for(var at:BridgeDesign.row(floor,p.getDirection(),depth,0,true))for(int y=0;y<=2;y++){
            h.getLevel().setBlock(at.above(y),Blocks.AIR.defaultBlockState(),2);PlayerPlacedBlocks.get(h.getLevel()).unmark(at.above(y));
        }
        h.getLevel().setBlock(BridgeDesign.cell(floor,p.getDirection(),4,0),Blocks.BEDROCK.defaultBlockState(),2);
        return floor;
    }
    @GameTest(template="empty",batch="worldloom_resume_exact_road")
    public static void nativeAndCopiedRoadResumePaysOnlyMissingCellsInNarrowAndWideRows(GameTestHelper h){
        int cases=0;
        for(boolean copy:new boolean[]{false,true})for(boolean wide:new boolean[]{false,true}){
            var held=copy?ArtifactKind.WORLDBREAKER:ArtifactKind.WORLDLOOM;var p=SeismicReworkGameTests.player(h,held);var floor=fixture(h,p,wide);var tool=p.getMainHandItem();
            if(copy)tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.WORLDLOOM.id);
            var preserved=new java.util.ArrayList<BlockPos>();
            for(var at:BridgeDesign.row(floor,p.getDirection(),1,0,wide)){h.getLevel().setBlock(at,Blocks.COBBLESTONE.defaultBlockState(),2);PlayerPlacedBlocks.get(h.getLevel()).mark(at);preserved.add(at);}
            var center=BridgeDesign.cell(floor,p.getDirection(),2,0);h.getLevel().setBlock(center,Blocks.COBBLESTONE.defaultBlockState(),2);PlayerPlacedBlocks.get(h.getLevel()).mark(center);preserved.add(center);
            int missing=wide?5:1;p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Blocks.COBBLESTONE,missing));int[] placed={0};
            java.util.function.Consumer<net.minecraftforge.event.level.BlockEvent.EntityPlaceEvent> count=e->{if(e.getEntity()==p)placed[0]++;};
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL,false,net.minecraftforge.event.level.BlockEvent.EntityPlaceEvent.class,count);
            try{
                h.assertTrue(ArtifactSkills.use(p,tool,held)&&WorkQueue.busy(p),"real road resumes past matching existing span");
                for(int tick=0;tick<100&&WorkQueue.busy(p);tick++)WorkQueue.tick();
                h.assertTrue(!WorkQueue.busy(p)&&p.getOffhandItem().isEmpty()&&placed[0]==missing,"only missing cells incur native placement and exact payment");
                for(int depth=1;depth<=3;depth++)for(var at:BridgeDesign.row(floor,p.getDirection(),depth,0,wide))h.assertTrue(h.getLevel().getBlockState(at).is(Blocks.COBBLESTONE),"complete contiguous road through planned range");
                for(var at:preserved)h.assertTrue(PlayerPlacedBlocks.get(h.getLevel()).contains(at),"existing placed provenance never cleared");
                h.assertTrue(h.getLevel().getBlockState(BridgeDesign.cell(floor,p.getDirection(),4,0)).is(Blocks.BEDROCK),"different material still terminates the road");cases++;
            }finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(count);WorkQueue.cancel(p);MiningObservations.forget(p);for(var at:preserved)PlayerPlacedBlocks.get(h.getLevel()).unmark(at);}
        }
        h.assertTrue(cases==4,"native/copy × narrow/wide");h.succeed();
    }
    @GameTest(template="empty",batch="worldloom_resume_claim")
    public static void deniedExistingSpanPreventsBuildingPastItWithoutCharging(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDLOOM);var floor=fixture(h,p,false);var first=BridgeDesign.cell(floor,p.getDirection(),1,0);
        h.getLevel().setBlock(first,Blocks.COBBLESTONE.defaultBlockState(),2);p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Blocks.COBBLESTONE,8));int[] calls={0};
        java.util.function.Consumer<io.github.santipdr.specialpickaxes.ability.AbilityUseEvent> deny=e->{if(e.player==p&&e.target.equals(first)){calls[0]++;e.setCanceled(true);}};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,io.github.santipdr.specialpickaxes.ability.AbilityUseEvent.class,deny);
        try{
            h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.WORLDLOOM)&&calls[0]==1&&!WorkQueue.busy(p),"cannot plan through denied existing floor");
            h.assertTrue(p.getOffhandItem().getCount()==8&&h.getLevel().getBlockState(first.south()).isAir()&&!ArtifactState.of(p,ArtifactKind.WORLDLOOM).contains("alternateReady"),"no payment, placement or cooldown past denied span");
        }finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(deny);WorkQueue.cancel(p);MiningObservations.forget(p);}
        h.succeed();
    }
}
