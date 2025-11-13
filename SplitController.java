package com.example.splitbill.controller;

import com.example.splitbill.model.Member;
import com.example.splitbill.model.Transaction;
import com.example.splitbill.service.SplitService;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class SplitController {
    private final SplitService splitService;

    public SplitController(SplitService splitService) {
        this.splitService = splitService;
    }

    @PostMapping("/member")
    public Member addMember(@RequestBody Member m) {
        return splitService.addMember(m);
    }

    @GetMapping("/members")
    public List<Member> getMembers() {
        return splitService.getAll();
    }

    @DeleteMapping("/members")
    public void clear() {
        splitService.clearAll();
    }

    @GetMapping("/balance")
    public Map<String, Double> balance() {
        return splitService.computeBalance();
    }

    @GetMapping("/settle")
    public List<Transaction> settle() {
        return splitService.settle();
    }

    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportPdf() throws IOException {
        List<Member> members = splitService.getAll();
        List<Transaction> txns = splitService.settle();

        PDDocument doc = new PDDocument();
        PDPage page = new PDPage(PDRectangle.LETTER);
        doc.addPage(page);
        PDPageContentStream cs = new PDPageContentStream(doc, page);

        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA_BOLD, 16);
        cs.newLineAtOffset(50, 720);
        cs.showText("Split Bill Summary");
        cs.endText();

        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA, 12);
        cs.newLineAtOffset(50, 690);
        for (Member m : members) {
            cs.showText(String.format("%s paid: %.2f", m.getName(), m.getAmountPaid()));
            cs.newLineAtOffset(0, -15);
        }
        cs.endText();

        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA_BOLD, 13);
        cs.newLineAtOffset(50, 540);
        cs.showText("Settlements:");
        cs.endText();

        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA, 12);
        cs.newLineAtOffset(50, 520);
        for (Transaction t : txns) {
            cs.showText(String.format("%s pays %s : %.2f", t.getFrom(), t.getTo(), t.getAmount()));
            cs.newLineAtOffset(0, -15);
        }
        cs.endText();

        cs.close();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        doc.save(baos);
        doc.close();

        byte[] bytes = baos.toByteArray();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=split_summary.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(bytes);
    }
}
