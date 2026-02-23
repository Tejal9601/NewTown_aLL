package utility;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Calendar;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class NewExcelLibrary {

    private final String path;
    private XSSFWorkbook workbook;

    // Constructor
    public NewExcelLibrary(String path) {
        this.path = path;
        try (FileInputStream fis = new FileInputStream(path)) {
            workbook = new XSSFWorkbook(fis);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Get total rows in a sheet
    public int getRowCount(String sheetName) {
        XSSFSheet sheet = workbook.getSheet(sheetName);
        return (sheet == null) ? 0 : sheet.getLastRowNum() + 1;
    }

    // Get cell data by column name
    public String getCellData(String sheetName, String colName, int rowNum) {
        try {
            if (rowNum <= 0) return "";

            XSSFSheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) return "";

            Row header = sheet.getRow(0);
            int colNum = -1;
            for (Cell cell : header) {
                if (cell.getStringCellValue().trim().equalsIgnoreCase(colName.trim())) {
                    colNum = cell.getColumnIndex();
                    break;
                }
            }
            if (colNum == -1) return "";

            Row row = sheet.getRow(rowNum - 1);
            if (row == null) return "";

            return formatCellValue(row.getCell(colNum));

        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    // Get cell data by column index
    public String getCellData(String sheetName, int colNum, int rowNum) {
        try {
            if (rowNum <= 0) return "";

            XSSFSheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) return "";

            Row row = sheet.getRow(rowNum - 1);
            if (row == null) return "";

            return formatCellValue(row.getCell(colNum));

        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    // Helper to format different cell types
    private String formatCellValue(Cell cell) {
        if (cell == null) return "";

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();

            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(cell.getDateCellValue());
                    return String.format("%d/%d/%02d",
                            cal.get(Calendar.DAY_OF_MONTH),
                            cal.get(Calendar.MONTH) + 1,
                            cal.get(Calendar.YEAR) % 100);
                } else {
                    return String.valueOf(cell.getNumericCellValue());
                }

            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());

            case FORMULA:
                return String.valueOf(cell.getNumericCellValue());

            case BLANK:
            default:
                return "";
        }
    }

    // Set cell data
    public boolean setCellData(String sheetName, String colName, int rowNum, String data) {
        try (FileInputStream fis = new FileInputStream(path);
             FileOutputStream fos = new FileOutputStream(path)) {

            workbook = new XSSFWorkbook(fis);
            XSSFSheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) return false;

            Row header = sheet.getRow(0);
            int colNum = -1;
            for (Cell cell : header) {
                if (cell.getStringCellValue().trim().equalsIgnoreCase(colName.trim())) {
                    colNum = cell.getColumnIndex();
                    break;
                }
            }
            if (colNum == -1) return false;

            Row row = sheet.getRow(rowNum - 1);
            if (row == null) row = sheet.createRow(rowNum - 1);

            Cell cell = row.getCell(colNum, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            cell.setCellValue(data);

            workbook.write(fos);
            return true;

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Add a new sheet
    public boolean addSheet(String sheetName) {
        try (FileOutputStream fos = new FileOutputStream(path)) {
            workbook.createSheet(sheetName);
            workbook.write(fos);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Remove a sheet
    public boolean removeSheet(String sheetName) {
        int index = workbook.getSheetIndex(sheetName);
        if (index == -1) return false;

        try (FileOutputStream fos = new FileOutputStream(path)) {
            workbook.removeSheetAt(index);
            workbook.write(fos);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Check if a sheet exists
    public boolean isSheetExist(String sheetName) {
        return workbook.getSheetIndex(sheetName) != -1 ||
               workbook.getSheetIndex(sheetName.toUpperCase()) != -1;
    }

    // Get number of columns in a sheet
    public int getColumnCount(String sheetName) {
        XSSFSheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) return -1;

        Row row = sheet.getRow(0);
        return (row == null) ? -1 : row.getLastCellNum();
    }

    // Add a column
    public boolean addColumn(String sheetName, String colName) {
        try (FileOutputStream fos = new FileOutputStream(path)) {
            XSSFSheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) return false;

            Row row = sheet.getRow(0);
            if (row == null) row = sheet.createRow(0);

            int lastCell = row.getLastCellNum() == -1 ? 0 : row.getLastCellNum();
            Cell cell = row.createCell(lastCell);
            cell.setCellValue(colName);

            workbook.write(fos);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Remove a column
    public boolean removeColumn(String sheetName, int colNum) {
        try (FileOutputStream fos = new FileOutputStream(path)) {
            XSSFSheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) return false;

            for (int i = 0; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    Cell cell = row.getCell(colNum);
                    if (cell != null) {
                        row.removeCell(cell);
                    }
                }
            }

            workbook.write(fos);
            return true;

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get the row number of a specific cell value
    public int getCellRowNum(String sheetName, String colName, String cellValue) {
        for (int i = 2; i <= getRowCount(sheetName); i++) {
            if (getCellData(sheetName, colName, i).equalsIgnoreCase(cellValue)) {
                return i;
            }
        }
        return -1;
    }
}
