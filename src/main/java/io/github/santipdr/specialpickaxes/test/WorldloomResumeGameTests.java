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
    @GameTest(template="empty",batch="worldloom_resume_stairs")
    public static void exactOrientedStairRunsResumeInEveryDirectionAndSlope(GameTestHelper h){
        int cases=0;
        for(boolean copy:new boolean[]{false,true})for(var facing:net.minecraft.core.Direction.Plane.HORIZONTAL)for(int slope:new int[]{-1,1}){
            var held=copy?ArtifactKind.WORLDBREAKER:ArtifactKind.WORLDLOOM;var p=SeismicReworkGameTests.player(h,held);p.setPos(p.getX()+8192,h.getLevel().getMaxBuildHeight()-32,p.getZ()+8192);
            p.setYRot(facing.toYRot());p.setXRot(slope<0?60:0);var floor=p.blockPosition().below();
            var stair=Blocks.STONE_STAIRS.defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING,slope>0?facing:facing.getOpposite());
            for(int depth=1;depth<=4;depth++){
                var cell=BridgeDesign.cell(floor,facing,depth,slope);
                for(int y=0;y<=2;y++){h.getLevel().setBlock(cell.above(y),Blocks.AIR.defaultBlockState(),2);PlayerPlacedBlocks.get(h.getLevel()).unmark(cell.above(y));}
                h.getLevel().setBlock(cell,(depth<=2?stair:depth==4?Blocks.BEDROCK.defaultBlockState():Blocks.AIR.defaultBlockState()),2);
            }
            var tool=p.getMainHandItem();if(copy)tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.WORLDLOOM.id);p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Blocks.STONE_STAIRS,1));
            try{
                h.assertTrue(ArtifactSkills.use(p,tool,held),"same oriented stair run resumes: "+facing+" slope="+slope);
                for(int tick=0;tick<100&&WorkQueue.busy(p);tick++)WorkQueue.tick();
                h.assertTrue(!WorkQueue.busy(p)&&p.getOffhandItem().isEmpty(),"only one missing stair paid");
                for(int depth=1;depth<=3;depth++)h.assertTrue(h.getLevel().getBlockState(BridgeDesign.cell(floor,facing,depth,slope))==stair,"existing and new stair keep exact orientation and geometry");
                h.assertTrue(h.getLevel().getBlockState(BridgeDesign.cell(floor,facing,4,slope)).is(Blocks.BEDROCK),"end barrier preserved");cases++;
            }finally{WorkQueue.cancel(p);MiningObservations.forget(p);}
        }
        h.assertTrue(cases==16,"native/copy × four directions × up/down");h.succeed();
    }
    @GameTest(template="empty",batch="worldloom_resume_callback")
    public static void permissionOnReusedSpanCannotCommitMovedRetaggedOrReplacedContext(GameTestHelper h){
        for(int mutation=0;mutation<7;mutation++){
            var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);var floor=fixture(h,p,false);var first=BridgeDesign.cell(floor,p.getDirection(),1,0);var tool=p.getMainHandItem();var origin=p.position();
            tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.WORLDLOOM.id);tool.getOrCreateTag().putInt("copiedMode",0);
            var existing=mutation==6?Blocks.STONE_STAIRS.defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING,p.getDirection()):Blocks.COBBLESTONE.defaultBlockState();
            h.getLevel().setBlock(first,existing,2);
            var input=new ItemStack(existing.getBlock(),8);p.setItemInHand(InteractionHand.OFF_HAND,input);int selected=mutation;int[] calls={0};
            java.util.function.Consumer<io.github.santipdr.specialpickaxes.ability.AbilityUseEvent> change=e->{if(e.player==p&&e.target.equals(first)){
                calls[0]++;h.assertTrue(!WorldloomCauseway.start(p,tool),"reused-span callback cannot reenter planner");
                if(selected==0)tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.HELLSPEC.id);
                else if(selected==1)tool.getOrCreateTag().putInt("copiedMode",1);
                else if(selected==2)p.setPos(origin.add(1,0,0));
                else if(selected==3)p.setItemInHand(InteractionHand.OFF_HAND,input.copy());
                else if(selected==4)p.setYRot(p.getYRot()+90);
                else if(selected==5)p.setShiftKeyDown(true);
                else p.setXRot(60);
            }};
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.HIGHEST,false,io.github.santipdr.specialpickaxes.ability.AbilityUseEvent.class,change);
            try{
                h.assertTrue(!ArtifactSkills.use(p,tool,ArtifactKind.WORLDBREAKER)&&calls[0]==1&&!WorkQueue.busy(p),"reused-span callback mutation aborts whole activation");
                h.assertTrue(input.getCount()==8&&p.getOffhandItem().getCount()==8&&!ArtifactState.of(p,ArtifactKind.WORLDBREAKER).contains("alternateReady"),"no payment or cooldown on rejected stale plan");
                h.assertTrue(h.getLevel().getBlockState(first)==existing&&h.getLevel().getBlockState(first.south()).isAir(),"existing span intact, no newly scheduled floor");
                if(mutation==0)h.assertTrue(tool.getTag().getString("copiedSkill").equals(ArtifactKind.HELLSPEC.id),"external source kept");
                if(mutation==1)h.assertTrue(tool.getTag().getInt("copiedMode")==1,"external mode kept");
                if(mutation==2)h.assertTrue(p.position().equals(origin.add(1,0,0)),"external movement kept");
                if(mutation==3)h.assertTrue(p.getOffhandItem()!=input,"equal replacement stays external");
                if(mutation==4)h.assertTrue(p.getDirection()!=net.minecraft.core.Direction.SOUTH,"external facing kept");
                if(mutation==5)h.assertTrue(p.isShiftKeyDown(),"external width intent kept");
                if(mutation==6)h.assertTrue(p.getXRot()==60,"external slope intent kept");
            }finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(change);WorkQueue.cancel(p);MiningObservations.forget(p);}
        }
        h.succeed();
    }

}
