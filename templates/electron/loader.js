const path = require('path');
const { pathToFileURL } = require('url');

const disable_web_security = !{{%% DISABLE_WEB_SECURITY %%}}!;
const session_temp = !{{%% SESSION_TEMP %%}}!;
const node_integration = !{{%% NODE_INTEGRATION %%}}!;

function createWebView() {
    const webview = document.createElement("webview");
    let webpreferences = [];

    if (disable_web_security) {
        webpreferences.push("webSecurity=false");
        webpreferences.push("allowRunningInsecureContent=true");
    }

    if (session_temp) {
        webview.setAttribute("partition", "temp-session");
    } else {
        webview.setAttribute("partition", "persist:persist-session");
    }

    if (node_integration) {
        webview.setAttribute("nodeintegration", "");
        webpreferences.push("contextIsolation=false");
    }

    if (webpreferences.length > 0) {
        webview.setAttribute("webpreferences", webpreferences.join(", "));
    }

    const localFile = path.join(__dirname, "web_dir", "index.html");
    webview.src = pathToFileURL(localFile).href;

    document.body.appendChild(webview);
}

createWebView();
