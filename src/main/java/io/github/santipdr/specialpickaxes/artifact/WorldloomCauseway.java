package io.github.santipdr.specialpickaxes.artifact;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.StairBlock;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.UUID;

/** Held paid architecture, never a larger excavation. All writes share the existing scheduler. */
public final class WorldloomCauseway {
    private static final HashSet<UUID> STARTING=new HashSet<>();
    private WorldloomCauseway(){}
    public static boolean start(ServerPlayer player,ItemStack tool){
        if(!STARTING.add(player.getUUID()))return false;
        try{
            var context=HeldUtilityContext.capture(player,tool);
            if(!context.valid()||WorkQueue.busy(player)||!(tool.getItem() instanceof ArtifactItem item)
                    ||ArtifactSkills.feedbackKind(tool,item.kind)!=ArtifactKind.WORLDLOOM)return false;
            var payment=player.getOffhandItem();
            if(payment.isEmpty()||payment.hasTag()||!(payment.getItem() instanceof BlockItem block))return false;
            var material=block.getBlock().defaultBlockState();boolean stairs=BridgeDesign.stairMaterial(material);
            if(material.getBlock() instanceof net.minecraft.world.level.block.FallingBlock||!WorldSafety.inert(material)&&!stairs)return false;
            var level=player.serverLevel();var forward=player.getDirection();var floor=player.blockPosition().below();
            boolean wide=player.isShiftKeyDown();int slope=BridgeDesign.slope(player.getXRot(),stairs);
            if(stairs)material=material.setValue(StairBlock.FACING,slope>0?forward:forward.getOpposite());
            var steps=new ArrayList<WorkStep>(wide?192:64);
            for(int depth=1;depth<=64;depth++){
                var row=BridgeDesign.row(floor,forward,depth,slope,wide);boolean clear=true;
                var missing=new ArrayList<WorkStep>(row.size());
                for(var at:row){
                    if(!level.hasChunkAt(at)||level.isOutsideBuildHeight(at)||!BridgeDesign.clearance(level,at)){clear=false;break;}
                    var existing=level.getBlockState(at);
                    if(existing.isAir()){missing.add(new WorkStep.BridgePlace(at,material));continue;}
                    // Resume an exact matching road, without replacing or paying
                    // for its existing blocks. Never bridge past a protected span.
                    if(existing!=material||!WorldSafety.allowed(player,ArtifactKind.WORLDLOOM,at)){clear=false;break;}
                    if(!context.valid()||player.getDirection()!=forward||player.isShiftKeyDown()!=wide
                            ||BridgeDesign.slope(player.getXRot(),stairs)!=slope)return false;
                    if(level.getBlockState(at)!=existing||!BridgeDesign.clearance(level,at)){clear=false;break;}
                }
                if(!clear)break;
                steps.addAll(missing);
            }
            if(steps.isEmpty()||!WorldSafety.allowed(player,ArtifactKind.WORLDLOOM,steps.get(0).pos())
                    ||!context.valid()||player.getDirection()!=forward||player.isShiftKeyDown()!=wide
                    ||BridgeDesign.slope(player.getXRot(),stairs)!=slope
                    ||player.getOffhandItem()!=payment||payment.isEmpty()||payment.hasTag())return false;
            // Each placement rechecks claims, air, collision, headroom and exact offhand payment,
            // posts the native Forge placement event, rolls back vetoes, and stops on failure.
            return WorkQueue.start(player,tool,ArtifactKind.WORLDLOOM,steps);
        }finally{STARTING.remove(player.getUUID());}
    }
}
