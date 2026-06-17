package pe.edu.inicial.ai.service.evaluation;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inicial.ai.domain.*;
import pe.edu.inicial.ai.dto.BimestralEvaluationDtos.*;
import pe.edu.inicial.ai.repository.HeatmapEntryRepository;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BimestralEvaluationPdfService {
    private final BimestralEvaluationService evaluationService;
    private final HeatmapEntryRepository heatmapEntryRepository;

    public BimestralEvaluationPdfService(BimestralEvaluationService evaluationService,
                                         HeatmapEntryRepository heatmapEntryRepository) {
        this.evaluationService = evaluationService;
        this.heatmapEntryRepository = heatmapEntryRepository;
    }

    @Transactional(readOnly = true)
    public byte[] generatePdf(Long evaluationId) {
        BimestralEvaluation evaluation = evaluationService.getEvaluation(evaluationId);
        ConsolidatedResponse consolidated = evaluationService.getConsolidated(evaluationId);
        List<AnalysisResponse> analysis = evaluationService.getAnalysis(evaluationId);
        List<PlanRowResponse> planRows = evaluationService.getPlan(evaluationId);
        List<HeatmapEntry> heatmapEntries = heatmapEntryRepository
                .findByEvaluationIdOrderByStudentFullNameAscCompetencyAreaAscCompetencyNameAsc(evaluationId);

        String html = buildHtml(evaluation, consolidated, heatmapEntries, analysis, planRows);

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.withHtmlContent(html, null);
            builder.toStream(outputStream);
            builder.run();
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("No se pudo generar el PDF: " + e.getMessage(), e);
        }
    }

    private String buildHtml(BimestralEvaluation evaluation, ConsolidatedResponse consolidated,
                             List<HeatmapEntry> heatmapEntries, List<AnalysisResponse> analysis,
                             List<PlanRowResponse> planRows) {
        return """
                <!DOCTYPE html>
                <html lang=\"es\">
                <head>
                  <meta charset=\"UTF-8\" />
                  <style>
                    @page { size: A4 landscape; margin: 18mm 12mm; }
                    body { font-family: Arial, Helvetica, sans-serif; font-size: 10px; color: #1e2432; }
                    h1 { text-align: center; font-size: 20px; letter-spacing: .04em; margin-bottom: 6px; }
                    h2 { font-size: 14px; margin: 18px 0 8px; color: #243b6b; }
                    h3 { font-size: 12px; margin: 12px 0 6px; }
                    .meta { width: 100%; border-collapse: collapse; margin: 10px 0 14px; }
                    .meta td { border: 1px solid #9fb2c9; padding: 6px; }
                    .table { width: 100%; border-collapse: collapse; margin-bottom: 12px; }
                    .table th, .table td { border: 1px solid #7d8da3; padding: 5px; vertical-align: top; }
                    .table th { background: #dce8f5; text-align: center; }
                    .center { text-align: center; }
                    .logrado { background: #c8edc1; }
                    .proceso { background: #fff78a; }
                    .inicio { background: #ff6767; color: #fff; }
                    .no-evaluado { background: #eceff5; color: #687083; }
                    .small { font-size: 8px; }
                    .page-break { page-break-before: always; }
                    .consolidated-title {
                      text-align: center;
                      color: #c00000;
                      font-size: 16px;
                      font-weight: bold;
                      margin: 12px 0 14px;
                      text-transform: uppercase;
                    }
                
                    .consolidated-excel {
                      width: 100%;
                      border-collapse: collapse;
                      table-layout: fixed;
                      font-size: 8px;
                      margin-bottom: 18px;
                    }
                
                    .consolidated-excel th,
                    .consolidated-excel td {
                      border: 1.4px solid #111;
                      padding: 4px;
                      vertical-align: middle;
                    }
                
                    .consolidated-excel th {
                      background: #dce8f5;
                      text-align: center;
                      font-weight: bold;
                    }
                
                    .area-cell {
                      background: #dce8f5;
                      text-align: center;
                      font-weight: bold;
                      text-transform: uppercase;
                    }
                
                    .competency-cell {
                      text-align: left;
                      font-size: 7.5px;
                    }
                
                    .col-ad {
                      background: #ffffff;
                    }
                
                    .col-a {
                      background: #c8edc1;
                    }
                
                    .col-b {
                      background: #fff98c;
                    }
                
                    .col-c {
                      background: #ff6666;
                    }
                
                    .center {
                      text-align: center;
                    }
                
                    .chart-grid {
                      display: table;
                      width: 100%;
                      border-spacing: 14px;
                    }
                
                    .chart-row {
                      display: table-row;
                    }
                
                    .chart-cell {
                      display: table-cell;
                      width: 50%;
                      text-align: center;
                      vertical-align: top;
                      padding-bottom: 12px;
                    }
                
                    .chart-cell img {
                      width: 360px;
                      height: auto;
                    }
                  </style>
                </head>
                <body>
                """
                + cover(evaluation, consolidated)
                + consolidatedExcelStyleTable(evaluation, consolidated)
                + consolidatedCharts(consolidated)
                + heatmapTable(heatmapEntries)
                + analysisTable(analysis)
                + planTable(planRows)
                + "</body></html>";
    }

    private String cover(BimestralEvaluation evaluation, ConsolidatedResponse consolidated) {
        return """
                <h1>REPORTE BIMESTRAL DE EVALUACIÓN</h1>
                <table class=\"meta\">
                  <tr><td><b>Título</b></td><td>%s</td><td><b>Año</b></td><td>%s</td></tr>
                  <tr><td><b>Bimestre</b></td><td>%s</td><td><b>Edad</b></td><td>%s años</td></tr>
                  <tr><td><b>Aula</b></td><td>%s</td><td><b>Sección</b></td><td>%s</td></tr>
                  <tr><td><b>Estudiantes</b></td><td>%s</td><td><b>Competencias</b></td><td>%s</td></tr>
                </table>
                """.formatted(
                esc(evaluation.getTitle()),
                evaluation.getSchoolYear(),
                displayBimester(evaluation.getBimester()),
                evaluation.getAge(),
                esc(evaluation.getClassroom()),
                esc(evaluation.getSection()),
                consolidated.totalStudents(),
                consolidated.totalCompetencies()
        );
    }
    
    private String consolidatedExcelStyleTable(BimestralEvaluation evaluation, ConsolidatedResponse consolidated) {

        List<ConsolidatedCompetencyResponse> rows = consolidated.competencies();

        String title = "CONSOLIDADO DE LOS RESULTADOS DE LA EVALUACIÓN "
                + displayBimester(evaluation.getBimester()).toUpperCase(Locale.ROOT)
                + " - "
                + evaluation.getAge()
                + " AÑOS "
                + esc(evaluation.getClassroom()).toUpperCase(Locale.ROOT)
                + " - "
                + esc(evaluation.getSection()).toUpperCase(Locale.ROOT);

        Map<AreaCurricular, Integer> areaRowspan = new LinkedHashMap<>();

        for (ConsolidatedCompetencyResponse row : rows) {
            areaRowspan.merge(row.area(), 1, Integer::sum);
        }

        Set<AreaCurricular> printedAreas = new HashSet<>();

        StringBuilder sb = new StringBuilder();

        sb.append("<h1 class=\"consolidated-title\">")
                .append(title)
                .append("</h1>");

        sb.append("<table class=\"consolidated-excel\">");

        sb.append("""
            <thead>
              <tr>
                <th rowspan="3" style="width: 11%;">ÁREA<br/>CURRICULAR</th>
                <th rowspan="3" style="width: 21%;">COMPETENCIA</th>
                <th rowspan="3" style="width: 8%;">N°<br/>Matriculados</th>
                <th rowspan="3" style="width: 8%;">N°<br/>Evaluados</th>
                <th colspan="8">3 Años</th>
              </tr>
              <tr>
                <th colspan="2" class="col-ad">AD</th>
                <th colspan="2" class="col-a">A</th>
                <th colspan="2" class="col-b">B</th>
                <th colspan="2" class="col-c">C</th>
              </tr>
              <tr>
                <th class="col-ad">N°</th>
                <th class="col-ad">%</th>
                <th class="col-a">N°</th>
                <th class="col-a">%</th>
                <th class="col-b">N°</th>
                <th class="col-b">%</th>
                <th class="col-c">N°</th>
                <th class="col-c">%</th>
              </tr>
            </thead>
            <tbody>
            """);

        for (ConsolidatedCompetencyResponse row : rows) {

            int matriculados = row.totalStudents();
            int noEvaluados = row.noEvaluadoCount();
            int evaluados = Math.max(matriculados - noEvaluados, 0);

            int adCount = 0;
            double adPercent = 0.0;

            int aCount = row.logradoCount();
            double aPercent = row.logradoPercent();

            int bCount = row.procesoCount();
            double bPercent = row.procesoPercent();

            int cCount = row.inicioCount();
            double cPercent = row.inicioPercent();

            sb.append("<tr>");

            if (printedAreas.add(row.area())) {
                sb.append("<td class=\"area-cell\" rowspan=\"")
                        .append(areaRowspan.get(row.area()))
                        .append("\">")
                        .append(esc(displayArea(row.area()).toUpperCase(Locale.ROOT)))
                        .append("</td>");
            }

            sb.append("<td class=\"competency-cell\">")
                    .append(esc(row.competencyName()))
                    .append("</td>");

            sb.append("<td class=\"center\">").append(matriculados).append("</td>");
            sb.append("<td class=\"center\">").append(evaluados).append("</td>");

            sb.append("<td class=\"center col-ad\">").append(adCount).append("</td>");
            sb.append("<td class=\"center col-ad\">").append(formatPercent(adPercent)).append("</td>");

            sb.append("<td class=\"center col-a\">").append(aCount).append("</td>");
            sb.append("<td class=\"center col-a\">").append(formatPercent(aPercent)).append("</td>");

            sb.append("<td class=\"center col-b\">").append(bCount).append("</td>");
            sb.append("<td class=\"center col-b\">").append(formatPercent(bPercent)).append("</td>");

            sb.append("<td class=\"center col-c\">").append(cCount).append("</td>");
            sb.append("<td class=\"center col-c\">").append(formatPercent(cPercent)).append("</td>");

            sb.append("</tr>");
        }

        sb.append("</tbody></table>");

        return sb.toString();
    }

    private String consolidatedCharts(ConsolidatedResponse consolidated) {
        StringBuilder sb = new StringBuilder();

        sb.append("<h2>GRÁFICOS SEGÚN PORCENTAJES</h2>");
        sb.append("<div class=\"chart-grid\">");

        Map<AreaCurricular, Integer> competencyCounter = new EnumMap<>(AreaCurricular.class);

        int index = 0;

        for (ConsolidatedCompetencyResponse row : consolidated.competencies()) {

            int number = competencyCounter.merge(row.area(), 1, Integer::sum);

            String chartTitle = displayArea(row.area()).toUpperCase(Locale.ROOT)
                    + ": Competencia "
                    + number;

            int adCount = 0;
            int aCount = row.logradoCount();
            int bCount = row.procesoCount();
            int cCount = row.inicioCount();

            if (index % 2 == 0) {
                sb.append("<div class=\"chart-row\">");
            }

            sb.append("<div class=\"chart-cell\">")
                    .append("<img src=\"")
                    .append(createPieChartBase64(chartTitle, adCount, aCount, bCount, cCount))
                    .append("\" />")
                    .append("</div>");

            if (index % 2 == 1) {
                sb.append("</div>");
            }

            index++;
        }

        if (index % 2 == 1) {
            sb.append("<div class=\"chart-cell\"></div></div>");
        }

        sb.append("</div>");

        return sb.toString();
    }

    private String createPieChartBase64(String title, int adCount, int aCount, int bCount, int cCount) {
        try {
            int width = 520;
            int height = 300;

            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();

            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color white = Color.WHITE;
            Color black = new Color(40, 40, 40);
            Color adColor = new Color(76, 130, 190);
            Color aColor = new Color(198, 239, 206);
            Color bColor = new Color(255, 255, 153);
            Color cColor = new Color(255, 102, 102);

            g.setColor(white);
            g.fillRect(0, 0, width, height);

            g.setColor(black);
            g.setFont(new Font("Arial", Font.BOLD, 15));
            drawCenteredString(g, title, width / 2, 24);

            int total = adCount + aCount + bCount + cCount;

            int pieX = 70;
            int pieY = 60;
            int pieSize = 170;

            if (total == 0) {
                g.setColor(new Color(230, 230, 230));
                g.fillOval(pieX, pieY, pieSize, pieSize);
                g.setColor(black);
                g.drawOval(pieX, pieY, pieSize, pieSize);
            } else {
                int startAngle = 90;

                int adAngle = angle(adCount, total);
                int aAngle = angle(aCount, total);
                int bAngle = angle(bCount, total);

                int usedAngle = adAngle + aAngle + bAngle;
                int cAngle = 360 - usedAngle;

                g.setColor(adColor);
                g.fillArc(pieX, pieY, pieSize, pieSize, startAngle, -adAngle);
                startAngle -= adAngle;

                g.setColor(aColor);
                g.fillArc(pieX, pieY, pieSize, pieSize, startAngle, -aAngle);
                startAngle -= aAngle;

                g.setColor(bColor);
                g.fillArc(pieX, pieY, pieSize, pieSize, startAngle, -bAngle);
                startAngle -= bAngle;

                g.setColor(cColor);
                g.fillArc(pieX, pieY, pieSize, pieSize, startAngle, -cAngle);
            }

            g.setColor(new Color(130, 130, 130));
            g.drawOval(pieX, pieY, pieSize, pieSize);

            int legendX = 310;
            int legendY = 85;

            drawLegend(g, legendX, legendY, adColor, "3 AÑOS AD", adCount, total);
            drawLegend(g, legendX, legendY + 28, aColor, "3 AÑOS A", aCount, total);
            drawLegend(g, legendX, legendY + 56, bColor, "3 AÑOS B", bCount, total);
            drawLegend(g, legendX, legendY + 84, cColor, "3 AÑOS C", cCount, total);

            g.dispose();

            ByteArrayOutputStream output = new ByteArrayOutputStream();
            ImageIO.write(image, "png", output);

            return "data:image/png;base64," + Base64.getEncoder().encodeToString(output.toByteArray());

        } catch (Exception e) {
            throw new RuntimeException("No se pudo generar gráfico del consolidado: " + e.getMessage(), e);
        }
    }
    private int angle(int value, int total) {
        if (total <= 0 || value <= 0) {
            return 0;
        }

        return (int) Math.round((value * 360.0) / total);
    }

    private void drawLegend(Graphics2D g,
                            int x,
                            int y,
                            Color color,
                            String label,
                            int count,
                            int total) {
        g.setColor(color);
        g.fillRect(x, y - 10, 12, 12);

        g.setColor(new Color(80, 80, 80));
        g.setFont(new Font("Arial", Font.PLAIN, 12));

        String text = label + "  " + formatPercent(calculatePercent(count, total));

        g.drawString(text, x + 18, y);
    }

    private double calculatePercent(int count, int total) {
        if (total <= 0) {
            return 0.0;
        }

        return (count * 100.0) / total;
    }

    private void drawCenteredString(Graphics2D g, String text, int centerX, int y) {
        int textWidth = g.getFontMetrics().stringWidth(text);
        g.drawString(text, centerX - textWidth / 2, y);
    }

    private String formatPercent(double value) {
        return String.format(Locale.US, "%.2f%%", value);
    }

    private String heatmapTable(List<HeatmapEntry> entries) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"page-break\"></div><h2>2. Mapa de calor</h2>");
        if (entries.isEmpty()) {
            sb.append("<p>No se registraron mediciones en el mapa de calor.</p>");
            return sb.toString();
        }

        List<Competency> competencies = entries.stream()
                .map(HeatmapEntry::getCompetency)
                .collect(Collectors.toMap(Competency::getId, c -> c, (a, b) -> a, TreeMap::new))
                .values()
                .stream()
                .toList();

        Map<String, Map<Long, HeatmapLevel>> rows = new TreeMap<>();
        for (HeatmapEntry entry : entries) {
            rows.computeIfAbsent(entry.getStudent().getFullName(), key -> new TreeMap<>())
                    .put(entry.getCompetency().getId(), entry.getLevel());
        }

        sb.append("<table class=\"table small\"><thead><tr><th>Alumno</th>");
        for (Competency competency : competencies) {
            sb.append("<th>").append(esc(displayArea(competency.getArea()))).append("<br/>")
                    .append(esc(competency.getName())).append("</th>");
        }
        sb.append("</tr></thead><tbody>");
        for (Map.Entry<String, Map<Long, HeatmapLevel>> row : rows.entrySet()) {
            sb.append("<tr>").append(td(row.getKey()));
            for (Competency competency : competencies) {
                HeatmapLevel level = row.getValue().getOrDefault(competency.getId(), HeatmapLevel.NO_EVALUADO);
                sb.append("<td class=\"").append(cssClass(level)).append(" center\">")
                        .append(displayLevel(level)).append("</td>");
            }
            sb.append("</tr>");
        }
        sb.append("</tbody></table>");
        return sb.toString();
    }

    private String analysisTable(List<AnalysisResponse> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"page-break\"></div><h2>3. Análisis de resultados</h2>");
        if (rows.isEmpty()) {
            sb.append("<p>No se ha generado el análisis.</p>");
            return sb.toString();
        }
        sb.append("<table class=\"table\"><thead><tr><th>Área</th><th>Competencia</th><th>Logro</th><th>Dificultad</th><th>Necesidad</th><th>Recomendación</th></tr></thead><tbody>");
        for (AnalysisResponse row : rows) {
            sb.append("<tr>")
                    .append(td(displayArea(row.area())))
                    .append(td(row.competencyName()))
                    .append(td(row.achievedSummary()))
                    .append(td(row.difficultySummary()))
                    .append(td(row.needsSummary()))
                    .append(td(row.recommendation()))
                    .append("</tr>");
        }
        sb.append("</tbody></table>");
        return sb.toString();
    }

    private String planTable(List<PlanRowResponse> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"page-break\"></div><h2>4. Plan de mejora</h2>");
        if (rows.isEmpty()) {
            sb.append("<p>No se ha generado el plan de mejora.</p>");
            return sb.toString();
        }
        sb.append("<table class=\"table\"><thead><tr><th>Área</th><th>Problema</th><th>Meta</th><th>Acción de mejora</th><th>Actividades</th><th>Responsable</th><th>Cronograma</th><th>Evidencia</th></tr></thead><tbody>");
        for (PlanRowResponse row : rows) {
            sb.append("<tr>")
                    .append(td(displayArea(row.area())))
                    .append(td(row.problem()))
                    .append(td(row.goal()))
                    .append(td(row.improvementAction()))
                    .append(td(row.activities()))
                    .append(td(row.responsible()))
                    .append(td(row.schedule()))
                    .append(td(row.evidence()))
                    .append("</tr>");
        }
        sb.append("</tbody></table>");
        return sb.toString();
    }

    private String td(Object value) {
        return "<td>" + esc(String.valueOf(value == null ? "" : value)) + "</td>";
    }

    private String tdc(Object value) {
        return "<td class=\"center\">" + esc(String.valueOf(value == null ? "" : value)) + "</td>";
    }

    private String esc(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;")
                .replace("\n", "<br/>");
    }

    private String cssClass(HeatmapLevel level) {
        return switch (level) {
            case LOGRADO -> "logrado";
            case PROCESO -> "proceso";
            case INICIO -> "inicio";
            case NO_EVALUADO -> "no-evaluado";
        };
    }

    private String displayLevel(HeatmapLevel level) {
        return switch (level) {
            case LOGRADO -> "LOGRADO";
            case PROCESO -> "PROCESO";
            case INICIO -> "INICIO";
            case NO_EVALUADO -> "NO EVALUADO";
        };
    }

    private String displayBimester(Bimester bimester) {
        return switch (bimester) {
            case DIAGNOSTICA -> "Evaluación Diagnostica";
            case I_BIMESTRE -> "I Bimestre";
            case II_BIMESTRE -> "II Bimestre";
            case III_BIMESTRE -> "III Bimestre";
            case IV_BIMESTRE -> "IV Bimestre";
        };
    }

    private String displayArea(AreaCurricular area) {
        if (area == null) return "";
        return switch (area) {
            case PERSONAL_SOCIAL -> "Personal Social";
            case PSICOMOTRICIDAD -> "Psicomotricidad";
            case COMUNICACION -> "Comunicación";
            case MATEMATICA -> "Matemática";
            case CIENCIA_TECNOLOGIA -> "Ciencia y Tecnología";
            case ENTORNOS_VIRTUALES_TIC -> "Entornos virtuales TIC";
            case APRENDIZAJE_AUTONOMO -> "Aprendizaje autónomo";
        };
    }
}
