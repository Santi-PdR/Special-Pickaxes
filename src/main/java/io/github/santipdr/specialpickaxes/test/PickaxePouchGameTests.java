package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.SpecialPickaxes;
import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

@GameTestHolder(SpecialPickaxes.ID)
@PrefixGameTestTemplate(false)
public final class PickaxePouchGameTests {
    private static ItemStack tool(){return new ItemStack(SpecialPickaxes.PICKS.get(ArtifactKind.EVENTIDE).get());}
    @GameTest(template="empty",batch="pouch_01") public static void pouchMergesMaterialsAndSurvivesSerialization(GameTestHelper h){
        var tool=tool();var loot=new ItemStack(Items.COBBLESTONE,64);
        for(int i=0;i<10;i++)h.assertTrue(PickaxePouch.insert(tool,loot).isEmpty(),"ordinary material accepted");
        h.assertTrue(loot.getCount()==64,"input loot is never mutated");
        var loaded=ItemStack.of(tool.save(new net.minecraft.nbt.CompoundTag()));int total=0;
        for(int i=0;i<10;i++){var out=PickaxePouch.extract(loaded,0,Integer.MAX_VALUE);h.assertTrue(out.is(Items.COBBLESTONE)&&out.getCount()==64,"withdrawal bounded to ordinary stack");total+=out.getCount();}
        h.assertTrue(total==640&&PickaxePouch.extract(loaded,0,64).isEmpty(),"exact conservation across save/load and exhaustion");h.succeed();
    }
    @GameTest(template="empty",batch="pouch_02") public static void pouchOverflowReturnsRemainderWithoutDeletingMaterials(GameTestHelper h){
        var tool=tool();for(int i=0;i<64;i++)h.assertTrue(PickaxePouch.insert(tool,new ItemStack(Items.DIAMOND,64)).isEmpty(),"fill bounded material entry");
        var excess=new ItemStack(Items.DIAMOND,17);var remainder=PickaxePouch.insert(tool,excess);
        h.assertTrue(remainder.getCount()==17&&excess.getCount()==17,"full entry returns complete excess");
        int total=0;for(int i=0;i<64;i++)total+=PickaxePouch.extract(tool,0,64).getCount();
        h.assertTrue(total==PickaxePouch.MAX_PER_TYPE&&PickaxePouch.extract(tool,0,64).isEmpty(),"capacity is bounded and stored amount conserved");h.succeed();
    }
    @GameTest(template="empty",batch="pouch_03") public static void pouchRejectsNestedAndTaggedItemsAndInvalidRequests(GameTestHelper h){
        var tool=tool();var tagged=new ItemStack(Items.DIAMOND,4);tagged.getOrCreateTag().putString("foreignData","preserve me");
        var remainder=PickaxePouch.insert(tool,tagged);
        h.assertTrue(ItemStack.matches(remainder,tagged),"foreign data returned unchanged");
        h.assertTrue(ItemStack.matches(PickaxePouch.insert(tool,tool.copy()),tool),"no nested artifact storage");
        h.assertTrue(PickaxePouch.insert(new ItemStack(Items.STICK),new ItemStack(Items.DIAMOND)).is(Items.DIAMOND),"non artifact owner rejected");
        h.assertTrue(PickaxePouch.extract(tool,-1,64).isEmpty()&&PickaxePouch.extract(tool,0,-1).isEmpty(),"invalid requests are inert");h.succeed();
    }
    @GameTest(template="empty",batch="pouch_capture_r7") public static void enabledPouchCapturesNativeAbilityLootBeforeEntityJoins(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.EVENTIDE);var at=SeismicReworkGameTests.target(h,p);var tool=p.getMainHandItem();
        tool.getOrCreateTag().putBoolean("materialPouchEnabled",true);
        h.assertTrue(WorldSafety.mine(p,tool,ArtifactKind.EVENTIDE,at,h.getLevel().getBlockState(at)),"native break succeeds");
        var out=PickaxePouch.extract(tool,0,64);
        h.assertTrue(out.is(Items.COBBLESTONE)&&out.getCount()==1,"native stone loot conserved inside enabled pouch");
        h.assertTrue(h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new net.minecraft.world.phys.AABB(at).inflate(2)).isEmpty(),"captured material never joins world as ticking item entity");
        SeismicReworkGameTests.finish(h,p);
    }

    @GameTest(template="empty",batch="pouch_menu_full_r7") public static void fullInventoryWithdrawalReturnsEverythingToPouch(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.EVENTIDE);var tool=p.getMainHandItem();
        for(int slot=0;slot<36;slot++)if(slot!=p.getInventory().selected)p.getInventory().setItem(slot,new ItemStack(Items.COBBLESTONE,64));
        h.assertTrue(PickaxePouch.insert(tool,new ItemStack(Items.DIAMOND,64)).isEmpty(),"fixture material stored");
        PickaxePouchMenu.open(p,tool);
        h.assertTrue(p.containerMenu instanceof PickaxePouchMenu,"server withdrawal menu opens");
        p.containerMenu.clicked(0,0,net.minecraft.world.inventory.ClickType.PICKUP,p);
        h.assertTrue(PickaxePouch.extract(tool,0,64).getCount()==64,"full inventory loses no material during withdrawal");
        p.closeContainer();SeismicReworkGameTests.finish(h,p);
    }
    @GameTest(template="empty",batch="pouch_menu_extract_r7") public static void menuWithdrawalCannotDuplicateDisplayStacks(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.EVENTIDE);var tool=p.getMainHandItem();
        PickaxePouch.insert(tool,new ItemStack(Items.DIAMOND,17));PickaxePouchMenu.open(p,tool);
        p.containerMenu.clicked(0,0,net.minecraft.world.inventory.ClickType.QUICK_MOVE,p);
        p.containerMenu.clicked(0,0,net.minecraft.world.inventory.ClickType.PICKUP,p);
        p.containerMenu.clicked(26,0,net.minecraft.world.inventory.ClickType.PICKUP,p);
        p.containerMenu.clicked(26,0,net.minecraft.world.inventory.ClickType.QUICK_MOVE,p);
        int total=0;for(int slot=0;slot<p.getInventory().getContainerSize();slot++)if(p.getInventory().getItem(slot).is(Items.DIAMOND))total+=p.getInventory().getItem(slot).getCount();
        h.assertTrue(total==17&&PickaxePouch.extract(tool,0,64).isEmpty(),"display and page arrow cannot be duplicated or taken");
        h.assertTrue(p.containerMenu.getCarried().isEmpty(),"read-only display leaves cursor empty");
        p.containerMenu.clicked(26,1,net.minecraft.world.inventory.ClickType.PICKUP,p);
        h.assertTrue(!tool.getTag().getBoolean("materialPouchEnabled"),"right click on navigation toggles capture off");
        p.closeContainer();PickaxePouchMenu.open(p,tool);
        h.assertTrue(!tool.getTag().getBoolean("materialPouchEnabled"),"reopening preserves explicit capture preference");
        p.closeContainer();SeismicReworkGameTests.finish(h,p);
    }

    @GameTest(template="empty",batch="pouch_paired_volume_r7") public static void sameNativeExcavationConservesLootWithAndWithoutPouch(GameTestHelper h){
        int[] counts=new int[2];
        for(int variant=0;variant<2;variant++){
            boolean enabled=variant==1;var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);var at=SeismicReworkGameTests.target(h,p);var tool=p.getMainHandItem();
            tool.getOrCreateTag().putBoolean("materialPouchEnabled",enabled);
            var cells=SignatureExcavation.footprint(at,net.minecraft.core.Direction.SOUTH,ArtifactKind.WORLDBREAKER,false);
            for(var cell:cells){h.getLevel().setBlock(cell,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),2);PlayerPlacedBlocks.get(h.getLevel()).unmark(cell);}
            try{
                h.assertTrue(SignatureExcavation.start(p,tool,ArtifactKind.WORLDBREAKER,false),"paired native signature starts, pouch="+enabled);
                SynchronousWorkDrain.drain(p,1000);
                h.assertTrue(!WorkQueue.busy(p)&&cells.stream().allMatch(cell->h.getLevel().getBlockState(cell).isAir()),"same full signature finishes in both variants");
                var drops=h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new net.minecraft.world.phys.AABB(at).inflate(12));
                int world=drops.stream().filter(d->d.getItem().is(Items.COBBLESTONE)).mapToInt(d->d.getItem().getCount()).sum();
                int stored=PickaxePouch.amount(tool,0);counts[variant]=drops.size();
                h.assertTrue(world+stored==cells.size(),"exact native stone-loot conservation, pouch="+enabled);
                h.assertTrue(enabled?world==0&&stored==cells.size():stored==0&&world==cells.size(),"capture changes storage location, not loot amount");
                com.mojang.logging.LogUtils.getLogger().info("POUCH_PAIRED_VOLUME enabled={} blocks={} world_items={} stored_items={} item_entities={}",enabled,cells.size(),world,stored,drops.size());
                drops.forEach(net.minecraft.world.entity.Entity::discard);
            }finally{WorkQueue.cancel(p);MiningObservations.forget(p);}
        }
        h.assertTrue(counts[0]>0&&counts[1]==0,"enabled pouch eliminates item entities for the same supported material volume");h.succeed();
    }

    @GameTest(template="empty",batch="pouch_read_isolation") public static void previewAndWithdrawalCannotMutateStoredPrototype(GameTestHelper h){
        var tool=tool();PickaxePouch.insert(tool,new ItemStack(Items.DIAMOND,64));
        var before=tool.getTag().copy();var preview=PickaxePouch.preview(tool,0);
        preview.setCount(1);preview.getOrCreateTag().putString("foreign","changed");
        h.assertTrue(PickaxePouch.amount(tool,0)==64&&PickaxePouch.types(tool)==1&&tool.getTag().equals(before),"read APIs and mutable preview cannot rewrite storage");
        var extracted=PickaxePouch.extract(tool,0,1);extracted.getOrCreateTag().putString("foreign","changed");
        h.assertTrue(PickaxePouch.amount(tool,0)==63&&!PickaxePouch.preview(tool,0).hasTag(),"withdrawal cannot alias stored prototype");h.succeed();
    }

    @GameTest(template="empty",batch="pouch_enchanted_native") public static void pouchKeepsNativeSilkAndFortuneLoot(GameTestHelper h){
        int checked=0;
        for(var kind:ArtifactKind.values()){
            if(!SignatureExcavation.handles(kind))continue;
            for(boolean silk:new boolean[]{true,false}){
                var p=SeismicReworkGameTests.player(h,kind);var at=SeismicReworkGameTests.target(h,p);var tool=p.getMainHandItem();
                try{
                    tool.getOrCreateTag().putBoolean("materialPouchEnabled",true);
                    tool.enchant(silk?net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH:net.minecraft.world.item.enchantment.Enchantments.BLOCK_FORTUNE,silk?1:3);
                    h.getLevel().setBlock(at,net.minecraft.world.level.block.Blocks.DIAMOND_ORE.defaultBlockState(),2);
                    PlayerPlacedBlocks.get(h.getLevel()).unmark(at);
                    h.assertTrue(WorldSafety.mine(p,tool,kind,at,h.getLevel().getBlockState(at)),"enchanted native break succeeds: "+kind+" silk="+silk);
                    // Exercise persisted storage too, not just the immediate in-memory capture.
                    var saved=ItemStack.of(tool.save(new net.minecraft.nbt.CompoundTag()));
                    var out=PickaxePouch.extract(saved,0,64);
                    h.assertTrue(silk?out.is(Items.DIAMOND_ORE)&&out.getCount()==1:out.is(Items.DIAMOND)&&out.getCount()>=1&&out.getCount()<=4,"capture retains native Silk/Fortune loot: "+kind+" silk="+silk);
                    h.assertTrue(PickaxePouch.types(saved)==0&&PickaxePouch.types(tool)==1,"loaded withdrawal exhausts only detached storage: "+kind);
                    var original=PickaxePouch.extract(tool,0,64);
                    h.assertTrue(ItemStack.matches(out,original),"save/load preserves exact native loot and amount: "+kind);
                    h.assertTrue(PickaxePouch.types(tool)==0&&h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new net.minecraft.world.phys.AABB(at).inflate(2)).isEmpty(),"one withdrawal exhausts captured loot without duplicate world drops: "+kind);
                    checked++;
                }finally{WorkQueue.cancel(p);MiningObservations.forget(p);}
            }
        }
        h.assertTrue(checked==22,"both native enchantment paths checked for all eleven redesigned sources");
        com.mojang.logging.LogUtils.getLogger().info("POUCH_ENCHANTED_ROSTER sources=11 cases={} save_load=exact world_duplicates=0",checked);
        h.succeed();
    }

    @GameTest(template="empty",batch="pouch_saturated_native_r7") public static void saturatedDiversePouchLeavesExactNativeOverflowInWorld(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);var at=SeismicReworkGameTests.target(h,p);var tool=p.getMainHandItem();
        var materials=net.minecraft.core.registries.BuiltInRegistries.ITEM.stream()
                .filter(item->net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("minecraft")&&item!=Items.COBBLESTONE)
                .filter(item->{var stack=new ItemStack(item);return !stack.isEmpty()&&stack.isStackable()&&!stack.hasTag()&&!stack.serializeNBT().contains("ForgeCaps");})
                .limit(PickaxePouch.MAX_TYPES).toList();
        h.assertTrue(materials.size()==64,"diverse vanilla material fixture available");
        for(var material:materials)h.assertTrue(PickaxePouch.insert(tool,new ItemStack(material,PickaxePouch.MAX_PER_TYPE)).isEmpty(),"fill each bounded material entry");
        tool.getOrCreateTag().putBoolean("materialPouchEnabled",true);var before=tool.getTag().getList("materialPouchV1",net.minecraft.nbt.Tag.TAG_COMPOUND).copy();
        for(int i=0;i<256;i++){
            var item=i%2==0?materials.get(63):Items.COBBLESTONE;var incoming=new ItemStack(item,64);
            h.assertTrue(ItemStack.matches(PickaxePouch.insert(tool,incoming),incoming),"full entry or type table returns exact independent remainder");
        }
        var aim=p.getLookAngle();var cells=SignatureExcavation.footprint(at,net.minecraft.core.Direction.getNearest(aim.x,aim.y,aim.z),ArtifactKind.WORLDBREAKER,false);
        for(var cell:cells){h.getLevel().setBlock(cell,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),2);PlayerPlacedBlocks.get(h.getLevel()).unmark(cell);}
        try{
            h.assertTrue(SignatureExcavation.start(p,tool,ArtifactKind.WORLDBREAKER,false),"full pouch does not block mining");SynchronousWorkDrain.drain(p,1000);
            var drops=h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new net.minecraft.world.phys.AABB(at).inflate(12));
            int amount=drops.stream().filter(d->d.getItem().is(Items.COBBLESTONE)).mapToInt(d->d.getItem().getCount()).sum();
            h.assertTrue(!WorkQueue.busy(p)&&cells.stream().allMatch(cell->h.getLevel().getBlockState(cell).isAir())&&amount==cells.size(),"native overflow conserved in world without pausing");
            h.assertTrue(tool.getTag().getList("materialPouchV1",net.minecraft.nbt.Tag.TAG_COMPOUND).equals(before),"rejections and native overflow never rewrite saturated storage");
            for(int slot=0;slot<64;slot++)h.assertTrue(PickaxePouch.amount(tool,slot)==4096&&PickaxePouch.preview(tool,slot).getItem()==materials.get(slot),"every stored type and amount intact");
            com.mojang.logging.LogUtils.getLogger().info("POUCH_SATURATED types=64 stored_items=262144 rejected_stacks=256 native_overflow_items={}",amount);
            drops.forEach(net.minecraft.world.entity.Entity::discard);
        }finally{WorkQueue.cancel(p);MiningObservations.forget(p);}
        h.succeed();
    }

    @GameTest(template="empty",batch="pouch_many_type_match_r7") public static void matchingLastEntryPreservesOtherTypesAndLegacyIds(GameTestHelper h){
        var tool=tool();var materials=net.minecraft.core.registries.BuiltInRegistries.ITEM.stream()
                .filter(item->net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("minecraft"))
                .filter(item->{var stack=new ItemStack(item);return !stack.isEmpty()&&stack.isStackable()&&!stack.hasTag()&&!stack.serializeNBT().contains("ForgeCaps");})
                .limit(64).toList();
        h.assertTrue(materials.size()==64,"64 distinct ordinary material fixture");
        for(var material:materials)h.assertTrue(PickaxePouch.insert(tool,new ItemStack(material)).isEmpty(),"add distinct material");
        var entries=tool.getTag().getList("materialPouchV1",net.minecraft.nbt.Tag.TAG_COMPOUND);
        var encoded=entries.getCompound(63).getCompound("item");
        encoded.putString("id",net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(materials.get(63)).getPath());
        var before=entries.copy();var incoming=new ItemStack(materials.get(63),7);
        h.assertTrue(PickaxePouch.insert(tool,incoming).isEmpty()&&incoming.getCount()==7,"last entry merges even with full type table and unqualified legacy id");
        h.assertTrue(PickaxePouch.types(tool)==64&&PickaxePouch.amount(tool,63)==8,"merge changes only intended quantity, never appends another type");
        for(int slot=0;slot<63;slot++)h.assertTrue(tool.getTag().getList("materialPouchV1",net.minecraft.nbt.Tag.TAG_COMPOUND).getCompound(slot).equals(before.getCompound(slot)),"unrelated entry remains byte-equivalent "+slot);
        var out=PickaxePouch.extract(tool,63,64);
        h.assertTrue(out.getItem()==materials.get(63)&&out.getCount()==8&&PickaxePouch.types(tool)==63,"all merged material withdraws exactly once");
        h.succeed();
    }

    @GameTest(template="empty",batch="pouch_live_menu_r7") public static void openMenuRefreshesChangedContentsWithoutRebuildingIdleFrames(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.EVENTIDE);var tool=p.getMainHandItem();
        PickaxePouch.insert(tool,new ItemStack(Items.DIAMOND,17));PickaxePouchMenu.open(p,tool);
        try{
            var menu=p.containerMenu;var shown=menu.getSlot(0).getItem();
            for(int i=0;i<20;i++)menu.broadcastChanges();
            h.assertTrue(menu.getSlot(0).getItem()==shown,"idle broadcasts do not reconstruct display stacks");
            tool.getOrCreateTag().putString("unrelatedFixtureTag","changed");menu.broadcastChanges();
            h.assertTrue(menu.getSlot(0).getItem()==shown,"unrelated tool tag does not rebuild contents");
            PickaxePouch.insert(tool,new ItemStack(Items.DIAMOND,3));PickaxePouch.insert(tool,new ItemStack(Items.GOLD_INGOT,5));
            menu.broadcastChanges();
            h.assertTrue(menu.getSlot(0).getItem().is(Items.DIAMOND)&&menu.getSlot(0).getItem().getCount()==20&&menu.getSlot(0).getItem().getHoverName().getString().contains("20"),"added material updates displayed count and total without clicking");
            h.assertTrue(menu.getSlot(1).getItem().is(Items.GOLD_INGOT)&&menu.getSlot(1).getItem().getCount()==5,"new material appears while menu remains open");
            var updated=menu.getSlot(0).getItem();menu.broadcastChanges();
            h.assertTrue(menu.getSlot(0).getItem()==updated,"fresh view stays stable when idle");
            tool.getOrCreateTag().putBoolean("materialPouchEnabled",false);menu.broadcastChanges();
            h.assertTrue(menu.getSlot(26).getItem().getHoverName().getString().contains(net.minecraft.network.chat.Component.translatable("pouch.specialpickaxes.disabled").getString()),"capture state also refreshes");
        }finally{p.closeContainer();WorkQueue.cancel(p);MiningObservations.forget(p);}
        h.succeed();
    }
    @GameTest(template="empty",batch="pouch_stale_menu_r7") public static void staleDisplayCannotWithdrawShiftedMaterial(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.EVENTIDE);var tool=p.getMainHandItem();
        PickaxePouch.insert(tool,new ItemStack(Items.DIAMOND,17));PickaxePouch.insert(tool,new ItemStack(Items.GOLD_INGOT,5));PickaxePouchMenu.open(p,tool);
        try{
            var menu=p.containerMenu;var removed=PickaxePouch.extract(tool,0,64);
            h.assertTrue(removed.is(Items.DIAMOND)&&removed.getCount()==17,"fixture shifts stored gold into first slot");
            menu.clicked(0,0,net.minecraft.world.inventory.ClickType.PICKUP,p);
            int gold=0;for(var stack:p.getInventory().items)if(stack.is(Items.GOLD_INGOT))gold+=stack.getCount();
            h.assertTrue(gold==0&&PickaxePouch.amount(tool,0)==5&&menu.getSlot(0).getItem().is(Items.GOLD_INGOT),"obsolete diamond slot refreshes instead of silently withdrawing gold");
            menu.clicked(0,0,net.minecraft.world.inventory.ClickType.PICKUP,p);
            gold=0;for(var stack:p.getInventory().items)if(stack.is(Items.GOLD_INGOT))gold+=stack.getCount();
            h.assertTrue(gold==5&&PickaxePouch.types(tool)==0&&menu.getCarried().isEmpty(),"fresh explicit click withdraws exactly once with empty cursor");
        }finally{p.closeContainer();WorkQueue.cancel(p);MiningObservations.forget(p);}
        h.succeed();
    }

    @GameTest(template="empty",batch="pouch_structural_sharing_r7") public static void changedEntriesAreIsolatedAndUnchangedEntriesAreReused(GameTestHelper h){
        var tool=tool();PickaxePouch.insert(tool,new ItemStack(Items.DIAMOND,32));PickaxePouch.insert(tool,new ItemStack(Items.GOLD_INGOT,16));PickaxePouch.insert(tool,new ItemStack(Items.IRON_INGOT,8));
        var old=tool.getTag().getList("materialPouchV1",net.minecraft.nbt.Tag.TAG_COMPOUND);var snapshot=old.copy();
        PickaxePouch.insert(tool,new ItemStack(Items.DIAMOND,2));
        var after=tool.getTag().getList("materialPouchV1",net.minecraft.nbt.Tag.TAG_COMPOUND);
        h.assertTrue(after!=old&&after.getCompound(0)!=old.getCompound(0)&&after.getCompound(1)==old.getCompound(1)&&after.getCompound(2)==old.getCompound(2),"clone only changed entry while replacing list token");
        h.assertTrue(old.equals(snapshot),"insertion preserves prior list snapshot");
        PickaxePouch.insert(tool,new ItemStack(Items.GOLD_INGOT,3));
        h.assertTrue(old.equals(snapshot)&&after.getCompound(1).getInt("amount")==16,"subsequent update never edits entry shared with older lists");
        var partial=PickaxePouch.extract(tool,2,4);
        h.assertTrue(partial.is(Items.IRON_INGOT)&&partial.getCount()==4&&old.equals(snapshot)&&after.getCompound(2).getInt("amount")==8,"partial withdrawal isolates shared entry");
        var allGold=PickaxePouch.extract(tool,1,64);
        h.assertTrue(allGold.is(Items.GOLD_INGOT)&&allGold.getCount()==19&&old.size()==3&&old.equals(snapshot),"entry removal never changes older list");
        PickaxePouch.insert(tool,new ItemStack(Items.EMERALD,5));
        var beforeSave=tool.save(new net.minecraft.nbt.CompoundTag());var restored=ItemStack.of(beforeSave.copy());
        PickaxePouch.insert(restored,new ItemStack(Items.IRON_INGOT,1));
        h.assertTrue(PickaxePouch.amount(tool,0)==34&&PickaxePouch.amount(tool,1)==4&&PickaxePouch.amount(tool,2)==5,"live bag retains exact amounts after writes and checkpoint copy");
        h.assertTrue(PickaxePouch.amount(restored,1)==5&&tool.save(new net.minecraft.nbt.CompoundTag()).equals(beforeSave),"deserialized bag has independent data");
        h.succeed();
    }
    @GameTest(template="empty",batch="pouch_reference_model_r7") public static void mixedStorageOperationsMatchReferenceModelAndPreserveSnapshots(GameTestHelper h){
        var tool=tool();var model=new java.util.LinkedHashMap<Item,Integer>();var random=new java.util.Random(749123L);
        Item[] materials={Items.DIAMOND,Items.GOLD_INGOT,Items.IRON_INGOT,Items.COAL,Items.REDSTONE,Items.LAPIS_LAZULI,Items.STONE,Items.COBBLESTONE};
        for(int step=0;step<400;step++){
            var old=tool.hasTag()?tool.getTag().getList("materialPouchV1",net.minecraft.nbt.Tag.TAG_COMPOUND):new net.minecraft.nbt.ListTag();var snapshot=old.copy();
            int action=random.nextInt(4);
            if(action<2){
                var item=materials[random.nextInt(materials.length)];int amount=1+random.nextInt(128),previous=model.getOrDefault(item,0),accepted=Math.min(amount,4096-previous);
                var incoming=new ItemStack(item,amount);var rest=PickaxePouch.insert(tool,incoming);
                h.assertTrue(rest.getCount()==amount-accepted&&incoming.getCount()==amount,"insert matches model and leaves input unchanged at "+step);
                if(accepted>0)model.put(item,previous+accepted);
            }else if(action==2&&!model.isEmpty()){
                int slot=random.nextInt(model.size()),request=1+random.nextInt(128);var item=new java.util.ArrayList<>(model.keySet()).get(slot);int previous=model.get(item),expected=Math.min(request,Math.min(64,previous));
                var out=PickaxePouch.extract(tool,slot,request);
                h.assertTrue(out.is(item)&&out.getCount()==expected,"withdrawal matches model at "+step);
                if(previous==expected)model.remove(item);else model.put(item,previous-expected);
                out.getOrCreateTag().putString("foreignFixtureMutation","isolated");
            }else tool=ItemStack.of(tool.save(new net.minecraft.nbt.CompoundTag()));
            h.assertTrue(old.equals(snapshot),"old storage remains immutable through operation "+step);
            h.assertTrue(PickaxePouch.types(tool)==model.size(),"type count matches model at "+step);
            int slot=0;for(var entry:model.entrySet()){
                var preview=PickaxePouch.preview(tool,slot);
                h.assertTrue(preview.is(entry.getKey())&&preview.getCount()==Math.min(64,entry.getValue())&&PickaxePouch.amount(tool,slot)==entry.getValue(),"all material quantities/order match model at "+step);
                preview.getOrCreateTag().putString("foreignFixtureMutation","isolated");slot++;
            }
        }
        h.succeed();
    }

    @GameTest(template="empty",batch="pouch_three_pages_r7") public static void allThreePagesWithdrawAndCompactWithoutLosingSharedEntries(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.EVENTIDE);var tool=p.getMainHandItem();
        var materials=net.minecraft.core.registries.BuiltInRegistries.ITEM.stream()
                .filter(item->net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("minecraft"))
                .filter(item->{var stack=new ItemStack(item);return !stack.isEmpty()&&stack.isStackable()&&!stack.hasTag()&&!stack.serializeNBT().contains("ForgeCaps");})
                .limit(64).toList();
        h.assertTrue(materials.size()==64,"three-page fixture contains 64 types");
        for(var material:materials)PickaxePouch.insert(tool,new ItemStack(material));
        PickaxePouchMenu.open(p,tool);
        try{
            var menu=p.containerMenu;
            for(int page=0;page<3;page++){
                for(int slot=0;slot<26;slot++){
                    int index=page*26+slot;var shown=menu.getSlot(slot).getItem();
                    h.assertTrue(index<64?shown.is(materials.get(index))&&shown.getCount()==1:shown.isEmpty(),"page maps exact type index, no arrow/phantom materials");
                }
                if(page<2)menu.clicked(26,0,net.minecraft.world.inventory.ClickType.PICKUP,p);
            }
            // Remove every entry on the final page; page count drops from 3 to 2.
            for(int removed=0;removed<12;removed++){
                h.assertTrue(menu.getSlot(0).getItem().is(materials.get(52+removed)),"compaction advances final-page first slot");
                menu.clicked(0,0,net.minecraft.world.inventory.ClickType.QUICK_MOVE,p);
            }
            h.assertTrue(PickaxePouch.types(tool)==52&&menu.getSlot(0).getItem().is(materials.get(26)),"last page disappears and selection clamps to valid previous page");
            int withdrawn=0;
            for(int index=52;index<64;index++){
                int count=0;for(var stack:p.getInventory().items)if(stack.is(materials.get(index)))count+=stack.getCount();
                h.assertTrue(count==1,"each final-page material delivered exactly once");withdrawn+=count;
            }
            for(int slot=0;slot<52;slot++)h.assertTrue(PickaxePouch.preview(tool,slot).is(materials.get(slot))&&PickaxePouch.amount(tool,slot)==1,"all other shared entries preserved through compaction");
            h.assertTrue(withdrawn==12&&menu.getCarried().isEmpty(),"safe withdrawal does not populate cursor");
            menu.clicked(26,0,net.minecraft.world.inventory.ClickType.PICKUP,p);
            h.assertTrue(menu.getSlot(0).getItem().is(materials.get(0)),"navigation wraps across remaining pages");
        }finally{p.closeContainer();WorkQueue.cancel(p);MiningObservations.forget(p);}
        h.succeed();
    }


    @GameTest(template="empty",batch="pouch_slot_view_r7") public static void menuSlotViewKeepsFullTotalsAndRejectsMalformedEntries(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.EVENTIDE);var tool=p.getMainHandItem();
        PickaxePouch.insert(tool,new ItemStack(Items.DIAMOND,4096));
        var valid=tool.getTag().getList("materialPouchV1",net.minecraft.nbt.Tag.TAG_COMPOUND).copy();
        try{
            PickaxePouchMenu.open(p,tool);var menu=p.containerMenu;
            var shown=menu.getSlot(0).getItem();
            h.assertTrue(shown.is(Items.DIAMOND)&&shown.getCount()==64&&shown.getHoverName().getString().endsWith(" × 4096"),"display stack capped but name retains full total");
            h.assertTrue(!PickaxePouch.preview(tool,0).hasTag()&&PickaxePouch.amount(tool,0)==4096,"menu decoration never leaks into stored prototype");
            for(int variant=0;variant<6;variant++){
                var bad=valid.copy();var entry=bad.getCompound(0);
                switch(variant){
                    case 0 -> entry.putInt("amount",0);
                    case 1 -> entry.putInt("amount",4097);
                    case 2 -> entry.getCompound("item").putString("id","minecraft:air");
                    case 3 -> entry.getCompound("item").putString("id","minecraft:diamond_pickaxe");
                    case 4 -> {var tag=new net.minecraft.nbt.CompoundTag();tag.putString("foreign","keep");entry.getCompound("item").put("tag",tag);}
                    case 5 -> {for(int i=1;i<65;i++)bad.add(entry.copy());}
                }
                tool.getOrCreateTag().put("materialPouchV1",bad);var before=bad.copy();menu.broadcastChanges();
                h.assertTrue(menu.getSlot(0).getItem().isEmpty()&&PickaxePouch.preview(tool,0).isEmpty()&&PickaxePouch.amount(tool,0)==0,"malformed slot never advertised: "+variant);
                h.assertTrue(PickaxePouch.extract(tool,0,64).isEmpty()&&bad.equals(before),"malformed data not withdrawn or rewritten: "+variant);
            }
            tool.getOrCreateTag().put("materialPouchV1",valid.copy());menu.broadcastChanges();
            h.assertTrue(menu.getSlot(0).getItem().getHoverName().getString().endsWith(" × 4096")&&menu.getCarried().isEmpty(),"valid restored slot refreshes with full total and empty cursor");
        }finally{p.closeContainer();WorkQueue.cancel(p);MiningObservations.forget(p);}
        h.succeed();
    }

    @GameTest(template="empty",batch="pouch_incremental_view_r7") public static void changedMaterialRefreshDoesNotRebuildOtherVisibleStacks(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.EVENTIDE);var tool=p.getMainHandItem();
        PickaxePouch.insert(tool,new ItemStack(Items.DIAMOND,17));PickaxePouch.insert(tool,new ItemStack(Items.GOLD_INGOT,5));
        PickaxePouchMenu.open(p,tool);
        try{
            var menu=p.containerMenu;var diamond=menu.getSlot(0).getItem();var gold=menu.getSlot(1).getItem();
            PickaxePouch.insert(tool,new ItemStack(Items.DIAMOND,3));menu.broadcastChanges();
            h.assertTrue(menu.getSlot(0).getItem()!=diamond&&menu.getSlot(0).getItem().getCount()==20,"changed material rebuilt with latest total");
            h.assertTrue(menu.getSlot(1).getItem()==gold,"unchanged material retains detached display object");
            diamond=menu.getSlot(0).getItem();
            menu.clicked(26,1,net.minecraft.world.inventory.ClickType.PICKUP,p);
            h.assertTrue(menu.getSlot(0).getItem()==diamond&&menu.getSlot(1).getItem()==gold,"capture toggle only refreshes control, not materials");
            PickaxePouch.insert(tool,new ItemStack(Items.IRON_INGOT,7));menu.broadcastChanges();
            h.assertTrue(menu.getSlot(0).getItem()==diamond&&menu.getSlot(1).getItem()==gold&&menu.getSlot(2).getItem().is(Items.IRON_INGOT),"append retains unchanged slots and displays new material");
            PickaxePouch.extract(tool,0,64);menu.broadcastChanges();
            h.assertTrue(menu.getSlot(0).getItem().is(Items.GOLD_INGOT)&&menu.getSlot(0).getItem()!=gold&&menu.getSlot(1).getItem().is(Items.IRON_INGOT)&&menu.getSlot(2).getItem().isEmpty(),"compaction rebuilds shifted slots and clears removed tail");
            h.assertTrue(PickaxePouch.amount(tool,0)==5&&PickaxePouch.amount(tool,1)==7&&menu.getCarried().isEmpty(),"refreshes conserve storage and leave cursor empty");
        }finally{p.closeContainer();WorkQueue.cancel(p);MiningObservations.forget(p);}
        h.succeed();
    }

    private static final class CustomLootEntity extends net.minecraft.world.entity.item.ItemEntity {
        CustomLootEntity(net.minecraft.world.level.Level level,double x,double y,double z,ItemStack stack){super(level,x,y,z,stack);}
    }
    @GameTest(template="empty",batch="pouch_entity_metadata_r7") public static void entityDecoratedNativeDropsRemainInWorldWithoutLosingTheirMeaning(GameTestHelper h){
        for(int variant=0;variant<3;variant++){
            final int mode=variant;
            var p=SeismicReworkGameTests.player(h,ArtifactKind.EVENTIDE);var at=SeismicReworkGameTests.target(h,p);var tool=p.getMainHandItem();
            tool.getOrCreateTag().putBoolean("materialPouchEnabled",true);
            var observed=new java.util.concurrent.atomic.AtomicReference<net.minecraft.world.entity.item.ItemEntity>();
            java.util.function.Consumer<net.minecraftforge.event.entity.EntityJoinLevelEvent> decorate=event->{
                if(event.getLevel()!=h.getLevel()||event.getEntity().getClass()!=net.minecraft.world.entity.item.ItemEntity.class)return;
                var drop=(net.minecraft.world.entity.item.ItemEntity)event.getEntity();
                if(!drop.getItem().is(Items.COBBLESTONE)||drop.position().distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(at))>4)return;
                if(mode==0)drop.setCustomName(net.minecraft.network.chat.Component.literal("Foreign native loot"));
                else if(mode==1)drop.getPersistentData().putString("foreignLootContract","preserve-entity");
                else{
                    event.setCanceled(true);
                    var replacement=new CustomLootEntity(h.getLevel(),drop.getX(),drop.getY(),drop.getZ(),drop.getItem().copy());
                    observed.set(replacement);h.getLevel().addFreshEntity(replacement);return;
                }
                observed.set(drop);
            };
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL,false,net.minecraftforge.event.entity.EntityJoinLevelEvent.class,decorate);
            try{
                h.assertTrue(WorldSafety.mine(p,tool,ArtifactKind.EVENTIDE,at,h.getLevel().getBlockState(at)),"native transaction succeeds with decorated entity "+mode);
                var drops=h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new net.minecraft.world.phys.AABB(at).inflate(2));
                h.assertTrue(observed.get()!=null&&drops.size()==1&&drops.get(0)==observed.get(),"same decorated/replacement entity survives, exactly once "+mode);
                var drop=drops.get(0);
                h.assertTrue(drop.getItem().is(Items.COBBLESTONE)&&drop.getItem().getCount()==1&&!drop.getItem().hasTag()&&PickaxePouch.types(tool)==0,"ordinary stack stays native when entity is special "+mode);
                h.assertTrue(mode==0?drop.hasCustomName()&&drop.getCustomName().getString().equals("Foreign native loot"):mode==1?drop.getPersistentData().getString("foreignLootContract").equals("preserve-entity"):drop instanceof CustomLootEntity,"entity semantics intact "+mode);
            }finally{
                net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(decorate);
                for(var drop:h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new net.minecraft.world.phys.AABB(at).inflate(2)))drop.discard();
                WorkQueue.cancel(p);MiningObservations.forget(p);
            }
            // Listener is gone: ordinary native loot must still take the fast capture path.
            h.getLevel().setBlock(at,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),2);
            h.assertTrue(WorldSafety.mine(p,tool,ArtifactKind.EVENTIDE,at,h.getLevel().getBlockState(at))&&PickaxePouch.amount(tool,0)==1,"ordinary native capture resumes after special entity listener "+mode);
            h.assertTrue(h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new net.minecraft.world.phys.AABB(at).inflate(2)).isEmpty(),"ordinary control leaves no duplicate world entity "+mode);
        }
        h.succeed();
    }
}
