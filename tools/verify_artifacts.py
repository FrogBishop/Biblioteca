"""Audit exact-version deliverables, including remapped metadata and both variants."""
from pathlib import Path
import argparse
import hashlib
import json
import re
import struct
import tomllib
import zipfile

ROOT = Path(__file__).resolve().parents[1]
CONFIG = tomllib.loads((ROOT / 'stonecutter.properties.toml').read_text(encoding='utf-8'))
VERSIONS = [key for key in CONFIG if key == '20w14infinite' or re.fullmatch(r'\d+(?:\.\d+)+', key)]
UI_AUDIO = {'ClientLevelDirtyMixin', 'DebugOverlayYLoopMixin',
            'ClientLevelSoundYLoopMixin', 'SoundEngineYLoopMixin', 'SubtitleDirectionYLoopMixin'}


def inspect(version, no_render, mod_version, artifact_dir=None):
    suffix = '-norender' if no_render else ''
    file = (artifact_dir or ROOT / 'build/distributions') / f'biblioteca-{mod_version}+{version}{suffix}.jar'
    infinite = version == '20w14infinite'
    node = (1, 15) if infinite else tuple(map(int, version.split('.')))
    java = 25 if node >= (26, 1) else 21 if node >= (1, 20, 5) else 17
    with zipfile.ZipFile(file) as jar:
        names = set(jar.namelist())
        meta = json.loads(jar.read('fabric.mod.json'))
        assert meta['version'] == f'{mod_version}+{version}{suffix}', (file, 'version')
        assert meta['depends']['minecraft'] == ('1.16-alpha.20.13.inf' if infinite else version), (file, 'unsafe Minecraft range')
        assert meta['depends']['java'] == f'>={java}', (file, 'Java version')
        minimum_loader = CONFIG[version]['deps'].get('min_fabric_loader', CONFIG['deps']['min_fabric_loader'])
        assert meta['depends']['fabricloader'] == '>=' + minimum_loader, (file, 'Fabric Loader version')
        api_version = CONFIG[version]['deps']['fabric_api']
        with zipfile.ZipFile(ROOT / '.gradle/fabric-api' / api_version / 'fabric-api.jar') as api:
            api_id = json.loads(api.read('fabric.mod.json'))['id']
        if infinite:
            expected_modules = {'fabric-api-base', 'fabric-commands-v0', 'fabric-networking-v0', 'fabric-resource-loader-v0'}
            assert api_id not in meta['depends'], (file, 'obsolete API umbrella dependency')
            bundled = set()
            for nested in meta.get('jars', []):
                path = nested['file']
                with zipfile.ZipFile(__import__('io').BytesIO(jar.read(path))) as module:
                    bundled.add(json.loads(module.read('fabric.mod.json'))['id'])
                original = ROOT / '.gradle/fabric-api' / api_version / Path(path).name
                assert jar.read(path) == original.read_bytes(), (file, 'modified bundled API', path)
            assert bundled == expected_modules, (file, 'bundled API modules', bundled)
            assert expected_modules <= set(meta['depends']), (file, 'undeclared API module dependencies')
        else:
            assert api_id in meta['depends'], (file, 'Fabric API dependency id', api_id)
        client = json.loads(jar.read('biblioteca.client.mixins.json'))
        common = json.loads(jar.read('biblioteca.mixins.json'))
        legacy_position = 'LegacyEntityPositionYLoopMixin'
        assert (legacy_position in common['mixins']) == (node < (1, 17)), (file, 'legacy position hook selection')
        assert ('babel/biblioteca/mixin/' + legacy_position + '.class' in names) == (node < (1, 17)), (file, 'legacy position class selection')
        for config, key in [(client, 'client'), (common, 'mixins')]:
            assert config['required'] and config['injectors']['defaultRequire'] == 1, (file, 'non-strict mixins')
            for mixin in config[key]:
                assert config['package'].replace('.', '/') + '/' + mixin + '.class' in names, (file, 'missing mixin', mixin)
            if java < 25:
                assert config.get('refmap') == 'biblioteca.refmap.json', (file, 'missing refmap declaration')
        if java < 25:
            refmap = json.loads(jar.read('biblioteca.refmap.json'))
            assert refmap['mappings'], (file, 'empty refmap')
            assert 'net/minecraft/class_' in json.dumps(refmap), (file, 'refmap not intermediary')
            if node < (1, 17):
                field = 'Lnet/minecraft/world/level/pathfinder/BlockPathTypes;OPEN:Lnet/minecraft/world/level/pathfinder/BlockPathTypes;'
                selector = refmap['mappings']['babel/biblioteca/mixin/LegacyWalkNodeEvaluatorYLoopMixin'][field]
                assert re.fullmatch(r'Lnet/minecraft/class_\d+;field_\d+:Lnet/minecraft/class_\d+;', selector), (file, 'unresolvable pathfinding field', selector)
        if no_render:
            core = UI_AUDIO | {'ProjectileUtilYLoopMixin'}
            if infinite:
                core.update({'InfiniteDisconnectMixin', 'InfiniteIntegratedServerMixin'})
            if node >= (1, 19, 4):
                core.update({'CreateWorldScreenMoreTabMixin', 'GridLayoutTabAccessor'})
            else:
                core.add('LegacyCreateWorldScreenMixin')
            if node >= (1, 20, 3):
                core.add('SubtitleDistanceYLoopMixin')
            if node >= (1, 21, 2):
                core.add('ClientPacketListenerYLoopMixin')
            if node < (26, 1):
                core.add('LegacyInteractionLocationYLoopMixin')
            assert set(client['client']) == core, (file, 'no-render hook drift')
        else:
            visibility = 'SectionOcclusionGraphLoopMixin' if node >= (1, 20, 2) else 'LegacyTerrainVisibilityMixin'
            assert {'RainImpactsYLoopMixin', visibility, 'BlockEntityRenderRangeYLoopMixin',
                    'OptionsSubScreenAccessor', 'VideoSettingsScreenMixin'} <= set(client['client']), (file, 'missing visuals')
            expected = ('LevelRendererYLoopMixin' if node >= (26, 3) else 'GpuTerrainYLoopMixin' if node >= (1, 21, 6)
                        else 'GpuLayerTerrainYLoopMixin' if node >= (1, 21, 5) else 'ClassicTerrainYLoopMixin' if node >= (1, 17)
                        else 'FixedTerrainYLoopMixin')
            assert expected in client['client'], (file, 'wrong terrain backend')
        assert 'ImprovedTransparencyYLoopMixin' not in client['client'], (file, 'forced OIT')
        sodium_config = 'biblioteca.sodium.mixins.json'
        sodium_classes = [name for name in names if name.startswith('babel/biblioteca/client/sodium/')]
        if version == '1.16.5' and not no_render:
            optional = json.loads(jar.read(sodium_config))
            assert {'config': sodium_config, 'environment': 'client'} in meta['mixins'], (file, 'missing optional Sodium registration')
            assert optional['required'] and optional['injectors']['defaultRequire'] == 1, (file, 'non-strict Sodium mixins')
            assert optional.get('refmap') == 'biblioteca.refmap.json', (file, 'missing Sodium refmap')
            for mixin in optional['client']:
                assert optional['package'].replace('.', '/') + '/' + mixin + '.class' in names, (file, 'missing Sodium bridge', mixin)
            assert 'sodium' not in meta['depends'], (file, 'Sodium must remain optional')
            assert not any(name.startswith('me/jellysquid/') for name in names), (file, 'bundled Sodium code')
        else:
            assert sodium_config not in names and not sodium_classes, (file, 'Sodium bridge leaked into another target or no-render')
        modern_sodium = 'biblioteca.sodium-compat.mixins.json'
        modern_sodium_classes = [name for name in names if name.startswith('babel/biblioteca/client/sodiumcompat/')]
        if version not in ('1.16.5', '20w14infinite') and not no_render:
            optional = json.loads(jar.read(modern_sodium))
            assert {'config': modern_sodium, 'environment': 'client'} in meta['mixins']
            assert optional['required'] and optional['injectors']['defaultRequire'] == 1
            for mixin in optional['client']:
                assert optional['package'].replace('.', '/') + '/' + mixin + '.class' in names
            assert 'sodium' not in meta['depends']
            assert not any(name.startswith(('me/jellysquid/', 'net/caffeinemc/')) for name in names)
        else:
            assert modern_sodium not in names and not modern_sodium_classes, (file, 'optional Sodium bridge leaked into no-render')
        if 'accessWidener' in meta:
            header = ' '.join(jar.read(meta['accessWidener']).decode().splitlines()[0].split())
            assert header == ('accessWidener v2 official' if java == 25 else 'accessWidener v2 intermediary'), (file, header)
        for name in names:
            if name.startswith('babel/') and name.endswith('.class'):
                assert struct.unpack('>H', jar.read(name)[6:8])[0] <= java + 44, (file, 'class bytecode exceeds Java target', name)
    print(f'ARTIFACT_OK {file.name}', flush=True)
    return {'minecraft': version, 'variant': 'norender' if no_render else 'full', 'file': str(file.relative_to(ROOT)),
            'sha256': hashlib.sha256(file.read_bytes()).hexdigest(), 'java': java}


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--versions', default='')
    parser.add_argument('--artifact-dir', type=Path, default=ROOT / 'build/distributions')
    parser.add_argument('--mod-version', default=CONFIG['mod']['version'])
    args = parser.parse_args()
    versions = args.versions.split(',') if args.versions else VERSIONS
    assert set(versions) <= set(VERSIONS), 'Unknown Minecraft version'
    result = [inspect(v, no_render, args.mod_version, args.artifact_dir.resolve()) for v in versions for no_render in (False, True)]
    output = ROOT / 'build/validation/artifacts.json'
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(result, indent=2) + '\n', encoding='utf-8')
    print(f'ARTIFACTS_OK {len(result)} exact-version deliverables')


if __name__ == '__main__':
    main()
