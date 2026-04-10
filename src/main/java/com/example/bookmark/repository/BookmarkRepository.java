package com.example.bookmark.repository;

import com.example.bookmark.entity.Bookmark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {

    boolean existsByUrl(String url);

    List<Bookmark> findByCategory(String category);

    List<Bookmark> findByTitleContainingIgnoreCase(String keyword);

    List<Bookmark> findByCategoryAndTitleContainingIgnoreCase(String category, String keyword);

    @Query("SELECT b.category as category, COUNT(b) as count FROM Bookmark b GROUP BY b.category")
    List<Map<String, Object>> countByCategory();
}