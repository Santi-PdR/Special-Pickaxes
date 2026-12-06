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
    public static int floorY(Vec3 feet){return (int)Math.floor(feet.y-1.0e-6);}
    public static boolean supported(ServerPlayer player,Vec3 feet){
        var level=player.serverLevel();var box=player.getBoundingBox().move(feet.subtract(player.position()));int y=floorY(feet);
        for(var at:BlockPos.betweenClosed(BlockPos.containing(box.minX,y,box.minZ),BlockPos.containing(box.maxX,y,box.maxZ))){
            if(level.isOutsideBuildHeight(at)||!level.hasChunkAt(at))return false;
            var state=level.getBlockState(at);
            if(!state.getFluidState().isEmpty()||state.getBlock() instanceof FallingBlock
                    ||state.is(Blocks.MAGMA_BLOCK)||state.is(Blocks.CACTUS)||state.is(Blocks.CAMPFIRE)||state.is(Blocks.SOUL_CAMPFIRE))return false;
            boolean bottom=state.getBlock() instanceof SlabBlock&&state.getValue(SlabBlock.TYPE)==SlabType.BOTTOM;
            double top=y+(bottom?.5:1.0);
            if(Math.abs(feet.y-top)>1.0e-6||(!bottom&&!state.isFaceSturdy(level,at,Direction.UP)))return false;
        }
        return true;
    }
}
