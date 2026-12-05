package org.ppke.itk.irrigasense;

import static org.ppke.itk.irrigasense.ApiModels.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Component;

@Component
public class PdfReport {
    public byte[] create(FieldView field, Recommendation recommendation, List<ReadingView> readings) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("Field: " + field.name());
        lines.add("Crop: " + field.cropType());
        lines.add("Area: " + field.areaM2() + " m2");
        lines.add("Threshold: " + field.thresholdPct() + "%");
        lines.add("Latest moisture: " + (recommendation.latestMoisturePct() == null ? "No data" : recommendation.latestMoisturePct() + "%"));
        lines.add("Recommendation: " + recommendation.status());
        lines.add("");
        lines.add("Latest readings (UTC, up to 10):");
        readings.stream().limit(10).forEach(r -> lines.add(r.recordedAt() + "   " + r.moisturePct() + "%"));
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(); document.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.beginText();
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 18);
                content.newLineAtOffset(50, 730); content.showText("IrrigaSense - Field Report");
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 11);
                content.setLeading(20); content.newLine();
                for (String line : lines) {
                    // Standard PDF fonts support ASCII; replace unexpected glyphs and bound line length.
                    String safe = java.text.Normalizer.normalize(line, java.text.Normalizer.Form.NFD)
                        .replaceAll("\\p{M}", "").replaceAll("[^\\x20-\\x7E]", "?");
                    content.showText(safe.substring(0, Math.min(safe.length(), 80))); content.newLine();
                }
                content.endText();
            }
            document.save(output); return output.toByteArray();
        }
    }
}
