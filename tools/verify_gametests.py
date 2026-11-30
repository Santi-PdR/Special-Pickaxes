"""Gradle may exit zero after a Forge launch failure: require actual complete execution."""
import pathlib
import re
import sys


def expected_test_count(directory):
    return sum(len(re.findall(r'@GameTest\(', path.read_text()))
               for path in pathlib.Path(directory).glob('*GameTests.java'))


def validate_log(text, expected):
    if expected <= 0:
        raise ValueError('No GameTests discovered; refusing an empty verification')
    counts = re.findall(r'=+\s*(\d+) GAME TESTS COMPLETE\s*=+', text, re.I)
    if not counts or any(int(count) != expected for count in counts):
        raise ValueError(f'Missing or inconsistent completed GameTest summary for {expected} tests; observed {counts}')
    if re.search(r'\b[1-9]\d* required tests? failed|\bfailed!|\[.*?/ERROR\]', text, re.I):
        raise ValueError('GameTests reported failures')
    passed = re.findall(r'\bAll (\d+) required tests passed\b', text, re.I)
    if not passed or any(int(count) != expected for count in passed):
        raise ValueError(f'Missing or inconsistent successful GameTest summary for {expected} tests; observed {passed}')
    return expected


def expected_shard_counts(directory):
    counts = {'legacy': 0, 'current': 0}
    for path in pathlib.Path(directory).glob('*GameTests.java'):
        source = path.read_text()
        holders = re.findall(r'@GameTestHolder\(([^)]+)\)', source)
        if len(holders) != 1 or holders[0] not in ('"specialpickaxes_legacy"', '"specialpickaxes"', 'SpecialPickaxes.ID'):
            raise ValueError(f'Unrecognized GameTest namespace in {path}')
        if 'templateNamespace' in source or '@GameTestGenerator' in source:
            raise ValueError(f'Explicit shard discovery required for {path}')
        shard = 'legacy' if holders[0] == '"specialpickaxes_legacy"' else 'current'
        counts[shard] += len(re.findall(r'@GameTest\(', source))
    if not all(counts.values()):
        raise ValueError('Empty GameTest shard')
    return counts


def validate_sharded_log(text, counts):
    # Exact delimiters and membership: a repeated shard cannot stand in for an omitted one.
    marker = re.compile(r'^@@ GAME TEST SHARD (\w+) (START|END)$', re.M)
    matches = list(marker.finditer(text))
    if len(matches) != 2 * len(counts):
        raise ValueError('Missing or duplicate GameTest shard delimiters')
    seen = set()
    previous_end = 0
    for start, end in zip(matches[::2], matches[1::2]):
        if text[previous_end:start.start()].strip():
            raise ValueError('Unexpected output outside GameTest shards')
        shard = start[1]
        if start[2] != 'START' or end[2] != 'END' or end[1] != shard or shard not in counts or shard in seen:
            raise ValueError('Invalid or repeated GameTest shard')
        validate_log(text[start.end():end.start()], counts[shard])
        seen.add(shard)
        previous_end = end.end()
    if text[previous_end:].strip():
        raise ValueError('Unexpected output after GameTest shards')
    if seen != set(counts):
        raise ValueError('Missing GameTest shard')
    return sum(counts.values())


def main():
    if len(sys.argv) != 2:
        raise SystemExit('Usage: verify_gametests.py <log>')
    expected = expected_test_count('src/main/java/io/github/santipdr/specialpickaxes/test')
    try:
        text = pathlib.Path(sys.argv[1]).read_text(errors='replace')
        if '@@ GAME TEST SHARD' in text:
            counts = expected_shard_counts('src/main/java/io/github/santipdr/specialpickaxes/test')
            if sum(counts.values()) != expected:
                raise ValueError('Shard coverage does not match full discovery')
            validate_sharded_log(text, counts)
        else:
            validate_log(text, expected)
    except (OSError, ValueError) as error:
        raise SystemExit(str(error)) from error
    print(f'GAMETESTS_OK: {expected}')


if __name__ == '__main__':
    main()
