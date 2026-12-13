package com.zahid.retailpos.service;

import com.zahid.retailpos.dto.InvoiceRequest;
import com.zahid.retailpos.dto.InvoiceResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface InvoiceService {
    InvoiceResponse createInvoice(InvoiceRequest request, String cashierUsername);
    Page<InvoiceResponse> getShopInvoices(Pageable pageable);
    InvoiceResponse getInvoiceById(Long id);
}