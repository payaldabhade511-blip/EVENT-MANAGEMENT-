package ems;

import java.util.Properties;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.mail.*;
import javax.mail.internet.*;
import javax.activation.*;

// iText imports
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

public class EmailSender {

    private static final String FROM = "payaldabhade511@gmail.com";
    private static final String PASS = "rghnavblpdoabtbc";

    public static void sendBookingSlip(String to, String bId, String eName, String price, String eventDate, String venue) {
        
        String fileName = "Booking_Slip_" + bId + ".pdf";
        
        try {
            // --- STEP A: GENERATE PROFESSIONAL PDF ---
            Document document = new Document(PageSize.A4); // Full Page A4
            PdfWriter.getInstance(document, new FileOutputStream(fileName));
            document.open();

            // 1. Setup Fonts
            Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, BaseColor.DARK_GRAY);
            Font subFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.GRAY);
            Font tableHead = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.WHITE);
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 11, BaseColor.BLACK);

            // 2. Add Header
            Paragraph title = new Paragraph("EVENT MANAGEMENT SYSTEM", headFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph subTitle = new Paragraph("Official Confirmation Receipt", subFont);
            subTitle.setAlignment(Element.ALIGN_CENTER);
            subTitle.setSpacingAfter(20f);
            document.add(subTitle);

            // 3. Get Current Timestamp (Day, Date, Time)
            SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMMM yyyy 'at' hh:mm a");
            String generationTime = sdf.format(new Date());

            document.add(new Paragraph("Booking Confirmed on: " + generationTime, cellFont));
            document.add(new Paragraph("Customer Email: " + to, cellFont));
            document.add(new Paragraph("\n")); // Space

            // 4. Create Professional Table
            PdfPTable table = new PdfPTable(2); // 2 Columns
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);

            // Table Header Styling
            PdfPCell h1 = new PdfPCell(new Phrase("DESCRIPTION", tableHead));
            h1.setBackgroundColor(new BaseColor(44, 62, 80)); // Professional Navy
            h1.setPadding(8f);
            h1.setHorizontalAlignment(Element.ALIGN_CENTER);
            
            PdfPCell h2 = new PdfPCell(new Phrase("DETAILS", tableHead));
            h2.setBackgroundColor(new BaseColor(44, 62, 80));
            h2.setPadding(8f);
            h2.setHorizontalAlignment(Element.ALIGN_CENTER);

            table.addCell(h1);
            table.addCell(h2);

            // Add Data Rows
            addRow(table, "Booking Reference ID", bId, cellFont);
            addRow(table, "Event Name", eName, cellFont);
            addRow(table, "Scheduled Event Date", eventDate, cellFont);
            addRow(table, "Venue Location", venue, cellFont);
            
            // Total Row
            PdfPCell totalLbl = new PdfPCell(new Phrase("TOTAL AMOUNT PAID", cellFont));
            totalLbl.setPadding(10f);
            totalLbl.setBackgroundColor(BaseColor.LIGHT_GRAY);
            
            PdfPCell totalVal = new PdfPCell(new Phrase("RS." + price, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.RED)));
            totalVal.setPadding(10f);
            totalVal.setBackgroundColor(BaseColor.LIGHT_GRAY);
            totalVal.setHorizontalAlignment(Element.ALIGN_RIGHT);

            table.addCell(totalLbl);
            table.addCell(totalVal);

            document.add(table);

            // 5. Footer
            document.add(new Paragraph("\n\nNote: Please present this slip at the venue gate. This is a computer-generated document and does not require a signature."));
            
            Paragraph footer = new Paragraph("\nThank you for choosing EMS!", FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10));
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            document.close();

            // --- STEP B: EMAIL SENDING (WITH ATTACHMENT) ---
            Properties p = new Properties();
            p.put("mail.smtp.auth", "true");
            p.put("mail.smtp.starttls.enable", "true");
            p.put("mail.smtp.host", "smtp.gmail.com");
            p.put("mail.smtp.port", "587");

            Session s = Session.getInstance(p, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(FROM, PASS);
                }
            });

            Message msg = new MimeMessage(s);
            msg.setFrom(new InternetAddress(FROM));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            msg.setSubject("Booking Confirmed: " + eName + " (" + bId + ")");

            BodyPart messageBodyPart = new MimeBodyPart();
            messageBodyPart.setText("Dear Customer,\n\nYour booking is confirmed! Please find your official payment slip attached as a PDF.\n\nBest Regards,\nEMS Team");

            MimeBodyPart attachmentPart = new MimeBodyPart();
            DataSource source = new FileDataSource(fileName);
            attachmentPart.setDataHandler(new DataHandler(source));
            attachmentPart.setFileName(fileName);

            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(messageBodyPart);
            multipart.addBodyPart(attachmentPart);

            msg.setContent(multipart);
            Transport.send(msg);

            System.out.println("PROFESSIONAL PDF SLIP SENT SUCCESSFULLY");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Helper method to add table rows quickly
    private static void addRow(PdfPTable table, String key, String value, Font font) {
        PdfPCell c1 = new PdfPCell(new Phrase(key, font));
        c1.setPadding(8f);
        PdfPCell c2 = new PdfPCell(new Phrase(value, font));
        c2.setPadding(8f);
        table.addCell(c1);
        table.addCell(c2);
    }
}