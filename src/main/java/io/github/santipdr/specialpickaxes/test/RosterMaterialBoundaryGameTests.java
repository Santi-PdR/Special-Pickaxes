package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

/** Shared native transaction boundary, not a substitute for each primary's geometry/control tests. */
@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class RosterMaterialBoundaryGameTests {
    @GameTest(template="empty",batch="roster_material_boundary")
    public static void everyRedesignedSourceAndValidCopyKeepsMaterialAndBarrierContract(GameTestHelper h){
        int profiles=0,accepted=0,rejected=0;
        var materials=java.util.List.of(Blocks.SANDSTONE,Blocks.RED_SANDSTONE,Blocks.TERRACOTTA,Blocks.RED_TERRACOTTA);
        var barriers=java.util.List.of(Blocks.WATER,Blocks.LAVA,Blocks.BEDROCK,Blocks.CHEST);
        for(var source:ArtifactKind.playableValues()){
            if(!SignatureExcavation.handles(source))continue;
            for(boolean copy:new boolean[]{false,true}){
                if(copy&&source==ArtifactKind.WORLDBREAKER)continue;
                var p=SeismicReworkGameTests.player(h,copy?ArtifactKind.WORLDBREAKER:source);
                var at=SeismicReworkGameTests.target(h,p);var tool=p.getMainHandItem();
                if(copy)tool.getOrCreateTag().putString("copiedSkill",source.id);
                tool.getOrCreateTag().putBoolean("materialPouchEnabled",true);
                tool.enchant(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH,1);
                try{
                    for(var block:materials){
                        var state=block.defaultBlockState();h.getLevel().setBlock(at,state,2);PlayerPlacedBlocks.get(h.getLevel()).unmark(at);
                        h.assertTrue(WorldSafety.mine(p,tool,source,at,state),"native material accepted: "+source+" copy="+copy+" block="+block);
                        var out=PickaxePouch.extract(tool,0,64);
                        h.assertTrue(h.getLevel().getBlockState(at).isAir()&&out.is(block.asItem())&&out.getCount()==1&&PickaxePouch.types(tool)==0,"exact native silk loot and single withdrawal");
                        accepted++;
                    }
                    for(var block:barriers){
                        var state=block.defaultBlockState();h.getLevel().setBlock(at,state,2);var before=tool.save(new net.minecraft.nbt.CompoundTag());
                        h.assertTrue(!WorldSafety.mine(p,tool,source,at,state),"barrier rejected: "+source+" copy="+copy+" block="+block);
                        h.assertTrue(h.getLevel().getBlockState(at)==state&&tool.save(new net.minecraft.nbt.CompoundTag()).equals(before),"barrier and complete tool storage/wear unchanged");
                        rejected++;
                    }
                    h.assertTrue(h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new net.minecraft.world.phys.AABB(at).inflate(2)).isEmpty(),"no native duplicate or barrier loot");
                    profiles++;
                }finally{h.getLevel().setBlock(at,Blocks.AIR.defaultBlockState(),2);WorkQueue.cancel(p);MiningObservations.forget(p);}
            }
        }
        h.assertTrue(profiles==21&&accepted==84&&rejected==84,"all eleven native and ten valid copies, four materials and four barriers");
        com.mojang.logging.LogUtils.getLogger().info("ROSTER_MATERIAL_BOUNDARY profiles={} accepted={} rejected={} world_duplicates=0",profiles,accepted,rejected);
        h.succeed();
    }
}
