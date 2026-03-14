/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISM_INTERACTION_APP_START;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.NoCallHandler;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.IInternalVcpuSubscription;
import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.IAppRestartListener;
import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.IAppResumeListener;
import com.mitsubishielectric.ahu.appservice.tbm.vpsnotification.IAppStartListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.List;

/**
 * This class creates IsmInteraction unit and manages it's dependencies
 */
public final class IsmInteraction implements IAppStartListener, IAppResumeListener,
        IAppRestartListener {

    private final SystemStateProcessor mSystemStateProcessor;
    private final RearCameraStatusProcessor mRearCameraStatusProcessor;
    private final EmergencyAudioStatusProcessor mEmergencyAudioStatusProcessor;
    private final IsmAdapter mIsmAdapter;
    private final IAvailabilityChangeListener mAvailabilityChangeListener;
    private boolean mAppStarted;

    public IsmInteraction(IInternalVcpuSubscription vcpuSubscription,
            List<ISystemStateProcessorListener> systemStateProcessorListeners,
            List<IRearCameraStatusProcessorListener> rearCameraProcessorListeners,
            List<IEmergencyAudioStatusProcessorListener> emergencyAudioStatusProcessorListeners,
            IBinder ismBinder,
            IAvailabilityChangeListener availabilityChangeListener,
            EArchitectureType architectureType,
            NoCallHandler noCallHandler) {
        mIsmAdapter = new IsmAdapter(ismBinder);
        if (architectureType == EArchitectureType.PNET) {
            PNetIsmNotificator ismNotificator = new PNetIsmNotificator(mIsmAdapter, noCallHandler);
            vcpuSubscription.subscribeCallState(ismNotificator);
        } else {
            IsmNotificator ismNotificator = new IsmNotificator(mIsmAdapter, noCallHandler);
            vcpuSubscription.subscribeCallState(ismNotificator);
            vcpuSubscription.subscribeSosCallState(ismNotificator);
        }
        mSystemStateProcessor = new SystemStateProcessor(systemStateProcessorListeners);
        mRearCameraStatusProcessor = new RearCameraStatusProcessor(rearCameraProcessorListeners);
        mEmergencyAudioStatusProcessor =
                new EmergencyAudioStatusProcessor(emergencyAudioStatusProcessorListeners);
        mAvailabilityChangeListener = availabilityChangeListener;
    }

    public IsmAdapter getIsmAdapter() {
        return mIsmAdapter;
    }

    @Override
    public void onAppStart() {
        subscribeToIsmIfNeeded();
    }

    @Override
    public void onAppRestart() {
        subscribeToIsmIfNeeded();
    }

    @Override
    public void onAppResume() {
        subscribeToIsmIfNeeded();
    }

    private void subscribeToIsmIfNeeded() {
        if (!mAppStarted) {
            MLog.i(TBM_FUNCTION_ID, ISM_INTERACTION_APP_START);
            mIsmAdapter.subscribeSystemState(mSystemStateProcessor);
            mIsmAdapter.subscribeRearCameraStatus(mRearCameraStatusProcessor);
            mIsmAdapter.subscribeAvailability(mAvailabilityChangeListener);
            mIsmAdapter.subscribeEmergencyAudioStatus(mEmergencyAudioStatusProcessor);
            mAppStarted = true;
        }
    }
}
