package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.SpecialPickaxes;
import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Only fixture setup moves the player; real X-key/network must perform the blink. */
final class AxiomVoidstrideClientValidation {
    private static final BlockPos BASE=new BlockPos(40,130,14);
    private AxiomVoidstrideClientValidation(){}
    static boolean tick(ServerPlayer p){
        var data=p.getPersistentData();long now=ArtifactState.now(p);var level=p.serverLevel();
        if(data.getBoolean("strideClientVerified"))return true;
        if(!data.contains("strideClientStart")){
            WorkQueue.cancel(p);
            for(int d=0;d<=52;d++)for(int x=-1;x<=1;x++)for(int y=-1;y<=2;y++)
                level.setBlock(BASE.offset(x,y,d),(y==-1&&(d==0||d>=20)?Blocks.BEDROCK:Blocks.AIR).defaultBlockState(),2);
            p.connection.teleport(40.5,130,14.5,0,0);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(SpecialPickaxes.PICKS.get(ArtifactKind.AXIOM).get()));
            ArtifactState.of(p,ArtifactKind.AXIOM).remove("alternateReady");ArtifactState.of(p,ArtifactKind.AXIOM).remove("inputTick");
            data.putFloat("strideClientHealth",p.getHealth());data.putLong("strideClientStart",now);return false;
        }
        if(now-data.getLong("strideClientStart")>200)throw new IllegalStateException("Real Axiom blink input timed out");
        if(now-data.getLong("strideClientStart")<20)return false;
        if(!data.getBoolean("strideClientReady")){
            data.putBoolean("strideClientReady",true);p.sendSystemMessage(Component.literal("AXIOM_VOIDSTRIDE_READY"));return false;
        }
        if(ArtifactState.of(p,ArtifactKind.AXIOM).getLong("alternateReady")<=0)return false;
        double distance=p.position().distanceTo(new net.minecraft.world.phys.Vec3(40.5,130,14.5));
        if(distance<47||distance>48.01||p.getY()!=130||p.getHealth()<data.getFloat("strideClientHealth")||WorkQueue.busy(p)
                ||!level.getBlockState(BASE.south(48).below()).is(Blocks.BEDROCK)||!level.getBlockState(BASE.south(10).below()).isAir())
            throw new IllegalStateException("Real Axiom blink failed safe destination/no-terrain/no-damage invariants: distance="+distance);
        if(!data.contains("strideClientObserved")){
            data.putLong("strideClientObserved",now);p.sendSystemMessage(Component.literal("AXIOM_VOIDSTRIDE_OK distance="+distance+" stableFloor=true terrain=intact"));return false;
        }
        if(now-data.getLong("strideClientObserved")<20)return false;
        data.putBoolean("strideClientVerified",true);p.gameMode.changeGameModeForPlayer(GameType.CREATIVE);return true;
    }
}
