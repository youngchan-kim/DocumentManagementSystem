package com.youngchan.documentmanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

/*    @GetMapping("/example")
    public String example() {
        //prefix와 suffix가 템플릿을 찾는 데 사용
        return "example";
    }*/

    @GetMapping("/login")
    public String loginPage()
    {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage()
    {
        return "auth/register";
    }
}
