/**
 * @file       ManualCmdMap.java
 * @brief      Class for Manual command Map.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Praveen
 */

package com.mitsubishielectric.ahu.app.antitheft.data.cpucom;

import com.mitsubishielectric.ahu.app.antitheft.common.constant.AntiTheftConstants;

import java.util.HashMap;

/**
 * @brief Class for Manual command Map.
 */
public class ManualCmdMap {

    HashMap<Integer, Byte> mManualMap = new HashMap<>();

    /**
     * Method for Manual command map
     */
    public ManualCmdMap() {

        mManualMap.put(AntiTheftConstants.AntiTheftManualId.ZERO_ID,
                AntiTheftConstants.AntiTheftManual.ZERO);
        mManualMap.put(AntiTheftConstants.AntiTheftManualId.ONE_ID,
                AntiTheftConstants.AntiTheftManual.ONE);
        mManualMap.put(AntiTheftConstants.AntiTheftManualId.TWO_ID,
                AntiTheftConstants.AntiTheftManual.TWO);
        mManualMap.put(AntiTheftConstants.AntiTheftManualId.THREE_ID,
                AntiTheftConstants.AntiTheftManual.THREE);
        mManualMap.put(AntiTheftConstants.AntiTheftManualId.FOUR_ID,
                AntiTheftConstants.AntiTheftManual.FOUR);
        mManualMap.put(AntiTheftConstants.AntiTheftManualId.FIVE_ID,
                AntiTheftConstants.AntiTheftManual.FIVE);
        mManualMap.put(AntiTheftConstants.AntiTheftManualId.SIX_ID,
                AntiTheftConstants.AntiTheftManual.SIX);
        mManualMap.put(AntiTheftConstants.AntiTheftManualId.SEVEN_ID,
                AntiTheftConstants.AntiTheftManual.SEVEN);
        mManualMap.put(AntiTheftConstants.AntiTheftManualId.EIGHT_ID,
                AntiTheftConstants.AntiTheftManual.EIGHT);
        mManualMap.put(AntiTheftConstants.AntiTheftManualId.NINE_ID,
                AntiTheftConstants.AntiTheftManual.NINE);
    }

    /**
     * @brief Method to get manual byte
     * @param manualInput : int
     * @return data : byte of the manual input
     */
    public  byte getMannualByte(int manualInput) {

        byte data = 0;

        if (!mManualMap.isEmpty() && mManualMap.containsKey(manualInput)) {
            data = mManualMap.get(manualInput);
        }

        return data;
    }
}
