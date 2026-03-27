package com.ats.ats.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class UserController {

    @GetMapping("/user/upload")
    public String userUpload() {
        return "upload-resume"; // upload-resume.html
    }
}
