"""Seismic extra impulse scales with live native knockback resistance."""
from pathlib import Path
import unittest

class FaultsongResistanceTests(unittest.TestCase):
    def test_resistance_is_read_after_effect_callbacks_and_clamped_before_push(self):
        source=Path('src/main/java/io/github/santipdr/specialpickaxes/artifact/FaultsongQuake.java').read_text()
        read=source.index('mob.getAttributeValue(')
        self.assertLess(source.index('mob.addEffect('),read)
        self.assertLess(source.index('if(!context.valid())return committed;',source.index('mob.addEffect(')),read)
        self.assertIn('Attributes.KNOCKBACK_RESISTANCE',source)
        self.assertIn('Double.isFinite(resistance)',source)
        self.assertIn('Mth.clamp(resistance,0,1)',source)
        self.assertIn('if(force>0){mob.push(away.x*.9*force,.65*force,away.z*.9*force)',source)

if __name__ == '__main__':
    unittest.main()
