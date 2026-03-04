package com.electricity.service;

import com.electricity.entity.Bill;
import com.electricity.entity.User;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class PDFReportService {

    public byte[] generateBillPDF(User user, Bill bill, String suggestions) throws Exception {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, outputStream);
        document.open();

        // Add header
        Paragraph title = new Paragraph("ELECTRICITY BILL");
        title.setAlignment(Element.ALIGN_CENTER);
        title.setFont(new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD));
        document.add(title);

        Paragraph subtitle = new Paragraph("Bill Management System");
        subtitle.setAlignment(Element.ALIGN_CENTER);
        subtitle.setFont(new Font(Font.FontFamily.HELVETICA, 12));
        document.add(subtitle);

        document.add(new Paragraph("\n"));

        // Add customer details
        Paragraph customerHeading = new Paragraph("CUSTOMER DETAILS");
        customerHeading.setFont(new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD));
        document.add(customerHeading);

        PdfPTable customerTable = new PdfPTable(2);
        customerTable.addCell(new PdfPCell(new Phrase("Name:")));
        customerTable.addCell(new PdfPCell(new Phrase(user.getFullName())));
        customerTable.addCell(new PdfPCell(new Phrase("Email:")));
        customerTable.addCell(new PdfPCell(new Phrase(user.getEmail())));
        customerTable.addCell(new PdfPCell(new Phrase("Phone:")));
        customerTable.addCell(new PdfPCell(new Phrase(user.getPhoneNumber())));
        customerTable.addCell(new PdfPCell(new Phrase("Meter Number:")));
        customerTable.addCell(new PdfPCell(new Phrase(user.getMeterNumber())));
        customerTable.addCell(new PdfPCell(new Phrase("Customer Type:")));
        customerTable.addCell(new PdfPCell(new Phrase(user.getCustomerType().toString())));

        document.add(customerTable);
        document.add(new Paragraph("\n"));

        // Add bill details
        Paragraph billHeading = new Paragraph("BILL DETAILS");
        billHeading.setFont(new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD));
        document.add(billHeading);

        PdfPTable billTable = new PdfPTable(2);
        billTable.addCell(new PdfPCell(new Phrase("Bill Period:")));
        billTable.addCell(new PdfPCell(new Phrase(bill.getMonthOfYear() + "/" + bill.getYearOfBill())));
        billTable.addCell(new PdfPCell(new Phrase("Bill Date:")));
        billTable.addCell(new PdfPCell(new Phrase(bill.getBillDate().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")))));
        billTable.addCell(new PdfPCell(new Phrase("Due Date:")));
        billTable.addCell(new PdfPCell(new Phrase(bill.getDueDate().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")))));
        billTable.addCell(new PdfPCell(new Phrase("Status:")));
        billTable.addCell(new PdfPCell(new Phrase(bill.getStatus().toString())));

        document.add(billTable);
        document.add(new Paragraph("\n"));

        // Add consumption and charges
        Paragraph chargesHeading = new Paragraph("CHARGES");
        chargesHeading.setFont(new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD));
        document.add(chargesHeading);

        PdfPTable chargesTable = new PdfPTable(2);
        chargesTable.addCell(new PdfPCell(new Phrase("Energy Consumption:")));
        chargesTable.addCell(new PdfPCell(new Phrase(String.format("%.2f kWh", bill.getConsumption()))));
        chargesTable.addCell(new PdfPCell(new Phrase("Unit Rate:")));
        chargesTable.addCell(new PdfPCell(new Phrase(String.format("Rs. %.2f per kWh", bill.getUnitRate()))));
        chargesTable.addCell(new PdfPCell(new Phrase("Energy Charges:")));
        chargesTable.addCell(new PdfPCell(new Phrase(String.format("Rs. %.2f", bill.getConsumption() * bill.getUnitRate()))));
        chargesTable.addCell(new PdfPCell(new Phrase("Basic Charge:")));
        chargesTable.addCell(new PdfPCell(new Phrase(String.format("Rs. %.2f", bill.getBasicCharge()))));
        
        PdfPCell totalCell = new PdfPCell(new Phrase("TOTAL AMOUNT DUE:"));
        totalCell.setColspan(1);
        chargesTable.addCell(totalCell);
        
        PdfPCell amountCell = new PdfPCell(new Phrase(String.format("Rs. %.2f", bill.getTotalBill())));
        amountCell.setPhrase(new Phrase(String.format("Rs. %.2f", bill.getTotalBill()), new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD)));
        chargesTable.addCell(amountCell);

        document.add(chargesTable);
        document.add(new Paragraph("\n"));

        // Add suggestions
        Paragraph suggestionsHeading = new Paragraph("ENERGY SAVING SUGGESTIONS");
        suggestionsHeading.setFont(new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD));
        document.add(suggestionsHeading);
        document.add(new Paragraph(suggestions));
        document.add(new Paragraph("\n"));

        // Add footer
        Paragraph footer = new Paragraph("Thank you for using our electricity bill management system.");
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setFont(new Font(Font.FontFamily.HELVETICA, 10));
        document.add(footer);

        document.close();
        return outputStream.toByteArray();
    }
}
