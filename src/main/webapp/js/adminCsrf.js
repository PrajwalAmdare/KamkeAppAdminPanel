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

    let loadCsrfToken = null;
    if (window.fetch) {
        const originalFetch = window.fetch.bind(window);
        let csrfTokenPromise = null;

        loadCsrfToken = function () {
            if (!csrfTokenPromise) {
                const csrfPath = window.location.pathname.startsWith("/KAMKEAPP/")
                    || window.location.pathname === "/KAMKEAPP"
                    ? "/KAMKEAPP/api/auth/csrf"
                    : "/api/auth/csrf";
                const csrfUrl = new URL(csrfPath, window.location.origin);
                csrfTokenPromise = originalFetch(csrfUrl, { credentials: "same-origin" })
                    .then(response => {
                        if (!response.ok) {
                            throw new Error(`CSRF bootstrap failed with HTTP ${response.status}`);
                        }
                        return response.json();
                    })
                    .then(data => {
                        const token = readCsrfToken() || data.token;
                        if (!token) {
                            throw new Error("CSRF bootstrap returned no token");
                        }
                        csrfTokenPromise = null;
                        return token;
                    })
                    .catch(error => {
                        csrfTokenPromise = null;
                        throw error;
                    });
            }
            return csrfTokenPromise;
        };

        window.fetch = function (input, init) {
            const request = new Request(input, init || {});
            const headers = new Headers(request.headers);
            if (needsCsrf(request.url, request.method, headers)) {
                const token = readCsrfToken();
                if (token) {
                    headers.set("X-XSRF-TOKEN", token);
                    return originalFetch(new Request(request, { headers }));
                }
                return loadCsrfToken().then(token => {
                    headers.set("X-XSRF-TOKEN", token);
                    return originalFetch(new Request(request, { headers }));
                });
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
                return originalSend.apply(this, arguments);
            }
            const xhr = this;
            const sendArguments = arguments;
            const loadToken = loadCsrfToken;
            if (loadToken) {
                loadToken().then(token => {
                    originalSetRequestHeader.call(xhr, "X-XSRF-TOKEN", token);
                    originalSend.apply(xhr, sendArguments);
                }).catch(error => {
                    console.error("Could not initialize the admin CSRF token.", error);
                    originalSend.apply(xhr, sendArguments);
                });
                return;
            }
        }
        return originalSend.apply(this, arguments);
    };
})();