/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collection;

import static org.mockito.Mockito.verify;

@RunWith(Parameterized.class)
public class UpdaterListenerProxyTest {
    @Mock private FOTAStateMachine mockFotaStateMachine;
    private EEcuType mType;
    private int mPercent;
    private int mPhase;
    private int mCode;
    private String mMessage;

    private UpdaterListenerProxy mUpdaterListenerProxy;

    public UpdaterListenerProxyTest(
            EEcuType type, int percent, int phase, int code, String message) {
        mType = type;
        mPercent = percent;
        mPhase = phase;
        mCode = code;
        mMessage = message;
    }

    @Parameterized.Parameters
    public static Collection inputParameters() {
        return Arrays.asList(
                new Object[][] {
                    {EEcuType.VCPU, 0, 0, 0, "Error"},
                    {EEcuType.MCPU, 1, 0, 0, "Error"},
                    {EEcuType.VCPU, 100, 2, -1, "Error"},
                    {EEcuType.VCPU, 0, 2, 0, null}
                });
    }

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mUpdaterListenerProxy = new UpdaterListenerProxy(mockFotaStateMachine);
    }

    @Test
    public void onUpdateProgress() {
        mUpdaterListenerProxy.onUpdateProgress(mType, mPercent);
        verify(mockFotaStateMachine).sendSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_PROGRESS, mType.ordinal(), mPercent);
    }

    @Test
    public void OnUpdateProgressWithPhase() {
        mUpdaterListenerProxy.onUpdateProgress(mType, mPercent, mPhase);
        verify(mockFotaStateMachine).sendSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_PROGRESS, mType.ordinal(), mPercent);
    }

    @Test
    public void onUpdateCompletion() {
        mUpdaterListenerProxy.onUpdateCompletion(mType, mPhase);
        verify(mockFotaStateMachine).sendSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_COMPLETED, mType.ordinal(), mPhase);
    }

    @Test
    public void onUpdateError() {
        mUpdaterListenerProxy.onUpdateError(mType,mMessage, mCode);
        verify(mockFotaStateMachine).sendSMMessage(SMMessage.SM_MESSAGE_ECU_UPDATE_ERROR, mType.ordinal(), mCode);
    }
}
