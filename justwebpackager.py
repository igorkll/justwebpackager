#!/usr/bin/env python3
import argparse
import os
import sys
import shutil
import json
import subprocess
from pathlib import Path
from PIL import Image, ImageOps

# --------------------------------------- parsing cli arguments

argsparser = argparse.ArgumentParser(
    prog="justwebpackager",
    description="it simply packages the web application from the folder containing index.html into a native package"
)

argsparser.add_argument("web_dir")
argsparser.add_argument("-o", "--output", default="output")
argsparser.add_argument("-t", "--template", default="electron")
argsparser.add_argument("--templates-dir")

argsparser.add_argument("-b", "--build", action="store_true")

argsparser.add_argument("--package-name", default="justwebpackager_example")
argsparser.add_argument("--package-id", default="com.justwebpackager.example")
argsparser.add_argument("--package-version-code", type=int, default=1)
argsparser.add_argument("--package-version", default="1.0.0")

argsparser.add_argument("--bg-color-rgb", default="000000")
argsparser.add_argument("--android-v26-icon-bg-rgb", default="ffffff")

argsparser.add_argument("--app-name", default="Justwebpackager Example")
argsparser.add_argument("--app-icon")

argsparser.add_argument("--disable-web-security", action="store_true")
argsparser.add_argument("--session-temp", action="store_true")
argsparser.add_argument("--node-integration", action="store_true")

argsparser.add_argument("--allow-menu-bar", action="store_true")
argsparser.add_argument("--allow-all-hotkeys", action="store_true")
argsparser.add_argument("--allow-f5-hotkey", action="store_true")
argsparser.add_argument("--allow-f11-hotkey", action="store_true")
argsparser.add_argument("--allow-f12-hotkey", action="store_true")
argsparser.add_argument("--allow-ctrl-r-hotkey", action="store_true")
argsparser.add_argument("--allow-ctrl-w-hotkey", action="store_true")
argsparser.add_argument("--allow-ctrl-q-hotkey", action="store_true")
argsparser.add_argument("--allow-ctrl-m-hotkey", action="store_true")

argsparser.add_argument("--fullscreen", action="store_true")
argsparser.add_argument("--width", type=int, default=800)
argsparser.add_argument("--height", type=int, default=600)
argsparser.add_argument("--min-width", type=int, default=400)
argsparser.add_argument("--min-height", type=int, default=300)

argsparser.add_argument("--android-soft-input-mode", default="adjustResize")
argsparser.add_argument("--android-bypass-fetch-restrictions", action="store_true")
argsparser.add_argument("--android-disable-haptic-feedback", action="store_true")

args = argsparser.parse_args()

# ---------------------------------------

def remove_path(path):
    if os.path.isdir(path) and not os.path.islink(path):
        shutil.rmtree(path)
    elif os.path.exists(path) or os.path.islink(path):
        os.remove(path)

def to_png_contain(src_path: str, dst_path: str, size: int):
    # 1. Открываем и учитываем EXIF-ориентацию (важно для фото с телефона)
    img = Image.open(src_path)
    img = ImageOps.exif_transpose(img)

    # 2. Приводим к RGBA (нужен прозрачный фон для полей)
    if img.mode != "RGBA":
        # P (палитра) и LA (серый+альфа) конвертируем через RGBA
        img = img.convert("RGBA")

    # 3. Вычисляем масштаб "contain": min(...) — вписать целиком
    w, h = img.size
    scale = min(size / w, size / h)
    new_w = max(1, round(w * scale))
    new_h = max(1, round(h * scale))

    # 4. Ресайз с высоким качеством (LANCZOS)
    resized = img.resize((new_w, new_h), Image.Resampling.LANCZOS)

    # 5. Холст 1024x1024 с прозрачным фоном и вставка по центру
    canvas = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    offset_x = (size - new_w) // 2
    offset_y = (size - new_h) // 2
    canvas.paste(resized, (offset_x, offset_y), resized)

    # 6. Сохраняем PNG
    canvas.save(dst_path, "PNG", optimize=True)

def conv_image(conv_data, src_path, dst_path):
    print(f"convert image: {conv_data}, {src_path}, {dst_path}")
    if conv_data[0] == "png":
        to_png_contain(src_path, dst_path, conv_data[1])
    else:
        print(f"failed to convert image: {conv_data}, {src_path}, {dst_path}", file=sys.stderr)
        sys.exit(1)

def writeFilesValues(file_path, values_list):
    with open(file_path, "r") as f:
        content = f.read()

    for value_replace in values_list:
        content = content.replace(value_replace[0], value_replace[1])

    with open(file_path, "w") as f:
        f.write(content)

def writeTemplateValues(sources_dir, values_list, allowed_exts):
    print(f"write template values: {sources_dir}, {values_list}")
    for root, dirs, files in os.walk(sources_dir):
        for file in files:
            path = os.path.join(root, file)
            if Path(path).suffix in allowed_exts:
                print(f"write values to file: {root}, {file}")
                writeFilesValues(path, values_list)
            else:
                print(f"ignore file: {root}, {file}")

# --------------------------------------- show errors/warnings

if not os.path.isdir(args.web_dir):
    print(f"web_dir not found: {args.web_dir}", file=sys.stderr)
    sys.exit(1)

if args.node_integration:
    print("WARNING: the dangerous flag --node-integration gives your web application access to the system in the electron template")

# --------------------------------------- templates directory

script_dir = os.path.dirname(os.path.abspath(__file__))

templates_dir_1 = "templates"
templates_dir_2 = os.path.join(script_dir, "templates")
templates_dir_3 = "/opt/justwebpackager/templates"

if args.templates_dir:
    templates_dir = args.templates_dir
    if not os.path.isdir(templates_dir):
        print(f"you 'templates-dir' directory not found in: {templates_dir}", file=sys.stderr)
        sys.exit(1)
elif os.path.isdir(templates_dir_1):
    templates_dir = templates_dir_1
elif os.path.isdir(templates_dir_2):
    templates_dir = templates_dir_2
elif os.path.isdir(templates_dir_3):
    templates_dir = templates_dir_3
else:
    print("'templates' directory not found. you can specify it explicitly using '--templates-dir'", file=sys.stderr)
    sys.exit(1)

print(f"templates dir: {templates_dir}")

current_template_name = args.template
internal_template_name = ".data"
if current_template_name == internal_template_name:
    print(f"{current_template_name} not a template", file=sys.stderr)
    sys.exit(1)

current_template_dir = os.path.join(templates_dir, current_template_name)
if not os.path.isdir(current_template_dir):
    print(f"template '{current_template_name}' not found in: {templates_dir}", file=sys.stderr)
    sys.exit(1)

print(f"current template dir: {current_template_dir}")

# --------------------------------------- generate sources

# ----- copy template
sources_dir = os.path.join(args.output, current_template_name)
remove_path(sources_dir)
shutil.copytree(current_template_dir, sources_dir)

print(f"sources dir: {sources_dir}")

template_json_path = os.path.join(sources_dir, "template.json")
with open(template_json_path, 'r', encoding='utf-8') as f:
    template_json = json.load(f)

# ----- copy web content
web_dir = os.path.join(sources_dir, template_json["web_dir"])
print(f"web dir: {web_dir}")
remove_path(web_dir)
shutil.copytree(args.web_dir, web_dir)

# ----- writing icons

print("writing icons")

app_icon = args.app_icon
if not app_icon:
    app_icon = os.path.join(templates_dir, internal_template_name, "deficon.png")

for icons_data in template_json["icons"]:
    dir_local_path = icons_data[0]
    conv_data = icons_data[1]
    file_path_in_dir = icons_data[2]

    print(f"writing icon: {dir_local_path}, {conv_data}, {file_path_in_dir}")

    dir_full_path = os.path.join(sources_dir, dir_local_path)
    file_full_path = os.path.join(dir_full_path, file_path_in_dir)

    os.makedirs(dir_full_path, exist_ok=True)
    conv_image(conv_data, app_icon, file_full_path)

# ----- change template values

template_values = []

def tPrepair(key_name, value):
    if isinstance(value, bool):
        value = "true" if value else "false"
    elif isinstance(value, (int, float)):
        value = str(value)

    template_values.append(["!{{%% " + key_name + " %%}}!", value])

tPrepair("PACKAGE_NAME", args.package_name)
tPrepair("PACKAGE_ID", args.package_id)
tPrepair("PACKAGE_VERSION_CODE", args.package_version_code)
tPrepair("PACKAGE_VERSION", args.package_version)

tPrepair("APP_NAME", args.app_name)

tPrepair("FULLSCREEN", args.fullscreen)
tPrepair("WIDTH", args.width)
tPrepair("HEIGHT", args.height)
tPrepair("MIN_WIDTH", args.min_width)
tPrepair("MIN_HEIGHT", args.min_height)

tPrepair("DISABLE_WEB_SECURITY", args.disable_web_security)
tPrepair("SESSION_TEMP", args.session_temp)
tPrepair("NODE_INTEGRATION", args.node_integration)

tPrepair("ALLOW_MENU_BAR", args.allow_menu_bar)
tPrepair("ALLOW_ALL_HOTKEYS", args.allow_all_hotkeys)
tPrepair("ALLOW_F5_HOTKEY", args.allow_f5_hotkey)
tPrepair("ALLOW_F11_HOTKEY", args.allow_f11_hotkey)
tPrepair("ALLOW_F12_HOTKEY", args.allow_f12_hotkey)
tPrepair("ALLOW_CTRL_R_HOTKEY", args.allow_ctrl_r_hotkey)
tPrepair("ALLOW_CTRL_W_HOTKEY", args.allow_ctrl_w_hotkey)
tPrepair("ALLOW_CTRL_Q_HOTKEY", args.allow_ctrl_q_hotkey)
tPrepair("ALLOW_CTRL_M_HOTKEY", args.allow_ctrl_m_hotkey)

tPrepair("BG_COLOR_RGB", args.bg_color_rgb)
tPrepair("ANDROID_V26_ICON_BG_RGB", args.android_v26_icon_bg_rgb)

tPrepair("ANDROID_SOFT_INPUT_MODE", args.android_soft_input_mode)
tPrepair("ANDROID_BYPASS_FETCH_RESTRICTIONS", args.android_bypass_fetch_restrictions)
tPrepair("ANDROID_DISABLE_HAPTIC_FEEDBACK", args.android_disable_haptic_feedback)

allowed_exts = [
    ".html",
    ".js",
    ".css",
    ".json",
    ".kts",
    ".java",
    ".xml"
]
writeTemplateValues(sources_dir, template_values, allowed_exts)

# --------------------------------------- build

if args.build:
    print("build application")

    build_commands = template_json["build_commands"]
    if sys.platform == "win32" and "build_commands_win" in template_json:
        build_commands = template_json["build_commands_win"]

    for build_command in build_commands:
        print(f"execute build command {sources_dir}: {build_command}")
        subprocess.run(
            build_command,
            cwd=sources_dir,
            shell=True
        )

# --------------------------------------- done

print("---------------- DONE! ----------------")
print(f"sources dir: {sources_dir}")
