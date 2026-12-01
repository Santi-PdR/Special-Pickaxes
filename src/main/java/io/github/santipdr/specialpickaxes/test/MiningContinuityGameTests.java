package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.SpecialPickaxes;
import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.gametest.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class MiningContinuityGameTests {
    private static ItemStack tool(ArtifactKind kind){var s=new ItemStack(SpecialPickaxes.PICKS.get(kind).get());s.getOrCreateTag().putUUID("controlIdentity",java.util.UUID.randomUUID());return s;}
    @GameTest(template="empty",batch="mining_continuity_storage_display")
    public static void everyRedesignedPickKeepsManualBreakProgressAcrossPouchAndDisplayUpdates(GameTestHelper h){
        int checked=0;
        for(var kind:ArtifactKind.playableValues()){
            if(!SignatureExcavation.handles(kind))continue;
            var before=tool(kind);var after=before.copy();var item=(ArtifactItem)before.getItem();
            after.getOrCreateTag().putInt("artifactProgress",123);after.getOrCreateTag().putString("artifactStatus","executing");
            after.getOrCreateTag().putInt("artifactActivationCost",2);after.getOrCreateTag().putInt("artifactCooldown",10);after.getOrCreateTag().putInt("hudPrimary",8);
            after.getOrCreateTag().putBoolean("materialPouchEnabled",true);PickaxePouch.insert(after,new ItemStack(Items.DIAMOND,4096));
            after.setDamageValue(7);var first=before.serializeNBT();var second=after.serializeNBT();
            h.assertTrue(!item.shouldCauseBlockBreakReset(before,after)&&!item.shouldCauseBlockBreakReset(after,before),"storage/progress/durability updates and cleanup do not restart manual mining "+kind);
            h.assertTrue(before.serializeNBT().equals(first)&&after.serializeNBT().equals(second),"continuity query is read-only, not an NBT migration "+kind);
            h.assertTrue(!item.shouldCauseReequipAnimation(before,after,false),"same update also does not replay equip movement "+kind);checked++;
        }
        h.assertTrue(checked==11,"all redesigned native tools and Worldbreaker owner covered");h.succeed();
    }
    @GameTest(template="empty",batch="mining_continuity_real_changes")
    public static void realGameplayChangesStillResetAndProtectedOriginalsKeepTheForgeRule(GameTestHelper h){
        for(var kind:ArtifactKind.playableValues()){
            var before=tool(kind);var item=(ArtifactItem)before.getItem();
            if(!SignatureExcavation.handles(kind)){
                var updated=before.copy();updated.getOrCreateTag().putInt("artifactProgress",1);
                h.assertTrue(item.shouldCauseBlockBreakReset(before,updated),"protected native keeps Forge reset for changed non-damage NBT "+kind);continue;
            }
            var enchanted=before.copy();enchanted.enchant(Enchantments.BLOCK_EFFICIENCY,10);
            var differentIdentity=before.copy();differentIdentity.getOrCreateTag().putUUID("controlIdentity",java.util.UUID.randomUUID());
            var foreign=before.copy();foreign.getOrCreateTag().putString("thirdPartyToolMode","changed");
            var mode=before.copy();mode.getOrCreateTag().putInt("artifactMode",1);
            for(var changed:java.util.List.of(enchanted,differentIdentity,foreign,mode,new ItemStack(Items.DIAMOND_PICKAXE),ItemStack.EMPTY))
                h.assertTrue(item.shouldCauseBlockBreakReset(before,changed)&&item.shouldCauseBlockBreakReset(changed,before),"real gameplay/tool/foreign change resets in either direction "+kind);
        }
        for(var source:ArtifactKind.playableValues()){
            if(source==ArtifactKind.WORLDBREAKER)continue;
            var before=tool(ArtifactKind.WORLDBREAKER);before.getOrCreateTag().putString("copiedSkill",source.id);before.getOrCreateTag().putInt("copiedMode",0);var item=(ArtifactItem)before.getItem();
            var storage=before.copy();PickaxePouch.insert(storage,new ItemStack(Items.COBBLESTONE,64));
            h.assertTrue(!item.shouldCauseBlockBreakReset(before,storage),"copy storage update retains break progress "+source);
            storage.getOrCreateTag().putInt("copiedMode",1);
            h.assertTrue(item.shouldCauseBlockBreakReset(before,storage),"copy-mode change remains a real reset "+source);
            storage=before.copy();storage.getOrCreateTag().remove("copiedSkill");
            h.assertTrue(item.shouldCauseBlockBreakReset(before,storage),"removing selected copy remains a real reset "+source);
        }h.succeed();
    }
}
