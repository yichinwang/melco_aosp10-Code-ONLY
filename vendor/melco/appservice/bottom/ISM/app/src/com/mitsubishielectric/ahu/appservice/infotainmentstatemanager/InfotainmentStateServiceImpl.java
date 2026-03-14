/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.*;

import android.content.Context;
import android.os.Binder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.subscription.IACallStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.audio.subscription.IAudioModeSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.subscription.IAvailabilityStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.blackscreen.IBlackScreenReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallerrorstatus.subscription.IECallErrorStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.subscription.IECallStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.emergencyaudiostatus.subscription.IEmergencyAudioStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fotaupdatestate.subscription.IFotaUpdateStateAccess;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fullhmidisplaystatus.IFullHmiDisplayStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.geolocationpopup.IGeolocationPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmilastmodeready.subscription.IHmiLastModeReadySubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.subscription.ISystemUiWindowsSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hvacpopup.IHvacPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.subscription.IInfotainmentStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ismavailability.subscription.IsmAvailabilitySubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.loggingfeasibility.processor.ILoggingFeasibilityProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.processor.IMotaStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.subscription.IMotaUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.subscription.IOtaLockStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonecall.subsciption.IPhoneCallStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonedisplay.subscription.IPhoneDisplayStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.popupcontrol.subscription.IAbnormalDisplayTempPopupSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IACallStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IAutoSwitchOnSettingReqStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IDeviceMirroringRunningStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IECallErrorStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IECallStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IFotaUpdateStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IHmiEventReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IOtaLockStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IPhoneCallStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IPhoneDisplayStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IRearCameraDisplayStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISecondAppPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IShutDownTimerRequestProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISwitchOffDoorStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISwitchOffTimeoutSettingProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISystemPowerOffPopupProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IUsbMapStatusRequestProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IVcpuUpdateStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.radiooffdelay.subscription.IRadioOffDelaySubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.rearcamera.subsciption.IRearCameraDisplayStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.secondapppopupstatus.subscription.ISecondAppPopupStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdowntimer.subscription.IShutDownTimerRequestStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff.subscription.ISystemPowerOffStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.subscription.ISystemStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionfotaupdate.subscription.ISystemStateTransitionFotaUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionsecondapppopuprequest.subscription.ISystemStateTransitionSecondAppPopupRequestSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitiontbmfotaupdate.subscription.ISystemStateTransitionTbmFotaUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionusbmapupdate.subscription.ISystemStateTransitionUsbMapUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.processor.ITbmFotaPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.subscription.ITbmFotaPopupStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.processor.ITbmFotaUpdateStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.subscription.ITbmFotaUpdateStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.usbmap.subscription.IUsbMapUpdateStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuupdatestate.subscription.IVcpuUpdateStateSubscription;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

public class InfotainmentStateServiceImpl extends IInfotainmentStateManagerService.Stub {

    private ISystemStateSubscription mSystemStateSubscription;
    private IAudioModeSubscription mAudioModeSubscription;
    private IRadioOffDelaySubscription mRadioOffDelaySubscription;
    private IAvailabilityStateSubscription mAvailabilityStateSubscription;
    private IInfotainmentStateSubscription mInfotainmentStateSubscription;
    private IFotaUpdateStateAccess mFotaUpdateSubscription;
    private IVcpuUpdateStateSubscription mVcpuUpdateSubscription;
    private IOtaLockStateSubscription mOtaLockSubscription;
    private IPhoneCallStateSubscription mPhoneCallSubscription;
    private IPhoneDisplayStateSubscription mPhoneDisplaySubscription;
    private IRearCameraDisplayStateSubscription mRearCameraSubscription;
    private ISystemPowerOffStateSubscription mSystemPowerOffStateSubscription;
    private IECallStatusSubscription mECallStatusSubscription;
    private IACallStatusSubscription mACallStatusSubscription;
    private IECallErrorStatusSubscription mECallErrorStatusSubscription;
    private ISystemUiWindowsSubscription mSystemUiWindowsSubscription;
    private IAbnormalDisplayTempPopupSubscription mAbnormalDispTempPopupSubscription;
    private ISecondAppPopupStatusSubscription mSecondAppPopupStatusSubscription;
    private IShutDownTimerRequestStatusSubscription mShutDownTimerRequestStatusSubscription;
    private IUsbMapUpdateStatusSubscription mUsbMapUpdateStatusSubscription;
    private ITbmFotaUpdateStatusSubscription mTbmFotaUpdateSubscription;
    private ITbmFotaPopupStatusSubscription mTbmFotaPopupStatusSubscription;
    private IMotaUpdateSubscription mMotaUpdateSubscription;
    private IFullHmiDisplayStatusSubscription mFullHmiDisplaySubscription;
    private IHmiLastModeReadySubscription mHmiLastModeReadySubscription;
    private ISystemStateTransitionFotaUpdateSubscription
            mSystemStateTransitionFotaUpdateSubscription;
    private ISystemStateTransitionTbmFotaUpdateSubscription
            mSystemStateTransitionTbmFotaUpdateSubscription;
    private ISystemStateTransitionUsbMapUpdateSubscription
            mSystemStateTransitionUsbMapUpdateSubscription;
    private IEmergencyAudioStatusSubscription mIEmergencyAudioStatusSubscription;
    private ISystemStateTransitionSecondAppPopupRequestSubscription
            mSystemStateTransitionSecondAppPopupRequestSubscription;
    private IsmAvailabilitySubscription mIsmAvailabilitySubscription;

    private IFotaUpdateStateProcessor mFotaUpdateProcessor;
    private IVcpuUpdateStateProcessor mVcpuUpdateProcessor;
    private IOtaLockStateProcessor mOtaLockProcessor;
    private IPhoneCallStateProcessor mPhoneCallProcessor;
    private ISystemPowerOffPopupProcessor mSystemPowerOffPopupProcessor;
    private IPhoneDisplayStateProcessor mPhoneDisplayProcessor;
    private IRearCameraDisplayStateProcessor mRearCameraProcessor;
    private IDeviceMirroringRunningStateProcessor mDeviceMirroringRunningStateProcessor;
    private IHmiEventReceiver mHmiEventReceiver;
    private IAutoSwitchOnSettingReqStateProcessor mAutoSwitchOnSettingReqStateProcessor;
    private ISwitchOffTimeoutSettingProcessor mSwitchOffTimeoutSettingProcessor;
    private ISwitchOffDoorStateProcessor mSwitchOffDoorStateProcessor;
    private IECallStatusProcessor mECallStatusProcessor;
    private IACallStatusProcessor mACallStatusProcessor;
    private IBlackScreenReceiver mBlackScreenReceiver;
    private IECallErrorStatusProcessor mECallErrorStatusProcessor;
    private ISecondAppPopupStatusProcessor mSecondAppPopupStatusProcessor;
    private IShutDownTimerRequestProcessor mShutDownTimerRequestProcessor;
    private IUsbMapStatusRequestProcessor mUsbMapStatusRequestProcessor;
    private ITbmFotaUpdateStatusProcessor mTbmFotaUpdateStatusProcessor;
    private ITbmFotaPopupStatusProcessor mTbmFotaPopupStatusProcessor;
    private IGeolocationPopupStatusProcessor mGeolocationPopupStatusProcessor;
    private IMotaStatusProcessor mMotaStatusProcessor;
    private ILoggingFeasibilityProcessor mLoggingFeasibilityProcessor;
    private IHvacPopupStatusProcessor mHvacPopupStatusProcessor;
    private Context mContext;
    private volatile boolean mIsIsmLocked;
    private final Object mLock = new Object();

    private AtomicBoolean mIsReadyToDisplayFullHmi = new AtomicBoolean(false);
    private AtomicBoolean mLoggingFeasibilityValid = new AtomicBoolean(false);
    private ERearCameraDisplayState mRearCameraDisplayState = ERearCameraDisplayState.UNKNOWN;

    public InfotainmentStateServiceImpl(Context context) {
        mContext = context;
    }

    public void lockApiCalls(boolean status) {
        mIsIsmLocked = status;
        if (status) {
            MLog.i(ISM_FUNCTION_ID, ISSI_LOCK_API_CALL);
        } else {
            MLog.i(ISM_FUNCTION_ID, ISSI_UNLOCK_API_CALL);
        }
        if (mIsmAvailabilitySubscription != null) {
            mIsmAvailabilitySubscription.onIsmAvailabilityChanged(!mIsIsmLocked);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_ISM_LOCK_LISTENER_NOT_INIT);
        }
    }

    public void setSystemStateSubscription(ISystemStateSubscription subscription) {
        mSystemStateSubscription = subscription;
    }

    public void setAudioModeSubscription(IAudioModeSubscription subscription) {
        mAudioModeSubscription = subscription;
    }

    public void setRadioOffDelaySubscription(IRadioOffDelaySubscription subscription) {
        mRadioOffDelaySubscription = subscription;
    }

    public void setAvailabilityStateSubscription(IAvailabilityStateSubscription subscription) {
        mAvailabilityStateSubscription = subscription;
    }

    public void setInfotainmentStateSubscription(IInfotainmentStateSubscription subscription) {
        mInfotainmentStateSubscription = subscription;
    }

    public void setDeviceMirroringStateProcessor(IDeviceMirroringRunningStateProcessor processor) {
        mDeviceMirroringRunningStateProcessor = processor;
    }

    public void setFotaUpdateSubscription(IFotaUpdateStateAccess fotaUpdateSubscription) {
        mFotaUpdateSubscription = fotaUpdateSubscription;
    }

    public void setOtaLockSubscription(IOtaLockStateSubscription otaLockSubscription) {
        mOtaLockSubscription = otaLockSubscription;
    }

    public void setVcpuUpdateSubscription(IVcpuUpdateStateSubscription vcpuUpdateSubscription) {
        mVcpuUpdateSubscription = vcpuUpdateSubscription;
    }

    public void setPhoneCallSubscription(IPhoneCallStateSubscription phoneCallSubscription) {
        mPhoneCallSubscription = phoneCallSubscription;
    }

    public void setPhoneDisplaySubscription(
            IPhoneDisplayStateSubscription phoneDisplaySubscription) {
        mPhoneDisplaySubscription = phoneDisplaySubscription;
    }

    public void setRearCameraSubscription(
            IRearCameraDisplayStateSubscription rearCameraSubscription) {
        mRearCameraSubscription = rearCameraSubscription;
    }

    public void setSystemPowerOffStateSubscription(ISystemPowerOffStateSubscription subscription) {
        mSystemPowerOffStateSubscription = subscription;
    }

    public void setECallStatusSubscription(IECallStatusSubscription subscription) {
        mECallStatusSubscription = subscription;
    }

    public void setECallErrorStatusSubscription(IECallErrorStatusSubscription subscription) {
        mECallErrorStatusSubscription = subscription;
    }

    public void setACallStatusSubscription(IACallStatusSubscription subscription) {
        mACallStatusSubscription = subscription;
    }

    public void setSystemUiWindowsSubscription(ISystemUiWindowsSubscription subscription) {
        mSystemUiWindowsSubscription = subscription;
    }

    public void setAbnormalDisplayTempPopupSubscription(
            IAbnormalDisplayTempPopupSubscription subscription) {
        mAbnormalDispTempPopupSubscription = subscription;
    }

    public void setSecondAppPopupStatusSubscription(
            ISecondAppPopupStatusSubscription statusSubscription) {
        mSecondAppPopupStatusSubscription = statusSubscription;
    }

    public void setShutDownTimerRequestStatusSubscription(
            IShutDownTimerRequestStatusSubscription statusSubscription) {
        mShutDownTimerRequestStatusSubscription = statusSubscription;
    }

    public void setTbmFotaUpdateSubscription(ITbmFotaUpdateStatusSubscription subscription) {
        mTbmFotaUpdateSubscription = subscription;
    }

    public void setTbmFotaPopupStatusSubscription(ITbmFotaPopupStatusSubscription subscription) {
        mTbmFotaPopupStatusSubscription = subscription;
    }

    public void setSystemStateTransitionTbmFotaUpdateSubscription(
            ISystemStateTransitionTbmFotaUpdateSubscription subscription) {
        mSystemStateTransitionTbmFotaUpdateSubscription = subscription;
    }

    public void setSystemStateTransitionUsbMapUpdateSubscription(
            ISystemStateTransitionUsbMapUpdateSubscription subscription) {
        mSystemStateTransitionUsbMapUpdateSubscription = subscription;
    }

    public void setMotaUpdateSubscription(IMotaUpdateSubscription motaUpdateSubscription) {
        mMotaUpdateSubscription = motaUpdateSubscription;
    }

    public void setSystemStateTransitionFotaUpdateSubscription(
            ISystemStateTransitionFotaUpdateSubscription subscription) {
        mSystemStateTransitionFotaUpdateSubscription = subscription;
    }

    public void setEmergencyAudioStatusSubscription(
            IEmergencyAudioStatusSubscription subscription) {
        mIEmergencyAudioStatusSubscription = subscription;
    }

    public void setSystemStateTransitionSecondAppPopupRequestSubscription(
            ISystemStateTransitionSecondAppPopupRequestSubscription subscription) {
        mSystemStateTransitionSecondAppPopupRequestSubscription = subscription;
    }

    public void setIsmAvailabilitySubscription(IsmAvailabilitySubscription subscription) {
        mIsmAvailabilitySubscription = subscription;
    }

    public void setFotaUpdateProcessor(IFotaUpdateStateProcessor fotaUpdateProcessor) {
        mFotaUpdateProcessor = fotaUpdateProcessor;
    }

    public void setVcpuUpdateProcessor(IVcpuUpdateStateProcessor vcpuUpdateProcessor) {
        mVcpuUpdateProcessor = vcpuUpdateProcessor;
    }

    public void setOtaLockProcessor(IOtaLockStateProcessor otaLockProcessor) {
        mOtaLockProcessor = otaLockProcessor;
    }

    public void setPhoneCallProcessor(IPhoneCallStateProcessor phoneCallProcessor) {
        mPhoneCallProcessor = phoneCallProcessor;
    }

    public void setSystemPowerOffPopupProcessor(ISystemPowerOffPopupProcessor powerOffProcessor) {
        mSystemPowerOffPopupProcessor = powerOffProcessor;
    }

    public void setPhoneDisplayProcessor(IPhoneDisplayStateProcessor phoneDisplayProcessor) {
        mPhoneDisplayProcessor = phoneDisplayProcessor;
    }

    public void setRearCameraProcessor(IRearCameraDisplayStateProcessor rearCameraProcessor) {
        mRearCameraProcessor =
                Objects.requireNonNull(
                        rearCameraProcessor,
                        "ISM. InfotainmentStateServiceImpl. RearCameraDisplayStateProcessor is null");

        synchronized (mLock) {
            if (mRearCameraDisplayState != ERearCameraDisplayState.UNKNOWN) {
                MLog.i(
                        ISM_FUNCTION_ID,
                        ISSI_SRCP_NOTIFY_CAMERA_STATUS,
                        mRearCameraDisplayState.toString());
                mRearCameraProcessor.onRearCameraDisplayStateChanged(mRearCameraDisplayState);
            }
        }
    }

    public void setHmiEventReceiver(IHmiEventReceiver hmiEventReceiver) {
        mHmiEventReceiver = hmiEventReceiver;

        if (mIsReadyToDisplayFullHmi.get()) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SHEL_CALL_IS_READY);

            if (mHmiEventReceiver != null) {
                mHmiEventReceiver.readyToDisplayFullHmi();
            } else {
                MLog.i(ISM_FUNCTION_ID, ISSI_SHEL_CALL_IS_READY_ERROR);
            }
        }
    }

    public void setSwitchOffTimeoutSettingProcessor(
            ISwitchOffTimeoutSettingProcessor switchOffTimeoutSettingProcessor) {
        mSwitchOffTimeoutSettingProcessor = switchOffTimeoutSettingProcessor;
    }

    public void setAutoSwitchOnSettingReqStateProcessor(
            IAutoSwitchOnSettingReqStateProcessor autoSwitchOnSettingReqStateProcessor) {
        mAutoSwitchOnSettingReqStateProcessor = autoSwitchOnSettingReqStateProcessor;
    }

    public void setSwitchOffDoorStateProcessor(
            ISwitchOffDoorStateProcessor switchOffDoorStateProcessor) {
        mSwitchOffDoorStateProcessor = switchOffDoorStateProcessor;
    }

    public void setECallStatusProcessor(IECallStatusProcessor eCallStatusProcessor) {
        mECallStatusProcessor = eCallStatusProcessor;
    }

    public void setECallErrorStatusProcessor(IECallErrorStatusProcessor processor) {
        mECallErrorStatusProcessor = processor;
    }

    public void setACallStatusProcessor(IACallStatusProcessor aCallStatusProcessor) {
        mACallStatusProcessor = aCallStatusProcessor;
    }

    public void setSecondAppPopupStatusProcessor(
            ISecondAppPopupStatusProcessor popupStatusProcessor) {
        mSecondAppPopupStatusProcessor = popupStatusProcessor;
    }

    public void setShutDownTimerRequestStatusProcessor(
            IShutDownTimerRequestProcessor shutDownTimerRequestProcessor) {
        mShutDownTimerRequestProcessor = shutDownTimerRequestProcessor;
    }

    public void setTbmFotaUpdateStatusProcessor(
            ITbmFotaUpdateStatusProcessor tbmFotaUpdateStatusProcessor) {
        mTbmFotaUpdateStatusProcessor = tbmFotaUpdateStatusProcessor;
    }

    public void setTbmFotaPopupStatusProcessor(ITbmFotaPopupStatusProcessor processor) {
        mTbmFotaPopupStatusProcessor = processor;
    }

    public void setMotaStatusProcessor(IMotaStatusProcessor motaStatusProcessor) {
        mMotaStatusProcessor = motaStatusProcessor;
    }

    public void setBlackScreenReceiver(IBlackScreenReceiver blackScreenReceiver) {
        mBlackScreenReceiver = blackScreenReceiver;
    }

    public void setUsbMapUpdateStatusSubscription(IUsbMapUpdateStatusSubscription subscription) {
        mUsbMapUpdateStatusSubscription = subscription;
    }

    public void setUsbMapStatusRequestProcessor(IUsbMapStatusRequestProcessor processor) {
        mUsbMapStatusRequestProcessor = processor;
    }

    public void setGeolocationPopupStatusProcessor(IGeolocationPopupStatusProcessor processor) {
        mGeolocationPopupStatusProcessor = processor;
    }

    public void setLoggingFeasibilityProcessor(ILoggingFeasibilityProcessor processor) {
        mLoggingFeasibilityProcessor =
                Objects.requireNonNull(
                        processor,
                        "ISM. InfotainmentStateServiceImpl. LoggingFeasibilityProcessor is null");
        if (mLoggingFeasibilityValid.get()) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SLFP_NOTIFY_LOGGING_FEASIBILITY);
            mLoggingFeasibilityProcessor.onLoggingFeasibilityStateChanged(
                    ELoggingFeasibilityState.VALID);
        }
    }

    public void setFullHmiDisplaySubscription(IFullHmiDisplayStatusSubscription subscription) {
        mFullHmiDisplaySubscription = subscription;
    }

    public void setHmiLastModeReadySubscription(IHmiLastModeReadySubscription subscription) {
        mHmiLastModeReadySubscription = subscription;
    }

    public void setHvacPopupStatusProcessor(IHvacPopupStatusProcessor processor) {
        mHvacPopupStatusProcessor = processor;
    }

    @Override
    public void setDeviceMirroringRunning(boolean value) throws RemoteException {
        final String deviceMirroringOn = "ON";
        final String deviceMirroringOff = "OFF";
        final String deviceMirroringState;
        if (value) {
            deviceMirroringState = deviceMirroringOn;
        } else {
            deviceMirroringState = deviceMirroringOff;
        }
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_DEVICE_MIRRORING_STATE_CHANGED,
                deviceMirroringState
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "setDeviceMirroringRunning");
        } else if (mDeviceMirroringRunningStateProcessor != null) {
            mDeviceMirroringRunningStateProcessor.onDeviceMirroringRunningStateChanged(value);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_DEVICE_MIRRORING_PROCESSOR_NULL);
        }
    }

    @Override
    public void subscribeECallStatus(IECallStatusListener listener) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_E_CALL_STATUS,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mECallStatusSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_E_CALL_STATUS_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribeECallStatus");
            mECallStatusSubscription.subscribeECallStatusWoNotification(listener);
        } else {
            mECallStatusSubscription.subscribeECallStatus(listener);
        }
    }

    @Override
    public void unsubscribeECallStatus(IECallStatusListener listener) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_E_CALL_STATUS,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mECallStatusSubscription != null) {
            mECallStatusSubscription.unsubscribeECallStatus(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_E_CALL_STATUS_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeACallStatus(IACallStatusListener listener) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_A_CALL_STATUS,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mACallStatusSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_A_CALL_STATUS_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribeACallStatus");
            mACallStatusSubscription.subscribeACallStatusWoNotification(listener);
        } else {
            mACallStatusSubscription.subscribeACallStatus(listener);
        }
    }

    @Override
    public void unsubscribeACallStatus(IACallStatusListener listener) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_A_CALL_STATUS,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mACallStatusSubscription != null) {
            mACallStatusSubscription.unsubscribeACallStatus(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_A_CALL_STATUS_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeRadioOffDelay(IRadioOffDelayListener listener) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_RADIO_OFF_DELAY,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "subscribeRadioOffDelay");
        } else if (mRadioOffDelaySubscription != null) {
            mRadioOffDelaySubscription.subscribeRadioOffDelay(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_RADIO_OFF_DELAY_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void unsubscribeRadioOffDelay(IRadioOffDelayListener listener) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_RADIO_OFF_DELAY,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "unsubscribeRadioOffDelay");
        } else if (mRadioOffDelaySubscription != null) {
            mRadioOffDelaySubscription.unsubscribeRadioOffDelay(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_RADIO_OFF_DELAY_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeAudioMode(IAudioModeChangeListener listener) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_AUDIO_MODE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mAudioModeSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_AUDIO_MODE_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribeAudioMode");
            mAudioModeSubscription.subscribeAudioModeWoNotification(listener);
        } else {
            mAudioModeSubscription.subscribeAudioMode(listener);
        }
    }

    @Override
    public void unsubscribeAudioMode(IAudioModeChangeListener listener) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_AUDIO_MODE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mAudioModeSubscription != null) {
            mAudioModeSubscription.unsubscribeAudioMode(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_AUDIO_MODE_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeAvailability(IAvailabilityChangeListener listener) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_AVAIL,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mAvailabilityStateSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_AVAIL_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribeAvailability");
            mAvailabilityStateSubscription.subscribeAvailabilityWoNotification(listener);
        } else {
            mAvailabilityStateSubscription.subscribeAvailability(listener);
        }
    }

    @Override
    public void unsubscribeAvailability(IAvailabilityChangeListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_AVAIL,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mAvailabilityStateSubscription != null) {
            mAvailabilityStateSubscription.unsubscribeAvailability(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_AVAIL_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeSMState(ISStateChangeListener listener) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_INFO_STATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mInfotainmentStateSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_INFO_STATE_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribeSMState");
            mInfotainmentStateSubscription.subscribeISStateWoNotification(listener);
        } else {
            mInfotainmentStateSubscription.subscribeISState(listener);
        }
    }

    @Override
    public void unsubscribeSMState(ISStateChangeListener listener) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_INFO_STATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mInfotainmentStateSubscription != null) {
            mInfotainmentStateSubscription.unsubscribeISState(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_INFO_STATE_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeSystemState(ISystemStateListener listener) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_SYS_STATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mSystemStateSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_SYS_STATE_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribeSystemState");
            mSystemStateSubscription.subscribeSystemStateWoNotification(listener);
        } else {
            mSystemStateSubscription.subscribeSystemState(listener);
        }
    }

    @Override
    public void unsubscribeSystemState(ISystemStateListener listener) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_SYS_STATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mSystemStateSubscription != null) {
            mSystemStateSubscription.unsubscribeSystemState(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_SYS_STATE_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeVcpuUpdateState(IVcpuUpdateStateListener vcpuUpdateStateListener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_VCPU_UPDATE_STATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mVcpuUpdateSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_VCPU_STATE_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribeVcpuUpdateState");
            mVcpuUpdateSubscription.subscribeVcpuUpdateStateWoNotification(vcpuUpdateStateListener);
        } else {
            mVcpuUpdateSubscription.subscribeVcpuUpdateState(vcpuUpdateStateListener);
        }
    }

    @Override
    public void unsubscribeVcpuUpdateState(IVcpuUpdateStateListener vcpuUpdateStateListener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_VCPU_UPDATE_STATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mVcpuUpdateSubscription != null) {
            mVcpuUpdateSubscription.unsubscribeVcpuUpdateState(vcpuUpdateStateListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_VCPU_STATE_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeOtaLockState(IOtaLockStateListener otaLockStateListener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_OTA_LOCK_STATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mOtaLockSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_OTA_LOCK_STATE_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribeOtaLockState");
            mOtaLockSubscription.subscribeOtaLockStateWoNotification(otaLockStateListener);
        } else {
            mOtaLockSubscription.subscribeOtaLockState(otaLockStateListener);
        }
    }

    @Override
    public void unsubscribeOtaLockState(IOtaLockStateListener otaLockStateListener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_OTA_LOCK_STATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mOtaLockSubscription != null) {
            mOtaLockSubscription.unsubscribeOtaLockState(otaLockStateListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_OTA_LOCK_STATE_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeFotaUpdateState(IFotaUpdateStateListener iFotaUpdateStateListener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_FOTA_UPDATE_STATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mFotaUpdateSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_FOTA_STATE_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribeFotaUpdateState");
            mFotaUpdateSubscription.subscribeFotaUpdateStateWoNotification(
                    iFotaUpdateStateListener);
        } else {
            mFotaUpdateSubscription.subscribeFotaUpdateState(iFotaUpdateStateListener);
        }
    }

    @Override
    public void unsubscribeFotaUpdateState(IFotaUpdateStateListener iFotaUpdateStateListener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_FOTA_UPDATE_STATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mFotaUpdateSubscription != null) {
            mFotaUpdateSubscription.unsubscribeFotaUpdateState(iFotaUpdateStateListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_FOTA_STATE_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribePhoneCallState(IPhoneCallStateListener iPhoneCallStateListener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_PHONE_CALL_STATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mPhoneCallSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_PHONE_CALL_STATE_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribePhoneCallState");
            mPhoneCallSubscription.subscribePhoneCallStateWoNotification(iPhoneCallStateListener);
        } else {
            mPhoneCallSubscription.subscribePhoneCallState(iPhoneCallStateListener);
        }
    }

    @Override
    public void unsubscribePhoneCallState(IPhoneCallStateListener iPhoneCallStateListener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_PHONE_CALL_STATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mPhoneCallSubscription != null) {
            mPhoneCallSubscription.unsubscribePhoneCallState(iPhoneCallStateListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_PHONE_CALL_STATE_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribePhoneDisplayState(IPhoneDisplayStateListener iPhoneDisplayStateListener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_PHONE_DISP_STATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mPhoneDisplaySubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_PHONE_DISP_STATE_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribePhoneDisplayState");
            mPhoneDisplaySubscription.subscribePhoneDisplayStateWoNotification(
                    iPhoneDisplayStateListener);
        } else {
            mPhoneDisplaySubscription.subscribePhoneDisplayState(iPhoneDisplayStateListener);
        }
    }

    @Override
    public void unsubscribePhoneDisplayState(IPhoneDisplayStateListener iPhoneDisplayStateListener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_PHONE_DISP_STATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mPhoneDisplaySubscription != null) {
            mPhoneDisplaySubscription.unsubscribePhoneDisplayState(iPhoneDisplayStateListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_PHONE_DISP_STATE_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeRearCameraDisplayState(
            IRearCameraDisplayStateListener iRearCameraDisplayStateListener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_REAR_CAMERA_STATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mRearCameraSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_REAR_CAM_STATE_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribeRearCameraDisplayState");
            mRearCameraSubscription.subscribeRearCameraDisplayStateWoNotification(
                    iRearCameraDisplayStateListener);
        } else {
            mRearCameraSubscription.subscribeRearCameraDisplayState(
                    iRearCameraDisplayStateListener);
        }
    }

    @Override
    public void unsubscribeRearCameraDisplayState(
            IRearCameraDisplayStateListener iRearCameraDisplayStateListener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_REAR_CAMERA_STATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mRearCameraSubscription != null) {
            mRearCameraSubscription.unsubscribeRearCameraDisplayState(
                    iRearCameraDisplayStateListener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_REAR_CAM_STATE_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeSystemPowerOffState(ISystemPowerOffStateListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_SYS_POWER_OFF_STATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mSystemPowerOffStateSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_SYS_POWER_OFF_STATE_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribeSystemPowerOffState");
            mSystemPowerOffStateSubscription.subscribeSystemPowerOffStateWoNotification(listener);
        } else {
            mSystemPowerOffStateSubscription.subscribeSystemPowerOffState(listener);
        }
    }

    @Override
    public void unsubscribeSystemPowerOffState(ISystemPowerOffStateListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_SYS_POWER_OFF_STATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mSystemPowerOffStateSubscription != null) {
            mSystemPowerOffStateSubscription.unsubscribeSystemPowerOffState(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_SYS_POWER_OFF_STATE_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeECallErrorStatus(IECallErrorStatusListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_E_CALL_ERROR_STATUS,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mECallErrorStatusSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_E_CALL_ERROR_STATUS_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribeECallErrorStatus");
            mECallErrorStatusSubscription.subscribeECallErrorStatusWoNotification(listener);
        } else {
            mECallErrorStatusSubscription.subscribeECallErrorStatus(listener);
        }
    }

    @Override
    public void unsubscribeECallErrorStatus(IECallErrorStatusListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_E_CALL_ERROR_STATUS,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mECallErrorStatusSubscription != null) {
            mECallErrorStatusSubscription.unsubscribeECallErrorStatus(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_E_CALL_ERROR_STATUS_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeSystemUiWindowsManager(ISystemUiWindowsListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_SYSTEM_UI,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mSystemUiWindowsSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_SYSTEM_UI_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(
                    ISM_FUNCTION_ID,
                    ISSI_SUBSCRIBE_IN_APP_STOP,
                    "subscribeSystemUiWindowsSubscription");
            mSystemUiWindowsSubscription.subscribeISystemUiWindowsWoNotification(listener);
        } else {
            mSystemUiWindowsSubscription.subscribeISystemUiWindows(listener);
        }
    }

    @Override
    public void unsubscribeSystemUiWindowsManager(ISystemUiWindowsListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_SYSTEM_UI,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mSystemUiWindowsSubscription != null) {
            mSystemUiWindowsSubscription.unsubscribeSystemUiWindows(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_SYSTEM_UI_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeAbnormalDisplayTempPopupStatus(
            IAbnormalDisplayTempPopupStatusListener listener) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_ABN_DISP_TEMP_POPUP,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mAbnormalDispTempPopupSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_ABN_DISP_TEMP_POPUP_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(
                    ISM_FUNCTION_ID,
                    ISSI_SUBSCRIBE_IN_APP_STOP,
                    "subscribeAbnormalDisplayTempPopupStatus");
            mAbnormalDispTempPopupSubscription
                    .subscribeAbnormalDisplayTempPopupStatusWoNotification(listener);
        } else {
            mAbnormalDispTempPopupSubscription.subscribeAbnormalDisplayTempPopupStatus(listener);
        }
    }

    @Override
    public void unsubscribeAbnormalDisplayTempPopupStatus(
            IAbnormalDisplayTempPopupStatusListener listener) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_ABN_DISP_TEMP_POPUP,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mAbnormalDispTempPopupSubscription != null) {
            mAbnormalDispTempPopupSubscription.unsubscribeAbnormalDisplayTempPopupStatus(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_ABN_DISP_TEMP_POPUP_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeSecondAppPopupStatus(ISecondAppPopupStatusListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_SECOND_APP_POPUP,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mSecondAppPopupStatusSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_SECOND_APP_POPUP_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribeESecondAppPopupStatus");
            mSecondAppPopupStatusSubscription.subscribeSecondAppPopupStatusWoNotification(listener);
        } else {
            mSecondAppPopupStatusSubscription.subscribeSecondAppPopupStatus(listener);
        }
    }

    @Override
    public void subscribeTbmFotaUpdateStatus(ITbmFotaUpdateStatusListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_TBM_FOTA_UPD,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mTbmFotaUpdateSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_TBM_FOTA_UPD_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribeTbmFotaUpdateStatus");
            mTbmFotaUpdateSubscription.subscribeTbmFotaUpdateStatusWoNotification(listener);
        } else {
            mTbmFotaUpdateSubscription.subscribeTbmFotaUpdateStatus(listener);
        }
    }

    @Override
    public void unsubscribeSecondAppPopupStatus(ISecondAppPopupStatusListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_SECOND_APP_POPUP,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mSecondAppPopupStatusSubscription != null) {
            mSecondAppPopupStatusSubscription.unsubscribeSecondAppPopupStatus(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_SECOND_APP_POPUP_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeShutDownTimerRequestStatus(IShutDownTimerRequestListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_SHUTDOWN_TIMER_REQUEST,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mShutDownTimerRequestStatusSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_SHUTDOWN_TIMER_REQUEST_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(
                    ISM_FUNCTION_ID,
                    ISSI_SUBSCRIBE_IN_APP_STOP,
                    "subscribeShutDownTimerRequestStatus");
            mShutDownTimerRequestStatusSubscription
                    .subscribeShutDownTimerRequestStatusWoNotification(listener);
        } else {
            mShutDownTimerRequestStatusSubscription.subscribeShutDownTimerRequestStatus(listener);
        }
    }

    @Override
    public void unsubscribeShutDownTimerRequestStatus(IShutDownTimerRequestListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_SHUTDOWN_TIMER_REQUEST,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mShutDownTimerRequestStatusSubscription != null) {
            mShutDownTimerRequestStatusSubscription.unsubscribeShutDownTimerRequestStatus(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_SHUTDOWN_TIMER_REQUEST_SUBSCR_NOT_INIT);
        }
    }

    public void unsubscribeTbmFotaUpdateStatus(ITbmFotaUpdateStatusListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_TBM_FOTA_UPD,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mTbmFotaUpdateSubscription != null) {
            mTbmFotaUpdateSubscription.unsubscribeTbmFotaUpdateStatus(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_TBM_FOTA_UPD_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeTbmFotaPopupDisplayStatus(ITbmFotaPopupDisplayStatusListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_TBM_FOTA_POPUP,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mTbmFotaPopupStatusSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_TBM_FOTA_POPUP_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(
                    ISM_FUNCTION_ID,
                    ISSI_SUBSCRIBE_IN_APP_STOP,
                    "subscribeTbmFotaPopupDisplayStatus");
            mTbmFotaPopupStatusSubscription.subscribeTbmFotaPopupStatusWoNotification(listener);
        } else {
            mTbmFotaPopupStatusSubscription.subscribeTbmFotaPopupStatus(listener);
        }
    }

    @Override
    public void unsubscribeTbmFotaPopupDisplayStatus(ITbmFotaPopupDisplayStatusListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_TBM_FOTA_POPUP,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mTbmFotaPopupStatusSubscription != null) {
            mTbmFotaPopupStatusSubscription.unsubscribeTbmFotaPopupStatus(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_TBM_FOTA_POPUP_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeMotaStatus(IMotaUpdateStatusListener listener) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_MOTA_STATUS,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mMotaUpdateSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_MOTA_STATUS_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribeMotaStatus");
            mMotaUpdateSubscription.subscribeMotaStatusWoNotification(listener);
        } else {
            mMotaUpdateSubscription.subscribeMotaStatus(listener);
        }
    }

    @Override
    public void unsubscribeMotaStatus(IMotaUpdateStatusListener listener) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_MOTA_STATUS,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mMotaUpdateSubscription != null) {
            mMotaUpdateSubscription.unsubscribeMotaStatus(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_MOTA_STATUS_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeSystemStateTransitionFotaUpdate(
            ISystemStateTransitionFotaUpdateListener listener) {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_SST_FOTA_UPDATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mSystemStateTransitionFotaUpdateSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_SST_FOTA_UPDATE_SUBSCR_NOT_INIT);
        } else {
            mSystemStateTransitionFotaUpdateSubscription.subscribeSystemStateTransitionFotaUpdate(
                    listener);
        }
    }

    public void subscribeEmergencyAudioStatus(IEmergencyAudioStatusListener listener) {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_EMERGENCY_AUDIO_STATUS,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());

        if (mIEmergencyAudioStatusSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_EMERGENCY_AUDIO_STATUS_SUBSCR_NOT_INIT);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribeEmergencyAudioStatus");
            mIEmergencyAudioStatusSubscription.subscribeEmergencyAudioStatusWoNotification(
                    listener);
        } else {
            mIEmergencyAudioStatusSubscription.subscribeEmergencyAudioStatus(listener);
        }
    }

    @Override
    public void unsubscribeSystemStateTransitionFotaUpdate(
            ISystemStateTransitionFotaUpdateListener listener) {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_SST_FOTA_UPDATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mSystemStateTransitionFotaUpdateSubscription != null) {
            mSystemStateTransitionFotaUpdateSubscription.unsubscribeSystemStateTransitionFotaUpdate(
                    listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_SST_FOTA_UPDATE_SUBSCR_NOT_INIT);
        }
    }

    public void unsubscribeEmergencyAudioStatus(IEmergencyAudioStatusListener listener) {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_EMERGENCY_AUDIO_STATUS,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());

        if (mIEmergencyAudioStatusSubscription != null) {
            mIEmergencyAudioStatusSubscription.unsubscribeEmergencyAudioStatus(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_EMERGENCY_AUDIO_STATUS_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeSystemStateTransitionTbmFotaUpdate(
            ISystemStateTransitionTbmFotaUpdateListener listener) {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_SST_TBM_FOTA_UPDATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mSystemStateTransitionTbmFotaUpdateSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_SST_TBM_FOTA_UPDATE_SUBSCR_NOT_INIT);
        } else {
            mSystemStateTransitionTbmFotaUpdateSubscription
                    .subscribeSystemStateTransitionTbmFotaUpdate(listener);
        }
    }

    @Override
    public void unsubscribeSystemStateTransitionTbmFotaUpdate(
            ISystemStateTransitionTbmFotaUpdateListener listener) {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_SST_TBM_FOTA_UPDATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mSystemStateTransitionTbmFotaUpdateSubscription != null) {
            mSystemStateTransitionTbmFotaUpdateSubscription
                    .unsubscribeSystemStateTransitionTbmFotaUpdate(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_SST_TBM_FOTA_UPDATE_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeSystemStateTransitionUsbMapUpdate(
            ISystemStateTransitionUsbMapUpdateListener listener) {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_SST_USB_MAP_UPDATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mSystemStateTransitionUsbMapUpdateSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_SST_USB_MAP_UPDATE_SUBSCR_NOT_INIT);
        } else {
            mSystemStateTransitionUsbMapUpdateSubscription
                    .subscribeSystemStateTransitionUsbMapUpdate(listener);
        }
    }

    @Override
    public void unsubscribeSystemStateTransitionUsbMapUpdate(
            ISystemStateTransitionUsbMapUpdateListener listener) {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_SST_USB_MAP_UPDATE,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mSystemStateTransitionUsbMapUpdateSubscription != null) {
            mSystemStateTransitionUsbMapUpdateSubscription
                    .unsubscribeSystemStateTransitionUsbMapUpdate(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_SST_USB_MAP_UPDATE_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeSystemStateTransitionSecondAppPopupRequest(
            ISystemStateTransitionSecondAppPopupRequestListener listener) {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SUBSCR_SST_SECOND_APP_POPUP_REQUEST,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mSystemStateTransitionSecondAppPopupRequestSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_SST_SECOND_APP_POPUP_REQUEST_SUBSCR_NOT_INIT);
        } else {
            mSystemStateTransitionSecondAppPopupRequestSubscription
                    .subscribeSystemStateTransitionSecondAppPopupRequest(listener);
        }
    }

    @Override
    public void unsubscribeSystemStateTransitionSecondAppPopupRequest(
            ISystemStateTransitionSecondAppPopupRequestListener listener) {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_UNSUBSCR_SST_SECOND_APP_POPUP_REQUEST,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mSystemStateTransitionSecondAppPopupRequestSubscription != null) {
            mSystemStateTransitionSecondAppPopupRequestSubscription
                    .unsubscribeSystemStateTransitionSecondAppPopupRequest(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_SST_SECOND_APP_POPUP_REQUEST_SUBSCR_NOT_INIT);
        }
    }

    @Override
    public void subscribeIsmServiceAvailability(IIsmServiceAvailabilityListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_ISM_AVAILABILITY_SUBSCR,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsmAvailabilitySubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_ISM_AVAILABILITY_SUBSCR_ERROR);
        } else {
            mIsmAvailabilitySubscription.subscribeIsmServiceAvailability(listener);
        }
    }

    @Override
    public void unsubscribeIsmServiceAvailability(IIsmServiceAvailabilityListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_ISM_AVAILABILITY_UNSUBSCR,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsmAvailabilitySubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_ISM_AVAILABILITY_UNSUBSCR_ERROR);
        } else {
            mIsmAvailabilitySubscription.unsubscribeIsmServiceAvailability(listener);
        }
    }

    @Override
    public EECallStatus getECallStatus() throws RemoteException {
        EECallStatus retval = null;
        if (mECallStatusSubscription != null) {
            retval = mECallStatusSubscription.getECallStatus();
        }
        return retval;
    }

    @Override
    public EECallErrorStatus getECallErrorStatus() throws RemoteException {
        EECallErrorStatus retval = null;
        if (mECallErrorStatusSubscription != null) {
            retval = mECallErrorStatusSubscription.getECallErrorStatus();
        }
        return retval;
    }

    @Override
    public EACallStatus getACallStatus() throws RemoteException {
        EACallStatus retval = null;
        if (mACallStatusSubscription != null) {
            retval = mACallStatusSubscription.getACallStatus();
        }
        return retval;
    }

    @Override
    public int getRadioOffDelay() throws RemoteException {
        int retval = -1;
        if (mRadioOffDelaySubscription != null) {
            retval = mRadioOffDelaySubscription.getRadioOffDelay();
        }
        return retval;
    }

    @Override
    public EAudioMode getAudioMode() throws RemoteException {
        EAudioMode retval = null;
        if (mAudioModeSubscription != null) {
            retval = mAudioModeSubscription.getAudioMode();
        }
        return retval;
    }

    @Override
    public EAvailabilityState getAvailability(EAvailabilityType eAvailabilityType)
            throws RemoteException {
        EAvailabilityState retval = null;
        if (mAvailabilityStateSubscription != null) {
            retval = mAvailabilityStateSubscription.getAvailability(eAvailabilityType);
        }
        return retval;
    }

    @Override
    public EFotaUpdateState getFotaUpdateState() throws RemoteException {
        EFotaUpdateState retval = null;
        if (mFotaUpdateSubscription != null) {
            retval = mFotaUpdateSubscription.getFotaUpdateState();
        }
        return retval;
    }

    @Override
    public EOtaLockState getOtaLockState() throws RemoteException {
        EOtaLockState retval = null;
        if (mOtaLockSubscription != null) {
            retval = mOtaLockSubscription.getOtaLockState();
        }
        return retval;
    }

    @Override
    public EVcpuUpdateState getVcpuUpdateState() throws RemoteException {
        EVcpuUpdateState retval = null;
        if (mVcpuUpdateSubscription != null) {
            retval = mVcpuUpdateSubscription.getVcpuUpdateState();
        }
        return retval;
    }

    @Override
    public EPhoneCallState getPhoneCallState() throws RemoteException {
        EPhoneCallState retval = null;
        if (mPhoneCallSubscription != null) {
            retval = mPhoneCallSubscription.getPhoneCallState();
        }
        return retval;
    }

    @Override
    public EPhoneDisplayState getPhoneDisplayState() throws RemoteException {
        EPhoneDisplayState retval = null;
        if (mPhoneDisplaySubscription != null) {
            retval = mPhoneDisplaySubscription.getPhoneDisplayState();
        }
        return retval;
    }

    @Override
    public ERearCameraDisplayState getRearCameraDisplayState() throws RemoteException {
        ERearCameraDisplayState retval = null;
        if (mRearCameraSubscription != null) {
            retval = mRearCameraSubscription.getRearCameraDisplayState();
        }
        return retval;
    }

    @Override
    public EISState getSMState() throws RemoteException {
        EISState retval = null;
        if (mInfotainmentStateSubscription != null) {
            retval = mInfotainmentStateSubscription.getInfotainmentState();
        }
        return retval;
    }

    @Override
    public ESystemState getSystemState() throws RemoteException {
        ESystemState retval = null;
        if (mSystemStateSubscription != null) {
            retval = mSystemStateSubscription.getSystemState();
        }
        return retval;
    }

    @Override
    public ESecondAppPopupStatus getSecondAppPopupStatus() throws RemoteException {
        ESecondAppPopupStatus retval = null;
        if (mSecondAppPopupStatusSubscription != null) {
            retval = mSecondAppPopupStatusSubscription.getSecondAppPopupStatus();
        }
        return retval;
    }

    @Override
    public EShutDownTimerRequest getShutDownTimerRequestStatus() throws RemoteException {
        EShutDownTimerRequest retval = null;
        if (mShutDownTimerRequestStatusSubscription != null) {
            retval = mShutDownTimerRequestStatusSubscription.getShutDownTimerRequestStatus();
        }

        return retval;
    }

    @Override
    public ETbmFotaUpdateStatus getTbmFotaUpdateStatus() throws RemoteException {
        ETbmFotaUpdateStatus retval = null;
        if (mTbmFotaUpdateSubscription != null) {
            retval = mTbmFotaUpdateSubscription.getTbmFotaUpdateStatus();
        }

        return retval;
    }

    @Override
    public ETbmFotaPopupStatus getTbmFotaPopupDisplayStatus() throws RemoteException {
        ETbmFotaPopupStatus retval = null;
        if (mTbmFotaPopupStatusSubscription != null) {
            retval = mTbmFotaPopupStatusSubscription.getTbmFotaPopupStatus();
        }

        return retval;
    }

    @Override
    public EMotaUpdateStatus getMotaUpdateStatus() throws RemoteException {
        EMotaUpdateStatus retval = null;
        if (mMotaUpdateSubscription != null) {
            retval = mMotaUpdateSubscription.getMotaLastStatus();
        }
        return retval;
    }

    @Override
    public EDisplayTempPopupStatus getAbnormalDisplayTempPopupStatus() throws RemoteException {
        EDisplayTempPopupStatus retval = null;
        if (mAbnormalDispTempPopupSubscription != null) {
            retval = mAbnormalDispTempPopupSubscription.getAbnormalDisplayTempPopupStatus();
        }
        return retval;
    }

    @Override
    public EmergencyAudioStatus getEmergencyAudioStatus() {
        EmergencyAudioStatus retval = null;

        if (mIEmergencyAudioStatusSubscription != null) {
            retval = mIEmergencyAudioStatusSubscription.getEmergencyAudioStatus();
        }

        return retval;
    }

    @Override
    public void eCallStatusChanged(EECallStatus eCallStatus) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_E_CALL_STATUS_CHANGED,
                eCallStatus.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "eCallStatusChanged");
        } else if (mECallStatusProcessor != null) {
            mECallStatusProcessor.onECallStatusNotification(eCallStatus);
        }
    }

    @Override
    public void eCallErrorStatusChanged(EECallErrorStatus eCallErrorStatus) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_E_CALL_ERROR_STATUS_CHANGED,
                eCallErrorStatus.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "eCallErrorStatusChanged");
        } else if (mECallErrorStatusProcessor != null) {
            mECallErrorStatusProcessor.onECallErrorStatusNotification(eCallErrorStatus);
        }
    }

    @Override
    public void aCallStatusChanged(EACallStatus aCallStatus) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_A_CALL_STATUS_CHANGED,
                aCallStatus.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "aCallStatusChanged");
        } else if (mACallStatusProcessor != null) {
            mACallStatusProcessor.onACallStatusNotification(aCallStatus);
        }
    }

    @Override
    public void fotaUpdateStateChanged(EFotaUpdateState eFotaUpdateState) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_FOTA_UPDATE_STATE_CHANGED,
                eFotaUpdateState.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "fotaUpdateStateChanged");
        } else if (mFotaUpdateProcessor != null) {
            mFotaUpdateProcessor.onFotaUpdateStateNotification(eFotaUpdateState);
        }
    }

    @Override
    public void otaLockStateChanged(EOtaLockState otaLockState) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_OTA_LOCK_STATE_CHANGED,
                otaLockState.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "otaLockStateChanged");
        } else if (mOtaLockProcessor != null) {
            mOtaLockProcessor.onOtaLockStateNotification(otaLockState);
        }
    }

    @Override
    public void vcpuUpdateStateChanged(EVcpuUpdateState vcpuUpdateState) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_VCPU_UPDATE_STATE_CHANGED,
                vcpuUpdateState.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "vcpuUpdateStateChanged");
        } else if (mVcpuUpdateProcessor != null) {
            mVcpuUpdateProcessor.onVcpuUpdateStateNotification(vcpuUpdateState);
        }
    }

    @Override
    public void phoneCallStateChanged(EPhoneCallState ePhoneCallState) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_PHONE_CALL_STATE_CHANGED,
                ePhoneCallState.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "phoneCallStateChanged");
        } else if (mPhoneCallProcessor != null) {
            mPhoneCallProcessor.onPhoneCallStateNotification(ePhoneCallState);
        }
    }

    @Override
    public void systemPowerOffStateChanged(EPowerOffState ePowerOffState) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SYS_POWER_OFF_STATE_CHANGED,
                ePowerOffState.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "systemPowerOffStateChanged");
        } else if (mSystemPowerOffPopupProcessor != null) {
            mSystemPowerOffPopupProcessor.onSystemPowerOffPopupResult(ePowerOffState);
        }
    }

    @Override
    public void phoneDisplayStateChanged(EPhoneDisplayState ePhoneDisplayState)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_PHONE_DISPLAY_STATE_CHANGED,
                ePhoneDisplayState.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "phoneDisplayStateChanged");
        } else if (mPhoneDisplayProcessor != null) {
            mPhoneDisplayProcessor.onPhoneDisplayStateNotification(ePhoneDisplayState);
        }
    }

    @Override
    public void rearCameraDisplayStateChanged(ERearCameraDisplayState eRearCameraDisplayState)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_REAR_CAMERA_STATE_CHANGED,
                eRearCameraDisplayState.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        synchronized (mLock) {
            mRearCameraDisplayState = eRearCameraDisplayState;
            if (mIsIsmLocked) {
                MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "rearCameraDisplayStateChanged");
            } else if (mRearCameraProcessor != null) {
                mRearCameraProcessor.onRearCameraDisplayStateChanged(eRearCameraDisplayState);
            }
        }
    }

    @Override
    public void tbmFotaUpdateStatusChanged(ETbmFotaUpdateStatus eTbmFotaUpdateStatus)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_TBM_FOTA_UPDATE_STATUS_CHANGED,
                eTbmFotaUpdateStatus.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "tbmFotaUpdateStatusChanged");
        } else if (mTbmFotaUpdateStatusProcessor != null) {
            mTbmFotaUpdateStatusProcessor.onTbmFotaUpdateStatusNotification(eTbmFotaUpdateStatus);
        }
    }

    @Override
    public void tbmFotaPopupDisplayStatusChanged(ETbmFotaPopupStatus status)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_TBM_FOTA_POPUP_STATUS_CHANGED,
                status.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "tbmFotaPopupDisplayStatusChanged");
        } else if (mTbmFotaPopupStatusProcessor != null) {
            mTbmFotaPopupStatusProcessor.onTbmFotaPopupStatusNotification(status);
        }
    }

    @Override
    public void splashScreenDisplayEnd() throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SPLASH_DISPLAY_END,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "splashScreenDisplayEnd");
        } else if (mHmiEventReceiver != null) {
            mHmiEventReceiver.splashScreenDisplayEnd();
        }
    }

    @Override
    public void startupAnimationDisplayEnd() throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_STARTUP_ANIMATION_DISPLAY_END,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "startupAnimationDisplayEnd");
        } else if (mHmiEventReceiver != null) {
            mHmiEventReceiver.startupAnimationDisplayEnd();
        }
    }

    @Override
    public void blackScreenDisplayed() throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_BLACK_SCREEN_DISPLAYED,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "blackScreenDisplayed");
        } else if (mHmiEventReceiver != null) {
            mHmiEventReceiver.blackScreenIsDisplayed();
        }
    }

    @Override
    public void blackScreenDateAndTimeDisplayed() throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_BLACK_SCREEN_DATE_TIME_DISPLAYED,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "blackScreenDateAndTimeDisplayed");
        } else if (mHmiEventReceiver != null) {
            mHmiEventReceiver.blackScreenDateAndTimeDisplayed();
        }
    }

    @Override
    public void screenOffDisplayed() throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SCREEN_OFF_DISPLAYED,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "screenOffDisplayed");
        } else if (mHmiEventReceiver != null) {
            mHmiEventReceiver.screenOffDisplayed();
        }
    }

    @Override
    public void fullHmiDisplayed() throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_FULL_HMI_DISPLAYED,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "fullHmiDisplayed");
        } else if (mHmiEventReceiver != null) {
            mHmiEventReceiver.fullHmiIsDisplayed();
        }
    }

    @Override
    public void disclaimerDisplayed() {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_DISCLAIMER_DISPLAYED,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "disclaimerDisplayed");
        } else if (mHmiEventReceiver != null) {
            mHmiEventReceiver.disclaimerDisplayed();
        }
    }

    @Override
    public void readyToDisplayFullHmi() throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_READY_TO_DISPLAY_FULL_HMI,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "readyToDisplayFullHmi");
        } else {
            mIsReadyToDisplayFullHmi.set(true);

            if (mHmiEventReceiver != null) {
                mHmiEventReceiver.readyToDisplayFullHmi();
            }
        }
    }

    @Override
    public void shutdownScreenDisplayEnd() throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SHUTDOWN_SCREEN_DISPLAY_END,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "shutdownScreenDisplayEnd");
        } else if (mHmiEventReceiver != null) {
            mHmiEventReceiver.shutdownScreenDisplayEnd();
        }
    }

    /** @deprecated use {@link #switchOffTimeoutSettingValueChanged(int)} instead */
    @Deprecated
    public void switchOffTimeoutSettingChanged(ESwitchOffTimeout switchOffTimeout)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SWITCH_OFF_TIMEOUT_CHANGED,
                switchOffTimeout.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "switchOffTimeoutSettingChanged");
        } else if (mSwitchOffTimeoutSettingProcessor != null) {
            mSwitchOffTimeoutSettingProcessor.onSwitchOffTimeoutSettingNotification(
                    switchOffTimeout);
        }
    }

    @Override
    public boolean switchOffTimeoutSettingValueChanged(int switchOffTimeout)
            throws RemoteException {
        boolean result = false;
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SWITCH_OFF_TIMEOUT_VALUE_CHANGED,
                switchOffTimeout
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "switchOffTimeoutSettingValueChanged");
        } else if (mSwitchOffTimeoutSettingProcessor != null) {
            result =
                    mSwitchOffTimeoutSettingProcessor.onSwitchOffTimeoutSettingNotification(
                            switchOffTimeout);
        }
        return result;
    }

    @Override
    public void switchOffDoorModeChanged(ESwitchOffDoorMode switchOffDoorMode)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SWITCH_OFF_DOOR_MODE_CHANGED,
                switchOffDoorMode.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "switchOffDoorModeChanged");
        } else if (mSwitchOffDoorStateProcessor != null) {
            mSwitchOffDoorStateProcessor.onSwitchOffDoorStateNotification(switchOffDoorMode);
        }
    }

    @Override
    public void autoSwitchOnModeChanged(EAutoSwitchOnMode eAutoSwitchOnMode)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_AUTO_SWITCH_ON_MODE_CHANGED,
                eAutoSwitchOnMode.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "autoSwitchOnModeChanged");
        } else if (mAutoSwitchOnSettingReqStateProcessor != null) {
            mAutoSwitchOnSettingReqStateProcessor.onAutoSwitchOnSettingReqStateNotification(
                    eAutoSwitchOnMode);
        }
    }

    @Override
    public void secondAppPopupStatusChanged(ESecondAppPopupStatus secondAppPopupStatus)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SECOND_APP_POPUP_CHANGED,
                secondAppPopupStatus.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "secondAppPopupStatusChanged");
        } else if (mSecondAppPopupStatusProcessor != null) {
            mSecondAppPopupStatusProcessor.onSecondAppPopupStatusNotification(secondAppPopupStatus);
        }
    }

    @Override
    public void shutDownTimerRequestChanged(EShutDownTimerRequest shutDownTimerRequest)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_SHUTDOWN_TIMER_REQUEST_CHANGED,
                shutDownTimerRequest.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "shutDownTimerRequestChanged");
        } else if (mShutDownTimerRequestProcessor != null) {
            mShutDownTimerRequestProcessor.onShutDownTimerRequestStatusNotification(
                    shutDownTimerRequest);
        }
    }

    @Override
    public void notifyBlackScreenState(boolean state) throws RemoteException {
        final String blackScreenOn = "ON";
        final String blackScreenOff = "OFF";
        final String blackScreenState;
        if (state) {
            blackScreenState = blackScreenOn;
        } else {
            blackScreenState = blackScreenOff;
        }
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_BLACK_SCREEN_STATE_CHANGED,
                blackScreenState
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "notifyBlackScreenState");
        } else if (mBlackScreenReceiver != null) {
            mBlackScreenReceiver.onBlackScreenStateChanged(state);
        }
    }

    @Override
    public void loggingCombinationFeasibilityChanged(ELoggingFeasibilityState state)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_LOGGING_FEASIBILITY_CHANGED,
                state.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        mLoggingFeasibilityValid.set(state == ELoggingFeasibilityState.VALID);
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "loggingCombinationFeasibilityChanged");
        } else if (mLoggingFeasibilityProcessor != null) {
            mLoggingFeasibilityProcessor.onLoggingFeasibilityStateChanged(state);
        }
    }

    @Override
    public void motaUpdateStatusChanged(EMotaUpdateStatus eMotaUpdateStatus)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_MOTA_STATUS_CHANGED,
                eMotaUpdateStatus.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "motaUpdateStatusChanged");
        } else if (mMotaStatusProcessor != null) {
            mMotaStatusProcessor.onMotaStatusNotification(eMotaUpdateStatus);
        }
    }

    @Override
    public void notifyUsbMapStatus(EUsbMapUpdate status) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_USB_MAP_CHANGED,
                status.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());

        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "notifyUsbMapStatus");
        } else if (mUsbMapStatusRequestProcessor != null) {
            mUsbMapStatusRequestProcessor.onUsbMapStatusRequestNotification(status);
        }
    }

    @Override
    public void subscribeUsbMapStatus(IUsbMapUpdateListener listener) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_USB_MAP_SUBSCRIBED,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mUsbMapUpdateStatusSubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_USB_MAP_SUBSCRIBED_ERROR);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribeUsbMapStatus");
            mUsbMapUpdateStatusSubscription.subscribeUsbMapUpdateStatusWoNotification(listener);
        } else {
            mUsbMapUpdateStatusSubscription.subscribeUsbMapUpdateStatus(listener);
        }
    }

    @Override
    public void unsubscribeUsbMapStatus(IUsbMapUpdateListener listener) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_USB_MAP_UNSUBSCRIBED,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());

        if (mUsbMapUpdateStatusSubscription != null) {
            mUsbMapUpdateStatusSubscription.unsubscribeUsbMapUpdateStatus(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_USB_MAP_UNSUBSCRIBED_ERROR);
        }
    }

    @Override
    public EUsbMapUpdate getUsbMapStatus() throws RemoteException {
        EUsbMapUpdate status = null;

        if (mUsbMapUpdateStatusSubscription != null) {
            status = mUsbMapUpdateStatusSubscription.getUsbMapStatus();
        }

        return status;
    }

    @Override
    public void geolocationPopupStatusChanged(EGeolocationPopupStatus status)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_GEOLOCATION_POPUP_STATUS_CHANGED,
                status.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());

        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "onGeolocationPopupStatusChanged");
        } else if (mGeolocationPopupStatusProcessor != null) {
            mGeolocationPopupStatusProcessor.onGeolocationPopupStatusNotification(status);
        }
    }

    @Override
    public void subscribeFullHmiDisplayStatus(IFullHmiDisplayStatusListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_FULL_HMI_DISPLAY_SUBSCR,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());
        if (mFullHmiDisplaySubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_FULL_HMI_DISPLAY_SUBSCR_ERROR);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribeFullHmiDisplayStatus");
            mFullHmiDisplaySubscription.subscribeFullHmiDisplayStatusWoNotification(listener);
        } else {
            mFullHmiDisplaySubscription.subscribeFullHmiDisplayStatus(listener);
        }
    }

    @Override
    public void unsubscribeFullHmiDisplayStatus(IFullHmiDisplayStatusListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_FULL_HMI_DISPLAY_UNSUBSCR,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());

        if (mFullHmiDisplaySubscription != null) {
            mFullHmiDisplaySubscription.unsubscribeFullHmiDisplayStatus(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_FULL_HMI_DISPLAY_UNSUBSCR_ERROR);
        }
    }

    @Override
    public boolean getFullHmiDisplayStatus() throws RemoteException {
        boolean retval = false;
        if (mFullHmiDisplaySubscription != null) {
            retval = mFullHmiDisplaySubscription.getFullHmiDisplayStatus();
        }

        return retval;
    }

    @Override
    public void subscribeHmiLastModeReady(IHmiLastModeReadyListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_HMI_LAST_MODE_SUBSCR,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());

        if (mHmiLastModeReadySubscription == null) {
            MLog.w(ISM_FUNCTION_ID, ISSI_HMI_LAST_MODE_SUBSCR_ERROR);
        } else if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_SUBSCRIBE_IN_APP_STOP, "subscribeHmiLastModeReady");
            mHmiLastModeReadySubscription.subscribeHmiLastModeReadyStatusWoNotification(listener);
        } else {
            mHmiLastModeReadySubscription.subscribeHmiLastModeReadyStatus(listener);
        }
    }

    @Override
    public void unsubscribeHmiLastModeReady(IHmiLastModeReadyListener listener)
            throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_HMI_LAST_MODE_UNSUBSCR,
                mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());

        if (mHmiLastModeReadySubscription != null) {
            mHmiLastModeReadySubscription.unsubscribeHmiLastModeReadyStatus(listener);
        } else {
            MLog.w(ISM_FUNCTION_ID, ISSI_HMI_LAST_MODE_UNSUBSCR_ERROR);
        }
    }

    @Override
    public void hvacPopupStatusChanged(EHvacPopupStatus status) throws RemoteException {
        MLog.i(
                ISM_FUNCTION_ID,
                ISSI_HVAC_POPUP_STATUS_CHANGED,
                status.toString()
                        + ". Called from: "
                        + mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                        + "; caller PID: "
                        + Binder.getCallingPid());

        if (mIsIsmLocked) {
            MLog.i(ISM_FUNCTION_ID, ISSI_API_CALL_DISABLED, "on hvacPopupStatusChanged");
        } else if (mHvacPopupStatusProcessor != null) {
            mHvacPopupStatusProcessor.onHvacPopupStatusChanged(status);
        }
    }
}
