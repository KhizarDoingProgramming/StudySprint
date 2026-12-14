#!/usr/bin/env python3
"""Generate the 3-page Assignment 3 submission PDF (with clickable links)."""
from PIL import Image, ImageDraw, ImageFont
import os

W, H = 1240, 1754  # A4 @ 150dpi
REPO_URL = "https://github.com/KhizarDoingProgramming/StudySprint"
SS = "Submission/screenshots"
FONT = "/usr/share/fonts/truetype/dejavu"
f_title = ImageFont.truetype(f"{FONT}/DejaVuSans-Bold.ttf", 34)
f_h = ImageFont.truetype(f"{FONT}/DejaVuSans-Bold.ttf", 24)
f_body = ImageFont.truetype(f"{FONT}/DejaVuSans.ttf", 17)
f_bold = ImageFont.truetype(f"{FONT}/DejaVuSans-Bold.ttf", 17)
f_small = ImageFont.truetype(f"{FONT}/DejaVuSans.ttf", 15)

GREEN = (22, 66, 60)
TEAL = (34, 120, 106)
DARK = (30, 34, 38)
GRAY = (90, 96, 102)
LIGHT = (200, 230, 224)


def fit(path, w=None, h=None):
    im = Image.open(path).convert("RGB")
    if w and not h:
        h = int(im.height * w / im.width)
    if h and not w:
        w = int(im.width * h / im.height)
    return im.resize((w, h), Image.LANCZOS)


def header(draw, page_title, sub):
    draw.rectangle([0, 0, W, 96], fill=GREEN)
    draw.text((40, 18), "Assignment 3 - Android Application Development (Java + XML)",
              font=f_h, fill="white")
    draw.text((40, 54), page_title, font=f_body, fill=LIGHT)
    sw = draw.textlength(sub, font=f_small)
    draw.text((W - 40 - sw, 34), sub, font=f_small, fill=LIGHT)


def wrap(draw, text, font, max_w):
    words = text.split()
    lines, cur = [], ""
    for word in words:
        trial = (cur + " " + word).strip()
        if draw.textlength(trial, font=font) <= max_w or not cur:
            cur = trial
        else:
            lines.append(cur)
            cur = word
    if cur:
        lines.append(cur)
    return lines


def bullet_list(draw, x, y, items, font, color, max_w, gap=6):
    for item in items:
        parts = wrap(draw, item, font, max_w - 22)
        for i, part in enumerate(parts):
            prefix = "\u2022  " if i == 0 else "    "
            draw.text((x, y), prefix + part, font=font, fill=color)
            y += 24
        y += gap
    return y


link_rects = []

# ================= PAGE 1 =================
p1 = Image.new("RGB", (W, H), "white")
d = ImageDraw.Draw(p1)
header(d, "StudySprint - Adapters, Data, Menus and Navigation", "Page 1 of 3")

y = 120
d.text((40, y), "Student Name: Ghulam Mustafa Khizar   Roll No.: 24-ARID-911",
       font=f_body, fill=DARK)
y += 30
repo_line = "Repository: " + REPO_URL
d.text((40, y), repo_line, font=f_body, fill=TEAL)
link_rects.append((0, 40, y, 40 + int(f_body.getlength(repo_line)), y + 22))
y += 46

LEFT_X = 40
LEFT_W = 530

d.text((LEFT_X, y), "Newly Implemented Features", font=f_h, fill=GREEN)
y += 36
features = [
    "Adapters: custom TaskAdapter (RecyclerView) for task rows, custom NoteAdapter "
    "(BaseAdapter) for the notes grid, and the default ArrayAdapter for the resource list",
    "Data source: internal SQLite database (StudySprintDbHelper) with tasks and notes "
    "tables, seeded sample data, full CRUD and aggregate counts",
    "Options menu: Search (live SQLite query), Refresh, Sort by priority, About",
    "Context menu (long press on a task): Edit, Mark as done, Delete",
    "Popup menu (tap on a task): View details, Move stage, Edit, Delete - plus a "
    "popup menu on every resource item",
    "Tab navigation: TabLayout + ViewPager2 with To Do / In Progress / Done tabs",
    "Navigation drawer: avatar header with Dashboard, Task Planner, Study Notes, "
    "Resource Hub, Analytics, Profile and Log Out",
    "New screens: Task Planner (FAB + add/edit dialog), Study Notes, Resource Hub, "
    "Analytics with live statistics",
]
y = bullet_list(d, LEFT_X, y, features, f_body, DARK, LEFT_W, gap=8)

y += 14
d.text((LEFT_X, y), "Navigation Flow", font=f_h, fill=GREEN)
y += 36
flow = [
    "Dashboard + Drawer -> Task Planner (3 tabs, tap = popup menu, long press = context menu)",
    "Dashboard + Drawer -> Study Notes grid / Resource Hub list / Analytics stats",
    "Options menu -> Search, Refresh, Sort by priority, About",
    "FAB (+) -> Add / Edit dialog -> SQLite -> all tabs refresh",
    "Drawer -> Profile -> Logout -> Login (Assignment 2 flow unchanged)",
]
y = bullet_list(d, LEFT_X, y, flow, f_body, DARK, LEFT_W, gap=6)

# Right column: adapter code screenshot
code = fit(f"{SS}/a3_13_code_adapter.png", w=620)
cx, cy = 600, 210
d.text((cx, 172), "Main Screen Code - Custom Adapter (TaskAdapter.java)",
       font=f_bold, fill=GREEN)
p1.paste(code, (cx, cy))
d.rectangle([cx, cy, cx + code.width, cy + code.height], outline=(200, 200, 200))
cap_y = cy + code.height + 8
d.text((cx, cap_y), "Binds SQLite task rows to the RecyclerView list",
       font=f_small, fill=GRAY)

foot_y = 1710
d.text((40, foot_y),
       "Package com.example.studysprint | Java source: app/src/main/java/com/example/studysprint/",
       font=f_small, fill=GRAY)

# ================= PAGE 2 =================
p2 = Image.new("RGB", (W, H), "white")
d = ImageDraw.Draw(p2)
header(d, "Application Output Screens (captured on a real device - Android 12)",
       "Page 2 of 3")

shots = [
    ("a3_01_dashboard.png", "1. Dashboard"),
    ("a3_02_drawer.png", "2. Navigation Drawer"),
    ("a3_03_options_menu.png", "3. Options Menu"),
    ("a3_04_tasks_tabs.png", "4. Tabs (To Do)"),
    ("a3_05_context_menu.png", "5. Context Menu"),
    ("a3_06_popup_menu.png", "6. Popup Menu"),
    ("a3_07_tab_inprogress.png", "7. Tab: In Progress"),
    ("a3_08_add_task_dialog.png", "8. Add Task Dialog"),
    ("a3_09_notes_grid.png", "9. Notes Grid"),
    ("a3_10_resources_list.png", "10. Resource List"),
    ("a3_11_resource_popup.png", "11. Resource Popup"),
    ("a3_12_analytics.png", "12. Analytics Stats"),
]

y = 124
row_h = 360
label_h = 26
gap = 16
cell_w = int(row_h * 720 / 1600)
cols = 4
total_w = cols * cell_w + (cols - 1) * gap
x0 = (W - total_w) // 2

for i, (fn, label) in enumerate(shots):
    col = i % cols
    row = i // cols
    x = x0 + col * (cell_w + gap)
    yy = y + row * (row_h + label_h + gap)
    img = fit(f"{SS}/{fn}", h=row_h)
    p2.paste(img, (x, yy))
    d.rectangle([x, yy, x + cell_w, yy + row_h], outline=(200, 200, 200))
    tw = d.textlength(label, font=f_small)
    d.text((x + (cell_w - tw) // 2, yy + row_h + 4), label, font=f_small, fill=DARK)

note_y = y + 3 * (row_h + label_h + gap) + 18
d.text((40, note_y),
       "Menus, tabs, drawer and data display - options, context and popup menus, "
       "tab navigation and live SQLite data.",
       font=f_small, fill=GRAY)

# ================= PAGE 3 =================
p3 = Image.new("RGB", (W, H), "white")
d = ImageDraw.Draw(p3)
header(d, "Data Source Code and GitHub Repository", "Page 3 of 3")

y = 122
d.text((40, y), "Data Source Implementation - SQLite (StudySprintDbHelper.java)",
       font=f_h, fill=GREEN)
y += 38
code2 = fit(f"{SS}/a3_14_code_datasource.png", w=640)
p3.paste(code2, (40, y))
d.rectangle([40, y, 40 + code2.width, y + code2.height], outline=(200, 200, 200))
d.text((40 + code2.width + 20, y + 8),
       "CREATE TABLE for tasks",
       font=f_small, fill=GRAY)
d.text((40 + code2.width + 20, y + 30),
       "and notes, seed data,",
       font=f_small, fill=GRAY)
d.text((40 + code2.width + 20, y + 52),
       "and the status query",
       font=f_small, fill=GRAY)
d.text((40 + code2.width + 20, y + 74),
       "behind the three tabs.",
       font=f_small, fill=GRAY)
y += code2.height + 34

d.text((40, y), "GitHub Repository", font=f_h, fill=GREEN)
y += 36
gh = fit(f"{SS}/a3_15_github_repo.png", w=900)
p3.paste(gh, (40, y))
d.rectangle([40, y, 40 + gh.width, y + gh.height], outline=(200, 200, 200))
y += gh.height + 14
footer = REPO_URL + "  (public repository with all Assignment 2 + Assignment 3 code)"
d.text((40, y), footer, font=f_small, fill=TEAL)
link_rects.append((2, 40, y, 40 + int(f_small.getlength(REPO_URL)), y + 18))
y += 34
d.text((40, y), "Student: Ghulam Mustafa Khizar   Roll No.: 24-ARID-911",
       font=f_body, fill=DARK)


def add_clickable_links(pdf_path, rects):
    """Overlay URI link annotations on the raster PDF."""
    try:
        from pypdf import PdfReader, PdfWriter
        from pypdf.generic import (
            ArrayObject, DictionaryObject, FloatObject, NameObject, TextStringObject,
        )
    except ImportError:
        print("NOTE: pypdf not installed - skipping clickable links")
        return
    reader = PdfReader(pdf_path)
    writer = PdfWriter(clone_from=pdf_path)
    for page_idx, x1, y1, x2, y2 in rects:
        page = writer.pages[page_idx]
        mb = page.mediabox
        pw, ph = float(mb.width), float(mb.height)
        sx, sy = pw / W, ph / H
        rect = [x1 * sx, ph - y2 * sy, x2 * sx, ph - y1 * sy]
        annot = DictionaryObject({
            NameObject("/Type"): NameObject("/Annot"),
            NameObject("/Subtype"): NameObject("/Link"),
            NameObject("/Rect"): ArrayObject([FloatObject(v) for v in rect]),
            NameObject("/Border"): ArrayObject([FloatObject(0), FloatObject(0), FloatObject(0)]),
            NameObject("/A"): DictionaryObject({
                NameObject("/S"): NameObject("/URI"),
                NameObject("/URI"): TextStringObject(REPO_URL),
            }),
        })
        if NameObject("/Annots") in page:
            page[NameObject("/Annots")].append(annot)
        else:
            page[NameObject("/Annots")] = ArrayObject([annot])
    with open(pdf_path, "wb") as fh:
        writer.write(fh)
    print(f"Added {len(rects)} clickable link(s) to {pdf_path}")


os.makedirs("Submission", exist_ok=True)
pdf_path = "Submission/Assignment3_StudySprint.pdf"
p1.save(pdf_path, "PDF", resolution=150, save_all=True, append_images=[p2, p3])
add_clickable_links(pdf_path, link_rects)
p1.save("/tmp/opencode/a3_page1.png")
p2.save("/tmp/opencode/a3_page2.png")
p3.save("/tmp/opencode/a3_page3.png")
print("PDF written:", os.path.getsize(pdf_path), "bytes")
