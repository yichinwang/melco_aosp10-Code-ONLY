/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheft.processor;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class AntitheftUserNotificationProcessorTest {
    @Mock private IAntitheftUserProcessorListener mMockListener1;

    @Mock private IAntitheftUserProcessorListener mMockListener2;

    private List<IAntitheftUserProcessorListener> mListeners;
    private AntitheftUserNotificationProcessor mAntitheftUserNotificationProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mListeners = new ArrayList<>();
        mListeners.add(mMockListener1);
        mListeners.add(mMockListener2);

        mAntitheftUserNotificationProcessor = new AntitheftUserNotificationProcessor(mListeners);
    }

    @Test(expected = IllegalArgumentException.class)
    public void listenersContainNull() {
        mListeners.add(null);
        mAntitheftUserNotificationProcessor = new AntitheftUserNotificationProcessor(mListeners);
    }

    @Test(expected = NullPointerException.class)
    public void listenersListIsNull() {
        mAntitheftUserNotificationProcessor = new AntitheftUserNotificationProcessor(null);
    }

    @Test
    public void onAntitheftUserNotification() {
        final boolean userStatus = false;
        final boolean antitheftStatus = true;
        doThrow(new RuntimeException("Error!"))
                .when(mMockListener1)
                .onAntitheftUserOnStateChanged(antitheftStatus, userStatus);
        mAntitheftUserNotificationProcessor.onAntitheftUserOnStateChanged(
                antitheftStatus, userStatus);
        verify(mMockListener1, times(1)).onAntitheftUserOnStateChanged(antitheftStatus, userStatus);
        verify(mMockListener2, times(1)).onAntitheftUserOnStateChanged(antitheftStatus, userStatus);
    }
}
