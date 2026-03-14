/*
 *******************************************************************************
 *
 * UsbSecurityHandler.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;

import android.content.Context;

import com.redbend.app.Event;
import com.redbend.app.EventHandler;
import com.redbend.app.EventVar;
import java.nio.charset.StandardCharsets;

import com.redbend.client.UsbSecurity.E_USB_SECURITY_OPERATION;

public class UsbSecurityHandler extends EventHandler {
    private static final String LOG_TAG = "UsbSecurityHandler";

    final static String B2D_USB_SECURITY_SECURE = "B2D_USB_SECURITY_SECURE";
    final static String B2D_USB_SECURITY_UNSECURE = "B2D_USB_SECURITY_UNSECURE";
    private final static String D2B_USB_SECURITY_RES = "D2B_USB_SECURITY_RES";

    private final static String VAR_FILE_PATH = "VAR_FILE_PATH";
    private final static String VAR_RESPONSE_RESULT = "VAR_RESPONSE_RESULT";

    private final static int SUCCESS = 0;
    private final static int FAIL = 1;

    UsbSecurityHandler(Context ctx) {
        super(ctx);
    }

    /**
     * this function catch USB security request events and trigger the USB security handler with the proper security action
     * send back the result for valid event
     * 
     * @param ev - requested event
     */
    @Override
    protected void genericHandler(Event ev) {
        ClientService cs = (ClientService) ctx;
        int result = FAIL;

        if (ev.getName().equals(B2D_USB_SECURITY_SECURE) || 
            ev.getName().equals(B2D_USB_SECURITY_UNSECURE)) {

            E_USB_SECURITY_OPERATION usbSecurityOperation = E_USB_SECURITY_OPERATION.USB_OPERATION_Secure;
        
            if (ev.getName().equals(B2D_USB_SECURITY_UNSECURE)) {
                usbSecurityOperation = E_USB_SECURITY_OPERATION.USB_OPERATION_UnSecure;
            }

            result = UsbSecurity.handleUsbSecurity(getVarFilePath(ev), usbSecurityOperation);
            if ((SUCCESS == result)||(FAIL == result)) {
                cs.sendEvent(createUsbSecurityResEvent(result));
            }
        }


    }

    private Event createUsbSecurityResEvent(int value) {
        Event ev = new Event(D2B_USB_SECURITY_RES);
        EventVar var = new EventVar(VAR_RESPONSE_RESULT, value);

        ev.addVar(var);
        return ev;
    }

    private String getVarFilePath(Event ev) {
        return new String(ev.getVarStrValue(VAR_FILE_PATH), StandardCharsets.UTF_8);
    }
}
