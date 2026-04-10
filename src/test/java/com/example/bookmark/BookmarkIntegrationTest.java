package com.example.bookmark;

import com.example.bookmark.dto.BookmarkDTO;
import com.example.bookmark.entity.Bookmark;
import com.example.bookmark.repository.BookmarkRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BookmarkIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BookmarkRepository bookmarkRepository;

    @BeforeEach
    void setUp() {
        bookmarkRepository.deleteAll();
    }

    @Test
    void testDuplicateUrl_ShouldReturn409() throws Exception {
        BookmarkDTO dto = new BookmarkDTO();
        dto.setUrl("https://example.com");
        dto.setTitle("Example");
        dto.setCategory("学习");

        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409))
                .andExpect(jsonPath("$.message").value("URL 已存在"));
    }

    @Test
    void testCategoryFilterAndKeywordSearch() throws Exception {
        createBookmark("https://spring.io", "Spring Boot 教程", "学习", "Spring 框架");
        createBookmark("https://github.com", "GitHub 开源项目", "工具", "代码托管");
        createBookmark("https://spring.io/blog", "Spring 博客", "学习", "Spring 官方博客");

        mockMvc.perform(get("/api/bookmarks/search")
                        .param("category", "学习"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)));

        mockMvc.perform(get("/api/bookmarks/search")
                        .param("keyword", "Spring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)));

        mockMvc.perform(get("/api/bookmarks/search")
                        .param("category", "学习")
                        .param("keyword", "教程"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].title").value("Spring Boot 教程"));
    }

    @Test
    void testEmptyCategory_ShouldUseDefaultCategory() throws Exception {
        BookmarkDTO dto = new BookmarkDTO();
        dto.setUrl("https://example.com");
        dto.setTitle("Example");
        dto.setCategory("");

        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.category").value("未分类"));

        BookmarkDTO dto2 = new BookmarkDTO();
        dto2.setUrl("https://example2.com");
        dto2.setTitle("Example 2");

        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.category").value("未分类"));
    }

    @Test
    void testInvalidUrl_ShouldReturn400() throws Exception {
        BookmarkDTO dto = new BookmarkDTO();
        dto.setUrl("not-a-valid-url");
        dto.setTitle("Test");

        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("URL 格式不合法"));
    }

    private void createBookmark(String url, String title, String category, String remark) throws Exception {
        BookmarkDTO dto = new BookmarkDTO();
        dto.setUrl(url);
        dto.setTitle(title);
        dto.setCategory(category);
        dto.setRemark(remark);

        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated());
    }
}