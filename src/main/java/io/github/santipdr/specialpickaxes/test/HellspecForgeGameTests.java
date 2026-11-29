package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class HellspecForgeGameTests {
    @GameTest(template="empty",batch="hellspec_forge_atomic")
    public static void actualSecondarySmeltsExactStackAndPreservesReservePouchAndNativeEventEdits(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.HELLSPEC);var at=SeismicReworkGameTests.target(h,p);var input=new ItemStack(Items.RAW_IRON,64);p.setItemInHand(InteractionHand.OFF_HAND,input);
        var reserve=new ItemStack(Items.RAW_IRON,32);p.getInventory().setItem(10,reserve);var tool=p.getMainHandItem();PickaxePouch.insert(tool,new ItemStack(Items.RAW_IRON,16));int xp=p.totalExperience;int[] calls={0};
        java.util.function.Consumer<net.minecraftforge.event.entity.player.PlayerEvent.ItemSmeltedEvent> edit=event->{if(event.getEntity()==p){calls[0]++;h.assertTrue(event.getSmelting().getCount()==64,"one committed native result stack");event.getSmelting().setHoverName(net.minecraft.network.chat.Component.literal("Native listener kept"));}};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL,false,net.minecraftforge.event.entity.player.PlayerEvent.ItemSmeltedEvent.class,edit);
        try{
            h.assertTrue(ArtifactSkills.use(p,tool,ArtifactKind.HELLSPEC),"real secondary uses furnace recipe instead of excavation");
            h.assertTrue(input.isEmpty()&&p.getOffhandItem().is(Items.IRON_INGOT)&&p.getOffhandItem().getCount()==64&&p.getOffhandItem().hasCustomHoverName()&&calls[0]==1,"exact64 input consumed,64 native output and listener metadata preserved");
            h.assertTrue(reserve.getCount()==32&&PickaxePouch.amount(tool,0)==16&&p.totalExperience==xp&&!WorkQueue.busy(p)&&h.getLevel().getBlockState(at).is(Blocks.STONE),"no reserve/pouch consumption, XP, mining or terrain edit");
            h.assertTrue(!ArtifactSkills.use(p,tool,ArtifactKind.HELLSPEC)&&calls[0]==1,"cooldown blocks repeat notification or conversion");
        }finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(edit);MiningObservations.forget(p);}h.succeed();
    }
    @GameTest(template="empty",batch="hellspec_forge_reject")
    public static void taggedUnsmeltableAndIllegalStacksAreRejectedWithoutConsumption(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.HELLSPEC);var tagged=new ItemStack(Items.RAW_IRON,16);tagged.setHoverName(net.minecraft.network.chat.Component.literal("Keep data"));
        for(var input:java.util.List.of(tagged,new ItemStack(Items.DIAMOND,16),new ItemStack(Items.RAW_IRON,65))){
            var before=input.serializeNBT();p.setItemInHand(InteractionHand.OFF_HAND,input);
            h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.HELLSPEC)&&p.getOffhandItem()==input&&input.serializeNBT().equals(before)&&!ArtifactState.of(p,ArtifactKind.HELLSPEC).contains("alternateReady"),"unsafe/no recipe input untouched, no cooldown");
        }MiningObservations.forget(p);h.succeed();
    }
    @GameTest(template="empty",batch="hellspec_forge_callback")
    public static void permissionCallbackCannotReenterOrSwapInputAndConsumeOldReference(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.HELLSPEC);var input=new ItemStack(Items.RAW_IRON,16);var replacement=new ItemStack(Items.DIAMOND,7);p.setItemInHand(InteractionHand.OFF_HAND,input);int[] calls={0};
        java.util.function.Consumer<io.github.santipdr.specialpickaxes.ability.AbilityUseEvent> swap=event->{if(event.player==p){calls[0]++;h.assertTrue(!HellspecForge.start(p,p.getMainHandItem()),"recursive forging denied");p.setItemInHand(InteractionHand.OFF_HAND,replacement);}};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL,false,io.github.santipdr.specialpickaxes.ability.AbilityUseEvent.class,swap);
        try{h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.HELLSPEC)&&calls[0]==1&&p.getOffhandItem()==replacement&&replacement.getCount()==7&&input.getCount()==16&&!ArtifactState.of(p,ArtifactKind.HELLSPEC).contains("alternateReady"),"external source swap preserved, original not consumed or replaced by free result");}
        finally{net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(swap);MiningObservations.forget(p);}h.succeed();
    }
    @GameTest(template="empty",batch="hellspec_forge_custom_recipe")
    public static void recipeOutputMetadataRemaindersAndStackCapacityAreRespected(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.HELLSPEC);var manager=h.getLevel().getRecipeManager();var original=new java.util.ArrayList<Recipe<?>>(manager.getRecipes());
        var result=new ItemStack(Items.BREAD,2);result.setHoverName(net.minecraft.network.chat.Component.literal("Native recipe metadata"));var remainder=new java.util.concurrent.atomic.AtomicBoolean(true);
        var recipe=new SmeltingRecipe(new net.minecraft.resources.ResourceLocation("specialpickaxes","forge_fixture"),"",CookingBookCategory.MISC,Ingredient.of(Items.STICK),result,100,200){
            @Override public net.minecraft.core.NonNullList<ItemStack> getRemainingItems(net.minecraft.world.Container container){return net.minecraft.core.NonNullList.withSize(container.getContainerSize(),remainder.get()?new ItemStack(Items.BUCKET):ItemStack.EMPTY);}
        };
        var all=new java.util.ArrayList<Recipe<?>>(original);all.add(recipe);manager.replaceRecipes(all);
        try{
            var input=new ItemStack(Items.STICK,3);p.setItemInHand(InteractionHand.OFF_HAND,input);
            h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.HELLSPEC)&&input.getCount()==3,"recipe remainder not silently deleted");
            remainder.set(false);input=new ItemStack(Items.STICK,40);p.setItemInHand(InteractionHand.OFF_HAND,input);
            h.assertTrue(!ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.HELLSPEC)&&input.getCount()==40,"80 outputs cannot overflow a64 slot or partially consume source");
            input=new ItemStack(Items.STICK,3);p.setItemInHand(InteractionHand.OFF_HAND,input);int xp=p.totalExperience;
            h.assertTrue(ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.HELLSPEC)&&input.isEmpty()&&p.getOffhandItem().is(Items.BREAD)&&p.getOffhandItem().getCount()==6&&p.getOffhandItem().hasCustomHoverName()&&p.totalExperience==xp,"native ratio2 and output metadata kept, no recipeXP farm");
        }finally{manager.replaceRecipes(original);MiningObservations.forget(p);}h.succeed();
    }
    @GameTest(template="empty",batch="hellspec_forge_copy")
    public static void worldbreakerCopiesOffhandForgeInsteadOfExcavation(GameTestHelper h){
        var p=SeismicReworkGameTests.player(h,ArtifactKind.WORLDBREAKER);p.getMainHandItem().getOrCreateTag().putString("copiedSkill",ArtifactKind.HELLSPEC.id);p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.RAW_GOLD,8));
        h.assertTrue(ArtifactSkills.use(p,p.getMainHandItem(),ArtifactKind.WORLDBREAKER)&&!WorkQueue.busy(p)&&p.getOffhandItem().is(Items.GOLD_INGOT)&&p.getOffhandItem().getCount()==8,"copy processes same native recipe without another mining job");MiningObservations.forget(p);h.succeed();
    }
}
