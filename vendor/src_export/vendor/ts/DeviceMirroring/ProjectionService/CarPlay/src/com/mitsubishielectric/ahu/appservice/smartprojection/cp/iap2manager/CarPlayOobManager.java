/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayOobManager.java
/// @brief    CarPlayOobManager.
/// @details  CarPlayOobManager.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-13               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.iap2manager;


import android.os.Bundle;
import android.os.Message;
import android.os.Looper;
import android.os.HandlerThread;

import com.android.internal.util.State;
import com.android.internal.util.StateMachine;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapController;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.CarPlayOobLinkKey;

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;


/**
 * OobManager module of CarPlay.
 */

public class CarPlayOobManager {
    private static final String TAG = "CarPlayOobManager";

    public static final int OOB_START = 0x01;
    public static final int OOB_GET_AOSP_INFO = 0x02;
    public static final int OOB_KEY_UPDATED = 0x03;
    public static final int OOB_SAVE_COMPLETE = 0x04;
    public static final int OOB_STOP = 0x05;
    public static final int OOB_SESSION_DESTORYED = 0x06;
    public static final int OOB_CONTINUE = 0x07;

    private static final int START_OK = 1;
    private static final int START_NOK = 2;

    public static final int OOB_LINK_KEY_TYPE = 5;
    public static String mBtName = null;
    private static final int MAX_WAIN_CNT = 5;

    private IapController mIapController = null;

    private OobManagerStateMachine mStateMachine;

    private CarPlayManager mCarPlayManager;

    private static final int WAIT_CLIENT_CONNECTED_TIME = 1000;

    /**
     * Construct of the class.
     */
    public CarPlayOobManager(CarPlayManager manager) {
        mIapController = IapController.getInstance();

        mCarPlayManager = manager;

        HandlerThread oobManagerThread = new HandlerThread("CarPlayOobManager");
        oobManagerThread.start();
        mStateMachine = new OobManagerStateMachine(TAG, oobManagerThread.getLooper());
        mStateMachine.start();
    }

    private class OobManagerStateMachine extends StateMachine {

        public OobManagerStateMachine(String name, Looper looper) {
            super(name, looper);

            addState(mIdleState);
            addState(mWaitAospInfoState);
            addState(mWaitContinueStartOobState);
            addState(mWaitKeyUpdateState);
            addState(mWaitKeySaveState);
            addState(mWaitStopState);

            setInitialState(mIdleState);
        }

        private IdleState          mIdleState = new IdleState();
        private WaitAospInfoState  mWaitAospInfoState = new WaitAospInfoState();
        private WaitContinueStartOobState mWaitContinueStartOobState = new WaitContinueStartOobState();
        private WaitKeyUpdateState mWaitKeyUpdateState = new WaitKeyUpdateState();
        private WaitKeySaveState   mWaitKeySaveState = new WaitKeySaveState();
        private WaitStopState      mWaitStopState = new WaitStopState();

        public int mDeviceHandle = -1;

        class IdleState extends State {
            @Override
            public void enter() {
                LogUtil.info(TAG, "IdleState enter");
                mBtName = null;
                mDeviceHandle = -1;
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case OOB_START: {
                        mDeviceHandle = message.arg1;
                        LogUtil.info(TAG, "mDeviceHandle : " + mDeviceHandle);
                        // transitionTo(mWaitAospInfoState);
                        transitionTo(mWaitContinueStartOobState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }

        class WaitContinueStartOobState extends State {
            @Override
            public void enter() {
                LogUtil.info(TAG, "WaitContinueStartOobState enter");
                mCarPlayManager.notifyStartOobPairing();
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case OOB_CONTINUE: {
                        LogUtil.info(TAG, "message.arg1 : " + message.arg1);
                        if (START_OK == message.arg1) {
                            transitionTo(mWaitAospInfoState);
                        } else {
                            // oobpair cannot update, need send complete 1, means failure.
                            mIapController.iap_oobSetCompletionInfo(mDeviceHandle, 1);
                            transitionTo(mWaitStopState);
                        }
                        retVal = HANDLED;
                        break;
                    }
                    case OOB_SESSION_DESTORYED: {
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }

        class WaitAospInfoState extends State {
            @Override
            public void enter() {
                LogUtil.info(TAG, "WaitAospInfoState enter");
                mCarPlayManager.notifyOobStart(mDeviceHandle);
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;

                switch (message.what) {
                    case OOB_GET_AOSP_INFO: {
                        mIapController.iap_oobSetAccessoryBtDevClass(mDeviceHandle, message.arg1);
                        transitionTo(mWaitKeyUpdateState);
                        retVal = HANDLED;
                        break;
                    }
                    case OOB_SESSION_DESTORYED: {
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }

        class WaitKeyUpdateState extends State {
            @Override
            public void enter() {
                LogUtil.info(TAG, "WaitKeyUpdateState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case OOB_KEY_UPDATED: {
                        // get linkkey for libiap
                        CarPlayOobLinkKey linkKey = mIapController.iap_oobGetLinkKey(mDeviceHandle);

                        // send linkkey to common
                        int count = 0;
                        while ((count < MAX_WAIN_CNT) && (mBtName == null)) {
                            try {
                                Thread.sleep(WAIT_CLIENT_CONNECTED_TIME);
                            } catch (Exception ex) {
                                LogUtil.error(TAG, "WAIT_CLIENT_CONNECTED_TIME ex : " + ex.toString());
                            }
                            count ++;
                        }
                        if (mBtName == null) {
                            LogUtil.info(TAG, "btName from stack is null ");
                            mDeviceHandle = -1;
                            transitionTo(mIdleState);
                        } else {
                            LogUtil.info(TAG, "mBtName : " + mBtName.toString());
                            if (linkKey != null) {
                                LogUtil.info(TAG, linkKey.toString());
                                mCarPlayManager.setBluetoothOobInfo(
                                    mBtName,
                                    linkKey.getLinkKey(),
                                    linkKey.getMacAddress(),
                                    OOB_LINK_KEY_TYPE);
                                transitionTo(mWaitKeySaveState);
                            } else {
                                LogUtil.info(TAG, "get linkkey for libiap is null ");
                                mDeviceHandle = -1;
                                transitionTo(mIdleState);
                            }
                        }
                        retVal = HANDLED;
                        break;
                    }
                    case OOB_SESSION_DESTORYED: {
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }

        class WaitKeySaveState extends State {
            @Override
            public void enter() {
                LogUtil.info(TAG, "WaitKeySaveState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case OOB_SAVE_COMPLETE: {
                        mIapController.iap_oobSetCompletionInfo(mDeviceHandle, message.arg1);
                        transitionTo(mWaitStopState);
                        retVal = HANDLED;
                        break;
                    }
                    case OOB_SESSION_DESTORYED: {
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }

        class WaitStopState extends State {
            @Override
            public void enter() {
                LogUtil.info(TAG, "WaitStopState enter");
            }

            @Override
            public boolean processMessage(Message message) {
                boolean retVal;
                switch (message.what) {
                    case OOB_STOP: {
                        mBtName = null;
                        mDeviceHandle = -1;
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    case OOB_SESSION_DESTORYED: {
                        transitionTo(mIdleState);
                        retVal = HANDLED;
                        break;
                    }
                    default:
                        retVal = NOT_HANDLED;
                        break;
                }
                return retVal;
            }
        }
    }

    public void onSessionEstablished() {
    }

    public void onSessionDestoryed() {
        // CACDF-41991.
        LogUtil.info(TAG, "onSessionDestoryed");
        mStateMachine.sendMessage(OOB_SESSION_DESTORYED);
    }

    /**
     *  This method is used to set bt dev class.
     *
     */
    public void setOobAccessoryBtDevClass(int devClass) {
        LogUtil.info(TAG, "receive OOB_GET_AOSP_INFO from AOSP, devClass : " + devClass);

        mStateMachine.sendMessage(OOB_GET_AOSP_INFO, devClass);
    }

    /**
     *  This method is used to set oob info save result.
     *
     */
    public void setOobPairComplete(int status) {
        LogUtil.info(TAG, "receive OOB_SAVE_COMPLETE from AOSP, status : " + status);

        mStateMachine.sendMessage(OOB_SAVE_COMPLETE, status);
    }

    /**
     *  This method is used to set whether to continue oob pairing.
     *
     */
    public void sendContinueOobPairing(boolean continueOobPairing, int deviceId) {
        LogUtil.info(TAG, "receive whether to continue oob pairing from DM, continueOobPairing : "
            + continueOobPairing + ",deviceId:" + deviceId);
        if (true == continueOobPairing) {
            mStateMachine.sendMessage(OOB_CONTINUE, START_OK);
        } else {
            mStateMachine.sendMessage(OOB_CONTINUE, START_NOK);
        }
    }

    /**
     *  This method is used to get oob pair name from apple.
     *
     */
    public void setOobPairName(String devName) {
        mBtName = devName;
    }

    /**
     *  This method is used to handle oob event from apple.
     *
     */
    public void oobEventHandle(Message msg) {
        if (msg.what == IpodIapConst
            .IpodIapNotifyInfoType.IAP_INFO_TYPE_START_OOB_PAIRING) {
            LogUtil.info(TAG, "receive OOB_START from Apple device");

            Bundle bundle = msg.getData();
            int deviceHandle = bundle.getInt(IpodIapConst.IAPDEVICE);
            LogUtil.info(TAG, "oobEventHandle deviceHandle : " + deviceHandle);
            mStateMachine.sendMessage(OOB_START, deviceHandle);
        } else if (msg.what == IpodIapConst
            .IpodIapNotifyInfoType.IAP_INFO_TYPE_UPDATE_OOB_PAIRING_LINKKEY) {
            LogUtil.info(TAG, "receive OOB_KEY_UPDATED from Apple device");

            mStateMachine.sendMessage(OOB_KEY_UPDATED);
        } else if (msg.what == IpodIapConst
            .IpodIapNotifyInfoType.IAP_INFO_TYPE_STOP_OOB_PAIRING) {
            LogUtil.info(TAG, "receive OOB_STOP from Apple device");

            mStateMachine.sendMessage(OOB_STOP);
        }
    }
}

