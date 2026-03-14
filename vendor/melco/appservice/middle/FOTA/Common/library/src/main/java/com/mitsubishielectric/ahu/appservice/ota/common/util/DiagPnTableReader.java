/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.util;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;

import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class DiagPnTableReader {
    // ** PartNumber table file name, file content example: **
    // MODEL_CODE,Codep_ECU_PN,Codep_SW_PN,EBOM_ECU_PN,EBOM_SW_PN,CAN_ARCHI,ME_SDARS_PRESENCE,Vehicle_name,raw_hwid
    // 3AF04X,,,68575905AB,,Pnet,X28,50_DT_HDCC_w_SXM,-
    // 960G33,,,68575905AB,,Pnet,X28,50_DT_HDCC_w_SXM,-
    // 960H47,,,68575905AB,,Pnet,X28,50_DT_HDCC_w_SXM,-
    // 3AF04Y,,,68575906AB,,Pnet,,52_DT_HDCC_wo_SXM,-
    // 960G41,,,68575906AB,,Pnet,,52_DT_HDCC_wo_SXM,-
    // 960H65,,,68575906AB,,Pnet,,52_DT_HDCC_wo_SXM,-
    // 3AF04Z,,,68575964AB,,Pnet,X28,56_RU_w_SXM,-
    // 960G32,,,68575964AB,,Pnet,X28,56_RU_w_SXM,-
    // 960H60,,,68575964AB,,Pnet,X28,56_RU_w_SXM,-
    // 3AF05A,,,68575965AA,,Pnet,,57_RU_wo_SXM,-
    // 960G39,,,68575965AA,,Pnet,,57_RU_wo_SXM,-
    // 960H63,,,68575965AA,,Pnet,,57_RU_wo_SXM,-
    // 3AF05R,,,68532746AA,,AtlHi,X28,28_WL_w_SXM,-
    // 960G52,,,68532746AA,,AtlHi,X28,28_WL_w_SXM,-
    // 960H48,,,68532746AA,,AtlHi,X28,28_WL_w_SXM,-
    // 3AF05T,,,68532747AA,,AtlHi,,43_WL_wo_SXM,-
    // 960G55,,,68532747AA,,AtlHi,,43_WL_wo_SXM,-
    // 3AF06V,,,68599397AA,,AtlHi,X28,79_GEN5_DT_HDCC_w_SXM,-
    // 3AF06W,,,68599398AA,,AtlHi,,80_GEN5_DT_HDCC_wo_SXM,-
    // DEFAULT,,,,,Unknown,X28,,-

    public enum Column {
        MODEL_CODE("MODEL_CODE", 0),
        CODEP_ECU_PN("Codep_ECU_PN", 1),
        CODEP_SW_PN("Codep_SW_PN", 2),
        EBOM_ECU_PN("EBOM_ECU_PN", 3),
        EBOM_SW_PN("EBOM_SW_PN", 4),
        CAN_ARCHI("CAN_ARCHI", 5),
        ME_SDARS_PRESENCE("ME_SDARS_PRESENCE", 6),
        VEHICLE_NAME("Vehicle_name", 7),
        RAW_HWID("raw_hwid", 8);

        private final int mPos;
        private final String mStr;

        Column(String str, int pos) {
            mStr = str;
            mPos = pos;
        }

        public int pos() {
            return mPos;
        }

        public String str() {
            return mStr;
        }
    }

    private final Map<Column, String> mMap = new EnumMap<>(Column.class);
    private final String mTablePath;
    private static DiagPnTableReader sInstance;

    private DiagPnTableReader(String diagPnTablePath) {
        mTablePath = diagPnTablePath;
    }

    public static DiagPnTableReader getInstance() {
        return getInstance(MelcoPL.DIAG_PNL_TBL_PATH);
    }

    public static DiagPnTableReader getInstance(String diagPnTablePath) {
        Objects.requireNonNull(diagPnTablePath);
        if (sInstance == null || !sInstance.mTablePath.equals(diagPnTablePath)) {
            sInstance = new DiagPnTableReader(diagPnTablePath);
        }
        return sInstance;
    }

    public String getValueForGivenModelCode(String modelCode, Column key) {
        if (mMap.isEmpty()) {
            parseValuesForModelCode(modelCode);
        }
        String result = mMap.get(key);
        if (result!= null) {
            CommonLog.i(LibOtaCommonLog.LogID.MPL_GET_DIAG_PN_TABLE_ENTRY,
                    "DiagPnTable: get " + key +
                            " for MODEL_CODE==" + modelCode + ": \"" + result + "\"");
        } else {
            CommonLog.e(LibOtaCommonLog.LogID.MPL_GET_DIAG_PN_TABLE_ENTRY_NOT_FOUND,
                    mTablePath + " for " + modelCode);
        }
        return result;
    }

    private List<String[]> loadCsvTable(String diagTablePath) {
        List<String[]> result = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(diagTablePath))) {
            result = reader.readAll();
        } catch (IOException e) {
            CommonLog.e(LibOtaCommonLog.LogID.MPL_GET_DIAG_PN_TABLE_READ_ERROR,
                    diagTablePath + ": " + e);
        }
        return result;
    }

    private boolean isIndexOutsBounds(String[] tableEntry, int index) {
        return index >= tableEntry.length;
    }

    private boolean isHeader(String[] tableEntry) {
        return tableEntry[Column.MODEL_CODE.pos()].equals(Column.MODEL_CODE.str());
    }

    /**
     * Finds entry in table entries that coddresponds to {@link Column} column and {@link String}
     * value and returns this entry.
     *
     * @param tableEntries table of entries
     * @param column       where is searched
     * @param value        which is searched
     * @return String array witt value
     */
    private String[] findTableEntityForColumnValue(List<String[]> tableEntries, Column column, String value) {
        String[] resultEntry = new String[]{};
        for (String[] tableEntry : tableEntries) {
            // Verify length
            if (isIndexOutsBounds(tableEntry, column.pos())) {
                CommonLog.w(LibOtaCommonLog.LogID.MPL_GENERAL,
                        "DiagPnTable row length: " + tableEntry.length +
                                " is less then: " + column.pos() +
                                "(" + Column.values().length + ")");
                break;
            }
            // skip header
            if (isHeader(tableEntry)) {
                CommonLog.d(LibOtaCommonLog.LogID.MPL_GENERAL,
                        "DiagPnTable length: " + tableEntry.length +
                                ", header: " + Arrays.toString(tableEntry));

                continue;
            }
            // extract value
            if (value.equals(tableEntry[column.pos()])) {
                resultEntry = tableEntry;
                break;
            }
        }
        return resultEntry;
    }

    private void parseValuesForModelCode(String modelCode) {
        if (modelCode == null) {
            return;
        }
        List<String[]> tableEntries = loadCsvTable(mTablePath);
        String[] tableEntry = findTableEntityForColumnValue(tableEntries, Column.MODEL_CODE, modelCode);
        for (Column column : Column.values()) {
            if (isIndexOutsBounds(tableEntry, column.pos())) {
                return;
            }

            String value = tableEntry[column.pos()];
            mMap.put(column, value);
            CommonLog.i(LibOtaCommonLog.LogID.MPL_GENERAL,
                    "DiagPnTable: parsed for MODEL_CODE==" + modelCode + ": " +
                            column + "-->\"" + value + "\"");
        }
    }
}
