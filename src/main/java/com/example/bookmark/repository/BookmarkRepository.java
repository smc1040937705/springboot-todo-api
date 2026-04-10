package com.example.bookmark.repository;

import com.example.bookmark.entity.Bookmark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {

    Optional<Bookmark> findByUrl(String url);

    boolean existsByUrl(String url);

    List<Bookmark> findByCategory(String category);

    @Query("SELECT b FROM Bookmark b WHERE " +
           "(:category IS NULL OR b.category = :category) AND " +
           "(:keyword IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY b.createdAt DESC")
    List<Bookmark> findByCategoryAndKeyword(@Param("category") String category, @Param("keyword") String keyword);

    @Query("SELECT b.category, COUNT(b) FROM Bookmark b GROUP BY b.category")
    List<Object[]> countByCategory();
}
