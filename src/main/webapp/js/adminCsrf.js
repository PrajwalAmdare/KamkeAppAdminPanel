(function () {
    const unsafeMethods = new Set(["POST", "PUT", "PATCH", "DELETE"]);

    function readCsrfToken() {
        const cookie = document.cookie.split(";").map(value => value.trim())
            .find(value => value.startsWith("XSRF-TOKEN="));
        return cookie ? decodeURIComponent(cookie.substring("XSRF-TOKEN=".length)) : null;
    }

    function needsCsrf(url, method, headers) {
        const requestUrl = new URL(url, window.location.href);
        return requestUrl.origin === window.location.origin
            && requestUrl.pathname.includes("/api/admin/")
            && unsafeMethods.has(method.toUpperCase())
            && !headers.has("Authorization");
    }

    if (window.fetch) {
        const originalFetch = window.fetch.bind(window);
        window.fetch = function (input, init) {
            const request = new Request(input, init || {});
            const headers = new Headers(request.headers);
            if (needsCsrf(request.url, request.method, headers)) {
                const token = readCsrfToken();
                if (token) {
                    headers.set("X-XSRF-TOKEN", token);
                }
            }
            return originalFetch(new Request(request, { headers }));
        };
    }

    const xhrPrototype = XMLHttpRequest.prototype;
    const originalOpen = xhrPrototype.open;
    const originalSetRequestHeader = xhrPrototype.setRequestHeader;
    const originalSend = xhrPrototype.send;

    xhrPrototype.open = function (method, url) {
        this.__adminCsrfRequest = {
            method: String(method || "GET"),
            url: String(url),
            hasAuthorization: false,
            hasCsrfHeader: false
        };
        return originalOpen.apply(this, arguments);
    };

    xhrPrototype.setRequestHeader = function (name, value) {
        if (this.__adminCsrfRequest) {
            const normalizedName = String(name).toLowerCase();
            if (normalizedName === "authorization") {
                this.__adminCsrfRequest.hasAuthorization = true;
            } else if (normalizedName === "x-xsrf-token") {
                this.__adminCsrfRequest.hasCsrfHeader = true;
            }
        }
        return originalSetRequestHeader.apply(this, arguments);
    };

    xhrPrototype.send = function () {
        const request = this.__adminCsrfRequest;
        if (request && !request.hasAuthorization && !request.hasCsrfHeader
                && needsCsrf(request.url, request.method, new Headers())) {
            const token = readCsrfToken();
            if (token) {
                originalSetRequestHeader.call(this, "X-XSRF-TOKEN", token);
            }
        }
        return originalSend.apply(this, arguments);
    };
})();