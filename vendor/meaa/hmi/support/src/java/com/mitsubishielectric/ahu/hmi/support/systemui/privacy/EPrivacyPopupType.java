/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.systemui.privacy;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 28/08/20.
 */
public enum EPrivacyPopupType {

    NOT_DISPLAY,
    SOS_FOR_332,
    SOS,
    SOS_WITH_HELP;

    /**
     * Constant for PrivacyPopup type {@link EPrivacyPopupType#NOT_DISPLAY}
     */
    public static final int NOT_DISPLAY_VALUE = 0;

    /**
     * Constant for PrivacyPopup type {@link EPrivacyPopupType#SOS_FOR_332}
     */
    public static final int SOS_FOR_332_VALUE = 1;

    /**
     * Constant for PrivacyPopup type {@link EPrivacyPopupType#SOS}
     */
    public static final int SOS_VALUE = 2;

    /**
     * Constant for PrivacyPopup type {@link EPrivacyPopupType#SOS_WITH_HELP}
     */
    public static final int SOS_WITH_HELP_VALUE = 3;

    static {
        NOT_DISPLAY.mValue = NOT_DISPLAY_VALUE;
        SOS_FOR_332.mValue = SOS_FOR_332_VALUE;
        SOS.mValue = SOS_VALUE;
        SOS_WITH_HELP.mValue = SOS_WITH_HELP_VALUE;
    }

    private int mValue;

    public int value() {
        return mValue;
    }

    public static EPrivacyPopupType getPopupTypeByValue(int value) {
        switch (value) {
            default:
            case NOT_DISPLAY_VALUE:
                return NOT_DISPLAY;
            case SOS_FOR_332_VALUE:
                return SOS_FOR_332;
            case SOS_VALUE:
                return SOS;
            case SOS_WITH_HELP_VALUE:
                return SOS_WITH_HELP;
        }
    }
}
