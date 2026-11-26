"""Genera las capturas de marketing de Pollito Pio Offline (1080x1920) en ES y EN."""
import os, subprocess, sys

BASE = os.path.dirname(os.path.abspath(__file__))
OUT = sys.argv[1]
CHROME = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"

T = {
 "es": dict(
  h1="¡El Pollito Pío<br><y>SIN INTERNET!</y>", s1="El vídeo viral, siempre contigo", st1="100%<br>OFFLINE",
  b=["VER VÍDEO", "COMPARTIR", "FONDO DE PANTALLA", "PONER DE TONO", "PRUEBA KINDIWISE"],
  h2="Míralo <y>en bucle</y><br>sin gastar datos", s2="Se reproduce al instante, sin conexión", st2="0 MB<br>de datos",
  h3="Pío, Miao, Glú glú…<br><y>¡y muchos más!</y>", s3="El vídeo completo con todos los animales",
  h4="Ponlo de <y>tono</y><br>en un toque", s4="Que te llamen… ¡y suene el pío pío!",
  call="Llamada entrante", caller="Mamá", chips4=["📞 Llamada", "🔔 Notificación", "⏰ Alarma"],
  h5="El fondo de pantalla<br><y>más pío</y>", s5="Inicio, bloqueo o las dos", date="jueves, 8 de octubre",
  h6="Compártelo y que<br><y>suene en el grupo</y>", s6="Pío, pío, pío… ¡nadie se resiste!",
  group="Los de siempre 🐥", m1="¿Os acordáis del pollito pío? 😂", m2="Pío, pío, pío… 🐥 Mira el Pollito Pío sin internet y ponlo de tono y de fondo:",
  m3="JAJAJA ya lo tengo de tono 🐥🐥", m4="Pío pío pío pío 🎶🎶", now="ahora", loop="∞ en bucle",
 ),
 "en": dict(
  h1="Pollito Pío<br><y>NO INTERNET!</y>", s1="The viral video, always with you", st1="100%<br>OFFLINE",
  b=["PLAY VIDEO", "SHARE", "WALLPAPER", "SET AS TONE", "TRY KINDIWISE"],
  h2="Watch it <y>on loop</y><br>with zero data", s2="Plays instantly, no connection needed", st2="0 MB<br>data",
  h3="Pío, Miao, Glú glú…<br><y>and many more!</y>", s3="The full video with every farm animal",
  h4="Make it your <y>tone</y><br>in one tap", s4="Get a call… and hear pío pío!",
  call="Incoming call", caller="Mom", chips4=["📞 Ringtone", "🔔 Notification", "⏰ Alarm"],
  h5="The cutest<br><y>wallpaper ever</y>", s5="Home, lock screen or both", date="Thursday, October 8",
  h6="Share it and make<br><y>the group chat sing</y>", s6="Pío, pío, pío… nobody can resist!",
  group="The crew 🐥", m1="Remember the pollito pío song? 😂", m2="Pío, pío, pío… 🐥 Watch Pollito Pío offline, set it as your ringtone and wallpaper:",
  m3="LOL it's my ringtone now 🐥🐥", m4="Pío pío pío pío 🎶🎶", now="now", loop="∞ loop",
 ),
}

CSS = """
@import url('https://fonts.googleapis.com/css2?family=Lilita+One&family=Nunito:wght@600;800;900&display=block');
*{box-sizing:border-box;margin:0;padding:0}
html,body{width:1080px;height:1920px;overflow:hidden}
body{font-family:'Nunito',sans-serif;color:#fff;position:relative;
 background:radial-gradient(circle at 50% 18%,#ff5a4e 0%,#e02a26 32%,#9e1010 70%,#5c0707 100%)}
body.dark{background:radial-gradient(circle at 50% 15%,#3a1010 0%,#1c0606 60%,#0c0202 100%)}
.rays{position:absolute;inset:-400px;background:repeating-conic-gradient(from 0deg at 50% 38%,rgba(255,255,255,.06) 0 8deg,transparent 8deg 18deg);}
.dots{position:absolute;inset:0;background-image:radial-gradient(rgba(255,200,40,.5) 3px,transparent 4px);background-size:70px 70px;opacity:.25;
 -webkit-mask-image:linear-gradient(#000,transparent 45%)}
.head{position:absolute;top:100px;left:0;right:0;text-align:center;z-index:5;padding:0 50px}
h1{font-family:'Lilita One';font-weight:400;font-size:104px;line-height:1.02;letter-spacing:1px;
 text-shadow:0 8px 0 rgba(90,0,0,.55),0 18px 40px rgba(0,0,0,.35)}
y{color:#FFD23F}
.sub{margin-top:28px;font-size:44px;font-weight:800;opacity:.95;text-shadow:0 3px 10px rgba(0,0,0,.3)}
.phone{position:absolute;left:50%;top:560px;width:780px;height:1560px;margin-left:-390px;border-radius:96px;
 background:#0b0b0b;padding:22px;box-shadow:0 40px 90px rgba(0,0,0,.55),0 0 0 4px #2a2a2a,inset 0 0 0 2px #444;z-index:3}
.phone.tilt{transform:rotate(-4deg)}
.scr{position:relative;width:100%;height:100%;border-radius:76px;overflow:hidden;background:#121212}
.notch{position:absolute;top:22px;left:50%;width:30px;height:30px;margin-left:-15px;border-radius:50%;background:#000;z-index:9}
.sb{position:absolute;top:0;left:0;right:0;height:76px;display:flex;justify-content:space-between;align-items:center;
 padding:0 60px;font-weight:800;font-size:28px;z-index:8}
.sb i{font-style:normal;letter-spacing:4px;font-size:24px}
.sticker{position:absolute;z-index:6;width:250px;height:250px;border-radius:50%;background:#FFD23F;color:#B71C1C;
 font-family:'Lilita One';font-size:52px;line-height:1;display:flex;align-items:center;justify-content:center;text-align:center;
 box-shadow:0 14px 30px rgba(0,0,0,.4),inset 0 0 0 10px rgba(255,255,255,.55);transform:rotate(12deg)}
.btn{width:460px;height:98px;margin:0 auto 22px;border-radius:49px;background:linear-gradient(#E53935,#B71C1C);
 display:flex;align-items:center;justify-content:center;gap:16px;font-weight:900;font-size:29px;letter-spacing:1.4px;
 box-shadow:0 6px 14px rgba(0,0,0,.35)}
.btn.pulse{transform:scale(1.06);box-shadow:0 0 0 10px rgba(255,210,63,.35),0 6px 14px rgba(0,0,0,.35)}
.chip{display:inline-block;background:#fff;color:#B71C1C;font-weight:900;font-size:38px;border-radius:44px;padding:18px 34px;
 box-shadow:0 10px 24px rgba(0,0,0,.35)}
"""

ICONS = ["▶", "⤴", "🖼", "🔊", "＋"]


def page(body, cls=""):
    return f"<!doctype html><html><head><meta charset='utf-8'><style>{CSS}</style></head><body class='{cls}'><div class='rays'></div><div class='dots'></div>{body}</body></html>"


def head(h, s):
    return f"<div class='head'><h1>{h}</h1><div class='sub'>{s}</div></div>"


def phone(inner, extra="", dark_sb=False):
    col = "#111" if dark_sb else "#fff"
    sb = f"<div class='sb' style='color:{col}'><span>12:30</span><i>▂▄▆ ◉ ▮</i></div>"
    return f"<div class='phone {extra}'><div class='scr'><div class='notch'></div>{sb}{inner}</div></div>"


def s1(t):
    btns = "".join(f"<div class='btn {'pulse' if i == 0 else ''}'>{b} <span style='font-size:30px'>{ICONS[i]}</span></div>" for i, b in enumerate(t['b']))
    inner = f"""<div style="position:absolute;inset:0;background:url(assets/pollito.jpg) center top/cover"></div>
    <div style="position:absolute;left:0;right:0;bottom:250px">{btns}</div>"""
    return page(head(t['h1'], t['s1']) + phone(inner) + f"<div class='sticker' style='right:40px;top:520px'>{t['st1']}</div>")


def s2(t):
    ctrl = lambda sz, ch, bg: f"<div style='width:{sz}px;height:{sz}px;border-radius:50%;background:{bg};display:flex;align-items:center;justify-content:center;font-size:{sz*0.42:.0f}px;color:#fff'>{ch}</div>"
    inner = f"""<div style="position:absolute;top:300px;left:0;right:0;height:394px;background:url(assets/pio.jpg) center/cover"></div>
    <div style="position:absolute;top:770px;left:0;right:0;display:flex;justify-content:center;align-items:center;gap:40px">
      {ctrl(130,'❚❚','linear-gradient(#E53935,#B71C1C)')}{ctrl(100,'↻','rgba(255,255,255,.2)')}{ctrl(100,'✕','rgba(255,255,255,.2)')}</div>
    <div style="position:absolute;top:960px;left:90px;right:90px;height:10px;border-radius:5px;background:rgba(255,255,255,.2)">
      <div style="width:38%;height:100%;border-radius:5px;background:#FFD23F"></div></div>
    <div style="position:absolute;top:1000px;left:0;right:0;text-align:center;font-size:30px;font-weight:800;opacity:.7">{t['loop']}</div>"""
    return page(head(t['h2'], t['s2']) + phone(inner) + f"<div class='sticker' style='left:40px;top:560px;transform:rotate(-12deg)'>{t['st2']}</div>")


def s3(t):
    cards = [("pio", -7, 60, 560), ("miao", 6, 560, 600), ("gallina", 5, 40, 900), ("pavo", -5, 545, 940),
             ("toro", -6, 70, 1240), ("vaca", 7, 560, 1280), ("tractor", 4, 60, 1580), ("perro", -6, 555, 1610)]
    html = "".join(f"<div style='position:absolute;left:{x}px;top:{y}px;width:470px;padding:16px 16px 16px;background:#fff;border-radius:26px;"
                   f"transform:rotate({r}deg);box-shadow:0 18px 40px rgba(0,0,0,.45)'><div style='height:258px;border-radius:14px;"
                   f"background:url(assets/{n}.jpg) center/cover'></div></div>" for n, r, x, y in cards)
    return page(head(t['h3'], t['s3']) + html)


def s4(t):
    chips = "".join(f"<div class='chip' style='margin:0 8px'>{c}</div>" for c in t['chips4'])
    inner = f"""<div style="position:absolute;inset:0;background:linear-gradient(#3b0a0a,#120404 70%)"></div>
    <div style="position:absolute;top:150px;left:0;right:0;text-align:center">
      <div style="font-size:34px;opacity:.75;font-weight:800">{t['call']}</div>
      <div style="font-size:92px;font-weight:900;margin-top:14px">{t['caller']}</div>
      <div style="width:330px;height:330px;margin:50px auto 0;border-radius:50%;background:url(assets/chick.jpg) center/cover;
        box-shadow:0 0 0 18px rgba(255,210,63,.25),0 0 0 44px rgba(255,210,63,.12)"></div>
      <div style="margin-top:60px;display:inline-block;background:rgba(255,255,255,.12);border-radius:40px;padding:16px 36px;font-size:36px;font-weight:900">
        ♪ Pollito Pío ♪</div></div>
    <div style="position:absolute;bottom:330px;left:0;right:0;display:flex;justify-content:space-around">
      <div style="width:150px;height:150px;border-radius:50%;background:#e53935;display:flex;align-items:center;justify-content:center;font-size:66px;transform:rotate(135deg)">✆</div>
      <div style="width:150px;height:150px;border-radius:50%;background:#2fbf56;display:flex;align-items:center;justify-content:center;font-size:66px">✆</div></div>"""
    return page(head(t['h4'], t['s4']) + phone(inner, "tilt") +
                f"<div style='position:absolute;z-index:7;left:0;right:0;bottom:70px;text-align:center'>{chips}</div>")


def s5(t):
    inner = f"""<div style="position:absolute;inset:0;background:url(assets/wall.jpg) center/cover"></div>
    <div style="position:absolute;top:150px;left:0;right:0;text-align:center;text-shadow:0 4px 18px rgba(0,0,0,.4)">
      <div style="font-size:200px;font-weight:600;line-height:1;letter-spacing:-4px">12:30</div>
      <div style="font-size:38px;font-weight:800;margin-top:12px">{t['date']}</div></div>
    <div style="position:absolute;bottom:60px;left:0;right:0;text-align:center;font-size:60px;opacity:.85">🔒</div>"""
    return page(head(t['h5'], t['s5']) + phone(inner))


def s6(t):
    bub = lambda txt, me, extra="": (f"<div style='display:flex;justify-content:{'flex-end' if me else 'flex-start'};margin:18px 30px'>"
                                     f"<div style='max-width:540px;background:{'#FFE9A8' if me else '#fff'};color:#222;border-radius:30px;"
                                     f"{'border-bottom-right-radius:8px' if me else 'border-bottom-left-radius:8px'};padding:22px 28px;font-size:31px;font-weight:700;line-height:1.3'>{extra}{txt}"
                                     f"<div style='text-align:right;font-size:22px;opacity:.5;margin-top:6px'>{t['now']} {'✓✓' if me else ''}</div></div></div>")
    card = ("<div style='background:#fff7dc;border-radius:20px;overflow:hidden;margin-bottom:16px;display:flex;align-items:center;gap:20px;padding:16px'>"
            "<img src='assets/icono_512.png' style='width:110px;height:110px;border-radius:24px'>"
            "<div><div style='font-weight:900;font-size:32px'>Pollito Pio Offline</div><div style='font-size:24px;opacity:.6'>play.google.com</div></div></div>")
    inner = f"""<div style="position:absolute;inset:0;background:#efe6dc"></div>
    <div style="position:absolute;top:0;left:0;right:0;height:230px;background:#B71C1C;display:flex;align-items:flex-end;padding:0 40px 34px;gap:24px">
      <div style="width:96px;height:96px;border-radius:50%;background:url(assets/chick.jpg) center/cover"></div>
      <div style="font-size:40px;font-weight:900">{t['group']}</div></div>
    <div style="position:absolute;top:270px;left:0;right:0">{bub(t['m1'], False)}{bub(t['m2'], True, card)}{bub(t['m3'], False)}{bub(t['m4'], True)}</div>"""
    return page(head(t['h6'], t['s6']) + phone(inner))


SLIDES = [s1, s2, s3, s4, s5, s6]

for lang, t in T.items():
    os.makedirs(os.path.join(OUT, lang), exist_ok=True)
    for i, fn in enumerate(SLIDES, 1):
        html = os.path.join(BASE, f"_{lang}_{i}.html")
        open(html, "w").write(fn(t))
        png = os.path.join(OUT, lang, f"{i:02d}.png")
        subprocess.run([CHROME, "--headless=new", "--hide-scrollbars", "--force-device-scale-factor=1",
                        "--window-size=1080,1920", "--virtual-time-budget=8000", "--default-background-color=00000000",
                        f"--screenshot={png}", "file://" + html], check=True, capture_output=True)
        print(png)
