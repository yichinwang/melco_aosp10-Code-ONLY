package com.mitsubishielectric.ahu.normalrvc;

import android.app.Activity;
import android.os.RemoteException;
import android.util.Log;


public class SettingTest extends TesterBase {
    private ISettingManager mSettingManager;

    SettingTest(Activity activity, INormalRVCService remoteService, String baseTag) {
        super(activity, remoteService, baseTag, "SettingTest");
    }

    public boolean isInit() {
        return mSettingManager != null;
    }

    public void initSettingManager() {
        Log.d(TAG, "initSettingManager: entry\n");
        if (mSettingManager != null) {
            Log.i(TAG, "initSettingManager: ISettingManager already got");
            tryAppendLog("initSettingManager", "ISettingManager is already obtained");
            return;
        }else if (!checkBinder("initSettingManager")) {
            return;
        }

        try {
            mSettingManager = mNRVCDaemonBinder.getSettingManager();
            if (mSettingManager != null) {
                Log.i(TAG, "initSettingManager: NRVCServices.getSettingManager() returned valid object");
                tryAppendLog("initSettingManager", "NRVCServices.getSettingManager() returned valid object");

            } else {
                Log.w(TAG, "initSettingManager: NRVCServices.getSettingManager() returned null");
                tryAppendLog("initSettingManager", "NRVCServices.getSettingManager() returned null");
            }
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("initSettingManager", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("initSettingManager", "Exception caught: " + e.getMessage());
        }
    }

    public void getSVCGuidelineSetting() {
        Log.d(TAG, "getSVCGuidelineSetting: entry\n");
        if (mSettingManager == null) {
            Log.i(TAG, "getSVCGuidelineSetting: ISettingManager is null");
            tryAppendLog("getSVCGuidelineSetting", "ISettingManager is null");
            return;
        }

        try {
            boolean val = mSettingManager.getSetting(ISettingManager.SVC_GUIDELINE_SETTING);
            Log.i(TAG, "getSVCGuidelineSetting: val = " + val);
            tryAppendLog("getSVCGuidelineSetting", "val = " + val);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getSVCGuidelineSetting", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("getSVCGuidelineSetting", "Exception caught: " + e.getMessage());
        }
    }

    public void getSVCDelaySetting() {
        Log.d(TAG, "getSVCDelaySetting: entry\n");
        if (mSettingManager == null) {
            Log.i(TAG, "getSVCDelaySetting: ISettingManager is null");
            tryAppendLog("getSVCDelaySetting", "ISettingManager is null");
            return;
        }

        try {
            boolean val = mSettingManager.getSetting(ISettingManager.SVC_DELAY_SETTING);
            Log.i(TAG, "getSVCDelaySetting: val = " + val);
            tryAppendLog("getSVCDelaySetting", "val = " + val);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getSVCDelaySetting", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("getSVCDelaySetting", "Exception caught: " + e.getMessage());
        }
    }

    public void getGuidelineSetting() {
        Log.d(TAG, "getGuidelineSetting: entry\n");
        if (mSettingManager == null) {
            Log.i(TAG, "getGuidelineSetting: ISettingManager is null");
            tryAppendLog("getGuidelineSetting", "ISettingManager is null");
            return;
        }

        try {
            boolean val = mSettingManager.getSetting(ISettingManager.GUIDELINE_SETTING);
            Log.i(TAG, "getGuidelineSetting: val = " + val);
            tryAppendLog("getGuidelineSetting", "val = " + val);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getGuidelineSetting", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("getGuidelineSetting", "Exception caught: " + e.getMessage());
        }
    }

    public void getDelaySetting() {
        Log.d(TAG, "getDelaySetting: entry\n");
        if (mSettingManager == null) {
            Log.i(TAG, "getDelaySetting: ISettingManager is null");
            tryAppendLog("getDelaySetting", "ISettingManager is null");
            return;
        }

        try {
            boolean val = mSettingManager.getSetting(ISettingManager.DELAY_SETTING);
            Log.i(TAG, "getDelaySetting: val = " + val);
            tryAppendLog("getDelaySetting", "val = " + val);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getDelaySetting", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("getDelaySetting", "Exception caught: " + e.getMessage());
        }
    }

    public void getVirtualWallSetting() {
        Log.d(TAG, "getVirtualWallSetting: entry\n");
        if (mSettingManager == null) {
            Log.i(TAG, "getVirtualWallSetting: ISettingManager is null");
            tryAppendLog("getVirtualWallSetting", "ISettingManager is null");
            return;
        }

        try {
            boolean val = mSettingManager.getSetting(ISettingManager.VIRTUAL_WALL_SETTING);
            Log.i(TAG, "getVirtualWallSetting: val = " + val);
            tryAppendLog("getVirtualWallSetting", "val = " + val);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getVirtualWallSetting", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("getVirtualWallSetting", "Exception caught: " + e.getMessage());
        }
    }

    public void getSwingDoorsSetting() {
        Log.d(TAG, "getSwingDoorsSetting: entry\n");
        if (mSettingManager == null) {
            Log.i(TAG, "getSwingDoorsSetting: ISettingManager is null");
            tryAppendLog("getSwingDoorsSetting", "ISettingManager is null");
            return;
        }

        try {
            boolean val = mSettingManager.getSetting(ISettingManager.SWING_DOORS_SETTING);
            Log.i(TAG, "getSwingDoorsSetting: val = " + val);
            tryAppendLog("getSwingDoorsSetting", "val = " + val);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getSwingDoorsSetting", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("getSwingDoorsSetting", "Exception caught: " + e.getMessage());
        }
    }

    public void getFrontGuidelineSetting() {
        Log.d(TAG, "getFrontGuidelineSetting: entry\n");
        if (mSettingManager == null) {
            Log.i(TAG, "getFrontGuidelineSetting: ISettingManager is null");
            tryAppendLog("getFrontGuidelineSetting", "ISettingManager is null");
            return;
        }

        try {
            boolean val = mSettingManager.getSetting(ISettingManager.FRONT_GUIDELINE_SETTING);
            Log.i(TAG, "getFrontGuidelineSetting: val = " + val);
            tryAppendLog("getFrontGuidelineSetting", "val = " + val);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getFrontGuidelineSetting", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("getFrontGuidelineSetting", "Exception caught: " + e.getMessage());
        }
    }

    public void getStaticGuidelineSetting() {
        Log.d(TAG, "getStaticGuidelineSetting: entry\n");
        if (mSettingManager == null) {
            Log.i(TAG, "getStaticGuidelineSetting: ISettingManager is null");
            tryAppendLog("getStaticGuidelineSetting", "ISettingManager is null");
            return;
        }

        try {
            boolean val = mSettingManager.getSetting(ISettingManager.STATIC_GUIDELINE_SETTING);
            Log.i(TAG, "getStaticGuidelineSetting: val = " + val);
            tryAppendLog("getStaticGuidelineSetting", "val = " + val);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getStaticGuidelineSetting", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("getStaticGuidelineSetting", "Exception caught: " + e.getMessage());
        }
    }

    public void getCHMSLGuidelineSetting() {
        Log.d(TAG, "getCHMSLGuidelineSetting: entry\n");
        if (mSettingManager == null) {
            Log.i(TAG, "getCHMSLGuidelineSetting: ISettingManager is null");
            tryAppendLog("getCHMSLGuidelineSetting", "ISettingManager is null");
            return;
        }

        try {
            boolean val = mSettingManager.getSetting(ISettingManager.CHMSL_GUIDELINE);
            Log.i(TAG, "getCHMSLGuidelineSetting: val = " + val);
            tryAppendLog("getCHMSLGuidelineSetting", "val = " + val);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getCHMSLGuidelineSetting", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("getCHMSLGuidelineSetting", "Exception caught: " + e.getMessage());
        }
    }

    public void getDynamicCHMSLCenterlineSetting() {
        Log.d(TAG, "getDynamicCHMSLCenterlineSetting: entry\n");
        if (mSettingManager == null) {
            Log.i(TAG, "getDynamicCHMSLCenterlineSetting: ISettingManager is null");
            tryAppendLog("getDynamicCHMSLCenterlineSetting", "ISettingManager is null");
            return;
        }

        try {
            boolean val = mSettingManager.getSetting(ISettingManager.DYNAMIC_CHMSL_CENTERLINE);
            Log.i(TAG, "getDynamicCHMSLCenterlineSetting: val = " + val);
            tryAppendLog("getDynamicCHMSLCenterlineSetting", "val = " + val);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getDynamicCHMSLCenterlineSetting", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("getDynamicCHMSLCenterlineSetting", "Exception caught: " + e.getMessage());
        }
    }

    public void setSVCGuidelineSetting() {
        Log.d(TAG, "setSVCGuidelineSetting: entry\n");
        if (mSettingManager == null) {
            Log.i(TAG, "setSVCGuidelineSetting: ISettingManager is null");
            tryAppendLog("setSVCGuidelineSetting", "ISettingManager is null");
            return;
        }

        try {
            boolean val = mSettingManager.getSetting(ISettingManager.SVC_GUIDELINE_SETTING);
            boolean set_val = !val;
            mSettingManager.setSetting(ISettingManager.SVC_GUIDELINE_SETTING, set_val);
            Log.i(TAG, "setSVCGuidelineSetting: old val = " + val + ", new val = " + set_val);
            tryAppendLog("setSVCGuidelineSetting", " old val = " + val + ", new val = " + set_val);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("setSVCGuidelineSetting", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("setSVCGuidelineSetting", "Exception caught: " + e.getMessage());
        }
    }

    public void setSVCDelaySetting() {
        Log.d(TAG, "setSVCDelaySetting: entry\n");
        if (mSettingManager == null) {
            Log.i(TAG, "setSVCDelaySetting: ISettingManager is null");
            tryAppendLog("setSVCDelaySetting", "ISettingManager is null");
            return;
        }

        try {
            boolean val = mSettingManager.getSetting(ISettingManager.SVC_DELAY_SETTING);
            boolean set_val = !val;
            mSettingManager.setSetting(ISettingManager.SVC_DELAY_SETTING, set_val);
            Log.i(TAG, "setSVCDelaySetting: old val = " + val + ", new val = " + set_val);
            tryAppendLog("setSVCDelaySetting", " old val = " + val + ", new val = " + set_val);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("setSVCDelaySetting", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("setSVCDelaySetting", "Exception caught: " + e.getMessage());
        }
    }

    public void setGuidelineSetting() {
        Log.d(TAG, "setGuidelineSetting: entry\n");
        if (mSettingManager == null) {
            Log.i(TAG, "setGuidelineSetting: ISettingManager is null");
            tryAppendLog("setGuidelineSetting", "ISettingManager is null");
            return;
        }

        try {
            boolean val = mSettingManager.getSetting(ISettingManager.GUIDELINE_SETTING);
            boolean set_val = !val;
            mSettingManager.setSetting(ISettingManager.GUIDELINE_SETTING, set_val);
            Log.i(TAG, "setGuidelineSetting: old val = " + val + ", new val = " + set_val);
            tryAppendLog("setGuidelineSetting", " old val = " + val + ", new val = " + set_val);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("setGuidelineSetting", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("setGuidelineSetting", "Exception caught: " + e.getMessage());
        }
    }

    public void setDelaySetting() {
        Log.d(TAG, "setDelaySetting: entry\n");
        if (mSettingManager == null) {
            Log.i(TAG, "setDelaySetting: ISettingManager is null");
            tryAppendLog("setDelaySetting", "ISettingManager is null");
            return;
        }

        try {
            boolean val = mSettingManager.getSetting(ISettingManager.DELAY_SETTING);
            boolean set_val = !val;
            mSettingManager.setSetting(ISettingManager.DELAY_SETTING, set_val);
            Log.i(TAG, "setDelaySetting: old val = " + val + ", new val = " + set_val);
            tryAppendLog("setDelaySetting", " old val = " + val + ", new val = " + set_val);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("setDelaySetting", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("setDelaySetting", "Exception caught: " + e.getMessage());
        }
    }

    public void setVirtualWallSetting() {
        Log.d(TAG, "setVirtualWallSetting: entry\n");
        if (mSettingManager == null) {
            Log.i(TAG, "setVirtualWallSetting: ISettingManager is null");
            tryAppendLog("setVirtualWallSetting", "ISettingManager is null");
            return;
        }

        try {
            boolean val = mSettingManager.getSetting(ISettingManager.VIRTUAL_WALL_SETTING);
            boolean set_val = !val;
            mSettingManager.setSetting(ISettingManager.VIRTUAL_WALL_SETTING, set_val);
            Log.i(TAG, "setVirtualWallSetting: old val = " + val + ", new val = " + set_val);
            tryAppendLog("setVirtualWallSetting", " old val = " + val + ", new val = " + set_val);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("setVirtualWallSetting", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("setVirtualWallSetting", "Exception caught: " + e.getMessage());
        }
    }


    public void setSwingDoorsSetting() {
        Log.d(TAG, "setSwingDoorsSetting: entry\n");
        if (mSettingManager == null) {
            Log.i(TAG, "setSwingDoorsSetting: ISettingManager is null");
            tryAppendLog("setSwingDoorsSetting", "ISettingManager is null");
            return;
        }

        try {
            boolean val = mSettingManager.getSetting(ISettingManager.SWING_DOORS_SETTING);
            boolean set_val = !val;
            mSettingManager.setSetting(ISettingManager.SWING_DOORS_SETTING, set_val);
            Log.i(TAG, "setSwingDoorsSetting: old val = " + val + ", new val = " + set_val);
            tryAppendLog("setSwingDoorsSetting", " old val = " + val + ", new val = " + set_val);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("setSwingDoorsSetting", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("setSwingDoorsSetting", "Exception caught: " + e.getMessage());
        }
    }

    public void setFrontGuidelineSetting() {
        Log.d(TAG, "setFrontGuidelineSetting: entry\n");
        if (mSettingManager == null) {
            Log.i(TAG, "setFrontGuidelineSetting: ISettingManager is null");
            tryAppendLog("setFrontGuidelineSetting", "ISettingManager is null");
            return;
        }

        try {
            boolean val = mSettingManager.getSetting(ISettingManager.FRONT_GUIDELINE_SETTING);
            boolean set_val = !val;
            mSettingManager.setSetting(ISettingManager.FRONT_GUIDELINE_SETTING, set_val);
            Log.i(TAG, "setFrontGuidelineSetting: old val = " + val + ", new val = " + set_val);
            tryAppendLog("setFrontGuidelineSetting", " old val = " + val + ", new val = " + set_val);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("setFrontGuidelineSetting", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("setFrontGuidelineSetting", "Exception caught: " + e.getMessage());
        }
    }

    public void setStaticGuidelineSetting() {
        Log.d(TAG, "setStaticGuidelineSetting: entry\n");
        if (mSettingManager == null) {
            Log.i(TAG, "setStaticGuidelineSetting: ISettingManager is null");
            tryAppendLog("setStaticGuidelineSetting", "ISettingManager is null");
            return;
        }

        try {
            boolean val = mSettingManager.getSetting(ISettingManager.STATIC_GUIDELINE_SETTING);
            boolean set_val = !val;
            mSettingManager.setSetting(ISettingManager.STATIC_GUIDELINE_SETTING, set_val);
            Log.i(TAG, "setStatGuidelineSetting: old val = " + val + ", new val = " + set_val);
            tryAppendLog("setStaticGuideliniceSetting", " old val = " + val + ", new val = " + set_val);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("setStaticGuidelineSetting", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("setStaticGuidelineSetting", "Exception caught: " + e.getMessage());
        }
    }

    public void setCHMSLGuidelineSetting() {
        Log.d(TAG, "setCHMSLGuidelineSetting: entry\n");
        if (mSettingManager == null) {
            Log.i(TAG, "setCHMSLGuidelineSetting: ISettingManager is null");
            tryAppendLog("setCHMSLGuidelineSetting", "ISettingManager is null");
            return;
        }

        try {
            boolean val = mSettingManager.getSetting(ISettingManager.CHMSL_GUIDELINE);
            boolean set_val = !val;
            mSettingManager.setSetting(ISettingManager.CHMSL_GUIDELINE, set_val);
            Log.i(TAG, "setCHMSLGuidelineSetting: old val = " + val + ", new val = " + set_val);
            tryAppendLog("setCHMSLGuideliniceSetting", " old val = " + val + ", new val = " + set_val);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("setCHMSLGuidelineSetting", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("setCHMSLGuidelineSetting", "Exception caught: " + e.getMessage());
        }
    }

    public void setDynamicCHMSLCenterlineSetting() {
        Log.d(TAG, "setDynamicCHMSLCenterlineSetting: entry\n");
        if (mSettingManager == null) {
            Log.i(TAG, "setDynamicCHMSLCenterlineSetting: ISettingManager is null");
            tryAppendLog("setDynamicCHMSLCenterlineSetting", "ISettingManager is null");
            return;
        }

        try {
            boolean val = mSettingManager.getSetting(ISettingManager.DYNAMIC_CHMSL_CENTERLINE);
            boolean set_val = !val;
            mSettingManager.setSetting(ISettingManager.DYNAMIC_CHMSL_CENTERLINE, set_val);
            Log.i(TAG, "setDynamicCHMSLCenterlineSetting: old val = " + val + ", new val = " + set_val);
            tryAppendLog("setDynamicCHMSLCenterlineSetting", " old val = " + val + ", new val = " + set_val);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("setDynamicCHMSLCenterlineSetting", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("setDynamicCHMSLCenterlineSetting", "Exception caught: " + e.getMessage());
        }
    }

}