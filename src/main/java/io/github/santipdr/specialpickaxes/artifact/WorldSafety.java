package io.github.santipdr.specialpickaxes.artifact;

import io.github.santipdr.specialpickaxes.ability.AbilityUseEvent;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.minecraftforge.common.*;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.ForgeEventFactory;
import java.util.*;

/** Conservative mutation boundary. No inventories, falling blocks, machinery, arbitrary mod callbacks or ores in swaps. */
public final class WorldSafety {
    private static final Set<Block> MATTER=Set.of(Blocks.STONE,Blocks.COBBLESTONE,Blocks.DEEPSLATE,
        Blocks.COBBLED_DEEPSLATE,Blocks.GRANITE,Blocks.DIORITE,Blocks.ANDESITE,Blocks.TUFF,
        Blocks.STONE_BRICKS,Blocks.BRICKS,Blocks.DEEPSLATE_BRICKS,Blocks.DEEPSLATE_TILES,Blocks.BLACKSTONE,Blocks.POLISHED_BLACKSTONE,
        Blocks.QUARTZ_BLOCK,Blocks.SMOOTH_QUARTZ,Blocks.TERRACOTTA,Blocks.GLASS,Blocks.OAK_PLANKS,Blocks.SPRUCE_PLANKS,Blocks.BIRCH_PLANKS,
        Blocks.JUNGLE_PLANKS,Blocks.ACACIA_PLANKS,Blocks.DARK_OAK_PLANKS,Blocks.MANGROVE_PLANKS,Blocks.CHERRY_PLANKS,
        Blocks.CALCITE,Blocks.BASALT,Blocks.SMOOTH_BASALT,Blocks.OBSIDIAN,Blocks.END_STONE,Blocks.NETHERRACK,
        Blocks.DIRT,Blocks.COARSE_DIRT,Blocks.GRASS_BLOCK,Blocks.PODZOL,Blocks.ROOTED_DIRT,Blocks.GRAVEL,Blocks.DRIPSTONE_BLOCK,Blocks.POINTED_DRIPSTONE);
    private WorldSafety() {}
    private record NativeBreak(ServerPlayer player,ItemStack tool,BlockPos pos,BlockState expected,ArtifactKind kind,boolean naturalOnly,net.minecraft.server.level.ServerLevel level,Vec3 origin,HeldSkillLease skill){}
    private static final ThreadLocal<NativeBreak> NATIVE_BREAK=new ThreadLocal<>();
    private static final ThreadLocal<java.util.function.BooleanSupplier> MINING_LEASE=new ThreadLocal<>();
    private static boolean miningLeaseActive(){var guard=MINING_LEASE.get();return guard==null||guard.getAsBoolean();}
    public static boolean changedDuringBreakEvent(ServerPlayer p,BlockPos pos){
        var context=NATIVE_BREAK.get();return context!=null&&context.player()==p&&context.pos().equals(pos)
            &&(!context.skill().valid()||!sameActor(p,context.level(),context.origin(),context.tool(),pos)||p.serverLevel().getBlockState(pos)!=context.expected()||barrier(p,pos)
                    ||context.naturalOnly()&&PlayerPlacedBlocks.get(p.serverLevel()).contains(pos));
    }
    static boolean capturesIridiumDrops(){
        var context=NATIVE_BREAK.get();return context!=null&&context.kind()==ArtifactKind.IRIDIUM&&ArtifactOres.isOre(context.expected());
    }
    public static void tagIridiumDrop(net.minecraft.world.entity.Entity entity,net.minecraft.server.level.ServerLevel level){
        var context=NATIVE_BREAK.get();
        if(!(entity instanceof net.minecraft.world.entity.item.ItemEntity drop)||context==null||context.player().serverLevel()!=level)return;
        if(context.kind()!=ArtifactKind.IRIDIUM||!ArtifactOres.isOre(context.expected()))return;
        OreDropHighlight.mark(drop,context.player());
    }
    /** Capture only synchronous ability loot, after other normal-priority spawn listeners. */
    public static void capturePouchDrop(net.minecraftforge.event.entity.EntityJoinLevelEvent event){
        if(event.isCanceled()||!(event.getEntity() instanceof net.minecraft.world.entity.item.ItemEntity drop))return;
        var context=NATIVE_BREAK.get();if(context==null||event.getLevel()!=context.level())return;
        // Protected originals keep their existing drop paths.
        if(context.kind()==ArtifactKind.IRIDIUM||context.kind()==ArtifactKind.SEAM_RIPPER)return;
        var p=context.player();var tool=context.tool();
        if(!p.isAlive()||p.isRemoved()||p.serverLevel()!=context.level()||!p.position().equals(context.origin())
                ||p.getMainHandItem()!=tool||tool.isEmpty()||!context.skill().valid()||!miningLeaseActive()
                ||!tool.hasTag()||!tool.getTag().getBoolean("materialPouchEnabled")
                ||drop.position().distanceToSqr(Vec3.atCenterOf(context.pos()))>4)return;
        // Stack data is not the whole drop contract: mods can attach meaning to
        // the entity itself. Keep custom entities/names/Forge persistent data native.
        // Do not serialize every entity on this hot path merely to inspect metadata.
        if(drop.getClass()!=net.minecraft.world.entity.item.ItemEntity.class||drop.hasCustomName()
                ||!drop.getPersistentData().isEmpty())return;
        var original=drop.getItem();var rest=PickaxePouch.insert(tool,original);
        if(rest.getCount()==original.getCount())return;
        if(rest.isEmpty())event.setCanceled(true);else drop.setItem(rest);
    }
    public static boolean inert(BlockState state) { return !state.is(Blocks.BEDROCK)&&!state.hasBlockEntity()&&state.getFluidState().isEmpty()&&!ArtifactOres.isOre(state)
        &&(MATTER.contains(state.getBlock())||state.is(Tags.Blocks.STONE)||state.is(BlockTags.DIRT)||state.is(Tags.Blocks.GRAVEL)
            ||state.is(ArtifactTags.Blocks.GEOLOGY)&&MiningDesigns.matrix(state))
        && state==state.getBlock().defaultBlockState(); }
    public static boolean allowed(ServerPlayer p, ArtifactKind kind, BlockPos pos) {
        var level=p.serverLevel();
        return allowedWithoutEvent(p,level,pos)
                &&!MinecraftForge.EVENT_BUS.post(new AbilityUseEvent(p,kind.id,pos))
                // A claim listener can teleport, kill or revoke build permission without cancelling.
                &&p.serverLevel()==level&&allowedWithoutEvent(p,level,pos);
    }
    /** No new callbacks: validate a transaction's actor after external Forge listeners return. */
    private static boolean sameActor(ServerPlayer p,net.minecraft.server.level.ServerLevel level,Vec3 origin,ItemStack tool,BlockPos pos){
        return p.serverLevel()==level&&p.position().equals(origin)&&p.getMainHandItem()==tool&&!tool.isEmpty()
                &&miningLeaseActive()&&allowedWithoutEvent(p,level,pos);
    }
    private static boolean allowedWithoutEvent(ServerPlayer p,net.minecraft.server.level.ServerLevel level,BlockPos pos){
        double range=ArtifactConfig.RANGE.get();
        return p.isAlive()&&!p.isRemoved()&&!p.isSpectator()&&p.mayBuild()&&!level.isOutsideBuildHeight(pos)
                &&p.distanceToSqr(pos.getX()+.5D,pos.getY()+.5D,pos.getZ()+.5D)<=range*range
                &&level.hasChunkAt(pos)&&level.getWorldBorder().isWithinBounds(pos)&&level.mayInteract(p,pos);
    }
    /** Physical barriers: query the level Fluid API as well as the block state. */
    public static boolean barrier(ServerPlayer p,BlockPos pos){
        var level=p.serverLevel();if(!level.hasChunkAt(pos)||level.isOutsideBuildHeight(pos))return true;
        var state=level.getBlockState(pos);
        return state.is(Blocks.BEDROCK)||!level.getFluidState(pos).isEmpty()||!state.getFluidState().isEmpty()||state.hasBlockEntity()||state.getDestroySpeed(level,pos)<0;
    }
    public static boolean directionClear(ServerPlayer p,ItemStack tool,ArtifactKind kind,BlockPos pos){
        return allowed(p,kind,pos)&&!barrier(p,pos)&&(p.serverLevel().getBlockState(pos).isAir()||harvestable(p,tool,pos));
    }
    public static boolean harvestable(ServerPlayer p, ItemStack tool, BlockPos pos) {
        if(barrier(p,pos))return false;
        var level=p.serverLevel();var s=level.getBlockState(pos);
        return !tool.isEmpty() && p.getMainHandItem()==tool && !s.isAir() && !s.hasBlockEntity()
            && s.getFluidState().isEmpty() && s.getDestroySpeed(level,pos)>=0
            && tool.isCorrectToolForDrops(s);
    }
    public static boolean mine(ServerPlayer p,ItemStack tool,ArtifactKind kind,BlockPos pos,BlockState expected) {
        return mine(p,tool,kind,pos,expected,true);
    }
    /** Queue callers have already checked local drop pressure in this same server tick. */
    static boolean mineQueued(ServerPlayer p,ItemStack tool,ArtifactKind kind,BlockPos pos,BlockState expected) {
        return mine(p,tool,kind,pos,expected,false);
    }
    static boolean mineNaturalQueued(ServerPlayer p,ItemStack tool,ArtifactKind kind,BlockPos pos,BlockState expected){
        return mine(p,tool,kind,pos,expected,false,true);
    }
    /** Optional equipment transaction guard survives both ability and Forge break callbacks. */
    static boolean mineNaturalLeased(ServerPlayer p,ItemStack tool,ArtifactKind kind,BlockPos pos,BlockState expected,java.util.function.BooleanSupplier guard){
        var previous=MINING_LEASE.get();
        MINING_LEASE.set(previous==null?guard:()->previous.getAsBoolean()&&guard.getAsBoolean());
        try{return miningLeaseActive()&&mineNaturalQueued(p,tool,kind,pos,expected);}
        finally{if(previous==null)MINING_LEASE.remove();else MINING_LEASE.set(previous);}
    }
    private static boolean mine(ServerPlayer p,ItemStack tool,ArtifactKind kind,BlockPos pos,BlockState expected,boolean checkDropPressure){
        return mine(p,tool,kind,pos,expected,checkDropPressure,false);
    }
    private static boolean mine(ServerPlayer p,ItemStack tool,ArtifactKind kind,BlockPos pos,BlockState expected,boolean checkDropPressure,boolean naturalOnly) {
        var level=p.serverLevel();var origin=p.position();var skill=HeldSkillLease.capture(tool);
        if(!allowed(p,kind,pos) || !skill.valid() || !sameActor(p,level,origin,tool,pos) || level.getBlockState(pos)!=expected || !harvestable(p,tool,pos)
                ||naturalOnly&&PlayerPlacedBlocks.get(level).contains(pos)) return false;
        // Backpressure: do not destroy another block into a dense pile of uncollected drops.
        // Item density never blocks mining; scheduler work budgets remain bounded.
        // Keep the exact break context through item spawning so Iridium can tag only these drops.
        var previous=NATIVE_BREAK.get();NATIVE_BREAK.set(new NativeBreak(p,tool,pos.immutable(),expected,kind,naturalOnly,level,origin,skill));
        boolean mined;
        try{mined=p.gameMode.destroyBlock(pos);}finally{if(previous==null)NATIVE_BREAK.remove();else NATIVE_BREAK.set(previous);}
        return mined;
    }
    public static boolean dropPressure(ServerPlayer p,BlockPos pos){
        int[] found={0};
        p.serverLevel().getEntities().get(net.minecraft.world.level.entity.EntityTypeTest.forClass(net.minecraft.world.entity.item.ItemEntity.class),
                new AABB(pos).inflate(8),drop->{
                    if(drop.isAlive()&&++found[0]>=256)return net.minecraft.util.AbortableIterationConsumer.Continuation.ABORT;
                    return net.minecraft.util.AbortableIterationConsumer.Continuation.CONTINUE;
                });
        return found[0]>=256;
    }
    /** Avoid entity queries and false pauses unless this exact block is still a permitted mining target. */
    static boolean backpressuredMine(ServerPlayer p,ItemStack tool,ArtifactKind kind,BlockPos pos,BlockState expected){
        return false; // Loot density is not a mining permission or a pause condition.
    }
    private static boolean breakPermission(ServerPlayer p,BlockPos pos) {
        return ForgeHooks.onBlockBreakEvent(p.serverLevel(),p.gameMode.getGameModeForPlayer(),p,pos)>=0;
    }
    private static boolean emptyForPlacement(ServerPlayer p,BlockPos pos,BlockState state) {
        return p.serverLevel().getBlockState(pos).isAir() && state.canSurvive(p.serverLevel(),pos)
            && p.serverLevel().isUnobstructed(state,pos,net.minecraft.world.phys.shapes.CollisionContext.empty());
    }
    private static void restoreOwned(net.minecraft.server.level.ServerLevel level,BlockSnapshot snapshot,BlockPos pos,BlockState placed){
        // Roll back our tentative write, never a fluid/bedrock/machine installed by
        // another listener. Unconditional rollback would destructively overwrite it.
        if(level.hasChunkAt(pos)&&level.getBlockState(pos)==placed&&level.getFluidState(pos).isEmpty()&&placed.getFluidState().isEmpty())snapshot.restore(true,false);
    }
    public static boolean placePaid(ServerPlayer p,ItemStack tool,ArtifactKind kind,BlockPos pos,BlockState state){
        return placePaid(p,tool,kind,pos,state,false);
    }
    public static boolean placePaidOffhand(ServerPlayer p,ItemStack tool,ArtifactKind kind,BlockPos pos,BlockState state){
        return placePaid(p,tool,kind,pos,state,true);
    }
    public static boolean placePaidBridge(ServerPlayer p,ItemStack tool,ArtifactKind kind,BlockPos pos,BlockState state){
        return kind==ArtifactKind.WORLDLOOM&&placePaid(p,tool,kind,pos,state,true,true);
    }
    private static boolean placePaid(ServerPlayer p,ItemStack tool,ArtifactKind kind,BlockPos pos,BlockState state,boolean offhandOnly){
        return placePaid(p,tool,kind,pos,state,offhandOnly,false);
    }
    private static boolean placePaid(ServerPlayer p,ItemStack tool,ArtifactKind kind,BlockPos pos,BlockState state,boolean offhandOnly,boolean headroom) {
        var level=p.serverLevel();var origin=p.position();boolean creativeAtStart=p.isCreative();
        // A copied causeway owns this exact source/mode even inside placement callbacks.
        // Other (including protected original) placers keep their existing contract.
        var bridgeSkill=headroom?HeldSkillLease.capture(tool):null;
        if(!allowed(p,kind,pos) || bridgeSkill!=null&&!bridgeSkill.valid() || p.isCreative()!=creativeAtStart || !sameActor(p,level,origin,tool,pos) || barrier(p,pos) || !(inert(state)||offhandOnly&&kind==ArtifactKind.WORLDLOOM&&BridgeDesign.allowedStair(state))
                || (headroom||offhandOnly&&kind==ArtifactKind.WORLDLOOM&&BridgeDesign.stairMaterial(state))&&!BridgeDesign.clearance(level,pos) || !emptyForPlacement(p,pos,state) || tool.isEmpty() || p.getMainHandItem()!=tool) return false;
        int paymentSlot=-1;
        if(!p.isCreative()) {
            int first=offhandOnly?p.getInventory().getContainerSize()-1:0;
            for(int i=first;i<p.getInventory().getContainerSize();i++) {
                var stack=p.getInventory().getItem(i);
                if(stack.is(state.getBlock().asItem()) && !stack.hasTag()) { paymentSlot=i;break; }
            }
            if(paymentSlot<0) return false;
        }
        var payment=paymentSlot<0?ItemStack.EMPTY:p.getInventory().getItem(paymentSlot);
        var snapshot=BlockSnapshot.create(level.dimension(),level,pos);
        boolean accepted=false;
        try {
            if(!level.setBlock(pos,state,2) || ForgeEventFactory.onBlockPlace(p,snapshot,Direction.UP)
                    || p.isCreative()!=creativeAtStart || !sameActor(p,level,origin,tool,pos) || !level.hasChunkAt(pos) || level.getBlockState(pos)!=state
                    || headroom&&(!bridgeSkill.valid()||!BridgeDesign.clearance(level,pos))) return false;
            if(!p.isCreative()) {
                // A listener may replace/remove the payment stack. Never place for free after such a change.
                if(p.getInventory().getItem(paymentSlot)!=payment || payment.isEmpty()
                        || !payment.is(state.getBlock().asItem()) || payment.hasTag()) return false;
                payment.shrink(1);
            }
            accepted=true;return true;
        } finally {
            if(!accepted) restoreOwned(level,snapshot,pos,state);
            else level.blockUpdated(pos,state.getBlock());
        }
    }
    public static boolean transmute(ServerPlayer p,ItemStack tool,ArtifactKind kind,BlockPos pos,BlockState expected,BlockState next) {
        var level=p.serverLevel();var origin=p.position();
        boolean crucibleSource=kind==ArtifactKind.CRUCIBLE&&crucibleSource(p,pos,expected);
        boolean validSource=kind==ArtifactKind.CRUCIBLE?crucibleSource:inert(expected);
        boolean validTool=kind==ArtifactKind.CRUCIBLE
                ?p.getMainHandItem()==tool&&!tool.isEmpty()
                :harvestable(p,tool,pos);
        if(expected==next || !validSource || !inert(next) || !allowed(p,kind,pos)
                || !validTool || p.serverLevel().getBlockState(pos)!=expected
                || barrier(p,pos) || !breakPermission(p,pos)) return false;
        // Break-permission listeners may move the actor, revoke permissions or mark a same-state replacement.
        if(!sameActor(p,level,origin,tool,pos)||level.getBlockState(pos)!=expected||barrier(p,pos)
                ||kind==ArtifactKind.CRUCIBLE&&!crucibleSource(p,pos,expected)) return false;
        var snapshot=BlockSnapshot.create(level.dimension(),level,pos);boolean accepted=false;
        try {
            if(!level.setBlock(pos,next,2)) return false;
            accepted=!ForgeEventFactory.onBlockPlace(p,snapshot,Direction.UP) && level.getBlockState(pos)==next
                && sameActor(p,level,origin,tool,pos);
            return accepted;
        } finally {
            if(!accepted) restoreOwned(level,snapshot,pos,next);
            else level.blockUpdated(pos,next.getBlock());
        }
    }
    static boolean crucibleSource(ServerPlayer p,BlockPos pos,BlockState state){
        if(PlayerPlacedBlocks.get(p.serverLevel()).contains(pos)||!MiningDesigns.crucibleGeology(state)
                ||state.hasBlockEntity()||!state.getFluidState().isEmpty()||state.is(Blocks.BEDROCK)
                ||state.getDestroySpeed(p.serverLevel(),pos)<0)return false;
        var id=ForgeRegistries.BLOCKS.getKey(state.getBlock());
        return id==null||!id.getNamespace().equals("securitycraft")
                ||!(id.getPath().contains("reinforced")||id.getPath().contains("admin"));
    }
    public static boolean vacant(BlockState s) { return s.is(Blocks.AIR) || s.is(Blocks.CAVE_AIR) || s.is(Blocks.VOID_AIR); }
    public static boolean exchange(ServerPlayer p,ItemStack tool,BlockPos a,BlockPos b,BlockState sa,BlockState sb) {
        var level=p.serverLevel();var origin=p.position();
        var kind=tool.getItem() instanceof ArtifactItem item?item.kind:ArtifactKind.ATLAS;
        if(barrier(p,a)||barrier(p,b)||a.equals(b) || sa==sb || vacant(sa) && vacant(sb) || !(inert(sa) || vacant(sa))
                || !(inert(sb) || vacant(sb)) || !allowed(p,kind,a)
                || !allowed(p,kind,b)) return false;
        if(!sameActor(p,level,origin,tool,a)||!sameActor(p,level,origin,tool,b))return false;
        if(level.getBlockState(a)!=sa || level.getBlockState(b)!=sb || tool.isEmpty() || p.getMainHandItem()!=tool) return false;
        if(!vacant(sa) && (!harvestable(p,tool,a) || !breakPermission(p,a))) return false;
        if(!vacant(sb) && (!harvestable(p,tool,b) || !breakPermission(p,b))) return false;
        if(vacant(sa) && !emptyForPlacement(p,a,sb) || vacant(sb) && !emptyForPlacement(p,b,sa)) return false;
        if(!sameActor(p,level,origin,tool,a)||!sameActor(p,level,origin,tool,b)
                ||level.getBlockState(a)!=sa||level.getBlockState(b)!=sb||barrier(p,a)||barrier(p,b))return false;
        var oldA=BlockSnapshot.create(level.dimension(),level,a);var oldB=BlockSnapshot.create(level.dimension(),level,b);
        boolean accepted=false;
        try {
            if(!level.setBlock(a,sb,2) || !level.setBlock(b,sa,2)) return false;
            accepted=(vacant(sb) || !ForgeEventFactory.onBlockPlace(p,oldA,Direction.UP))
                // Stop between callbacks: a listener may move or disqualify the actor.
                && sameActor(p,level,origin,tool,a)&&sameActor(p,level,origin,tool,b)
                && level.getBlockState(a)==sb&&level.getBlockState(b)==sa
                && (vacant(sa) || !ForgeEventFactory.onBlockPlace(p,oldB,Direction.UP))
                && sameActor(p,level,origin,tool,a)&&sameActor(p,level,origin,tool,b)
                && level.getBlockState(a)==sb&&level.getBlockState(b)==sa;
            return accepted;
        } finally {
            if(!accepted) { restoreOwned(level,oldA,a,sb);restoreOwned(level,oldB,b,sa); }
            else { level.blockUpdated(a,sb.getBlock());level.blockUpdated(b,sa.getBlock()); }
        }
    }
    public static boolean freeBody(ServerPlayer p,Vec3 feet) {
        if(!Double.isFinite(feet.x)||!Double.isFinite(feet.y)||!Double.isFinite(feet.z))return false;
        var level=p.serverLevel();var box=p.getBoundingBox().move(feet.subtract(p.position()));
        if(box.minY<level.getMinBuildHeight() || box.maxY>=level.getMaxBuildHeight() || !level.getWorldBorder().isWithinBounds(box)) return false;
        for(BlockPos pos:BlockPos.betweenClosed(BlockPos.containing(box.minX,box.minY,box.minZ),BlockPos.containing(box.maxX,box.maxY,box.maxZ)))
            if(!level.hasChunkAt(pos) || !level.getFluidState(pos).isEmpty() || !level.mayInteract(p,pos)) return false;
        return level.noCollision(p,box);
    }
    public static boolean move(ServerPlayer p,Vec3 target) { return move(p,target,ArtifactKind.ICARUS); }
    public static boolean move(ServerPlayer p,Vec3 target,ArtifactKind kind) {
        var origin=p.position();var level=p.serverLevel();var tool=p.getMainHandItem();
        var delta=target.subtract(origin);double distance=delta.length();
        if(!Double.isFinite(distance)||distance>8||p.isPassenger()||p.isSleeping())return false;
        int steps=Math.max(1,(int)Math.ceil(distance/.2D));
        for(int i=1;i<=steps;i++){
            var point=origin.add(delta.scale(i/(double)steps));
            if(!freeBody(p,point)||!allowed(p,kind,BlockPos.containing(point)))return false;
            // Permission callbacks may move the player or build an obstacle after the first body check.
            // Never overwrite that external movement or finish a path checked in another level.
            if(p.serverLevel()!=level||!p.position().equals(origin)||p.getMainHandItem()!=tool
                    ||p.isPassenger()||p.isSleeping()||!freeBody(p,point))return false;
        }
        p.connection.teleport(target.x,target.y,target.z,p.getYRot(),p.getXRot());return true;
    }
}
