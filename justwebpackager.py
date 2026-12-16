#!/usr/bin/env python3
import argparse
import os
import sys

# --------------------------------------- parsing cli arguments

argsparser = argparse.ArgumentParser(
    prog="justwebpackager",
    description="it simply packages the web application from the folder containing index.html into a native package"
)

argsparser.add_argument("input")
argsparser.add_argument("-o", "--output-sources", default="output_sources")
argsparser.add_argument("-b", "--output-builds", default="output_builds")
argsparser.add_argument("-t", "--template", default="electron")
argsparser.add_argument("--templates-dir")

argsparser.add_argument("--disable-web-security", type=bool, default=True)

args = argsparser.parse_args()

# --------------------------------------- templates directory

templates_dir_1 = "templates"
templates_dir_2 = "/opt/justwebpackager/templates"

if args.templates_dir:
    templates_dir = args.templates_dir
    if os.path.isdir(templates_dir):
        print(f"you 'templates-dir' directory not found in: {templates_dir}", file=sys.stderr)
        sys.exit(1)
elif os.path.isdir(templates_dir_1):
    templates_dir = templates_dir_1
elif os.path.isdir(templates_dir_2):
    templates_dir = templates_dir_2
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
os.makedirs(sources_dir, exist_ok=True)


