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

/** Native survival placement and exact payment through the real keyboard/network. */
final class WorldloomCausewayClientValidation {
    private static final BlockPos FLOOR=new BlockPos(12,109,14);
    private WorldloomCausewayClientValidation(){}
    static boolean tick(ServerPlayer p){
        var data=p.getPersistentData();long now=ArtifactState.now(p);var level=p.serverLevel();
        if(data.getBoolean("causewayClientVerified"))return true;
        if(!data.contains("causewayClientStart")){
            WorkQueue.cancel(p);
            for(int d=1;d<=12;d++)for(int x=-1;x<=1;x++)for(int y=0;y<=3;y++)level.setBlock(FLOOR.north(d).offset(x,y,0),Blocks.AIR.defaultBlockState(),2);
            level.setBlock(FLOOR,Blocks.BEDROCK.defaultBlockState(),2);
            level.setBlock(FLOOR.north(10),Blocks.CHEST.defaultBlockState(),2);
            p.connection.teleport(12.5,110,14.5,180,25);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
            p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(SpecialPickaxes.PICKS.get(ArtifactKind.WORLDLOOM).get()));
            p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Blocks.COBBLESTONE,9));p.getInventory().setItem(10,new ItemStack(Blocks.COBBLESTONE,64));
            ArtifactState.of(p,ArtifactKind.WORLDLOOM).remove("alternateReady");ArtifactState.of(p,ArtifactKind.WORLDLOOM).remove("inputTick");
            data.putLong("causewayClientStart",now);return false;
        }
        if(now-data.getLong("causewayClientStart")>200)throw new IllegalStateException("Real causeway keyboard input or construction timed out");
        if(now-data.getLong("causewayClientStart")<20)return false;
        if(!data.getBoolean("causewayClientReady")){
            data.putBoolean("causewayClientReady",true);p.sendSystemMessage(Component.literal("WORLDLOOM_CAUSEWAY_READY"));return false;
        }
        if(ArtifactState.of(p,ArtifactKind.WORLDLOOM).getLong("alternateReady")<=0||WorkQueue.busy(p))return false;
        for(int d=1;d<=9;d++)if(!level.getBlockState(FLOOR.north(d)).is(Blocks.COBBLESTONE))throw new IllegalStateException("Real causeway missing paid floor at depth "+d);
        if(!p.getOffhandItem().isEmpty()||p.getInventory().getItem(10).getCount()!=64
                ||!level.getBlockState(FLOOR.north(10)).is(Blocks.CHEST)||!level.getBlockState(FLOOR.north(11)).isAir())
            throw new IllegalStateException("Real causeway failed payment/obstacle/no-free-tail invariant");
        p.sendSystemMessage(Component.literal("WORLDLOOM_CAUSEWAY_OK placed=9 paid=9 reserve=64 obstacle=intact"));
        data.putBoolean("causewayClientVerified",true);p.gameMode.changeGameModeForPlayer(GameType.CREATIVE);return true;
    }
}
