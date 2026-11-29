package io.github.santipdr.specialpickaxes.artifact;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.event.ForgeEventFactory;
import java.util.HashSet;
import java.util.UUID;

/** One atomic offhand furnace-recipe transaction. No fuel, XP, terrain, entities or inventory overflow. */
public final class HellspecForge {
    private static final HashSet<UUID> STARTING=new HashSet<>();
    private HellspecForge(){}
    public static boolean start(ServerPlayer player,ItemStack tool){
        if(!STARTING.add(player.getUUID()))return false;
        try{
            var context=HeldUtilityContext.capture(player,tool);
            if(!context.valid()||!(tool.getItem() instanceof ArtifactItem item)
                    ||ArtifactSkills.feedbackKind(tool,item.kind)!=ArtifactKind.HELLSPEC)return false;
            var input=player.getOffhandItem();
            if(input.isEmpty()||input.getCount()>64||input.getCount()>input.getMaxStackSize()
                    ||input.hasTag()||input.getItem() instanceof ArtifactItem)return false;
            var snapshot=input.serializeNBT();if(snapshot.contains("ForgeCaps"))return false;
            var container=new SimpleContainer(input.copyWithCount(1));
            var found=player.serverLevel().getRecipeManager().getRecipeFor(RecipeType.SMELTING,container,player.serverLevel());
            if(found.isEmpty())return false;var recipe=found.get();
            var output=recipe.assemble(container,player.serverLevel().registryAccess()).copy();
            if(output.isEmpty())return false;
            // Containers or custom remainders must never be silently destroyed by a portable forge.
            for(var remainder:recipe.getRemainingItems(container))if(!remainder.isEmpty())return false;
            long total=(long)output.getCount()*input.getCount();
            if(total<=0||total>Math.min(64,output.getMaxStackSize()))return false;
            output.setCount((int)total);
            if(!context.valid()||player.getOffhandItem()!=input||!input.serializeNBT().equals(snapshot))return false;
            if(!WorldSafety.allowed(player,ArtifactKind.HELLSPEC,player.blockPosition())||!context.valid()
                    ||player.getOffhandItem()!=input||!input.serializeNBT().equals(snapshot)
                    ||player.serverLevel().getRecipeManager().byKey(recipe.getId()).orElse(null)!=recipe)return false;
            // The whole result fits in the same slot; no partial consumption, secondary slot or world drops.
            input.shrink(input.getCount());
            player.setItemInHand(InteractionHand.OFF_HAND,output);
            // Publish native smelting notification only after commit, with the actual result stack.
            // Listeners may customize/move it; never overwrite them or claim a failed transaction afterwards.
            ForgeEventFactory.firePlayerSmeltedEvent(player,output);
            if(context.valid())AbilityVfx.infernalRift(player,player.blockPosition());
            return true;
        }finally{STARTING.remove(player.getUUID());}
    }
}
