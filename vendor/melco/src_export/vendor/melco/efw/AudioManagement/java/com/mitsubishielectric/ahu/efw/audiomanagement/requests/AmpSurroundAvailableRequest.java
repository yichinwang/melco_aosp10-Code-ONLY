/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.audiomanagement.requests;

import static com.mitsubishielectric.ahu.efw.audiomanagement.AudioModeService.VCPU_TIMEOUT_SECONDS;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.audiomanagement.AmmService;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.DLog;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceIntegerCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.IAudioModeServiceVolumeInfoCallback;
import com.mitsubishielectric.ahu.efw.audiomanagement.internal.QueuePoller;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AmpSurroundAvailableGettingRequest;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.AmpSurroundAvailableNotification;
import com.mitsubishielectric.ahu.efw.audiomanagement.vcpu.VolumeGettingResponse;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;

import java.util.concurrent.SynchronousQueue;

public class AmpSurroundAvailableRequest implements Runnable {

    private final CpuComManager mCpuComManager;
    private final QueuePoller<AmpSurroundAvailableNotification> mNotificationPoller;
    private final DLog mDLog;
    private final IAudioModeServiceIntegerCallback mCallback;

    public AmpSurroundAvailableRequest(final CpuComManager cpuComManager,
            final SynchronousQueue<AmpSurroundAvailableNotification> queue,
            final DLog dLog, final IAudioModeServiceIntegerCallback callback) {
        mCpuComManager = cpuComManager;
        mNotificationPoller = new QueuePoller<>(queue, dLog);
        mDLog = dLog;
        mCallback = callback;
    }

    @Override
    public void run() {
        AmpSurroundAvailableGettingRequest request = new AmpSurroundAvailableGettingRequest();
        request.sendCmd(mCpuComManager);
        AmpSurroundAvailableNotification notification = mNotificationPoller
                .pollWithTimeout(VCPU_TIMEOUT_SECONDS, DLog.LOG_ID_AUDIOMODESERVICE_21FD);
        try {
            if (notification == null) {
                mCallback.onFailure("Timeout waiting for AmpSurroundAvailableNotification");
                return;
            }
            mCallback.onSuccess(notification.getSurroundAvailableState());
        } catch (RemoteException e) {
            mDLog.w(DLog.LOG_ID_AUDIOMODESERVICE_21FE, e);
        }
    }
}
