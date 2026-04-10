package com.example.bookmark.controller;

import com.example.bookmark.common.Result;
import com.example.bookmark.dto.BookmarkDTO;
import com.example.bookmark.entity.Bookmark;
import com.example.bookmark.service.BookmarkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookmarks")
@RequiredArgsConstructor
public class BookmarkController {

    private final BookmarkService bookmarkService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Result<Bookmark> create(@Valid @RequestBody BookmarkDTO dto) {
        return Result.success(bookmarkService.create(dto));
    }

    @PutMapping("/{id}")
    public Result<Bookmark> update(@PathVariable Long id, @Valid @RequestBody BookmarkDTO dto) {
        return Result.success(bookmarkService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        bookmarkService.delete(id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<Bookmark> getById(@PathVariable Long id) {
        return Result.success(bookmarkService.getById(id));
    }

    @GetMapping
    public Result<List<Bookmark>> getAll() {
        return Result.success(bookmarkService.getAll());
    }

    @GetMapping("/search")
    public Result<List<Bookmark>> search(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword) {
        return Result.success(bookmarkService.search(category, keyword));
    }

    @GetMapping("/stats/category")
    public Result<List<Map<String, Object>>> getCategoryStats() {
        return Result.success(bookmarkService.getCategoryStats());
    }
}