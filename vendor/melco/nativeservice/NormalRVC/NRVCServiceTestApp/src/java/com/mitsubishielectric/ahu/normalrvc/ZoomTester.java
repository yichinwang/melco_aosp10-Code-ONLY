/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED */

package com.mitsubishielectric.ahu.normalrvc;

import android.app.Activity;
import android.os.RemoteException;
import android.util.Log;
import android.widget.Button;

public class ZoomTester extends TesterBase {

    private IZoomManager mZoomManager = null;
    private Boolean mHaveListener = false;
    private int mButtonStatus = IZoomManager.GRAY_OUT_ZOOM_BUTTON;
    private Object mMutex;
    private Button mZoomButton;

    void setZoomButton(Button button) {
        mZoomButton = button;
    }

    ZoomTester(Activity activity, INormalRVCService remoteService, String baseTag) {
        super(activity, remoteService, baseTag, "ZoomTester");
    }

    public boolean isInit() {
        return mZoomManager != null;
    }

    private IZoomButtonStatusListener mZoomButtonStatusListener = new IZoomButtonStatusListener.Stub() {
        @Override
        public void onZoomButtonStatusUpdate(int i) throws RemoteException {
            Log.i(TAG, "onZoomButtonStatusUpdate: new value = " + String.valueOf(i) + "\n");
            tryAppendLog("onZoomButtonStatusUpdate", "new value = " + String.valueOf(i));
            synchronized (mMutex) {
                mButtonStatus = i;
                if (mZoomButton != null) {
                    switch (i) {
                        case IZoomManager.GRAY_OUT_ZOOM_BUTTON:
                            mZoomButton.setEnabled(false);
                            break;
                        case IZoomManager.DISPLAY_ZOOM_BUTTON_MINUS:
                            mZoomButton.setEnabled(true);
                            mZoomButton.setText(R.string.zoom_minus);
                            break;
                        case IZoomManager.DISPLAY_ZOOM_BUTTON_PLUS:
                            mZoomButton.setEnabled(true);
                            mZoomButton.setText(R.string.zoom_plus);
                            break;

                    }
                }
            }
        }
    };

    int getButtonStatus() {
        synchronized (mMutex) {
            return mButtonStatus;
        }
    }

    void changeZoomStatus() throws RemoteException {
        if (mButtonStatus == IZoomManager.GRAY_OUT_ZOOM_BUTTON)
            return;
        else if (mButtonStatus == IZoomManager.DISPLAY_ZOOM_BUTTON_MINUS)
            mZoomManager.setZoomButtonPressState(false);
        else if (mButtonStatus == IZoomManager.DISPLAY_ZOOM_BUTTON_PLUS)
            mZoomManager.setZoomButtonPressState(true);

    }

    public Boolean haveListener() {
        return mHaveListener;
    }

    public void addZoomButtonStatusListener() {
        Log.d(TAG, "addZoomButtonStatusListener: entry\n");

        if (!checkBinder("addZoomButtonStatusListener"))
            return;
        if (mHaveListener) {
            return;
        }

        try {
            mZoomManager.addZoomButtonStatusListener(mZoomButtonStatusListener);
            mHaveListener = true;
            Log.d(TAG, "addZoomButtonStatusListener: listener added\n");
            tryAppendLog("addZoomButtonStatusListener", "listener added");
        } catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("addZoomButtonStatusListener", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    public void removeZoomButtonStatusListener() {
        Log.d(TAG, "removeZoomButtonStatusListener: entry\n");

        if (!checkBinder("removeZoomButtonStatusListener"))
            return;

        if (!mHaveListener) {
            return;
        }

        try {
            mZoomManager.removeZoomButtonStatusListener(mZoomButtonStatusListener);
            mHaveListener = false;
            Log.d(TAG, "removeZoomButtonStatusListener: listener added\n");
            tryAppendLog("removeZoomButtonStatusListener", "listener added");
        } catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("removeZoomButtonStatusListener", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    public void initZoomManager() {
        Log.d(TAG, "initZoomManager: entry\n");
        if (mZoomManager != null) {
            Log.i(TAG, "initZoomManager: IZoomManager already got");
            tryAppendLog("initZoomManager", "initZoomManager is already obtained");
            return;
        } else if (!checkBinder("initZoomManager")) {
            return;
        }

        try {
            mZoomManager = mNRVCDaemonBinder.getZoomManager();
            if (mZoomManager != null) {
                Log.i(TAG, "initZoomManager: NRVCServices.getZoomManager() returned valid object");
                tryAppendLog("initZoomManager", "NRVCServices.getZoomManager() returned valid object");
            } else {
                Log.w(TAG, "initZoomManager: NRVCServices.getZoomManager() returned null");
                tryAppendLog("initZoomManager", "NRVCServices.getZoomManager() returned null");
            }
        } catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("initZoomManager", "RemoteException caught: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("initZoomManager", "Exception caught: " + e.getMessage());
        }
    }

}
