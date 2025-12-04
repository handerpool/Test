package com.example.p1.utils;

import android.content.Context;
import android.os.Environment;
import android.widget.Toast;

import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.pdmodel.PDPage;
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream;
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public class PdfExportUtil {

    public static String exportStatisticsToPdf(Context context,
                                               Map<String, Double> categoryData,
                                               double totalExpenses,
                                               double averageDaily,
                                               int transactionCount,
                                               double largestExpense,
                                               double budget) {

        String fileName = "statistiques_cashbuddy_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date()) + ".pdf";

        File file = new File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName);

        try {
            PDDocument document = new PDDocument();
            PDPage page = new PDPage();
            document.addPage(page);

            PDPageContentStream contentStream = new PDPageContentStream(document, page);

            // Set up margins and starting position
            float margin = 50;
            float yPosition = page.getMediaBox().getHeight() - margin;
            float leading = 14;

            // Title
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 18);
            contentStream.newLineAtOffset(margin, yPosition);
            contentStream.showText("Statistiques CashBuddy");
            contentStream.endText();
            yPosition -= leading * 2;

            // Date
            String currentDate = new SimpleDateFormat("dd/MM/yyyy à HH:mm", Locale.getDefault()).format(new Date());
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA, 10);
            contentStream.newLineAtOffset(margin, yPosition);
            contentStream.showText("Généré le: " + currentDate);
            contentStream.endText();
            yPosition -= leading * 2;

            // Summary Section
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
            contentStream.newLineAtOffset(margin, yPosition);
            contentStream.showText("Résumé du Mois");
            contentStream.endText();
            yPosition -= leading;

            // Summary Data
            addTextLine(contentStream, margin, yPosition, "Dépenses totales: " + String.format("%.2f DT", totalExpenses));
            yPosition -= leading;
            addTextLine(contentStream, margin, yPosition, "Moyenne quotidienne: " + String.format("%.2f DT", averageDaily));
            yPosition -= leading;
            addTextLine(contentStream, margin, yPosition, "Nombre de transactions: " + transactionCount);
            yPosition -= leading;
            addTextLine(contentStream, margin, yPosition, "Plus grosse dépense: " + String.format("%.2f DT", largestExpense));
            yPosition -= leading;
            addTextLine(contentStream, margin, yPosition, "Budget mensuel: " + String.format("%.2f DT", budget));
            yPosition -= leading;

            double budgetUsage = budget > 0 ? (totalExpenses / budget) * 100 : 0;
            String usageStatus = budgetUsage > 100 ? "Dépassé" : budgetUsage > 80 ? "Attention" : "Dans le budget";
            addTextLine(contentStream, margin, yPosition, "Utilisation du budget: " + String.format("%.1f%% (%s)", budgetUsage, usageStatus));
            yPosition -= leading * 2;

            // Category Breakdown
            if (categoryData != null && !categoryData.isEmpty()) {
                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
                contentStream.newLineAtOffset(margin, yPosition);
                contentStream.showText("Répartition par Catégorie");
                contentStream.endText();
                yPosition -= leading;

                for (Map.Entry<String, Double> entry : categoryData.entrySet()) {
                    double amount = entry.getValue();
                    double percentage = totalExpenses > 0 ? (amount / totalExpenses) * 100 : 0;

                    String categoryLine = String.format("- %s: %.2f DT (%.1f%%)",
                            entry.getKey(), amount, percentage);

                    addTextLine(contentStream, margin + 10, yPosition, categoryLine);
                    yPosition -= leading;

                    // Check if we need a new page
                    if (yPosition < margin + 100) {
                        contentStream.close();
                        page = new PDPage();
                        document.addPage(page);
                        contentStream = new PDPageContentStream(document, page);
                        yPosition = page.getMediaBox().getHeight() - margin;
                    }
                }
            }

            // Analysis Section
            yPosition -= leading;
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
            contentStream.newLineAtOffset(margin, yPosition);
            contentStream.showText("Analyse");
            contentStream.endText();
            yPosition -= leading;

            String analysisText = getAnalysisText(budgetUsage);
            addTextLine(contentStream, margin, yPosition, analysisText);
            yPosition -= leading * 2;

            // Footer
            contentStream.beginText();
            contentStream.setFont(PDType1Font.HELVETICA_OBLIQUE, 8);
            contentStream.newLineAtOffset(margin, yPosition);
            contentStream.showText("Généré par CashBuddy - Votre compagnon financier");
            contentStream.endText();

            contentStream.close();
            document.save(file);
            document.close();

            Toast.makeText(context, "PDF exporté avec succès!", Toast.LENGTH_SHORT).show();
            return file.getAbsolutePath();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Erreur lors de l'export PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return null;
        }
    }

    private static void addTextLine(PDPageContentStream contentStream, float x, float y, String text) throws IOException {
        contentStream.beginText();
        contentStream.setFont(PDType1Font.HELVETICA, 10);
        contentStream.newLineAtOffset(x, y);
        contentStream.showText(text);
        contentStream.endText();
    }

    private static String getAnalysisText(double budgetUsage) {
        if (budgetUsage > 100) {
            return "⚠️ Vous avez dépassé votre budget ce mois-ci. Essayez de réduire vos dépenses dans les catégories principales.";
        } else if (budgetUsage > 80) {
            return "📊 Vous approchez de la limite de votre budget. Surveillez vos dépenses pour les prochains jours.";
        } else if (budgetUsage > 50) {
            return "✅ Vous gérez bien votre budget. Continuez à suivre vos dépenses.";
        } else {
            return "🎉 Excellent! Vous êtes bien en dessous de votre budget. Vous économisez efficacement.";
        }
    }
}