"""Verify the release artifact before copying it to a dev33 instance."""
import json
import sys
import tomllib
from zipfile import ZipFile

with ZipFile(sys.argv[1]) as jar:
    names = set(jar.namelist())
    meta = tomllib.loads(jar.read('META-INF/mods.toml').decode())
    assert [m['modId'] for m in meta['mods']] == ['gtoex']
    assert {'forge', 'minecraft', 'gtceu', 'gtocore', 'ae2'} <= {
        dep['modId'] for dep in meta['dependencies']['gtoex'] if dep['mandatory']}
    assert not any('gtl_qingjiao' in n or 'qingjiao_generator' in n for n in names)
    assert not any(n.startswith(('com/gregtechceu/', 'appeng/')) for n in names)
    cells = ('infinite_ae_cell', 'infinite_basic_fluid_cell')
    for cell in cells:
        model = json.loads(jar.read(f'assets/gtoex/models/item/{cell}.json'))
        assert model['parent'] == 'ae2lt:item/infinite_storage_cell'
    items = ('neutronium_wrench', 'infinite_circuit_cell', *cells)
    for item in items:
        json.loads(jar.read(f'assets/gtoex/models/item/{item}.json'))
    for lang in ('en_us', 'zh_cn'):
        translations = json.loads(jar.read(f'assets/gtoex/lang/{lang}.json'))
        assert all(f'item.gtoex.{item}' in translations for item in items)
print('dev33 release metadata, assets and package isolation OK')
