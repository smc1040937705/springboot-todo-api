package com.example.bookmark.service;

import com.example.bookmark.dto.BookmarkDTO;
import com.example.bookmark.entity.Bookmark;
import com.example.bookmark.exception.BusinessException;
import com.example.bookmark.repository.BookmarkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookmarkService {

    private static final String DEFAULT_CATEGORY = "未分类";

    private final BookmarkRepository bookmarkRepository;

    public Bookmark create(BookmarkDTO dto) {
        if (bookmarkRepository.existsByUrl(dto.getUrl())) {
            throw new BusinessException(409, "URL 已存在");
        }
        String category = StringUtils.hasText(dto.getCategory()) ? dto.getCategory().trim() : DEFAULT_CATEGORY;
        Bookmark bookmark = Bookmark.builder()
                .url(dto.getUrl())
                .title(dto.getTitle())
                .category(category)
                .remark(dto.getRemark())
                .build();
        return bookmarkRepository.save(bookmark);
    }

    public Bookmark update(Long id, BookmarkDTO dto) {
        Bookmark bookmark = getById(id);
        if (!bookmark.getUrl().equals(dto.getUrl()) && bookmarkRepository.existsByUrl(dto.getUrl())) {
            throw new BusinessException(409, "URL 已存在");
        }
        String category = StringUtils.hasText(dto.getCategory()) ? dto.getCategory().trim() : DEFAULT_CATEGORY;
        bookmark.setUrl(dto.getUrl());
        bookmark.setTitle(dto.getTitle());
        bookmark.setCategory(category);
        bookmark.setRemark(dto.getRemark());
        return bookmarkRepository.save(bookmark);
    }

    public void delete(Long id) {
        if (!bookmarkRepository.existsById(id)) {
            throw new BusinessException(404, "书签不存在");
        }
        bookmarkRepository.deleteById(id);
    }

    public Bookmark getById(Long id) {
        return bookmarkRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "书签不存在"));
    }

    public List<Bookmark> getAll() {
        return bookmarkRepository.findAll();
    }

    public List<Bookmark> search(String category, String keyword) {
        boolean hasCategory = StringUtils.hasText(category);
        boolean hasKeyword = StringUtils.hasText(keyword);

        if (hasCategory && hasKeyword) {
            return bookmarkRepository.findByCategoryAndTitleContainingIgnoreCase(category, keyword);
        } else if (hasCategory) {
            return bookmarkRepository.findByCategory(category);
        } else if (hasKeyword) {
            return bookmarkRepository.findByTitleContainingIgnoreCase(keyword);
        } else {
            return bookmarkRepository.findAll();
        }
    }

    public List<Map<String, Object>> getCategoryStats() {
        return bookmarkRepository.countByCategory();
    }
}