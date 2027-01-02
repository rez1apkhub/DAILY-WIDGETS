"""Regression fixtures for APK verification, including literal ampersands.

These are synthetic binary manifest/DEX structures, not installable APKs.
The CI still verifies the actual Gradle-built APK separately.
"""
from pathlib import Path
import struct
import subprocess
import sys
import tempfile
import unittest
import xml.etree.ElementTree as ET
import zipfile

from apk_manifest import read_manifest

ROOT = Path(__file__).resolve().parents[1]
NS = "http://schemas.android.com/apk/res/android"
A = "{" + NS + "}"
PACKAGE = "com.essential.widgets"
NONE = 0xffffffff
SRC = ROOT / "app/src/main/AndroidManifest.xml"


def chunk(typ, extra=b"", payload=b""):
    return struct.pack("<HHI", typ, 8+len(extra), 8+len(extra)+len(payload)) + extra + payload


def encode_manifest(root, utf8=True):
    strings = []
    index = {}

    def ref(s):
        if s is None:
            return NONE
        if s not in index:
            index[s] = len(strings)
            strings.append(s)
        return index[s]

    def split(s):
        if s.startswith("{"):
            uri, name = s[1:].split("}", 1)
            return ref(uri), ref(name)
        return NONE, ref(s)

    def node(typ, payload):
        return chunk(typ, struct.pack("<II", 1, NONE), payload)

    def serialize(el):
        ns, name = split(el.tag)
        attrs = []
        for key, v in el.attrib.items():
            ans, aname = split(key)
            if key == A+"versionCode":
                raw, value_type, value = NONE, 0x10, int(v)
            elif v.startswith("@"):
                raw, value_type, value = NONE, 0x01, 0x7f070123
            elif v in ("true", "false"):
                raw, value_type, value = NONE, 0x12, int(v == "true")
            else:
                raw, value_type, value = ref(v), 0x03, ref(v)
            attrs.append(struct.pack("<IIIHBBI", ans, aname, raw, 8, 0, value_type, value))
        attrs = b"".join(attrs)
        head = struct.pack("<IIHHHHHH", ns, name, 20, 20, len(el.attrib), 0, 0, 0)
        return node(0x0102, head + attrs) + b"".join(serialize(c) for c in el) + node(0x0103, struct.pack("<II", ns, name))

    prefix, uri = ref("android"), ref(NS)
    namespace = struct.pack("<II", prefix, uri)
    nodes = node(0x0100, namespace) + serialize(root) + node(0x0101, namespace)
    offsets, blob = [], bytearray()

    def length(n):
        assert n < 32768
        return bytes([n]) if n < 128 else bytes([128 | (n>>8), n&255])

    for s in strings:
        offsets.append(len(blob))
        wide = s.encode("utf-16-le")
        if utf8:
            narrow = s.encode("utf-8")
            blob.extend(length(len(wide)//2) + length(len(narrow)) + narrow + b"\0")
        else:
            blob.extend(struct.pack("<H", len(wide)//2) + wide + b"\0\0")
    blob.extend(b"\0" * (-len(blob)%4))
    table = b"".join(struct.pack("<I", x) for x in offsets)
    pool = chunk(1, struct.pack("<IIIII", len(strings), 0, 0x100 if utf8 else 0, 28+len(table), 0), table + blob)
    resource_map = chunk(0x0180, payload=struct.pack("<I", 0))
    return chunk(3, payload=pool+resource_map+nodes)


def manifest():
    root = ET.parse(SRC).getroot()
    root.set("package", PACKAGE)
    root.set(A+"versionCode", "23")
    root.set(A+"versionName", "2.8")
    root.find("application").set(A+"label", 'Alarm & Timer < Daily "Widgets" · বাংলা '+ "x"*130)
    return root


def names(root):
    return sorted({PACKAGE+n.get(A+"name") for n in root.findall("application/receiver") if any(m.get(A+"name")=="android.appwidget.provider" for m in n.findall("meta-data"))}
                  | {PACKAGE+"."+n for n in ("LifeWidgets$LockAdmin","LifeSettings","LockAccess","AlarmEngine$Receiver","AlarmEngine$RingService","AlarmSound","MainActivity","Tasks","TaskListModel","TaskPaging","TaskCollectionService","StudioActivity","Glass","GlassTheme")})


def fixture_dex(classes):
    # Minimal string/type/class tables consumed by the existing verifier.
    # Not a valid executable DEX: this is a unit test for table traversal only.
    n = len(classes)
    string_off, type_off, class_off = 112, 112+4*n, 112+8*n
    data = bytearray(class_off+32*n)
    data[:8] = b"dex\n035\0"
    for off, value in [(56,n),(60,string_off),(64,n),(68,type_off),(96,n),(100,class_off)]:
        struct.pack_into("<I", data, off, value)
    for i, name in enumerate(classes):
        desc = ("L"+name.replace(".","/")+";").encode()
        assert len(desc)<128
        struct.pack_into("<I", data, string_off+i*4, len(data))
        struct.pack_into("<I", data, type_off+i*4, i)
        struct.pack_into("<I", data, class_off+i*32, i)
        data.extend(bytes([len(desc)]) + desc + b"\0")
    return data


class ManifestTests(unittest.TestCase):
    def test_binary_encodings_and_literal_values(self):
        for utf8 in [True, False]:
            expected = manifest()
            r = read_manifest(encode_manifest(expected, utf8))
            self.assertEqual(r.get(A+"versionCode"), "23")
            self.assertEqual(r.get(A+"versionName"), "2.8")
            self.assertEqual(r.find("application").get(A+"label"), expected.find("application").get(A+"label"))
            self.assertEqual(names(r), names(expected))

    def test_invalid_binary_rejected(self):
        data = encode_manifest(manifest())
        for bad in [b"<manifest/>", data[:-1], b"\0"*len(data)]:
            with self.assertRaises(ValueError):
                read_manifest(bad)

    def test_verify_apk_success_and_fail_closed(self):
        with tempfile.TemporaryDirectory() as tmp:
            apk_path = Path(tmp)/"fixture.apk"
            for variant in ("valid", "missing_provider", "wrong_version", "missing_class"):
                root = manifest()
                classes = names(root)
                if variant == "missing_provider":
                    app = root.find("application")
                    app.remove(next(r for r in app.findall("receiver") if r.get(A+"name")==".ClockWidget"))
                elif variant == "wrong_version":
                    root.set(A+"versionName", "2.3")
                elif variant == "missing_class":
                    classes.remove(PACKAGE+".ClockWidget")
                with zipfile.ZipFile(apk_path,"w") as z:
                    z.writestr("AndroidManifest.xml", encode_manifest(root))
                    z.writestr("classes.dex", fixture_dex(classes[:20]))
                    z.writestr("classes2.dex", fixture_dex(classes[20:]))
                p = subprocess.run([sys.executable,str(ROOT/"scripts/validate_source.py"),"--apk",str(apk_path)],capture_output=True,text=True)
                if variant == "valid":
                    self.assertEqual(p.returncode,0,p.stdout+p.stderr)
                    self.assertIn("APK VERIFIED",p.stdout)
                else:
                    self.assertNotEqual(p.returncode,0,variant)
                    self.assertNotIn("APK VERIFIED",p.stdout)

    def test_legacy_workflow_arguments(self):
        with tempfile.TemporaryDirectory() as tmp:
            apk_path = Path(tmp)/"fixture.apk"
            text_dump = Path(tmp)/"daily-widgets-apk-manifest.xml"
            text_dump.write_text('<manifest><application label="Alarm & Timer"/></manifest>')
            command = [sys.executable, str(ROOT/"scripts/validate_source.py")]
            for case in ("valid", "missing_class", "wrong_version"):
                root = manifest()
                classes = names(root)
                if case == "missing_class":
                    classes.remove(PACKAGE+".ClockWidget")
                elif case == "wrong_version":
                    root.set(A+"versionCode", "16")
                with zipfile.ZipFile(apk_path,"w") as z:
                    z.writestr("AndroidManifest.xml", encode_manifest(root))
                    z.writestr("classes.dex",fixture_dex(classes))
                for dump in (text_dump, Path(tmp)/"not-exported.xml"):
                    p = subprocess.run(command+["--apk",str(apk_path),"--apk-manifest",str(dump)],capture_output=True,text=True)
                    self.assertIn("Legacy workflow detected",p.stdout)
                    if case == "valid":
                        self.assertEqual(p.returncode,0,p.stdout+p.stderr)
                        self.assertIn("APK VERIFIED",p.stdout)
                    else:
                        self.assertNotEqual(p.returncode,0,case)
                        self.assertNotIn("APK VERIFIED",p.stdout)
            p = subprocess.run(command+["--apk-manifest",str(text_dump)],capture_output=True,text=True)
            self.assertNotEqual(p.returncode,0)
            self.assertIn("requires --apk",p.stderr)


if __name__ == "__main__":
    unittest.main(verbosity=2)
