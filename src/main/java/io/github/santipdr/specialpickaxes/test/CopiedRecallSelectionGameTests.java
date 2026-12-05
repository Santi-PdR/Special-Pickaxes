package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import io.github.santipdr.specialpickaxes.network.RelicNetwork;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class CopiedRecallSelectionGameTests {
    @GameTest(template="empty",batch="copied_recall_selection")
    public static void everyValidCopySelectionStopsOldRecallButInvalidIdentityDoesNot(GameTestHelper h){
        int checked=0;
        for(var replacement:ArtifactKind.playableValues()){
            var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);var tool=p.getMainHandItem();
            tool.getOrCreateTag().putString("copiedSkill",ArtifactKind.IRIDIUM.id);
            var drop=new ItemEntity(h.getLevel(),p.getX()+5,p.getY(),p.getZ(),new ItemStack(Items.DIAMOND,3));drop.setDeltaMovement(Vec3.ZERO);
            h.assertTrue(h.getLevel().addFreshEntity(drop)&&OreDropHighlight.mark(drop,p),"indexed native marked drop");
            var identity=tool.getTag().getUUID("controlIdentity");
            try{
                h.assertTrue(DropRecall.start(p,tool,ArtifactKind.IRIDIUM,java.util.List.of(drop),48),"copied native recovery starts");
                h.assertTrue(!RelicNetwork.acceptCopy(p,new RelicNetwork.CopyChoice(replacement,1,java.util.UUID.randomUUID()))&&DropRecall.active(p),"wrong identity cannot revoke legitimate recall");
                h.assertTrue(RelicNetwork.acceptCopy(p,new RelicNetwork.CopyChoice(replacement,2,identity)),"valid selector accepts source: "+replacement);
                h.assertTrue(!DropRecall.active(p),"accepted source selection cancels old recall immediately");DropRecall.tick();
                h.assertTrue(drop.getDeltaMovement().equals(Vec3.ZERO)&&drop.getItem().is(Items.DIAMOND)&&drop.getItem().getCount()==3,"old recovery applies no later motion and never consumes drops");
                h.assertTrue(replacement==ArtifactKind.WORLDBREAKER?!tool.getTag().contains("copiedSkill"):tool.getTag().getString("copiedSkill").equals(replacement.id),"selected source persists, native choice clears copy");
                checked++;
            }finally{DropRecall.stop(p);RelicNetwork.forget(p);drop.discard();MiningObservations.forget(p);}
        }
        h.assertTrue(checked==13,"all playable selections, including native and same-source reselection");h.succeed();
    }
}
