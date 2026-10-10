package com.stylehub.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stylehub.dto.ProductImageRequest;
import com.stylehub.dto.ProductImageResponse;
import com.stylehub.dto.ProductRequest;
import com.stylehub.dto.ProductResponse;
import com.stylehub.dto.ProductVariantRequest;
import com.stylehub.dto.ProductVariantResponse;
import com.stylehub.entity.Category;
import com.stylehub.entity.Product;
import com.stylehub.entity.ProductImage;
import com.stylehub.entity.ProductVariant;
import com.stylehub.enums.ProductGender;
import com.stylehub.enums.ProductStatus;
import com.stylehub.exception.BadRequestException;
import com.stylehub.exception.ResourceNotFoundException;
import com.stylehub.repository.CategoryRepository;
import com.stylehub.repository.ProductImageRepository;
import com.stylehub.repository.ProductRepository;
import com.stylehub.repository.ProductVariantRepository;
import com.stylehub.service.ProductService;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;
    private final ProductVariantRepository productVariantRepository;
    private final CategoryRepository categoryRepository;


    // ── Admin: Create ─────────────────────────────────────────────────────────

    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {

        validateSlug(request.getSlug(), null);
        validateName(request.getName(), null);

        Category category = findCategoryOrThrow(request.getCategoryId());

        BigDecimal discountPercent = request.getDiscountPercent() != null
                ? request.getDiscountPercent() : BigDecimal.ZERO;

        BigDecimal sellingPrice = calculateSellingPrice(request.getPrice(), discountPercent);

        Product product = Product.builder()
                .name(request.getName().trim())
                .description(request.getDescription())
                .brand(request.getBrand())
                .price(request.getPrice())
                .discountPercent(discountPercent)
                .sellingPrice(sellingPrice)
                .material(request.getMaterial())
                .gender(request.getGender())
                .status(request.getStatus() != null ? request.getStatus() : ProductStatus.ACTIVE)
                .slug(request.getSlug().toLowerCase().trim())
                .totalStock(0)
                .category(category)
                .build();

        Product saved = productRepository.save(product);

        // Save images
        if (request.getImages() != null && !request.getImages().isEmpty()) {
            saveImages(saved, request.getImages());
        }

        // Save variants and compute total stock
        if (request.getVariants() != null && !request.getVariants().isEmpty()) {
            saveVariants(saved, request.getVariants());
            updateTotalStock(saved);
        }

        return mapToResponse(productRepository.findById(saved.getId()).orElseThrow());
    }


    // ── Admin: Update ─────────────────────────────────────────────────────────

    @Override
    @Transactional
    public ProductResponse updateProduct(Long productId, ProductRequest request) {

        Product product = findProductOrThrow(productId);

        if (request.getName() != null) {
            validateName(request.getName(), productId);
            product.setName(request.getName().trim());
        }
        if (request.getSlug() != null) {
            validateSlug(request.getSlug(), productId);
            product.setSlug(request.getSlug().toLowerCase().trim());
        }
        if (request.getDescription() != null) product.setDescription(request.getDescription());
        if (request.getBrand() != null)        product.setBrand(request.getBrand());
        if (request.getMaterial() != null)     product.setMaterial(request.getMaterial());
        if (request.getGender() != null)       product.setGender(request.getGender());
        if (request.getStatus() != null)       product.setStatus(request.getStatus());
        if (request.getCategoryId() != null)   product.setCategory(findCategoryOrThrow(request.getCategoryId()));

        // Recalculate selling price if price or discount changed
        BigDecimal price          = request.getPrice() != null ? request.getPrice() : product.getPrice();
        BigDecimal discountPercent = request.getDiscountPercent() != null ? request.getDiscountPercent() : product.getDiscountPercent();

        if (request.getPrice() != null || request.getDiscountPercent() != null) {
            product.setPrice(price);
            product.setDiscountPercent(discountPercent);
            product.setSellingPrice(calculateSellingPrice(price, discountPercent));
        }

        return mapToResponse(productRepository.save(product));
    }


    // ── Admin: Delete ─────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void deleteProduct(Long productId) {

        Product product = findProductOrThrow(productId);
        productRepository.delete(product);
    }


    // ── Admin: Get by ID ──────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductByIdForAdmin(Long productId) {

        return mapToResponse(findProductOrThrow(productId));
    }


    // ── Admin: All products (any status, paginated) ───────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProductsForAdmin(Pageable pageable) {

        return productRepository.findAll(pageable).map(this::mapToResponse);
    }


    // ── Admin: Add variant ────────────────────────────────────────────────────

    @Override
    @Transactional
    public ProductVariantResponse addVariant(Long productId, ProductVariantRequest request) {

        Product product = findProductOrThrow(productId);

        if (productVariantRepository.existsByProductIdAndSizeAndColor(
                productId, request.getSize(), request.getColor())) {
            throw new BadRequestException(
                    "Variant with size " + request.getSize() + " and color '" + request.getColor() + "' already exists");
        }

        ProductVariant variant = ProductVariant.builder()
                .size(request.getSize())
                .color(request.getColor())
                .stockQuantity(request.getStockQuantity() != null ? request.getStockQuantity() : 0)
                .product(product)
                .build();

        ProductVariant saved = productVariantRepository.save(variant);
        updateTotalStock(product);

        return mapVariantToResponse(saved);
    }


    // ── Admin: Update variant ─────────────────────────────────────────────────

    @Override
    @Transactional
    public ProductVariantResponse updateVariant(Long productId, Long variantId, ProductVariantRequest request) {

        Product product = findProductOrThrow(productId);
        ProductVariant variant = productVariantRepository.findByIdAndProductId(variantId, productId)
                .orElseThrow(() -> new ResourceNotFoundException("Variant not found with id: " + variantId));

        if (request.getSize() != null)          variant.setSize(request.getSize());
        if (request.getColor() != null)         variant.setColor(request.getColor());
        if (request.getStockQuantity() != null) variant.setStockQuantity(request.getStockQuantity());

        ProductVariant saved = productVariantRepository.save(variant);
        updateTotalStock(product);

        return mapVariantToResponse(saved);
    }


    // ── Admin: Delete variant ─────────────────────────────────────────────────

    @Override
    @Transactional
    public void deleteVariant(Long productId, Long variantId) {

        Product product = findProductOrThrow(productId);
        ProductVariant variant = productVariantRepository.findByIdAndProductId(variantId, productId)
                .orElseThrow(() -> new ResourceNotFoundException("Variant not found with id: " + variantId));

        productVariantRepository.delete(variant);
        updateTotalStock(product);
    }


    // ── Public: All active products (paginated) ───────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllActiveProducts(Pageable pageable) {

        return productRepository.findByStatus(ProductStatus.ACTIVE, pageable)
                .map(this::mapToResponse);
    }


    // ── Public: Get by slug ───────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductBySlug(String slug) {

        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with slug: " + slug));

        if (product.getStatus() == ProductStatus.INACTIVE) {
            throw new ResourceNotFoundException("Product not found with slug: " + slug);
        }
        return mapToResponse(product);
    }


    // ── Public: Get by ID ─────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long productId) {

        Product product = findProductOrThrow(productId);
        if (product.getStatus() == ProductStatus.INACTIVE) {
            throw new ResourceNotFoundException("Product not found with id: " + productId);
        }
        return mapToResponse(product);
    }


    // ── Public: Products by category ─────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getProductsByCategory(Long categoryId, Pageable pageable) {

        findCategoryOrThrow(categoryId);
        return productRepository.findByCategoryIdAndStatus(categoryId, ProductStatus.ACTIVE, pageable)
                .map(this::mapToResponse);
    }


    // ── Public: Search ────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(String keyword, Pageable pageable) {

        return productRepository.searchByKeyword(keyword, ProductStatus.ACTIVE, pageable)
                .map(this::mapToResponse);
    }


    // ── Public: Filter ────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> filterProducts(
            Long categoryId, ProductGender gender,
            BigDecimal minPrice, BigDecimal maxPrice,
            String brand, Pageable pageable) {

        return productRepository.filterProducts(
                ProductStatus.ACTIVE, categoryId, gender, minPrice, maxPrice, brand, pageable)
                .map(this::mapToResponse);
    }


    // ── Private helpers ───────────────────────────────────────────────────────

    private Product findProductOrThrow(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    private Category findCategoryOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    private void validateSlug(String slug, Long excludeId) {
        productRepository.findBySlug(slug.toLowerCase().trim()).ifPresent(existing -> {
            if (!existing.getId().equals(excludeId)) {
                throw new BadRequestException("Product with slug '" + slug + "' already exists");
            }
        });
    }

    private void validateName(String name, Long excludeId) {
        if (productRepository.existsByName(name.trim()) && excludeId == null) {
            throw new BadRequestException("Product with name '" + name + "' already exists");
        }
    }

    private BigDecimal calculateSellingPrice(BigDecimal price, BigDecimal discountPercent) {
        if (discountPercent == null || discountPercent.compareTo(BigDecimal.ZERO) == 0) {
            return price;
        }
        BigDecimal discount = price.multiply(discountPercent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return price.subtract(discount);
    }

    private void updateTotalStock(Product product) {
        Integer total = productVariantRepository.sumStockByProductId(product.getId());
        product.setTotalStock(total != null ? total : 0);
        productRepository.save(product);
    }

    private void saveImages(Product product, List<ProductImageRequest> imageRequests) {
        List<ProductImage> images = new ArrayList<>();
        for (int i = 0; i < imageRequests.size(); i++) {
            ProductImageRequest req = imageRequests.get(i);
            images.add(ProductImage.builder()
                    .imageUrl(req.getImageUrl())
                    .altText(req.getAltText())
                    .displayOrder(req.getDisplayOrder() != null ? req.getDisplayOrder() : i)
                    .product(product)
                    .build());
        }
        productImageRepository.saveAll(images);
    }

    private void saveVariants(Product product, List<ProductVariantRequest> variantRequests) {
        List<ProductVariant> variants = new ArrayList<>();
        for (ProductVariantRequest req : variantRequests) {
            variants.add(ProductVariant.builder()
                    .size(req.getSize())
                    .color(req.getColor())
                    .stockQuantity(req.getStockQuantity() != null ? req.getStockQuantity() : 0)
                    .product(product)
                    .build());
        }
        productVariantRepository.saveAll(variants);
    }

    // ── Map to response ───────────────────────────────────────────────────────

    private ProductResponse mapToResponse(Product product) {

        List<ProductImageResponse> images = productImageRepository
                .findByProductIdOrderByDisplayOrderAsc(product.getId())
                .stream()
                .map(img -> ProductImageResponse.builder()
                        .imageId(img.getId())
                        .imageUrl(img.getImageUrl())
                        .altText(img.getAltText())
                        .displayOrder(img.getDisplayOrder())
                        .build())
                .toList();

        List<ProductVariantResponse> variants = productVariantRepository
                .findByProductId(product.getId())
                .stream()
                .map(this::mapVariantToResponse)
                .toList();

        return ProductResponse.builder()
                .productId(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .brand(product.getBrand())
                .price(product.getPrice())
                .discountPercent(product.getDiscountPercent())
                .sellingPrice(product.getSellingPrice())
                .material(product.getMaterial())
                .gender(product.getGender())
                .status(product.getStatus())
                .slug(product.getSlug())
                .totalStock(product.getTotalStock())
                .categoryId(product.getCategory().getId())
                .categoryName(product.getCategory().getName())
                .images(images)
                .variants(variants)
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    private ProductVariantResponse mapVariantToResponse(ProductVariant variant) {
        return ProductVariantResponse.builder()
                .variantId(variant.getId())
                .size(variant.getSize())
                .color(variant.getColor())
                .stockQuantity(variant.getStockQuantity())
                .build();
    }

}
