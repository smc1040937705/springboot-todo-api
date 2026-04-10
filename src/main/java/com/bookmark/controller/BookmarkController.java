package com.bookmark.controller;

import com.bookmark.common.ApiResponse;
import com.bookmark.dto.BookmarkCreateRequest;
import com.bookmark.dto.BookmarkUpdateRequest;
import com.bookmark.dto.CategoryStats;
import com.bookmark.entity.Bookmark;
import com.bookmark.service.BookmarkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookmarks")
@RequiredArgsConstructor
public class BookmarkController {
    
    private final BookmarkService bookmarkService;
    
    @PostMapping
    public ResponseEntity<ApiResponse<Bookmark>> createBookmark(@Valid @RequestBody BookmarkCreateRequest request) {
        Bookmark bookmark = bookmarkService.createBookmark(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("创建成功", bookmark));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Bookmark>> getBookmark(@PathVariable Long id) {
        Bookmark bookmark = bookmarkService.getBookmarkById(id);
        return ResponseEntity.ok(ApiResponse.success(bookmark));
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<Page<Bookmark>>> searchBookmarks(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("asc") 
                ? Sort.by(sortBy).ascending() 
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Bookmark> bookmarks = bookmarkService.searchBookmarks(category, keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success(bookmarks));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Bookmark>> updateBookmark(
            @PathVariable Long id, 
            @Valid @RequestBody BookmarkUpdateRequest request) {
        Bookmark bookmark = bookmarkService.updateBookmark(id, request);
        return ResponseEntity.ok(ApiResponse.success("更新成功", bookmark));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBookmark(@PathVariable Long id) {
        bookmarkService.deleteBookmark(id);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }
    
    @GetMapping("/stats/categories")
    public ResponseEntity<ApiResponse<List<CategoryStats>>> getCategoryStats() {
        List<CategoryStats> stats = bookmarkService.getCategoryStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
