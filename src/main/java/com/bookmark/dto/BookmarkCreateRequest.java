package com.bookmark.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookmarkCreateRequest {
    
    @NotBlank(message = "URL不能为空")
    @Pattern(regexp = "^(https?|ftp)://[-a-zA-Z0-9+&@#/%?=~_|!:,.;]*[-a-zA-Z0-9+&@#/%=~_|]", 
             message = "URL格式不合法")
    private String url;
    
    @NotBlank(message = "标题不能为空")
    private String title;
    
    private String category;
    
    private String note;
}
