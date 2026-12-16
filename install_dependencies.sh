#!/bin/bash

if [ "$EUID" -ne 0 ]; then
  exec sudo "$0" "$@"
fi

echo "INSTALLER: install system packages"
apt-get install -y flatpak flatpak-builder fuse3

echo "INSTALLER: download packages from flathub"
flatpak remote-add --if-not-exists flathub https://dl.flathub.org/repo/flathub.flatpakrepo
flatpak install -y flathub org.freedesktop.Platform//20.08
flatpak install -y flathub org.freedesktop.Sdk//20.08
flatpak install -y flathub org.electronjs.Electron2.BaseApp//20.08
