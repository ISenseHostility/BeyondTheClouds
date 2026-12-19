"""Reads and writes Minecraft structure files (gzipped NBT) without changing anything it was not asked to.

Every value is a Tag(type, value). Compounds keep their key order and lists their element type, so a
structure that is read and written back unchanged gives the same bytes.
"""
import gzip
import io
import struct

END, BYTE, SHORT, INT, LONG, FLOAT, DOUBLE, BYTE_ARRAY, STRING, LIST, COMPOUND, INT_ARRAY, LONG_ARRAY = range(13)


class Tag:
    __slots__ = ("type", "value", "elem")  # elem: element type, for lists only

    def __init__(self, type_, value, elem=None):
        self.type, self.value, self.elem = type_, value, elem

    def __getitem__(self, key):
        return self.value[key]

    def get(self, key, default=None):
        return self.value.get(key, default) if self.type == COMPOUND else default

    def __repr__(self):
        return f"Tag({self.type}, {self.value!r})"


def string(s):
    return Tag(STRING, s)


def compound(**items):
    return Tag(COMPOUND, dict(items))


def _read_payload(f, t):
    if t == BYTE: return Tag(t, struct.unpack(">b", f.read(1))[0])
    if t == SHORT: return Tag(t, struct.unpack(">h", f.read(2))[0])
    if t == INT: return Tag(t, struct.unpack(">i", f.read(4))[0])
    if t == LONG: return Tag(t, struct.unpack(">q", f.read(8))[0])
    if t == FLOAT: return Tag(t, f.read(4))  # kept raw so the bits round-trip exactly
    if t == DOUBLE: return Tag(t, f.read(8))
    if t == BYTE_ARRAY:
        n = struct.unpack(">i", f.read(4))[0]
        return Tag(t, f.read(n))
    if t == STRING:
        n = struct.unpack(">H", f.read(2))[0]
        return Tag(t, f.read(n).decode("utf-8"))
    if t == LIST:
        et = f.read(1)[0]
        n = struct.unpack(">i", f.read(4))[0]
        return Tag(t, [_read_payload(f, et) for _ in range(n)], et)
    if t == COMPOUND:
        d = {}
        while True:
            tt = f.read(1)[0]
            if tt == END:
                return Tag(t, d)
            n = struct.unpack(">H", f.read(2))[0]
            key = f.read(n).decode("utf-8")  # read before the payload: d[k] = v evaluates v first
            d[key] = _read_payload(f, tt)
    if t == INT_ARRAY:
        n = struct.unpack(">i", f.read(4))[0]
        return Tag(t, list(struct.unpack(f">{n}i", f.read(4 * n))))
    if t == LONG_ARRAY:
        n = struct.unpack(">i", f.read(4))[0]
        return Tag(t, list(struct.unpack(f">{n}q", f.read(8 * n))))
    raise ValueError(f"unknown tag type {t}")


def _write_payload(out, tag):
    t, v = tag.type, tag.value
    if t == BYTE: out.write(struct.pack(">b", v))
    elif t == SHORT: out.write(struct.pack(">h", v))
    elif t == INT: out.write(struct.pack(">i", v))
    elif t == LONG: out.write(struct.pack(">q", v))
    elif t in (FLOAT, DOUBLE): out.write(v)
    elif t == BYTE_ARRAY: out.write(struct.pack(">i", len(v))); out.write(v)
    elif t == STRING:
        b = v.encode("utf-8"); out.write(struct.pack(">H", len(b))); out.write(b)
    elif t == LIST:
        elem = tag.elem if v == [] else v[0].type
        if any(x.type != elem for x in v):
            raise ValueError("mixed list")
        out.write(bytes([elem])); out.write(struct.pack(">i", len(v)))
        for x in v:
            _write_payload(out, x)
    elif t == COMPOUND:
        for k, x in v.items():
            out.write(bytes([x.type]))
            b = k.encode("utf-8"); out.write(struct.pack(">H", len(b))); out.write(b)
            _write_payload(out, x)
        out.write(bytes([END]))
    elif t == INT_ARRAY: out.write(struct.pack(">i", len(v))); out.write(struct.pack(f">{len(v)}i", *v))
    elif t == LONG_ARRAY: out.write(struct.pack(">i", len(v))); out.write(struct.pack(f">{len(v)}q", *v))
    else: raise ValueError(t)


def loads(raw):
    f = io.BytesIO(raw)
    t = f.read(1)[0]
    n = struct.unpack(">H", f.read(2))[0]
    name = f.read(n).decode("utf-8")
    root = _read_payload(f, t)
    if f.read(1):
        raise ValueError("trailing data")
    return name, root


def dumps(name, root):
    out = io.BytesIO()
    out.write(bytes([root.type]))
    b = name.encode("utf-8"); out.write(struct.pack(">H", len(b))); out.write(b)
    _write_payload(out, root)
    return out.getvalue()


def read_file(path):
    with gzip.open(path, "rb") as f:
        return loads(f.read())


def write_file(path, name, root):
    data = dumps(name, root)
    # mtime=0 keeps the gzip header stable, so rewriting an unchanged structure gives an identical file.
    with open(path, "wb") as raw, gzip.GzipFile(fileobj=raw, mode="wb", mtime=0, filename="") as f:
        f.write(data)


# ---------------------------------------------------------------- structure helpers

class Structure:
    """A structure template as a map of position -> (block state, block entity nbt or None)."""

    def __init__(self, path):
        self.path = path
        self.name, self.root = read_file(path)
        if "palettes" in self.root.value:
            raise ValueError("multi-palette structures are not supported")
        self.palette = self.root["palette"].value
        self.size = tuple(x.value for x in self.root["size"].value)

    @staticmethod
    def state_key(state_tag):
        props = state_tag.get("Properties")
        p = tuple(sorted((k, v.value) for k, v in props.value.items())) if props else ()
        return state_tag["Name"].value, p

    def blocks(self):
        """Yields (pos, name, props dict, block tag) for every block entry."""
        for b in self.root["blocks"].value:
            pos = tuple(x.value for x in b["pos"].value)
            name, props = self.state_key(self.palette[b["state"].value])
            yield pos, name, dict(props), b

    def set_state(self, block_tag, name, props):
        """Points a block entry at the palette entry for (name, props), adding one if needed."""
        want = (name, tuple(sorted(props.items())))
        for i, st in enumerate(self.palette):
            if self.state_key(st) == want:
                block_tag["state"].value = i
                return
        st = {"Name": string(name)}
        if props:
            # Keep the property order of an existing state of the same block, so new entries look like old ones.
            order = next((list(s["Properties"].value) for s in self.palette
                          if s["Name"].value == name and s.get("Properties")), sorted(props))
            order += [k for k in sorted(props) if k not in order]
            st["Properties"] = Tag(COMPOUND, {k: string(props[k]) for k in order if k in props})
        self.palette.append(Tag(COMPOUND, st))
        block_tag["state"].value = len(self.palette) - 1

    def add_block(self, pos, name, props):
        """Adds a block entry at pos, which must hold no entry yet (structure void)."""
        if any(p == pos for p, *_ in self.blocks()):
            raise ValueError(f"{pos} already has a block")
        b = Tag(COMPOUND, {"pos": Tag(LIST, [Tag(INT, c) for c in pos], INT), "state": Tag(INT, 0)})
        self.set_state(b, name, props)
        self.root["blocks"].value.append(b)
        return b

    def drop_unused_palette_entries(self):
        used = sorted({b["state"].value for b in self.root["blocks"].value})
        remap = {old: new for new, old in enumerate(used)}
        self.root.value["palette"] = Tag(LIST, [self.palette[i] for i in used], COMPOUND)
        self.palette = self.root["palette"].value
        for b in self.root["blocks"].value:
            b["state"].value = remap[b["state"].value]

    def save(self):
        self.drop_unused_palette_entries()
        write_file(self.path, self.name, self.root)
