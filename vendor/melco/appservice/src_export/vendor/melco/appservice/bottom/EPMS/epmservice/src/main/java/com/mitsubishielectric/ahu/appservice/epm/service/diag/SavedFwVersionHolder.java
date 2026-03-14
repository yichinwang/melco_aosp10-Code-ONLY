/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.diag;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;

/** Holds LAN9360 saved firmware version */
public class SavedFwVersionHolder implements ISavedFwVersionGetter, ISavedFwVersionSetter {
    private FwVersion mFwVersion;

    @Override
    public synchronized FwVersion getFwVersion() {
        return mFwVersion;
    }

    @Override
    public synchronized void setFwVersion(FwVersion fwVersion) {
        mFwVersion = fwVersion;
    }
}
