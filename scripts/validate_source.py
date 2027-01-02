from pathlib import Path
import re
import argparse
import struct
import zipfile
import xml.etree.ElementTree as ET
from apk_manifest import read_manifest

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
assert len(providers)==45
assert (root/'app/debug.keystore').exists()
assert (root/'.github/workflows/build.yml').exists()
print(f'Validated {len(xmls)} XML files, {len(sources)} Java file references and {len(providers)} providers.')

# New launcher entries have unique provider-info resources and distinct named previews.
new_providers=[r for r in providers if r.get(ns+'name','').startswith('.LifeWidgets$')]
assert len(new_providers)==22
new_infos=[]
new_previews=[]
for receiver in new_providers:
    name=receiver.get(ns+'name')
    assert receiver.get(ns+'label','').startswith('@string/widget_label_'),name
    assert any(a.get(ns+'name')=='android.appwidget.action.APPWIDGET_UPDATE' for a in receiver.findall('intent-filter/action')),name
    info_name=[m.get(ns+'resource').split('/')[-1] for m in receiver.findall('meta-data') if m.get(ns+'name')=='android.appwidget.provider'][0]
    new_infos.append(info_name)
    info=ET.parse(res/'xml'/(info_name+'.xml')).getroot()
    assert info.get(ns+'widgetCategory')=='home_screen',name
    assert info.get(ns+'initialLayout'),name
    preview=info.get(ns+'previewLayout')
    assert preview and (res/'layout'/(preview.split('/')[-1]+'.xml')).exists(),name
    new_previews.append(preview)
assert len(set(new_infos))==22,'New widgets must use individually named metadata'
assert len(set(new_previews))==22,'Every new widget must have a distinct launcher preview'
assert (res/'drawable/lock_preview.xml').exists()
print('Verified 22 distinct new widget registrations and launcher previews.')

# Responsive layouts must keep every ID addressed by their shared RemoteViews renderer.
def layout_ids(name):
    r=ET.parse(res/'layout'/f'{name}.xml').getroot()
    found=[e.get(ns+'id').split('/')[-1] for e in r.iter() if e.get(ns+'id')]
    assert len(found)==len(set(found)),('Duplicate view ID',name)
    return set(found)
for expanded,compact in [('widget_holiday','widget_holiday_compact'),('widget_composer','widget_composer_compact')]:
    # The wide holiday layout has structural IDs not used in build(); require functional IDs.
    structural={'holiday_next_section','holiday_month_rows'}
    assert layout_ids(expanded)-structural<=layout_ids(compact),(expanded,compact)
assert {f'alarm_{part}{i}' for i in range(5) for part in ('row','time','label','toggle')}|{'alarm_page'}<=layout_ids('widget_alarm')
todo_required={'todo_card','bg','todo_edit','todo_heading','todo_count','todo_progress','todo_list','todo_empty','todo_down','add','note'}
for slots in range(1,5):
    name='widget_todo_scroll' if slots==4 else f'widget_todo_scroll_{slots}'
    assert todo_required<=layout_ids(name),name
    root_layout=ET.parse(res/'layout'/f'{name}.xml').getroot()
    card=root_layout.find(".//*[@"+ns+"id='@+id/todo_card']")
    assert card is not None and card.get(ns+'layout_height')==f'{48+33*slots}dp',name
    assert card.get(ns+'layout_gravity')=='top',name
    listview=root_layout.find(".//*[@"+ns+"id='@+id/todo_list']")
    assert listview is not None and listview.get(ns+'dividerHeight')=='1dp',name
    note=root_layout.find(".//*[@"+ns+"id='@+id/note']")
    assert note is not None and note.get(ns+'layout_height')=='33dp',name
assert ET.parse(res/'layout'/'widget_task_scroll_row.xml').getroot().get(ns+'layout_height')=='32dp'
print('Verified all four bounded To-do card heights and fixed scrolling row geometry.')
assert {'calendar_prev','calendar_next','calendar_month_title'}<=layout_ids('widget_calendar')
assert {'prayer_next_countdown'}|{f'prayer_remaining_cell{i}' for i in range(5)}<=layout_ids('widget_prayer_times')
for name in ['calendar_info','clock_info','holiday_info','prayer_info','todo_info','life_alarm_info','composer_info']:
    info=ET.parse(res/'xml'/f'{name}.xml').getroot()
    assert int(info.get(ns+'minResizeWidth').removesuffix('dp'))<=116,name
print('Verified compact layouts, five alarm control rows, month navigation and minimum resize widths.')
assert any(p.get(ns+'name')=='android.permission.VIBRATE' for p in manifest.findall('uses-permission')), 'Alarm vibration permission missing'
assert (main/'java/com/essential/widgets/AlarmSound.java').exists()


# Optional post-build verification, executed in CI against the actual delivered APK.
parser=argparse.ArgumentParser()
parser.add_argument('--apk',type=Path)
# Compatibility with the V2.3 workflow, even when GitHub web upload
# skipped the hidden .github directory. The text dump is never trusted,
# opened or parsed: the real binary manifest inside --apk is authoritative.
parser.add_argument('--apk-manifest',type=Path,help='Deprecated; ignored in favor of the binary manifest inside --apk')
args=parser.parse_args()
if args.apk_manifest is not None and args.apk is None:
    parser.error('--apk-manifest requires --apk for binary APK verification')
if args.apk:
    if args.apk_manifest is not None:
        print('Legacy workflow detected: verifying AndroidManifest.xml directly inside the APK.')
    # Read the actual APK binary manifest, not SDK-generated text.
    with zipfile.ZipFile(args.apk) as apk:
        compiled=read_manifest(apk.read('AndroidManifest.xml'))
    package=compiled.get('package')
    assert package=='com.essential.widgets',package
    assert compiled.get(ns+'versionName')=='2.8',compiled.get(ns+'versionName')
    assert compiled.get(ns+'versionCode')=='23',compiled.get(ns+'versionCode')
    def fqcn(name):
        if name.startswith('.'):return package+name
        if '.' not in name:return package+'.'+name
        return name
    wanted={fqcn(r.get(ns+'name')) for r in providers}
    actual={fqcn(r.get(ns+'name')) for r in compiled.findall('./application/receiver')
        if any(m.get(ns+'name')=='android.appwidget.provider' for m in r.findall('meta-data'))}
    assert actual==wanted,('Compiled APK widget registration mismatch',sorted(wanted-actual),sorted(actual-wanted))
    required_components={
        'receiver': {package+'.LifeWidgets$LockAdmin', package+'.AlarmEngine$Receiver'},
        'service': {package+'.LockAccess', package+'.AlarmEngine$RingService', package+'.TaskCollectionService'},
        'activity': {package+'.LifeSettings',package+'.MainActivity',package+'.StudioActivity'},
    }
    for tag, expected in required_components.items():
        actual_components={fqcn(r.get(ns+'name')) for r in compiled.findall('./application/'+tag)}
        assert expected<=actual_components, ('Missing '+tag, sorted(expected-actual_components))
    # Verify that the declared provider classes are in the APK DEX class definitions,
    # not merely strings in the source or manifest. Handles multidex.
    def dex_classes(data):
        assert data[:4]==b'dex\n','Unsupported DEX format'
        u32=lambda off:struct.unpack_from('<I',data,off)[0]
        string_count,string_off=u32(56),u32(60)
        type_count,type_off=u32(64),u32(68)
        class_count,class_off=u32(96),u32(100)
        for i in range(class_count):
            type_index=u32(class_off+32*i)
            assert type_index<type_count
            string_index=u32(type_off+4*type_index)
            assert string_index<string_count
            offset=u32(string_off+4*string_index)
            while data[offset]&128:offset+=1
            offset+=1 # skip UTF-16 length ULEB128
            descriptor=data[offset:data.index(0,offset)].decode('utf-8',errors='replace')
            if descriptor.startswith('L') and descriptor.endswith(';'):
                yield descriptor[1:-1].replace('/','.')
    classes=set()
    with zipfile.ZipFile(args.apk) as apk:
        for n in apk.namelist():
            if re.fullmatch(r'classes(?:\d+)?\.dex',n):classes.update(dex_classes(apk.read(n)))
    assert wanted<=classes,('Provider classes missing from APK DEX',sorted(wanted-classes))
    assert package+'.LifeWidgets$LockAdmin' in classes
    assert package+'.LifeSettings' in classes
    assert package+'.LockAccess' in classes
    assert package+'.AlarmEngine$Receiver' in classes
    assert package+'.AlarmEngine$RingService' in classes
    assert package+'.AlarmSound' in classes
    assert {package+'.'+n for n in ('MainActivity','Tasks','TaskListModel','TaskPaging','TaskCollectionService','StudioActivity','Glass','GlassTheme')}<=classes, 'Missing task or theme management classes'
    print('APK VERIFIED: version 2.8 (23), all 45 widget providers and DEX classes, task and theme management, lock/alarm receivers and services, and settings.')
