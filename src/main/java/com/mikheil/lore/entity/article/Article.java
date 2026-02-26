package com.mikheil.lore.entity.article;

import com.mikheil.lore.entity.article.category.Category;
import com.mikheil.lore.entity.article.tag.Tag;
import com.mikheil.lore.entity.user.User;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "articles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "article_title", nullable = false, unique = true, length = 255)
    private String title;

    @Column(name = "article_slug", nullable = false, unique = true, length = 255)
    private String slug;

    @Column(name = "article_summary", length = 500)
    private String summary;

    @Column(name = "article_content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "article_type", nullable = false, length = 50)
    private String type;

    @Column(name = "is_featured", nullable = false)
    private Boolean isFeatured = false;

    @Column(name = "article_created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "article_updated_at", nullable = false)
    private Instant updatedAt;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "article_tags",
            joinColumns = @JoinColumn(name = "article_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
        updatedAt = Instant.now();
        if (isFeatured == null) {
            isFeatured = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }
}