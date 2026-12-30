from pathlib import Path
import re
import xml.etree.ElementTree as ET

root=Path(__file__).resolve().parents[1]
main=root/'app/src/main'
res=main/'res'
sources=list((main/'java').rglob('*.java'))
xmls=list(main.rglob('*.xml'))
for file in xmls:
    ET.parse(file)
ids=set()
for file in xmls:
    ids.update(re.findall(r'@\+id/(\w+)',file.read_text()))
for file in sources:
    for kind,name in re.findall(r'(?<!android\.)\bR\.(id|layout|drawable|xml|mipmap)\.(\w+)',file.read_text()):
        if kind=='id':
            assert name in ids,(file,kind,name)
        else:
            assert any(p.stem==name for p in res.glob(f'{kind}*/*')),(file,kind,name)
ns='{http://schemas.android.com/apk/res/android}'
manifest=ET.parse(main/'AndroidManifest.xml')
providers=[r for r in manifest.findall('./application/receiver') if any(m.get(ns+'name')=='android.appwidget.provider' for m in r.findall('meta-data'))]
for receiver in providers:
    cls=receiver.get(ns+'name').split('$')[0][1:]
    assert (main/'java/com/essential/widgets'/f'{cls}.java').exists(),cls
    for meta in receiver.findall('meta-data'):
        if meta.get(ns+'name')=='android.appwidget.provider':
            assert (res/'xml'/(meta.get(ns+'resource').split('/')[-1]+'.xml')).exists()
assert len(providers)==42
assert (root/'app/debug.keystore').exists()
assert (root/'.github/workflows/build.yml').exists()
print(f'Validated {len(xmls)} XML files, {len(sources)} Java file references and {len(providers)} providers.')
