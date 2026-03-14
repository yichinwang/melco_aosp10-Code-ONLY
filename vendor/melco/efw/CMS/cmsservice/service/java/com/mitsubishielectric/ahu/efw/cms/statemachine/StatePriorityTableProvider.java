/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import android.support.annotation.NonNull;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class StatePriorityTableProvider extends BaseCsvTableProvider {

    public static final String STATE_PRIORITY_TABLE_NAME = "state-priority-table";

    public StatePriorityTableProvider(@NonNull InputStream is) throws IOException {
        super(is);
    }

    @NonNull
    public StatePriorityTable readTable() throws TableValidationException, IOException {
        String tableCsv = getTableFromResources();
        String[] rows = tableCsv.split(ROW_SEPARATOR);

        if (rows.length < 2) {
            throw new TableValidationException("Table contains less than 2 rows");
        }

        List<String> columnStateValues = getRowCellsWithoutFirst(rows[0]);

        String[] rowsWithoutHeader = Arrays.copyOfRange(rows, 1, rows.length);

        List<TransitionState> columnStates = parseColumnStates(columnStateValues);
        List<TransitionState> rowStates = parseRowStates(rowsWithoutHeader);

        TransitionState[][] table = parseTable(rowsWithoutHeader, rowStates, columnStates);

        return new StatePriorityTable(table, rowStates, columnStates);
    }

    @NonNull
    private List<TransitionState> parseColumnStates(@NonNull List<String> columnStateValues) {
        List<TransitionState> result = new ArrayList<>(columnStateValues.size());
        for (String stateValue : columnStateValues) {
            try {
                result.add(parseState(stateValue));
            } catch (TableValidationException e) {
                throw new TableValidationException("Column states header: " + e.getMessage(), e);
            }
        }
        return result;
    }

    @NonNull
    private List<TransitionState> parseRowStates(@NonNull String[] rows) {
        List<TransitionState> result = new ArrayList<>();
        for (int i = 0; i < rows.length; i++) {
            String row = rows[i];

            int end = row.indexOf(COLUMN_SEPARATOR);
            if (end == -1) {
                throw new TableValidationException(
                        "State cannot be parsed: "
                                + "There are no column separator in a row: "
                                + i);
            }

            String stateStr = row.substring(0, end).replace("\n", "").trim();
            if (stateStr.isEmpty()) {
                throw new TableValidationException(
                        "State cannot be parsed: " + "State column doesn't contain any value");
            }

            TransitionState state = TransitionState.findStateByName(stateStr);
            if (state == null) {
                throw new TableValidationException("State is unknown:" + stateStr);
            }

            result.add(state);
        }
        return result;
    }

    @NonNull
    private TransitionState[][] parseTable(
            @NonNull String[] rowsWithoutHeader,
            @NonNull List<TransitionState> rows,
            @NonNull List<TransitionState> columns) {
        TransitionState[][] result = new TransitionState[rows.size()][columns.size()];
        for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++) {
            List<String> statesInRow = getRowCellsWithoutFirst(rowsWithoutHeader[rowIndex]);
            if (statesInRow.size() != columns.size()) {
                throw new TableValidationException(
                        "States size in row: "
                                + rowIndex
                                + " is not equal for amount of states in header: "
                                + statesInRow.size());
            }
            for (int columnIndex = 0; columnIndex < columns.size(); columnIndex++) {
                result[rowIndex][columnIndex] = parseState(statesInRow.get(columnIndex));
            }
        }
        return result;
    }

    @NonNull
    private TransitionState parseState(@NonNull String stateValue) {
        if (stateValue.trim().isEmpty()) {
            throw new TableValidationException("State must not be empty.");
        }
        TransitionState result = TransitionState.findStateByName(stateValue);
        if (result == null) {
            throw new TableValidationException("Unknown state: " + stateValue);
        }
        return result;
    }
}
