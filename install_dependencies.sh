#!/bin/bash

if [ "$EUID" -ne 0 ]; then
  exec sudo "$0" "$@"
fi

echo "INSTALLER: install system packages"
apt-get install -y python3 pip flatpak flatpak-builder fuse3

echo "INSTALLER: download packages from flathub"
flatpak remote-add --if-not-exists flathub https://dl.flathub.org/repo/flathub.flatpakrepo

flatpak install --arch=x86_64 -y flathub org.freedesktop.Platform//20.08
flatpak install --arch=x86_64 -y flathub org.freedesktop.Sdk//20.08
flatpak install --arch=x86_64 -y flathub org.electronjs.Electron2.BaseApp//20.08

flatpak install --arch=aarch64 -y flathub org.electronjs.Electron2.BaseApp/aarch64/20.08
flatpak install --arch=aarch64 -y flathub org.freedesktop.Platform/aarch64/20.08
flatpak install --arch=aarch64 -y flathub org.freedesktop.Sdk/aarch64/20.08

echo "INSTALLER: install python packages"
pip install Pillow --break-system-packages
