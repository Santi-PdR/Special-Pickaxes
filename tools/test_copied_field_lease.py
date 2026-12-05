"""Copied persistent fields share the source/mode lease of other held work."""
from pathlib import Path
import unittest


class CopiedFieldLeaseTests(unittest.TestCase):
    def test_field_captures_and_checks_semantic_lease_at_public_and_callback_boundaries(self):
        source = Path('src/main/java/io/github/santipdr/specialpickaxes/artifact/DomainFields.java').read_text()
        self.assertIn('skill=HeldSkillLease.capture(tool)', source)
        for start, end, check in (
            ('public static boolean relocate(', 'private static void release(', 'field.skill.valid()'),
            ('public static boolean contains(', '/** Visual telemetry', 'f.skill.valid()'),
            ('public static int remainingStasisTicks(', 'public static boolean frozen(', 'field.skill.valid()'),
            ('private static boolean fieldTickValid(', 'private static boolean fieldRecipientValid(', 'field.skill.valid()'),
            ('private static void holdFrozen(', 'public static void stop(', 'field.skill.valid()'),
            ('public static void tick()', 'private static boolean withinProjectilePath(', 'f.skill.valid()'),
        ):
            method = source[source.index(start):source.index(end)]
            self.assertIn(check, method)
        relocate = source[source.index('public static boolean relocate('):source.index('private static void release(')]
        self.assertEqual(2, relocate.count('field.skill.valid()'))

    def test_native_stacks_preserve_existing_lease_semantics(self):
        lease = Path('src/main/java/io/github/santipdr/specialpickaxes/artifact/HeldSkillLease.java').read_text()
        self.assertIn('if(!worldbreaker)return true;', lease)
        self.assertIn('ArtifactKind.WORLDBREAKER', lease)


if __name__ == '__main__':
    unittest.main()
