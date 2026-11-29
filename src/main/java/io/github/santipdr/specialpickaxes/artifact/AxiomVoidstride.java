package io.github.santipdr.specialpickaxes.artifact;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityTeleportEvent;
import java.util.HashSet;
import java.util.UUID;

/** Safe open-route blink for Axiom only. No terrain edits, phasing, chunk loading or flight. */
public final class AxiomVoidstride {
    private static final HashSet<UUID> STARTING=new HashSet<>();
    private AxiomVoidstride(){}
    private static boolean caster(HeldUtilityContext context){
        var p=context.player();return context.valid()&&!p.isPassenger()&&!p.isSleeping()&&!p.isFallFlying();
    }
    private static boolean hazardous(net.minecraft.world.level.block.state.BlockState state){
        return state.is(BlockTags.FIRE)||state.is(Blocks.MAGMA_BLOCK)||state.is(Blocks.CACTUS)
                ||state.is(Blocks.SWEET_BERRY_BUSH)||state.is(Blocks.POWDER_SNOW)||state.is(Blocks.CAMPFIRE)||state.is(Blocks.SOUL_CAMPFIRE);
    }
    private static boolean clear(ServerPlayer p,Vec3 feet){
        if(!WorldSafety.freeBody(p,feet))return false;
        var box=p.getBoundingBox().move(feet.subtract(p.position()));
        for(var at:BlockPos.betweenClosed(BlockPos.containing(box.minX,box.minY,box.minZ),BlockPos.containing(box.maxX,box.maxY,box.maxZ)))
            if(hazardous(p.serverLevel().getBlockState(at)))return false;
        return true;
    }
    private static boolean supported(ServerPlayer p,Vec3 feet){
        if(!clear(p,feet))return false;
        var box=p.getBoundingBox().move(feet.subtract(p.position()));int y=BlockPos.containing(feet).getY()-1;
        for(var at:BlockPos.betweenClosed(BlockPos.containing(box.minX,y,box.minZ),BlockPos.containing(box.maxX,y,box.maxZ))){
            if(!p.serverLevel().hasChunkAt(at))return false;var state=p.serverLevel().getBlockState(at);
            if(hazardous(state)||state.getBlock() instanceof FallingBlock||!state.getFluidState().isEmpty()
                    ||!state.isFaceSturdy(p.serverLevel(),at,Direction.UP))return false;
        }return true;
    }
    public static boolean start(ServerPlayer p,ItemStack tool){
        if(!STARTING.add(p.getUUID()))return false;
        try{
            var context=HeldUtilityContext.capture(p,tool);
            if(!caster(context)||!(tool.getItem() instanceof ArtifactItem item)
                    ||ArtifactSkills.feedbackKind(tool,item.kind)!=ArtifactKind.AXIOM)return false;
            var look=p.getLookAngle();if(!Double.isFinite(look.lengthSqr())||look.lengthSqr()<.5)return false;
            Vec3 target=null;
            for(int step=1;step<=96;step++){
                var point=context.origin().add(look.scale(step*.5));if(!clear(p,point))break;
                var landing=new Vec3(point.x,Math.floor(point.y),point.z);
                double distance=landing.distanceToSqr(context.origin());
                if(distance>=4*4&&distance<=48*48&&supported(p,landing))target=landing;
            }
            if(target==null)return false;
            var delta=target.subtract(context.origin());int steps=(int)Math.ceil(delta.length()/.5);
            var visited=new HashSet<BlockPos>();
            for(int i=0;i<=steps;i++){
                var point=context.origin().add(delta.scale(i/(double)steps));
                if(!clear(p,point))return false;
                var box=p.getBoundingBox().move(point.subtract(p.position()));
                for(var at:BlockPos.betweenClosed(BlockPos.containing(box.minX,box.minY,box.minZ),BlockPos.containing(box.maxX,box.maxY,box.maxZ))){
                    if(visited.add(at.immutable())&&(!WorldSafety.allowed(p,ArtifactKind.AXIOM,at)||!caster(context)))return false;
                }
            }
            var endBox=p.getBoundingBox().move(target.subtract(p.position()));int floorY=BlockPos.containing(target).getY()-1;
            for(var at:BlockPos.betweenClosed(BlockPos.containing(endBox.minX,floorY,endBox.minZ),BlockPos.containing(endBox.maxX,floorY,endBox.maxZ)))
                if(!WorldSafety.allowed(p,ArtifactKind.AXIOM,at)||!caster(context))return false;
            // Native Forge teleport vetoes apply too. Retargeting requires a new checked request.
            var event=new EntityTeleportEvent.EnderEntity(p,target.x,target.y,target.z);
            if(MinecraftForge.EVENT_BUS.post(event)||!caster(context)||event.getTargetX()!=target.x||event.getTargetY()!=target.y||event.getTargetZ()!=target.z)return false;
            for(int i=0;i<=steps;i++)if(!clear(p,context.origin().add(delta.scale(i/(double)steps))))return false;
            if(!supported(p,target))return false;
            AbilityVfx.axiomImplosion(p,p.blockPosition());
            p.connection.teleport(target.x,target.y,target.z,p.getYRot(),p.getXRot());p.setDeltaMovement(Vec3.ZERO);p.fallDistance=0;
            AbilityVfx.axiomImplosion(p,p.blockPosition());return true;
        }finally{STARTING.remove(p.getUUID());}
    }
}
