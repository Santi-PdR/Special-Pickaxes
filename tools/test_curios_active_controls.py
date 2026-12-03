import pathlib
import unittest

ROOT = pathlib.Path('src/main/java/io/github/santipdr/specialpickaxes')
class CuriosActiveControls(unittest.TestCase):
    def test_equipped_effect_callbacks_keep_redesigned_context_and_original_exception(self):
        source=(ROOT/'artifact/CuriosEffectActive.java').read_text()
        self.assertIn('boolean redesigned=kind!=ArtifactKind.IRIDIUM&&kind!=ArtifactKind.SEAM_RIPPER;',source)
        self.assertIn('!redesigned||p.serverLevel()==level&&p.position().equals(origin)&&!p.isSpectator()',source)
        loop=source[source.index('for(var effect:effects)'):]
        self.assertIn('if(!valid.getAsBoolean())return false;',loop)
        self.assertLess(source.index('if(redesigned)'),source.index('for(var effect:effects)'))
        self.assertIn('current.get()==source&&skill.valid()',source)

    def test_redesigned_held_control_preflight_precedes_input_throttle(self):
        source = (ROOT/'artifact/RelicControl.java').read_text()
        start = source.index('if(SignatureExcavation.handles(k)){')
        end = source.index('// Bound packet spam', start)
        for check in ('action==Action.SELECT', 'action==Action.CURIO_ACTIVATE', 'action==Action.CONFIRM', 'action==Action.PAUSE'):
            self.assertIn(check, source[start:end])
        self.assertLess(end, source.index('data.putLong("inputTick",now)'))
        self.assertLess(source.index('if(action==Action.CANCEL)'), start)

    def test_native_passives_and_copies_share_live_slot_boundaries_except_protected_originals(self):
        server = (ROOT/'SpecialPickaxes.java').read_text()
        self.assertIn('CuriosPassiveDispatch.tick(player,equipped.stack(),()->CuriosCompat.pickInSlotFresh(player,equipped.slot()))', server)
        self.assertIn('CuriosPassiveDispatch.hurt(p,equipped.stack(),()->CuriosCompat.pickInSlotFresh(p,equipped.slot()),e,sharedStarfallGuard)', server)
        dispatch = (ROOT/'artifact/CuriosPassiveDispatch.java').read_text()
        self.assertIn('kind==ArtifactKind.IRIDIUM||kind==ArtifactKind.SEAM_RIPPER', dispatch)
        self.assertIn('if(original(item.kind))ArtifactPassives.tick(player,item.kind)', dispatch)
        self.assertIn('if(original(item.kind))ArtifactPassives.onCuriosDamage(player,event,item.kind,shared)', dispatch)
        self.assertIn('else WorldbreakerCuriosPassives.tick(player,stack,current)', dispatch)
        self.assertIn('else WorldbreakerCuriosPassives.hurt(player,stack,current,event,shared)', dispatch)

    def test_equipped_packet_uses_live_slot_identity_before_dispatch(self):
        source = (ROOT/'network/RelicNetwork.java').read_text()
        start = source.index('if(intent.action()==RelicControl.Action.CURIO_ACTIVATE)')
        branch = source[start:source.index('var tool=p.getMainHandItem();',start)]
        for check in ['CuriosCompat.findFresh(p)', 'item.kind!=intent.kind()', 'equals(intent.toolIdentity())', 'CuriosCompat.pickInSlotFresh(p,equipped.slot())']:
            self.assertIn(check, branch)
        self.assertLess(branch.index('equals(intent.toolIdentity())'),branch.index('CuriosEffectActive.activate'))
    def test_client_sends_equipped_identity_and_never_swaps_hand(self):
        source = (ROOT/'client/RelicKeys.java').read_text()
        self.assertIn('GLFW.GLFW_KEY_H',source)
        self.assertIn('equipped.stack().getTag().getUUID("controlIdentity")', source)
        active = (ROOT/'artifact/CuriosMiningActive.java').read_text()
        self.assertNotIn('setItemInHand',active)
        self.assertIn('!lease.active()',active)
        self.assertIn('curiosActiveReady',active)
        self.assertIn('canSpendDurability(p,source,8)',active)

    def test_real_equipped_client_fixture_requires_keyboard_and_real_inventory(self):
        fixture = (ROOT/'test/EquippedClientValidation.java').read_text()
        self.assertIn('getCuriosInventory', fixture)
        self.assertIn('setStackInSlot', fixture)
        self.assertNotIn('CuriosMiningActive.activate', fixture)
        smoke = pathlib.Path('tools/client_smoke.py').read_text()
        self.assertIn("press_screen('curio')", smoke)
        self.assertIn("Missing real Curios slot and physical equipped-key verification", smoke)

    def test_tooltip_fixture_is_not_a_gameplay_hud(self):
        fixture = (ROOT/'test/ClientTooltipValidation.java').read_text()
        self.assertIn('Files.exists(java.nio.file.Path.of("client-tooltip-visible.flag"))', fixture)
        smoke = pathlib.Path('tools/client_smoke.py').read_text()
        self.assertIn("tooltip_flag.unlink(missing_ok=True)", smoke)
        self.assertIn("'action-'+id+'.png'", smoke)

    def test_curios_mixins_remap_only_in_development_smoke_client(self):
        gradle = pathlib.Path('build.gradle').read_text()
        client = gradle[gradle.index('        client {'):gradle.index('        server {')]
        self.assertIn("if (project.hasProperty('clientSmoke'))", client)
        self.assertIn("property 'mixin.env.remapRefMap', 'true'", client)
        self.assertIn("file('build/createSrgToMcp/output.srg').absolutePath", client)
        self.assertIn("dependsOn 'createSrgToMcp'", gradle)
        self.assertNotIn('disableRefMap', gradle)

    def test_equipped_default_avoids_curios_inventory_and_manual_uses_rebound_key(self):
        source = (ROOT/'client/RelicKeys.java').read_text()
        self.assertIn('GLFW.GLFW_KEY_X,GLFW.GLFW_KEY_H', source)
        self.assertNotIn('GLFW.GLFW_KEY_X,GLFW.GLFW_KEY_G', source)
        manual = (ROOT/'client/ArtifactManualScreen.java').read_text()
        self.assertIn('Component.translatable("curios.detail.specialpickaxes."+kind.id,RelicKeys.name(RelicControl.Action.CURIO_ACTIVATE))', manual)
        helper = pathlib.Path('tools/CaptureScreen.java').read_text()
        self.assertIn('case "curio" -> java.awt.event.KeyEvent.VK_H', helper)

    def test_equipped_active_lease_tracks_same_stack_copied_mode(self):
        source=(ROOT/'artifact/CuriosMiningActive.java').read_text()
        self.assertIn('var skill=HeldSkillLease.capture(source)',source)
        self.assertIn('current.get()==source&&skill.valid()&&WorldbreakerCuriosPassives.sourceKind(source)==kind',source)
        self.assertLess(source.index('HeldSkillLease.capture(source)'),source.index('WorldSafety.allowed(p,kind,at)'))

    def test_passive_copy_observation_keeps_original_mode_through_confirmation(self):
        source=(ROOT/'artifact/MiningObservations.java').read_text()
        self.assertIn('var skill=HeldSkillLease.capture(curio)',source)
        self.assertIn('current.get()==curio&&skill.valid()&&copiedMiningSource(curio)==source',source)

    def test_passive_streaks_never_reuse_revoked_equipment_records(self):
        for name in ('ResonantFault','ParadoxLattice'):
            source=(ROOT/'artifact'/f'{name}.java').read_text()
            self.assertIn('old!=null&&old.source.active()&&old.source.expected()==source.expected()',source)

    def test_synchronous_passive_scope_preserves_original_copied_mode(self):
        source=(ROOT/'artifact/WorldbreakerCuriosPassives.java').read_text()
        self.assertIn('current,HeldSkillLease.capture(stack)',source)
        self.assertIn('skill.valid()&&sourceKind(stack)==source',source)

    def test_equipped_target_is_harvestable_before_and_after_permission_callbacks(self):
        source=(ROOT/'artifact/CuriosMiningActive.java').read_text()
        self.assertEqual(source.count('!WorldSafety.harvestable(p,held,at)'),2)
        first=source.index('!WorldSafety.harvestable(p,held,at)')
        permission=source.index('WorldSafety.allowed(p,kind,at)')
        second=source.index('!WorldSafety.harvestable(p,held,at)',first+1)
        self.assertLess(first,permission)
        self.assertLess(permission,second)
        self.assertLess(second,source.index('WorkQueue.startRegion'))

    def test_ascent_checks_actual_tool_harvestability_before_and_after_permission(self):
        source=(ROOT/'artifact/IcarianFlight.java').read_text()
        self.assertIn('safeStart(ServerPlayer p,ItemStack tool)',source)
        self.assertIn('!WorldSafety.harvestable(p,tool,at)',source)
        self.assertEqual(source.count('!safeStart(p,tool)'),2)
        tests=(ROOT/'test/CuriosActiveGameTests.java').read_text()
        self.assertIn('equippedAscentRejectsUnharvestableCeilingWithoutChargingAndCanRetry',tests)
        self.assertIn('equippedAscentRechecksCeilingTierAfterPermission',tests)

    def test_equipped_ascent_rechecks_source_durability_before_registering_flight(self):
        source=(ROOT/'artifact/IcarianFlight.java').read_text()
        check=source.index('if(source!=null&&!ArtifactActions.canSpendDurability(p,source.expected(),8))return false;')
        self.assertLess(source.index('boolean allowed=WorldSafety.allowed(p,ArtifactKind.ICARUS,p.blockPosition().above())'),check)
        self.assertLess(check,source.index('JOBS.put(p.getUUID(),new Flight(p,tool,source))'))
        self.assertIn('equippedAscentRechecksSourceDurabilityAfterPermissionAndCanRetry',(ROOT/'test/CuriosActiveGameTests.java').read_text())

    def test_runtime_curios_dispatch_has_no_mining_or_flight_programs(self):
        source=(ROOT/'artifact/CuriosEffectActive.java').read_text()
        for forbidden in ['WorkQueue','IcarianFlight','ConnectedExcavation','destroyBlock','setBlock','hurtAndBreak']:
            self.assertNotIn(forbidden,source)
        entry=(ROOT/'SpecialPickaxes.java').read_text()
        section=entry[entry.index('private void curiosMiningFeedback'):entry.index('private void entityJoin')]
        for old in ['captureCuriosWorldbreaker','captureCuriosChoir','captureCuriosEventide','captureCuriosParadox','captureCuriosHellspec']:
            self.assertNotIn(old,section)
        self.assertIn('captureCuriosIridium',section)
        self.assertIn('StrataFocusEffect.observeBreak',section)

    def test_copy_reset_prose_does_not_advertise_retired_six_modes(self):
        import json
        for lang in ['en_us', 'es_es', 'es_uy']:
            text=json.loads(pathlib.Path(f'src/main/resources/assets/specialpickaxes/lang/{lang}.json').read_text())
            for key in ['screen.specialpickaxes.copy_native_help', 'message.specialpickaxes.copy_native']:
                self.assertNotRegex(text[key].lower(), r'\b(six|seis|modes|modos)\b')
                self.assertRegex(text[key].lower(), r'abilities|habilidades')
