package com.example.bookmark.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

@Data
public class BookmarkDTO {

    @NotBlank(message = "URL 不能为空")
    @URL(message = "URL 格式不合法")
    private String url;

    @NotBlank(message = "标题不能为空")
    private String title;

    private String category;

    private String remark;
}