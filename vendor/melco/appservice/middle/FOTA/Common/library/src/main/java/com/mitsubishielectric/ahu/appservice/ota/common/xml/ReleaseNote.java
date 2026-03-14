/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.xml;

public class ReleaseNote {
    private final String mComponentVersion;
    private final String mWhatsNew;
    private final String mComponentVersionDescription;
    private final String mRN;

    public ReleaseNote(String componentVersion, String whatsNew, String componentVersionDescription, String RN) {
        mComponentVersion = componentVersion;
        mWhatsNew = whatsNew;
        mComponentVersionDescription = componentVersionDescription;
        mRN = RN;
    }

    public String getComponentVersion() {
        return mComponentVersion;
    }

    public String getWhatsNew() {
        return mWhatsNew;
    }

    public String getComponentVersionDescription() {
        return mComponentVersionDescription;
    }

    public String getRN() {
        return mRN;
    }
}