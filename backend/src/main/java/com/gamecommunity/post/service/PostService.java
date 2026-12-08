package com.gamecommunity.post.service;

import com.gamecommunity.common.exception.ResourceErrors;
import com.gamecommunity.common.security.ContentPermissions;
import com.gamecommunity.game.entity.Game;
import com.gamecommunity.game.repository.GameRepository;
import com.gamecommunity.like.repository.LikeRepository;
import com.gamecommunity.member.service.MemberService;
import com.gamecommunity.post.dto.PostInput;
import com.gamecommunity.post.dto.PostPage;
import com.gamecommunity.post.dto.PostView;
import com.gamecommunity.post.entity.GamePost;
import com.gamecommunity.post.repository.PostRepository;
import java.security.Principal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PostService {
    private final PostRepository posts;
    private final GameRepository games;
    private final LikeRepository likes;
    private final MemberService members;

    public PostService(PostRepository posts, GameRepository games, LikeRepository likes, MemberService members) {
        this.posts = posts;
        this.games = games;
        this.likes = likes;
        this.members = members;
    }

    public PostPage popular(int page) {
        Instant since = Instant.now().minus(7, ChronoUnit.DAYS);
        return PostPage.from(posts.popular(since, PostPage.request(page)));
    }

    public PostPage mine(Principal principal, int page) {
        return PostPage.from(posts.findByAuthor_IdOrderByCreatedAtDescIdDesc(members.currentUser(principal).getId(), PostPage.request(page)));
    }

    public PostView detail(long id, Principal principal) {
        GamePost post = posts.readPost(id).orElseThrow(() -> ResourceErrors.notFound("게시글"));
        return PostView.from(post, likedBy(id, principal));
    }

    @Transactional
    public void recordView(long id) {
        if (posts.incrementViews(id) == 0) throw ResourceErrors.notFound("게시글");
    }

    @Transactional
    public PostView create(long gameId, PostInput input, Principal principal) {
        Game game = games.findById(gameId).orElseThrow(() -> ResourceErrors.notFound("게임 게시판"));
        var post = new GamePost(game, members.currentUser(principal), input.category(), input.title(), input.body());
        return PostView.from(posts.save(post), false);
    }

    @Transactional
    public PostView edit(long id, PostInput input, Principal principal) {
        GamePost post = posts.lockExisting(id);
        ContentPermissions.requireAuthor(post.getAuthor(), members.currentUser(principal));
        post.edit(input.category(), input.title(), input.body());
        return PostView.from(post, likedBy(id, principal));
    }

    @Transactional
    public void remove(long id, Principal principal) {
        GamePost post = posts.lockExisting(id);
        ContentPermissions.requireDeletePermission(post.getAuthor(), members.currentUser(principal));
        // Both dependent tables reference posts with ON DELETE CASCADE.
        posts.delete(post);
    }

    private boolean likedBy(long id, Principal principal) {
        return principal != null && likes.existsByPost_IdAndUser_Email(id, principal.getName());
    }
}
