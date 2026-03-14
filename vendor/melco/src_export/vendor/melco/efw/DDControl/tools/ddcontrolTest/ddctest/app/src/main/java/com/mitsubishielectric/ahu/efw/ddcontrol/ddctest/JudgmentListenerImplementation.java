package com.mitsubishielectric.ahu.efw.ddcontrol.ddctest;

import android.os.RemoteException;
import android.util.Log;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;

public class JudgmentListenerImplementation extends IJudgmentListener.Stub {
    private final String TAG;
    private final JudgmentUpdatedInterface mListener;

    public JudgmentListenerImplementation(JudgmentUpdatedInterface listener, int id) {
        mListener = listener;
        TAG = "ddctest.JudgmentListener:" + id;
    }

    @Override
    public synchronized void onStateChanged(
            EJudgmentType eJudgmentType, ERestrictionState eRestrictionState)
            throws RemoteException {
        Log.d(
                TAG,
                "Got judgment "
                        + judgmentTypeToString(eJudgmentType)
                        + " update: "
                        + restrictionTypeToString(eRestrictionState));

        if (mListener != null) {
            // update listener
            mListener.onUpdate(eJudgmentType, eRestrictionState);
        }
    }

    private String restrictionTypeToString(ERestrictionState restrictionState) {
        switch (restrictionState) {
            case RESTRICTED:
                return "RESTRICTED";
            case NOT_RESTRICTED:
                return "NOT_RESTRICTED";
            default:
                return "UNKNOWN VALUE";
        }
    }

    private String judgmentTypeToString(EJudgmentType eJudgmentType) {
        switch (eJudgmentType) {
            case Type1:
                return "Type1";
            case Type2:
                return "Type2";
            case Type3:
                return "Type3";
            case Type4:
                return "Type4";
            case Type5:
                return "Type5";
            case Type6:
                return "Type6";
            case Type7:
                return "Type7";
            default:
                return "UNKNOWN TYPE";
        }
    }
}
