package com.example.bookmark.controller;

import com.example.bookmark.common.ApiResponse;
import com.example.bookmark.dto.BookmarkDTO;
import com.example.bookmark.dto.CategoryStatsDTO;
import com.example.bookmark.service.BookmarkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookmarks")
@RequiredArgsConstructor
public class BookmarkController {

    private final BookmarkService bookmarkService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<BookmarkDTO> createBookmark(@Valid @RequestBody BookmarkDTO bookmarkDTO) {
        BookmarkDTO created = bookmarkService.createBookmark(bookmarkDTO);
        return ApiResponse.success(created);
    }

    @GetMapping
    public ApiResponse<List<BookmarkDTO>> getAllBookmarks() {
        List<BookmarkDTO> bookmarks = bookmarkService.getAllBookmarks();
        return ApiResponse.success(bookmarks);
    }

    @GetMapping("/{id}")
    public ApiResponse<BookmarkDTO> getBookmarkById(@PathVariable Long id) {
        BookmarkDTO bookmark = bookmarkService.getBookmarkById(id);
        return ApiResponse.success(bookmark);
    }

    @PutMapping("/{id}")
    public ApiResponse<BookmarkDTO> updateBookmark(
            @PathVariable Long id,
            @Valid @RequestBody BookmarkDTO bookmarkDTO) {
        BookmarkDTO updated = bookmarkService.updateBookmark(id, bookmarkDTO);
        return ApiResponse.success(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ApiResponse<Void> deleteBookmark(@PathVariable Long id) {
        bookmarkService.deleteBookmark(id);
        return ApiResponse.success();
    }

    @GetMapping("/search")
    public ApiResponse<List<BookmarkDTO>> searchBookmarks(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword) {
        List<BookmarkDTO> bookmarks = bookmarkService.searchBookmarks(category, keyword);
        return ApiResponse.success(bookmarks);
    }

    @GetMapping("/stats/category")
    public ApiResponse<List<CategoryStatsDTO>> getCategoryStats() {
        List<CategoryStatsDTO> stats = bookmarkService.getCategoryStats();
        return ApiResponse.success(stats);
    }
}
