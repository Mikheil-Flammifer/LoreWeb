package com.mikheil.lore.dto.article;


import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class ArticleAddDto {
    @NotBlank
    @JsonProperty("article_title")
    private String articleTitle;

    @NotBlank
    @JsonProperty("article_slug")
    private String articleSlug;

    @NotBlank
    @JsonProperty("article_summary")
    private String articleSummary;

    @NotBlank
    @JsonProperty("article_content")
    private String articleContent;

    @NotBlank
    @JsonProperty("article_type")
    private String articleType;
}
