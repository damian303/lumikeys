#!/usr/bin/env python3
"""Draws the Play Store feature graphic (1024 x 500) in the launcher icon's style:
the violet backdrop, a two-octave keyboard lit in the note colours with notes falling
onto it, and the app's name.

    python3 tools/make_feature_graphic.py /tmp/feature.svg
    "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" --headless=new --hide-scrollbars \
        --force-device-scale-factor=1 --window-size=1024,500 \
        --screenshot=docs/store/feature-graphic.png file:///tmp/feature.svg

Chrome's screenshot has no transparency, as Play requires. (macOS's qlmanage renders a
square thumbnail and zooms, so it is no good for this.) Colours match
music/NoteColors.kt and tools/make_icon.py.
"""
import sys, pathlib

out = pathlib.Path(sys.argv[1])
W, H = 1024, 500

WHITE = ["E53935", "FB8C00", "FDD835", "43A047", "1E88E5", "8E24AA", "F06292"]      # C D E F G A B
BLACK = {0: "F4511E", 1: "FFB300", 3: "00ACC1", 4: "3949AB", 5: "D81B60"}           # after white key n

def mix(hex_color, other, amount):
    a = [int(hex_color[i:i + 2], 16) for i in (0, 2, 4)]; b = [int(other[i:i + 2], 16) for i in (0, 2, 4)]
    return "".join(f"{round(x + (y - x) * amount):02X}" for x, y in zip(a, b))

defs, art = [], []
defs.append('<linearGradient id="bg" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#34277A"/>'
            '<stop offset="1" stop-color="#0C0D1A"/></linearGradient>')
defs.append('<radialGradient id="glow" gradientUnits="userSpaceOnUse" cx="280" cy="330" r="380">'
            '<stop offset="0" stop-color="#7C6CFF" stop-opacity="0.55"/><stop offset="1" stop-color="#7C6CFF" stop-opacity="0"/></radialGradient>')
art.append(f'<rect width="{W}" height="{H}" fill="url(#bg)"/><rect width="{W}" height="{H}" fill="url(#glow)"/>')

# The keyboard: two octaves, bottom left, in a dark case like the icon's.
KEY_W, GAP = 29.0, 3.0
octaves = 2
n_white = 7 * octaves
keys_w = n_white * KEY_W + (n_white - 1) * GAP
KX, KTOP, KBOT = 56.0, 300.0, 452.0
BLACK_W, BLACK_BOT = 18.0, KTOP + 92.0
art.append(f'<rect x="{KX - 14}" y="{KTOP - 14}" width="{keys_w + 28}" height="{KBOT - KTOP + 28}" rx="22" '
           'fill="#090A12" stroke="#4A4F78" stroke-width="3"/>')
white = []
for i in range(n_white):
    x = KX + i * (KEY_W + GAP); c = WHITE[i % 7]; white.append((x, c))
    defs.append(f'<linearGradient id="k{i}" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#{mix(c, "FFFFFF", 0.5)}"/>'
                f'<stop offset="1" stop-color="#{c}"/></linearGradient>')
    art.append(f'<rect x="{x:.1f}" y="{KTOP}" width="{KEY_W}" height="{KBOT - KTOP}" rx="6" fill="url(#k{i})"/>')
for i, (x, _) in enumerate(white):
    if (i % 7) in BLACK and i < n_white - 1:
        c = BLACK[i % 7]; bx = x + KEY_W + GAP / 2 - BLACK_W / 2
        art.append(f'<rect x="{bx:.1f}" y="{KTOP}" width="{BLACK_W}" height="{BLACK_BOT - KTOP}" rx="4" fill="#0D0E1A"/>')
        art.append(f'<rect x="{bx + 4:.1f}" y="{BLACK_BOT - 26}" width="{BLACK_W - 8}" height="20" rx="4" fill="#{c}"/>')

# Notes falling onto the keys: a short tune, each bar above the white key it will land on.
falling = [(0, 60, 230), (2, 150, 110), (4, 30, 70), (5, 175, 95), (7, 95, 150), (9, 20, 60),
           (9, 140, 100), (11, 70, 120), (12, 185, 75), (13, 40, 80)]
for key, top, length in falling:
    x, c = white[key]
    y1 = min(top + length, KTOP - 26)
    art.append(f'<rect x="{x + 5:.1f}" y="{top}" width="{KEY_W - 10}" height="{y1 - top}" rx="7" fill="#{c}" opacity="0.92"/>')

# The name and what it does, on the right.
TX = 572
font = "-apple-system, 'SF Pro Display', 'Helvetica Neue', Helvetica, Arial, sans-serif"
art.append(f'<text x="{TX}" y="230" font-family="{font}" font-size="74" font-weight="700" fill="#FFFFFF">Light Step</text>')
art.append(f'<text x="{TX + 4}" y="280" font-family="{font}" font-size="31" font-weight="500" fill="#D9D4FF">Play. Loop. Learn.</text>')
art.append(f'<text x="{TX + 4}" y="322" font-family="{font}" font-size="21" fill="#B4AEDD">On screen or with your MIDI keyboard</text>')

svg = (f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}">'
       f'<defs>{"".join(defs)}</defs>{"".join(art)}</svg>')
out.write_text(svg)
print("written")
