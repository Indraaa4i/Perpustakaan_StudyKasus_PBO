package util;

import javax.swing.JTable;
import javax.swing.table.TableModel;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

public class ReportExporter {
    public static void exportTableToCSV(JTable table, File targetFile) throws IOException {
        TableModel model = table.getModel();
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(targetFile), StandardCharsets.UTF_8))) {
            for (int col = 0; col < model.getColumnCount(); col++) {
                bw.write("\"" + escapeCsv(model.getColumnName(col)) + "\"");
                if (col < model.getColumnCount() - 1) {
                    bw.write(",");
                }
            }
            bw.newLine();

            for (int row = 0; row < model.getRowCount(); row++) {
                for (int col = 0; col < model.getColumnCount(); col++) {
                    Object val = model.getValueAt(row, col);
                    String text = val == null ? "" : val.toString();
                    bw.write("\"" + escapeCsv(text) + "\"");
                    if (col < model.getColumnCount() - 1) {
                        bw.write(",");
                    }
                }
                bw.newLine();
            }
        }
    }

    private static String escapeCsv(String input) {
        return input.replace("\"", "\"\"");
    }
}