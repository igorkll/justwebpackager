const fs = require('fs');
const path = require('path');

// electron-builder Arch enum -> строка архитектуры
const ARCH_MAP = {
  0: 'ia32',
  1: 'x64',
  2: 'armv7l',
  3: 'arm64',
  4: 'universal'
};

// Значения e_machine для ELF-файлов
const ELF_MACHINE = {
  62: 'x64',    // EM_X86_64
  183: 'arm64'  // EM_AARCH64
};

function getElfArch(filePath) {
  const fd = fs.openSync(filePath, 'r');
  try {
    const buffer = Buffer.alloc(20);
    fs.readSync(fd, buffer, 0, 20, 0);

    // Проверяем магию ELF (0x7F 'E' 'L' 'F')
    if (buffer[0] !== 0x7F || buffer[1] !== 0x45 || buffer[2] !== 0x4C || buffer[3] !== 0x46) {
      return null; // не ELF-файл
    }

    // e_machine находится по смещению 18 (2 байта, little-endian)
    const eMachine = buffer.readUInt16LE(18);
    return ELF_MACHINE[eMachine] || null;
  } finally {
    fs.closeSync(fd);
  }
}

function walk(dir, callback) {
  fs.readdirSync(dir, { withFileTypes: true }).forEach(dirent => {
    const fullPath = path.join(dir, dirent.name);
    if (dirent.isDirectory()) {
      walk(fullPath, callback);
    } else if (dirent.isFile()) {
      callback(fullPath, dirent.name);
    }
  });
}

exports.default = async function(context) {
  const { appOutDir, arch, electronPlatformName } = context;
  const targetArch = ARCH_MAP[arch];

  if (!targetArch) {
    console.warn(`Unknown arch enum: ${arch}, skipping cleanup`);
    return;
  }

  // Обрабатываем только Linux (ELF). Для Windows/macOS нужна отдельная логика.
  if (electronPlatformName !== 'linux') {
    return;
  }

  console.log(`Cleaning up non-${targetArch} binaries in ${appOutDir}...`);

  walk(appOutDir, (filePath, fileName) => {
    // Проверяем только .node и .so-файлы
    if (!fileName.endsWith('.node') && !fileName.includes('.so')) {
      return;
    }

    const fileArch = getElfArch(filePath);
    if (fileArch && fileArch !== targetArch) {
      console.log(`  Removing ${fileArch} binary: ${filePath}`);
      fs.unlinkSync(filePath);
    }
  });
};