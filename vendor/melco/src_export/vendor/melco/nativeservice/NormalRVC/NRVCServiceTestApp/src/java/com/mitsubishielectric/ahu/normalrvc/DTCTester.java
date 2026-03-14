package com.mitsubishielectric.ahu.normalrvc;

import android.app.Activity;
import android.os.RemoteException;
import android.util.Log;

public class DTCTester extends TesterBase {

    public DTCTester(Activity activity, INormalRVCService remoteService, String baseTag) {
        super(activity, remoteService, baseTag, "DTCTester");
    }

    private IDTCListener mDTCListener = new IDTCListener.Stub() {
        @Override
        public void onVideoInputStatusChanged(boolean i) throws RemoteException {
            Log.d(TAG, "onVideoInputMissing: new value = " + String.valueOf(i) + "\n");
            tryAppendLog("onVideoInputMissing", "new value = " + String.valueOf(i));
        }
    };

    public void addDTCListener() {
        Log.d(TAG, "addDTCListener: entry\n");

        if (!checkBinder("addDTCListener"))
            return;

        try {
            mNRVCDaemonBinder.addDTCListener(mDTCListener);
            Log.d(TAG, "addDTCListener: listener added\n");
            tryAppendLog("addDTCListener", "listener added");
        } catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("addDTCListener", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    public void removeDTCListener() {
        Log.d(TAG, "removeDTCListener: entry\n");

        if (!checkBinder("removeDTCListener"))
            return;

        try {
            mNRVCDaemonBinder.removeDTCListener(mDTCListener);
            Log.d(TAG, "removeDTCListener: listener removed\n");
            tryAppendLog("removeDTCListener", "listener removed");
        } catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("removeDTCListener", "RemoteException caught: " +
                    e.getMessage());
        }
    }

    public void getVideoSignalStatus() {
        Log.d(TAG, "getVideoSignalStatus: entry\n");

        if (!checkBinder("getVideoSignalStatus"))
            return;

        try {
            int signalStatus = mNRVCDaemonBinder.getVideoInputStatus();
            String signalStatusString = "()";
            if(signalStatus == 0)
                signalStatusString = "(undefined)";
            else if(signalStatus == 1)
                signalStatusString = "(available)";
            else if(signalStatus == 2)
                signalStatusString = "(unavailable)";
            Log.d(TAG, "getVideoSignalStatus: " + String.valueOf(signalStatus) + " " +
                            signalStatusString + "\n");
            tryAppendLog("getVideoSignalStatus", String.valueOf(signalStatus) + " " +
                    signalStatusString);
        } catch (RemoteException e) {
            e.printStackTrace();
            tryAppendLog("getVideoSignalStatus", "RemoteException caught: " +
                    e.getMessage());
        }
    }
}
