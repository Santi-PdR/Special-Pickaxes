package io.github.santipdr.specialpickaxes.test;

import io.github.santipdr.specialpickaxes.artifact.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.*;
import net.minecraftforge.gametest.*;

/** Real server menu operations for all redesigned owners and valid copies. */
@GameTestHolder("specialpickaxes")
@PrefixGameTestTemplate(false)
public final class RosterPouchMenuGameTests {
    private static int diamonds(net.minecraft.server.level.ServerPlayer p){
        int count=0;for(var stack:p.getInventory().items)if(stack.is(Items.DIAMOND))count+=stack.getCount();return count;
    }
    @GameTest(template="empty",batch="roster_pouch_menu_safety")
    public static void everyRedesignedPouchKeepsConservationAcrossRealMenuOperations(GameTestHelper h){
        int checked=0;
        for(var source:ArtifactKind.playableValues()){
            if(!SignatureExcavation.handles(source))continue;
            for(boolean copy:new boolean[]{false,true}){
                if(copy&&source==ArtifactKind.WORLDBREAKER)continue;
                var p=SeismicReworkGameTests.player(h,copy?ArtifactKind.WORLDBREAKER:source);var tool=p.getMainHandItem();
                if(copy)tool.getOrCreateTag().putString("copiedSkill",source.id);
                PickaxePouch.insert(tool,new ItemStack(Items.DIAMOND,128));PickaxePouchMenu.open(p,tool);
                try{
                    var menu=p.containerMenu;var before=tool.save(new net.minecraft.nbt.CompoundTag());
                    for(var type:ClickType.values())if(type!=ClickType.PICKUP&&type!=ClickType.QUICK_MOVE)
                        for(int slot:new int[]{-999,-1,0,26,27,Integer.MAX_VALUE})menu.clicked(slot,0,type,p);
                    for(int slot:new int[]{-999,-1,27,Integer.MAX_VALUE})menu.clicked(slot,0,ClickType.PICKUP,p);
                    for(int button:new int[]{-1,2,Integer.MAX_VALUE})menu.clicked(0,button,ClickType.PICKUP,p);
                    h.assertTrue(tool.save(new net.minecraft.nbt.CompoundTag()).equals(before)&&diamonds(p)==0&&menu.getCarried().isEmpty(),"unsupported clicks never move display, cursor, inventory or storage: "+source);
                    menu.clicked(0,1,ClickType.PICKUP,p);
                    h.assertTrue(diamonds(p)==1&&PickaxePouch.amount(tool,0)==127,"right click withdraws one, not display count");
                    // Leave exactly one space in an otherwise full inventory, then try 64.
                    int diamondSlot=-1;
                    for(int slot=0;slot<36;slot++){
                        var stack=p.getInventory().getItem(slot);
                        if(stack.is(Items.DIAMOND)){diamondSlot=slot;stack.setCount(63);}
                        else if(slot!=p.getInventory().selected)p.getInventory().setItem(slot,new ItemStack(Items.COBBLESTONE,64));
                    }
                    h.assertTrue(diamondSlot>=0,"withdrawn material has a native inventory slot");
                    menu.clicked(0,0,ClickType.QUICK_MOVE,p);
                    h.assertTrue(diamonds(p)==64&&PickaxePouch.amount(tool,0)==126,"partial inventory acceptance returns exact63 remainder");
                    menu.clicked(0,0,ClickType.PICKUP,p);
                    h.assertTrue(diamonds(p)==64&&PickaxePouch.amount(tool,0)==126&&menu.getCarried().isEmpty(),"full inventory returns all material, never spills to cursor");
                    // An equal replacement is not the original owner of this live menu.
                    var replacement=tool.copy();p.setItemInHand(InteractionHand.MAIN_HAND,replacement);
                    before=tool.save(new net.minecraft.nbt.CompoundTag());var replacementBefore=replacement.save(new net.minecraft.nbt.CompoundTag());
                    h.assertTrue(!menu.stillValid(p),"same-item/NBT replacement revokes live menu ownership");
                    menu.clicked(0,1,ClickType.PICKUP,p);menu.clicked(26,1,ClickType.PICKUP,p);
                    h.assertTrue(tool.save(new net.minecraft.nbt.CompoundTag()).equals(before)&&replacement.save(new net.minecraft.nbt.CompoundTag()).equals(replacementBefore)&&diamonds(p)==64,"stale menu cannot withdraw or toggle either owner");
                    p.setItemInHand(InteractionHand.MAIN_HAND,tool);p.closeContainer();PickaxePouchMenu.open(p,tool);menu=p.containerMenu;
                    menu.clicked(26,1,ClickType.PICKUP,p);p.closeContainer();PickaxePouchMenu.open(p,tool);
                    h.assertTrue(!tool.getTag().getBoolean("materialPouchEnabled")&&PickaxePouch.amount(tool,0)==126,"capture preference and exact contents survive reopen");
                    h.assertTrue(p.containerMenu.getCarried().isEmpty()&&!WorkQueue.busy(p)&&!IcarianFlight.active(p),"menu never starts mining or motion");
                    checked++;
                }finally{p.closeContainer();WorkQueue.cancel(p);MiningObservations.forget(p);}
            }
        }
        h.assertTrue(checked==21,"eleven native and ten valid copied storage owners checked");
        com.mojang.logging.LogUtils.getLogger().info("ROSTER_POUCH_MENU profiles={} invalid_clicks=inert partial_inventory=exact full_inventory=returned equal_replacement=revoked reopen=exact",checked);
        h.succeed();
    }
}
