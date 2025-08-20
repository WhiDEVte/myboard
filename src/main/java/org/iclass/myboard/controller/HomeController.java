package org.iclass.myboard.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // 루트("/")에서 템플릿 index.html 렌더링
    @GetMapping("/")
    public String home() {
        return "index"; // -> src/main/resources/templates/index.html
    }
}
