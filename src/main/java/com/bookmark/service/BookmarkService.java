package com.bookmark.service;

import com.bookmark.dto.BookmarkCreateRequest;
import com.bookmark.dto.BookmarkUpdateRequest;
import com.bookmark.dto.CategoryStats;
import com.bookmark.entity.Bookmark;
import com.bookmark.exception.BusinessException;
import com.bookmark.repository.BookmarkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookmarkService {
    
    private static final String DEFAULT_CATEGORY = "未分类";
    
    private final BookmarkRepository bookmarkRepository;
    
    @Transactional
    public Bookmark createBookmark(BookmarkCreateRequest request) {
        if (bookmarkRepository.existsByUrl(request.getUrl())) {
            throw new BusinessException(409, "该URL已存在");
        }
        
        Bookmark bookmark = new Bookmark();
        bookmark.setUrl(request.getUrl());
        bookmark.setTitle(request.getTitle());
        bookmark.setCategory(normalizeCategory(request.getCategory()));
        bookmark.setNote(request.getNote());
        
        return bookmarkRepository.save(bookmark);
    }
    
    @Transactional
    public Bookmark updateBookmark(Long id, BookmarkUpdateRequest request) {
        Bookmark bookmark = getBookmarkById(id);
        
        if (request.getUrl() != null && !request.getUrl().equals(bookmark.getUrl())) {
            if (bookmarkRepository.existsByUrl(request.getUrl())) {
                throw new BusinessException(409, "该URL已存在");
            }
            bookmark.setUrl(request.getUrl());
        }
        
        if (request.getTitle() != null) {
            bookmark.setTitle(request.getTitle());
        }
        if (request.getCategory() != null) {
            bookmark.setCategory(normalizeCategory(request.getCategory()));
        }
        if (request.getNote() != null) {
            bookmark.setNote(request.getNote());
        }
        
        return bookmarkRepository.save(bookmark);
    }
    
    @Transactional
    public void deleteBookmark(Long id) {
        Bookmark bookmark = getBookmarkById(id);
        bookmarkRepository.delete(bookmark);
    }
    
    public Bookmark getBookmarkById(Long id) {
        return bookmarkRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "书签不存在"));
    }
    
    public Page<Bookmark> getAllBookmarks(Pageable pageable) {
        return bookmarkRepository.findAll(pageable);
    }
    
    public Page<Bookmark> searchBookmarks(String category, String keyword, Pageable pageable) {
        String normalizedCategory = normalizeCategory(category);
        if (normalizedCategory.equals(DEFAULT_CATEGORY) && category != null && !category.trim().isEmpty()) {
            return bookmarkRepository.findByCategoryAndKeyword(normalizedCategory, keyword, pageable);
        }
        return bookmarkRepository.findByCategoryAndKeyword(
                category == null || category.trim().isEmpty() ? null : normalizedCategory, 
                keyword, 
                pageable);
    }
    
    public List<CategoryStats> getCategoryStats() {
        return bookmarkRepository.countByCategory().stream()
                .map(cc -> new CategoryStats(cc.getCategory(), cc.getCount()))
                .collect(Collectors.toList());
    }
    
    private String normalizeCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            return DEFAULT_CATEGORY;
        }
        return category.trim();
    }
}
