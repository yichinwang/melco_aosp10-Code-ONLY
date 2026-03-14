/* COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED */

package com.mitsubishielectric.ahu.normalrvc;

import android.app.Activity;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import android.view.Surface;

/**
 * Provides methods which call remote procedures of NormalRVC daemon exposed via Binder IPC.
 * The target remote procedures belong to NormalRVC's "normal" mode (i.e. when the daemon is not in
 * EngineeringMode and not in Diagnostics mode).
 */
public class NormalTester extends TesterBase {

    private Surface mSurface = null;
    private boolean mDelaySetting = false;
    private boolean mGuidelineSetting = false;

    public NormalTester(Activity activity, INormalRVCService remoteService, String baseTag) {
        super(activity, remoteService, baseTag, "NormalTester");
    }

//--------------------------------------------------------------------------------------------------
    private ICameraStatusListener mCameraStatusListener = new ICameraStatusListener.Stub() {
        @Override
        public void onCameraStatusSet(int i) throws RemoteException {
            Log.i(TAG, "onCameraStatusSet: new value = " + String.valueOf(i) + "\n");
            tryAppendLog("onCameraStatusSet", "new value = " + String.valueOf(i));
        }
    };

    private ISettingsListener mSettingsListener = new ISettingsListener.Stub() {
        @Override
        public void onSettingSet(int setting, boolean onoff) throws RemoteException
        {
            Log.i(TAG, "onSettingSet: new value = " + String.valueOf(onoff)+ " Setting type: " + setting + "\n");
            tryAppendLog("onSettingSet","new value = " + String.valueOf(onoff) + " Setting type: " + setting);
        }
    };

    private IRVCStatusListener rvcStatusListener = new IRVCStatusListener.Stub() {
        @Override
        public void onRVCStatus(boolean status) throws RemoteException {
            Log.i(TAG, "onRVCStatus: new value = " + String.valueOf(status) + "\n");
            tryAppendLog("onRVCStatus", "new value = " + String.valueOf(status));
        }
    };

    private IHatchStatusListener mHatchStatusListener = new IHatchStatusListener.Stub() {
        @Override
        public void onHatchStatusChanged(boolean isHatchOpened) throws RemoteException {
            Log.i(TAG, "onHatchStatusChanged: new value = " +
                    String.valueOf(isHatchOpened) + "\n");
            tryAppendLog("onHatchStatusChanged", "new value = " +
                    String.valueOf(isHatchOpened));
        }
    };

    private ITouchControlListener mTouchControlListener = new ITouchControlListener.Stub() {
        @Override
        public void onRoleChanged() throws RemoteException {
            Log.i(TAG, "onRoleChanged\n");
            tryAppendLog("onRoleChanged", "");
        }
    };

//--------------------------------------------------------------------------------------------------

    public void activate() {
        Log.d(TAG, "activate: entry\n");
        if (!checkBinder("activate")) {
            return;
        }

        try {
            mNRVCDaemonBinder.activate(rvcStatusListener);
            tryAppendLog("activate", "called");
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("activate", "RemoteException caught: " + e.getMessage());
        }
    }

    public void startPreview() {
        Log.d(TAG, "startPreview: entry\n");
        if (!checkBinder("startPreview")) {
            return;
        }

        try {
            mNRVCDaemonBinder.start(INormalRVCService.CAMERA_VIEW_REAR);
            tryAppendLog("startPreview", "called");
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("startPreview", "RemoteException caught: " + e.getMessage());
        }
    }

    public void stopPreview() {
        Log.d(TAG, "stopPreview: entry\n");
        if (!checkBinder("stopPreview")) {
            return;
        }

        try {
            mNRVCDaemonBinder.stop();
            tryAppendLog("stopPreview", "called");
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("stopPreview", "RemoteException caught: " + e.getMessage());
        }
    }

    public void getSurface() {
        Log.d(TAG, "getSurface: entry\n");
        if (!checkBinder("getSurface"))
            return;

        try {
            mSurface = mNRVCDaemonBinder.getSurface();
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getSurface", "RemoteException caught: " + e.getMessage());
        }

        if (mSurface.isValid()) {
            Log.d(TAG, "getSurface: received surface is valid and ready to use\n");
            tryAppendLog("getSurface", "surface is valid and ready for use");
        }
        else {
            Log.e(TAG, "getSurface: received surface is not valid\n");
            tryAppendLog("getSurface", "received surface is not valid");
        }
    }

    public void getCameraType() {
        Log.d(TAG, "getCameraType: entry\n");
        if (!checkBinder("getCameraType"))
            return;

        try {
            int cameraType = mNRVCDaemonBinder.getCameraType();
            Log.d(TAG, "getCameraType: received cameraType = " + String.valueOf(cameraType) +
                    "\n");
            tryAppendLog("getCameraType", "received cameraType = " +
                    String.valueOf(cameraType));

        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getCameraType", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    public void getVideoInputStatus() {
        Log.d(TAG, "getVideoInputStatus: entry\n");
        if (!checkBinder("getVideoInputStatus")) {
            return;
        }

        try {
            int status = mNRVCDaemonBinder.getVideoInputStatus();
            Log.d(TAG, "getVideoInputStatus: received status = " + status + "\n");
            tryAppendLog("getVideoInputStatus", "received status = " + status);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getVideoInputStatus", "RemoteException caught: " + e.getMessage());
        }
    }

    public void changeDelaySetting() {
        Log.d(TAG, "setDelaySetting: entry\n");
        if (!checkBinder("setDelaySetting"))
            return;

        mDelaySetting = !mDelaySetting;
        try {
            Log.d(TAG, "setDelaySetting: setting to " + String.valueOf(mDelaySetting) + "\n");
            tryAppendLog("setDelaySetting", "setting to " +
                    String.valueOf(mDelaySetting));

            boolean success = mNRVCDaemonBinder.setDelaySetting(mDelaySetting);

            Log.d(TAG, "setDelaySetting: operation " + ( success ? "succeeded" : "failed"));
            tryAppendLog("setDelaySetting", "operation " +
                    ( success ? "succeeded" : "failed"));
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("setDelaySetting", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    public void getDelaySetting() {
        Log.d(TAG, "getDelaySetting: entry\n");
        if (!checkBinder("getDelaySetting"))
            return;

        try {
            boolean delaySetting = mNRVCDaemonBinder.getDelaySetting();
            Log.d(TAG, "getDelaySetting: received status = " + String.valueOf(delaySetting) +
                    "\n");
            tryAppendLog("getDelaySetting", "received status = " +
                    String.valueOf(delaySetting));

        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getDelaySetting", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    //----------

    public void addCameraStatusListener() {
        Log.d(TAG, "addCameraStatusListener: entry\n");

        if (!checkBinder("addCameraStatusListener"))
            return;

        try {
            mNRVCDaemonBinder.addCameraStatusListener(mCameraStatusListener);
            Log.d(TAG, "addCameraStatusListener: listener added\n");
            tryAppendLog("addCameraStatusListener", "listener added");
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("addCameraStatusListener", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    public void removeCameraStatusListener() {
        Log.d(TAG, "removeCameraStatusListener: entry\n");

        if (!checkBinder("removeCameraStatusListener"))
            return;

        try {
            mNRVCDaemonBinder.removeCameraStatusListener(mCameraStatusListener);
            Log.d(TAG, "removeCameraStatusListener: listener removed\n");
            tryAppendLog("removeCameraStatusListener", "listener removed");
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("removeCameraStatusListener", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    public void addSettingsListener() {
        Log.d(TAG, "addSettingsListener: entry\n");

        if (!checkBinder("addSettingsListener"))
            return;

        try {
            mNRVCDaemonBinder.addSettingsListener(mSettingsListener);
            Log.d(TAG, "addSettingsListener: listener added\n");
            tryAppendLog("addSettingsListener", "listener added");
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("addSettingsListener", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    public void removeSettingsListener() {
        Log.d(TAG, "removeSettingsListener: entry\n");

        if (!checkBinder("removeSettingsListener"))
            return;

        try {
            mNRVCDaemonBinder.removeSettingsListener(mSettingsListener);
            Log.d(TAG, "removeSettingsListener: listener removed\n");
            tryAppendLog("removeSettingsListener", "listener removed");
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("removeSettingsListener", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    public void addHatchStatusListener() {
        Log.d(TAG, "addHatchStatusListener: entry\n");

        if (!checkBinder("addHatchStatusListener"))
            return;

        try {
            mNRVCDaemonBinder.addHatchStatusListener(mHatchStatusListener);
            Log.d(TAG, "addHatchStatusListener: listener added\n");
            tryAppendLog("addHatchStatusListener", "listener added");
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("addHatchStatusListener", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    public void removeHatchStatusListener() {
        Log.d(TAG, "removeHatchStatusListener: entry\n");

        if (!checkBinder("removeHatchStatusListener"))
            return;

        try {
            mNRVCDaemonBinder.removeHatchStatusListener(mHatchStatusListener);
            Log.d(TAG, "removeHatchStatusListener: listener removed\n");
            tryAppendLog("removeHatchStatusListener", "listener removed");
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("removeHatchStatusListener", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    public void getHatchOpenedStatus() {
        Log.d(TAG, "getHatchOpenedStatus: entry\n");
        if (!checkBinder("getHatchOpenedStatus"))
            return;

        try {
            boolean hatchOpened = mNRVCDaemonBinder.getHatchOpenedStatus();
            Log.d(TAG, "getHatchOpenedStatus: received status = " + String.valueOf(hatchOpened) +
                    "\n");
            tryAppendLog("getHatchOpenedStatus", "received status = " +
                    String.valueOf(hatchOpened));

        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getHatchOpenedStatus", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    public void addTouchControlListener() {
        Log.d(TAG, "addTouchControlListener: entry\n");

        if (!checkBinder("addTouchControlListener"))
            return;

        try {
            mNRVCDaemonBinder.addTouchControlListener(mTouchControlListener);
            Log.d(TAG, "addTouchControlListener: listener added\n");
            tryAppendLog("addTouchControlListener", "listener added");
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("addTouchControlListener", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    public void removeTouchControlListener() {
        Log.d(TAG, "removeTouchControlListener: entry\n");

        if (!checkBinder("removeTouchControlListener"))
            return;

        try {
            mNRVCDaemonBinder.removeTouchControlListener(mTouchControlListener);
            Log.d(TAG, "removeTouchControlListener: listener removed\n");
            tryAppendLog("removeTouchControlListener", "listener removed");
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("removeTouchControlListener", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    public void changeGuidelineSetting() {

        Log.d(TAG, "setGuidelineSetting: entry\n");
        if (!checkBinder("setGuidelineSetting"))
            return;

        mGuidelineSetting = !mGuidelineSetting;
        try {
            Log.d(TAG, "setGuidelineSetting: setting to " + String.valueOf(mGuidelineSetting) + "\n");
            tryAppendLog("setGuidelineSetting", "setting to " +
                    String.valueOf(mGuidelineSetting));

            boolean success = mNRVCDaemonBinder.setGuidelineSetting(mGuidelineSetting);

            Log.d(TAG, "setGuidelineSetting: operation " + ( success ? "succeeded" : "failed"));
            tryAppendLog("setGuidelineSetting", "operation " +
                    ( success ? "succeeded" : "failed"));
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("setGuidelineSetting", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    public void getGuidelineSetting() {
        Log.d(TAG, "getGuidelineSetting: entry\n");
        if (!checkBinder("getGuidelineSetting"))
            return;

        try {
            boolean guidelineSetting = mNRVCDaemonBinder.getGuidelineSetting();
            Log.d(TAG, "getGuidelineSetting: received status = " + String.valueOf(guidelineSetting) +
                    "\n");
            tryAppendLog("getGuidelineSetting", "received status = " +
                    String.valueOf(guidelineSetting));

        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getGuidelineSetting", "RemoteException caught: " +
                    e.getMessage());
        }
    }
}
