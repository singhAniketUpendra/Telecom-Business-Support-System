package com.aniket.TelecomBSSBackend.Config.Util;

import com.aniket.TelecomBSSBackend.Entity.Bill;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;

public class BillPdfGenerator {

    public static byte[] generate(Bill bill) {

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

            document.add(new Paragraph("Telecom Monthly Bill", titleFont));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Bill ID: " + bill.getBillId(), normalFont));
            document.add(new Paragraph("Customer Name: " + bill.getCustomer().getName(), normalFont));
            document.add(new Paragraph("Phone Number: " + bill.getCustomer().getPhoneNumber(), normalFont));
            document.add(new Paragraph("Billing Period: "
                    + bill.getBillingStart() + " to " + bill.getBillingEnd(), normalFont));
            document.add(new Paragraph("Amount: ₹" + bill.getAmount(), normalFont));
            document.add(new Paragraph("Payment Status: " + bill.getPaymentStatus(), normalFont));

            document.close();
        } catch (Exception e) {
            throw new RuntimeException("Error generating bill PDF", e);
        }

        return out.toByteArray();
    }
}
