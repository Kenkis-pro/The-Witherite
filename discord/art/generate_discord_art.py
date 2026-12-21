"""Procedurally generates original Discord artwork for The Witherite.

Outputs (relative to the mod repository):
    discord/art/server-icon.png   (1024x1024)
    discord/art/server-banner.png (1920x1080)

No external images, fonts beyond Windows system fonts, or third-party art are
used. Everything is drawn with Pillow and NumPy.
"""
from __future__ import annotations

import math
import random
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = Path(__file__).resolve().parent
FONT_DIR = Path(r"C:\Windows\Fonts")

CYAN = (64, 245, 227)
CYAN_SOFT = (120, 250, 240)
BLUE = (48, 132, 255)
GOLD = (246, 196, 83)
GOLD_LIGHT = (255, 236, 177)
GOLD_DARK = (176, 112, 22)
INK = (8, 16, 26)


def clamp(v, lo, hi):
    return max(lo, min(hi, v))


def lerp(a, b, t):
    return a + (b - a) * t


def lerp_color(a, b, t):
    return tuple(int(round(lerp(a[i], b[i], t))) for i in range(len(a)))


def radial_canvas(w, h, cx, cy, radius, inner, outer, power=1.2):
    yy, xx = np.mgrid[0:h, 0:w].astype(np.float32)
    dx = (xx - cx) / radius
    dy = (yy - cy) / radius
    t = np.clip(np.sqrt(dx * dx + dy * dy), 0.0, 1.0) ** power
    out = np.empty((h, w, 3), dtype=np.float32)
    for i in range(3):
        out[..., i] = inner[i] + (outer[i] - inner[i]) * t
    return Image.fromarray(np.clip(out, 0, 255).astype(np.uint8), "RGB")


def vertical_gradient(w, h, top, bottom):
    yy = np.linspace(0.0, 1.0, h, dtype=np.float32)[:, None]
    out = np.empty((h, w, 3), dtype=np.float32)
    for i in range(3):
        out[..., i] = top[i] + (bottom[i] - top[i]) * yy
    return Image.fromarray(np.clip(out, 0, 255).astype(np.uint8), "RGB")


def add_glow_layer(base, layer, blur, scale_alpha=1.0):
    blurred = layer.filter(ImageFilter.GaussianBlur(blur))
    if scale_alpha != 1.0:
        a = blurred.getchannel("A").point(lambda v: int(v * scale_alpha))
        blurred.putalpha(a)
    return Image.alpha_composite(base, blurred)


def new_layer(size):
    return Image.new("RGBA", size, (0, 0, 0, 0))


def cross(a, b):
    return a[0] * b[1] - a[1] * b[0]


def line_intersection(p1, d1, p2, d2):
    denom = cross(d1, d2)
    if abs(denom) < 1e-6:
        return p2
    t = cross((p2[0] - p1[0], p2[1] - p1[1]), d2) / denom
    return (p1[0] + d1[0] * t, p1[1] + d1[1] * t)


def w_outline(points, half_width, tip_height):
    n = len(points) - 1
    normals = []
    dirs = []
    for i in range(n):
        a, b = points[i], points[i + 1]
        dx, dy = b[0] - a[0], b[1] - a[1]
        length = math.hypot(dx, dy)
        dirs.append((dx / length, dy / length))
        normals.append((-dy / length, dx / length))

    left = []
    right = []
    # Top-left crystal tip
    left.append((points[0][0] + normals[0][0] * half_width, points[0][1] + normals[0][1] * half_width))
    right.append((points[0][0] - normals[0][0] * half_width, points[0][1] - normals[0][1] * half_width))
    for i in range(1, n):
        p = points[i]
        nl, nr = normals[i - 1], normals[i]
        dl, dr = dirs[i - 1], dirs[i]
        l1 = (p[0] + nl[0] * half_width, p[1] + nl[1] * half_width)
        l2 = (p[0] + nr[0] * half_width, p[1] + nr[1] * half_width)
        r1 = (p[0] - nl[0] * half_width, p[1] - nl[1] * half_width)
        r2 = (p[0] - nr[0] * half_width, p[1] - nr[1] * half_width)
        left.append(line_intersection(l1, dl, l2, dr))
        right.append(line_intersection(r1, dl, r2, dr))
    left.append((points[-1][0] + normals[-1][0] * half_width, points[-1][1] + normals[-1][1] * half_width))
    right.append((points[-1][0] - normals[-1][0] * half_width, points[-1][1] - normals[-1][1] * half_width))

    tip0 = (points[0][0], points[0][1] - tip_height)
    tip1 = (points[-1][0], points[-1][1] - tip_height)
    # tip -> left side (down to valleys and up to right top) -> right tip ->
    # right side back down/up -> left top corner -> close to tip.
    outline = [tip0]
    outline.extend(left[1:])
    outline.append(tip1)
    outline.extend(reversed(right[1:-1]))
    outline.append(right[0])
    return outline, normals, dirs


def star_points(cx, cy, outer_v, outer_h, inner):
    pts = []
    for i in range(8):
        ang = -math.pi / 2 + i * math.pi / 4
        if i % 2 == 0:
            rx, ry = outer_h, outer_v
        else:
            rx, ry = inner, inner
        pts.append((cx + math.cos(ang) * rx, cy + math.sin(ang) * ry))
    return pts


def font(size, bold=True, name="bahnschrift.ttf"):
    f = ImageFont.truetype(str(FONT_DIR / name), size)
    if bold:
        try:
            f.set_variation_by_name("Bold")
        except Exception:
            try:
                f.set_variation_by_name("SemiBold")
            except Exception:
                pass
    return f


def draw_tracked(draw, text, fnt, center_x, baseline_y, fill, tracking):
    widths = [draw.textlength(ch, font=fnt) for ch in text]
    total = sum(widths) + tracking * (len(text) - 1)
    x = center_x - total / 2
    for ch, w in zip(text, widths):
        draw.text((x, baseline_y), ch, font=fnt, fill=fill, anchor="ls")
        x += w + tracking
    return total


# ---------------------------------------------------------------------------
# Server icon (1024x1024, rendered at 2x and downsampled)
# ---------------------------------------------------------------------------
def build_icon():
    base_size = 1024
    S = 2
    size = base_size * S

    def p(x, y):
        return (x * S, y * S)

    def w(v):
        return int(round(v * S))

    img = radial_canvas(size, size, 512 * S, 470 * S, 760 * S, (26, 66, 82), (4, 9, 16), power=1.35).convert("RGBA")

    # Fine grid / tech pattern on the background.
    grid = new_layer((size, size))
    gd = ImageDraw.Draw(grid)
    for i in range(0, 1024 + 64, 64):
        gd.line([p(i, 0), p(i, 1024)], fill=(90, 220, 225, 14), width=w(1.5))
        gd.line([p(0, i), p(1024, i)], fill=(90, 220, 225, 14), width=w(1.5))
    for i in range(-1024, 2048, 96):
        gd.line([p(i, 0), p(i - 1024, 1024)], fill=(90, 220, 225, 8), width=w(1))
    img = Image.alpha_composite(img, grid)

    # Deterministic star specks.
    rng = random.Random(1271)
    stars = new_layer((size, size))
    sd = ImageDraw.Draw(stars)
    for _ in range(120):
        x = rng.uniform(40, 984)
        y = rng.uniform(40, 984)
        # Keep the central emblem area calmer.
        if (x - 512) ** 2 + (y - 512) ** 2 < 390 ** 2:
            continue
        r = rng.choice([1.1, 1.4, 1.8, 2.3])
        a = rng.randint(35, 120)
        col = rng.choice([(180, 250, 255), (255, 240, 200), (130, 220, 255)])
        sd.ellipse([p(x - r, y - r), p(x + r, y + r)], fill=col + (a,))
    img = Image.alpha_composite(img, stars)

    # Soft outer teal mist.
    mist = new_layer((size, size))
    md = ImageDraw.Draw(mist)
    md.ellipse([p(180, 180), p(844, 844)], fill=(45, 200, 215, 22))
    img = add_glow_layer(img, mist, w(90))

    # Outer tick ring.
    ticks = new_layer((size, size))
    td = ImageDraw.Draw(ticks)
    for i in range(48):
        ang = i * 2 * math.pi / 48 - math.pi / 2
        major = i % 12 == 0
        mid = i % 4 == 0
        r1 = 388
        r2 = 412 if major else (404 if mid else 399)
        col = (246, 205, 110, 220) if major else (110, 235, 235, 130 if mid else 75)
        width = 4 if major else (2.5 if mid else 1.5)
        td.line(
            [p(512 + math.cos(ang) * r1, 512 + math.sin(ang) * r1),
             p(512 + math.cos(ang) * r2, 512 + math.sin(ang) * r2)],
            fill=col, width=w(width),
        )
    # Thin outer gold-ish ring.
    td.ellipse([p(512 - 384, 512 - 384), p(512 + 384, 512 + 384)], outline=(248, 208, 116, 95), width=w(2))
    img = Image.alpha_composite(img, ticks)

    # Cyan outer glow around the portal ring.
    glow = new_layer((size, size))
    gld = ImageDraw.Draw(glow)
    gld.ellipse([p(512 - 348, 512 - 348), p(512 + 348, 512 + 348)], outline=(40, 225, 235, 170), width=w(42))
    img = add_glow_layer(img, glow, w(46), 0.95)
    glow2 = new_layer((size, size))
    ImageDraw.Draw(glow2).ellipse([p(512 - 350, 512 - 350), p(512 + 350, 512 + 350)], outline=(120, 255, 245, 150), width=w(18))
    img = add_glow_layer(img, glow2, w(16), 0.9)

    # Portal inner disc: dark vortex gradient.
    yy, xx = np.mgrid[0:size, 0:size].astype(np.float32)
    cx, cy = 512 * S, 512 * S
    dx, dy = xx - cx, yy - cy
    rr = np.sqrt(dx * dx + dy * dy) / S
    ang = np.arctan2(dy, dx)
    disc = np.zeros((size, size, 4), dtype=np.float32)
    inner_mask = np.clip((330.0 - rr) * S, 0.0, 1.0)
    radial = np.clip(rr / 330.0, 0.0, 1.0) ** 1.6
    disc[..., 0] = 5 + 15 * radial + 8 * radial * (0.5 + 0.5 * np.cos(ang * 3 + rr / 38))
    disc[..., 1] = 15 + 42 * radial + 15 * radial * (0.5 + 0.5 * np.sin(ang * 2 - rr / 44))
    disc[..., 2] = 26 + 58 * radial
    disc[..., 3] = inner_mask * 255.0
    img = Image.alpha_composite(img, Image.fromarray(np.clip(disc, 0, 255).astype(np.uint8), "RGBA"))

    # Vortex spiral arms inside the portal.
    swirl = new_layer((size, size))
    swd = ImageDraw.Draw(swirl)
    for arm in range(4):
        pts = []
        base_ang = arm * math.pi / 2 + 0.35
        for k in range(80):
            t = k / 79
            th = base_ang + t * 1.85 * math.pi
            rad = 42 + t * 262
            pts.append(p(512 + math.cos(th) * rad, 512 + math.sin(th) * rad))
        col = (70, 240, 235, 120) if arm % 2 == 0 else (100, 150, 255, 100)
        swd.line(pts, fill=col, width=w(6), joint="curve")
    img = add_glow_layer(img, swirl, w(2), 0.85)
    img = Image.alpha_composite(img, swirl.filter(ImageFilter.GaussianBlur(w(0.8))))

    # Inner faint rune rings.
    rings = new_layer((size, size))
    rd = ImageDraw.Draw(rings)
    rd.ellipse([p(512 - 304, 512 - 304), p(512 + 304, 512 + 304)], outline=(110, 245, 240, 40), width=w(1.5))
    rd.ellipse([p(512 - 286, 512 - 286), p(512 + 286, 512 + 286)], outline=(110, 245, 240, 24), width=w(1))
    for i in range(24):
        a = i * 2 * math.pi / 24
        r1, r2 = 286, 300
        rd.line([p(512 + math.cos(a) * r1, 512 + math.sin(a) * r1),
                 p(512 + math.cos(a) * r2, 512 + math.sin(a) * r2)], fill=(246, 205, 110, 85), width=w(2))
    img = Image.alpha_composite(img, rings)

    # Portal ring with angular gradient.
    r_in, r_out = 316.0, 351.0
    feather = 1.4
    ring_alpha = np.clip((rr - r_in) / feather, 0, 1) * np.clip((r_out - rr) / feather, 0, 1)
    t = ((ang + math.pi) / (2 * math.pi)) * 2.0  # 0..2
    palette = [(56, 246, 232), (36, 180, 240), (66, 120, 255), (40, 220, 228), (56, 246, 232)]
    seg_t = (t % 1.0) * (len(palette) - 1)
    idx = np.minimum(seg_t.astype(np.int32), len(palette) - 2)
    frac = (seg_t - idx)[..., None]
    p0 = np.array(palette, dtype=np.float32)[idx]
    p1 = np.array(palette, dtype=np.float32)[idx + 1]
    ring_rgb = p0 + (p1 - p0) * frac
    # brighter highlight toward the outer edge
    edge_glow = np.clip((rr - r_in) / (r_out - r_in), 0, 1) ** 2.2
    ring_rgb = ring_rgb + edge_glow[..., None] * 55
    ring_rgba = np.zeros((size, size, 4), dtype=np.float32)
    ring_rgba[..., :3] = np.clip(ring_rgb, 0, 255)
    ring_rgba[..., 3] = ring_alpha * 255
    img = Image.alpha_composite(img, Image.fromarray(ring_rgba.astype(np.uint8), "RGBA"))

    # Crisp inner/outer highlight lines on the portal ring.
    accents = new_layer((size, size))
    ad = ImageDraw.Draw(accents)
    ad.ellipse([p(512 - 344, 512 - 344), p(512 + 344, 512 + 344)], outline=(190, 255, 250, 150), width=w(2.5))
    ad.ellipse([p(512 - 320, 512 - 320), p(512 + 320, 512 + 320)], outline=(6, 22, 34, 190), width=w(5))
    img = Image.alpha_composite(img, accents)
    img = add_glow_layer(img, accents, w(4), 0.35)

    # --- Crystal W monogram ---
    pts = [(303, 345), (398, 716), (512, 408), (626, 716), (721, 345)]
    half = 50
    outline, normals, dirs = w_outline(pts, half, 62)

    # W drop shadow.
    shadow = new_layer((size, size))
    ImageDraw.Draw(shadow).polygon([p(x, y + 16) for x, y in outline], fill=(0, 5, 12, 200))
    img = add_glow_layer(img, shadow, w(14), 0.85)

    # W glow silhouette.
    wglow = new_layer((size, size))
    ImageDraw.Draw(wglow).polygon([p(x, y) for x, y in outline], fill=(45, 230, 230, 150))
    img = add_glow_layer(img, wglow, w(20), 0.65)

    # W mask.
    mask = Image.new("L", (size, size), 0)
    ImageDraw.Draw(mask).polygon([p(x, y) for x, y in outline], fill=255)

    # Gradient fill for W.
    wgrad = vertical_gradient(size, size, (42, 112, 132), (7, 22, 34)).convert("RGBA")
    wlayer = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    wlayer.paste(wgrad, (0, 0), mask)

    # Facets: light left faces, dark right faces, following each stroke.
    facets = new_layer((size, size))
    fd = ImageDraw.Draw(facets)
    for i in range(len(pts) - 1):
        a, b = pts[i], pts[i + 1]
        n = normals[i]
        ah = (a[0] + n[0] * half, a[1] + n[1] * half)
        bh = (b[0] + n[0] * half, b[1] + n[1] * half)
        al = (a[0] - n[0] * half, a[1] - n[1] * half)
        bl = (b[0] - n[0] * half, b[1] - n[1] * half)
        # light side
        fd.polygon([p(*ah), p(*bh), p(*b), p(*a)], fill=(140, 248, 255, 38))
        # dark side
        fd.polygon([p(*a), p(*b), p(*bl), p(*al)], fill=(0, 8, 20, 110))
        # bevel highlight near outer edge of light side
        fd.polygon([p(*ah), p(*bh), p(lerp(bh[0], b[0], 0.28), lerp(bh[1], b[1], 0.28)),
                    p(lerp(ah[0], a[0], 0.28), lerp(ah[1], a[1], 0.28))], fill=(190, 255, 252, 55))
    # Center ridge glow.
    for i in range(len(pts) - 1):
        fd.line([p(*pts[i]), p(*pts[i + 1])], fill=(120, 252, 244, 110), width=w(4))
    facets.putalpha(Image.composite(facets.getchannel("A"), Image.new("L", (size, size), 0), mask))
    wlayer = Image.alpha_composite(wlayer, facets)

    # Subtle top-to-bottom internal shading.
    shade = new_layer((size, size))
    ImageDraw.Draw(shade).rectangle([p(0, 520), p(1024, 1024)], fill=(0, 6, 16, 55))
    shade.putalpha(Image.composite(shade.getchannel("A"), Image.new("L", (size, size), 0), mask))
    wlayer = Image.alpha_composite(wlayer, shade)
    img = Image.alpha_composite(img, wlayer)

    # Bright bevel edge around W.
    edge = new_layer((size, size))
    ImageDraw.Draw(edge).line([p(x, y) for x, y in outline] + [p(*outline[0])], fill=(150, 255, 248, 200), width=w(4), joint="curve")
    img = add_glow_layer(img, edge, w(5), 0.7)
    img = Image.alpha_composite(img, edge)

    # --- Gold Star of Witherite above the W ---
    scx, scy = 512, 246
    spts = star_points(scx, scy, 66, 50, 15)
    sglow = new_layer((size, size))
    ImageDraw.Draw(sglow).polygon([p(x, y) for x, y in spts], fill=(255, 205, 95, 230))
    img = add_glow_layer(img, sglow, w(24), 0.9)
    img = add_glow_layer(img, sglow, w(8), 0.65)

    star_layer = new_layer((size, size))
    std = ImageDraw.Draw(star_layer)
    std.polygon([p(x, y) for x, y in spts], fill=(250, 200, 86, 255))
    # Highlight facets on the star.
    std.polygon([p(scx, scy - 66), p(scx + 15, scy), p(scx, scy + 66), p(scx - 15, scy)], fill=(255, 243, 200, 255))
    std.polygon([p(scx, scy - 66), p(scx, scy), p(scx - 50, scy)], fill=(255, 226, 146, 210))
    std.polygon([p(scx, scy - 66), p(scx, scy), p(scx + 50, scy)], fill=(255, 248, 220, 200))
    std.line([p(x, y) for x, y in spts] + [p(*spts[0])], fill=(255, 250, 226, 235), width=w(2.5), joint="curve")
    img = Image.alpha_composite(img, star_layer)

    # Two tiny companion sparkles.
    spark = new_layer((size, size))
    spd = ImageDraw.Draw(spark)
    for sx, sy, r in ((414, 208, 13), (614, 190, 9)):
        spd.polygon([p(*q) for q in star_points(sx, sy, r, r * 0.75, r * 0.22)], fill=(255, 232, 165, 230))
    img = add_glow_layer(img, spark, w(6), 0.8)
    img = Image.alpha_composite(img, spark)

    # Vignette for depth.
    yy, xx = np.mgrid[0:size, 0:size].astype(np.float32)
    dist = np.sqrt(((xx - size / 2) / (size / 2)) ** 2 + ((yy - size / 2) / (size / 2)) ** 2)
    vig = np.clip((dist - 0.72) / 0.5, 0, 1) ** 1.7
    arr = np.asarray(img.convert("RGB")).astype(np.float32)
    arr *= (1.0 - 0.55 * vig[..., None])
    img = Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8), "RGB")

    out = img.resize((base_size, base_size), Image.Resampling.LANCZOS)
    out.save(ROOT / "server-icon.png", optimize=True)
    return out


# ---------------------------------------------------------------------------
# Server banner (1920x1080, rendered at 2x and downsampled)
# ---------------------------------------------------------------------------
def build_banner():
    BW, BH = 1920, 1080
    S = 2
    W, H = BW * S, BH * S

    def p(x, y):
        return (x * S, y * S)

    def w(v):
        return int(round(v * S))

    def poly(points, **kw):
        return [p(x, y) for x, y in points]

    # Base vertical night gradient.
    base = vertical_gradient(W, H, (4, 9, 19), (9, 26, 36)).convert("RGBA")

    # ---- Storm sky on the right ----
    # Coloured storm glow behind the silhouette: teal on the left edge, indigo/violet right.
    sky_glow = new_layer((W, H))
    sg = ImageDraw.Draw(sky_glow)
    sg.ellipse([p(1140, 40), p(1940, 690)], fill=(48, 60, 136, 215))
    sg.ellipse([p(1460, 80), p(1980, 640)], fill=(96, 54, 148, 155))
    sg.ellipse([p(900, 240), p(1440, 700)], fill=(26, 88, 122, 115))
    base = add_glow_layer(base, sky_glow, w(85), 1.0)

    storm_cx, storm_cy = 1540, 350
    swirl = new_layer((W, H))
    swd = ImageDraw.Draw(swirl)
    for arm in range(6):
        pts_arm = []
        a0 = arm * (2 * math.pi / 6) + 0.15
        for k in range(64):
            t = k / 63
            th = a0 + t * 1.5 * math.pi
            rad = 60 + t * 440
            pts_arm.append(p(storm_cx + math.cos(th) * rad * 1.12, storm_cy + math.sin(th) * rad * 0.36))
        col = (88, 118, 214, 120) if arm % 2 == 0 else (56, 162, 192, 105)
        swd.line(pts_arm, fill=col, width=w(24), joint="curve")
    swirl = swirl.filter(ImageFilter.GaussianBlur(w(13)))
    base = Image.alpha_composite(base, swirl)

    # Dark cloud mass behind the three storm heads.
    clouds = new_layer((W, H))
    cd = ImageDraw.Draw(clouds)
    storm_blobs = [
        (1540, 326, 430, 164, (5, 10, 23, 248)),
        (1282, 360, 192, 112, (5, 10, 23, 244)),
        (1782, 366, 200, 116, (5, 10, 23, 244)),
        (1530, 238, 290, 112, (5, 10, 23, 244)),
        (1160, 430, 150, 72, (5, 10, 23, 190)),
        (1905, 440, 150, 80, (5, 10, 23, 200)),
    ]
    for x, y, rx, ry, col in storm_blobs:
        cd.ellipse([p(x - rx, y - ry), p(x + rx, y + ry)], fill=col)
    clouds = clouds.filter(ImageFilter.GaussianBlur(w(18)))
    base = Image.alpha_composite(base, clouds)

    # Lightning behind the storm silhouette (lower ends get covered by the ground).
    bolts = new_layer((W, H))
    bd = ImageDraw.Draw(bolts)
    bolt1 = [(1412, 405), (1462, 522), (1430, 532), (1494, 656), (1466, 664), (1528, 792)]
    bolt2 = [(1742, 438), (1714, 536), (1744, 544), (1698, 646), (1722, 654), (1680, 772)]
    bd.line(poly(bolt1), fill=(170, 252, 255, 235), width=w(7), joint="curve")
    bd.line(poly(bolt2), fill=(170, 252, 255, 195), width=w(5), joint="curve")
    bd.line(poly([(1458, 520), (1508, 566), (1488, 572)]), fill=(150, 244, 250, 170), width=w(4), joint="curve")
    base = add_glow_layer(base, bolts, w(28), 1.0)
    base = add_glow_layer(base, bolts, w(8), 0.85)
    base = Image.alpha_composite(base, bolts)

    # Three horned storm heads (the three-headed storm silhouette).
    head_template = [
        (-100, -112), (-48, -68), (-8, -104), (0, -76), (8, -104), (48, -68), (100, -112),
        (74, -30), (96, 20), (66, 54), (40, 62), (20, 112), (0, 134), (-20, 112),
        (-40, 62), (-66, 54), (-96, 20), (-74, -30),
    ]
    heads = [
        (1328, 429, 0.86, "left"),
        (1542, 394, 1.05, "center"),
        (1758, 431, 0.86, "right"),
    ]
    head_layer = new_layer((W, H))
    hd = ImageDraw.Draw(head_layer)
    eye_layer = new_layer((W, H))
    eyed = ImageDraw.Draw(eye_layer)
    rim_layer = new_layer((W, H))
    rimd = ImageDraw.Draw(rim_layer)
    for hx, hy, sc, tag in heads:
        poly_full = [(hx + x * sc, hy + y * sc) for x, y in head_template]
        hd.polygon(poly(poly_full), fill=(5, 10, 21, 255))
        # inner face plane for a subtle two-tone blocky look
        inner_plane = [(-52, -48), (-10, -70), (0, -48), (10, -70), (52, -48),
                       (44, 6), (24, 24), (0, 76), (-24, 24), (-44, 6)]
        hd.polygon(poly([(hx + x * sc, hy + y * sc) for x, y in inner_plane]), fill=(10, 21, 40, 255))
        # rim light on horns/cheeks
        top_path = [(-100, -112), (-48, -68), (-8, -104), (0, -76), (8, -104), (48, -68), (100, -112)]
        rimd.line(poly([(hx + x * sc, hy + y * sc) for x, y in top_path]),
                  fill=(116, 158, 235, 150), width=w(4), joint="curve")
        # glowing angry eyes
        for side in (-1, 1):
            eye = [(-60, -12), (-12, 6), (-16, 21), (-64, 3)] if side == -1 else [(60, -12), (12, 6), (16, 21), (64, 3)]
            eyed.polygon(poly([(hx + x * sc, hy + y * sc) for x, y in eye]), fill=(112, 255, 244, 255))
            core = [(-50, -2), (-22, 8), (-25, 15), (-53, 5)] if side == -1 else [(50, -2), (22, 8), (25, 15), (53, 5)]
            eyed.polygon(poly([(hx + x * sc, hy + y * sc) for x, y in core]), fill=(236, 255, 252, 255))
        # jagged glowing crack / mouth
        mouth = [(-34, 58), (-18, 68), (-4, 58), (10, 70), (26, 58), (38, 68)]
        eyed.line(poly([(hx + x * sc, hy + y * sc) for x, y in mouth]),
                  fill=(84, 232, 236, 150), width=max(2, w(4 * sc)), joint="curve")
    base = Image.alpha_composite(base, head_layer)
    base = Image.alpha_composite(base, rim_layer)
    base = add_glow_layer(base, eye_layer, w(22), 1.0)
    base = add_glow_layer(base, eye_layer, w(6), 0.75)
    base = Image.alpha_composite(base, eye_layer)

    # Distant storm rain streaks.
    rng = random.Random(441)
    rain = new_layer((W, H))
    rd = ImageDraw.Draw(rain)
    for _ in range(120):
        x = rng.uniform(1060, 1930)
        y = rng.uniform(430, 740)
        length = rng.uniform(18, 46)
        rd.line([p(x, y), p(x - length * 0.35, y + length)], fill=(150, 225, 245, rng.randint(20, 55)), width=w(1.5))
    base = Image.alpha_composite(base, rain)

    # ---- Left side: dark laboratory wall in perspective ----
    lab = new_layer((W, H))
    ld = ImageDraw.Draw(lab)
    # Wall quad
    wall = [(0, 0), (860, 400), (860, 760), (0, 840)]
    ld.polygon(poly(wall), fill=(14, 36, 46, 255))
    # Panel grid via bilinear interpolation on the quad.
    def quad_pt(u, v):
        # u: 0 left .. 1 right; v: 0 top .. 1 bottom
        tl, tr, br, bl = wall
        top = (lerp(tl[0], tr[0], u), lerp(tl[1], tr[1], u))
        bot = (lerp(bl[0], br[0], u), lerp(bl[1], br[1], u))
        return (lerp(top[0], bot[0], v), lerp(top[1], bot[1], v))

    # Individual panels with subtle alternating tones.
    rng2 = random.Random(77)
    cols, rows = 6, 4
    for iu in range(cols):
        for iv in range(rows):
            u0, u1 = iu / cols, (iu + 1) / cols
            v0, v1 = iv / rows, (iv + 1) / rows
            quad = [quad_pt(u0, v0), quad_pt(u1, v0), quad_pt(u1, v1), quad_pt(u0, v1)]
            tone = rng2.choice([(19, 48, 60), (16, 41, 52), (21, 52, 64), (15, 38, 49)])
            ld.polygon(poly(quad), fill=tone + (255,))
            ld.line(poly(quad + [quad[0]]), fill=(5, 14, 20, 255), width=w(5), joint="curve")
            # inner bevel highlight on the top & left
            inset = 0.06
            iq = [quad_pt(lerp(u0, u1, inset), lerp(v0, v1, inset)),
                  quad_pt(lerp(u0, u1, 1 - inset), lerp(v0, v1, inset)),
                  quad_pt(lerp(u0, u1, 1 - inset), lerp(v0, v1, 1 - inset)),
                  quad_pt(lerp(u0, u1, inset), lerp(v0, v1, 1 - inset))]
            ld.line(poly(iq + [iq[0]]), fill=(70, 140, 155, 70), width=w(2), joint="curve")
    # Shadow gradient at wall lower part.
    lab_shadow = new_layer((W, H))
    ImageDraw.Draw(lab_shadow).polygon(poly([(0, 560), (860, 560), (860, 760), (0, 840)]), fill=(3, 8, 14, 120))
    lab = Image.alpha_composite(lab, lab_shadow)
    base = Image.alpha_composite(base, lab)

    # Corridor / room depth at the right edge of the wall (dark gap).
    gap = new_layer((W, H))
    ImageDraw.Draw(gap).polygon(poly([(840, 392), (1010, 470), (1010, 760), (840, 768)]), fill=(5, 13, 20, 245))
    base = Image.alpha_composite(base, gap)

    # Portal on the lab wall.
    px, py = 330, 560
    prx, pry = 176, 224
    portal_glow = new_layer((W, H))
    pgd = ImageDraw.Draw(portal_glow)
    pgd.ellipse([p(px - prx, py - pry), p(px + prx, py + pry)], outline=(45, 230, 235, 220), width=w(40))
    base = add_glow_layer(base, portal_glow, w(55), 1.0)
    portal = new_layer((W, H))
    pd = ImageDraw.Draw(portal)
    pd.ellipse([p(px - prx, py - pry), p(px + prx, py + pry)], fill=(3, 13, 22, 255))
    # vortex arcs inside portal (scaled ellipse arcs)
    for k, col in enumerate([(46, 220, 225, 180), (70, 150, 255, 150), (150, 255, 248, 130), (40, 180, 190, 120)]):
        for t in range(3):
            scale = 0.22 + 0.22 * t + 0.03 * k
            pd.arc([p(px - prx * scale, py - pry * scale), p(px + prx * scale, py + pry * scale)],
                   start=20 + k * 70 + t * 30, end=230 + k * 50 + t * 40, fill=col, width=w(6))
    # portal glow center
    pg2 = new_layer((W, H))
    ImageDraw.Draw(pg2).ellipse([p(px - prx * 0.45, py - pry * 0.45), p(px + prx * 0.45, py + pry * 0.45)], fill=(70, 235, 235, 90))
    portal = Image.alpha_composite(portal, pg2.filter(ImageFilter.GaussianBlur(w(28))))
    base = Image.alpha_composite(base, portal)

    # Ring stroke on top.
    ring = new_layer((W, H))
    rgd = ImageDraw.Draw(ring)
    rgd.ellipse([p(px - prx, py - pry), p(px + prx, py + pry)], outline=(60, 240, 232, 255), width=w(22))
    rgd.ellipse([p(px - prx - 11, py - pry - 11), p(px + prx + 11, py + pry + 11)], outline=(170, 255, 250, 190), width=w(4))
    rgd.ellipse([p(px - prx + 13, py - pry + 13), p(px + prx - 13, py + pry - 13)], outline=(10, 40, 56, 230), width=w(6))
    base = add_glow_layer(base, ring, w(16), 0.85)
    base = Image.alpha_composite(base, ring)

    # ---- Floor plane ----
    floor_top = 772
    floor = vertical_gradient(W, H, (9, 25, 35), (4, 10, 17)).convert("RGBA")
    fmask = Image.new("L", (W, H), 0)
    ImageDraw.Draw(fmask).rectangle([p(0, floor_top), p(BW, BH)], fill=255)
    # soft boundary at horizon
    fmask = fmask.filter(ImageFilter.GaussianBlur(w(8)))
    base = Image.composite(floor, base, fmask)

    # Perspective grid on the floor.
    floor_lines = new_layer((W, H))
    fl = ImageDraw.Draw(floor_lines)
    vx, vy = 930, 700
    for i in range(-14, 25):
        x = i * 160
        fl.line([p(vx, vy), p(x, 1080)], fill=(70, 170, 185, 40), width=w(2))
    for k in range(1, 12):
        t = (k / 11) ** 1.75
        y = lerp(floor_top + 8, 1080, t)
        fl.line([p(0, y), p(1920, y)], fill=(70, 170, 185, 38), width=w(2))
    # keep only on floor
    fmask2 = Image.new("L", (W, H), 0)
    ImageDraw.Draw(fmask2).rectangle([p(0, floor_top + 6), p(BW, BH)], fill=255)
    floor_lines.putalpha(Image.composite(floor_lines.getchannel("A"), Image.new("L", (W, H), 0), fmask2))
    base = Image.alpha_composite(base, floor_lines)

    # Horizon fog / glow bridging the two scenes.
    fog = new_layer((W, H))
    fgd = ImageDraw.Draw(fog)
    fgd.ellipse([p(520, 650), p(1400, 860)], fill=(60, 170, 180, 80))
    fgd.ellipse([p(760, 560), p(1120, 800)], fill=(250, 200, 110, 55))
    base = Image.alpha_composite(base, fog.filter(ImageFilter.GaussianBlur(w(60))))

    # ---- Wasteland silhouette (right) ----
    silhouette = new_layer((W, H))
    sid = ImageDraw.Draw(silhouette)
    ground = [(860, 790), (960, 766), (1050, 782), (1140, 758), (1240, 778), (1340, 752),
              (1450, 772), (1560, 750), (1680, 770), (1800, 748), (1920, 764), (1920, 1080), (860, 1080)]
    sid.polygon(poly(ground), fill=(5, 11, 19, 255))
    # ruined blocky pillars and arches
    ruins = [
        [(1180, 770), (1180, 610), (1218, 588), (1256, 612), (1256, 770)],
        [(1276, 770), (1276, 672), (1310, 656), (1344, 674), (1344, 770)],
        [(1650, 768), (1650, 596), (1694, 570), (1738, 598), (1738, 768)],
        [(1758, 770), (1758, 668), (1790, 650), (1822, 670), (1822, 770)],
        [(1848, 766), (1848, 620), (1880, 594), (1912, 618), (1912, 766)],
    ]
    for r in ruins:
        sid.polygon(poly(r), fill=(7, 15, 25, 255))
        # rim light on left edge
        sid.line([p(r[0][0], r[0][1]), p(r[1][0], r[1][1])], fill=(60, 200, 210, 110), width=w(4))
    # Leaning broken portal arch in the wastes.
    arch_left = [(1420, 770), (1445, 560), (1482, 548), (1492, 572), (1468, 596), (1452, 770)]
    arch_right = [(1524, 770), (1530, 610), (1560, 582), (1592, 604), (1586, 770)]
    sid.polygon(poly(arch_left), fill=(8, 17, 28, 255))
    sid.polygon(poly(arch_right), fill=(8, 17, 28, 255))
    base = Image.alpha_composite(base, silhouette)
    # teal ground rim glow on wasteland silhouette
    rim = new_layer((W, H))
    ImageDraw.Draw(rim).line(poly([(880, 788), (960, 766), (1050, 782), (1140, 758), (1240, 778), (1340, 752),
                                   (1450, 772), (1560, 750), (1680, 770), (1800, 748), (1920, 764)]),
                            fill=(70, 225, 225, 130), width=w(5), joint="curve")
    base = add_glow_layer(base, rim, w(8), 0.65)
    base = Image.alpha_composite(base, rim)

    # ---- Gold star rift at the center horizon ----
    rx, ry = 924, 610
    rift_glow = new_layer((W, H))
    rg = ImageDraw.Draw(rift_glow)
    rg.ellipse([p(rx - 86, ry - 188), p(rx + 86, ry + 188)], fill=(60, 235, 232, 150))
    base = add_glow_layer(base, rift_glow, w(55), 1.0)
    rift = new_layer((W, H))
    rt = ImageDraw.Draw(rift)
    rt.ellipse([p(rx - 72, ry - 172), p(rx + 72, ry + 172)], fill=(5, 26, 38, 245))
    rt.ellipse([p(rx - 72, ry - 172), p(rx + 72, ry + 172)], outline=(70, 244, 236, 255), width=w(18))
    rt.ellipse([p(rx - 80, ry - 180), p(rx + 80, ry + 180)], outline=(180, 255, 250, 170), width=w(4))
    # inner beam
    beam = new_layer((W, H))
    bm = ImageDraw.Draw(beam)
    bm.ellipse([p(rx - 34, ry - 120), p(rx + 34, ry + 120)], fill=(120, 255, 245, 170))
    rift = Image.alpha_composite(rift, beam.filter(ImageFilter.GaussianBlur(w(18))))
    base = add_glow_layer(base, rift, w(14), 0.7)
    base = Image.alpha_composite(base, rift)
    # gold four-point star inside rift
    gold_star = new_layer((W, H))
    gs = star_points(rx, ry - 6, 104, 66, 20)
    gd = ImageDraw.Draw(gold_star)
    gd.polygon(poly(gs), fill=(252, 205, 92, 255))
    gd.polygon(poly([(rx, ry - 112), (rx + 16, ry - 6), (rx, ry + 92), (rx - 16, ry - 6)]), fill=(255, 245, 205, 255))
    gd.polygon(poly([(rx, ry - 112), (rx, ry - 6), (rx - 66, ry - 6)]), fill=(255, 230, 150, 220))
    base = add_glow_layer(base, gold_star, w(30), 0.95)
    base = add_glow_layer(base, gold_star, w(9), 0.65)
    base = Image.alpha_composite(base, gold_star)

    # ---- Four gel pads on the lab floor ----
    pads = [
        (210, 930, 178, 44, (255, 150, 42), (255, 203, 112), (255, 238, 198)),
        (456, 878, 142, 35, (64, 150, 255), (150, 210, 255), (220, 242, 255)),
        (654, 845, 114, 28, (255, 106, 88), (255, 174, 144), (255, 228, 216)),
        (804, 822, 90, 22, (158, 112, 255), (210, 184, 255), (240, 230, 255)),
    ]
    for cx, cy, rx, ry, col, hi, light in pads:
        # contact shadow
        shade = new_layer((W, H))
        ImageDraw.Draw(shade).ellipse([p(cx - rx * 1.07, cy - ry * 0.9), p(cx + rx * 1.07, cy + ry * 1.55)], fill=(0, 3, 8, 190))
        base = Image.alpha_composite(base, shade.filter(ImageFilter.GaussianBlur(w(10))))
        # coloured floor glow
        gl = new_layer((W, H))
        ImageDraw.Draw(gl).ellipse([p(cx - rx * 1.06, cy - ry * 1.25), p(cx + rx * 1.06, cy + ry * 1.65)], fill=col + (195,))
        base = add_glow_layer(base, gl, w(36), 0.85)
        # thick side of the gel pad
        pad = new_layer((W, H))
        pdw = ImageDraw.Draw(pad)
        side_col = tuple(int(c * 0.58) for c in col) + (255,)
        pdw.ellipse([p(cx - rx, cy - ry + ry * 0.42), p(cx + rx, cy + ry + ry * 0.42)], fill=side_col)
        # top surface
        pdw.ellipse([p(cx - rx, cy - ry), p(cx + rx, cy + ry)], fill=col + (255,))
        # inner brighter gel body
        pdw.ellipse([p(cx - rx * 0.84, cy - ry * 0.72), p(cx + rx * 0.84, cy + ry * 0.72)], fill=hi + (255,))
        # rim light on the back edge
        pdw.arc([p(cx - rx, cy - ry), p(cx + rx, cy + ry)], start=188, end=352, fill=light + (255,), width=w(4))
        # glossy highlight (separate translucent layer so it blends over the pad)
        gloss = new_layer((W, H))
        gd = ImageDraw.Draw(gloss)
        gd.ellipse([p(cx - rx * 0.58, cy - ry * 0.54), p(cx + rx * 0.04, cy - ry * 0.08)], fill=(255, 255, 255, 88))
        gd.ellipse([p(cx + rx * 0.22, cy - ry * 0.44), p(cx + rx * 0.46, cy - ry * 0.24)], fill=(255, 255, 255, 100))
        pad = Image.alpha_composite(pad, gloss)
        base = Image.alpha_composite(base, pad)

    # ---- Center title text ----
    # soft dark backdrop for readability at the top
    top_shade = new_layer((W, H))
    tsd = ImageDraw.Draw(top_shade)
    tsd.rectangle([p(0, 0), p(BW, 330)], fill=(2, 7, 13, 100))
    top_shade.putalpha(top_shade.getchannel("A").point(lambda v: v))
    base = Image.alpha_composite(base, top_shade.filter(ImageFilter.GaussianBlur(w(40))))

    title = "THE WITHERITE"
    tfont = font(w(148), bold=True)
    t_track = w(9)
    t_baseline = w(196)
    text_shadow = new_layer((W, H))
    draw_tracked(ImageDraw.Draw(text_shadow), title, tfont, w(960), t_baseline + w(9), (0, 4, 10, 235), t_track)
    base = Image.alpha_composite(base, text_shadow.filter(ImageFilter.GaussianBlur(w(14))))
    base = Image.alpha_composite(base, text_shadow)

    text_layer = new_layer((W, H))
    txd = ImageDraw.Draw(text_layer)
    # subtle two-tone title: ivory-gold main
    draw_tracked(txd, title, tfont, w(960), t_baseline, GOLD_LIGHT + (255,), t_track)
    base = Image.alpha_composite(base, text_layer)
    # thin highlight on upper half of letters (overlay gradient masked by text alpha)
    hl_mask = text_layer.getchannel("A")
    y_base = np.arange(H, dtype=np.float32)[:, None] / S
    fade = np.clip(1.0 - (y_base - 70.0) / 135.0, 0.0, 1.0) * 0.55
    alpha = np.asarray(hl_mask).astype(np.float32) * fade
    hl = Image.new("RGBA", (W, H), (255, 252, 235, 0))
    hl.putalpha(Image.fromarray(np.clip(alpha, 0, 255).astype(np.uint8), "L"))
    base = Image.alpha_composite(base, hl)

    # Subtitle with flanking rules and diamonds.
    sub = "STORY MODE   ·   CWSM ADDON"
    sfont = font(w(38), bold=True)
    sub_track = w(11)
    sub_base = w(268)
    sub_layer = new_layer((W, H))
    sub_draw = ImageDraw.Draw(sub_layer)
    sub_width = draw_tracked(sub_draw, sub, sfont, w(960), sub_base, (150, 248, 238, 245), sub_track)
    sub_shadow = sub_layer.filter(ImageFilter.GaussianBlur(w(6)))
    base = Image.alpha_composite(base, sub_shadow)
    base = Image.alpha_composite(base, sub_layer)
    line_y = w(255)
    for side in (-1, 1):
        x0 = 960 + side * (sub_width / S / 2 + 34)
        x1 = 960 + side * (sub_width / S / 2 + 190)
        deco = new_layer((W, H))
        dd = ImageDraw.Draw(deco)
        dd.line([p(min(x0, x1), line_y / S), p(max(x0, x1), line_y / S)], fill=(120, 235, 228, 150), width=w(2.5))
        dx = 960 + side * (sub_width / S / 2 + 210)
        r = 8
        dd.polygon(poly([(dx, line_y / S - r), (dx + r, line_y / S), (dx, line_y / S + r), (dx - r, line_y / S)]),
                   fill=(250, 205, 100, 230))
        base = Image.alpha_composite(base, deco)

    # Small bottom caption hint (kept subtle, inside the lower safe area).
    # (Intentionally omitted: Discord overlays the server UI around banners.)

    # ---- Atmosphere overlays: vignette + fine stars + grain ----
    arr = np.asarray(base.convert("RGB")).astype(np.float32)
    yy, xx = np.mgrid[0:H, 0:W].astype(np.float32)
    dist = np.sqrt(((xx - W / 2) / (W / 2)) ** 2 + ((yy - H / 2) / (H / 2)) ** 2)
    vig = np.clip((dist - 0.62) / 0.7, 0, 1) ** 1.6
    arr *= (1.0 - 0.62 * vig[..., None])
    grain = np.random.default_rng(20261221).normal(0, 2.4, (H, W, 1)).astype(np.float32)
    arr += grain
    final = Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8), "RGB")
    out = final.resize((BW, BH), Image.Resampling.LANCZOS)
    out.save(ROOT / "server-banner.png", optimize=True)
    return out


if __name__ == "__main__":
    ROOT.mkdir(parents=True, exist_ok=True)
    icon = build_icon()
    print("icon", icon.size, (ROOT / "server-icon.png").stat().st_size)
    banner = build_banner()
    print("banner", banner.size, (ROOT / "server-banner.png").stat().st_size)
