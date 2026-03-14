/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.externalinputkey;

import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;

/** This class is intended to initialise External Input Key Control related classes */
public final class ExternalInputKeyBuilder {
    private final ExternalInputKeyInterceptorControl mExternalInputKeyInterceptorControl;

    public ExternalInputKeyBuilder(ExternalInputKeyManager externalInputKeyManager) {
        EikInterceptedEventLogger eikInterceptedEventLogger = new EikInterceptedEventLogger();
        IExternalInputKeyInterceptor externalInputKeyInterceptor =
                new ExternalInputKeyInterceptor(externalInputKeyManager, eikInterceptedEventLogger);

        mExternalInputKeyInterceptorControl =
                new ExternalInputKeyInterceptorControl(externalInputKeyInterceptor);
    }

    public ExternalInputKeyInterceptorControl getExternalInputKeyControl() {
        return mExternalInputKeyInterceptorControl;
    }
}
