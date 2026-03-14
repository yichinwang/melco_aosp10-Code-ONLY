/*
 *******************************************************************************
 *
 * RuleEngineHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.content.res.Resources;
import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;

import com.redbend.app.Event;
import com.redbend.app.EventHandler;
import com.redbend.app.EventVar;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;
import com.mitsubishielectric.ahu.appservice.ota.rb.R;

public class RuleEngineHandler extends EventHandler {
    private final static String LOG_TAG = "RuleEngineHandler";
    private final static String DEFAULT_TARGET = "";
    private final static String RULE_ENGINE_PLAN = "/data/data/com.redbend.client/files/ruleEngine.plan";

    public RuleEngineHandler(Context ctx) {
        super(ctx);
    }

    private boolean isRuleEnginePlanExist()
    {
        boolean isExist = false;
        Resources res = ((ClientService) ctx).getResources();
        if (res.getBoolean(R.bool.isJsystem) || res.getBoolean(R.bool.isDebugEnabled)) { // Simulation plan allowed only in debug mode or Jsystem mode
            File file = new File(RULE_ENGINE_PLAN);
            isExist = file.exists();
        }
        Log.i(LOG_TAG, "isRuleEnginePlanExist " + isExist);
        return isExist;
    }

    private void sendRuleEnginePlanConditions(Event ev) throws Exception {
        String variables = new String(ev.getVarStrValue("VAR_CONDITIONS"));

        //split Events
        String[] eventVariables = variables.split(";");

        Map<String, Integer> ruleEngineVariables = getRuleEnginePlanConditions();
        if (!ruleEngineVariables.isEmpty()) {
            //send Events
            String target = DEFAULT_TARGET;
            try{
                target = new String(ev.getVarStrValue("VAR_TARGET"));
            } catch(Exception e)
            {
                // just skip error in situation when target is empty
            }
            for (String setElement : eventVariables) {
                if (ruleEngineVariables.containsKey(setElement)) {
                    Event event = new Event("D2B_CONDITION_VALUE_UPDATE")
                   .addVar(new EventVar("VAR_TARGET", target))
                    .addVar(new EventVar("VAR_NAME", setElement))
                    .addVar(new EventVar("VAR_VALUE", ruleEngineVariables.get(setElement)));
                    ((ClientService) ctx).sendEvent(event);
                }
            }
        }
    }

    private Map<String , Integer> getRuleEnginePlanConditions() throws Exception {
        Map<String, Integer> ruleEngineVariables = new HashMap<>();
        try(Scanner scan = new Scanner(new File(RULE_ENGINE_PLAN))) {

            while (scan.hasNext()) {
                //get next condition from RuleEnginePlan
                String line = scan.nextLine();
                Log.i(LOG_TAG, "getRuleEnginePlanConditions line: " + line);
                String[] splitRuleEng = line.split("=");

                //save RuleEnginePlan condition to Map
                if (splitRuleEng.length >= 2) {
                    ruleEngineVariables.put(splitRuleEng[0], Integer.valueOf(splitRuleEng[1]));
                }
            }
        } catch (FileNotFoundException e) {
            Log.d(LOG_TAG, new Exception().initCause(e).getCause().toString());
            throw e;
        }
        return ruleEngineVariables;
    }

    @Override
    protected void genericHandler(Event ev) {
        Log.d(LOG_TAG, "RuleEngineHandler got B2D_GET_CONDITIONS_VALUES");

        if (isRuleEnginePlanExist()) {
            try {
                sendRuleEnginePlanConditions(ev);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        else {
            BluetoothAdapter mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
            int bluetoothCondition = 0;

            if (mBluetoothAdapter != null) {
                bluetoothCondition = mBluetoothAdapter.isEnabled() ? 1 : 0;
            }

            ((ClientService) ctx).sendEvent(new Event("D2B_CONDITION_VALUE_UPDATE")
                    .addVar(new EventVar("VAR_TARGET", DEFAULT_TARGET))
                    .addVar(new EventVar("VAR_NAME","DIL_btCondParam"))
                    .addVar(new EventVar("VAR_VALUE",bluetoothCondition)));
        }
    }
}
