package com.gamecommunity.comment.service;

import com.gamecommunity.comment.dto.CommentInput;
import com.gamecommunity.comment.dto.CommentView;
import com.gamecommunity.comment.entity.PostComment;
import com.gamecommunity.comment.repository.CommentRepository;
import com.gamecommunity.common.exception.ResourceErrors;
import com.gamecommunity.common.security.ContentPermissions;
import com.gamecommunity.member.service.MemberService;
import com.gamecommunity.post.entity.GamePost;
import com.gamecommunity.post.repository.PostRepository;
import java.security.Principal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CommentService {
    private final CommentRepository comments;
    private final PostRepository posts;
    private final MemberService members;

    public CommentService(CommentRepository comments, PostRepository posts, MemberService members) {
        this.comments = comments;
        this.posts = posts;
        this.members = members;
    }

    public List<CommentView> listComments(long postId) {
        if (!posts.existsById(postId)) throw ResourceErrors.notFound("게시글");
        return comments.findByPost_IdOrderByCreatedAtAscIdAsc(postId).stream()
            .map(CommentView::from).toList();
    }

    @Transactional
    public CommentView comment(long postId, CommentInput input, Principal principal) {
        GamePost post = posts.lockExisting(postId);
        var comment = new PostComment(post, members.currentUser(principal), input.body());
        return CommentView.from(comments.save(comment));
    }

    @Transactional
    public CommentView editComment(long id, CommentInput input, Principal principal) {
        PostComment comment = lockComment(id);
        ContentPermissions.requireAuthor(comment.getAuthor(), members.currentUser(principal));
        comment.edit(input.body());
        return CommentView.from(comment);
    }

    @Transactional
    public void removeComment(long id, Principal principal) {
        PostComment comment = lockComment(id);
        ContentPermissions.requireDeletePermission(comment.getAuthor(), members.currentUser(principal));
        comments.delete(comment);
    }

    private PostComment lockComment(long id) {
        return comments.lockComment(id).orElseThrow(() -> ResourceErrors.notFound("댓글"));
    }
}
