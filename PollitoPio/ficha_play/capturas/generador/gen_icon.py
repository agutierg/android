"""Icono de Pollito Pio Offline: pollito + "PÍO" recortados del wallpaper sobre degradado rojo."""
import sys, math
from PIL import Image, ImageDraw, ImageFilter
KEYED, OUT = sys.argv[1], sys.argv[2]
arte = Image.open(KEYED)

def fondo(n):
    im = Image.new('RGB', (n, n)); px = im.load()
    cx, cy = n * 0.42, n * 0.30
    c0, c1 = (238, 52, 46), (128, 12, 12)
    rmax = math.hypot(n, n) * 0.72
    for y in range(n):
        for x in range(n):
            t = min(1, math.hypot(x - cx, y - cy) / rmax) ** 1.15
            px[x, y] = tuple(int(c0[i] + (c1[i] - c0[i]) * t) for i in range(3))
    return im.convert('RGBA')

def pegar(base, caja, ancho, pos, rot=0, fundir_izq=0):
    p = arte.crop(caja)
    if fundir_izq:
        # el borde izquierdo de la cáscara viene cortado en el original: se difumina
        a = p.getchannel('A'); px = a.load()
        for x in range(fundir_izq):
            f = x / fundir_izq
            for y in range(p.height):
                px[x, y] = int(px[x, y] * f)
        p.putalpha(a)
    k = ancho / p.width
    p = p.resize((int(p.width * k), int(p.height * k)), Image.LANCZOS)
    if rot:
        p = p.rotate(rot, resample=Image.BICUBIC, expand=True)
    p = p.filter(ImageFilter.UnsharpMask(radius=2, percent=60, threshold=2))
    # sombra suave para que "salte" del fondo
    sombra = Image.new('RGBA', p.size, (60, 0, 0, 0))
    sombra.putalpha(p.getchannel('A').point(lambda a: int(a * 0.55)))
    sombra = sombra.filter(ImageFilter.GaussianBlur(ancho * 0.025))
    off = int(ancho * 0.025)
    base.alpha_composite(sombra, (pos[0] + off, pos[1] + off * 2))
    base.alpha_composite(p, pos)

def componer(n, escala):
    base = fondo(n)
    s = n / 1024 * escala
    o = int((1 - escala) * n / 2)
    P = lambda x, y: (o + int(x * s), o + int(y * s))
    pegar(base, (300, 215, 875, 805), int(450 * s), P(470, 120))     # PÍO
    pegar(base, (0, 640, 335, 1020), int(560 * s), P(110, 360), fundir_izq=70)  # pollito
    return base.convert('RGB')

# Capa frontal del icono adaptativo (108dp; zona segura de 66dp en el centro)
componer(1024, 0.64).save(OUT + '/frente_1024.png')
# Icono cuadrado (Play y versiones antiguas de Android)
componer(1024, 0.86).save(OUT + '/cuadrado_1024.png')

# Capa monocromo (iconos temáticos de Android 13+): silueta blanca de las mismas piezas
def monocromo(n, escala):
    global arte
    original = arte
    blanco = Image.new('RGBA', arte.size, (255, 255, 255, 0))
    blanco.putalpha(arte.getchannel('A'))
    arte = blanco
    base = Image.new('RGBA', (n, n), (0, 0, 0, 0))
    s = n / 1024 * escala
    o = int((1 - escala) * n / 2)
    P = lambda x, y: (o + int(x * s), o + int(y * s))
    for caja, ancho, pos, fi in [((300, 215, 875, 805), 450, (470, 120), 0), ((0, 640, 335, 1020), 560, (110, 360), 70)]:
        p = arte.crop(caja)
        if fi:
            a = p.getchannel('A'); px = a.load()
            for x in range(fi):
                for y in range(p.height):
                    px[x, y] = int(px[x, y] * x / fi)
            p.putalpha(a)
        k = int(ancho * s) / p.width
        p = p.resize((int(p.width * k), int(p.height * k)), Image.LANCZOS)
        base.alpha_composite(p, P(*pos))
    arte = original
    return base

monocromo(1024, 0.64).save(OUT + '/mono_1024.png')
