package pe.edu.inicial.ai.service.reportcard;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.inicial.ai.domain.*;
import pe.edu.inicial.ai.repository.HeatmapEntryRepository;

import java.io.ByteArrayOutputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReportCardExcelService {

    private final HeatmapEntryRepository heatmapEntryRepository;

    public ReportCardExcelService(HeatmapEntryRepository heatmapEntryRepository) {
        this.heatmapEntryRepository = heatmapEntryRepository;
    }

    @Transactional(readOnly = true)
    public byte[] generateReportCardExcel(Long evaluationId) {
        List<HeatmapEntry> entries = heatmapEntryRepository
                .findByEvaluationIdOrderByStudentFullNameAscCompetencyAreaAscCompetencyNameAsc(evaluationId);

        Map<AreaCurricular, List<Competency>> competenciesByArea = entries.stream()
                .map(HeatmapEntry::getCompetency)
                .collect(Collectors.toMap(
                        Competency::getId,
                        c -> c,
                        (a, b) -> a,
                        LinkedHashMap::new
                ))
                .values()
                .stream()
                .collect(Collectors.groupingBy(
                        Competency::getArea,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        List<Student> students = entries.stream()
                .map(HeatmapEntry::getStudent)
                .collect(Collectors.toMap(
                        Student::getId,
                        s -> s,
                        (a, b) -> a,
                        LinkedHashMap::new
                ))
                .values()
                .stream()
                .sorted(Comparator.comparing(Student::getFullName))
                .toList();

        Map<String, HeatmapLevel> levelMap = new HashMap<>();

        for (HeatmapEntry entry : entries) {
            String key = entry.getStudent().getId() + "-" + entry.getCompetency().getId();
            levelMap.put(key, entry.getLevel());
        }

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            createAreaSheet(workbook, "0004-CIENT-TEC", AreaCurricular.CIENCIA_TECNOLOGIA, competenciesByArea, students, levelMap);
            createAreaSheet(workbook, "0005-COMU", AreaCurricular.COMUNICACION, competenciesByArea, students, levelMap);
            createAreaSheet(workbook, "0008-PSICO", AreaCurricular.PSICOMOTRICIDAD, competenciesByArea, students, levelMap);
            createAreaSheet(workbook, "063-MATE", AreaCurricular.MATEMATICA, competenciesByArea, students, levelMap);
            createAreaSheet(workbook, "067-PSS", AreaCurricular.PERSONAL_SOCIAL, competenciesByArea, students, levelMap);

            workbook.write(outputStream);
            return outputStream.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("No se pudo generar la libreta Excel: " + e.getMessage(), e);
        }
    }

    private void createAreaSheet(Workbook workbook,
                                 String sheetName,
                                 AreaCurricular area,
                                 Map<AreaCurricular, List<Competency>> competenciesByArea,
                                 List<Student> students,
                                 Map<String, HeatmapLevel> levelMap) {

        Sheet sheet = workbook.createSheet(sheetName);

        List<Competency> competencies = competenciesByArea.getOrDefault(area, List.of());

        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle textStyle = createTextStyle(workbook);
        CellStyle levelStyle = createLevelStyle(workbook);

        Row row0 = sheet.createRow(0);
        Row row1 = sheet.createRow(1);

        createCell(row0, 0, "Nombres", headerStyle);
        createCell(row1, 0, "Nombres", headerStyle);

        int col = 1;
        int competencyNumber = 1;

        for (Competency competency : competencies) {
            String code = String.format("%02d", competencyNumber);

            createCell(row0, col, code, headerStyle);
            createCell(row0, col + 1, code, headerStyle);

            createCell(row1, col, "NL", headerStyle);
            createCell(row1, col + 1, "Conclusión descriptiva de la competencia", headerStyle);

            col += 2;
            competencyNumber++;
        }

        int rowIndex = 2;

        for (Student student : students) {
            Row row = sheet.createRow(rowIndex);
            createCell(row, 0, student.getFullName(), textStyle);

            int valueCol = 1;

            for (Competency competency : competencies) {
                HeatmapLevel level = levelMap.getOrDefault(
                        student.getId() + "-" + competency.getId(),
                        HeatmapLevel.NO_EVALUADO
                );

                createCell(row, valueCol, displayReportCardLevel(level), levelStyle);
                createCell(row, valueCol + 1, buildConclusion(student, competency, level), textStyle);

                valueCol += 2;
            }

            rowIndex++;
        }

        sheet.setColumnWidth(0, 9000);

        for (int i = 1; i <= col; i++) {
            if (i % 2 == 1) {
                sheet.setColumnWidth(i, 2500);
            } else {
                sheet.setColumnWidth(i, 18000);
            }
        }
    }

    private String displayReportCardLevel(HeatmapLevel level) {
        return switch (level) {
            case LOGRADO -> "A";
            case PROCESO -> "B";
            case INICIO -> "C";
            case NO_EVALUADO -> "";
        };
    }

    private String buildConclusion(Student student, Competency competency, HeatmapLevel level) {
        return switch (level) {
            case LOGRADO ->
                    "La niña o el niño evidencia avances favorables en la competencia \"" + competency.getName() +
                            "\", participa con seguridad en las actividades propuestas y demuestra disposición para seguir aprendiendo. Se recomienda continuar fortaleciendo sus logros mediante actividades cotidianas y acompañamiento familiar.";
            case PROCESO ->
                    "La niña o el niño se encuentra en proceso de desarrollar la competencia \"" + competency.getName() +
                            "\", participa progresivamente y requiere acompañamiento para consolidar sus aprendizajes. Se sugiere reforzar en casa mediante juegos, diálogo y actividades breves relacionadas con su vida diaria.";
            case INICIO ->
                    "La niña o el niño se encuentra iniciando el desarrollo de la competencia \"" + competency.getName() +
                            "\", por lo que necesita apoyo cercano, rutinas claras y oportunidades de participación. Se recomienda a la familia acompañar con paciencia, afecto y actividades sencillas que fortalezcan su confianza.";
            case NO_EVALUADO ->
                    "No se registró información suficiente para emitir una conclusión descriptiva de esta competencia.";
        };
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setWrapText(true);

        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);

        return style;
    }

    private CellStyle createTextStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setWrapText(true);
        style.setVerticalAlignment(VerticalAlignment.TOP);
        return style;
    }

    private CellStyle createLevelStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);

        return style;
    }

    private void createCell(Row row, int col, String value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value == null ? "" : value);
        cell.setCellStyle(style);
    }
}