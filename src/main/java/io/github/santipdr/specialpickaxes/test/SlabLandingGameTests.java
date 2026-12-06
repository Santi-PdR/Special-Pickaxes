package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class SlabLandingGameTests {
    @GameTest(template="empty",batch="safe_slab_footprint")
    public static void landingSupportAcceptsExactDrySlabTopsAndRejectsPartialFootprint(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.ICARUS);var base=p.blockPosition().above(40);var level=h.getLevel();
        var bottom=Blocks.STONE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE,SlabType.BOTTOM);
        for(var type:SlabType.values()){
            var state=bottom.setValue(SlabBlock.TYPE,type);level.setBlock(base,state,2);double top=base.getY()+(type==SlabType.BOTTOM?.5:1);
            var feet=new Vec3(base.getX()+.5,top,base.getZ()+.5);
            h.assertTrue(SafeLandingSupport.supported(p,feet),"exact dry slab top supports full player footprint: "+type);
            h.assertTrue(!SafeLandingSupport.supported(p,feet.add(0,.25,0)),"floating above collision top is not footing");
        }
        level.setBlock(base,bottom.setValue(SlabBlock.WATERLOGGED,true),2);
        h.assertTrue(!SafeLandingSupport.supported(p,new Vec3(base.getX()+.5,base.getY()+.5,base.getZ()+.5)),"waterlogged slab is not dry footing");
        level.setBlock(base,Blocks.STONE.defaultBlockState(),2);level.setBlock(base.east(),Blocks.AIR.defaultBlockState(),2);
        h.assertTrue(!SafeLandingSupport.supported(p,new Vec3(base.getX()+.95,base.getY()+1,base.getZ()+.5)),"one sturdy center block cannot authorize footprint hanging over gap");
        MiningObservations.forget(p);h.succeed();
    }
    @GameTest(template="empty",batch="axiom_slab_blink")
    public static void nativeAndCopiedAxiomBlinkOntoAllDrySlabTopsWithoutTerrainWrites(GameTestHelper h){
        int cases=0;
        for(var type:SlabType.values())for(boolean copy:new boolean[]{false,true}){
            var p=SeismicReworkGameTests.player(h,copy?ArtifactKind.WORLDBREAKER:ArtifactKind.AXIOM);var held=copy?ArtifactKind.WORLDBREAKER:ArtifactKind.AXIOM;
            p.setPos(p.getX(),h.getLevel().getMaxBuildHeight()-24,p.getZ());p.setYRot(0);p.setXRot(0);var base=p.blockPosition();
            var slab=Blocks.STONE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE,type);
            for(int z=0;z<=52;z++)for(int x=-1;x<=1;x++)for(int y=-2;y<=2;y++){
                var state=Blocks.AIR.defaultBlockState();
                if(y==-1&&(z==0||z>=20))state=z==0&&type!=SlabType.BOTTOM?Blocks.BEDROCK.defaultBlockState():slab;
                h.getLevel().setBlock(base.offset(x,y,z),state,2);
            }
            if(type==SlabType.BOTTOM)p.setPos(p.getX(),p.getY()-.5,p.getZ());
            var start=p.position();
            var tool=p.getMainHandItem();if(copy)tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.AXIOM.id);
            try{
                h.assertTrue(ArtifactSkills.use(p,tool,held),"real safe secondary accepts dry slab destination: "+type+" copy="+copy);
                double expected=start.y;
                h.assertTrue(Math.abs(p.getY()-expected)<1e-6&&p.position().distanceTo(start)>47&&p.position().distanceTo(start)<=48,"exact collision top within existing48block cap");
                h.assertTrue(SafeLandingSupport.supported(p,p.position())&&!WorkQueue.busy(p),"actual endpoint has full dry support, no excavation");
                h.assertTrue(h.getLevel().getBlockState(base.south(48).below()).equals(slab)&&h.getLevel().getBlockState(base.south(10).below()).isAir(),"slab and crossed gap remain untouched");cases++;
            }finally{MiningObservations.forget(p);}
        }
        h.assertTrue(cases==6,"three dry slab types, native and valid copy");h.succeed();
    }
    @GameTest(template="empty",batch="icarus_dry_slab_exit")
    public static void physicalIcarusAscentFindsHalfHeightSurfaceExitWithoutCreatingFooting(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.ICARUS);var level=h.getLevel();
        p.setPos(p.getX()+8192,level.getMaxBuildHeight()-40,p.getZ()+8192);var base=p.blockPosition();
        var slab=Blocks.STONE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE,SlabType.BOTTOM);
        for(var at:net.minecraft.core.BlockPos.betweenClosed(base.offset(-2,-1,-2),new net.minecraft.core.BlockPos(base.getX()+2,level.getMaxBuildHeight()-1,base.getZ()+2))){
            boolean roof=at.getY()>=base.getY()+4&&at.getY()<=base.getY()+8&&Math.abs(at.getX()-base.getX())<=1&&Math.abs(at.getZ()-base.getZ())<=1;
            var state=at.getY()<base.getY()?Blocks.BEDROCK.defaultBlockState():roof?at.getY()==base.getY()+8?slab:Blocks.STONE.defaultBlockState():Blocks.AIR.defaultBlockState();
            level.setBlock(at,state,2);PlayerPlacedBlocks.get(level).unmark(at);
        }
        long time=level.getGameTime();
        try{
            h.assertTrue(IcarianFlight.start(p,p.getMainHandItem()),"physical ascent below slab-topped roof starts");
            for(int tick=1;tick<180&&IcarianFlight.active(p);tick++){
                level.getServer().getWorldData().overworldData().setGameTime(time+tick);IcarianFlight.tick();
                if(IcarianFlight.active(p))p.move(net.minecraft.world.entity.MoverType.SELF,p.getDeltaMovement());
            }
            h.assertTrue(!IcarianFlight.active(p)&&Math.abs(p.getX()-(base.getX()+.5))+Math.abs(p.getZ()-(base.getZ()+.5))>.9,"real thrust exits laterally over existing half slab instead of stopping over shaft");
            h.assertTrue(level.getBlockState(base.above(8).south()).equals(slab)&&IcarianFlight.protectsFall(p),"existing slab untouched, independent landing guard retained");
        }finally{IcarianFlight.forget(p);MiningObservations.forget(p);level.getServer().getWorldData().overworldData().setGameTime(time);}
        h.succeed();
    }

    @GameTest(template="empty",batch="axiom_open_route_hazards")
    public static void witherRoseAndPortalAirspaceNeverBecomeSafeBlinkRoutes(GameTestHelper h){
        for(var hazard:java.util.List.of(Blocks.WITHER_ROSE,Blocks.NETHER_PORTAL,Blocks.END_PORTAL,Blocks.END_GATEWAY)){
            var p=SeismicReworkGameTests.player(h,ArtifactKind.AXIOM);p.setPos(p.getX(),h.getLevel().getMaxBuildHeight()-24,p.getZ());p.setYRot(0);p.setXRot(0);var base=p.blockPosition();var start=p.position();
            for(int z=0;z<=52;z++)for(int x=-1;x<=1;x++)for(int y=-1;y<=2;y++)
                h.getLevel().setBlock(base.offset(x,y,z),(y==-1&&(z==0||z>=20)?Blocks.BEDROCK:Blocks.AIR).defaultBlockState(),2);
            h.getLevel().setBlock(base.south(10),hazard.defaultBlockState(),2);
            try{
                h.assertTrue(SafeLandingSupport.hazardousBody(h.getLevel().getBlockState(base.south(10))),"fixture actually contains hazardous airspace");
                h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.AXIOM)&&p.position().equals(start)&&!ArtifactState.of(p,ArtifactKind.AXIOM).contains("alternateReady"),"no movement or cooldown through hazardous open route: "+hazard);
            }finally{h.getLevel().setBlock(base.south(10),Blocks.AIR.defaultBlockState(),2);MiningObservations.forget(p);}
        }
        h.succeed();
    }

    @GameTest(template="empty",batch="icarus_placed_slab_start")
    public static void nativeAndCopiedIcarusLaunchFromDryPlacedSlabWithoutMiningIt(GameTestHelper h){
        int cases=0;
        for(boolean copy:new boolean[]{false,true})for(int situation=0;situation<3;situation++){
            var held=copy?ArtifactKind.WORLDBREAKER:ArtifactKind.ICARUS;var p=SeismicReworkGameTests.player(h,held);var level=h.getLevel();
            p.setPos(p.getX()+4096,level.getMaxBuildHeight()-20+.5,p.getZ()+4096);p.setOnGround(false);var base=p.blockPosition();
            for(var at:net.minecraft.core.BlockPos.betweenClosed(base.offset(-1,0,-1),base.offset(1,6,1))){level.setBlock(at,Blocks.AIR.defaultBlockState(),2);PlayerPlacedBlocks.get(level).unmark(at);}
            var slab=Blocks.STONE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE,SlabType.BOTTOM).setValue(SlabBlock.WATERLOGGED,situation==1);
            level.setBlock(base,slab,2);PlayerPlacedBlocks.get(level).mark(base);
            var ceiling=base.above(2);if(situation==2){level.setBlock(ceiling,Blocks.STONE.defaultBlockState(),2);PlayerPlacedBlocks.get(level).mark(ceiling);}
            var tool=p.getMainHandItem();if(copy)tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.ICARUS.id);tool.getOrCreateTag().putBoolean("materialPouchEnabled",true);
            long time=level.getGameTime();
            try{
                var before=tool.save(new net.minecraft.nbt.CompoundTag());boolean accepted=ArtifactSkills.use(p,tool,held);
                h.assertTrue(accepted==(situation==0),"only dry support below body is exempt; waterlogged slab/placed overhead still reject");
                if(accepted){level.getServer().getWorldData().overworldData().setGameTime(time+1);IcarianFlight.tick();h.assertTrue(IcarianFlight.active(p)&&p.getDeltaMovement().y>0&&IcarianFlight.protectsFall(p),"real first ascent step begins above placed bottom slab");}
                else h.assertTrue(tool.save(new net.minecraft.nbt.CompoundTag()).equals(before)&&!ArtifactState.of(p,held).contains("alternateReady"),"blocked launch costs no durability or secondary cooldown");
                h.assertTrue(level.getBlockState(base).equals(slab)&&PlayerPlacedBlocks.get(level).contains(base)&&PickaxePouch.types(tool)==0,"launch never mines footing or erases its placed provenance");cases++;
            }finally{IcarianFlight.forget(p);MiningObservations.forget(p);PlayerPlacedBlocks.get(level).unmark(base);PlayerPlacedBlocks.get(level).unmark(ceiling);level.getServer().getWorldData().overworldData().setGameTime(time);}
        }
        h.assertTrue(cases==6,"native/copy × dry support/waterlogged/placed overhead");h.succeed();
    }

}
