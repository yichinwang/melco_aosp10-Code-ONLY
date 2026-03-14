/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.privacy;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 07/08/20.
 */
public class NotDisplayPrivacyPopupTypeParams extends PrivacyPopupTypeParams {

    public NotDisplayPrivacyPopupTypeParams() {
        super();
        GLog.d(TAG, "Privacy popup type = NOT DISPLAY");
    }

    @Override
    protected int getBodyFirstOnId() {
        return UNDEFINED;
    }

    @Override
    protected int getBodyFirstOffId() {
        return UNDEFINED;
    }

    @Override
    protected int getBodySecondOnId() {
        return UNDEFINED;
    }

    @Override
    protected int getBodySecondOffId() {
        return UNDEFINED;
    }

    @Override
    protected int getBodyHelpId() {
        return UNDEFINED;
    }

    @Override
    protected int getBodyManualId() {
        return UNDEFINED;
    }
}
