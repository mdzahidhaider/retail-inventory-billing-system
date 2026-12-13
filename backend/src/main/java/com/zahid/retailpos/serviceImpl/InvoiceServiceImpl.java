package com.zahid.retailpos.serviceImpl;

import com.zahid.retailpos.dto.*;
import com.zahid.retailpos.entity.*;
import com.zahid.retailpos.exception.InsufficientStockException;
import com.zahid.retailpos.exception.ResourceNotFoundException;
import com.zahid.retailpos.repository.*;
import com.zahid.retailpos.security.TenantContext;
import com.zahid.retailpos.service.InvoiceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class InvoiceServiceImpl implements InvoiceService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final InvoiceRepository invoiceRepository;
    private final ProductRepository productRepository;
    private final ShopRepository shopRepository;
    private final UserRepository userRepository;

    public InvoiceServiceImpl(InvoiceRepository invoiceRepository,
                              ProductRepository productRepository,
                              ShopRepository shopRepository,
                              UserRepository userRepository) {
        this.invoiceRepository = invoiceRepository;
        this.productRepository = productRepository;
        this.shopRepository = shopRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public InvoiceResponse createInvoice(InvoiceRequest request, String cashierUsername) {
        Long shopId = TenantContext.getCurrentShopId();
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Active shop not found"));

        User cashier = userRepository.findByUsername(cashierUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Cashier user not found"));

        // Merge duplicate productIds in the cart so stock validation is exact
        Map<Long, Integer> consolidatedCart = new LinkedHashMap<>();
        for (InvoiceItemRequest itemReq : request.getItems()) {
            consolidatedCart.merge(itemReq.getProductId(), itemReq.getQuantity(), Integer::sum);
        }

        Invoice invoice = new Invoice();
        invoice.setShop(shop);
        invoice.setBilledBy(cashier);
        invoice.setCustomerName(
                (request.getCustomerName() == null || request.getCustomerName().isBlank())
                        ? "Walk-in Customer"
                        : request.getCustomerName().trim()
        );
        invoice.setCustomerPhone(request.getCustomerPhone());
        invoice.setPaymentMode(request.getPaymentMode() != null ? request.getPaymentMode() : PaymentMode.CASH);
        invoice.setInvoiceNumber(generateInvoiceNumber(shop.getId()));

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalGst = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : consolidatedCart.entrySet()) {
            Long productId = entry.getKey();
            int qty = entry.getValue();

            Product product = productRepository.findById(productId)
                    .filter(Product::isActive)
                    .filter(p -> p.getShop().getId().equals(shopId))
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found in this shop with id: " + productId));

            if (product.getStockQuantity() < qty) {
                throw new InsufficientStockException(
                        "Insufficient stock for '" + product.getName() + "'. Available: "
                                + product.getStockQuantity() + ", Requested: " + qty
                );
            }

            // Deduct stock (Optimistic locking @Version on Product protects concurrent checkouts)
//            Will look it later
            product.setStockQuantity(product.getStockQuantity() - qty);
            productRepository.save(product);

            BigDecimal unitPrice = product.getSellingPrice();
            BigDecimal gstPercent = product.getGstPercent() != null ? product.getGstPercent() : BigDecimal.ZERO;
            BigDecimal baseLineAmount = unitPrice.multiply(BigDecimal.valueOf(qty)).setScale(2, RoundingMode.HALF_UP);
            BigDecimal lineGst = baseLineAmount.multiply(gstPercent).divide(HUNDRED, 2, RoundingMode.HALF_UP);
            BigDecimal lineTotal = baseLineAmount.add(lineGst);

            InvoiceItem lineItem = new InvoiceItem();
            lineItem.setProduct(product);
            lineItem.setProductNameSnapshot(product.getName());
            lineItem.setSkuSnapshot(product.getSku());
            lineItem.setQuantity(qty);
            lineItem.setUnitPrice(unitPrice);
            lineItem.setGstPercent(gstPercent);
            lineItem.setGstAmount(lineGst);
            lineItem.setLineTotal(lineTotal);

            invoice.addItem(lineItem);

            subtotal = subtotal.add(baseLineAmount);
            totalGst = totalGst.add(lineGst);
        }

        BigDecimal discount = request.getDiscountAmount() != null
                ? request.getDiscountAmount().setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal preDiscountTotal = subtotal.add(totalGst);
        if (discount.compareTo(preDiscountTotal) > 0) {
            throw new IllegalArgumentException("Discount cannot exceed total bill amount of " + preDiscountTotal);
        }

        invoice.setSubtotal(subtotal);
        invoice.setTotalGst(totalGst);
        invoice.setDiscountAmount(discount);
        invoice.setGrandTotal(preDiscountTotal.subtract(discount));

        Invoice saved = invoiceRepository.save(invoice);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InvoiceResponse> getShopInvoices(Pageable pageable) {
        Long shopId = TenantContext.getCurrentShopId();
        return invoiceRepository.findByShopIdAndActiveTrueOrderByCreatedAtDesc(shopId, pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceResponse getInvoiceById(Long id) {
        Long shopId = TenantContext.getCurrentShopId();
        Invoice invoice = invoiceRepository.findByIdAndShopIdAndActiveTrue(id, shopId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with id: " + id));
        return toResponse(invoice);
    }

    private String generateInvoiceNumber(Long shopId) {
        long nextSeq = invoiceRepository.countByShopId(shopId) + 1;
        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        return String.format("INV-%s-%04d", datePart, nextSeq);
    }

    private InvoiceResponse toResponse(Invoice inv) {
        InvoiceResponse res = new InvoiceResponse();
        res.setId(inv.getId());
        res.setInvoiceNumber(inv.getInvoiceNumber());
        res.setShopName(inv.getShop().getShopName());
        res.setShopCode(inv.getShop().getShopCode());
        res.setCustomerName(inv.getCustomerName());
        res.setCustomerPhone(inv.getCustomerPhone());
        res.setPaymentMode(inv.getPaymentMode());
        res.setSubtotal(inv.getSubtotal());
        res.setTotalGst(inv.getTotalGst());
        res.setDiscountAmount(inv.getDiscountAmount());
        res.setGrandTotal(inv.getGrandTotal());
        res.setBilledBy(inv.getBilledBy().getFullName());
        res.setCreatedAt(inv.getCreatedAt());

        List<InvoiceItemResponse> itemDtos = inv.getItems().stream().map(item -> {
            InvoiceItemResponse dto = new InvoiceItemResponse();
            dto.setProductId(item.getProduct().getId());
            dto.setSku(item.getSkuSnapshot());
            dto.setProductName(item.getProductNameSnapshot());
            dto.setQuantity(item.getQuantity());
            dto.setUnitPrice(item.getUnitPrice());
            dto.setGstPercent(item.getGstPercent());
            dto.setGstAmount(item.getGstAmount());
            dto.setLineTotal(item.getLineTotal());
            return dto;
        }).toList();

        res.setItems(itemDtos);
        return res;
    }
}