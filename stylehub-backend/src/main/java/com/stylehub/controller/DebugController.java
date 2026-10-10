package com.stylehub.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * Temporary debug endpoint — DELETE this after fixing the 403 issue.
 */
@RestController
@RequestMapping("/api/debug")
public class DebugController {

    @GetMapping("/me")
    public Map<String, Object> whoAmI() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        Map<String, Object> info = new HashMap<>();

        if (auth == null || !auth.isAuthenticated()) {
            info.put("authenticated", false);
            return info;
        }

        info.put("authenticated", true);
        info.put("principal", auth.getName());
        info.put("authorities", auth.getAuthorities()
                .stream()
                .map(a -> a.getAuthority())
                .collect(Collectors.toList()));

        return info;
    }

}
