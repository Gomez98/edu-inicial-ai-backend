package pe.edu.inicial.ai.service.evaluation;

import org.apache.poi.util.Units;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inicial.ai.domain.*;
import pe.edu.inicial.ai.dto.BimestralEvaluationDtos.*;
import pe.edu.inicial.ai.repository.HeatmapEntryRepository;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BimestralEvaluationDocxService {

    private final BimestralEvaluationService evaluationService;
    private final HeatmapEntryRepository heatmapEntryRepository;

    public BimestralEvaluationDocxService(
            BimestralEvaluationService evaluationService,
            HeatmapEntryRepository heatmapEntryRepository
    ) {
        this.evaluationService = evaluationService;
        this.heatmapEntryRepository = heatmapEntryRepository;
    }

    @Transactional(readOnly = true)
    public byte[] generateDocx(Long evaluationId) {
        BimestralEvaluation evaluation = evaluationService.getEvaluation(evaluationId);
        ConsolidatedResponse consolidated = evaluationService.getConsolidated(evaluationId);
        List<AnalysisResponse> analysis = evaluationService.getAnalysis(evaluationId);
        List<PlanRowResponse> planRows = evaluationService.getPlan(evaluationId);

        List<HeatmapEntry> heatmapEntries = heatmapEntryRepository
                .findByEvaluationIdOrderByStudentFullNameAscCompetencyAreaAscCompetencyNameAsc(evaluationId);

        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            createCover(document, evaluation, consolidated);
            addPageBreak(document);

            createHeatmapSection(document, evaluation, heatmapEntries);
            addPageBreak(document);

            createConsolidatedSection(document, evaluation, consolidated);
            addPageBreak(document);

            createAreaResultsSections(document, evaluation, consolidated);
            addPageBreak(document);

            createQualitativeAnalysisSection(document, evaluation, analysis);
            addPageBreak(document);

            createNeedsAndPlanSection(document, evaluation, planRows);

            document.write(outputStream);
            return outputStream.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("No se pudo generar el documento Word: " + e.getMessage(), e);
        }
    }

    private void createCover(XWPFDocument document,
                             BimestralEvaluation evaluation,
                             ConsolidatedResponse consolidated) {

        addCenteredTitle(document,
                "CUADRO DE SISTEMATIZACIÓN DE LOS RESULTADOS\n" +
                        "DE LA EVALUACIÓN " + displayBimester(evaluation.getBimester()).toUpperCase() +
                        " DEL AULA\n" +
                        evaluation.getSection().toUpperCase() +
                        " DE LA EDAD DE " + evaluation.getAge() + " AÑOS " +
                        evaluation.getClassroom().toUpperCase(),
                18
        );

        addSpacing(document, 2);

        addHeading(document, "I. DATOS GENERALES:", 12);

        XWPFTable table = document.createTable(6, 2);
        setTableWidth(table, "80%");

        setCellText(table.getRow(0).getCell(0), "1.1 UGEL");
        setCellText(table.getRow(0).getCell(1), "-------");

        setCellText(table.getRow(1).getCell(0), "1.2 I.E.I");
        setCellText(table.getRow(1).getCell(1), "--------");

        setCellText(table.getRow(2).getCell(0), "1.3 DIRECTORA");
        setCellText(table.getRow(2).getCell(1), "--------");

        setCellText(table.getRow(3).getCell(0), "1.4 DOCENTE");
        setCellText(table.getRow(3).getCell(1), "Docente responsable");

        setCellText(table.getRow(4).getCell(0), "1.5 SECCIÓN");
        setCellText(table.getRow(4).getCell(1), evaluation.getSection());

        setCellText(table.getRow(5).getCell(0), "1.6 N° DE NIÑOS");
        setCellText(table.getRow(5).getCell(1), consolidated.totalStudents() + " niños");

        addSpacing(document, 2);

        addParagraph(document,
                "El presente reporte estadístico de la evaluación " +
                        displayBimester(evaluation.getBimester()).toLowerCase() +
                        " obtenida en los niños y niñas de " + evaluation.getAge() +
                        " años de la sección " + evaluation.getSection() +
                        ", tiene como propósito visualizar los avances, dificultades y necesidades de aprendizaje de los estudiantes, " +
                        "a partir del registro del mapa de calor, el consolidado de resultados y el análisis pedagógico correspondiente. " +
                        "Esta información permitirá tomar decisiones oportunas para fortalecer el desarrollo de las competencias y orientar el plan de mejora.",
                11
        );
    }

    private void createHeatmapSection(XWPFDocument document,
                                      BimestralEvaluation evaluation,
                                      List<HeatmapEntry> entries) {

        addCenteredTitle(document, "REGISTRO DEL DESARROLLO DEL NIVEL DE COMPETENCIAS\nMAPA DE CALOR", 14);

        if (entries.isEmpty()) {
            addParagraph(document, "No se registraron datos en el mapa de calor.", 11);
            return;
        }

        List<Competency> competencies = entries.stream()
                .map(HeatmapEntry::getCompetency)
                .collect(Collectors.toMap(
                        Competency::getId,
                        c -> c,
                        (a, b) -> a,
                        LinkedHashMap::new
                ))
                .values()
                .stream()
                .toList();

        Map<String, Map<Long, HeatmapLevel>> studentRows = new LinkedHashMap<>();

        for (HeatmapEntry entry : entries) {
            studentRows.computeIfAbsent(entry.getStudent().getFullName(), key -> new LinkedHashMap<>())
                    .put(entry.getCompetency().getId(), entry.getLevel());
        }

        XWPFTable table = document.createTable(studentRows.size() + 1, competencies.size() + 2);
        setTableWidth(table, "100%");

        XWPFTableRow header = table.getRow(0);
        setHeaderCell(header.getCell(0), "N°");
        setHeaderCell(header.getCell(1), "Apellidos y Nombres");

        for (int i = 0; i < competencies.size(); i++) {
            Competency competency = competencies.get(i);
            setHeaderCell(header.getCell(i + 2),
                    displayArea(competency.getArea()) + "\n" + competency.getName());
        }

        int rowIndex = 1;
        int order = 1;

        for (Map.Entry<String, Map<Long, HeatmapLevel>> row : studentRows.entrySet()) {
            XWPFTableRow tableRow = table.getRow(rowIndex);

            setCellText(tableRow.getCell(0), String.valueOf(order));
            setCellText(tableRow.getCell(1), row.getKey());

            for (int i = 0; i < competencies.size(); i++) {
                Competency competency = competencies.get(i);
                HeatmapLevel level = row.getValue().getOrDefault(competency.getId(), HeatmapLevel.NO_EVALUADO);

                XWPFTableCell cell = tableRow.getCell(i + 2);
                setCellText(cell, displayLevel(level));
                setLevelColor(cell, level);
            }

            rowIndex++;
            order++;
        }
    }

    private void createConsolidatedSection(XWPFDocument document,
                                           BimestralEvaluation evaluation,
                                           ConsolidatedResponse consolidated) {

        addCenteredTitle(document,
                "CUADRO DE SISTEMATIZACIÓN DE LOS RESULTADOS CUANTITATIVOS DEL AULA " +
                        evaluation.getSection().toUpperCase() +
                        " DE LA EDAD DE " + evaluation.getAge() + " AÑOS " +
                        evaluation.getClassroom().toUpperCase(),
                14
        );

        List<ConsolidatedCompetencyResponse> rows = consolidated.competencies();

        XWPFTable table = document.createTable(rows.size() + 2, 10);
        setTableWidth(table, "100%");

        XWPFTableRow header1 = table.getRow(0);
        setHeaderCell(header1.getCell(0), "ÁREA");
        setHeaderCell(header1.getCell(1), "COMPETENCIA");
        setHeaderCell(header1.getCell(2), "LOGRADO\nCANTIDAD");
        setHeaderCell(header1.getCell(3), "LOGRADO\n%");
        setHeaderCell(header1.getCell(4), "PROCESO\nCANTIDAD");
        setHeaderCell(header1.getCell(5), "PROCESO\n%");
        setHeaderCell(header1.getCell(6), "INICIO\nCANTIDAD");
        setHeaderCell(header1.getCell(7), "INICIO\n%");
        setHeaderCell(header1.getCell(8), "TOTAL");
        setHeaderCell(header1.getCell(9), "TOTAL %");

        int index = 1;

        for (ConsolidatedCompetencyResponse row : rows) {
            XWPFTableRow tr = table.getRow(index);

            setCellText(tr.getCell(0), displayArea(row.area()));
            setCellText(tr.getCell(1), row.competencyName());

            setCellText(tr.getCell(2), String.valueOf(row.logradoCount()));
            setCellText(tr.getCell(3), formatPercent(row.logradoPercent()));

            setCellText(tr.getCell(4), String.valueOf(row.procesoCount()));
            setCellText(tr.getCell(5), formatPercent(row.procesoPercent()));

            setCellText(tr.getCell(6), String.valueOf(row.inicioCount()));
            setCellText(tr.getCell(7), formatPercent(row.inicioPercent()));

            setCellText(tr.getCell(8), String.valueOf(row.totalStudents()));
            setCellText(tr.getCell(9), "100 %");

            setCellColor(tr.getCell(2), "C6EFCE");
            setCellColor(tr.getCell(3), "C6EFCE");

            setCellColor(tr.getCell(4), "FFFF99");
            setCellColor(tr.getCell(5), "FFFF99");

            setCellColor(tr.getCell(6), "FF6666");
            setCellColor(tr.getCell(7), "FF6666");

            index++;
        }
    }

    private void createAreaResultsSections(XWPFDocument document,
                                           BimestralEvaluation evaluation,
                                           ConsolidatedResponse consolidated) throws Exception {

        Map<AreaCurricular, List<ConsolidatedCompetencyResponse>> grouped = consolidated.competencies()
                .stream()
                .collect(Collectors.groupingBy(
                        ConsolidatedCompetencyResponse::area,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        for (Map.Entry<AreaCurricular, List<ConsolidatedCompetencyResponse>> entry : grouped.entrySet()) {
            addPageBreak(document);

            AreaCurricular area = entry.getKey();
            List<ConsolidatedCompetencyResponse> rows = entry.getValue();

            addCenteredTitle(document, "ÁREA DE " + displayArea(area).toUpperCase(), 14);

            addParagraph(document,
                    "Resultados del área de " + displayArea(area).toLowerCase() +
                            " en las competencias de la edad de " + evaluation.getAge() +
                            " años, según evaluación realizada, son los siguientes resultados:",
                    11
            );

            XWPFTable table = document.createTable(rows.size() + 1, 8);
            setTableWidth(table, "80%");

            XWPFTableRow header = table.getRow(0);
            setHeaderCell(header.getCell(0), displayArea(area).toUpperCase());
            setHeaderCell(header.getCell(1), "A");
            setHeaderCell(header.getCell(2), "%");
            setHeaderCell(header.getCell(3), "B");
            setHeaderCell(header.getCell(4), "%");
            setHeaderCell(header.getCell(5), "C");
            setHeaderCell(header.getCell(6), "%");
            setHeaderCell(header.getCell(7), "TOTAL");

            int index = 1;
            int competencyNumber = 1;

            for (ConsolidatedCompetencyResponse row : rows) {
                XWPFTableRow tr = table.getRow(index);

                setCellText(tr.getCell(0), "COMPETENCIA " + competencyNumber + ":\n" + row.competencyName());
                setCellText(tr.getCell(1), String.valueOf(row.logradoCount()));
                setCellText(tr.getCell(2), formatPercent(row.logradoPercent()));
                setCellText(tr.getCell(3), String.valueOf(row.procesoCount()));
                setCellText(tr.getCell(4), formatPercent(row.procesoPercent()));
                setCellText(tr.getCell(5), String.valueOf(row.inicioCount()));
                setCellText(tr.getCell(6), formatPercent(row.inicioPercent()));
                setCellText(tr.getCell(7), row.totalStudents() + "\n100 %");

                setCellColor(tr.getCell(1), "C6EFCE");
                setCellColor(tr.getCell(2), "C6EFCE");
                setCellColor(tr.getCell(3), "FFFF99");
                setCellColor(tr.getCell(4), "FFFF99");
                setCellColor(tr.getCell(5), "FF6666");
                setCellColor(tr.getCell(6), "FF6666");

                index++;
                competencyNumber++;
            }

            addParagraph(document, "GRÁFICOS SEGÚN PORCENTAJES:", 11);

            for (ConsolidatedCompetencyResponse row : rows) {
                byte[] chart = createPieChartImage(
                        displayArea(row.area()).toUpperCase() + ": Competencia " + competencyNumber,
                        row.logradoCount(),
                        row.procesoCount(),
                        row.inicioCount()
                );

                addImage(document, chart, 420, 240);
            }
        }
    }

    private void createQualitativeAnalysisSection(XWPFDocument document,
                                                  BimestralEvaluation evaluation,
                                                  List<AnalysisResponse> analysis) {

        addCenteredTitle(document,
                "CUADRO DE SISTEMATIZACIÓN DE LOS RESULTADOS CUALITATIVOS DEL AULA " +
                        evaluation.getSection().toUpperCase() +
                        " DE LA EDAD DE " + evaluation.getAge() + " AÑOS " +
                        evaluation.getClassroom().toUpperCase(),
                14
        );

        if (analysis.isEmpty()) {
            addParagraph(document, "No se ha generado el análisis cualitativo.", 11);
            return;
        }

        XWPFTable table = document.createTable(analysis.size() + 1, 3);
        setTableWidth(table, "100%");

        XWPFTableRow header = table.getRow(0);
        setHeaderCell(header.getCell(0), "ÁREA");
        setHeaderCell(header.getCell(1), "COMPETENCIA");
        setHeaderCell(header.getCell(2), "DESCRIPCIÓN");

        int index = 1;

        for (AnalysisResponse row : analysis) {
            XWPFTableRow tr = table.getRow(index);

            setCellText(tr.getCell(0), displayArea(row.area()));
            setCellText(tr.getCell(1), row.competencyName());

            String description = row.achievedSummary() + "\n\n"
                    + row.difficultySummary() + "\n\n"
                    + row.needsSummary() + "\n\n"
                    + row.recommendation();

            setCellText(tr.getCell(2), description);

            index++;
        }
    }

    private void createNeedsAndPlanSection(XWPFDocument document,
                                           BimestralEvaluation evaluation,
                                           List<PlanRowResponse> planRows) {

        addCenteredTitle(document,
                "CUADRO DE NECESIDADES IDENTIFICADAS EN EL AULA " +
                        evaluation.getSection().toUpperCase() +
                        " DE LA EDAD DE " + evaluation.getAge() + " AÑOS " +
                        evaluation.getClassroom().toUpperCase(),
                14
        );

        if (planRows.isEmpty()) {
            addParagraph(document, "No se ha generado el plan de mejora o necesidades identificadas.", 11);
            return;
        }

        XWPFTable table = document.createTable(planRows.size() + 1, 2);
        setTableWidth(table, "100%");

        XWPFTableRow header = table.getRow(0);
        setHeaderCell(header.getCell(0), "ÁREA");
        setHeaderCell(header.getCell(1), "NECESIDADES / ACCIONES DE MEJORA");

        int index = 1;

        for (PlanRowResponse row : planRows) {
            XWPFTableRow tr = table.getRow(index);

            setCellText(tr.getCell(0), displayArea(row.area()));

            String text = "Problema:\n" + nullToBlank(row.problem()) + "\n\n"
                    + "Meta:\n" + nullToBlank(row.goal()) + "\n\n"
                    + "Acción de mejora:\n" + nullToBlank(row.improvementAction()) + "\n\n"
                    + "Actividades:\n" + nullToBlank(row.activities()) + "\n\n"
                    + "Responsable: " + nullToBlank(row.responsible()) + "\n"
                    + "Cronograma: " + nullToBlank(row.schedule()) + "\n"
                    + "Evidencia: " + nullToBlank(row.evidence());

            setCellText(tr.getCell(1), text);

            index++;
        }

        addSpacing(document, 3);
        addCenteredTitle(document, "DOCENTE RESPONSABLE", 12);
    }

    private byte[] createPieChartImage(String title,
                                       int logrado,
                                       int proceso,
                                       int inicio) throws Exception {

        int width = 700;
        int height = 380;

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color white = Color.WHITE;
        Color green = new Color(198, 239, 206);
        Color yellow = new Color(255, 255, 153);
        Color red = new Color(255, 102, 102);
        Color black = new Color(40, 40, 40);

        g.setColor(white);
        g.fillRect(0, 0, width, height);

        g.setColor(black);
        g.setFont(new Font("Arial", Font.BOLD, 18));
        drawCenteredString(g, title, width / 2, 32);

        int total = logrado + proceso + inicio;

        int x = 120;
        int y = 80;
        int size = 220;

        if (total > 0) {
            int start = 90;

            int angleA = angle(logrado, total);
            int angleB = angle(proceso, total);
            int angleC = 360 - angleA - angleB;

            g.setColor(green);
            g.fillArc(x, y, size, size, start, -angleA);
            start -= angleA;

            g.setColor(yellow);
            g.fillArc(x, y, size, size, start, -angleB);
            start -= angleB;

            g.setColor(red);
            g.fillArc(x, y, size, size, start, -angleC);

            g.setColor(Color.GRAY);
            g.drawOval(x, y, size, size);
        }

        int legendX = 430;
        int legendY = 130;

        drawLegend(g, legendX, legendY, green, "A", logrado, total);
        drawLegend(g, legendX, legendY + 35, yellow, "B", proceso, total);
        drawLegend(g, legendX, legendY + 70, red, "C", inicio, total);

        g.dispose();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);

        return out.toByteArray();
    }

    private void addImage(XWPFDocument document, byte[] imageBytes, int width, int height) throws Exception {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.CENTER);

        XWPFRun run = paragraph.createRun();

        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(imageBytes)) {
            run.addPicture(
                    inputStream,
                    Document.PICTURE_TYPE_PNG,
                    "grafico.png",
                    Units.toEMU(width),
                    Units.toEMU(height)
            );
        }
    }

    private void addCenteredTitle(XWPFDocument document, String text, int fontSize) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.CENTER);

        XWPFRun run = paragraph.createRun();
        run.setBold(true);
        run.setFontSize(fontSize);
        run.setFontFamily("Arial");

        for (String line : text.split("\n")) {
            run.setText(line);
            run.addBreak();
        }
    }

    private void addHeading(XWPFDocument document, String text, int fontSize) {
        XWPFParagraph paragraph = document.createParagraph();

        XWPFRun run = paragraph.createRun();
        run.setBold(true);
        run.setFontSize(fontSize);
        run.setFontFamily("Arial");
        run.setText(text);
    }

    private void addParagraph(XWPFDocument document, String text, int fontSize) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setAlignment(ParagraphAlignment.BOTH);

        XWPFRun run = paragraph.createRun();
        run.setFontFamily("Arial");
        run.setFontSize(fontSize);
        run.setText(text);
    }

    private void addSpacing(XWPFDocument document, int lines) {
        for (int i = 0; i < lines; i++) {
            document.createParagraph();
        }
    }

    private void addPageBreak(XWPFDocument document) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.createRun().addBreak(BreakType.PAGE);
    }

    private void setHeaderCell(XWPFTableCell cell, String text) {
        setCellText(cell, text);
        setCellColor(cell, "D9EAF7");
    }

    private void setCellText(XWPFTableCell cell, String text) {
        cell.removeParagraph(0);

        XWPFParagraph paragraph = cell.addParagraph();
        paragraph.setAlignment(ParagraphAlignment.CENTER);

        XWPFRun run = paragraph.createRun();
        run.setFontFamily("Arial");
        run.setFontSize(8);

        String value = text == null ? "" : text;

        String[] lines = value.split("\n");
        for (int i = 0; i < lines.length; i++) {
            run.setText(lines[i]);
            if (i < lines.length - 1) {
                run.addBreak();
            }
        }
    }

    private void setLevelColor(XWPFTableCell cell, HeatmapLevel level) {
        switch (level) {
            case LOGRADO -> setCellColor(cell, "C6EFCE");
            case PROCESO -> setCellColor(cell, "FFFF99");
            case INICIO -> setCellColor(cell, "FF6666");
            case NO_EVALUADO -> setCellColor(cell, "E7EAF0");
        }
    }

    private void setCellColor(XWPFTableCell cell, String color) {
        cell.setColor(color);
    }

    private void setTableWidth(XWPFTable table, String width) {
        table.setWidth(width);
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
        g.fillRect(x, y - 12, 18, 18);

        g.setColor(new Color(70, 70, 70));
        g.setFont(new Font("Arial", Font.PLAIN, 16));

        g.drawString(label + " - " + formatPercent(calculatePercent(count, total)), x + 28, y + 2);
    }

    private double calculatePercent(int count, int total) {
        if (total <= 0) {
            return 0.0;
        }
        return count * 100.0 / total;
    }

    private void drawCenteredString(Graphics2D g, String text, int centerX, int y) {
        int textWidth = g.getFontMetrics().stringWidth(text);
        g.drawString(text, centerX - textWidth / 2, y);
    }

    private String formatPercent(double value) {
        return String.format(Locale.US, "%.2f%%", value);
    }

    private String nullToBlank(String value) {
        return value == null ? "" : value;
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