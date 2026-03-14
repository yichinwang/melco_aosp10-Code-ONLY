/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.listeners;

import com.mitsubishielectric.ahu.normalrvc.ISettingManager;
import com.mitsubishielectric.ahu.normalrvc.ISettingsListener;
import com.mitsubishielectric.normalrvc.consoletestapp.nrvc.commands.status.GuidelineSettingsParam;

class SettingsListener extends ISettingsListener.Stub {
    private String getSettingName(int setting) {
        String result = "";
        switch (setting) {
            case ISettingManager.DELAY_SETTING:
                result = "ISettingsListener.DelaySetting: ";
                break;
            case ISettingManager.GUIDELINE_SETTING:
                result = "ISettingsListener.GuidelineSetting: ";
                break;
            case ISettingManager.SVC_DELAY_SETTING:
                result = "ISettingsListener.SvcDelaySetting: ";
                break;
            case ISettingManager.SVC_GUIDELINE_SETTING:
                result = "ISettingsListener.SvcGuidelineSetting: ";
                break;
            case ISettingManager.FRONT_GUIDELINE_SETTING:
                result = "ISettingListener.FfcGuidelineSetting: ";
                break;
            case ISettingManager.VIRTUAL_WALL_SETTING:
                result = "ISettingsListener.VirtualWallSetting: ";
                break;
            default:
                result = "ISettingListener.UnknownSetting: ";
                break;
        }

        return result;

    }

    ;

    @Override
    public void onSettingSet(int setting, boolean onoff) {
        System.out.println();
        System.out.println("---");
        System.out.println(getSettingName(setting) + onoff);
        System.out.println("---");
        System.out.println();

    }


}