#!/usr/bin/env python3
"""Generate Fletch Craft's mod menu icon: the fletching table as a bench, with
what it makes fanned out above it.

The fletching table stands three-quarter from above, the way a Minecraft block
icon is drawn, big in the lower frame on a sage green ground that the pale
wood and the dark-rimmed items both stand clear of: its top, its
bow-and-arrows front and its target side are the game's own textures. Rising
out from behind it like a rack of finished work are the things the mod lets
it craft: the mod's flint spear on the left, a crossed pair of arrows in the
middle and a bow on the right. The table plus a bow, arrows and a spear is
the mod in one look: the fletching table turned into a bench for them.

The block is rendered with a depth buffer, every face a vanilla texture at
three icon pixels to a texel, sheared to the view and never smoothed, lit as
the game lights blocks; the items are their sprites at the same three to one,
each with a dark rim so they stay apart at 32px.

Pure stdlib PNG reader and writer (zlib + struct) so it runs without Pillow,
the same script generated art approach as the rest of the suite.
Deterministic: re-running produces identical bytes. Vanilla pixels are read
straight out of the Minecraft jar.

Usage: python3 generate_icon.py [path/to/minecraft.jar]
"""

import glob
import math
import os
import struct
import sys
import zipfile
import zlib

HERE = os.path.dirname(os.path.abspath(__file__))
SIZE = 128
CLEAR = (0, 0, 0, 0)
_JAR = None


def minecraft_version():
    """The version this mod targets, so the art is cut from the same jar the
    mod is built against rather than whatever happens to be cached."""
    path = os.path.join(HERE, "gradle.properties")
    if not os.path.exists(path):
        return None
    for line in open(path):
        key, sep, value = line.partition("=")
        if sep and key.strip() == "minecraft_version":
            return value.strip()
    return None


def find_jar():
    """Loom caches the remapped Minecraft jars after a build; that is where the
    vanilla art comes from. Override with an argument or $MINECRAFT_JAR."""
    global _JAR
    if _JAR:
        return _JAR
    if len(sys.argv) > 1:
        _JAR = sys.argv[1]
        return _JAR
    if os.environ.get("MINECRAFT_JAR"):
        _JAR = os.environ["MINECRAFT_JAR"]
        return _JAR
    cache = os.path.expanduser("~/.gradle/caches/fabric-loom")
    names = ("minecraft-merged.jar", "minecraft-client.jar")
    found = []
    version = minecraft_version()
    if version:
        for name in names:
            found += glob.glob(os.path.join(cache, version, name))
    if not found:
        for name in names:
            found += glob.glob(os.path.join(cache, "*", name))
    if not found:
        sys.exit("no cached Minecraft jar found: build the mod once, "
                 "or pass a jar path as the first argument")
    _JAR = max(found, key=os.path.getmtime)
    return _JAR


def vanilla(name):
    """Read assets/minecraft/textures/<name> out of the vanilla jar."""
    with zipfile.ZipFile(find_jar()) as jar:
        return decode_png(jar.read("assets/minecraft/textures/" + name))


def own(path):
    """Read one of the mod's own textures."""
    with open(os.path.join(HERE, path), "rb") as f:
        return decode_png(f.read())


def decode_png(data):
    """Minimal PNG reader: no interlacing, every colour type and bit depth
    vanilla actually ships. Returns rows of RGBA tuples."""
    pos = 8
    idat = b""
    width = height = depth = ctype = None
    palette = trns = None
    while pos < len(data):
        (length,) = struct.unpack(">I", data[pos:pos + 4])
        tag = data[pos + 4:pos + 8]
        body = data[pos + 8:pos + 8 + length]
        pos += 12 + length
        if tag == b"IHDR":
            width, height, depth, ctype, _, _, interlace = struct.unpack(">IIBBBBB", body)
            assert interlace == 0, "interlaced PNG not supported"
        elif tag == b"PLTE":
            palette = body
        elif tag == b"tRNS":
            trns = body
        elif tag == b"IDAT":
            idat += body
        elif tag == b"IEND":
            break

    channels = {0: 1, 2: 3, 3: 1, 4: 2, 6: 4}[ctype]
    stride = (width * channels * depth + 7) // 8
    step = max(1, (channels * depth) // 8)
    raw = zlib.decompress(idat)
    out = bytearray(stride * height)
    prev = bytearray(stride)
    p = 0
    for y in range(height):
        filt = raw[p]
        p += 1
        line = bytearray(raw[p:p + stride])
        p += stride
        if filt == 1:
            for i in range(step, stride):
                line[i] = (line[i] + line[i - step]) & 0xFF
        elif filt == 2:
            for i in range(stride):
                line[i] = (line[i] + prev[i]) & 0xFF
        elif filt == 3:
            for i in range(stride):
                a = line[i - step] if i >= step else 0
                line[i] = (line[i] + ((a + prev[i]) >> 1)) & 0xFF
        elif filt == 4:
            for i in range(stride):
                a = line[i - step] if i >= step else 0
                b = prev[i]
                c = prev[i - step] if i >= step else 0
                pa, pb, pc = abs(b - c), abs(a - c), abs(a + b - 2 * c)
                pr = a if (pa <= pb and pa <= pc) else (b if pb <= pc else c)
                line[i] = (line[i] + pr) & 0xFF
        out[y * stride:(y + 1) * stride] = line
        prev = line

    pixels = []
    if depth < 8:
        per = 8 // depth
        mask = (1 << depth) - 1
        for y in range(height):
            base = y * stride
            row = []
            for x in range(width):
                i = x * channels
                value = (out[base + i // per] >> (8 - depth * (i % per + 1))) & mask
                if ctype == 3:
                    r, g, b = palette[value * 3:value * 3 + 3]
                    a = trns[value] if trns and value < len(trns) else 255
                    row.append((r, g, b, a))
                else:
                    v = value * 255 // mask
                    row.append((v, v, v, 255))
            pixels.append(row)
        return pixels

    key = None
    if ctype == 2 and trns and depth == 8:
        key = (trns[1], trns[3], trns[5])
    elif ctype == 0 and trns and depth == 8:
        key = trns[1]
    for y in range(height):
        base = y * stride
        row = []
        for x in range(width):
            i = base + x * channels
            if ctype == 6:
                row.append(tuple(out[i:i + 4]))
            elif ctype == 2:
                rgb = (out[i], out[i + 1], out[i + 2])
                # a tRNS chunk on an RGB image names one colour as clear
                clear = key is not None and rgb == key
                row.append(rgb + (0 if clear else 255,))
            elif ctype == 4:
                row.append((out[i], out[i], out[i], out[i + 1]))
            elif ctype == 0:
                row.append((out[i], out[i], out[i], 0 if out[i] == key else 255))
            else:
                r, g, b = palette[out[i] * 3:out[i] * 3 + 3]
                a = trns[out[i]] if trns and out[i] < len(trns) else 255
                row.append((r, g, b, a))
        pixels.append(row)
    return pixels


def write_png(path, pixels):
    """pixels: rows of RGBA tuples."""
    height = len(pixels)
    width = len(pixels[0])
    raw = b"".join(b"\x00" + b"".join(bytes(px) for px in row) for row in pixels)

    def chunk(tag, body):
        c = tag + body
        return struct.pack(">I", len(body)) + c + struct.pack(">I", zlib.crc32(c))

    ihdr = struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)
    png = (b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr)
           + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(png)
    print("wrote %s (%dx%d)" % (path, width, height))


def shade(px, factor):
    return (min(255, int(px[0] * factor)), min(255, int(px[1] * factor)),
            min(255, int(px[2] * factor)), px[3])


def tint(px, colour):
    return (px[0] * colour[0] // 255, px[1] * colour[1] // 255,
            px[2] * colour[2] // 255, px[3])


def crop(tex, u, v, w, h):
    return [row[u:u + w] for row in tex[v:v + h]]


def flip_h(tex):
    return [row[::-1] for row in tex]


def rot90(tex):
    """Clockwise."""
    h, w = len(tex), len(tex[0])
    return [[tex[h - 1 - y][x] for y in range(h)] for x in range(w)]


# ---------------------------------------------------------------- 3D scene

def rot_point(p, axis, angle, origin):
    a = math.radians(angle)
    c, s = math.cos(a), math.sin(a)
    x, y, z = (p[i] - origin[i] for i in range(3))
    if axis == "x":
        y, z = y * c - z * s, y * s + z * c
    elif axis == "y":
        x, z = x * c + z * s, -x * s + z * c
    else:
        x, y = x * c - y * s, x * s + y * c
    return (x + origin[0], y + origin[1], z + origin[2])


class Scene:
    """Inventory-style view: x runs down-right, z down-left, y up; one model
    unit is k screen pixels across and k/2 down, k up, the 2:1 pixel lines
    every Minecraft block icon is drawn in. Faces are textures laid on
    parallelograms and sampled nearest, never smoothed; a depth buffer along
    (1,1,1) sorts what hides what."""

    def __init__(self, k, ox, oy, ground=CLEAR):
        self.k, self.ox, self.oy = k, ox, oy
        self.px = [[ground] * SIZE for _ in range(SIZE)]
        self.depth = [[None] * SIZE for _ in range(SIZE)]

    def project(self, p):
        x, y, z = p
        return (self.ox + self.k * (x - z), self.oy + self.k * ((x + z) / 2 - y),
                x + y + z)

    def put(self, sx, sy, d, colour):
        if 0 <= sx < SIZE and 0 <= sy < SIZE and colour[3] > 0:
            if self.depth[sy][sx] is None or d >= self.depth[sy][sx]:
                self.depth[sy][sx] = d
                self.px[sy][sx] = colour

    def quad(self, p0, p1, p3, tex, light=1.0, two_sided=False):
        """A textured parallelogram: p0 is the texture's top-left, p1 its
        top-right, p3 its bottom-left. tex is rows of pixels."""
        s0, s1, s3 = self.project(p0), self.project(p1), self.project(p3)
        ax, ay = s1[0] - s0[0], s1[1] - s0[1]
        bx, by = s3[0] - s0[0], s3[1] - s0[1]
        det = ax * by - ay * bx
        if abs(det) < 1e-6:
            return
        # faces turned away from the viewer are culled
        n = cross(sub(p3, p0), sub(p1, p0))
        facing = n[0] + n[1] + n[2]
        if facing < 0 and not two_sided:
            return
        xs = [s0[0], s1[0], s3[0], s1[0] + bx]
        ys = [s0[1], s1[1], s3[1], s1[1] + by]
        h, w = len(tex), len(tex[0])
        for sy in range(int(math.floor(min(ys))), int(math.ceil(max(ys))) + 1):
            for sx in range(int(math.floor(min(xs))), int(math.ceil(max(xs))) + 1):
                X, Y = sx + 0.5 - s0[0], sy + 0.5 - s0[1]
                a = (X * by - Y * bx) / det
                b = (ax * Y - ay * X) / det
                if 0 <= a < 1 and 0 <= b < 1:
                    d = s0[2] + a * (s1[2] - s0[2]) + b * (s3[2] - s0[2])
                    c = tex[min(h - 1, int(b * h))][min(w - 1, int(a * w))]
                    self.put(sx, sy, d, shade(c, light))

    def sprite(self, sx, sy, tex, scale=1, d=1e9, light=1.0):
        """A flat sprite pasted at screen position, scaled by a whole number,
        in front of everything (or at depth d)."""
        for v, row in enumerate(tex):
            for u, c in enumerate(row):
                if c[3] == 0:
                    continue
                for j in range(scale):
                    for i in range(scale):
                        self.put(sx + u * scale + i, sy + v * scale + j, d, shade(c, light))

    def element(self, frm, to, faces, rotations=()):
        """A block-model element. faces maps up/down/north/south/east/west to
        a texture (rows of pixels, already cropped to the face's uv and turned
        to read top-left first as the game lays it). rotations is a list of
        (axis, angle, origin) applied in order."""
        x0, y0, z0 = frm
        x1, y1, z1 = to

        def tr(p):
            for axis, angle, origin in rotations:
                p = rot_point(p, axis, angle, origin)
            return p

        corners = {
            # face: (top-left, top-right, bottom-left) as the game maps uv
            "up": ((x0, y1, z0), (x1, y1, z0), (x0, y1, z1)),
            "down": ((x0, y0, z1), (x1, y0, z1), (x0, y0, z0)),
            "north": ((x1, y1, z0), (x0, y1, z0), (x1, y0, z0)),
            "south": ((x0, y1, z1), (x1, y1, z1), (x0, y0, z1)),
            "west": ((x0, y1, z0), (x0, y1, z1), (x0, y0, z0)),
            "east": ((x1, y1, z1), (x1, y1, z0), (x1, y0, z1)),
        }
        for name, tex in faces.items():
            p0, p1, p3 = (tr(p) for p in corners[name])
            n = cross(sub(p3, p0), sub(p1, p0))
            ln = math.sqrt(sum(c * c for c in n)) or 1
            n = [c / ln for c in n]
            # the game's block light: full from above, 0.8 north/south,
            # 0.6 east/west, blended for tilted faces
            light = abs(n[1]) * (1.0 if n[1] > 0 else 0.5) + abs(n[2]) * 0.8 + abs(n[0]) * 0.6
            self.quad(p0, p1, p3, tex, light)

    def rimmed(self, rim, mask=None):
        """A one pixel rim round everything drawn, against the ground."""
        out = [row[:] for row in self.px]
        for y in range(SIZE):
            for x in range(SIZE):
                if self.depth[y][x] is not None:
                    continue
                if any(0 <= y + dy < SIZE and 0 <= x + dx < SIZE
                       and self.depth[y + dy][x + dx] is not None
                       for dy, dx in ((-1, 0), (1, 0), (0, -1), (0, 1))):
                    out[y][x] = rim
        return out


def sub(a, b):
    return (a[0] - b[0], a[1] - b[1], a[2] - b[2])


def cross(a, b):
    return (a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0])


def uv(tex, u0, v0, u1, v1, rotation=0):
    """Cut a face from a texture the way a model's uv does: u1 < u0 flips."""
    fu, fv = u1 < u0, v1 < v0
    out = crop(tex, int(min(u0, u1)), int(min(v0, v1)), int(abs(u1 - u0)), int(abs(v1 - v0)))
    if fu:
        out = flip_h(out)
    if fv:
        out = out[::-1]
    for _ in range(rotation // 90):
        out = rot90(out)
    return out


# ---------------------------------------------------------------- the icon

OUT = os.path.join(HERE, "src/main/resources/assets/fletch_craft/icon.png")
SPEAR = "src/main/resources/assets/fletch_craft/textures/item/flint_spear.png"
GROUND = (0x76, 0x96, 0x6C, 0xFF)
RIM = (0x0E, 0x12, 0x10, 0xFF)


def rimmed_sprite(sc, x, y, tex, d):
    dark = [[RIM if c[3] else c for c in row] for row in tex]
    for dx, dy in ((-1, 0), (1, 0), (0, -1), (0, 1)):
        sc.sprite(x + dx, y + dy, dark, 3, d=d - 1)
    sc.sprite(x, y, tex, 3, d=d)


def build_icon():
    sc = Scene(3, 64, 94, GROUND)
    # behind the table, so its top hides their lower ends
    spear = own(SPEAR)
    arrow = vanilla("item/arrow.png")
    rimmed_sprite(sc, 6, 15, flip_h(spear), -50)
    rimmed_sprite(sc, 74, 15, flip_h(vanilla("item/bow.png")), -50)
    rimmed_sprite(sc, 40, 3, arrow, -49)
    rimmed_sprite(sc, 40, 3, flip_h(arrow), -49.5)
    sc.element((0, 0, 0), (16, 16, 16), {
        "up": vanilla("block/fletching_table_top.png"),
        "south": vanilla("block/fletching_table_front.png"),
        "east": vanilla("block/fletching_table_side.png")})
    return sc.rimmed(RIM)


if __name__ == "__main__":
    write_png(OUT, build_icon())
