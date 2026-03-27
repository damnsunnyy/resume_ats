// package com.ats.ats.controller;



// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.RestController;

// @RestController
// public class HomeController {

//     @GetMapping("/")
//     public String home() {
//         return "ATS Resume System is running successfully!";
//     }
// }

package com.ats.ats.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "index";
    }
}

