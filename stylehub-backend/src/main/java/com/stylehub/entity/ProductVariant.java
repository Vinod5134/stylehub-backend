package com.stylehub.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.stylehub.enums.SizeType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(
    name = "PRODUCT_VARIANTS",
    uniqueConstraints = @UniqueConstraint(
        name = "UK_PRODUCT_SIZE_COLOR",
        columnNames = {"PRODUCT_ID", "VARIANT_SIZE", "COLOR"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductVariant {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "product_variant_seq_gen")
    @SequenceGenerator(name = "product_variant_seq_gen", sequenceName = "PRODUCT_VARIANT_SEQ", allocationSize = 1)
    @Column(name = "VARIANT_ID")
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "VARIANT_SIZE", nullable = false, length = 20)
    private SizeType size;

    // e.g. "Red", "Navy Blue", "White"
    @Column(name = "COLOR", nullable = false, length = 50)
    private String color;

    @Builder.Default
    @Column(name = "STOCK_QUANTITY", nullable = false)
    private Integer stockQuantity = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PRODUCT_ID", nullable = false)
    private Product product;

    @CreationTimestamp
    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;

}
