package io.github.santipdr.specialpickaxes.artifact;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;
import java.util.*;

/** No player, item entity, AI/NBT flag or block-entity ticking is changed by these fields. */
public final class DomainFields {
    private static final int FIELD_ENTITY_SCAN_BUDGET=1024;
    private static final int EVENTIDE_COLLAPSE_CHARGE=24;
    private static final int EVENTIDE_COLLAPSE_RADIUS=16;
    private static final int EVENTIDE_COLLAPSE_DROP_CAP=64;
    private static final int CRUCIBLE_PROJECTILE_INSPECTION_BUDGET=256;
    private record Frozen(Entity entity,Vec3 position,Vec3 velocity) {}
    private static final class StasisPulse {
        final ServerPlayer owner;final ItemStack tool;final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension;
        final Map<UUID,Frozen> frozen;final long expires;
        StasisPulse(ServerPlayer owner,ItemStack tool,Map<UUID,Frozen> frozen,int duration){
            this.owner=owner;this.tool=tool;this.dimension=owner.level().dimension();this.frozen=frozen;this.expires=ArtifactState.now(owner)+duration;
        }
    }
    private static final class Field {
        final ServerPlayer owner;final ItemStack tool;final ArtifactKind kind;final HeldSkillLease skill;BlockPos center;final int radius;
        final int mode;
        final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension;
        final Map<UUID,Frozen> frozen=new HashMap<>();final Set<UUID> observed=new HashSet<>();long expires,collapsePullUntil,lastWardCueTick=-5;int gravityCharge;
        Field(ServerPlayer p,ItemStack tool,ArtifactKind kind,BlockPos center,int radius,int duration) {
            owner=p;dimension=p.level().dimension();this.tool=tool;this.kind=kind;skill=HeldSkillLease.capture(tool);this.center=center;this.radius=radius;mode=kind==ArtifactKind.INTERREGNUM&&tool.getItem() instanceof ArtifactItem item&&item.kind==ArtifactKind.WORLDBREAKER
                    ?Math.floorMod(tool.getOrCreateTag().getInt("copiedMode"),2):ArtifactState.mode(p,kind);expires=ArtifactState.now(p)+duration;
        }
    }
    private static final Map<UUID,Field> FIELDS=new HashMap<>();
    private static final Map<UUID,StasisPulse> PULSES=new HashMap<>();
    /** Membership counts keep combat-event lookups constant-time when fields overlap. */
    private static final Map<UUID,Integer> FROZEN_ENTITIES=new HashMap<>();
    private DomainFields() {}
    private static boolean projectileEntity(Entity entity){return JegProjectileCompat.isProjectile(entity);}
    private static boolean hostileProjectile(Entity entity,ServerPlayer player,boolean rejectPlayerOwned){
        return !projectileEntity(entity)||JegProjectileCompat.hostileTo(entity,player,rejectPlayerOwned);
    }
    static List<Entity> projectilesNear(net.minecraft.server.level.ServerLevel level,AABB bounds,Vec3 center,int cap,
                                                 java.util.function.Predicate<Entity> eligible){
        int totalBudget=EntitySelection.DEFAULT_INSPECTION_LIMIT*(JegProjectileCompat.needsSeparateScan()?2:1);
        return projectilesNear(level,bounds,center,cap,eligible,totalBudget);
    }
    private static List<Entity> projectilesNear(net.minecraft.server.level.ServerLevel level,AABB bounds,Vec3 center,int cap,
                                                 java.util.function.Predicate<Entity> eligible,int totalInspectionBudget){
        if(cap<=0||totalInspectionBudget<=0)return List.of();
        var plan=ProjectileScanBudget.split(totalInspectionBudget,JegProjectileCompat.needsSeparateScan());
        var selected=new ArrayList<Entity>();
        selected.addAll(EntitySelection.nearest(level,Projectile.class,bounds,eligible::test,center,cap,plan.vanilla()));
        if(plan.optional()>0)
            selected.addAll(EntitySelection.nearest(level,JegProjectileCompat.entityType(),bounds,eligible,center,cap,plan.optional()));
        return EntitySelection.nearest(selected,center,cap);
    }
    public static boolean start(ServerPlayer p,ItemStack tool,ArtifactKind kind,BlockPos pos,int radius) {
        return start(p,tool,kind,pos,radius,ArtifactConfig.FIELD_TIME.get());
    }
    public static boolean start(ServerPlayer p,ItemStack tool,ArtifactKind kind,BlockPos pos,int radius,int duration) {
        if((kind!=ArtifactKind.INTERREGNUM&&kind!=ArtifactKind.EVENTIDE&&kind!=ArtifactKind.CRUCIBLE)||!FIELDS.containsKey(p.getUUID())&&FIELDS.size()>=ArtifactConfig.ACTIVE_JOBS.get())return false;
        stop(p);FIELDS.put(p.getUUID(),new Field(p,tool,kind,pos.immutable(),radius,duration));return true;
    }
    public static boolean relocate(ServerPlayer p,BlockPos destination){
        var field=FIELDS.get(p.getUUID());
        if(field==null||!field.skill.valid()||field.kind!=ArtifactKind.INTERREGNUM||field.mode!=0
                ||p.getMainHandItem()!=field.tool||field.tool.isEmpty()||p.level().dimension()!=field.dimension
                ||!WorldSafety.allowed(p,ArtifactKind.INTERREGNUM,destination)
                ||FIELDS.get(p.getUUID())!=field||!field.skill.valid()||p.getMainHandItem()!=field.tool||field.tool.isEmpty()
                ||p.level().dimension()!=field.dimension)return false;
        var previous=field.center;
        io.github.santipdr.specialpickaxes.network.RelicNetwork.clearStasisBoundary(p,previous,field.radius,Math.max(2,field.radius/2),field.dimension);
        field.center=destination.immutable();
        ArtifactFeedback.trace(p,field.kind,previous,field.center);
        ArtifactFeedback.domain(p,field.kind,field.center,field.radius,Math.max(2,field.radius/2));
        ArtifactFeedback.message(p,"domain_relocated");
        return true;
    }
    private static void release(Field f) {
        releaseFrozen(f.frozen,f.dimension);
        ArtifactPassives.clearCombatEffectLease(f.owner,io.github.santipdr.specialpickaxes.SpecialPickaxes.DOMINION.get());
    }
    private static void removeFrozenMembership(UUID id) {
        FROZEN_ENTITIES.computeIfPresent(id,(ignored,count)->count<=1?null:count-1);
    }
    private static Vec3 clamp(Vec3 v) { return v.lengthSqr()>9?v.normalize().scale(3):v; }
    private static void restoreMomentum(Frozen frozen,net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension){
        // Release restores momentum only in the capture dimension; it must never teleport a
        // newly protected target or overwrite movement after another mod changes its dimension.
        if(frozen.entity.isAlive()&&frozen.entity.level().dimension()==dimension){
            frozen.entity.setDeltaMovement(clamp(frozen.velocity));frozen.entity.hasImpulse=true;
        }
    }
    private static void releaseFrozen(Map<UUID,Frozen> frozen,net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension){
        frozen.forEach((id,value)->{restoreMomentum(value,dimension);removeFrozenMembership(id);});
        frozen.clear();
    }
    /** Permission belongs to the actual current target position, not its position before a callback. */
    private static boolean pinAllowed(ServerPlayer owner,ItemStack tool,Frozen frozen,
                                      net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension){
        var entity=frozen.entity;var at=entity.blockPosition();
        if(!pinEligible(owner,tool,entity,dimension))return false;
        var anchor=BlockPos.containing(frozen.position);
        return WorldSafety.allowed(owner,ArtifactKind.INTERREGNUM,at)
                &&pinEligible(owner,tool,entity,dimension)&&entity.blockPosition().equals(at)
                &&(anchor.equals(at)||WorldSafety.allowed(owner,ArtifactKind.INTERREGNUM,anchor))
                &&pinEligible(owner,tool,entity,dimension)&&entity.blockPosition().equals(at);
    }
    private static boolean pinEligible(ServerPlayer owner,ItemStack tool,Entity entity,
                                      net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension){
        return owner.isAlive()&&!owner.isRemoved()&&owner.getMainHandItem()==tool&&!tool.isEmpty()
                &&owner.level().dimension()==dimension&&entity.isAlive()&&!entity.isRemoved()
                &&entity.level()==owner.level()&&!entity.isAlliedTo(owner)&&hostileProjectile(entity,owner,false);
    }
    private static void releasePulse(StasisPulse pulse){releaseFrozen(pulse.frozen,pulse.dimension);}
    /** Holds a capped set of valid threats in place briefly and restores their captured momentum afterwards. */
    public static int stasisPulse(ServerPlayer p,ArtifactKind kind,BlockPos center,int radius,int cap,int duration){
        if(kind!=ArtifactKind.INTERREGNUM||p.isRemoved()||!p.isAlive()||p.isSpectator()
                ||!(p.getMainHandItem().getItem() instanceof ArtifactItem pick)||pick.kind!=kind)return 0;
        var tool=p.getMainHandItem();var level=p.serverLevel();
        var bounds=new AABB(center).inflate(radius);var fieldCenter=Vec3.atCenterOf(center);
        var targets=EntitySelection.nearest(level,Entity.class,bounds,e->e.isAlive()&&(projectileEntity(e)||e instanceof Monster)
                &&!e.isAlliedTo(p)&&!FROZEN_ENTITIES.containsKey(e.getUUID())
                &&hostileProjectile(e,p,false)
                &&e.position().distanceToSqr(fieldCenter)<=(double)radius*radius,fieldCenter,cap);
        var frozen=new HashMap<UUID,Frozen>();int processed=0;
        for(var entity:targets){
            if(processed>=cap)break;
            var capture=new Frozen(entity,entity.position(),entity.getDeltaMovement());
            if(!pinAllowed(p,tool,capture,level.dimension())
                    ||entity.position().distanceToSqr(fieldCenter)>(double)radius*radius
                    ||FROZEN_ENTITIES.containsKey(entity.getUUID()))continue;
            frozen.put(entity.getUUID(),capture);
            FROZEN_ENTITIES.merge(entity.getUUID(),1,Integer::sum);
            entity.setDeltaMovement(Vec3.ZERO);entity.hasImpulse=true;processed++;
        }
        if(frozen.isEmpty())return 0;
        var previous=PULSES.put(p.getUUID(),new StasisPulse(p,p.getMainHandItem(),frozen,Math.max(1,duration)));
        if(previous!=null)releasePulse(previous);
        return processed;
    }
    private static void holdFrozen(net.minecraft.server.level.ServerLevel level,Field field) {
        for(var frozen:new ArrayList<>(field.frozen.values())){
            boolean allowed=pinAllowed(field.owner,field.tool,frozen,field.dimension);
            if(FIELDS.get(field.owner.getUUID())!=field||!field.skill.valid())break;
            if(!allowed){
                if(field.frozen.remove(frozen.entity.getUUID(),frozen)){
                    restoreMomentum(frozen,field.dimension);removeFrozenMembership(frozen.entity.getUUID());
                }
                continue;
            }
            var box=frozen.entity.getBoundingBox().move(frozen.position.subtract(frozen.entity.position()));
            if(level.noCollision(frozen.entity,box))frozen.entity.setPos(frozen.position);
            frozen.entity.setDeltaMovement(Vec3.ZERO);frozen.entity.hasImpulse=true;
        }
    }
    public static void stop(ServerPlayer p) { var field=FIELDS.remove(p.getUUID());if(field!=null){if(field.kind==ArtifactKind.INTERREGNUM)io.github.santipdr.specialpickaxes.network.RelicNetwork.clearStasisBoundary(p,field.center,field.radius,Math.max(2,field.radius/2),field.dimension);release(field);}var pulse=PULSES.remove(p.getUUID());if(pulse!=null)releasePulse(pulse); }
    public static void clear() { FIELDS.values().forEach(DomainFields::release);FIELDS.clear();PULSES.values().forEach(DomainFields::releasePulse);PULSES.clear();FROZEN_ENTITIES.clear(); }
    public static boolean active(ServerPlayer p){return FIELDS.containsKey(p.getUUID());}
    public static boolean contains(ServerPlayer p,BlockPos pos) {
        var f=FIELDS.get(p.getUUID());if(f==null||!f.skill.valid()||p.level().dimension()!=f.dimension||p.getMainHandItem()!=f.tool||ArtifactState.now(p)>f.expires)return false;
        if(f.kind==ArtifactKind.INTERREGNUM&&f.mode==1){var owner=p.blockPosition();return Math.abs(pos.getX()-owner.getX())<=2&&Math.abs(pos.getY()-owner.getY())<=2&&Math.abs(pos.getZ()-owner.getZ())<=2;}
        if(f.kind==ArtifactKind.INTERREGNUM)return Math.abs(pos.getX()-f.center.getX())<=f.radius&&Math.abs(pos.getZ()-f.center.getZ())<=f.radius&&Math.abs(pos.getY()-f.center.getY())<=Math.max(2,f.radius/2);
        return f.kind==ArtifactKind.EVENTIDE&&pos.distSqr(f.center)<=f.radius*f.radius;
    }
    /** Visual telemetry only. No client request can extend the authoritative field. */
    public static int remainingStasisTicks(ServerPlayer owner){
        var field=FIELDS.get(owner.getUUID());
        if(field==null||!field.skill.valid()||field.kind!=ArtifactKind.INTERREGNUM||owner.getMainHandItem()!=field.tool
                ||field.tool.isEmpty()||owner.level().dimension()!=field.dimension)return 0;
        return (int)Math.max(0,Math.min(Integer.MAX_VALUE,field.expires-ArtifactState.now(owner)));
    }
    public static boolean frozen(Entity entity) {
        return entity!=null && FROZEN_ENTITIES.containsKey(entity.getUUID());
    }
    public static void feed(ServerPlayer p,ItemStack tool,BlockPos pos,net.minecraft.world.level.block.state.BlockState minedState) {
        var field=FIELDS.get(p.getUUID());
        if(field==null||field.tool!=tool||tool.isEmpty()||!fieldTickValid(field,p.position())||!contains(p,pos))return;
        field.expires=Math.min(ArtifactState.now(p)+ArtifactConfig.FIELD_TIME.get(),field.expires+20);
        if(field.kind==ArtifactKind.EVENTIDE){
            field.gravityCharge++;
            if(field.gravityCharge>=EVENTIDE_COLLAPSE_CHARGE){
                field.gravityCharge=0;
                field.collapsePullUntil=ArtifactState.now(p)+60;
                var origin=p.position();int pulled=pullDrops(field);
                if(fieldTickValid(field,origin))ArtifactFeedback.gravityCollapse(p,field.center,pulled);
            } else if(field.gravityCharge%6==0) {
                ArtifactFeedback.gravityChargePulse(p,field.center,field.gravityCharge);
            }
        }
    }
    private static int pullDrops(Field field){
        var player=field.owner;var level=player.serverLevel();var origin=player.position();
        if(!fieldTickValid(field,origin))return 0;
        var center=Vec3.atCenterOf(field.center);var pullTo=player.getEyePosition();
        var drops=EntitySelection.nearest(level,net.minecraft.world.entity.item.ItemEntity.class,
                new AABB(field.center).inflate(EVENTIDE_COLLAPSE_RADIUS),item->item.isAlive()
                        &&DropOwnership.allows(player,item)
                        &&item.position().distanceToSqr(center)<=(double)EVENTIDE_COLLAPSE_RADIUS*EVENTIDE_COLLAPSE_RADIUS,
                center,EVENTIDE_COLLAPSE_DROP_CAP);
        int moved=0;
        for(var item:drops){
            if(!fieldTickValid(field,origin))break;
            var checkedPosition=item.position();
            if(!WorldSafety.allowed(player,ArtifactKind.EVENTIDE,item.blockPosition()))continue;
            if(!fieldTickValid(field,origin))break;
            if(!item.isAlive()||item.level()!=level||player.serverLevel()!=level
                    ||!item.position().equals(checkedPosition)||!DropOwnership.allows(player,item)
                    ||item.position().distanceToSqr(center)>(double)EVENTIDE_COLLAPSE_RADIUS*EVENTIDE_COLLAPSE_RADIUS)continue;
            var delta=pullTo.subtract(item.position());
            if(delta.lengthSqr()<.04D)continue;
            item.setDeltaMovement(item.getDeltaMovement().scale(.2D).add(delta.normalize().scale(.72D)));
            item.hasImpulse=true;moved++;
        }
        return moved;
    }
    /** Effect callbacks may stop/replace a field or move either participant mid-handoff. */
    private static boolean fieldTickValid(Field field,Vec3 origin){
        var owner=field.owner;
        return FIELDS.get(owner.getUUID())==field&&field.skill.valid()&&owner.isAlive()&&!owner.isRemoved()&&!owner.isSpectator()
                &&owner.getMainHandItem()==field.tool&&!field.tool.isEmpty()
                &&owner.level().dimension()==field.dimension&&owner.position().equals(origin)
                &&ArtifactState.now(owner)<=field.expires;
    }
    private static boolean fieldRecipientValid(Field field,Vec3 origin,ServerPlayer recipient,Vec3 recipientOrigin){
        var owner=field.owner;
        return fieldTickValid(field,origin)&&recipient.isAlive()&&!recipient.isRemoved()&&!recipient.isSpectator()
                &&recipient.level()==owner.level()&&recipient.position().equals(recipientOrigin)
                &&contains(owner,recipient.blockPosition())
                &&(recipient==owner||recipient.isAlliedTo(owner)&&owner.isAlliedTo(recipient));
    }
    private static boolean fieldEffect(Field field,Vec3 origin,ServerPlayer recipient,Vec3 recipientOrigin,
                                       net.minecraft.world.effect.MobEffect effect,int amplifier,int duration){
        if(!fieldRecipientValid(field,origin,recipient,recipientOrigin))return false;
        ArtifactPassives.grantCombatEffect(recipient,effect,amplifier,duration);
        return fieldRecipientValid(field,origin,recipient,recipientOrigin);
    }
    private static boolean sustainStasisOwner(Field field,Vec3 origin){
        var owner=field.owner;var registry=io.github.santipdr.specialpickaxes.SpecialPickaxes.DOMINION;
        if(!fieldEffect(field,origin,owner,origin,registry.get(),0,12)
                ||!fieldEffect(field,origin,owner,origin,net.minecraft.world.effect.MobEffects.NIGHT_VISION,0,40))return false;
        if(field.mode==0){
            if(!fieldEffect(field,origin,owner,origin,net.minecraft.world.effect.MobEffects.REGENERATION,4,12)
                    ||!fieldEffect(field,origin,owner,origin,net.minecraft.world.effect.MobEffects.ABSORPTION,3,40)
                    ||!fieldEffect(field,origin,owner,origin,net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE,1,12))return false;
            if(owner.tickCount%20==0)owner.getFoodData().eat(1,0.2F);
        }else if(owner.tickCount%100==0)owner.getFoodData().eat(1,0.2F);
        return true;
    }
    private static void sustainStasisAlly(Field field,Vec3 origin,ServerPlayer ally){
        var recipientOrigin=ally.position();
        if(!fieldEffect(field,origin,ally,recipientOrigin,io.github.santipdr.specialpickaxes.SpecialPickaxes.DOMINION.get(),0,40)
                ||!fieldEffect(field,origin,ally,recipientOrigin,io.github.santipdr.specialpickaxes.SpecialPickaxes.STASIS_WARD.get(),0,40)
                ||!fieldEffect(field,origin,ally,recipientOrigin,net.minecraft.world.effect.MobEffects.NIGHT_VISION,0,80)
                ||!fieldEffect(field,origin,ally,recipientOrigin,io.github.santipdr.specialpickaxes.SpecialPickaxes.STASIS_RESONANCE.get(),0,40)
                ||!fieldEffect(field,origin,ally,recipientOrigin,net.minecraft.world.effect.MobEffects.REGENERATION,1,40))return;
        if(ally.tickCount%100==0)ally.getFoodData().eat(1,0.2F);
    }
    public static void tick() {
        tickPulses();
        for(var f:new ArrayList<>(FIELDS.values())) {
            var p=f.owner;var level=p.serverLevel();var tickOrigin=p.position();
            if(FIELDS.get(p.getUUID())!=f)continue;
            if(f.kind==ArtifactKind.CRUCIBLE)f.center=p.blockPosition();
            if(!f.skill.valid() || !p.isAlive() || p.isRemoved() || p.getMainHandItem()!=f.tool || f.tool.isEmpty()
                    || p.level().dimension()!=f.dimension || ArtifactState.now(p)>f.expires || !WorldSafety.allowed(p,f.kind,f.center)) {
                if(p.isAlive()&&!p.isRemoved()&&p.getMainHandItem()==f.tool&&p.level().dimension()==f.dimension&&ArtifactState.now(p)>f.expires){ArtifactFeedback.message(p,"released");ArtifactFeedback.cue(p,"complete");}
                if(f.kind==ArtifactKind.INTERREGNUM)io.github.santipdr.specialpickaxes.network.RelicNetwork.clearStasisBoundary(p,f.center,f.radius,Math.max(2,f.radius/2),f.dimension);
                if(FIELDS.remove(p.getUUID(),f))release(f);
                continue;
            }
            if(!fieldTickValid(f,tickOrigin))continue;
            if(f.kind==ArtifactKind.INTERREGNUM&&contains(p,p.blockPosition())&&!sustainStasisOwner(f,tickOrigin))continue;
            if(f.kind==ArtifactKind.INTERREGNUM&&f.mode==0&&p.tickCount%10==0){
                var bounds=new AABB(f.center).inflate(f.radius+1,Math.max(2,f.radius/2)+1,f.radius+1);
                for(var ally:EntitySelection.nearest(level,ServerPlayer.class,bounds,
                        q->q!=p&&q.isAlive()&&q.isAlliedTo(p)&&contains(p,q.blockPosition()),Vec3.atCenterOf(f.center),16)){
                    if(!fieldTickValid(f,tickOrigin))break;
                    sustainStasisAlly(f,tickOrigin,ally);
                }
            }
            if(!fieldTickValid(f,tickOrigin))continue;
            if(f.kind==ArtifactKind.CRUCIBLE) {
                if(p.tickCount%20==0)ArtifactFeedback.crucibleWardBoundary(p,f.radius);
                Vec3 center=Vec3.atCenterOf(f.center);double rangeSqr=(double)f.radius*f.radius;int cap=32,changed=0;
                // Selection predicates must not invoke external claim callbacks during entity iteration.
                var projectiles=projectilesNear(level,new AABB(f.center).inflate(f.radius+24),center,cap,e->e.isAlive()
                        &&hostileProjectile(e,p,false)&&withinProjectilePath(e,center,rangeSqr),CRUCIBLE_PROJECTILE_INSPECTION_BUDGET);
                for(var projectile:projectiles){
                    if(!fieldTickValid(f,tickOrigin))break;
                    if(!projectile.isAlive()||projectile.level()!=level||!hostileProjectile(projectile,p,false)
                            ||!withinProjectilePath(projectile,center,rangeSqr))continue;
                    var checkedPosition=projectile.position();
                    if(!WorldSafety.allowed(p,f.kind,projectile.blockPosition()))continue;
                    if(!fieldTickValid(f,tickOrigin))break;
                    if(!projectile.isAlive()||projectile.level()!=level||!projectile.position().equals(checkedPosition)
                            ||!hostileProjectile(projectile,p,false)||!withinProjectilePath(projectile,center,rangeSqr))continue;
                    Vec3 away=projectile.position().subtract(p.position()).normalize();
                    if(away.lengthSqr()<.01)away=p.getLookAngle().normalize();
                    double speed=Math.min(4.0,Math.max(1.5,projectile.getDeltaMovement().length()));
                    projectile.setDeltaMovement(away.scale(speed));projectile.hasImpulse=true;
                    long now=ArtifactState.now(p);
                    if(now-f.lastWardCueTick>=5){ArtifactFeedback.crucibleDeflect(p,projectile.position());f.lastWardCueTick=now;}
                    if(++changed>=cap)break;
                }
                if(changed>0&&p.tickCount%10==0)ArtifactFeedback.message(p,"projectiles_deflected",changed);
                if(p.tickCount%8==0)ArtifactFeedback.crucibleWardOrbit(p,f.radius);
                continue;
            }
            if(f.kind==ArtifactKind.EVENTIDE) {
                if(contains(p,p.blockPosition()))
                    p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DIG_SPEED,12,2,false,false,true));
                if(!fieldTickValid(f,tickOrigin))continue;
                if(f.collapsePullUntil>ArtifactState.now(p)&&p.tickCount%5==0)pullDrops(f);
                if(!fieldTickValid(f,tickOrigin))continue;
                if(p.tickCount%20==0){ArtifactFeedback.ring(p,f.kind,f.center,f.radius);RelicEffects.emit(p,f.kind,"sustain",Vec3.atCenterOf(f.center));}
            }
            if(f.kind==ArtifactKind.INTERREGNUM&&f.mode==1){if(p.tickCount%20==0){f.center=p.blockPosition().immutable();ArtifactFeedback.domain(p,f.kind,f.center,2,2);}continue;}
            if(p.tickCount%20==0)ArtifactFeedback.domain(p,f.kind,f.center,f.radius,Math.max(2,f.radius/2));
            // Keep already frozen entities pinned every tick, but scan for new targets every other tick.
            if((p.tickCount&1)!=0){holdFrozen(level,f);continue;}
            var centerPosition=Vec3.atCenterOf(f.center);
            double radiusSqr=(double)f.radius*f.radius;
            int targetLimit=ArtifactConfig.FIELD_TARGETS.get();
            var bounds=new AABB(f.center).inflate(f.radius);
            java.util.function.Predicate<Entity> eligible=e->e.isAlive()&&!e.isAlliedTo(p)
                    &&(f.kind==ArtifactKind.INTERREGNUM?contains(p,e.blockPosition()):e.position().distanceToSqr(centerPosition)<=radiusSqr)
                    &&hostileProjectile(e,p,f.kind==ArtifactKind.AEGIS)
                    &&(f.kind!=ArtifactKind.INTERREGNUM||f.frozen.containsKey(e.getUUID())||!FROZEN_ENTITIES.containsKey(e.getUUID()));
            // Query only relevant entity classes: dropped items and decorations must not exhaust the scan cap.
            var candidates=new ArrayList<Entity>();
            if(f.kind==ArtifactKind.INTERREGNUM)
                candidates.addAll(EntitySelection.nearest(level,Monster.class,bounds,mob->eligible.test(mob),centerPosition,targetLimit,FIELD_ENTITY_SCAN_BUDGET/2));
            candidates.addAll(projectilesNear(level,bounds,centerPosition,targetLimit,e->projectileEntity(e)&&eligible.test(e),FIELD_ENTITY_SCAN_BUDGET/2));
            var entities=EntitySelection.nearest(candidates,centerPosition,targetLimit);
            var current=f.observed;current.clear();int processed=0;
            for(var entity:entities) {
                if(processed>=targetLimit) break;
                var checkedPosition=entity.blockPosition();
                if(!WorldSafety.allowed(p,f.kind,checkedPosition))continue;
                if(FIELDS.get(p.getUUID())!=f||!f.skill.valid()||p.serverLevel()!=level||p.getMainHandItem()!=f.tool)break;
                if(!entity.isAlive()||entity.level()!=level||!entity.blockPosition().equals(checkedPosition)||!eligible.test(entity))continue;
                processed++;
                if(f.kind==ArtifactKind.AEGIS){
                    var velocity=entity.getDeltaMovement();if(velocity.lengthSqr()<0.00001 || entity instanceof net.minecraft.world.entity.projectile.AbstractArrow && !level.noCollision(entity,entity.getBoundingBox()))continue;
                    var away=entity.position().subtract(centerPosition).normalize();
                    if(ArtifactState.mode(p,f.kind)==1)away=new Vec3(-away.z,away.y*0.2,away.x).normalize();
                    entity.setDeltaMovement(away.scale(Math.min(3,Math.max(0.25,velocity.length()))));
                } else if(f.kind==ArtifactKind.INTERREGNUM) {
                    var original=f.frozen.get(entity.getUUID());
                    if(original!=null){
                        boolean allowed=pinAllowed(p,f.tool,original,f.dimension);
                        if(FIELDS.get(p.getUUID())!=f||!f.skill.valid())break;
                        if(!allowed)continue;
                    }
                    if(original==null) {
                        original=new Frozen(entity,entity.position(),entity.getDeltaMovement());
                        f.frozen.put(entity.getUUID(),original);
                        FROZEN_ENTITIES.merge(entity.getUUID(),1,Integer::sum);
                    }
                    var box=entity.getBoundingBox().move(original.position.subtract(entity.position()));
                    if(level.noCollision(entity,box)) { entity.setPos(original.position);entity.setDeltaMovement(Vec3.ZERO); }
                } else {
                    var delta=centerPosition.subtract(entity.position()).normalize();
                    double sign=ArtifactState.mode(p,f.kind)%2==0?1:-1;
                    entity.setDeltaMovement(clamp(entity.getDeltaMovement().scale(0.6).add(delta.scale(sign*ArtifactConfig.FIELD_FORCE.get()))));
                }
                current.add(entity.getUUID());entity.hasImpulse=true;
            }
            f.frozen.entrySet().removeIf(entry -> {
                if(current.contains(entry.getKey())) return false;
                restoreMomentum(entry.getValue(),f.dimension);
                removeFrozenMembership(entry.getKey());
                return true;
            });
            if(p.tickCount%10==0){ArtifactFeedback.ring(p,f.kind,f.center,f.radius);RelicEffects.emit(p,f.kind,"sustain",centerPosition);}
        }
    }
    private static boolean withinProjectilePath(Entity projectile,Vec3 center,double radiusSqr){
        Vec3 start=projectile.position(),end=start.subtract(projectile.getDeltaMovement()),segment=end.subtract(start);
        double length=segment.lengthSqr();double t=length<1.0e-8?0:Math.max(0,Math.min(1,center.subtract(start).dot(segment)/length));
        return start.add(segment.scale(t)).distanceToSqr(center)<=radiusSqr;
    }
    private static void tickPulses(){
        for(var pulse:new ArrayList<>(PULSES.values())){
            var p=pulse.owner;
            if(PULSES.get(p.getUUID())!=pulse)continue;
            if(!p.isAlive()||p.isRemoved()||p.getMainHandItem()!=pulse.tool||pulse.tool.isEmpty()
                    ||p.level().dimension()!=pulse.dimension||ArtifactState.now(p)>=pulse.expires){
                if(PULSES.remove(p.getUUID(),pulse))releasePulse(pulse);
                continue;
            }
            for(var value:new ArrayList<>(pulse.frozen.values())){
                boolean allowed=pinAllowed(p,pulse.tool,value,pulse.dimension);
                if(PULSES.get(p.getUUID())!=pulse)break;
                if(!allowed){
                    if(pulse.frozen.remove(value.entity.getUUID(),value)){
                        restoreMomentum(value,pulse.dimension);removeFrozenMembership(value.entity.getUUID());
                    }
                    continue;
                }
                var box=value.entity.getBoundingBox().move(value.position.subtract(value.entity.position()));
                if(value.entity.level().noCollision(value.entity,box))value.entity.setPos(value.position);
                value.entity.setDeltaMovement(Vec3.ZERO);value.entity.hasImpulse=true;
            }
            if(pulse.frozen.isEmpty())PULSES.remove(p.getUUID(),pulse);
        }
    }
}
