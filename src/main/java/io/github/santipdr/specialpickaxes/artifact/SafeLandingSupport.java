package io.github.santipdr.specialpickaxes.artifact;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;

/** Existing dry full-width footing only: full blocks and exact slab tops, never generated terrain. */
public final class SafeLandingSupport {
    private SafeLandingSupport(){}
    public static boolean hazardousBody(net.minecraft.world.level.block.state.BlockState state){
        return state.is(net.minecraft.tags.BlockTags.FIRE)||state.is(Blocks.POWDER_SNOW)||state.is(Blocks.SWEET_BERRY_BUSH)
                ||state.is(Blocks.WITHER_ROSE)||state.is(Blocks.MAGMA_BLOCK)||state.is(Blocks.CACTUS)
                ||state.is(Blocks.CAMPFIRE)||state.is(Blocks.SOUL_CAMPFIRE)
                ||state.is(Blocks.NETHER_PORTAL)||state.is(Blocks.END_PORTAL)||state.is(Blocks.END_GATEWAY);
    }
    /** A dry bottom slab beneath the feet shares the body's block cell but never intersects it. */
    public static boolean belowBody(net.minecraft.world.level.block.state.BlockState state,BlockPos at,double feetY){
        return state.getBlock() instanceof SlabBlock&&state.getValue(SlabBlock.TYPE)==SlabType.BOTTOM
                &&state.getFluidState().isEmpty()&&at.getY()+.5<=feetY+1.0e-6;
    }
    public static int floorY(Vec3 feet){return (int)Math.floor(feet.y-1.0e-6);}
    public static boolean supported(ServerPlayer player,Vec3 feet){
        var level=player.serverLevel();var box=player.getBoundingBox().move(feet.subtract(player.position()));int y=floorY(feet);
        for(var at:BlockPos.betweenClosed(BlockPos.containing(box.minX,y,box.minZ),BlockPos.containing(box.maxX,y,box.maxZ))){
            if(level.isOutsideBuildHeight(at)||!level.hasChunkAt(at))return false;
            var state=level.getBlockState(at);
            if(!state.getFluidState().isEmpty()||state.getBlock() instanceof FallingBlock
                    ||hazardousBody(state))return false;
            boolean bottom=state.getBlock() instanceof SlabBlock&&state.getValue(SlabBlock.TYPE)==SlabType.BOTTOM;
            double top=y+(bottom?.5:1.0);
            if(Math.abs(feet.y-top)>1.0e-6||(!bottom&&!state.isFaceSturdy(level,at,Direction.UP)))return false;
        }
        return true;
    }
}
