package com.hrms.service;

import com.hrms.entity.Payroll;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;

@Service
public class PayslipPdfService {

    public byte[] generate(Payroll payroll) {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDType1Font regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

            float margin = 50;
            float y = page.getMediaBox().getHeight() - margin;
            float lineHeight = 18;

            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                y = writeLine(content, bold, 16, margin, y, "HRMS - Payslip");
                y -= lineHeight;
                y = writeLine(content, regular, 11, margin, y, "Employee: " + payroll.getEmployee().getFirstName() + " " + payroll.getEmployee().getLastName());
                y = writeLine(content, regular, 11, margin, y, "Employee Code: " + payroll.getEmployee().getEmployeeCode());
                y = writeLine(content, regular, 11, margin, y, "Pay Period: " + payroll.getPayPeriod());
                y -= lineHeight;

                y = writeLine(content, bold, 12, margin, y, "Earnings");
                y = writeLine(content, regular, 11, margin, y, "Basic Salary: " + formatAmount(payroll.getBasicSalary()));
                y = writeLine(content, regular, 11, margin, y, "Allowances: " + formatAmount(payroll.getAllowances()));
                if (payroll.getUnpaidLeaveDays().compareTo(BigDecimal.ZERO) > 0) {
                    y = writeLine(content, regular, 11, margin, y,
                            "Unpaid Leave Deduction (" + payroll.getUnpaidLeaveDays() + " day(s)): -" + formatAmount(payroll.getUnpaidLeaveDeduction()));
                }
                y -= lineHeight;

                y = writeLine(content, bold, 12, margin, y, "Deductions");
                y = writeLine(content, regular, 11, margin, y, "Provident Fund / Professional Tax / Insurance: " + formatAmount(payroll.getDeductions()));
                y = writeLine(content, regular, 11, margin, y, "Estimated TDS: " + formatAmount(payroll.getTdsAmount()));
                y -= lineHeight;

                y = writeLine(content, bold, 14, margin, y, "Net Pay: " + formatAmount(payroll.getNetPay()));
                y -= lineHeight * 2;
                writeLine(content, regular, 9, margin, y, "This is a system-generated payslip. TDS shown is an illustrative estimate, not a statutory filing.");
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to generate payslip PDF", e);
        }
    }

    private float writeLine(PDPageContentStream content, PDType1Font font, float fontSize, float x, float y, String text)
            throws IOException {
        content.beginText();
        content.setFont(font, fontSize);
        content.newLineAtOffset(x, y);
        content.showText(text);
        content.endText();
        return y - fontSize - 4;
    }

    private String formatAmount(BigDecimal amount) {
        return amount != null ? amount.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString() : "0.00";
    }
}
