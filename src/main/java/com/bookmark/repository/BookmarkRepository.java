package com.bookmark.repository;

import com.bookmark.entity.Bookmark;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
    
    Page<Bookmark> findByCategory(String category, Pageable pageable);
    
    @Query("SELECT b FROM Bookmark b WHERE " +
           "(:category IS NULL OR b.category = :category) AND " +
           "(:keyword IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Bookmark> findByCategoryAndKeyword(@Param("category") String category, 
                                            @Param("keyword") String keyword, 
                                            Pageable pageable);
    
    @Query("SELECT b.category as category, COUNT(b) as count FROM Bookmark b GROUP BY b.category")
    List<CategoryCount> countByCategory();
    
    interface CategoryCount {
        String getCategory();
        Long getCount();
    }
}
