package com.mitsubishielectric.ahu.app.ismtest;

import android.app.Activity;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EDisplayTempPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EMotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESecondAppPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EShutDownTimerRequest;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemPowerOffState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EUsbMapUpdate;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EVcpuUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EmergencyAudioStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IACallStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAbnormalDisplayTempPopupStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAudioModeChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IECallErrorStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IECallStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IEmergencyAudioStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IFotaUpdateStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IFullHmiDisplayStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IHmiLastModeReadyListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IIsmServiceAvailabilityListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IMotaUpdateStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IOtaLockStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IPhoneCallStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IPhoneDisplayStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRadioOffDelayListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRearCameraDisplayStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISecondAppPopupStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IShutDownTimerRequestListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemPowerOffStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionFotaUpdateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionSecondAppPopupRequestListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionTbmFotaUpdateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionUsbMapUpdateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemUiWindowsListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ITbmFotaPopupDisplayStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ITbmFotaUpdateStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IUsbMapUpdateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IVcpuUpdateStateListener;

public class SubscriptionHandler implements View.OnClickListener {
    private static final String TAG = "ISM. IsmTester";
    private Button subscribe;
    private Button unsubscribe;
    private IInfotainmentStateManagerService mIsmService;

    private IACallStatusListener mACallStatusListener =
            new IACallStatusListener.Stub() {
                @Override
                public void onACallStatusChanged(EACallStatus status) throws RemoteException {
                    Log.i(TAG, "A-Call status changed to: " + status);
                }
            };

    private IAudioModeChangeListener mAudioModeChangeListener =
            new IAudioModeChangeListener.Stub() {
                @Override
                public void onAudioModeChange(EAudioMode mode) throws RemoteException {
                    Log.i(TAG, "Audio mode changed to: " + mode);
                }
            };

    private IAvailabilityChangeListener mAvailabilityChangeListener =
            new IAvailabilityChangeListener.Stub() {
                @Override
                public void onAvailabilityChange(EAvailabilityType type, boolean status)
                        throws RemoteException {
                    Log.i(TAG, "Availability for type " + type + " changed to " + status);
                }
            };

    private IECallErrorStatusListener mECallErrorStatusListener =
            new IECallErrorStatusListener.Stub() {
                @Override
                public void onECallErrorStatusChanged(EECallErrorStatus status)
                        throws RemoteException {
                    Log.i(TAG, "E-Call error status changed to: " + status);
                }
            };

    private IECallStatusListener mECallStatusListener =
            new IECallStatusListener.Stub() {
                @Override
                public void onECallStatusChanged(EECallStatus status) throws RemoteException {
                    Log.i(TAG, "E-Call status changed to: " + status);
                }
            };

    private IFotaUpdateStateListener mFotaUpdateStateListener =
            new IFotaUpdateStateListener.Stub() {
                @Override
                public void onFotaUpdateStateChanged(EFotaUpdateState state)
                        throws RemoteException {
                    Log.i(TAG, "FOTA Update state changed to: " + state);
                }
            };

    private ITbmFotaPopupDisplayStatusListener mTbmFotaPopupStateListener =
            new ITbmFotaPopupDisplayStatusListener.Stub() {
                @Override
                public void onTbmFotaPopupStatusChanged(ETbmFotaPopupStatus status)
                        throws RemoteException {
                    Log.i(TAG, "TBM FOTA Popup status changed to: " + status);
                }
            };

    private IOtaLockStateListener mOtaLockStateListener =
            new IOtaLockStateListener.Stub() {
                @Override
                public void onOtaLockStateChanged(EOtaLockState state) throws RemoteException {
                    Log.i(TAG, "OTA Lock state changed to: " + state);
                }
            };

    private IPhoneCallStateListener mPhoneCallStateListener =
            new IPhoneCallStateListener.Stub() {
                @Override
                public void onPhoneCallStateChanged(EPhoneCallState state) throws RemoteException {
                    Log.i(TAG, "Phone Call state changed to: " + state);
                }
            };

    private IPhoneDisplayStateListener mPhoneDisplayStateListener =
            new IPhoneDisplayStateListener.Stub() {
                @Override
                public void onPhoneDisplayStateChanged(EPhoneDisplayState state)
                        throws RemoteException {
                    Log.i(TAG, "Phone Display state changed to: " + state);
                }
            };

    private IRearCameraDisplayStateListener mRearCameraDisplayStateListener =
            new IRearCameraDisplayStateListener.Stub() {
                @Override
                public void onRearCameraDisplayStateChanged(ERearCameraDisplayState state)
                        throws RemoteException {
                    Log.i(TAG, "Rear Camera Display state changed to: " + state);
                }
            };

    private ISStateChangeListener mInfotainmentStateChangeListener =
            new ISStateChangeListener.Stub() {
                @Override
                public void onISStateChange(EISState state) throws RemoteException {
                    Log.i(TAG, "Infotainment state changed to: " + state);
                }
            };

    private ISystemPowerOffStateListener mSystemPowerOffStateListener =
            new ISystemPowerOffStateListener.Stub() {
                @Override
                public void onSystemPowerOffStateChange(ESystemPowerOffState state)
                        throws RemoteException {
                    Log.i(TAG, "System power off state changed to: " + state);
                }
            };

    private ISystemStateListener mSystemStateListener =
            new ISystemStateListener.Stub() {
                @Override
                public void onSystemStateChange(ESystemState state) throws RemoteException {
                    Log.i(TAG, "System state changed to: " + state);
                }
            };

    private ISystemUiWindowsListener mSystemUiWindowsListener =
            new ISystemUiWindowsListener.Stub() {
                @Override
                public void showHmi(long status) throws RemoteException {
                    Log.i(TAG, "System UI Window status changed to: " + status);
                }
            };

    private IAbnormalDisplayTempPopupStatusListener mPopupStatusListener =
            new IAbnormalDisplayTempPopupStatusListener.Stub() {
                @Override
                public void abnormalDisplayTemperaturePopupStatusChanged(
                        EDisplayTempPopupStatus status) throws RemoteException {
                    Log.i(TAG, "Abnormal Display Temperature Popup status changed to: " + status);
                }
            };

    private IVcpuUpdateStateListener mVcpuUpdateStateListener =
            new IVcpuUpdateStateListener.Stub() {
                @Override
                public void onVcpuUpdateStateChanged(EVcpuUpdateState state)
                        throws RemoteException {
                    Log.i(TAG, "V-CPU Update state changed to: " + state);
                }
            };

    private ISecondAppPopupStatusListener mSecondAppPopupStatusListener =
            new ISecondAppPopupStatusListener.Stub() {
                @Override
                public void onSecondAppPopupStatusChanged(ESecondAppPopupStatus status)
                        throws RemoteException {
                    Log.i(TAG, "Second app popup status changed to: " + status);
                }
            };

    private IShutDownTimerRequestListener mShutDownTimerRequestListener =
            new IShutDownTimerRequestListener.Stub() {
                @Override
                public void onShutDownTimerRequestChanged(EShutDownTimerRequest status)
                        throws RemoteException {
                    Log.i(TAG, "Shutdown timer request status changed to: " + status);
                }
            };

    private IUsbMapUpdateListener mUsbMapUpdateListener =
            new IUsbMapUpdateListener.Stub() {
                @Override
                public void onUsbMapChanged(EUsbMapUpdate eUsbMapUpdate) throws RemoteException {
                    Log.i(TAG, "Usb map state changed to: " + eUsbMapUpdate);
                }
            };

    private ITbmFotaUpdateStatusListener mTbmUpdateStateListener =
            new ITbmFotaUpdateStatusListener.Stub() {
                @Override
                public void onTbmFotaUpdateStatusChanged(ETbmFotaUpdateStatus status)
                        throws RemoteException {
                    Log.i(TAG, "TBM FOTA update status changed to: " + status);
                }
            };

    private IMotaUpdateStatusListener mMotaUpdateStatusListener =
            new IMotaUpdateStatusListener.Stub() {
                @Override
                public void onMotaStatusChanged(EMotaUpdateStatus eMotaUpdateStatus)
                        throws RemoteException {
                    Log.i(TAG, "MOTA Update state changed to: " + eMotaUpdateStatus);
                }
            };

    private IFullHmiDisplayStatusListener mFullHmiDisplayListener =
            new IFullHmiDisplayStatusListener.Stub() {
                @Override
                public void fullHmiDisplayed(boolean b) throws RemoteException {
                    Log.i(TAG, "Full HMI displayed state changed to: " + b);
                }
            };

    private IHmiLastModeReadyListener mIHmiLastModeReadyListener =
            new IHmiLastModeReadyListener.Stub() {
                @Override
                public void notifyLastModeReady() throws RemoteException {
                    Log.i(TAG, "Received notifications about last mode is ready");
                }
            };

    private IRadioOffDelayListener mRadioOffDelayListener =
            new IRadioOffDelayListener.Stub() {
                @Override
                public void onDelayValueChange(int i) throws RemoteException {
                    Log.i(TAG, "Radio Off Delay value is: " + i);
                }
            };

    private ISystemStateTransitionFotaUpdateListener mISystemStateTransitionFotaUpdateListener =
            new ISystemStateTransitionFotaUpdateListener.Stub() {
                @Override
                public void notifyPowerButtonPressedFotaUpdate() throws RemoteException {
                    Log.i(TAG, "Power Button was pressed during FOTA update");
                }
            };

    private ISystemStateTransitionTbmFotaUpdateListener
            mISystemStateTransitionTbmFotaUpdateListener =
                    new ISystemStateTransitionTbmFotaUpdateListener.Stub() {
                        @Override
                        public void notifyPowerButtonPressedTbmFotaUpdate() throws RemoteException {
                            Log.i(TAG, "Power Button was pressed during TBM FOTA update");
                        }
                    };

    private ISystemStateTransitionUsbMapUpdateListener mISystemStateTransitionUsbMapUpdateListener =
            new ISystemStateTransitionUsbMapUpdateListener.Stub() {
                @Override
                public void notifyPowerButtonPressedUsbMapUpdate() throws RemoteException {
                    Log.i(TAG, "Power Button was pressed during USB MAP update");
                }
            };

    private IEmergencyAudioStatusListener mIEmergencyAudioStatusListener =
            new IEmergencyAudioStatusListener.Stub() {
                @Override
                public void onEmergencyAudioStatusChanged(EmergencyAudioStatus status)
                        throws RemoteException {
                    Log.i(TAG, "Emergency Audio Status changed to: " + status);
                }
            };

    private ISystemStateTransitionSecondAppPopupRequestListener
            mSystemStateTransitionSecondAppPopupRequestListener =
                    new ISystemStateTransitionSecondAppPopupRequestListener.Stub() {
                        @Override
                        public void notifyPowerButtonPressedOrDoorOpenedInTimed()
                                throws RemoteException {
                            Log.i(
                                    TAG,
                                    "Power button was pressed or door was opened "
                                            + "during 2nd App Popup Request");
                        }
                    };

    private IIsmServiceAvailabilityListener mIsmServiceAvailabilityListener =
            new IIsmServiceAvailabilityListener.Stub() {
                @Override
                public void onIsmServiceAvailabilityChanged(boolean b) throws RemoteException {
                    Log.i(TAG, "ISM Service Availability status changed: " + b);
                }
            };

    SubscriptionHandler(Activity activity, IInfotainmentStateManagerService tbm) {
        subscribe = activity.findViewById(R.id.button_subcr);
        unsubscribe = activity.findViewById(R.id.button_unsubscr);
        mIsmService = tbm;

        subscribe.setOnClickListener(this);
        unsubscribe.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.button_subcr) {
            subscribeAll();
        } else if (view.getId() == R.id.button_unsubscr) {
            unsubscribeAll();
        }
    }

    public void subscribeAll() {
        try {
            mIsmService.subscribeACallStatus(mACallStatusListener);
            mIsmService.subscribeAvailability(mAvailabilityChangeListener);
            mIsmService.subscribeAudioMode(mAudioModeChangeListener);
            mIsmService.subscribeECallErrorStatus(mECallErrorStatusListener);
            mIsmService.subscribeECallStatus(mECallStatusListener);
            mIsmService.subscribeFotaUpdateState(mFotaUpdateStateListener);
            mIsmService.subscribeOtaLockState(mOtaLockStateListener);
            mIsmService.subscribePhoneCallState(mPhoneCallStateListener);
            mIsmService.subscribePhoneDisplayState(mPhoneDisplayStateListener);
            mIsmService.subscribeRearCameraDisplayState(mRearCameraDisplayStateListener);
            mIsmService.subscribeSMState(mInfotainmentStateChangeListener);
            mIsmService.subscribeSystemPowerOffState(mSystemPowerOffStateListener);
            mIsmService.subscribeSystemState(mSystemStateListener);
            mIsmService.subscribeSystemUiWindowsManager(mSystemUiWindowsListener);
            mIsmService.subscribeAbnormalDisplayTempPopupStatus(mPopupStatusListener);
            mIsmService.subscribeVcpuUpdateState(mVcpuUpdateStateListener);
            mIsmService.subscribeSecondAppPopupStatus(mSecondAppPopupStatusListener);
            mIsmService.subscribeShutDownTimerRequestStatus(mShutDownTimerRequestListener);
            mIsmService.subscribeUsbMapStatus(mUsbMapUpdateListener);
            mIsmService.subscribeTbmFotaUpdateStatus(mTbmUpdateStateListener);
            mIsmService.subscribeTbmFotaPopupDisplayStatus(mTbmFotaPopupStateListener);
            mIsmService.subscribeMotaStatus(mMotaUpdateStatusListener);
            mIsmService.subscribeFullHmiDisplayStatus(mFullHmiDisplayListener);
            mIsmService.subscribeHmiLastModeReady(mIHmiLastModeReadyListener);
            mIsmService.subscribeRadioOffDelay(mRadioOffDelayListener);
            mIsmService.subscribeSystemStateTransitionFotaUpdate(
                    mISystemStateTransitionFotaUpdateListener);
            mIsmService.subscribeSystemStateTransitionTbmFotaUpdate(
                    mISystemStateTransitionTbmFotaUpdateListener);
            mIsmService.subscribeSystemStateTransitionUsbMapUpdate(
                    mISystemStateTransitionUsbMapUpdateListener);
            mIsmService.subscribeEmergencyAudioStatus(mIEmergencyAudioStatusListener);
            mIsmService.subscribeSystemStateTransitionSecondAppPopupRequest(
                    mSystemStateTransitionSecondAppPopupRequestListener);
            mIsmService.subscribeIsmServiceAvailability(mIsmServiceAvailabilityListener);

        } catch (RemoteException e) {
            Log.w(TAG, "Remote exception: " + e.toString());
        }
    }

    public void unsubscribeAll() {
        try {
            mIsmService.unsubscribeACallStatus(mACallStatusListener);
            mIsmService.unsubscribeAvailability(mAvailabilityChangeListener);
            mIsmService.unsubscribeAudioMode(mAudioModeChangeListener);
            mIsmService.unsubscribeECallErrorStatus(mECallErrorStatusListener);
            mIsmService.unsubscribeECallStatus(mECallStatusListener);
            mIsmService.unsubscribeFotaUpdateState(mFotaUpdateStateListener);
            mIsmService.unsubscribeOtaLockState(mOtaLockStateListener);
            mIsmService.unsubscribePhoneCallState(mPhoneCallStateListener);
            mIsmService.unsubscribePhoneDisplayState(mPhoneDisplayStateListener);
            mIsmService.unsubscribeRearCameraDisplayState(mRearCameraDisplayStateListener);
            mIsmService.unsubscribeSMState(mInfotainmentStateChangeListener);
            mIsmService.unsubscribeSystemPowerOffState(mSystemPowerOffStateListener);
            mIsmService.unsubscribeSystemState(mSystemStateListener);
            mIsmService.unsubscribeSystemUiWindowsManager(mSystemUiWindowsListener);
            mIsmService.unsubscribeAbnormalDisplayTempPopupStatus(mPopupStatusListener);
            mIsmService.unsubscribeVcpuUpdateState(mVcpuUpdateStateListener);
            mIsmService.unsubscribeSecondAppPopupStatus(mSecondAppPopupStatusListener);
            mIsmService.unsubscribeShutDownTimerRequestStatus(mShutDownTimerRequestListener);
            mIsmService.unsubscribeUsbMapStatus(mUsbMapUpdateListener);
            mIsmService.unsubscribeTbmFotaUpdateStatus(mTbmUpdateStateListener);
            mIsmService.unsubscribeTbmFotaPopupDisplayStatus(mTbmFotaPopupStateListener);
            mIsmService.unsubscribeMotaStatus(mMotaUpdateStatusListener);
            mIsmService.unsubscribeFullHmiDisplayStatus(mFullHmiDisplayListener);
            mIsmService.unsubscribeHmiLastModeReady(mIHmiLastModeReadyListener);
            mIsmService.unsubscribeRadioOffDelay(mRadioOffDelayListener);
            mIsmService.unsubscribeSystemStateTransitionFotaUpdate(
                    mISystemStateTransitionFotaUpdateListener);
            mIsmService.unsubscribeSystemStateTransitionTbmFotaUpdate(
                    mISystemStateTransitionTbmFotaUpdateListener);
            mIsmService.unsubscribeSystemStateTransitionUsbMapUpdate(
                    mISystemStateTransitionUsbMapUpdateListener);
            mIsmService.unsubscribeEmergencyAudioStatus(mIEmergencyAudioStatusListener);
            mIsmService.unsubscribeSystemStateTransitionSecondAppPopupRequest(
                    mSystemStateTransitionSecondAppPopupRequestListener);
            mIsmService.unsubscribeIsmServiceAvailability(mIsmServiceAvailabilityListener);
        } catch (RemoteException e) {
            Log.w(TAG, "Remote exception: " + e.toString());
        }
    }
}
