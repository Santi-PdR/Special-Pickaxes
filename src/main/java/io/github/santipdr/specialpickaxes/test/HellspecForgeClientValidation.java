package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.SpecialPickaxes;
import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

/** Real X-key offhand transformation, with reserve and pouch conservation observed after native commit. */
final class HellspecForgeClientValidation {
    private HellspecForgeClientValidation(){}
    static boolean tick(ServerPlayer p){
        var data=p.getPersistentData();long now=ArtifactState.now(p);
        if(data.getBoolean("forgeClientVerified"))return true;
        if(!data.contains("forgeClientStart")){
            WorkQueue.cancel(p);p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
            var tool=new ItemStack(SpecialPickaxes.PICKS.get(ArtifactKind.HELLSPEC).get());
            if(!PickaxePouch.insert(tool,new ItemStack(Items.RAW_IRON,16)).isEmpty())throw new IllegalStateException("Forge fixture pouch setup failed");
            p.setItemInHand(InteractionHand.MAIN_HAND,tool);p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.RAW_IRON,64));p.getInventory().setItem(10,new ItemStack(Items.RAW_IRON,32));
            p.serverLevel().setBlock(p.blockPosition().east(2),Blocks.TERRACOTTA.defaultBlockState(),2);data.putLong("forgeClientSentinel",p.blockPosition().east(2).asLong());
            ArtifactState.of(p,ArtifactKind.HELLSPEC).remove("alternateReady");ArtifactState.of(p,ArtifactKind.HELLSPEC).remove("inputTick");
            data.putInt("forgeClientXP",p.totalExperience);data.putLong("forgeClientStart",now);return false;
        }
        if(now-data.getLong("forgeClientStart")>200)throw new IllegalStateException("Real Hellspec forging input timed out");
        if(now-data.getLong("forgeClientStart")<20)return false;
        if(!data.getBoolean("forgeClientReady")){
            data.putBoolean("forgeClientReady",true);p.sendSystemMessage(Component.literal("HELLSPEC_FORGE_READY"));return false;
        }
        if(ArtifactState.of(p,ArtifactKind.HELLSPEC).getLong("alternateReady")<=0)return false;
        if(!p.getOffhandItem().is(Items.IRON_INGOT)||p.getOffhandItem().getCount()!=64
                ||!p.getInventory().getItem(10).is(Items.RAW_IRON)||p.getInventory().getItem(10).getCount()!=32
                ||PickaxePouch.amount(p.getMainHandItem(),0)!=16||p.totalExperience!=data.getInt("forgeClientXP")||WorkQueue.busy(p)
                ||!p.serverLevel().getBlockState(BlockPos.of(data.getLong("forgeClientSentinel"))).is(Blocks.TERRACOTTA))
            throw new IllegalStateException("Real forge failed exact offhand recipe/reserve/pouch/no-XP/no-mining invariants");
        if(!data.contains("forgeClientObserved")){
            data.putLong("forgeClientObserved",now);p.sendSystemMessage(Component.literal("HELLSPEC_FORGE_OK input=64 output=64 reserve=32 pouch=16 xp=unchanged terrain=intact"));return false;
        }
        if(now-data.getLong("forgeClientObserved")<20)return false;
        data.putBoolean("forgeClientVerified",true);p.gameMode.changeGameModeForPlayer(GameType.CREATIVE);return true;
    }
}
