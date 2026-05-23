package udpm.hn.server.infrastructure.excel;

import java.io.ByteArrayOutputStream;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

public class ExcelExportUtil {
  public static ByteArrayOutputStream export(
      String sheetName, List<String> headers, List<List<Object>> rows) throws Exception {

    SXSSFWorkbook workbook = new SXSSFWorkbook();
    Sheet sheet = workbook.createSheet(sheetName);

    // ===== Header =====
    Row headerRow = sheet.createRow(0);
    CellStyle headerStyle = workbook.createCellStyle();
    Font font = workbook.createFont();
    font.setBold(true);
    headerStyle.setFont(font);

    for (int i = 0; i < headers.size(); i++) {
      Cell cell = headerRow.createCell(i);
      cell.setCellValue(headers.get(i));
      cell.setCellStyle(headerStyle);
    }

    // ===== Data =====
    int rowNum = 1;
    for (List<Object> rowData : rows) {
      Row row = sheet.createRow(rowNum++);
      for (int i = 0; i < rowData.size(); i++) {
        Cell cell = row.createCell(i);
        cell.setCellValue(rowData.get(i) != null ? rowData.get(i).toString() : "");
      }
    }

    // Auto size
    for (int i = 0; i < headers.size(); i++) {
      sheet.autoSizeColumn(i);
    }

    ByteArrayOutputStream out = new ByteArrayOutputStream();
    workbook.write(out);
    workbook.dispose();
    return out;
  }
}
