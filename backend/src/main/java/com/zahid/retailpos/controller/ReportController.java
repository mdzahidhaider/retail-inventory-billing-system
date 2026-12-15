package com.zahid.retailpos.controller;

import com.zahid.retailpos.dto.ApiResponse;
import com.zahid.retailpos.entity.Product;
import com.zahid.retailpos.repository.InvoiceRepository;
import com.zahid.retailpos.repository.ProductRepository;
import com.zahid.retailpos.security.TenantContext;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "http://localhost:4200")
public class ReportController {

    private final InvoiceRepository invoiceRepository;
    private final ProductRepository productRepository;

    public ReportController(InvoiceRepository invoiceRepository, ProductRepository productRepository) {
        this.invoiceRepository = invoiceRepository;
        this.productRepository = productRepository;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAuthority('REPORT_VIEW')")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<Object>> getDashboardSummary() {
        Long shopId = TenantContext.getCurrentShopId();
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();

        BigDecimal todayRevenue = invoiceRepository.getTodayRevenue(shopId, startOfToday);
        long todayInvoices = invoiceRepository.getTodayInvoiceCount(shopId, startOfToday);
        BigDecimal totalRevenue = invoiceRepository.getTotalRevenue(shopId);
        long totalProducts = productRepository.countByShopIdAndActiveTrue(shopId);

        List<Product> lowStockItems = productRepository.findLowStockProducts(shopId);

        List topProducts = invoiceRepository
                .findTopSellingProducts(shopId, PageRequest.of(0, 5))
                .stream()
                .map(row -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("productName", row[0]);
                    item.put("sku", row[1]);
                    item.put("totalQuantitySold", row[2]);
                    item.put("totalSalesAmount", row[3]);
                    return item;
                })
                .toList();

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("todayRevenue", todayRevenue);
        summary.put("todayInvoices", todayInvoices);
        summary.put("totalRevenue", totalRevenue);
        summary.put("totalProducts", totalProducts);
        summary.put("lowStockCount", lowStockItems.size());
        summary.put("lowStockProducts", lowStockItems);
        summary.put("topSellingProducts", topProducts);

        return ResponseEntity.ok(ApiResponse.ok("Dashboard analytics fetched", summary));
    }
}