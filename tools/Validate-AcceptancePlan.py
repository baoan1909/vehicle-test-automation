"""Validate the CoParking Chapter 6 traceability catalog and optional fresh results."""
import argparse
from collections import Counter
import json
from pathlib import Path
import re
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
VIEWPORT = re.compile(r'\b(?:NativeContext\.setViewport|WebUI\.setViewPortSize)\(\s*(\d+)\s*,\s*(\d+)\s*\)')


def read_json(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))


def require(condition, error):
    if not condition:
        raise ValueError(error)


def test_inventory():
    cases = {}
    for file in sorted((ROOT / 'Include/data').glob('UC*.json')):
        for case in read_json(file):
            case_id = case['id']
            require(case_id not in cases, f'Duplicate test case: {case_id}')
            ref = case['testCaseId']
            require(ref.startswith('Test Cases/UseCases/'), f'Unexpected test path: {ref}')
            cases[case_id] = case
    return cases


def validate_case(case):
    ref = case['testCaseId']
    root = ET.parse(ROOT / (ref + '.tc')).getroot()
    require(root.findtext('name') == case['id'], f'XML test case name mismatch: {ref}')
    require(root.findtext('testCaseGuid') == case['guid'], f'XML test case GUID mismatch: {ref}')
    script_dir = ROOT / ref.replace('Test Cases/', 'Scripts/', 1)
    scripts = list(script_dir.glob('Script*.groovy'))
    require(len(scripts) == 1, f'Expected one native script: {ref}')
    source = scripts[0].read_text(encoding='utf-8-sig')
    require(f"NativeContext.begin('{case['id']}')" in source, f'Wrong native context: {ref}')
    require('qa.Automation.runCase' not in source, f'Legacy dispatcher: {ref}')
    if case['type'] == 'UI':
        mobile = [(int(w), int(h)) for w, h in VIEWPORT.findall(source) if int(w) < 1024]
        route = str(case.get('route', ''))
        require(not mobile or not route.startswith('/admin'), f'Mobile viewport on admin UI: {ref}')
        if mobile and case.get('role') == 'customer' and route.startswith('/customer/'):
            require(all(size == (390, 844) for size in mobile), f'Unexpected customer mobile viewport: {ref}')
    return source


def validate_suite(path, cases_by_ref):
    root = ET.parse(path).getroot()
    require(root.findtext('maxConcurrentInstances') == '1', f'Suite must run sequentially: {path.name}')
    seen = set()
    for link in root.findall('testCaseLink'):
        ref = link.findtext('testCaseId')
        require(ref in cases_by_ref, f'Unknown suite case {ref}: {path.name}')
        require(ref not in seen, f'Duplicate suite entry {ref}: {path.name}')
        require(link.findtext('isRun') == 'true' and link.findtext('isReuseDriver') == 'false',
                f'Unexpected execution flags: {path.name} / {ref}')
        seen.add(ref)
    require(seen, f'Empty suite: {path.name}')
    return seen


def record_status(statuses, key, status):
    statuses[key] = status if statuses.get(key, status) == status else 'CONFLICT'


def report_statuses(paths, known_ids):
    statuses = {}
    aliases = {'PASS': 'PASSED', 'FAIL': 'FAILED', 'NOT EXECUTED': 'NOT_EXECUTED'}
    for path in paths:
        data = read_json(path)
        rows = data['cases']
        require(isinstance(rows, list), f'Expected an execution-results cases list: {path.name}')
        for row in rows:
            case_id = row.get('id') or row.get('testCaseId')
            if case_id not in known_ids:
                continue
            value = str(row.get('status', '')).upper()
            value = aliases.get(value, value)
            require(value in {'PASSED', 'FAILED', 'ERROR', 'SUSPENDED', 'NOT_EXECUTED', 'CRASHED', 'SKIPPED', 'INCOMPLETE'},
                    f'Unsupported execution status for {case_id}: {value}')
            record_status(statuses, case_id, value)
    return statuses


def junit_test_ids(ref):
    relative_class = ref['path'].split('/src/test/java/', 1)[1]
    class_name = relative_class.removesuffix('.java').replace('/', '.')
    return [(class_name, method) for method in ref['methods']]


def junit_statuses(paths, known_ids):
    statuses = {}
    for path in paths:
        root = ET.parse(path).getroot()
        require(root.tag in {'testsuite', 'testsuites'}, f'Expected JUnit XML report: {path.name}')
        for case in root.iter('testcase'):
            key = (case.get('classname'), case.get('name'))
            if key not in known_ids:
                continue
            status = 'PASSED'
            for tag, result in (('failure', 'FAILED'), ('error', 'ERROR'), ('skipped', 'SKIPPED')):
                if case.find(tag) is not None:
                    status = result
                    break
            record_status(statuses, key, status)
    return statuses


def main():
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument('--report', type=Path, action='append', default=[],
                     help='Fresh execution-results.json from the same build and accepted execution cycle.')
    cli.add_argument('--junit-report', type=Path, action='append', default=[],
                     help='Fresh Maven Surefire TEST-*.xml for linked backend tests.')
    args = cli.parse_args()
    plan = read_json(ROOT / 'Include/traceability/acceptance-criteria.json')
    cases = test_inventory()
    sources = {case_id: validate_case(case) for case_id, case in cases.items()}
    cases_by_ref = {case['testCaseId']: case for case in cases.values()}
    require(len(cases_by_ref) == len(cases), 'Duplicate Katalon paths.')
    required = set()
    seen = set()
    story_ids = set()
    flow_ids = set()
    for row in plan['criteria']:
        case_ids = row['cases']
        require(row['ac'] not in seen, f'Duplicate AC: {row["ac"]}')
        require(set(case_ids) <= cases.keys(), f'Unknown case link: {row["ac"]}')
        backend_tests = row.get('backendTests', [])
        for ref in backend_tests:
            path = Path(ref['path'])
            require(not path.is_absolute() and '..' not in path.parts and path.suffix == '.java',
                    f'Invalid backend source reference: {row["ac"]}')
            require('/src/test/java/' in ref['path'] and ref['methods'],
                    f'Expected Java test source path and method names: {row["ac"]}')
        require(case_ids or backend_tests or row['pending'], f'AC has neither tests nor a stated gap: {row["ac"]}')
        seen.add(row['ac'])
        story_ids.add(row['story'])
        flow_ids.add(row['flow'])
        required.update(case_ids)
    require(len(seen) == 96 and len(story_ids) == 27 and len(flow_ids) == 11, 'Expected 96 AC, 27 US and 11 flows.')
    require({r['id'] for r in plan['businessRules']} == {f'BR-{i:02}' for i in range(1, 32)}, 'Expected 31 BR.')
    require({r['id'] for r in plan['nonFunctional']} == {f'NFR-{i:02}' for i in range(1, 9)}, 'Expected 8 NFR.')
    planned_suites = list((ROOT / 'Test Suites/TheoKeHoach').rglob('*.ts'))
    require(planned_suites, 'Missing planned suites.')
    suite_cases = set()
    for path in planned_suites:
        suite_cases.update(validate_suite(path, cases_by_ref))
    require({cases[key]['testCaseId'] for key in required} <= suite_cases, 'A linked case is missing from the planned suites.')
    viewports = read_json(ROOT / 'Include/traceability/viewports.json')
    require(len(viewports) >= 6, 'NFR-04 needs at least 6 representative screens.')
    route_pairs = {(row['route'], row['width'], row['height']) for row in viewports}
    require(len(route_pairs) == len(viewports), 'Duplicate representative screen and viewport.')
    for row in viewports:
        case = cases[row['case']]
        require(case['route'] == row['route'], f'Viewport route mismatch for {row["case"]}.')
        expected = (str(row['width']), str(row['height']))
        require(expected in VIEWPORT.findall(sources[row['case']]), f'Missing viewport for {row["case"]}.')
        require(case['testCaseId'] in suite_cases, f'No plan suite runs {row["case"]}.')
    print(f'Inventory: {len(cases)} cases. Plan: {len(planned_suites)} sequential suites, {len(required)} linked AC cases.')
    linked_acs = sum(bool(row['cases']) for row in plan['criteria'])
    gaps = sum(bool(row['pending']) for row in plan['criteria'])
    junit_links = {
        row['ac']: [key for ref in row.get('backendTests', []) for key in junit_test_ids(ref)]
        for row in plan['criteria']
    }
    print(f'Design: {linked_acs}/96 AC have Katalon links; '
          f'{sum(bool(keys) for keys in junit_links.values())}/96 have backend test references. '
          f'{gaps}/96 AC have explicit pending coverage or evidence.')
    if not args.report and not args.junit_report:
        print('Execution: not evaluated without fresh Katalon or JUnit reports.')
        return
    statuses = report_statuses(args.report, cases.keys())
    junit_results = junit_statuses(args.junit_report, {key for keys in junit_links.values() for key in keys})
    print(f'Evidence: {len(statuses)} Katalon cases and {len(junit_results)} linked JUnit methods matched.')
    outcomes = Counter()
    for row in plan['criteria']:
        results = [statuses.get(key, 'NOT_EXECUTED') for key in row['cases']]
        results.extend(junit_results.get(key, 'NOT_EXECUTED') for key in junit_links[row['ac']])
        if any(result in {'FAILED', 'ERROR', 'CRASHED', 'CONFLICT'} for result in results):
            outcome = 'FAILED_OR_CONFLICT'
        elif row['pending']:
            outcome = 'PENDING_COVERAGE'
        elif results and all(result == 'PASSED' for result in results):
            outcome = 'PASSED'
        else:
            outcome = 'AWAITING_RESULTS'
        outcomes[outcome] += 1
    print('Execution assessment:', dict(sorted(outcomes.items())))


if __name__ == '__main__':
    try:
        main()
    except (OSError, ValueError, KeyError, TypeError, ET.ParseError) as problem:
        raise SystemExit(f'Validation failed: {problem}') from problem
