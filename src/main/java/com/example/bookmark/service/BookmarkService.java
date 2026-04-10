package com.example.bookmark.service;

import com.example.bookmark.dto.BookmarkDTO;
import com.example.bookmark.dto.CategoryStatsDTO;
import com.example.bookmark.entity.Bookmark;
import com.example.bookmark.exception.BookmarkNotFoundException;
import com.example.bookmark.exception.DuplicateUrlException;
import com.example.bookmark.repository.BookmarkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookmarkService {

    private final BookmarkRepository bookmarkRepository;

    private static final String DEFAULT_CATEGORY = "未分类";

    @Transactional
    public BookmarkDTO createBookmark(BookmarkDTO bookmarkDTO) {
        if (bookmarkRepository.existsByUrl(bookmarkDTO.getUrl())) {
            throw new DuplicateUrlException("该 URL 已存在: " + bookmarkDTO.getUrl());
        }

        Bookmark bookmark = convertToEntity(bookmarkDTO);
        Bookmark savedBookmark = bookmarkRepository.save(bookmark);
        return convertToDTO(savedBookmark);
    }

    @Transactional(readOnly = true)
    public List<BookmarkDTO> getAllBookmarks() {
        return bookmarkRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BookmarkDTO getBookmarkById(Long id) {
        Bookmark bookmark = bookmarkRepository.findById(id)
                .orElseThrow(() -> new BookmarkNotFoundException("书签不存在: " + id));
        return convertToDTO(bookmark);
    }

    @Transactional
    public BookmarkDTO updateBookmark(Long id, BookmarkDTO bookmarkDTO) {
        Bookmark existingBookmark = bookmarkRepository.findById(id)
                .orElseThrow(() -> new BookmarkNotFoundException("书签不存在: " + id));

        bookmarkRepository.findByUrl(bookmarkDTO.getUrl())
                .ifPresent(bookmark -> {
                    if (!bookmark.getId().equals(id)) {
                        throw new DuplicateUrlException("该 URL 已被其他书签使用: " + bookmarkDTO.getUrl());
                    }
                });

        existingBookmark.setUrl(bookmarkDTO.getUrl());
        existingBookmark.setTitle(bookmarkDTO.getTitle());
        existingBookmark.setCategory(normalizeCategory(bookmarkDTO.getCategory()));
        existingBookmark.setRemark(bookmarkDTO.getRemark());

        Bookmark updatedBookmark = bookmarkRepository.save(existingBookmark);
        return convertToDTO(updatedBookmark);
    }

    @Transactional
    public void deleteBookmark(Long id) {
        if (!bookmarkRepository.existsById(id)) {
            throw new BookmarkNotFoundException("书签不存在: " + id);
        }
        bookmarkRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<BookmarkDTO> searchBookmarks(String category, String keyword) {
        // 只有 category 为 null 时才表示不筛选分类
        // 空字符串应归一化为"未分类"进行精确查询
        String normalizedCategory = category;
        if (category != null) {
            normalizedCategory = normalizeCategory(category);
        }
        String searchKeyword = (keyword == null || keyword.trim().isEmpty()) ? null : keyword.trim();

        return bookmarkRepository.findByCategoryAndKeyword(normalizedCategory, searchKeyword)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CategoryStatsDTO> getCategoryStats() {
        List<Object[]> results = bookmarkRepository.countByCategory();
        return results.stream()
                .map(result -> new CategoryStatsDTO(
                        (String) result[0],
                        (Long) result[1]
                ))
                .collect(Collectors.toList());
    }

    private Bookmark convertToEntity(BookmarkDTO dto) {
        return Bookmark.builder()
                .id(dto.getId())
                .url(dto.getUrl())
                .title(dto.getTitle())
                .category(normalizeCategory(dto.getCategory()))
                .remark(dto.getRemark())
                .build();
    }

    private BookmarkDTO convertToDTO(Bookmark entity) {
        return BookmarkDTO.builder()
                .id(entity.getId())
                .url(entity.getUrl())
                .title(entity.getTitle())
                .category(entity.getCategory())
                .remark(entity.getRemark())
                .build();
    }

    private String normalizeCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            return DEFAULT_CATEGORY;
        }
        return category.trim();
    }
}
