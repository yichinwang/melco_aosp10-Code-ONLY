/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.hmi.ddpopup;

import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.JudgementTypeUtil;

import java.util.HashMap;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
 */

public class DriverDistractionModel implements IDriverDistractionModel, IDdStatusObserver {

    private static final String TAG = DriverDistractionModel.class.getSimpleName();
    private static IDriverDistractionModel sDriverDistractionModel;
    private IDriverDistractionStatusChange mDdStateChangeListener;
    private int mDdState = Constants.INVALID_TYPE;

    private EJudgmentType mJudgmentType;
    private DdControlServiceManager mDdControlServiceManager;
    private IJudgmentListener mCarInMotionStateChangeListener;

    private PlatformServicesManager.ServiceStateChangedCallback mServiceStateChangedCallback;
    private RemoteOnStateChangeListener.OnStateChangeListener mOnStateChangeListener;
    private Context mContext;


    private DriverDistractionModel(Context context) {
        GLog.d(TAG, " create : DriverDistractionModel");
        mContext = context;
        mJudgmentType = JudgementTypeUtil.chooseJudgmentType();
        initCarInMotionStateListener();
        subscribeCarInMotionStateListener();
    }

    public static synchronized IDriverDistractionModel getInstance(Context context) {
        if (sDriverDistractionModel == null) {
            sDriverDistractionModel = new DriverDistractionModel(context);
        }
        return sDriverDistractionModel;
    }

    @Override
    public void setStateChangedListener(IDriverDistractionStatusChange ddStateChangeListener) {
        mDdStateChangeListener = ddStateChangeListener;
    }

    @Override
    public void notifyStatus(int type, HashMap map) {
        //TODO implement status notification
    }

    @Override
    public int getDdState() {
        GLog.d(TAG, "mDdStatus " + mDdState);
        return mDdState;
    }

    @Override
    public void onDdStateChanged(int judgementType, int state) {
        GLog.d(TAG, " onDdStateChanged :" + judgementType + " state : " + state);
        mDdState = state;
        mDdStateChangeListener.onDdStateChanged(judgementType, mDdState);
    }

    @Override
    public void playRejectionTone() {
        //TODO move rejection tone play from caller to ddpopup instance
    }

    private void initCarInMotionStateListener() {
        mOnStateChangeListener = new RemoteOnStateChangeListener.OnStateChangeListener() {
            @Override
            public void onStateChange(ERestrictionState eRestrictionState) {
                GLog.d(TAG, "DDC onStatusChanged()");
                boolean isCarInMotion = eRestrictionState == ERestrictionState.RESTRICTED;
                if (!isCarInMotion) {
                    mDdStateChangeListener.onDdStateChanged(0, 0);
                }
            }
        };
        mCarInMotionStateChangeListener = new RemoteOnStateChangeListener(mOnStateChangeListener);
    }


    private void subscribeCarInMotionStateListener() {
        PlatformServicesManager platformServicesManager = getPlatformServiceManager();
        initDriveDistractionControlService();
        platformServicesManager.subscribeDriverDistractionControlService(mServiceStateChangedCallback);
    }

    private PlatformServicesManager getPlatformServiceManager() {
        return new PlatformServicesManager(mContext);
    }

    private void initDriveDistractionControlService() {
        if (mServiceStateChangedCallback != null) {
            return;
        }
        mServiceStateChangedCallback = new PlatformServicesManager.ServiceStateChangedCallback() {
            @Override
            public void onServiceStateChanged(IBinder binder) {
                GLog.d(TAG, "Attempt to subscribe to DdControlServiceManager");
                if (binder != null) {
                    DdControlServiceManager.setBinder(binder);
                    try {
                        mDdControlServiceManager = DdControlServiceManager.getInstance();
                        mDdControlServiceManager.subscribe(mJudgmentType, mCarInMotionStateChangeListener);
                        GLog.d(TAG, "Attempt to subscribe to DdControlServiceManager: success");
                    } catch (RemoteException e) {
                        GLog.d(TAG, "Failed to subscribe to DdControlServiceManager");
                    }
                }
            }
        };
    }


    //TODO unsubscribe service
    private void unsubscribeCarInMotionStateListener() {
        if (mDdControlServiceManager == null || mCarInMotionStateChangeListener == null) {
            return;
        }

        try {
            mDdControlServiceManager.unsubscribe(mJudgmentType, mCarInMotionStateChangeListener);
            GLog.d(TAG, "Unsubscribe from DdControlServiceManager: success");
        } catch (RemoteException e) {
            GLog.d(TAG, "Failed to unsubscribe from DdControlServiceManager");
        }
        PlatformServicesManager platformServicesManager = getPlatformServiceManager();
        platformServicesManager.unsubscribe(mServiceStateChangedCallback);
    }
}