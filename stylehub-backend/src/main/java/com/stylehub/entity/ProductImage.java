package com.stylehub.entity;

import org.hibernate.annotations.CreationTimestamp;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;


@Entity
@Table(name = "PRODUCT_IMAGES")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductImage {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "product_image_seq_gen")
    @SequenceGenerator(name = "product_image_seq_gen", sequenceName = "PRODUCT_IMAGE_SEQ", allocationSize = 1)
    @Column(name = "IMAGE_ID")
    private Long id;

    @Column(name = "IMAGE_URL", nullable = false, length = 500)
    private String imageUrl;

    // Alt text for accessibility / SEO
    @Column(name = "ALT_TEXT", length = 200)
    private String altText;

    // Display order — 0 = primary/thumbnail image
    @Builder.Default
    @Column(name = "DISPLAY_ORDER", nullable = false)
    private Integer displayOrder = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PRODUCT_ID", nullable = false)
    private Product product;

    @CreationTimestamp
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private LocalDateTime createdAt;

}
