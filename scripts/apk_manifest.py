"""Read the packaged AndroidManifest.xml without lossy text conversion.

Android resource XML stores raw strings and typed values in binary chunks.
The XML printed by some SDK tools may contain unescaped text. Decode only
the manifest structure and attributes needed for CI using the standard library.
"""
import struct
import xml.etree.ElementTree as ET

NONE = 0xffffffff
UTF8 = 0x100
XML, STRING_POOL = 0x0003, 0x0001
START, END = 0x0102, 0x0103


def read_manifest(data):
    def check(ok, message):
        if not ok:
            raise ValueError("Invalid APK manifest: " + message)

    def u16(p):
        check(0 <= p <= len(data) - 2, "short uint16")
        return struct.unpack_from("<H", data, p)[0]

    def u32(p):
        check(0 <= p <= len(data) - 4, "short uint32")
        return struct.unpack_from("<I", data, p)[0]

    def header(p, limit):
        check(p + 8 <= limit, "truncated chunk")
        typ, hs, size = u16(p), u16(p + 2), u32(p + 4)
        check(8 <= hs <= size and p + size <= limit, "bad chunk size")
        return typ, hs, size

    def pool(p, hs, size):
        check(hs >= 28, "short string-pool header")
        count, styles, flags, start, style_start = struct.unpack_from("<IIIII", data, p+8)
        check(hs + (count+styles)*4 <= start <= size, "bad string-pool offsets")
        end = p + (style_start or size)
        check(p+start <= end <= p+size, "bad string-pool bounds")
        out = []

        def length(at, wide):
            if wide:
                check(at+2 <= end, "short UTF-16 length")
                value = u16(at)
                if value & 0x8000:
                    check(at+4 <= end, "short long UTF-16 length")
                    return ((value & 0x7fff)<<16) | u16(at+2), at+4
                return value, at+2
            check(at < end, "short UTF-8 length")
            value = data[at]
            if value & 0x80:
                check(at+2 <= end, "short long UTF-8 length")
                return ((value & 0x7f)<<8) | data[at+1], at+2
            return value, at+1

        for i in range(count):
            at = p+start+u32(p+hs+4*i)
            check(at < end, "bad string offset")
            if flags & UTF8:
                _, at = length(at, False)
                n, at = length(at, False)
                check(at+n < end and data[at+n] == 0, "bad UTF-8 string")
                out.append(data[at:at+n].decode("utf-8", errors="surrogatepass"))
            else:
                n, at = length(at, True)
                n *= 2
                check(at+n+2 <= end and data[at+n:at+n+2] == b"\0\0", "bad UTF-16 string")
                out.append(data[at:at+n].decode("utf-16-le", errors="surrogatepass"))
        return out

    typ, hs, size = header(0, len(data))
    check(typ == XML and size == len(data), "not Android binary XML")
    pos, strings, stack, root = hs, None, [], None

    def string(index):
        if index == NONE:
            return None
        check(strings is not None and index < len(strings), "bad string reference")
        return strings[index]

    def key(namespace, name):
        name = string(name)
        check(name is not None, "missing XML name")
        namespace = string(namespace)
        return ("{" + namespace + "}" + name) if namespace else name

    while pos < size:
        typ, h, n = header(pos, size)
        if typ == STRING_POOL:
            check(strings is None, "duplicate string pool")
            strings = pool(pos, h, n)
        elif typ == START:
            ext = pos+h
            check(h >= 16 and ext+20 <= pos+n, "truncated element")
            namespace, name = u32(ext), u32(ext+4)
            attr_start, stride, count = u16(ext+8), u16(ext+10), u16(ext+12)
            check(attr_start >= 20 and stride >= 20 and ext+attr_start+stride*count <= pos+n,
                  "truncated attributes")
            attrs = {}
            for i in range(count):
                at = ext+attr_start+stride*i
                k = key(u32(at), u32(at+4))
                raw, vsize, value_type, value = u32(at+8), u16(at+12), data[at+15], u32(at+16)
                check(vsize >= 8, "invalid typed value")
                if value_type == 0x03:  # TYPE_STRING
                    v = string(value)
                elif value_type in (0x10, 0x11):  # integer
                    v = str(value)
                elif value_type == 0x12:
                    v = "true" if value else "false"
                elif raw != NONE:
                    v = string(raw)
                else:
                    v = "0x%08x" % value
                check(v is not None and k not in attrs, "invalid attribute")
                attrs[k] = v
            el = ET.Element(key(namespace, name), attrs)
            if stack:
                stack[-1].append(el)
            else:
                check(root is None, "multiple roots")
                root = el
            stack.append(el)
        elif typ == END:
            ext = pos+h
            check(h >= 16 and ext+8 <= pos+n and bool(stack), "unbalanced XML")
            check(stack.pop().tag == key(u32(ext), u32(ext+4)), "mismatched closing tag")
        # namespace declarations, resource maps and CDATA need no handling.
        pos += n
    check(root is not None and root.tag == "manifest" and not stack, "missing or unclosed manifest")
    return root
