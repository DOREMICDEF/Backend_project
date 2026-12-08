package com.gamecommunity.member.controller;

import com.gamecommunity.member.dto.*;
import com.gamecommunity.member.service.MemberService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final MemberService members;

    public AuthController(MemberService members) {
        this.members = members;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse register(@Valid @RequestBody RegisterRequest input) {
        return members.register(input);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest input) {
        return members.login(input);
    }

    @GetMapping("/me")
    public MemberResponse me(Principal principal) {
        return MemberResponse.from(members.currentUser(principal));
    }
}
