const { execSync } = require('child_process');
const path = require('path');

exports.default = async function(context) {
  const { appOutDir, arch } = context;
  if (arch !== 'arm64') return;

  console.log('Removing x86_64 binaries from arm64 build...');
  
  // Ищем все .node и ELF-файлы и удаляем те, что x86_64
  execSync(`find ${appOutDir} -type f \\( -name "*.node" -o -name "*.so*" \\) -exec file {} \\; | grep "x86-64" | cut -d: -f1 | xargs -r rm -v`, {
    stdio: 'inherit'
  });
};
