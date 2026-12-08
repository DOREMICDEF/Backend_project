package com.gamecommunity.like.controller;

import java.security.Principal;
import org.springframework.http.HttpStatus;
import com.gamecommunity.like.service.LikeService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class LikeController {
    private final LikeService service;

    public LikeController(LikeService service) {
        this.service = service;
    }

    @PutMapping("/posts/{id}/like")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void like(@PathVariable long id, Principal principal) { service.setLike(id, true, principal); }

    @DeleteMapping("/posts/{id}/like")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlike(@PathVariable long id, Principal principal) { service.setLike(id, false, principal); }
}
