package com.KAMKEAPP.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class DeepLinkController {

    @Value("${public.base-url:https://admin.kamke.in/KAMKEAPP}")
    private String baseUrl;

    @GetMapping("/r/{code}")
    @ResponseBody
    public ResponseEntity<String> handleReferralRedirect(@PathVariable String code) {
        String sanitizedCode = code != null ? code.trim().toUpperCase() : "";
        String appSchemeUri = "kamke://partner?code=" + sanitizedCode;
        String webFallbackUri = baseUrl + "/login?ref=" + sanitizedCode;

        // Rich HTML landing page with immediate deep link intent attempt and fallback button
        String html = "<!DOCTYPE html>\n" +
                "<html lang=\"en\">\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n" +
                "    <title>Kamke Partner Invitation - " + sanitizedCode + "</title>\n" +
                "    <style>\n" +
                "        body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; background: #0b0f19; color: #f8fafc; display: flex; align-items: center; justify-content: center; min-height: 100vh; margin: 0; padding: 20px; box-sizing: border-box; }\n" +
                "        .card { background: #1e293b; border: 1px solid #334155; border-radius: 16px; padding: 32px; max-width: 440px; width: 100%; text-align: center; box-shadow: 0 20px 25px -5px rgba(0,0,0,0.5); }\n" +
                "        .code-box { background: rgba(99,102,241,0.15); border: 2px dashed #6366f1; border-radius: 12px; padding: 14px; margin: 20px 0; font-size: 26px; font-weight: 800; letter-spacing: 3px; color: #818cf8; }\n" +
                "        .btn { display: block; width: 100%; padding: 14px; background: linear-gradient(135deg, #4f46e5, #6366f1); color: #fff; text-decoration: none; border-radius: 10px; font-weight: 600; font-size: 16px; border: none; cursor: pointer; margin-top: 12px; }\n" +
                "        .btn-secondary { background: #334155; color: #94a3b8; margin-top: 8px; }\n" +
                "        p { color: #94a3b8; font-size: 14px; line-height: 1.5; }\n" +
                "    </style>\n" +
                "    <script>\n" +
                "        window.onload = function() {\n" +
                "            window.location.href = '" + appSchemeUri + "';\n" +
                "            setTimeout(function() {\n" +
                "                var btn = document.getElementById('webBtn');\n" +
                "                if (btn) btn.style.display = 'block';\n" +
                "            }, 2500);\n" +
                "        };\n" +
                "    </script>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"card\">\n" +
                "        <h2 style=\"margin:0 0 8px 0;\">Kamke Partner Referral</h2>\n" +
                "        <p>You have been invited to join the Kamke Service Provider network!</p>\n" +
                "        <div class=\"code-box\">" + sanitizedCode + "</div>\n" +
                "        <p>Opening Kamke App...</p>\n" +
                "        <a href=\"" + appSchemeUri + "\" class=\"btn\">Open in Kamke App</a>\n" +
                "        <a href=\"" + webFallbackUri + "\" id=\"webBtn\" class=\"btn btn-secondary\" style=\"display:none;\">Continue on Web</a>\n" +
                "    </div>\n" +
                "</body>\n" +
                "</html>";

        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.CONTENT_TYPE, "text/html; charset=UTF-8");
        return new ResponseEntity<>(html, headers, HttpStatus.OK);
    }
}
