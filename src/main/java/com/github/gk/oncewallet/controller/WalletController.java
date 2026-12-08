package com.github.gk.oncewallet.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WalletController {
    @GetMapping("/check")
    public String output() {
        return "Hi, it works!";
    }
}
