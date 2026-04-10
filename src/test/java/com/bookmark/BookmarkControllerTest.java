package com.bookmark;

import com.bookmark.dto.BookmarkCreateRequest;
import com.bookmark.dto.BookmarkUpdateRequest;
import com.bookmark.entity.Bookmark;
import com.bookmark.repository.BookmarkRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BookmarkControllerTest {
    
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
    @DisplayName("重复URL添加拦截 - 应返回409")
    void testDuplicateUrlShouldReturn409() throws Exception {
        BookmarkCreateRequest request = new BookmarkCreateRequest(
                "https://example.com",
                "Example Site",
                "技术",
                "Test note"
        );
        
        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(200));
        
        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409))
                .andExpect(jsonPath("$.message").value("该URL已存在"));
    }
    
    @Test
    @DisplayName("分类筛选结果正确")
    void testCategoryFilter() throws Exception {
        createBookmark("https://site1.com", "Site 1", "技术");
        createBookmark("https://site2.com", "Site 2", "技术");
        createBookmark("https://site3.com", "Site 3", "生活");
        
        mockMvc.perform(get("/api/bookmarks")
                        .param("category", "技术"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(2)))
                .andExpect(jsonPath("$.data.content[*].category", everyItem(is("技术"))));
    }
    
    @Test
    @DisplayName("关键词搜索结果正确")
    void testKeywordSearch() throws Exception {
        createBookmark("https://site1.com", "Spring Boot Tutorial", "技术");
        createBookmark("https://site2.com", "Java Programming", "技术");
        createBookmark("https://site3.com", "Python Guide", "技术");
        
        mockMvc.perform(get("/api/bookmarks")
                        .param("keyword", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].title").value("Java Programming"));
    }
    
    @Test
    @DisplayName("分类筛选与关键词搜索组合")
    void testCategoryAndKeywordSearch() throws Exception {
        createBookmark("https://site1.com", "Spring Boot Guide", "技术");
        createBookmark("https://site2.com", "Spring Framework", "技术");
        createBookmark("https://site3.com", "Spring Travel", "生活");
        
        mockMvc.perform(get("/api/bookmarks")
                        .param("category", "技术")
                        .param("keyword", "Spring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(2)));
    }
    
    @Test
    @DisplayName("空分类自动归入默认分类")
    void testEmptyCategoryDefaultsToUncategorized() throws Exception {
        BookmarkCreateRequest request = new BookmarkCreateRequest(
                "https://example.com",
                "Example Site",
                null,
                "Test note"
        );
        
        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.category").value("未分类"));
        
        BookmarkCreateRequest request2 = new BookmarkCreateRequest(
                "https://example2.com",
                "Example Site 2",
                "  ",
                "Test note"
        );
        
        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.category").value("未分类"));
    }
    
    @Test
    @DisplayName("非法URL格式返回400")
    void testInvalidUrlFormatReturns400() throws Exception {
        BookmarkCreateRequest request = new BookmarkCreateRequest(
                "invalid-url",
                "Invalid Site",
                "技术",
                "Test note"
        );
        
        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value(containsString("URL格式不合法")));
    }
    
    @Test
    @DisplayName("URL为空返回400")
    void testEmptyUrlReturns400() throws Exception {
        BookmarkCreateRequest request = new BookmarkCreateRequest(
                null,
                "Test Site",
                "技术",
                "Test note"
        );
        
        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }
    
    @Test
    @DisplayName("标题为空返回400")
    void testEmptyTitleReturns400() throws Exception {
        BookmarkCreateRequest request = new BookmarkCreateRequest(
                "https://example.com",
                null,
                "技术",
                "Test note"
        );
        
        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }
    
    @Test
    @DisplayName("创建书签成功")
    void testCreateBookmarkSuccess() throws Exception {
        BookmarkCreateRequest request = new BookmarkCreateRequest(
                "https://example.com",
                "Example Site",
                "技术",
                "Test note"
        );
        
        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.url").value("https://example.com"))
                .andExpect(jsonPath("$.data.title").value("Example Site"))
                .andExpect(jsonPath("$.data.category").value("技术"))
                .andExpect(jsonPath("$.data.note").value("Test note"));
    }
    
    @Test
    @DisplayName("更新书签成功")
    void testUpdateBookmarkSuccess() throws Exception {
        Bookmark bookmark = createBookmark("https://example.com", "Old Title", "技术");
        
        BookmarkUpdateRequest request = new BookmarkUpdateRequest(
                "https://updated.com",
                "New Title",
                "生活",
                "Updated note"
        );
        
        mockMvc.perform(put("/api/bookmarks/" + bookmark.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("New Title"))
                .andExpect(jsonPath("$.data.category").value("生活"));
    }
    
    @Test
    @DisplayName("更新书签时URL重复返回409")
    void testUpdateWithDuplicateUrlReturns409() throws Exception {
        createBookmark("https://existing.com", "Existing", "技术");
        Bookmark bookmark = createBookmark("https://example.com", "Test", "技术");
        
        BookmarkUpdateRequest request = new BookmarkUpdateRequest(
                "https://existing.com",
                "Updated Title",
                null,
                null
        );
        
        mockMvc.perform(put("/api/bookmarks/" + bookmark.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409));
    }
    
    @Test
    @DisplayName("删除书签成功")
    void testDeleteBookmarkSuccess() throws Exception {
        Bookmark bookmark = createBookmark("https://example.com", "Test", "技术");
        
        mockMvc.perform(delete("/api/bookmarks/" + bookmark.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
        
        mockMvc.perform(get("/api/bookmarks/" + bookmark.getId()))
                .andExpect(status().isNotFound());
    }
    
    @Test
    @DisplayName("获取不存在的书签返回404")
    void testGetNonExistentBookmarkReturns404() throws Exception {
        mockMvc.perform(get("/api/bookmarks/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));
    }
    
    @Test
    @DisplayName("分类统计接口正确")
    void testCategoryStats() throws Exception {
        createBookmark("https://site1.com", "Site 1", "技术");
        createBookmark("https://site2.com", "Site 2", "技术");
        createBookmark("https://site3.com", "Site 3", "生活");
        createBookmark("https://site4.com", "Site 4", null);
        
        mockMvc.perform(get("/api/bookmarks/stats/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data", hasSize(3)));
    }
    
    private Bookmark createBookmark(String url, String title, String category) {
        Bookmark bookmark = new Bookmark();
        bookmark.setUrl(url);
        bookmark.setTitle(title);
        bookmark.setCategory(category);
        return bookmarkRepository.save(bookmark);
    }
}
