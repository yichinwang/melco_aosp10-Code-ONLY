package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.lcderror;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.LCDEP_ON_LCD_ERROR;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerial;

public class LcdErrorLogger {
    public void logLcdError(boolean lcdErrorFlag, boolean lcdErrorFlagSeen) {
        MLog.w(
                ISM_FUNCTION_ID,
                LCDEP_ON_LCD_ERROR,
                "onLcdError, lcd flag: " + lcdErrorFlag + " lcd flag seen: " + lcdErrorFlagSeen);
        LogdogSerial.w("ISM", "LCD error occured, LCD Error Flag is " + lcdErrorFlag);
    }
}
