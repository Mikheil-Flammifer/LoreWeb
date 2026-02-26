package com.mikheil.lore.entity.article.tag;

import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;


@Entity
@Table(name = "tag_relationships", indexes = {
        @Index(name = "idx_source_tag", columnList = "source_tag_id"),
        @Index(name = "idx_target_tag", columnList = "target_tag_id"),
        @Index(name = "idx_weight", columnList = "weight")
})
@Data
@Builder
public class TagRelationship {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_tag_id", nullable = false)
    private Tag sourceTag;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_tag_id", nullable = false)
    private Tag targetTag;

    @Column(name = "weight", nullable = false)
    private Integer weight;

    @Column(name = "relationship_type", length = 50)
    private String relationshipType;
}
