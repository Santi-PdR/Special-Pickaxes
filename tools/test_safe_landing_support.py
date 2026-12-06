"""Shared dry footing guards for blink and physical aerial exit."""
from pathlib import Path
import unittest

ROOT = Path('src/main/java/io/github/santipdr/specialpickaxes/artifact')

class SafeLandingSupportTests(unittest.TestCase):
    def test_shared_support_checks_full_footprint_and_exact_height(self):
        source=(ROOT/'SafeLandingSupport.java').read_text()
        for term in ('hasChunkAt', 'isOutsideBuildHeight', 'SlabType.BOTTOM', 'SlabBlock.TYPE',
                     'box.minX', 'box.maxX', 'getFluidState().isEmpty()', 'instanceof FallingBlock',
                     'Math.abs(feet.y-top)', 'isFaceSturdy'):
            self.assertIn(term,source)
        self.assertNotIn('setBlock',source)

    def test_both_movement_skills_use_existing_footing_without_losing_route_checks(self):
        axiom=(ROOT/'AxiomVoidstride.java').read_text()
        flight=(ROOT/'IcarianFlight.java').read_text()
        self.assertIn('clear(p,feet)&&SafeLandingSupport.supported(p,feet)',axiom)
        self.assertIn('dryExitBody(p,feet)&&SafeLandingSupport.supported(p,feet)',flight)
        self.assertIn('SafeLandingSupport.floorY(target)',axiom)
        self.assertIn('if(!supported(p,target))return false;',axiom)
        self.assertIn('feet.y<=p.getY()&&stableEdge(p,feet)&&exitCorridor(p,feet)',flight)

if __name__ == '__main__':
    unittest.main()
