package com.qaframework.utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;

/**
 * ExcelReader - reads test data from Excel (.xlsx) files.
 *
 * Supports Data-Driven Testing: the same test method runs
 * multiple times with different data sets from an Excel sheet.
 *
 * Excel File Location: src/test/resources/testdata/
 *
 * Usage:
 *   Object[][] data = ExcelReader.getTableArray("LoginData.xlsx", "LoginSheet");
 *   // data[0][0] = first row, first column value
 */
public class ExcelReader {

    private static final String TESTDATA_PATH = "src/test/resources/testdata/";

    private ExcelReader() { /* Utility class */ }

    /**
     * Reads all rows and columns from a given sheet in an Excel file.
     *
     * @param fileName  - e.g. "LoginData.xlsx"
     * @param sheetName - e.g. "LoginSheet"
     * @return 2D Object array (rows × columns) compatible with @DataProvider
     */
    public static Object[][] getTableArray(String fileName, String sheetName) {
        String filePath = TESTDATA_PATH + fileName;

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new RuntimeException("Sheet '" + sheetName +
                        "' not found in: " + fileName);
            }

            int rowCount = sheet.getLastRowNum();        // excludes header row
            int colCount = sheet.getRow(0).getLastCellNum();

            // -1 because row 0 is the header
            Object[][] tableArray = new Object[rowCount][colCount];

            for (int i = 1; i <= rowCount; i++) {       // start from row 1 (skip header)
                Row row = sheet.getRow(i);
                for (int j = 0; j < colCount; j++) {
                    Cell cell = row.getCell(j);
                    tableArray[i - 1][j] = getCellValueAsString(cell);
                }
            }
            return tableArray;

        } catch (IOException e) {
            throw new RuntimeException("Cannot read Excel file: " + filePath, e);
        }
    }

    /** Returns a cell's value as a String regardless of its type. */
    private static String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:  return cell.getStringCellValue().trim();
            case NUMERIC: return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case FORMULA: return cell.getCellFormula();
            default:      return "";
        }
    }
}