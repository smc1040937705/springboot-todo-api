package com.example.bookmark.controller;

import com.example.bookmark.dto.BookmarkDTO;
import com.example.bookmark.dto.CategoryStatsDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BookmarkControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("测试重复 URL 添加拦截 - 应返回 409")
    void testDuplicateUrlInterception() throws Exception {
        // 创建第一个书签
        BookmarkDTO bookmark1 = BookmarkDTO.builder()
                .url("https://example.com/test")
                .title("测试标题1")
                .category("技术")
                .build();

        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookmark1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(200));

        // 尝试添加相同 URL 的书签
        BookmarkDTO bookmark2 = BookmarkDTO.builder()
                .url("https://example.com/test")
                .title("测试标题2")
                .category("学习")
                .build();

        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookmark2)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409))
                .andExpect(jsonPath("$.message").value(containsString("已存在")));
    }

    @Test
    @DisplayName("测试分类筛选与关键词搜索 - 结果正确")
    void testCategoryFilterAndKeywordSearch() throws Exception {
        // 创建测试数据
        createBookmark("https://spring.io", "Spring Framework", "技术");
        createBookmark("https://java.com", "Java 官方", "技术");
        createBookmark("https://cooking.com", "烹饪技巧", "生活");
        createBookmark("https://travel.com", "旅游攻略", "生活");

        // 按分类筛选 - 技术
        mockMvc.perform(get("/api/bookmarks/search")
                        .param("category", "技术"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[*].category", everyItem(equalTo("技术"))));

        // 按关键词搜索
        mockMvc.perform(get("/api/bookmarks/search")
                        .param("keyword", "Spring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].title").value("Spring Framework"));

        // 组合筛选：分类 + 关键词
        mockMvc.perform(get("/api/bookmarks/search")
                        .param("category", "技术")
                        .param("keyword", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].title").value("Java 官方"));
    }

    @Test
    @DisplayName("测试空分类自动归入默认分类")
    void testEmptyCategoryDefaultToUncategorized() throws Exception {
        // 创建无分类的书签
        BookmarkDTO bookmark1 = BookmarkDTO.builder()
                .url("https://nocategory1.com")
                .title("无分类1")
                .category("")
                .build();

        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookmark1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.category").value("未分类"));

        // 创建 null 分类的书签
        BookmarkDTO bookmark2 = BookmarkDTO.builder()
                .url("https://nocategory2.com")
                .title("无分类2")
                .build();

        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookmark2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.category").value("未分类"));

        // 验证分类统计包含未分类
        mockMvc.perform(get("/api/bookmarks/stats/category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[*].category", hasItem("未分类")))
                .andExpect(jsonPath("$.data[?(@.category=='未分类')].count").value(2));
    }

    @Test
    @DisplayName("测试非法 URL 格式返回 400")
    void testInvalidUrlFormatReturns400() throws Exception {
        // 测试无协议的 URL
        BookmarkDTO invalidBookmark1 = BookmarkDTO.builder()
                .url("example.com/test")
                .title("无效URL")
                .build();

        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidBookmark1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));

        // 测试空 URL
        BookmarkDTO invalidBookmark2 = BookmarkDTO.builder()
                .url("")
                .title("空URL")
                .build();

        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidBookmark2)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));

        // 测试 null URL
        BookmarkDTO invalidBookmark3 = BookmarkDTO.builder()
                .url(null)
                .title("Null URL")
                .build();

        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidBookmark3)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    @DisplayName("测试完整的增删改查流程")
    void testFullCrudOperations() throws Exception {
        // 创建
        BookmarkDTO bookmark = BookmarkDTO.builder()
                .url("https://crud-test.com")
                .title("CRUD测试")
                .category("测试")
                .remark("备注信息")
                .build();

        MvcResult createResult = mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookmark)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").exists())
                .andExpect(jsonPath("$.data.title").value("CRUD测试"))
                .andReturn();

        String responseBody = createResult.getResponse().getContentAsString();
        Long id = objectMapper.readTree(responseBody).path("data").path("id").asLong();

        // 查询
        mockMvc.perform(get("/api/bookmarks/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("CRUD测试"));

        // 更新
        BookmarkDTO updateDTO = BookmarkDTO.builder()
                .url("https://crud-test.com")
                .title("更新后的标题")
                .category("测试")
                .remark("更新后的备注")
                .build();

        mockMvc.perform(put("/api/bookmarks/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("更新后的标题"));

        // 删除
        mockMvc.perform(delete("/api/bookmarks/{id}", id))
                .andExpect(status().isNoContent());

        // 验证删除后查询返回 404
        mockMvc.perform(get("/api/bookmarks/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));
    }

    @Test
    @DisplayName("测试分类统计接口")
    void testCategoryStats() throws Exception {
        // 创建测试数据
        createBookmark("https://tech1.com", "技术1", "技术");
        createBookmark("https://tech2.com", "技术2", "技术");
        createBookmark("https://tech3.com", "技术3", "技术");
        createBookmark("https://life1.com", "生活1", "生活");
        createBookmark("https://life2.com", "生活2", "生活");

        mockMvc.perform(get("/api/bookmarks/stats/category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[?(@.category=='技术')].count").value(3))
                .andExpect(jsonPath("$.data[?(@.category=='生活')].count").value(2));
    }

    private void createBookmark(String url, String title, String category) throws Exception {
        BookmarkDTO bookmark = BookmarkDTO.builder()
                .url(url)
                .title(title)
                .category(category)
                .build();

        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookmark)))
                .andExpect(status().isCreated());
    }
}
