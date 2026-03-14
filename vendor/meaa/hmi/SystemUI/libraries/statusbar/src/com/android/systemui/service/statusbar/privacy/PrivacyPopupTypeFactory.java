/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.privacy;

import com.mitsubishielectric.ahu.hmi.support.systemui.privacy.EPrivacyPopupType;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 07/08/20.
 */
public class PrivacyPopupTypeFactory {

    public static final PrivacyPopupTypeParams create(EPrivacyPopupType popupType) {

        switch (popupType) {
            case SOS_FOR_332:
                return new SosForBevPrivacyPopupTypeParams();
            case SOS:
                return new SosPrivacyPopupTypeParams();
            case SOS_WITH_HELP:
                return new HelpPrivacyPopupTypeParams();
            default:
                return new NotDisplayPrivacyPopupTypeParams();
        }
    }
}
