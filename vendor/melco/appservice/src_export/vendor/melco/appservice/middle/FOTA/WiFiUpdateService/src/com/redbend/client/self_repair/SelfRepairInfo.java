/*
 *******************************************************************************
 *
 * SelfRepairInfo.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */
package com.redbend.client.self_repair;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class SelfRepairInfo{
    private static final String LOG_TAG = "SelfRepairInfo";
    private static final String SELF_REPAIR_INFO_FILE_NAME = "self_repair_info.csv";
    private static String csvData = "";
    private static Map<String, SelfRepairCsvLine> csvMap = new HashMap<>();

    public static class SelfRepairCsvLine {
        Map<String, String> lineMap = new HashMap<String, String>();

        public SelfRepairCsvLine(String ecuId, String ecuName,
                                 String errorId, String detectedErrorDesc,
                                 String expectedRepairTime, String correctiveToolDesc) {
            lineMap.put(csvColumn.ECU_ID.toString(), ecuId);
            lineMap.put(csvColumn.ECU_NAME.toString(), ecuName);
            lineMap.put(csvColumn.ERROR_ID.toString(), errorId);
            lineMap.put(csvColumn.DETECTED_ERROR_DESC.toString(), detectedErrorDesc);
            lineMap.put(csvColumn.EXPECTED_REPAIR_TIME.toString(), expectedRepairTime);
            lineMap.put(csvColumn.CORRECTIVE_TOOL_DESC.toString(), correctiveToolDesc);
        }
    }

    enum csvColumn {
        ECU_ID,
        ECU_NAME,
        ERROR_ID,
        DETECTED_ERROR_DESC,
        EXPECTED_REPAIR_TIME,
        CORRECTIVE_TOOL_DESC
    }

    /**
     * loads one time the csv file into static var.
     */
    static {
        Log.d(LOG_TAG, "init self repair info file");
        File file = new File(SELF_REPAIR_INFO_FILE_NAME);
        try {
            String line;
            BufferedReader br = new BufferedReader(new FileReader(file));
            while ((line = br.readLine()) != null) {
                csvData = csvData.concat(line + System.lineSeparator());
                String[] data = line.split(",");
                // Add line to map. the key in the errorId
                csvMap.put(data[2], new SelfRepairCsvLine(data[0], data[1], data[2], data[3], data[4], data[5]));
            }
            //remove last lineSeparator char
            csvData = csvData.substring(0, csvData.length() - 1);

            Log.d(LOG_TAG, "file content loaded:");
            Log.d(LOG_TAG, csvData);
        } catch (FileNotFoundException e) {
            Log.d(LOG_TAG, "csv file " + SELF_REPAIR_INFO_FILE_NAME + " not exists");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * @param errorId - the errorId to information
     * @param column - the requested information for the errorId
     * @return the specific data
     */
    public static String getData(String errorId, csvColumn column){
        String retData = null;
        SelfRepairCsvLine line = csvMap.get(errorId);
        if (line != null) {
            retData = line.lineMap.get(column.toString());
        }

        if (retData == null) {
            Log.e(LOG_TAG, "missing data in CSV");
        }
        return retData;
    }

    /**
     * @return the CSV data
     */
    public static  String getCsv(){
        return csvData;
    }

}