package sipeka.util;

import java.sql.SQLException;
import javax.sql.rowset.CachedRowSet;
import javax.swing.table.AbstractTableModel;

public final class RowSetTableModel extends AbstractTableModel {
    private static final long serialVersionUID = 1L;
    private CachedRowSet rows;
    private String[] columns = new String[0];
    private String[] headers = new String[0];
    private int rowCount;

    public void setRows(CachedRowSet data, String[] columnNames, String[] headerNames) throws SQLException {
        rows = data;
        columns = columnNames;
        headers = headerNames;
        rowCount = 0;
        if (rows != null && rows.last()) {
            rowCount = rows.getRow();
            rows.beforeFirst();
        }
        fireTableStructureChanged();
    }

    @Override public int getRowCount() { return rowCount; }
    @Override public int getColumnCount() { return headers.length; }
    @Override public String getColumnName(int column) { return headers[column]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rows == null) return null;
        try {
            if (rows.absolute(rowIndex + 1)) return rows.getObject(columns[columnIndex]);
        } catch (SQLException ex) {
            return "";
        }
        return "";
    }

    public Object valueAt(int rowIndex, String column) {
        if (rows == null || rowIndex < 0) return null;
        try {
            return rows.absolute(rowIndex + 1) ? rows.getObject(column) : null;
        } catch (SQLException ex) {
            return null;
        }
    }
}
