package org.linkdev.financecontrol.services.export;

import org.linkdev.financecontrol.dtos.DebtExportDTO;
import org.linkdev.financecontrol.dtos.ExpenseExportDTO;
import org.linkdev.financecontrol.dtos.IncomeExportDTO;
import org.odftoolkit.odfdom.doc.OdfSpreadsheetDocument;
import org.odftoolkit.odfdom.doc.table.OdfTable;
import org.odftoolkit.odfdom.doc.table.OdfTableCell;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Servicio que crea un .ods con:
 *  - Hoja "Ingresos"
 *  - Hoja "Gastos"
 *  - Hoja "Deudas" (tabla de deudas) y, debajo, tabla "Pagos" (todos los pagos con debt_id)
 *
 * Devuelve el archivo como byte[] (evitar StreamingResponseBody tal como pediste).
 */
@Service
public class OdsExportService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE; // yyyy-MM-dd
    private static final Pattern INVALID_SHEET_CHARS = Pattern.compile("[\\\\/:?*\\[\\]]");

    /**
     * Genera el ODS. Si los volúmenes son grandes, cambiar a fichero temporal con stream.
     */
    public byte[] buildDebtsWithPaymentsWorkbook(
            List<IncomeExportDTO> incomes,
            List<ExpenseExportDTO> expenses,
            List<DebtExportDTO> debts) {

        // NOTA: OdfSpreadsheetDocument se cierra automáticamente en el try-with-resources
        try (OdfSpreadsheetDocument doc = OdfSpreadsheetDocument.newSpreadsheetDocument();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            // HOJA: Ingresos
            createIncomeSheet(doc, incomes);

            // HOJA: Gastos
            createExpenseSheet(doc, expenses);

            // HOJA: Deudas (con tabla de pagos debajo)
            createDebtsSheet(doc, debts);

            // Guardar documento en memoria y devolver bytes
            doc.save(baos);
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generando ODS con deudas y pagos", e);
        }
    }

    /* ---------------------- Helpers para crear hojas ---------------------- */

    private void createIncomeSheet(OdfSpreadsheetDocument doc, List<IncomeExportDTO> incomes) throws Exception {
        final int cols = 5; // description, amount, incomeSourceName, accountName, creationDate
        int rows = Math.max(1, incomes == null ? 0 : incomes.size()) + 1;
        OdfTable sheet = OdfTable.newTable(doc.getContentRoot(), rows, cols);
        sheet.setTableName(safeSheetName("Ingresos"));
        // Header
        writeHeader(sheet, new String[]{"Descripcion", "Monto", "Fuente", "Cuenta", "Fecha"});
        // Filas
        if (incomes != null) {
            int r = 1;
            for (IncomeExportDTO i : incomes) {
                setCellString(sheet, 0, r, safeString(i == null ? null : i.description()));
                setCellDouble(sheet, 1, r, i == null ? null : (i.amount() == null ? null : i.amount().doubleValue()));
                setCellString(sheet, 2, r, safeString(i == null ? null : i.incomeSourceName()));
                setCellString(sheet, 3, r, safeString(i == null ? null : i.accountName()));
                setCellString(sheet, 4, r, i == null || i.creationDate() == null ? "" : i.creationDate().toString()); // datetime ISO
                r++;
            }
        }
    }

    private void createExpenseSheet(OdfSpreadsheetDocument doc, List<ExpenseExportDTO> expenses) throws Exception {
        final int cols = 4; // description, amount, categoryName, creationDate
        int rows = Math.max(1, expenses == null ? 0 : expenses.size()) + 1;
        OdfTable sheet = OdfTable.newTable(doc.getContentRoot(), rows, cols);
        sheet.setTableName(safeSheetName("Gastos"));
        writeHeader(sheet, new String[]{"Descripcion", "Monto", "Categoria", "Fecha"});
        if (expenses != null) {
            int r = 1;
            for (ExpenseExportDTO e : expenses) {
                setCellString(sheet, 0, r, safeString(e == null ? null : e.description()));
                setCellDouble(sheet, 1, r, e == null ? null : (e.amount() == null ? null : e.amount().doubleValue()));
                setCellString(sheet, 2, r, safeString(e == null ? null : e.categoryName()));
                setCellString(sheet, 3, r, e == null || e.creationDate() == null ? "" : e.creationDate().toString());
                r++;
            }
        }
    }

    /**
     * Crea la hoja "Deudas"
     */
    private void createDebtsSheet(OdfSpreadsheetDocument doc, List<DebtExportDTO> debts) throws Exception {
        final int cols = 9; // description, initialAmount, currentAmount, interestRate, typeName, creditorName, startDate, dueDate, status
        int rows = Math.max(1, debts == null ? 0 : debts.size()) + 1;
        OdfTable sheet = OdfTable.newTable(doc.getContentRoot(), rows, cols);
        sheet.setTableName(safeSheetName("Deudas"));
        writeHeader(sheet, new String[]{"Descripcion", "Monto Inicial", "Tasa de interés", "Tipo de deuda", "Nombre del acredor", "Fecha Inicio", "Fecha Expiracion", "Estado"});
        if (debts != null) {
            int r = 1;
            for (DebtExportDTO e : debts) {
                setCellString(sheet, 0, r, safeString(e == null ? null : e.description()));
                setCellDouble(sheet, 1, r, e == null ? null : (e.initialAmount() == null ? null : e.initialAmount().doubleValue()));
                setCellDouble(sheet, 2, r, e == null ? null : (e.interestRate() == null ? null : e.interestRate().doubleValue()));
                setCellString(sheet, 3, r, e == null || e.typeName() == null ? "" : e.typeName());
                setCellString(sheet, 4, r, e == null || e.creditorName() == null ? "" : e.creditorName());
                setCellString(sheet, 5, r, e == null || e.startDate() == null ? "" : e.startDate().toString());
                setCellString(sheet, 6, r, e == null || e.dueDate() == null ? "" : e.dueDate().toString());
                setCellString(sheet, 7, r, e == null || e.status() == null ? "" : e.status());
                r++;
            }
        }
    }

    /* ---------------------- Utilitarios genéricos ---------------------- */

    private void writeHeader(OdfTable table, String[] cols) {
        writeHeader(table, 0, cols);
    }

    private void writeHeader(OdfTable table, int rowIndex, String[] cols) {
        for (int c = 0; c < cols.length; c++) {
            setCellString(table, c, rowIndex, cols[c]);
            // Si quieres aplicar estilo (negrita) al header, hay que crear un estilo con ODFDOM —
            // eso requiere mayor código; por simplicidad dejamos texto plano en header.
        }
    }

    private void setCellString(OdfTable table, int col, int row, String value) {
        OdfTableCell cell = table.getCellByPosition(col, row);
        cell.setStringValue(value == null ? "" : value);
    }

    private void setCellDouble(OdfTable table, int col, int row, Double value) {
        OdfTableCell cell = table.getCellByPosition(col, row);
        if (value == null) cell.setStringValue("");
        else cell.setDoubleValue(value);
    }

    private String safeString(String s) {
        return s == null ? "" : s;
    }

    private String safeSheetName(String name) {
        if (name == null) return "Sheet";
        String cleaned = INVALID_SHEET_CHARS.matcher(name).replaceAll("_");
        if (cleaned.length() > 31) cleaned = cleaned.substring(0, 31);
        return cleaned;
    }

    /**
     * Intenta invocar el primer método disponible de la lista sobre el objeto target.
     * Retorna null si no existe.
     * (Usado para extraer campos de DebtPayment sin suponer nombres exactos.)
     */
    private Object invokeIfExists(Object target, String... methodNames) {
        if (target == null) return null;
        for (String m : methodNames) {
            try {
                var method = target.getClass().getMethod(m);
                return method.invoke(target);
            } catch (NoSuchMethodException ignored) {
            } catch (Exception e) {
                // si falla la invocación, seguir probando otros nombres
            }
        }
        return null;
    }
}
