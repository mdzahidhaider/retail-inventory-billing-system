package com.zahid.retailpos.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.zahid.retailpos.dto.InvoiceItemResponse;
import com.zahid.retailpos.dto.InvoiceResponse;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
public class InvoicePdfService {

    public byte[] generateInvoicePdf(InvoiceResponse invoice) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(15, 23, 42));
            Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
            Font tableHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
            Font tableCellFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);

            // Header
            Paragraph shopTitle = new Paragraph(invoice.getShopName(), titleFont);
            shopTitle.setAlignment(Element.ALIGN_CENTER);
            document.add(shopTitle);

            Paragraph taxLabel = new Paragraph("TAX INVOICE (" + invoice.getShopCode() + ")", subFont);
            taxLabel.setAlignment(Element.ALIGN_CENTER);
            taxLabel.setSpacingAfter(14);
            document.add(taxLabel);

            // Invoice Meta
            PdfPTable metaTable = new PdfPTable(2);
            metaTable.setWidthPercentage(100);
            metaTable.setSpacingAfter(14);

            String dateStr = invoice.getCreatedAt() != null
                    ? invoice.getCreatedAt().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm"))
                    : "";

            metaTable.addCell(noBorderCell("Invoice No: " + invoice.getInvoiceNumber(), boldFont));
            metaTable.addCell(noBorderCell("Date: " + dateStr, subFont));
            metaTable.addCell(noBorderCell("Customer: " + invoice.getCustomerName(), subFont));
            metaTable.addCell(noBorderCell("Payment Mode: " + invoice.getPaymentMode(), boldFont));
            metaTable.addCell(noBorderCell("Phone: " + (invoice.getCustomerPhone() != null ? invoice.getCustomerPhone() : "-"), subFont));
            metaTable.addCell(noBorderCell("Billed By: " + invoice.getBilledBy(), subFont));
            document.add(metaTable);

            // Line Items Table
            PdfPTable table = new PdfPTable(new float[]{1f, 4f, 1.5f, 2f, 1.5f, 2f, 2.2f});
            table.setWidthPercentage(100);
            table.setSpacingAfter(14);

            String[] headers = {"#", "Item", "Qty", "Rate", "GST %", "GST Amt", "Total"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, tableHeaderFont));
                cell.setBackgroundColor(new Color(30, 41, 59));
                cell.setPadding(6);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(cell);
            }

            int idx = 1;
            for (InvoiceItemResponse item : invoice.getItems()) {
                table.addCell(dataCell(String.valueOf(idx++), tableCellFont, Element.ALIGN_CENTER));
                table.addCell(dataCell(item.getProductName() + " (" + item.getSku() + ")", tableCellFont, Element.ALIGN_LEFT));
                table.addCell(dataCell(String.valueOf(item.getQuantity()), tableCellFont, Element.ALIGN_CENTER));
                table.addCell(dataCell(item.getUnitPrice().toPlainString(), tableCellFont, Element.ALIGN_RIGHT));
                table.addCell(dataCell(item.getGstPercent().toPlainString() + "%", tableCellFont, Element.ALIGN_RIGHT));
                table.addCell(dataCell(item.getGstAmount().toPlainString(), tableCellFont, Element.ALIGN_RIGHT));
                table.addCell(dataCell(item.getLineTotal().toPlainString(), tableCellFont, Element.ALIGN_RIGHT));
            }
            document.add(table);

            // Totals Block
            Paragraph totals = new Paragraph();
            totals.setAlignment(Element.ALIGN_RIGHT);
            totals.add(new Phrase("Subtotal: INR " + invoice.getSubtotal().toPlainString() + "\n", subFont));
            totals.add(new Phrase("Total GST: INR " + invoice.getTotalGst().toPlainString() + "\n", subFont));
            totals.add(new Phrase("Discount: - INR " + invoice.getDiscountAmount().toPlainString() + "\n", subFont));
            totals.add(new Phrase("Grand Total: INR " + invoice.getGrandTotal().toPlainString(), titleFont));
            document.add(totals);

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generating invoice PDF", e);
        }
    }

    private PdfPCell noBorderCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(3);
        return cell;
    }

    private PdfPCell dataCell(String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        cell.setHorizontalAlignment(alignment);
        return cell;
    }
}