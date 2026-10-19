package com.gabrielpanucci.lifeguard.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/logout")
public class LogoutController {

    @PostMapping
    public void sair(HttpServletResponse resposta) {
        ResponseCookie cookie = ResponseCookie.from("token", "").httpOnly(true).path("/").secure(true).sameSite("Lax").maxAge(0).build();
        resposta.addHeader("Set-Cookie", cookie.toString());
    }
}
