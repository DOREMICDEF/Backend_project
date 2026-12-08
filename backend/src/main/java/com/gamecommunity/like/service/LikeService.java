package com.gamecommunity.like.service;

import com.gamecommunity.like.entity.PostLike;
import com.gamecommunity.like.repository.LikeRepository;
import com.gamecommunity.member.entity.AppUser;
import com.gamecommunity.member.service.MemberService;
import com.gamecommunity.post.entity.GamePost;
import com.gamecommunity.post.repository.PostRepository;
import java.security.Principal;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LikeService {
    private final LikeRepository likes;
    private final PostRepository posts;
    private final MemberService members;

    public LikeService(LikeRepository likes, PostRepository posts, MemberService members) {
        this.likes = likes;
        this.posts = posts;
        this.members = members;
    }

    @Transactional
    public void setLike(long id, boolean desired, Principal principal) {
        // Lock before looking up the membership so duplicate requests cannot change the count twice.
        GamePost post = posts.lockExisting(id);
        AppUser user = members.currentUser(principal);
        Optional<PostLike> like = likes.findByPost_IdAndUser_Id(id, user.getId());
        if (desired && like.isEmpty()) {
            likes.save(new PostLike(post, user));
            post.recordLike();
        } else if (!desired && like.isPresent()) {
            likes.delete(like.get());
            post.withdrawLike();
        }
    }
}
