"""Extracts images and sounds from the original Unity project into Android resources.

Unity sprite sheets are sliced using the rectangles stored in the .meta files
(Unity's origin is bottom-left, PIL's is top-left, hence the y flip).

Usage:  python tools/extract_assets.py <path-to-Unity-Assets/assets>
"""
import re
import shutil
import sys
from pathlib import Path

from PIL import Image

SRC = Path(sys.argv[1])
ROOT = Path(__file__).resolve().parent.parent
DRAWABLE = ROOT / "app/src/main/res/drawable-nodpi"
RAW = ROOT / "app/src/main/res/raw"
DRAWABLE.mkdir(parents=True, exist_ok=True)
RAW.mkdir(parents=True, exist_ok=True)

MAX_SIDE = 1024


def sprite_rects(png: Path) -> dict[str, tuple[int, int, int, int]]:
    meta = png.with_name(png.name + ".meta").read_text(encoding="utf8")
    rects = {}
    for m in re.finditer(
        r"name: (\S+)\n\s+rect:\n\s+serializedVersion: 2\n\s+x: (\S+)\n\s+y: (\S+)\n\s+width: (\S+)\n\s+height: (\S+)",
        meta,
    ):
        rects[m.group(1)] = tuple(round(float(v)) for v in m.groups()[1:])
    return rects


def save(img: Image.Image, name: str, max_side: int = MAX_SIDE, jpg: bool = False):
    img.thumbnail((max_side, max_side), Image.LANCZOS)
    if jpg:
        img.convert("RGB").save(DRAWABLE / f"{name}.jpg", quality=85)
    else:
        img.save(DRAWABLE / f"{name}.png", optimize=True)


def slice_sheet(png: Path, mapping: dict[str, str], max_side: int = MAX_SIDE):
    img = Image.open(png).convert("RGBA")
    rects = sprite_rects(png)
    for sprite, out in mapping.items():
        x, y, w, h = rects[sprite]
        top = img.height - y - h
        save(img.crop((x, top, x + w, top + h)), out, max_side)


def copy_image(rel: str, name: str, max_side: int = MAX_SIDE, jpg: bool = False):
    save(Image.open(SRC / rel).convert("RGBA"), name, max_side, jpg)


def copy_sound(rel: str, name: str):
    shutil.copyfile(SRC / rel, RAW / (name + Path(rel).suffix.lower()))


LETTERS = [
    ("a", "A_Auto"), ("b", "B_Banana"), ("c", "C_Cipela"), ("ch", "Č_Čarapa"), ("cj", "Ć_Ćuk"),
    ("d", "D_Dupin"), ("dz", "Dž_Džemper"), ("dj", "Đ_Đak"),
    ("e", "E_Epruveta"), ("f", "F_Fen"), ("g", "G_Gitara"), ("h", "H_Hamburger"), ("i", "I_Igla"),
    ("j", "J_Jabuka"), ("k", "K_Krava"), ("l", "L_Lopta"),
    ("lj", "Lj_Lješnjak"), ("m", "M_Majmun"), ("n", "N_Naočale"), ("nj", "Nj_Njihaljka"), ("o", "O_Ovca"),
    ("p", "P_Papiga"), ("r", "R_Raketa"),
    ("s", "S_Sladoled"), ("sh", "Š_Šešir"), ("t", "T_Telefon"), ("u", "U_Usisavac"), ("v", "V_Vlak"),
    ("z", "Z_Zebra"), ("zh", "Ž_Žaba"),
]
abc = SRC / "IMAGES_VJEZBENICA/Abeceda.png"
rects = sprite_rects(abc)
ordered = sorted(rects, key=lambda n: (-round(rects[n][1] / 150), rects[n][0]))
assert len(ordered) == len(LETTERS), len(ordered)
slice_sheet(abc, {sprite: f"letter_{key}" for sprite, (key, _) in zip(ordered, LETTERS)}, 400)
for key, sound in LETTERS:
    copy_sound(f"VJEZBENICA_SOUNDS/{sound}.mp3", f"sound_letter_{key}")

slice_sheet(SRC / "IMAGES_DRAG_DROP/numbers.png", {f"numbers_{i}": f"number_{(i + 1) % 10}" for i in range(10)})
for i in range(10):
    copy_sound(f"DRAG_DROP_SOUNDS/{i}.mp3", f"sound_number_{i}")
copy_sound("DRAG_DROP_SOUNDS/pickup.mp3", "sound_pickup")
copy_sound("DRAG_DROP_SOUNDS/drop.wav", "sound_drop")

slice_sheet(SRC / "IMAGES_MEMORY/circle_triangle.png",
            {"circle_triangle_0": "shape_circle", "circle_triangle_1": "shape_triangle",
             "circle_triangle_2": "shape_square"}, 400)
slice_sheet(SRC / "IMAGES_NIZ_MOZGALICA/arrows.png", {"arrows_0": "arrow_left", "arrows_3": "arrow_right"}, 400)
slice_sheet(SRC / "IMAGES_NIZ_MOZGALICA/frogz.png", {f"frogz_{i}": f"frog_{i}" for i in range(5)}, 400)
for animal in ["cat", "dog", "cow", "pig"]:
    copy_image(f"IMAGES_NIZ_MOZGALICA/{animal}.png", f"seq_{animal}", 400)
copy_image("IMAGES_NIZ_MOZGALICA/qmark.png", "question_mark", 400)

for item in ["apple", "banana", "barn", "bird", "cat", "dog", "fish", "grapes", "house", "peach",
             "pear", "plump", "station"]:
    copy_image(f"IMAGES_MEMORY/{item}.png", f"memory_{'plum' if item == 'plump' else item}", 400)

copy_image("IMAGES_PUZZLE/spring.png", "puzzle_spring")
copy_image("IMAGES_PUZZLE/summer.jpg", "puzzle_summer", jpg=True)
copy_image("IMAGES_PUZZLE/autumn 1.png", "puzzle_autumn")
copy_image("IMAGES_PUZZLE/winter.png", "puzzle_winter")

for sheet, sprite, name in [
    ("car_final", "car_final_2", "coloring_car"),
    ("cat_final", "cat_final_4", "coloring_cat"),
    ("flower", "imageedit_57_7962404445_3", "coloring_flower"),
    ("robot_final", "robot_final_1", "coloring_robot"),
]:
    slice_sheet(SRC / f"IMAGES_COLORING_BOOK/{sheet}.png", {sprite: name})
copy_image("IMAGES_COLORING_BOOK/gumica.png", "icon_eraser", 256)
copy_image("IMAGES_COLORING_BOOK/undo.png", "icon_undo", 256)
copy_image("IMAGES_COLORING_BOOK/reset.png", "icon_reset", 256)

copy_image("IMAGES_MISC/pozadina1.jpg", "background_main", 1600, jpg=True)
copy_image("IMAGES_DRAG_DROP/pozadina.jpg", "background_green", 1600, jpg=True)
copy_image("memory.png", "menu_memory", 400)
copy_image("puzzle.png", "menu_puzzle", 400)
for flag, name in [("HR", "flag_hr"), ("UK", "flag_en"), ("DE", "flag_de"), ("FR", "flag_fr")]:
    copy_image(f"{flag}.png", name, 256)
copy_sound("happy-kids-loop-368071.mp3", "music_background")

print("done:", len(list(DRAWABLE.iterdir())), "images,", len(list(RAW.iterdir())), "sounds")
