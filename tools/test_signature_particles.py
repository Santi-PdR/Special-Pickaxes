"""Contracts for cast-only signatures; independent of Pillow and the Minecraft client."""
import hashlib
import json
from pathlib import Path
import struct
import unittest

ROOT=Path(__file__).resolve().parent.parent
ASSETS=ROOT/'src/main/resources/assets/specialpickaxes'
KINDS='palimpsest choir eventide crucible interregnum worldloom icarus axiom worldbreaker exodium iridium hellspec seam_ripper'.split()

class SignatureParticlesTest(unittest.TestCase):
    def test_redesigned_casts_skip_only_the_retired_signature_emitter(self):
        base=ROOT/'src/main/java/io/github/santipdr/specialpickaxes/artifact'
        source=(base/'MiningSignature.java').read_text()
        emit=source[source.index('public static void emit('):]
        gate=emit.index('if(SignatureExcavation.handles(kind))return;')
        for expensive in ('new DustParticleOptions', 'points(kind,', 'ArtifactFeedback.nearbyWardPulse'):
            self.assertLess(gate, emit.index(expensive))
        actions=(base/'ArtifactActions.java').read_text()
        self.assertIn('AbilityVfx.cast(', actions)
        self.assertIn('public static List<Vec3> points(', source)
        self.assertIn('public static Vec3 orient(', source)

    def test_live_bursts_resolve_registry_once_after_budget_acceptance(self):
        source=(ROOT/'src/main/java/io/github/santipdr/specialpickaxes/artifact/AbilityVfx.java').read_text()
        for start,end,variant in (
                ('public static boolean cast(ServerPlayer player,ArtifactKind kind,boolean alternate)',
                 '/** Invoked only', 'alternate'),
                ('public static boolean excavation(', '/** Two animated', 'complete')):
            body=source[source.index(start):source.index(end,source.index(start))]
            lookup=f'var signature=particle(kind,{variant});'
            self.assertEqual(1,body.count(f'particle(kind,{variant})'))
            self.assertLess(body.index('BUDGET.tryReserve('),body.index(lookup))
            self.assertLess(body.index(lookup),body.index('for(int i='))
            self.assertIn('sendParticles(player,signature,false,point.x,',body)

    def test_every_relic_has_four_existing_distinct_frames(self):
        all_hashes=set()
        for kind in KINDS+[k+'_alternate' for k in KINDS]:
            data=json.loads((ASSETS/'particles'/f'{kind}_signature.json').read_text())
            self.assertEqual(4,len(data['textures']))
            hashes=set()
            for texture in data['textures']:
                self.assertTrue(texture.startswith('specialpickaxes:signature/'))
                image=(ASSETS/'textures/particle'/(texture.split(':')[1]+'.png')).read_bytes()
                self.assertEqual(b'\x89PNG\r\n\x1a\n',image[:8])
                self.assertEqual((32,32),struct.unpack('>II',image[16:24]))
                hashes.add(hashlib.sha256(image).hexdigest())
            self.assertEqual(4,len(hashes),kind)
            self.assertFalse(all_hashes & hashes,kind)
            all_hashes.update(hashes)
    def test_renderer_is_client_only_and_has_no_collision(self):
        source=(ROOT/'src/main/java/io/github/santipdr/specialpickaxes/client/RelicSignatureParticle.java').read_text()
        self.assertIn('hasPhysics=false',source)
        self.assertIn('age>=lifetime',source)
        self.assertIn('ParticleEnvelope.alpha',source)
        self.assertIn('setSpriteFromAge',source)
    def test_cast_uses_signature_registry_not_shared_fallback(self):
        source=(ROOT/'src/main/java/io/github/santipdr/specialpickaxes/artifact/AbilityVfx.java').read_text()
        self.assertIn('SIGNATURE_PARTICLES).get(kind.name())',source)
        self.assertNotIn('return switch(kind)',source)

if __name__=='__main__':unittest.main()
