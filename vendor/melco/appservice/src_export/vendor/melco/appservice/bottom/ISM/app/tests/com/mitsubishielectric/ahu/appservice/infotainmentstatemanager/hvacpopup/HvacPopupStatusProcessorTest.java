/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hvacpopup;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.willAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EHvacPopupStatus;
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
public class HvacPopupStatusProcessorTest {
    @Mock IHvacPopupStatusProcessorListener mHvacPopupStatusListener1;

    @Mock IHvacPopupStatusProcessorListener mHvacPopupStatusListener2;

    List<IHvacPopupStatusProcessorListener> mListeners;

    HvacPopupStatusProcessor mHvacPopupStatusProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mListeners = new ArrayList<>();
        mListeners.add(mHvacPopupStatusListener1);
        mListeners.add(mHvacPopupStatusListener2);
        mHvacPopupStatusProcessor = new HvacPopupStatusProcessor(mListeners);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorWithNullListener() {
        mListeners.add(null);
        HvacPopupStatusProcessor processor = new HvacPopupStatusProcessor(mListeners);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullListenersList() {
        HvacPopupStatusProcessor processor = new HvacPopupStatusProcessor(null);
    }

    @Test
    public void onHvacPopupStatusChangedNewStatus() {

        mHvacPopupStatusProcessor.onHvacPopupStatusChanged(EHvacPopupStatus.SHOW);

        verify(mHvacPopupStatusListener1, times(1))
                .hvacPopupStatusNotification(EHvacPopupStatus.SHOW);
        verify(mHvacPopupStatusListener2, times(1))
                .hvacPopupStatusNotification(EHvacPopupStatus.SHOW);
    }

    @Test
    public void onHvacPopupStatusChangedOldStatus() {
        mHvacPopupStatusProcessor.onHvacPopupStatusChanged(EHvacPopupStatus.HIDE);

        verifyZeroInteractions(mHvacPopupStatusListener1);
        verifyZeroInteractions(mHvacPopupStatusListener2);
    }

    @Test
    public void exceptionInListenerNotification() {
        willAnswer(
                        invocation -> {
                            throw new Exception("Message");
                        })
                .given(mHvacPopupStatusListener1)
                .hvacPopupStatusNotification(any(EHvacPopupStatus.class));

        mHvacPopupStatusProcessor.onHvacPopupStatusChanged(EHvacPopupStatus.SHOW);
        verify(mHvacPopupStatusListener1, times(1))
                .hvacPopupStatusNotification(EHvacPopupStatus.SHOW);
        verify(mHvacPopupStatusListener2, times(1))
                .hvacPopupStatusNotification(EHvacPopupStatus.SHOW);
    }
}
