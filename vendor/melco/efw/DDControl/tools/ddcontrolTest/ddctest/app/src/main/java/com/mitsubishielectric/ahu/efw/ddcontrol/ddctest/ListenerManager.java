package com.mitsubishielectric.ahu.efw.ddcontrol.ddctest;

import android.app.Activity;
import android.os.RemoteException;
import android.util.Log;
import android.widget.TextView;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class ListenerManager implements JudgmentUpdatedInterface, JudgmentProviderInterface {
    private static final String TAG = "ddctest.ListenerManager";
    private final DdControlServiceManager mDdControlServiceManager;
    private final JudgmentListenerImplementation mJudgmentListenerImplementation;
    private int listenerId;
    private final Activity mActivity;
    private final List<JudgmentListenerImplementation> mListenerList = new ArrayList<>();
    private final ConcurrentHashMap<EJudgmentType, ERestrictionState> mRestrictions =
            new ConcurrentHashMap<>();

    public ListenerManager(DdControlServiceManager ddControlServiceManager, Activity activity) {
        mDdControlServiceManager = ddControlServiceManager;
        listenerId = 0;
        mJudgmentListenerImplementation = new JudgmentListenerImplementation(this, listenerId++);
        try {
            mDdControlServiceManager.subscribe(
                    EJudgmentType.Type1, mJudgmentListenerImplementation);
            mDdControlServiceManager.subscribe(
                    EJudgmentType.Type2, mJudgmentListenerImplementation);
            mDdControlServiceManager.subscribe(
                    EJudgmentType.Type3, mJudgmentListenerImplementation);
            mDdControlServiceManager.subscribe(
                    EJudgmentType.Type4, mJudgmentListenerImplementation);
            mDdControlServiceManager.subscribe(
                    EJudgmentType.Type5, mJudgmentListenerImplementation);
            mDdControlServiceManager.subscribe(
                    EJudgmentType.Type6, mJudgmentListenerImplementation);
            mDdControlServiceManager.subscribe(
                    EJudgmentType.Type7, mJudgmentListenerImplementation);
        } catch (RemoteException e) {
            Log.e(TAG, "Failed to subscribe to ddcontrol");
        }
        mActivity = activity;
    }

    public void addListener(EJudgmentType judgmentType) {
        JudgmentListenerImplementation listener =
                new JudgmentListenerImplementation(null, listenerId);
        mListenerList.add(listener);
        try {
            mDdControlServiceManager.subscribe(judgmentType, listener);
        } catch (RemoteException e) {
            Log.e(TAG, "Failed to subscribe to ddcontrol");
        }
    }

    public void removeListener() {}

    @Override
    public void onUpdate(EJudgmentType judgmentType, ERestrictionState restrictionState) {
        mRestrictions.put(judgmentType, restrictionState);
        switch (judgmentType) {
            case Type1:
                setJudgmentTypeValue(
                        (TextView) mActivity.findViewById(R.id.jType1Val), restrictionState);
                break;
            case Type2:
                setJudgmentTypeValue(
                        (TextView) mActivity.findViewById(R.id.jType2Val), restrictionState);
                break;
            case Type3:
                setJudgmentTypeValue(
                        (TextView) mActivity.findViewById(R.id.jType3Val), restrictionState);
                break;
            case Type4:
                setJudgmentTypeValue(
                        (TextView) mActivity.findViewById(R.id.jType4Val), restrictionState);
                break;
            case Type5:
                setJudgmentTypeValue(
                        (TextView) mActivity.findViewById(R.id.jType5Val), restrictionState);
                break;
            case Type6:
                setJudgmentTypeValue(
                        (TextView) mActivity.findViewById(R.id.jType6Val), restrictionState);
            case Type7:
                setJudgmentTypeValue(
                        (TextView) mActivity.findViewById(R.id.jType7Val), restrictionState);
                break;
            default:
                Log.e("DDTESTAPPLICATION", "GOT NOTIFICATION FOR THE WRONG TYPE");
        }
    }

    private void setJudgmentTypeValue(TextView judgmentText, ERestrictionState state) {
        if (state == ERestrictionState.RESTRICTED) {
            judgmentText.setText("RESTRICTED");
        } else {
            judgmentText.setText("NOT RESTRICTED");
        }
    }

    public ERestrictionState getState(EJudgmentType judgmentType) {
        if (mRestrictions.containsKey(judgmentType)) {
            return mRestrictions.get(judgmentType);
        } else {
            Log.e(TAG, "Invalid judgment type provided!");
            return null;
        }
    }
}
