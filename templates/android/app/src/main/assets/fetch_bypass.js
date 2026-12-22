(function() {
const original_fetch = window.fetch.bind(window);

function resolveFetchURL(input) {
    let url;

    if (input instanceof Request) {
        url = input.url;
    } else if (input instanceof URL) {
        url = input.href;
    } else {
        url = input;
    }

    return new URL(url, document.baseURI);
}

const android_asset_url = "/android_asset/";

window.fetch = async function(input, opts) {
    const resolvedUrl = resolveFetchURL(input);

    if (resolvedUrl.protocol == "file:" && resolvedUrl.pathname.startsWith(android_asset_url)) {
        const path = decodeURIComponent(resolvedUrl.pathname.substring(android_asset_url.length));
        const base64content = jwp_assets.readAssetBinary(path);

        if (base64content == null) {
            return new Response(null, {
                status: 404,
                statusText: "Not found"
            });
        }

        const binaryContent = atob(base64content);
        const binaryArray = Uint8Array.from(binaryContent, char => char.charCodeAt(0));

        return new Response(binaryArray, {
            status: 200
        });
    }

    return original_fetch(input, opts);
}
})();
