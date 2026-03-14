package com.mitsubishielectric.ahu.normalrvc;

import android.app.Activity;
import android.os.RemoteException;
import android.util.Log;

public class IconTester extends TesterBase {

    private ICameraIconManager mCameraIconManager = null;
    public IconTester(Activity activity, INormalRVCService remoteService, String baseTag) {
        super(activity, remoteService, baseTag, "TouchEventManager");
    }

    private ICameraIconStatusListener mCameraIconStatusListener = new ICameraIconStatusListener.Stub() {
        @Override
        public void onCameraIconStatusChange(int cameraIconStatus) throws RemoteException {
            Log.i(TAG, "onCameraIconStatusChange: new value = " + String.valueOf(cameraIconStatus) + "\n");
            tryAppendLog("onCameraIconStatusChange", "new value = " + String.valueOf(cameraIconStatus));
            mTextViewLogger.setText("onCameraIconStatusChange new value = " + String.valueOf(cameraIconStatus));
        }
    };

    public void initCameraIconManager() {
        Log.d(TAG, "initCameraIconManager: entry\n");
        if (mCameraIconManager != null) {
            Log.i(TAG, "initCameraIconManager: ICameraIconManager is already obtained");
            tryAppendLog("initCameraIconManager", "ICameraIconManager is already obtained");
            return;
        } else if (!checkBinder("initCameraIconManager")) {
            return;
        }

        try {
            mCameraIconManager = mNRVCDaemonBinder.getCameraIconManager();
            if (mCameraIconManager != null) {
                Log.i(TAG, "initCameraIconManager: NRVCServices.getCameraIconManager() returned valid object");
                tryAppendLog("initCameraIconManager", "NRVCServices.getCameraIconManager() returned valid object");

            } else {
                Log.w(TAG, "initCameraIconManager: NRVCServices.getCameraIconManager() returned null");
                tryAppendLog("initCameraIconManager", "NRVCServices.getCameraIconManager() returned null");
            }
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("initCameraIconManager", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("initCameraIconManager", "Exception caught: " + e.getMessage());
        }
    }

    public void addCameraIconListener() {
        Log.d(TAG, "addCameraIconListener: entry\n");
        if (mCameraIconManager == null) {
            Log.i(TAG, "addCameraIconListener: ICameraIconManager is null");
            tryAppendLog("addCameraIconListener", "ICameraIconManager is null");
            return;
        } else if (mNRVCDaemonBinder == null) {
            Log.i(TAG, "addCameraIconListener: NRVCDaemon not bind");
            tryAppendLog("addCameraIconListener", "NRVCDaemon not bind");
            return;
        }

        try {
            mCameraIconManager.addCameraIconStatusListener(mCameraIconStatusListener);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("addCameraIconListener", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("addCameraIconListener", "Exception caught: " + e.getMessage());
        }

    }

    public void removeCameraIconListener() {
        Log.d(TAG, "removeCameraIconListener: entry\n");
        if (mCameraIconManager == null) {
            Log.i(TAG, "removeCameraIconListener: ICameraIconManager is null");
            tryAppendLog("removeCameraIconListener", "ICameraIconManager is null");
            return;
        } else if (mNRVCDaemonBinder == null) {
            Log.i(TAG, "removeCameraIconListener: NRVCDaemon not bind");
            tryAppendLog("removeCameraIconListener", "NRVCDaemon not bind");
            return;
        }

        try {
            mCameraIconManager.removeCameraIconStatusListener(mCameraIconStatusListener);
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("removeCameraIconListener", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("removeCameraIconListener", "Exception caught: " + e.getMessage());
        }

    }
}
