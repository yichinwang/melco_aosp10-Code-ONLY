/*
 *******************************************************************************
 *
 * SelfRepairReportHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */
package com.redbend.client.self_repair;

import android.content.Context;
import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

import com.redbend.app.Event;
import com.redbend.app.EventHandler;
import com.redbend.app.EventVar;
import com.redbend.client.ClientService;
import com.redbend.client.Ipl;

import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONException;

import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class SelfRepairReportHandler extends EventHandler {
    private final static String LOG_TAG = "SelfRepairReportHandler";

    private final String CONFIGURED_REPORT_PATH = null;
    private final String SELF_REPAIR_REPORT_PREFIX_FILE_NAME = "self_repair_report_";
    private final String SELF_REPAIR_REPORT_SUFFIX = ".json";

    private final String DATA_UPLOAD_TYPE = "Data.Collection.1";

    private final String FAIL = "fail";
    private final String SUCCESS = "success";
    private final String RESULT_TAG = "result";
    private final String CORRECTIVE_TOOL_TAG = "corrective_tool";
    private final String CORRECTIVE_TOOL_DESC_TAG = "corrective_tool_desc";
    private final String FIX_TAG = "fix";
    private final String ERROR_ID_TAG = "error_id";
    private final String ECU_NAME_TAG = "ecu_name";
    private final String DETECTED_ERROR_DESC_TAG = "detected_error_desc";
    private final String ECU_ID_TAG = "ecu_id";
    private final String HEALTH_CHECKS_TAG = "health_checks";
    private final String RECHECKS_TAG = "rechecks";
    private final String VIN_TAG = "VIN";
    private final String HEALTH_CHECK_START_TIME_TAG = "health_check_start_time";
    private final String HEALTH_CHECK_END_TIME_TAG = "health_check_end_time";
    private final String RECHECK_START_TIME_TAG = "recheck_start_time";
    private final String RECHECK_END_TIME_TAG = "recheck_end_time";
    private final String SELF_REPAIR_INITIATOR_TAG = "self_repair_initiator";
    private final String OPERATION_ID_TAG = "operation_id";
    private final String INITIATOR_SERVER = "Server";
    private final String INITIATOR_DIL = "DIL";
    private final String INITIATOR_POLLING = "Polling";
    private final String INITIATOR_UNKNOWN = "Unknown";

    public SelfRepairReportHandler(Context ctx) {super(ctx);}

    @Override
    protected void genericHandler(Event ev) {
        ClientService cs = (ClientService) ctx;
        JSONObject mainObject = new JSONObject();
        String fixResult = null;
        String checkResult = null;
        String reCheckResult = null;
        int initiator = -1;
        String operationId = null;
        long checkStart = 0;
        long checkEnd = 0;
        long reCheckStart = 0;
        long reCheckEnd = 0;

        try {
            byte[] bytesData = ev.getVar("DMA_VAR_SELF_REPAIR_CHECK_RESULTS").getStrValue();
            checkResult = new String(bytesData);
        } catch (Exception e) {
            e.printStackTrace();
            Log.e(LOG_TAG, "DMA_VAR_SELF_REPAIR_CHECK_RESULTS is missing");
        }

        try {
            byte[] bytesData = ev.getVar("DMA_VAR_SELF_REPAIR_FIX_RESULTS").getStrValue();
            fixResult = new String(bytesData);
        } catch (NullPointerException e) {
            Log.d(LOG_TAG, "DMA_VAR_SELF_REPAIR_FIX_RESULTS is null");
            fixResult = null;
        } catch (Exception e) {
            e.printStackTrace();
            Log.e(LOG_TAG, "DMA_VAR_SELF_REPAIR_FIX_RESULTS is missing");
        }

        try {
            byte[] bytesData = ev.getVar("DMA_VAR_SELF_REPAIR_RECHECK_RESULTS").getStrValue();
            reCheckResult = new String(bytesData);
        } catch (NullPointerException e) {
            Log.d(LOG_TAG, "DMA_VAR_SELF_REPAIR_RECHECK_RESULTS is null");
            reCheckResult = null;
        } catch (Exception e) {
            Log.e(LOG_TAG, "DMA_VAR_SELF_REPAIR_RECHECK_RESULTS is missing");
            e.printStackTrace();
        }

        try {
            operationId = new String(ev.getVar("DMA_VAR_DESCMO_OPERATION_ID").getStrValue());
        } catch (NullPointerException e) {
            Log.d(LOG_TAG, "DMA_VAR_DESCMO_OPERATION_ID is null");
            operationId = null;
        } catch (Exception e) {
            Log.e(LOG_TAG, "DMA_VAR_DESCMO_OPERATION_ID is missing");
            e.printStackTrace();
        }

        try {
            initiator = ev.getVar("DMA_VAR_HEALTH_CHECK_INITIATOR").getValue();
        } catch (Exception e) {
            Log.e(LOG_TAG, "DMA_VAR_HEALTH_CHECK_INITIATOR is missing");
            e.printStackTrace();
        }

        try {
            checkStart = ev.getVar("DMA_VAR_HEALTH_CHECK_START_TIME").getLongValue();
        } catch (Exception e) {
            Log.e(LOG_TAG, "DMA_VAR_HEALTH_CHECK_START_TIME is missing");
            e.printStackTrace();
        }

        try {
            checkEnd = ev.getVar("DMA_VAR_HEALTH_CHECK_END_TIME").getLongValue();
        } catch (Exception e) {
            Log.e(LOG_TAG, "DMA_VAR_HEALTH_CHECK_END_TIME is missing");

        }

        try {
            reCheckStart = ev.getVar("DMA_VAR_HEALTH_CHECK_RECHECK_START_TIME").getLongValue();
        } catch (Exception e) {
            Log.e(LOG_TAG, "DMA_VAR_HEALTH_CHECK_RECHECK_START_TIME is missing");
            e.printStackTrace();
        }

        try {
            reCheckEnd = ev.getVar("DMA_VAR_HEALTH_CHECK_RECHECK_END_TIME").getLongValue();
        } catch (Exception e) {
            Log.e(LOG_TAG, "DMA_VAR_HEALTH_CHECK_RECHECK_END_TIME is missing");
            e.printStackTrace();
        }

        Log.d(LOG_TAG, "Create JSON array for health check");
        JSONArray checkArray = generateCheckList(checkResult, fixResult);
        Log.d(LOG_TAG, "Create JSON array for re-check");
        JSONArray reCheckArray = generateCheckList(reCheckResult, null);
        try {
            mainObject.put(VIN_TAG, Ipl.getDeviceId(ctx));
            mainObject.put(SELF_REPAIR_INITIATOR_TAG, getInitiatorString(initiator));
            if (operationId != null) {
                mainObject.put(OPERATION_ID_TAG, operationId);
            }
            SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            mainObject.put(HEALTH_CHECK_START_TIME_TAG, dateTimeFormat.format(new Date(checkStart * 1000)));
            mainObject.put(HEALTH_CHECK_END_TIME_TAG, dateTimeFormat.format(new Date(checkEnd * 1000)));
            if (reCheckStart != 0)
                mainObject.put(RECHECK_START_TIME_TAG, dateTimeFormat.format(new Date(reCheckStart * 1000)));
            if (reCheckEnd != 0)
                mainObject.put(RECHECK_END_TIME_TAG, dateTimeFormat.format(new Date(reCheckEnd * 1000)));
            if (checkArray != null)
                mainObject.put(HEALTH_CHECKS_TAG, checkArray);
            if (reCheckArray != null)
                mainObject.put(RECHECKS_TAG, reCheckArray);

        } catch (JSONException e) {
            e.printStackTrace();
        }

        String fileName = generateFileName(operationId);
        try (FileWriter file = new FileWriter(fileName)) {
            file.write(mainObject.toString());
            file.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        Event event = new Event("D2B_DATA_UPLOAD_START");
        event.addVar(new EventVar("DMA_VAR_DATA_UPLOAD_FILE_NAME", fileName));
        event.addVar(new EventVar("DMA_VAR_DATA_UPLOAD_TYPE", DATA_UPLOAD_TYPE));
        Log.d(LOG_TAG, "send event: D2B_DATA_UPLOAD_START, file name: " +
        		fileName + ", file type: " + DATA_UPLOAD_TYPE);
        cs.sendEvent(event);
    }

    /**
     * Returns a string of the initiator type
     * @param initiator - The Initiator ID
     * @return string of the initiator
     */
    private String getInitiatorString(int initiator) {
        String str;
        Log.d(LOG_TAG, "initiator is: " + initiator);
        switch (initiator){
            case 0:
                str = INITIATOR_SERVER;
                break;
            case 1:
                str = INITIATOR_DIL;
                break;
            case 2:
                str = INITIATOR_POLLING;
                break;
            default:
                str = INITIATOR_UNKNOWN;
                break;
        }
        return str;
    }

    /**
     *  This function generate the Self Report file name
     * @param operationId - DESCMO operation Id (exist if self repair was server initiated)
     * @return - Self Report file name
     */
    private String generateFileName(String operationId){
        SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
        String reportTime = dateTimeFormat.format(Calendar.getInstance().getTime());
        String fileName = SELF_REPAIR_REPORT_PREFIX_FILE_NAME + reportTime;

        if (operationId != null) {
            fileName += "_" + operationId;
        }
        fileName += SELF_REPAIR_REPORT_SUFFIX;
        return fileName;
    }

    /**
     *  This function can be used to generate check list array for health check and ReCheck.
     *  If fixList exist, The fix result will be added to the check object.
     *
     * @param CheckList - health check result information. format: 101,1,file.xml;103,1,file3.xml;102,0,
     * @param fixList - repair result information. format: 101,0;102,1
     * @return - JSON array of the procedure. null if failed
     */
    private JSONArray generateCheckList(String CheckList, String fixList) {
        JSONArray healthCheckArray = new JSONArray();
        Map<String, String> fixMap = new HashMap<>();

        Log.d(LOG_TAG, "fixList: " + fixList);
        Log.d(LOG_TAG, "CheckList: " + CheckList);

        if (CheckList == null)
            return null;

        if (fixList != null) {
            // Create map of fix results
            String[] fixResultArray = fixList.split(";");
            for (String fix : fixResultArray) {
                String[] fixData = fix.split(",");
                fixMap.put(fixData[0], fixData[1]);
            }
        }
        try {
            String[] checkResultArray= CheckList.split(";");
            for (String healthCheck : checkResultArray) {
                JSONObject object = new JSONObject();
                String[] data = healthCheck.split(",");
                String errorId = data[0];
                String checkResult = data[1];

                object.put(ERROR_ID_TAG, errorId);
                object.put(RESULT_TAG, checkResult.equals("1") ? FAIL : SUCCESS);
                object.put(ECU_NAME_TAG, SelfRepairInfo.getData(errorId, SelfRepairInfo.csvColumn.ECU_NAME));
                object.put(DETECTED_ERROR_DESC_TAG, SelfRepairInfo.getData(errorId, SelfRepairInfo.csvColumn.DETECTED_ERROR_DESC));
                object.put(ECU_ID_TAG, SelfRepairInfo.getData(errorId, SelfRepairInfo.csvColumn.ECU_ID));

                // in case of recheck, there are not fix result. therefore not fix object is needed
                if (checkResult.equals("1") && !fixMap.isEmpty()) {
                    JSONObject fixObject = new JSONObject();
                    String correctiveFile = data[2];
                    fixObject.put(RESULT_TAG, fixMap.get(errorId).equals("1") ? FAIL : SUCCESS);
                    fixObject.put(CORRECTIVE_TOOL_TAG, correctiveFile);
                    fixObject.put(CORRECTIVE_TOOL_DESC_TAG, SelfRepairInfo.getData(errorId, SelfRepairInfo.csvColumn.CORRECTIVE_TOOL_DESC));
                    object.put(FIX_TAG, fixObject);
                }
                healthCheckArray.put(object);
            }
        } catch (JSONException e) {
            e.printStackTrace();
            Log.e(LOG_TAG, "Failed to create JSON array");
            healthCheckArray = null;
        }

        if (healthCheckArray != null) {
            Log.d(LOG_TAG, "checkArray: " + healthCheckArray.toString());
        }
        return healthCheckArray;
    }
}