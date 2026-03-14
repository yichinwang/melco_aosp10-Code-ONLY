/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.amm;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.AUDIO_MODE_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.EXTNETWORK_SERVICE;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.verifyZeroInteractions;

import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.OnEndPointStreamChangeListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({AudioModeManager.class, OnEndPointStreamChangeListener.class})
public class AmmSubscriptionControlTest {
    @Mock private AudioModeManager mAudioModeManagerMock;

    @Mock private OnEndPointStreamChangeListener mOnEndPointStreamChangeListenerMock;

    private AmmSubscriptionControl mAmmSubscriptionControl;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(MLog.class);
        mAmmSubscriptionControl =
                new AmmSubscriptionControl(
                        mAudioModeManagerMock, mOnEndPointStreamChangeListenerMock);
    }

    @Test(expected = NullPointerException.class)
    public void on1stNullParameterConstructorMustThrowNullPointerException() {
        new AmmSubscriptionControl(null, mOnEndPointStreamChangeListenerMock);
    }

    @Test(expected = NullPointerException.class)
    public void on2stNullParameterConstructorMustThrowNullPointerException() {
        new AmmSubscriptionControl(mAudioModeManagerMock, null);
    }

    @Test
    public void subscribeAmmListener() {
        mAmmSubscriptionControl.subscribeAmmListener();

        verify(mAudioModeManagerMock)
                .registerOnEndPointStreamChangeListener(mOnEndPointStreamChangeListenerMock);
    }

    @Test
    public void unsubscribeAmmListener() {
        mAmmSubscriptionControl.unsubscribeAmmListener();

        verifyNoInteractions(mOnEndPointStreamChangeListenerMock);
    }

    @Test
    public void unsubscribeAmmListenerAfterSubscribe() {
        mAmmSubscriptionControl.subscribeAmmListener();
        mAmmSubscriptionControl.unsubscribeAmmListener();

        verify(mAudioModeManagerMock, times(1))
                .unregisterOnEndPointStreamChangeListener(mOnEndPointStreamChangeListenerMock);
    }

    @Test
    public void mustResubscribeIfAmmRebooted() {
        mAmmSubscriptionControl.subscribeAmmListener();
        mAmmSubscriptionControl.onEfwServiceRestarted(AUDIO_MODE_SERVICE, mock(IBinder.class));
        verify(mAudioModeManagerMock, times(2))
                .registerOnEndPointStreamChangeListener(mOnEndPointStreamChangeListenerMock);
    }

    @Test
    public void mustNotResubscribeIfAmmAlreadySubscribed() {
        mAmmSubscriptionControl.onEfwServiceRestarted(AUDIO_MODE_SERVICE, mock(IBinder.class));
        verifyZeroInteractions(mAudioModeManagerMock);
    }

    @Test
    public void mustNotResubscribeIfAnotherServiceName() {
        mAmmSubscriptionControl.subscribeAmmListener();
        mAmmSubscriptionControl.onEfwServiceRestarted(EXTNETWORK_SERVICE, mock(IBinder.class));
        verify(mAudioModeManagerMock, times(1))
                .registerOnEndPointStreamChangeListener(mOnEndPointStreamChangeListenerMock);
    }
}
