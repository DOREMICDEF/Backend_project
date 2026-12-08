package com.gamecommunity.board.repository;

import com.gamecommunity.post.entity.GamePost;
import com.gamecommunity.post.entity.PostCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;

/** Board-scoped queries implemented by the application's post repository. */
public interface BoardPostQueries {
    @EntityGraph(attributePaths = {"game", "author"})
    @Query("""
        select p from GamePost p where p.game.id = :gameId
          and (:category is null or p.category = :category)
          and (:pattern is null or lower(p.title) like :pattern escape '!'
               or lower(p.body) like :pattern escape '!')
        order by p.createdAt desc, p.id desc
        """)
    Page<GamePost> board(long gameId, PostCategory category, String pattern, Pageable pageable);
}
