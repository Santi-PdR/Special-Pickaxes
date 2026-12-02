"""Structural guards; ordered geometry equivalence is executed by Forge, not Python."""
from pathlib import Path
import unittest

ROOT=Path(__file__).resolve().parent.parent

class SignatureTemplatesTest(unittest.TestCase):
    def test_templates_are_bounded_relative_and_detached_on_output(self):
        source=(ROOT/'src/main/java/io/github/santipdr/specialpickaxes/artifact/SignatureExcavation.java').read_text()
        factory=source[source.index('private static Map<ShapeKey,List<BlockPos>> createFootprints()'):source.index('public static List<BlockPos> footprint(')]
        self.assertIn('if(handles(kind))',factory)
        self.assertIn('Direction.values()',factory)
        self.assertIn('buildFootprint(BlockPos.ZERO,facing,kind,alternate)',factory)
        self.assertIn('return Map.copyOf(shapes);',factory)
        method=source[source.index('public static List<BlockPos> footprint('):source.index('private static List<BlockPos> buildFootprint(')]
        self.assertIn('seed.offset(offset).immutable()',method)
        self.assertIn('return List.copyOf(result);',method)
        self.assertNotIn('.sort(',method)
        self.assertNotIn('computeIfAbsent',source)
        oracle=(ROOT/'src/main/java/io/github/santipdr/specialpickaxes/test/SignatureTemplateGameTests.java').read_text()
        self.assertIn('actual.equals(expected)',oracle)
        self.assertIn('previousFootprint(seed,facing,kind,alternate)',oracle)
        self.assertIn('new BlockPos(-137,-60,219)',oracle)

if __name__=='__main__':unittest.main()
