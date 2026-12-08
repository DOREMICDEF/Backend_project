package com.gamecommunity.post.repository;

import com.gamecommunity.board.repository.BoardPostQueries;
import com.gamecommunity.common.exception.ResourceErrors;
import com.gamecommunity.post.entity.GamePost;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;

public interface PostRepository extends JpaRepository<GamePost, Long>, BoardPostQueries {
    @EntityGraph(attributePaths = {"game", "author"})
    @Query(value = """
        select p from GamePost p where p.createdAt >= :since
        order by (p.views + 3 * p.likeCount) desc, p.createdAt desc, p.id desc
        """, countQuery = "select count(p) from GamePost p where p.createdAt >= :since")
    Page<GamePost> popular(Instant since, Pageable pageable);

    @EntityGraph(attributePaths = {"game", "author"})
    Page<GamePost> findByAuthor_IdOrderByCreatedAtDescIdDesc(Long authorId, Pageable pageable);

    @EntityGraph(attributePaths = {"game", "author"})
    Page<GamePost> findAllByOrderByCreatedAtDescIdDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"game", "author"})
    @Query("select p from GamePost p where p.id = :id")
    Optional<GamePost> readPost(long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from GamePost p where p.id = :id")
    Optional<GamePost> lockPost(long id);

    default GamePost lockExisting(long id) {
        return lockPost(id).orElseThrow(() -> ResourceErrors.notFound("게시글"));
    }

    @Modifying
    @Query("update GamePost p set p.views = p.views + 1 where p.id = :id")
    int incrementViews(long id);
}
