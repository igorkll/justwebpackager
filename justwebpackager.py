#!/usr/bin/env python3
import argparse
import os
import sys
import shutil
import json

# --------------------------------------- parsing cli arguments

argsparser = argparse.ArgumentParser(
    prog="justwebpackager",
    description="it simply packages the web application from the folder containing index.html into a native package"
)

argsparser.add_argument("web_dir")
argsparser.add_argument("-o", "--output-sources", default="output_sources")
argsparser.add_argument("-b", "--output-builds", default="output_builds")
argsparser.add_argument("-t", "--template", default="electron")
argsparser.add_argument("--templates-dir")

argsparser.add_argument("--package-name", default="justwebpackager_example")
argsparser.add_argument("--package-id", default="com.justwebpackager.example")
argsparser.add_argument("--package-version", default="1.0.0")

argsparser.add_argument("--app-name", default="Justwebpackager Example")
argsparser.add_argument("--app-icon")

argsparser.add_argument("--disable-web-security", action="store_true")
argsparser.add_argument("--session-temp", action="store_true")
argsparser.add_argument("--node-integration", action="store_true")

argsparser.add_argument("--fullscreen", action="store_true")
argsparser.add_argument("--width", type=int, default=800)
argsparser.add_argument("--height", type=int, default=600)

args = argsparser.parse_args()

# ---------------------------------------

def remove_path(path):
    if os.path.isdir(path) and not os.path.islink(path):
        shutil.rmtree(path)
    elif os.path.exists(path) or os.path.islink(path):
        os.remove(path)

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
current_template_dir = os.path.join(templates_dir, current_template_name)
if not os.path.isdir(current_template_dir):
    print(f"template '{current_template_name}' not found in: {templates_dir}", file=sys.stderr)
    sys.exit(1)

print(f"current template dir: {current_template_dir}")

# --------------------------------------- generate sources

sources_dir = os.path.join(args.output_sources, current_template_name)
remove_path(sources_dir)
shutil.copytree(current_template_dir, sources_dir)

template_json_path = os.path.join(sources_dir, "template.json")
with open(template_json_path, 'r', encoding='utf-8') as f:
    template_json = json.load(f)

web_dir = os.path.join(sources_dir, template_json["web_dir"])
print(f"web dir: {web_dir}")
remove_path(web_dir)

shutil.copytree(args.web_dir, web_dir)
