/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.privacy;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 04.08.20.
 */
public abstract class PrivacyPopupTypeParams {
    protected static final String TAG = PrivacyPopupTypeParams.class.getSimpleName();
    protected static final int UNDEFINED = -1;

    public PrivacyPopupTypeParams() {
    }

    public int getTitleOnResId() {
        return hmi.common.resources.R.string.geolocation_popup_title_on;
    }

    public int getTitleOffResId() {
        return hmi.common.resources.R.string.geolocation_popup_title_off;
    }

    public int getBodyFirstOnResId() {
        return getBodyFirstOnId();
    }

    public int getBodyFirstOffResId() {
        return getBodyFirstOffId();
    }

    public int getBodySecondOnResId() {
        return getBodySecondOnId();
    }

    public int getBodySecondOffResId() {
        return getBodySecondOffId();
    }

    public int getBodyHelpResId() {
        return getBodyHelpId();
    }

    public int getBodyManualResId() {
        return getBodyManualId();
    }

    protected abstract int getBodyFirstOnId();
    protected abstract int getBodyFirstOffId();
    protected abstract int getBodySecondOnId();
    protected abstract int getBodySecondOffId();
    protected abstract int getBodyHelpId();
    protected abstract int getBodyManualId();
}
