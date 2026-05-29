package com.itheima.ball.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class PageController {
    @RequestMapping("/")
    public String index() {
        return "index";
    }

    @RequestMapping("/index")
    public String mainPage() {
        return "index";
    }

    @RequestMapping("/login")
    public String login() {
        return "login";
    }

    @RequestMapping("/courts")
    public String courtsPage() {
        return "court";
    }

    @RequestMapping("/bookings")
    public String bookingsPage() {
        return "booking";
    }
    
    @RequestMapping("/stringing-admin")
    public String stringingAdmin() {
        return "stringing-admin";
    }
    
    @RequestMapping("/coaches-admin")
    public String coachesAdmin() {
        return "coaches-admin";
    }
}