package com.gamecommunity.post.controller;

import com.gamecommunity.post.dto.PostInput;
import com.gamecommunity.post.dto.PostPage;
import com.gamecommunity.post.dto.PostView;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.HttpStatus;
import com.gamecommunity.post.service.PostService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class PostController {
    private final PostService service;

    public PostController(PostService service) {
        this.service = service;
    }

    @GetMapping("/posts/popular")
    public PostPage popular(@RequestParam(defaultValue = "0") int page) { return service.popular(page); }

    @GetMapping("/me/posts")
    public PostPage mine(Principal principal, @RequestParam(defaultValue = "0") int page) {
        return service.mine(principal, page);
    }

    @GetMapping("/posts/{id}")
    public PostView detail(@PathVariable long id, Principal principal) { return service.detail(id, principal); }

    @PostMapping("/posts/{id}/view")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void recordView(@PathVariable long id) { service.recordView(id); }

    @PostMapping("/games/{gameId}/posts")
    @ResponseStatus(HttpStatus.CREATED)
    public PostView create(@PathVariable long gameId, @Valid @RequestBody PostInput input, Principal principal) {
        return service.create(gameId, input, principal);
    }

    @PutMapping("/posts/{id}")
    public PostView edit(@PathVariable long id, @Valid @RequestBody PostInput input, Principal principal) {
        return service.edit(id, input, principal);
    }

    @DeleteMapping("/posts/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable long id, Principal principal) { service.remove(id, principal); }
}
