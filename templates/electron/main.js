let debug = false;
let fullscreen = !{{%% FULLSCREEN %%}}!;

const { app, BrowserWindow, ipcMain } = require('electron');
const path = require('path');

function createWindow() {
    const win = new BrowserWindow({
        frame: !fullscreen,
        width: !{{%% WIDTH %%}}!,
        height: !{{%% HEIGHT %%}}!,
        minWidth: !{{%% MIN_WIDTH %%}}!,
        minHeight: !{{%% MIN_HEIGHT %%}}!,
        show: false,
        backgroundColor: '#!{{%% BG_COLOR_RGB %%}}!',
        icon: path.join(__dirname, 'icons/icon.png'),
        autoHideMenuBar: !{{%% ALLOW_MENU_BAR %%}}!,
        webPreferences: {
            devTools: debug, // DON'T FORGET TO TURN OFF THE DAMN DEVTOOLS!
            nodeIntegration: true,
            contextIsolation: false,
            webviewTag: true
        }
    });

    if (!( !{{%% ALLOW_MENU_BAR %%}}! )) {
        win.removeMenu();
    }

    if (!( !{{%% ALLOW_ALL_HOTKEYS %%}}! )) {
        let beforeInputEvent = (event, input) => {
            let isBlocked = false;

            if ((input.code === 'F5' && !( !{{%% ALLOW_F5_HOTKEY %%}}! )) || (input.code === 'F11' && !( !{{%% ALLOW_F11_HOTKEY %%}}! )) || (input.code === 'F12' && !( !{{%% ALLOW_F12_HOTKEY %%}}! ))) {
                isBlocked = true;
            }

            const ctrlOrCmd = input.control || input.meta
            if (ctrlOrCmd) {
                isBlocked = (input.code === 'KeyR' && !( !{{%% ALLOW_CTRL_R_HOTKEY %%}}! ) ) ||
                    (input.code === 'KeyW' && !( !{{%% ALLOW_CTRL_W_HOTKEY %%}}! ) ) ||
                    (input.code === 'KeyQ' && !( !{{%% ALLOW_CTRL_Q_HOTKEY %%}}! ) ) ||
                    (input.code === 'KeyM' && !( !{{%% ALLOW_CTRL_M_HOTKEY %%}}! ) )
            }

            if (isBlocked) {
                event.preventDefault();
            }
        }

        win.webContents.on('did-attach-webview', (event, webContents) => {
            webContents.on('before-input-event', beforeInputEvent);
        });

        win.webContents.on('before-input-event', beforeInputEvent);
    }

    win.once('ready-to-show', () => {
        if (fullscreen) {
            win.setFullScreen(true);
        } else {
            win.show();
        }
    });

    win.loadFile(path.join(__dirname, 'main.html'))

    if (debug) win.openDevTools();
}

ipcMain.on('quit-app', () => {
    app.quit();
})

app.whenReady().then(createWindow);