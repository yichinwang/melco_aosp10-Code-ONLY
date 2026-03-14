/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.cms.statemachine;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class BaseCsvTableProvider {

    protected static final String ROW_SEPARATOR = "\n";
    protected static final String COLUMN_SEPARATOR = ",";
    protected static final String QUOTE = "\"";
    protected static final String ACTION_SEPARATOR = "ACT_";
    protected static final String DATA_SEPARATOR = "[ ]";

    private final InputStream mInputStream;

    public BaseCsvTableProvider(@NonNull InputStream is) {
        mInputStream = is;
    }

    /** Read State Transition Table from CSV file placed in assets directory. */
    @NonNull
    protected String getTableFromResources() throws IOException {
        InputStream inputStream = getTableStream();
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream))) {
            String line = null;
            boolean newRow = false;

            while ((line = br.readLine()) != null) {
                if (newRow && sb.length() > 0) {
                    sb.append(ROW_SEPARATOR);
                    newRow = false;
                }

                line = line.trim().replace(ROW_SEPARATOR, "");
                sb.append(" ").append(line);

                newRow = isRowEnd(line);
            }
        }
        return sb.toString().replace(QUOTE, "");
    }

    /** Check is line a CSV row end */
    private static boolean isRowEnd(@NonNull String line) {
        int lastColumn = line.lastIndexOf(COLUMN_SEPARATOR);
        boolean oddQuoteAmount = (line.chars().filter(ch -> ch == '"').count() & 0x01) == 0;
        if (lastColumn == -1) {
            return !oddQuoteAmount;
        }

        line = line.substring(lastColumn + 1);
        if (!line.contains(QUOTE)) {
            return true;
        }

        return !line.startsWith(QUOTE) && oddQuoteAmount;
    }

    @NonNull
    protected InputStream getTableStream() {
        return mInputStream;
    }

    /**
     * Split row with {@link #COLUMN_SEPARATOR} and return all values without the first one.
     *
     * @param row is string with valuest separated with comma.
     * @return string list where each string is a column separated value. Will return {@link
     *     Collections#emptyList()} if row contains less than 2 columns.
     */
    @NonNull
    protected static List<String> getRowCellsWithoutFirst(@Nullable String row) {
        List<String> result = Collections.emptyList();
        if (row != null) {
            List<String> columns = Arrays.asList(row.split(COLUMN_SEPARATOR));
            if (columns.size() > 1) {
                result = columns.subList(1, columns.size());
            }
        }
        return result;
    }

    @Nullable
    public static InputStream getStream(@NonNull String s) {
        return BaseCsvTableProvider.class.getResourceAsStream("/" + s);
    }
}
