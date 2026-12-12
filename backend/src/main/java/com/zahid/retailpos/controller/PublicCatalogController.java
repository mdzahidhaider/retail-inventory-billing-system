package com.zahid.retailpos.controller;

import com.zahid.retailpos.dto.ApiResponse;
import com.zahid.retailpos.dto.PublicProductResponse;
import com.zahid.retailpos.entity.Product;
import com.zahid.retailpos.entity.Shop;
import com.zahid.retailpos.exception.ResourceNotFoundException;
import com.zahid.retailpos.repository.ProductRepository;
import com.zahid.retailpos.repository.ShopRepository;
import com.zahid.retailpos.specification.ProductSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public")
@CrossOrigin(origins = "*")
public class PublicCatalogController {

    private final ShopRepository shopRepository;
    private final ProductRepository productRepository;

    public PublicCatalogController(ShopRepository shopRepository, ProductRepository productRepository) {
        this.shopRepository = shopRepository;
        this.productRepository = productRepository;
    }

    @GetMapping("/{shopCode}/get-products")
    public ResponseEntity<ApiResponse<Page<PublicProductResponse>>> getPublicProducts(
            @PathVariable String shopCode,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Shop shop = shopRepository.findByShopCodeAndActiveTrue(shopCode)
                .orElseThrow(() -> new ResourceNotFoundException("Shop not found: " + shopCode));

        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<PublicProductResponse> result = productRepository
                .findAll(ProductSpecification.filterProducts(shop.getId(), keyword, category, false), pageable)
                .map(this::toPublicDto);

        return ResponseEntity.ok(ApiResponse.ok("Public catalog fetched", result));
    }

    private PublicProductResponse toPublicDto(Product product) {
        PublicProductResponse dto = new PublicProductResponse();
        dto.setId(product.getId());
        dto.setSku(product.getSku());
        dto.setName(product.getName());
        dto.setCategory(product.getCategory());
        dto.setSellingPrice(product.getSellingPrice());
        dto.setGstPercent(product.getGstPercent());
        dto.setInStock(product.getStockQuantity() != null && product.getStockQuantity() > 0);
        return dto;
    }
}