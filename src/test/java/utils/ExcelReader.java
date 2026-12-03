package utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ExcelReader {

    /**
     * Read all data in the sheet (excluding header).
     */
    public static Object[][] readExcel(
            String filePath,
            String sheetName
    ) {

        try (
                FileInputStream fis = new FileInputStream(filePath);
                Workbook workbook = new XSSFWorkbook(fis)
        ) {

            Sheet sheet = workbook.getSheet(sheetName);

            if (sheet == null) {
                throw new RuntimeException("Sheet not found: " + sheetName);
            }

            DataFormatter formatter = new DataFormatter();

            int columnCount = sheet.getRow(0).getPhysicalNumberOfCells();

            List<Object[]> rows = new ArrayList<>();

            // Skip header
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {

                Row row = sheet.getRow(i);

                if (row == null) {
                    continue;
                }

                Object[] rowData = new Object[columnCount];

                for (int j = 0; j < columnCount; j++) {

                    Cell cell = row.getCell(j);

                    rowData[j] = formatter.formatCellValue(cell);
                }

                rows.add(rowData);
            }

            return rows.toArray(new Object[0][]);

        } catch (IOException e) {
            throw new RuntimeException("Failed to read Excel file.", e);
        }
    }

    /**
     * Backward compatible.
     * Read only rows matching the specified Scenario.
     */
    public static Object[][] readExcel(
            String filePath,
            String sheetName,
            String scenario
    ) {

        try (
                FileInputStream fis = new FileInputStream(filePath);
                Workbook workbook = new XSSFWorkbook(fis)
        ) {

            Sheet sheet = workbook.getSheet(sheetName);

            if (sheet == null) {
                throw new RuntimeException("Sheet not found: " + sheetName);
            }

            DataFormatter formatter = new DataFormatter();

            int columnCount = sheet.getRow(0).getPhysicalNumberOfCells();

            List<Object[]> rows = new ArrayList<>();

            // Skip header
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {

                Row row = sheet.getRow(i);

                if (row == null) {
                    continue;
                }

                String currentScenario =
                        formatter.formatCellValue(row.getCell(0));

                if (!currentScenario.equalsIgnoreCase(scenario)) {
                    continue;
                }

                // Skip Scenario column
                Object[] rowData = new Object[columnCount - 1];

                for (int j = 1; j < columnCount; j++) {

                    Cell cell = row.getCell(j);

                    rowData[j - 1] = formatter.formatCellValue(cell);
                }

                rows.add(rowData);
            }

            return rows.toArray(new Object[0][]);

        } catch (IOException e) {
            throw new RuntimeException("Failed to read Excel file.", e);
        }
    }
}