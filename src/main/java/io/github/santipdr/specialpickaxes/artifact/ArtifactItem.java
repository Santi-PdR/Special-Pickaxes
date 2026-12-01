package io.github.santipdr.specialpickaxes.artifact;

import io.github.santipdr.specialpickaxes.SpecialPickaxes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;

public final class ArtifactItem extends PickaxeItem {
    private static final List<String> RETIRED_HUD_FIELDS=List.of("hudPrimary","hudAlternate","hudAlternateMax","hudStatus","hudPauseReason","hudCompleted","hudRecall","hudDomain","artifactWork","artifactMemory");
    public final ArtifactKind kind;
    public ArtifactItem(ArtifactKind kind) {
        super(SpecialPickaxes.TIER,1,-2.4F,new Item.Properties().fireResistant().rarity(kind==ArtifactKind.WORLDBREAKER||kind==ArtifactKind.INTERREGNUM||kind==ArtifactKind.ATLAS||kind==ArtifactKind.CHRONICLE||kind==ArtifactKind.TESSELLATOR||kind==ArtifactKind.EXODIUM||kind==ArtifactKind.IRIDIUM||kind==ArtifactKind.HELLSPEC?Rarity.EPIC:Rarity.RARE));this.kind=kind;
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
        var tool=player.getItemInHand(hand);
        if(hand!=InteractionHand.MAIN_HAND) return InteractionResultHolder.pass(tool);
        if(player.isShiftKeyDown()){
            if(player instanceof ServerPlayer server)PickaxePouchMenu.open(server,tool);
            return InteractionResultHolder.sidedSuccess(tool,level.isClientSide);
        }
        return InteractionResultHolder.pass(tool);
    }
    @Override public InteractionResult useOn(UseOnContext context) { return InteractionResult.PASS; }
    @Override public float getDestroySpeed(ItemStack stack,BlockState state) {
        if(!SignatureExcavation.handles(kind)&&ArtifactInteraction.regional(kind,ArtifactTooltips.mode(stack))&&stack.hasTag()){
            String status=stack.getTag().getString("artifactStatus");
            if(status.equals("selecting")||status.equals("preparing")||status.equals("ready"))return 1F;
        }
        if(!ArtifactTools.effective(state)&&!(kind!=ArtifactKind.IRIDIUM&&kind!=ArtifactKind.SEAM_RIPPER&&NaturalExcavationProgram.eligible(state)))return super.getDestroySpeed(stack,state);
        boolean ore=ArtifactOres.isOre(state),stone=MiningDesigns.matrix(state);
        return switch(kind){
            case PALIMPSEST->ore?192F:72F;case CHOIR->stone?96F:72F;case EVENTIDE->96F;
            case CRUCIBLE->MiningDesigns.crucibleGeology(state)?128F:72F;case INTERREGNUM->96F;
            case WORLDLOOM->stone?112F:72F;case ICARUS->96F;case AXIOM->ore?112F:72F;
            case WORLDBREAKER->144F;case EXODIUM->192F;case IRIDIUM->ore?256F:80F;case HELLSPEC->ore||stone?144F:80F;
            case SEAM_RIPPER->stone?160F:80F;
            default->64F;
        };
    }
    // Tier V still supports foreign ores without vanilla tool tags, but must honor explicit higher Forge tiers.
    @Override public boolean isCorrectToolForDrops(BlockState state) {
        return (ArtifactTools.effective(state)||kind!=ArtifactKind.IRIDIUM&&kind!=ArtifactKind.SEAM_RIPPER&&NaturalExcavationProgram.eligible(state))&&net.minecraftforge.common.TierSortingRegistry.isCorrectTierForDrops(SpecialPickaxes.TIER,state);
    }
    @Override public boolean isCorrectToolForDrops(ItemStack stack,BlockState state){return isCorrectToolForDrops(state);}
    @Override public boolean hurtEnemy(ItemStack stack,LivingEntity target,LivingEntity attacker) {
        boolean damaged=super.hurtEnemy(stack,target,attacker);
        if(damaged&&attacker instanceof ServerPlayer player) {
            if(!PassiveReactionContext.capture(player,target).allowed(kind))return damaged;
            switch(kind) {
                case PALIMPSEST -> { player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION,200,1,false,false,true)); player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.ABSORPTION,160,1,false,false,true)); }
                case CHOIR -> ArtifactPassives.grantCombatEffect(target,io.github.santipdr.specialpickaxes.SpecialPickaxes.FAULT_RESONANCE.get(),1,100);
                case EVENTIDE -> {
                    ArtifactPassives.grantCombatEffect(target,SpecialPickaxes.GRAVITIC_TETHER.get(),1,80);
                    var toward=player.position().subtract(target.position());double horizontalSqr=toward.x*toward.x+toward.z*toward.z;
                    if(horizontalSqr>.04D&&target.distanceToSqr(player)<=144D){
                        var tug=new net.minecraft.world.phys.Vec3(toward.x,0,toward.z).normalize().scale(.45D);
                        target.setDeltaMovement(target.getDeltaMovement().add(tug));target.hasImpulse=true;
                        ArtifactFeedback.gravityTether(player,target.position().add(0,.5D,0),player.getEyePosition());
                    }
                }
                case CRUCIBLE -> target.setSecondsOnFire(8);
                case INTERREGNUM -> ArtifactPassives.grantCombatEffect(target,SpecialPickaxes.STASIS_CRUSH.get(),0,160);
                case WORLDLOOM -> { player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.ABSORPTION,240,3,false,false,true)); player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE,100,0,false,false,true)); }
                case ICARUS -> { player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING,200,0,false,false,true)); player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.JUMP,160,1,false,false,true)); player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED,120,1,false,false,true)); }
                case AXIOM -> {
                    target.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.GLOWING,200,0,false,false,true));
                    ArtifactPassives.grantCombatEffect(target,SpecialPickaxes.NULL_MARK.get(),0,100);
                    ArtifactFeedback.burst(player,kind,target.blockPosition(),8);
                }
                case WORLDBREAKER -> player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE,100,1,false,false,true));
                default -> { }
            }
        }
        return damaged;
    }
    @Override public boolean canPerformAction(ItemStack stack,net.minecraftforge.common.ToolAction action) { return ArtifactTools.action(action); }
    @Override public int getEnchantmentLevel(ItemStack stack,net.minecraft.world.item.enchantment.Enchantment e) {
        int raw=EnchantmentScaling.level(stack,e);
        if(e==net.minecraft.world.item.enchantment.Enchantments.BLOCK_EFFICIENCY)return Math.min(46340,raw); // last safe vanilla int square
        if(e==net.minecraft.world.item.enchantment.Enchantments.BLOCK_FORTUNE)return EnchantmentScaling.fortune(raw);
        return Math.min(Integer.MAX_VALUE-1,raw); // vanilla Unbreaking adds one before nextInt
    }
    @Override public java.util.Map<net.minecraft.world.item.enchantment.Enchantment,Integer> getAllEnchantments(ItemStack stack){
        var result=new java.util.HashMap<net.minecraft.world.item.enchantment.Enchantment,Integer>();
        var stored=stack.getEnchantmentTags();
        for(int i=0;i<stored.size();i++){
            var key=net.minecraft.resources.ResourceLocation.tryParse(stored.getCompound(i).getString("id"));
            if(key==null)continue;
            var enchantment=net.minecraftforge.registries.ForgeRegistries.ENCHANTMENTS.getValue(key);
            if(enchantment==null)continue;
            int level=getEnchantmentLevel(stack,enchantment);if(level>0)result.put(enchantment,level);
        }
        return result;
    }
    @Override public boolean mineBlock(ItemStack tool,Level level,BlockState state,BlockPos pos,LivingEntity actor) {
        if(actor instanceof ServerPlayer p && !tool.isEmpty()) MiningObservations.capture(p,tool,kind,pos,state);
        return super.mineBlock(tool,level,state,pos,actor);
    }
    @Override public void inventoryTick(ItemStack tool,Level level,Entity entity,int slot,boolean selected) {
        super.inventoryTick(tool,level,entity,slot,selected);
        if(selected&&entity instanceof ServerPlayer&&!tool.getOrCreateTag().hasUUID("controlIdentity"))tool.getOrCreateTag().putUUID("controlIdentity",java.util.UUID.randomUUID());
        if(selected && entity instanceof ServerPlayer p && kind==ArtifactKind.LODESTAR)DirectAbilities.recordFootstep(p);
        if(selected && entity instanceof ServerPlayer p && p.tickCount%10==0) {
            ArtifactPassives.tick(p,kind);
            if(p.tickCount%100==0)ArtifactState.prune(p,kind);
            // Vanilla inventory synchronization carries the display data; client never authorizes work.
            var tag=tool.getOrCreateTag();tag.putInt("artifactActivationCost",EnchantmentScaling.activationCost(tool,kind));tag.remove("artifactCharge");tag.putInt("artifactCooldown",ArtifactConfig.COOLDOWN.get());
            tag.putInt("artifactMode",ArtifactState.mode(p,kind));
            if(SignatureExcavation.handles(kind)){
                // The shipped client has no HUD consumer. Do not dirty/synchronize
                // the whole tool (including its pouch) just to count down retired UI.
                RETIRED_HUD_FIELDS.forEach(tag::remove);
            }else{
                // Protected originals retain their existing telemetry path.
                tag.putInt("artifactWork",WorkQueue.remaining(p));
                var abilityState=ArtifactState.of(p,kind);long now=ArtifactState.now(p);
                tag.putInt("hudPrimary",PersistedCooldown.remaining(now,abilityState.getLong("ready"),Math.max(10,ArtifactConfig.COOLDOWN.get())));
                tag.putInt("hudAlternate",PersistedCooldown.remaining(now,abilityState.getLong("alternateReady"),AbilityCooldowns.alternateTicks()));
                tag.putInt("hudAlternateMax",AbilityCooldowns.alternateTicks());
                tag.putString("hudStatus",WorkQueue.status(p));tag.putString("hudPauseReason",WorkQueue.pauseReason(p));tag.putInt("hudCompleted",WorkQueue.completed(p));
                tag.putInt("hudRecall",DropRecall.remaining(p));tag.putBoolean("hudDomain",DomainFields.active(p));
                tag.putInt("artifactMemory",ArtifactState.of(p,kind).getList("memory",net.minecraft.nbt.Tag.TAG_COMPOUND).size());
            }
            SolarRupture.clearLegacyGuide(tool);
            ArtifactInteraction.display(p,tool,kind);
        }
    }
    /** Server progress/cooldown/pouch NBT updates must not replay the hand equip animation. */
    @Override public boolean shouldCauseReequipAnimation(ItemStack oldStack,ItemStack newStack,boolean slotChanged){
        return slotChanged||oldStack.getItem()!=newStack.getItem();
    }
    private static final java.util.Set<String> NON_MINING_FIELDS=java.util.Set.of(
            "Damage","materialPouchV1","materialPouchEnabled","artifactActivationCost","artifactCooldown",
            "artifactCharge","artifactModeName","artifactStatus","artifactProgress","artifactWork","artifactMemory",
            "hudPrimary","hudAlternate","hudAlternateMax","hudStatus","hudPauseReason","hudCompleted","hudRecall","hudDomain",
            "surveyGuidePos","surveyGuideUntil","surveyGuideDimension","surveyGuideOre","surveyGuideOwner");
    /** Ability loot/progress sync must not repeatedly restart a manual break beside the running job. */
    @Override public boolean shouldCauseBlockBreakReset(ItemStack oldStack,ItemStack newStack){
        if(!SignatureExcavation.handles(kind))return super.shouldCauseBlockBreakReset(oldStack,newStack);
        if(oldStack.isEmpty()||newStack.isEmpty()||oldStack.getItem()!=this||newStack.getItem()!=this)return true;
        var before=oldStack.getTag();var after=newStack.getTag();
        // Compare foreign/gameplay keys in place. In particular, do not copy or
        // deserialize the potentially full pouch merely to ignore its display/storage update.
        if(before!=null)for(String key:before.getAllKeys()){
            if(NON_MINING_FIELDS.contains(key))continue;
            if(after==null||!java.util.Objects.equals(before.get(key),after.get(key)))return true;
        }
        if(after!=null)for(String key:after.getAllKeys())
            if(!NON_MINING_FIELDS.contains(key)&&(before==null||!before.contains(key)))return true;
        return false;
    }
    @Override public boolean isFoil(ItemStack stack) { return false; }
    @Override public void appendHoverText(ItemStack stack,Level level,List<Component> lines,TooltipFlag flag) {
        boolean expanded=net.minecraftforge.fml.loading.FMLEnvironment.dist==net.minecraftforge.api.distmarker.Dist.CLIENT
                &&io.github.santipdr.specialpickaxes.client.ArtifactTooltipEvents.shiftDown();
        ArtifactTooltips.presentation(stack,kind,lines,expanded);
    }
}
