#!/bin/bash

if [ "$EUID" -ne 0 ]; then
  exec sudo "$0" "$@"
fi

echo "INSTALLER: install system packages"
apt-get install -y flatpak flatpak-builder fuse3
