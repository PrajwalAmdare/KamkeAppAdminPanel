/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.servlet.http.HttpServletRequest
 */
package com.KAMKEAPP.util;

import javax.servlet.http.HttpServletRequest;

public class UrlUtils {
    public static String getBaseImagePath(HttpServletRequest request) {
        String url = request.getRequestURL().toString();
        String base = url.split("/api/")[0];
        return base + "/images";
    }
}

