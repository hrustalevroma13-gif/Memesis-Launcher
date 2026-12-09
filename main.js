const { app, BrowserWindow, ipcMain } = require('electron');
const path = require('node:path');
const fs = require('node:fs');
const crypto = require('node:crypto');
const os = require('node:os');

let mainWindow;
let account = null;
let accountType = null;
let isLaunching = false;
let launcherModule = null;

function getInstallLogPath() {
  return path.join(app.getPath('userData'), 'install.log');
}

function writeInstallLog(message, kind = 'info') {
  try {
    const logPath = getInstallLogPath();
    fs.mkdirSync(path.dirname(logPath), { recursive: true });
    const line = `[${new Date().toISOString()}] [${String(kind).toUpperCase()}] ${String(message)}${os.EOL}`;
    fs.appendFileSync(logPath, line, 'utf8');
  } catch (error) {
    // Logging must never prevent the launcher window or game from starting.
  }
}

function sendStatus(message, kind = 'info', progress = null) {
  writeInstallLog(message, kind);
  if (!mainWindow || mainWindow.isDestroyed()) return;
  mainWindow.webContents.send('memesis:status', { message, kind, progress });
}

async function getLauncherLibrary() {
  if (!launcherModule) {
    const imported = await import('eml-lib');
    launcherModule = imported.default || imported;
  }
  return launcherModule;
}


async function installMemesisClient(gameRoot) {
  const modsDir = path.join(gameRoot, 'mods');
  await fs.promises.mkdir(modsDir, { recursive: true });

  const bundledModPath = path.join(process.resourcesPath || __dirname, 'client-mod', 'memesis-client.jar');
  if (!fs.existsSync(bundledModPath)) {
    throw new Error('В сборке лаунчера не найден Memesis Client. Переустанови последнюю версию лаунчера.');
  }

  const targetModPath = path.join(modsDir, 'memesis-client.jar');
  sendStatus(`Устанавливаем Memesis Client в: ${modsDir}`);
  await fs.promises.copyFile(bundledModPath, targetModPath);
  const copiedMod = await fs.promises.stat(targetModPath).catch(() => null);
  if (!copiedMod || copiedMod.size === 0) {
    throw new Error(`Не удалось записать Memesis Client в папку: ${modsDir}`);
  }
  sendStatus(`Memesis Client установлен (${copiedMod.size} байт). Папка: ${modsDir}`, 'success');

  sendStatus(`Проверяем Fabric API для Minecraft 1.21.1… Папка: ${modsDir}`);
  const apiUrl = 'https://api.modrinth.com/v2/project/fabric-api/version?game_versions=%5B%221.21.1%22%5D&loaders=%5B%22fabric%22%5D';
  const response = await fetch(apiUrl, { headers: { 'User-Agent': 'MemesisLauncher/1.2.0 (client mod installer)' } });
  if (!response.ok) throw new Error('Не удалось получить Fabric API с Modrinth. Проверь подключение к интернету.');
  const versions = await response.json();
  const compatible = versions.find(item => item.version_type === 'release' && item.files && item.files.length);
  if (!compatible) throw new Error('Не найдена стабильная версия Fabric API для Minecraft 1.21.1.');

  const file = compatible.files.find(item => item.primary) || compatible.files[0];
  const apiPath = path.join(modsDir, file.filename);
  let validCachedFile = false;
  if (fs.existsSync(apiPath) && file.hashes && file.hashes.sha512) {
    const existing = await fs.promises.readFile(apiPath);
    const digest = crypto.createHash('sha512').update(existing).digest('hex');
    validCachedFile = digest === file.hashes.sha512;
  }

  if (!validCachedFile) {
    sendStatus('Скачиваем Fabric API…');
    const jarResponse = await fetch(file.url, { headers: { 'User-Agent': 'MemesisLauncher/1.2.0 (client mod installer)' } });
    if (!jarResponse.ok) throw new Error('Не удалось скачать Fabric API.');
    const bytes = Buffer.from(await jarResponse.arrayBuffer());
    if (file.hashes && file.hashes.sha512) {
      const digest = crypto.createHash('sha512').update(bytes).digest('hex');
      if (digest !== file.hashes.sha512) throw new Error('Проверка целостности Fabric API не прошла. Файл не установлен.');
    }
    await fs.promises.writeFile(apiPath, bytes);
  }

  // Remove only outdated copies of Memesis Client / Fabric API installed by this installer.
  for (const name of await fs.promises.readdir(modsDir)) {
    if ((name.startsWith('memesis-client-') && name.endsWith('.jar')) ||
        (name.startsWith('fabric-api-') && name.endsWith('.jar') && name !== file.filename)) {
      await fs.promises.rm(path.join(modsDir, name), { force: true });
    }
  }
  const installedFiles = await fs.promises.readdir(modsDir);
  if (!installedFiles.includes('memesis-client.jar') || !installedFiles.includes(file.filename)) {
    throw new Error(`Проверка установки не пройдена. Открой папку: ${modsDir}`);
  }
  sendStatus(`Memesis Client и Fabric API готовы. Папка модов: ${modsDir}`, 'success');
}

function createWindow() {
  mainWindow = new BrowserWindow({
    width: 1100,
    height: 720,
    minWidth: 850,
    minHeight: 600,
    title: 'Memesis Launcher',
    autoHideMenuBar: true,
    backgroundColor: '#080b09',
    webPreferences: {
      preload: path.join(__dirname, 'preload.js'),
      contextIsolation: true,
      nodeIntegration: false,
      sandbox: true
    }
  });

  mainWindow.loadFile('index.html');
}

ipcMain.handle('memesis:get-install-log', async () => {
  try {
    const logPath = getInstallLogPath();
    const content = await fs.promises.readFile(logPath, 'utf8').catch(() => 'Журнал пока пуст. Запусти Minecraft через лаунчер, чтобы записать ход установки.');
    return { success: true, path: logPath, content };
  } catch (error) {
    return { success: false, error: error.message || 'Не удалось прочитать журнал.' };
  }
});

ipcMain.handle('memesis:login-microsoft', async () => {
  if (accountType === 'microsoft' && account) {
    return { success: true, name: account.name || 'Microsoft аккаунт' };
  }

  try {
    sendStatus('Открываем безопасное окно Microsoft…');
    const EMLLib = await getLauncherLibrary();
    const auth = new EMLLib.MicrosoftAuth(mainWindow);
    const signedInAccount = await auth.auth();

    if (!signedInAccount) {
      throw new Error('Microsoft не вернул данные аккаунта.');
    }

    account = signedInAccount;
    accountType = 'microsoft';
    const name = account.name || account.username || 'Microsoft аккаунт';
    sendStatus(`Вход выполнен: ${name}`, 'success');
    return { success: true, name };
  } catch (error) {
    const message = error && error.message ? error.message : 'Не удалось войти через Microsoft.';
    sendStatus(message, 'error');
    return { success: false, error: message };
  }
});

ipcMain.handle('memesis:login-offline', async (_event, rawUsername) => {
  const username = typeof rawUsername === 'string' ? rawUsername.trim() : '';
  if (!/^[A-Za-z0-9_]{3,16}$/.test(username)) {
    return { success: false, error: 'Ник должен содержать 3–16 символов: латинские буквы, цифры или подчёркивание.' };
  }
  if (isLaunching) {
    return { success: false, error: 'Дождись завершения текущего запуска Minecraft.' };
  }

  try {
    const EMLLib = await getLauncherLibrary();
    const offlineAccount = new EMLLib.CrackAuth().auth(username);
    if (!offlineAccount) throw new Error('Не удалось создать offline-профиль.');
    account = offlineAccount;
    accountType = 'offline';
    sendStatus(`Выбран offline-профиль: ${username}`, 'success');
    return { success: true, name: username, mode: 'offline' };
  } catch (error) {
    const message = error && error.message ? error.message : 'Не удалось выбрать offline-профиль.';
    sendStatus(message, 'error');
    return { success: false, error: message };
  }
});

ipcMain.handle('memesis:launch-game', async () => {
  if (!account) {
    return { success: false, error: 'Сначала выбери способ входа: Microsoft или обычный вход по нику.' };
  }
  if (isLaunching) {
    return { success: false, error: 'Minecraft уже запускается.' };
  }

  isLaunching = true;
  try {
    sendStatus('Подготавливаем Minecraft 1.21.1 и Fabric…');
    const EMLLib = await getLauncherLibrary();

    const fabricResponse = await fetch('https://meta.fabricmc.net/v2/versions/loader/1.21.1');
    if (!fabricResponse.ok) {
      throw new Error('Не удалось получить список версий Fabric. Проверь подключение к интернету.');
    }
    const fabricVersions = await fabricResponse.json();
    const stableFabric = fabricVersions.find(item => item.loader && item.loader.stable);
    if (!stableFabric || !stableFabric.loader || !stableFabric.loader.version) {
      throw new Error('Не удалось определить стабильную версию Fabric для Minecraft 1.21.1.');
    }

    // The Windows build ships with a checksum-verified Temurin Java 21 runtime.
    // This avoids downloading the Java runtime (including DLLs) on the player's PC.
    const bundledJavaPath = path.join(process.resourcesPath, 'jre', 'bin', 'java.exe');
    const javaPath = fs.existsSync(bundledJavaPath) ? bundledJavaPath : 'java';

    // Adapt the Java heap to the PC's physical RAM instead of always reserving 4 GB.
    const totalMemoryMb = Math.floor(os.totalmem() / (1024 * 1024));
    const maxMemoryMb = Math.min(4096, Math.max(1536, Math.floor((totalMemoryMb * 0.375) / 512) * 512));

    const launcher = new EMLLib.Launcher({
      root: 'memesis',
      account,
      profile: {
        slug: 'memesis-1-21-1-fabric',
        minecraft: {
          version: '1.21.1',
          loader: {
            loader: 'fabric',
            version: stableFabric.loader.version
          }
        }
      },
      java: { install: 'manual', absolutePath: javaPath },
      memory: { min: 1024, max: maxMemoryMb },
      // Keep locally installed mods; EML's default cleaner can remove files absent from a manifest.
      cleaning: { enabled: false },
      window: { width: 1280, height: 720, fullscreen: false }
    });

    launcher.on('launch_download', data => {
      const total = data && data.total ? data.total.amount : 0;
      sendStatus(total > 0 ? `Подготовлено файлов к загрузке: ${total}` : 'Подготавливаем файлы Minecraft…');
    });
    launcher.on('download_progress', data => {
      const total = data && data.total ? data.total.size : 0;
      const downloaded = data && data.downloaded ? data.downloaded.size : 0;
      const progress = total > 0 ? Math.min(100, Math.round(downloaded / total * 100)) : null;
      sendStatus('Скачиваем файлы Minecraft…', 'info', progress);
    });
    launcher.on('launch_install_loader', data => {
      sendStatus(`Устанавливаем Fabric ${data.loaderVersion}…`);
    });
    launcher.on('launch_check_java', () => sendStatus('Проверяем встроенную Java 21…'));
    launcher.on('launch_launch', data => {
      sendStatus(`Запускаем Minecraft ${data.version} с Fabric…`, 'success', 100);
    });
    launcher.on('launch_data', line => {
      if (typeof line === 'string' && /error|exception|failed/i.test(line)) {
        sendStatus(line.slice(0, 220), 'error');
      }
    });
    launcher.on('launch_close', code => {
      isLaunching = false;
      sendStatus(code === 0 ? 'Minecraft закрыт.' : `Minecraft завершился с кодом ${code}.`, code === 0 ? 'info' : 'error');
    });
    launcher.on('launch_crash', () => {
      isLaunching = false;
      sendStatus('Minecraft завершился с ошибкой. Проверь журналы игры.', 'error');
    });

    // Use EML's resolved profile directory so the mod is installed in the exact instance being launched.
    sendStatus(`Папка игрового профиля: ${launcher.config.root}`);
    await installMemesisClient(launcher.config.root);

    launcher.launch().catch(error => {
      isLaunching = false;
      const message = error && error.message ? error.message : 'Не удалось запустить Minecraft.';
      sendStatus(message, 'error');
    });
    return { success: true };
  } catch (error) {
    isLaunching = false;
    const message = error && error.message ? error.message : 'Не удалось запустить Minecraft.';
    sendStatus(message, 'error');
    return { success: false, error: message };
  }
});

app.whenReady().then(() => {
  writeInstallLog('Лаунчер запущен. Журнал установки активен.', 'info');
  createWindow();

  app.on('activate', () => {
    if (BrowserWindow.getAllWindows().length === 0) createWindow();
  });
});

app.on('window-all-closed', () => {
  if (process.platform !== 'darwin') app.quit();
});
