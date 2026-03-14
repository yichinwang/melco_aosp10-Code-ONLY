/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED */

package com.mitsubishielectric.ahu.normalrvc;

import android.app.Activity;
import android.os.RemoteException;
import android.util.Log;


public class TouchTester extends TesterBase {

    private ITouchEventManager mTouchEventManager = null;

    public TouchTester(Activity activity, INormalRVCService remoteService, String baseTag) {
        super(activity, remoteService, baseTag, "TouchEventManager");
    }

    public boolean isInit() {
        return mTouchEventManager != null;
    }

    public void initTouchEventManager() {
        Log.d(TAG, "initTouchEventManager: entry\n");
        if (mTouchEventManager != null) {
            Log.i(TAG, "initTouchEventManager: ITouchEventManager already got");
            tryAppendLog("initTouchEventManager", "ITouchEventManager is already obtained");
            return;
        }else if (!checkBinder("initTouchEventManager")) {
            return;
        }

        try {
            mTouchEventManager = mNRVCDaemonBinder.getTouchEventManager();
            if (mTouchEventManager != null) {
                Log.i(TAG, "initTouchEventManager: NRVCServices.getTouchEventManager() returned valid object");
                tryAppendLog("initTouchEventManager", "NRVCServices.getTouchEventManager() returned valid object");
                Log.i(TAG, "initTouchEventManager: For checking touch event on nrvc side pls look at logdog ");
                tryAppendLog("initTouchEventManager", "For checking touch event on nrvc side pls look at logdog ");

            } else {
                Log.w(TAG, "initTouchEventManager: NRVCServices.getTouchEventManager() returned null");
                tryAppendLog("initTouchEventManager", "NRVCServices.getTouchEventManager() returned null");
            }
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("initTouchEventManager", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("initTouchEventManager", "Exception caught: " + e.getMessage());
        }
    }

    public void sendTouchEvent (boolean isPressed, int x, int y) {
        Log.d(TAG, "sendTouchEvent: entry\n");
        if (mTouchEventManager == null) {
            Log.i(TAG, "sendTouchEvent: ITouchEventManager is null");
            tryAppendLog("sendTouchEvent", "ITouchEventManager is null");
            mTextViewLogger.append("ITouchEventManager is null");
            return;
        }

        try {
            Log.i(TAG, "sendTouchEvent(send to nrvc): isPressed = " + isPressed + ", x = " + x + ", y = " + y);
            tryAppendLog("sendTouchEvent", "(send to nrvc): isPressed = " + isPressed + x +", x = " + ", y = " + y);
            mTextViewLogger.append("(send to nrvc): isPressed = " + isPressed + x +", x = " + ", y = " + y);
            Point in = new Point();
            in.set(x, y);
            mTouchEventManager.OnTouchEvent(isPressed, in);
            mTextViewLogger.append("(send to nrvc): isPressed = " + isPressed +", x = ");
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("sendTouchEvent", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("sendTouchEvent", "Exception caught: " + e.getMessage());
        }
    }

    public void converCoords (int x, int y) {
        Log.d(TAG, "sendTouchEvent: entry\n");
        if (mTouchEventManager == null) {
            Log.i(TAG, "converCoords: ITouchEventManager is null");
            tryAppendLog("converCoords", "ITouchEventManager is null");
            mTextViewLogger.append("ITouchEventManager is null");
            return;
        }

        try {
            Log.i(TAG, "converCoords: x = " + x + ", y = " + y);
            tryAppendLog("converCoords", "(send to nrvc): x = " + x + ", y = " + y);
            mTextViewLogger.append(": x " + x  + ", y = " + y);
            Point in = new Point();
            in.set(x, y);
            Point out = mTouchEventManager.convertToCameraCoords(in);
            mTextViewLogger.append("converCoords: x = " + out.getX() +", y = " + out.getY());
        }
        catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("converCoords", "RemoteException caught: " + e.getMessage());
        }
        catch (Exception e) {
            e.printStackTrace();
            tryAppendLog("converCoords", "Exception caught: " + e.getMessage());
        }
    }

}
