package org.example.uberclone.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MeController {
    @GetMapping("/users/me")
    public String me(Authentication auth) {
        return auth.getName();
    }
}