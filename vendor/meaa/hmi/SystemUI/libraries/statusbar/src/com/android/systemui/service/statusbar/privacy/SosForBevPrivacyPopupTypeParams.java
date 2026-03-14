/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.privacy;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 07/08/20.
 */

public class SosForBevPrivacyPopupTypeParams extends PrivacyPopupTypeParams {

    public SosForBevPrivacyPopupTypeParams() {
        super();
        GLog.d(TAG, "Privacy popup type = SOS for Bev500");
    }

    @Override
    protected int getBodyFirstOnId() {
        return hmi.common.resources.R.string.geolocation_popup_description_first_on;
    }

    @Override
    protected int getBodyFirstOffId() {
        return hmi.common.resources.R.string.geolocation_popup_description_first_off;
    }

    @Override
    protected int getBodySecondOnId() {
        return hmi.common.resources.R.string.geolocation_popup_description_second_on;
    }

    @Override
    protected int getBodySecondOffId() {
        return hmi.common.resources.R.string.geolocation_popup_description_second_off;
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
