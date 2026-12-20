"""Measure the Chapter 3 read-only NFR checks against CoParking QA."""
import argparse
from concurrent.futures import ThreadPoolExecutor
from datetime import datetime, timezone
import json
import os
from pathlib import Path
from time import monotonic, sleep
from urllib.error import HTTPError, URLError
from urllib.parse import urlsplit
from urllib.request import HTTPRedirectHandler, Request, build_opener

LOOKUPS = {
    'parkingSessions': ('/parking/parking-sessions', list),
    'invoices': ('/billing/invoices/management?size=5&page=0', dict),
    'parkingLots': ('/parking/parking-lots', list),
}
LOOPBACK = {'localhost', '127.0.0.1', '::1'}


class StopRedirect(HTTPRedirectHandler):
    def redirect_request(self, request, fp, code, msg, headers, newurl):
        return None


def url(value, api=False):
    parsed = urlsplit(value)
    if parsed.scheme not in ('http', 'https') or not parsed.hostname or parsed.username or parsed.password or parsed.query or parsed.fragment:
        raise ValueError('Use a clean HTTP(S) QA URL without credentials, query parameters or fragments.')
    if api and not parsed.path.rstrip('/').endswith('/vehicle-management/api'):
        raise ValueError('The API base URL must end in /vehicle-management/api.')
    return value.rstrip('/'), parsed


def stamp():
    return datetime.now(timezone.utc).isoformat()


def probe(address, token=None, expected=None):
    headers = {'Accept': 'application/json' if expected else 'text/html'}
    if token:
        headers['Authorization'] = 'Bearer ' + token
    elapsed_from = monotonic()
    status = None
    valid = False
    try:
        with build_opener(StopRedirect).open(Request(address, headers=headers), timeout=10) as response:
            status = response.status
            if expected is None:
                body = response.read(4096).lower()
                valid = status == 200 and b'<html' in body
            else:
                decoded = json.load(response)
                data = decoded.get('data') if isinstance(decoded, dict) else None
                valid = status == 200 and decoded.get('success') is True and isinstance(data, expected)
                if expected is dict:
                    valid = valid and isinstance(data.get('items'), list) and isinstance(data.get('totalElements'), int)
    except HTTPError as error:
        status = error.code
    except (URLError, OSError, ValueError, AttributeError):
        pass
    return {'at': stamp(), 'httpStatus': status, 'valid': valid,
            'elapsedMs': round((monotonic() - elapsed_from) * 1000, 2)}


def lookup(args, base, token):
    fixture = json.loads(args.fixture_evidence.read_text(encoding='utf-8-sig'))
    if fixture.get('build') != args.build or not isinstance(fixture.get('parkingSessionCount'), int):
        raise ValueError('Fixture evidence must identify the same build and contain an integer parkingSessionCount.')
    if fixture['parkingSessionCount'] < 1000:
        raise ValueError('NFR-01 needs a fixture with at least 1,000 parking sessions.')
    results = {}
    with ThreadPoolExecutor(max_workers=5) as pool:
        for name, (path, shape) in LOOKUPS.items():
            readings = list(pool.map(lambda _: probe(base + path, token, shape), range(100)))
            within = sum(item['valid'] and item['elapsedMs'] <= 3000 for item in readings)
            results[name] = {'total': len(readings), 'withinThreshold': within,
                             'passed': within >= 95, 'readings': readings}
    return {'requirement': 'NFR-01', 'build': args.build, 'fixtureCount': fixture['parkingSessionCount'],
            'virtualUsers': 5, 'passed': all(row['passed'] for row in results.values()), 'results': results}


def availability(args, base, token):
    web, _ = url(args.web_url)
    readings = []
    started = monotonic()
    # Six evenly spaced probes, including both endpoints of the 30-minute window.
    for at in range(0, 1801, 360):
        sleep(max(0, started + at - monotonic()))
        readings.append({'at': stamp(), 'scheduledSecond': at, 'web': probe(web),
                         'businessApi': probe(base + '/parking/parking-lots', token, list)})
        print(f"Probe {len(readings)}/6 recorded.", flush=True)
    return {'requirement': 'NFR-06', 'build': args.build, 'durationSeconds': 1800,
            'passed': all(row['web']['valid'] and row['businessApi']['valid'] for row in readings),
            'requiresRestartReview': True, 'readings': readings}


def main():
    cli = argparse.ArgumentParser(description=__doc__)
    modes = cli.add_subparsers(dest='check', required=True)
    for name in ('lookup', 'availability'):
        mode = modes.add_parser(name)
        mode.add_argument('--api-base', required=True)
        mode.add_argument('--build', required=True)
        mode.add_argument('--report', required=True, type=Path)
        if name == 'lookup':
            mode.add_argument('--fixture-evidence', required=True, type=Path)
        else:
            mode.add_argument('--web-url', required=True)
    args = cli.parse_args()
    if args.report.exists():
        raise ValueError('Choose a new report path for this run.')
    base, parsed = url(args.api_base, api=True)
    if args.check == 'lookup' and parsed.hostname not in LOOPBACK:
        raise ValueError('The bounded lookup measurement runs against a local QA backend.')
    if parsed.hostname not in LOOPBACK and parsed.scheme != 'https':
        raise ValueError('Use HTTPS for remote staging probes.')
    token = os.environ.get('COPARKING_QA_BEARER', '').strip()
    if not token:
        raise ValueError('Set COPARKING_QA_BEARER to a QA bearer token for the read lookups.')
    result = lookup(args, base, token) if args.check == 'lookup' else availability(args, base, token)
    args.report.parent.mkdir(parents=True, exist_ok=True)
    with args.report.open('x', encoding='utf-8') as writer:
        json.dump(result, writer, indent=2)
        writer.write('\n')
    print(f'{result["requirement"]}: HTTP criteria {"PASS" if result["passed"] else "FAIL"}.')
    if result.get('requiresRestartReview'):
        print('Use the staging service log to complete the restart criterion.')
    return 0 if result['passed'] else 1


if __name__ == '__main__':
    try:
        raise SystemExit(main())
    except (OSError, ValueError) as problem:
        raise SystemExit(str(problem)) from problem

