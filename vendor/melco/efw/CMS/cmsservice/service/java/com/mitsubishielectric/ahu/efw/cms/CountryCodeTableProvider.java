/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.statemachine.BaseCsvTableProvider;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TableValidationException;
import com.mitsubishielectric.ahu.efw.lib.cms.LogCMS;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class CountryCodeTableProvider extends BaseCsvTableProvider {
    public static final String COUNTRY_CODE_TABLE_NAME = "country-code-table";
    private static final int COUNTRY_CODE_TABLE_ID = 0;
    private static final int COUNTRY_CODE_TABLE_ISO = 1;
    private static final int COUNTRY_CODE_TABLE_AA = 2;
    private static final int COUNTRY_CODE_TABLE_CP = 3;
    private static final int COUNTRY_CODE_TABLE_AA_2_4 = 4;
    private static final int COUNTRY_CODE_TABLE_CP_2_4 = 5;
    private static final int COUNTRY_CODE_TABLE_VERBOSE = 6;
    private static final int COUNTRY_CODE_TABLE_COLUMNS = 7;
    private final LogCMS mLog = new LogCMS(CountryCodeTableProvider.class.getSimpleName());

    public CountryCodeTableProvider(@NonNull InputStream is) {
        super(is);
    }

    @NonNull
    public List<CountryCodeRecord> readTable() throws TableValidationException, IOException {
        String fileContent = getTableFromResources();
        String[] rows = fileContent.split(ROW_SEPARATOR);

        List<CountryCodeRecord> codes = new ArrayList<>();
        for (String row : rows) {
            codes.add(parseRow(row));
        }
        return codes;
    }

    @Nullable
    public CountryCodeRecord readRecord(byte id) throws TableValidationException, IOException {
        CountryCodeRecord record = null;
        String fileContent = getTableFromResources();
        String[] rows = fileContent.split(ROW_SEPARATOR);

        for (String row : rows) {
            if (parseRow(row).getId() == Byte.toUnsignedInt(id)) {
                record = parseRow(row);
                break;
            }
        }

        return record;
    }

    @NonNull
    private CountryCodeRecord parseRow(@NonNull String row) {
        int id;
        String iso;
        int aa;
        int cp;
        int aa24;
        int cp24;
        String comment;

        String[] values = row.replace("\n", "").trim().split(COLUMN_SEPARATOR);

        if (values.length != COUNTRY_CODE_TABLE_COLUMNS) {
            throw new TableValidationException(
                    "Country code cannot be parsed: " + "Invalid row items number");
        }

        try {
            id = Integer.parseInt(values[COUNTRY_CODE_TABLE_ID]);
            iso = values[COUNTRY_CODE_TABLE_ISO];
            aa = Integer.parseInt(values[COUNTRY_CODE_TABLE_AA]);
            cp = Integer.parseInt(values[COUNTRY_CODE_TABLE_CP]);
            aa24 = Integer.parseInt(values[COUNTRY_CODE_TABLE_AA_2_4]);
            cp24 = Integer.parseInt(values[COUNTRY_CODE_TABLE_CP_2_4]);
            comment = values[COUNTRY_CODE_TABLE_VERBOSE];
        } catch (IllegalArgumentException e) {
            mLog.uml1("Country code cannot be parsed: " + e);
            throw new TableValidationException(
                    "Country code cannot be parsed: " + "There are no column separator in a row");
        }

        mLog.d(
                String.format(
                        "add CountryCodeRecord id = %d, iso = %s, aa = %d, cp = %d,"
                                + " aa2.4=%d, cp2.4=%d, %s",
                        id, iso, aa, cp, aa24, cp24, values[COUNTRY_CODE_TABLE_CP]));

        return new CountryCodeRecord(id, iso, aa, cp, aa24, cp24, comment);
    }
}
