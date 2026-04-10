package com.example.bookmark.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookmarkDTO {

    private Long id;

    @NotBlank(message = "URL 不能为空")
    @Pattern(
        regexp = "^(https?|ftp)://[^\\s/$.?#].[^\\s]*$",
        message = "URL 格式不合法，必须以 http:// 或 https:// 开头"
    )
    private String url;

    @NotBlank(message = "标题不能为空")
    @Size(max = 255, message = "标题长度不能超过 255 个字符")
    private String title;

    @Size(max = 100, message = "分类长度不能超过 100 个字符")
    private String category;

    @Size(max = 500, message = "备注长度不能超过 500 个字符")
    private String remark;
}
