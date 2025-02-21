package com.KAMKEAPP.controller;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public")
public class JspViewController {

    @GetMapping("/")
    public String getIndex() {
        return "index"; // This will resolve to /WEB-INF/jsp/index.jsp
    }

}
