/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.radiooffdelay.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.RADIO_OFF_DELAY_MAX_VALUE;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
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
public class RadioOffDelayProcessorTest {
    @Mock private IRadioOffDelayProcessorListener mMockListener1;

    @Mock private IRadioOffDelayProcessorListener mMockListener2;

    private List<IRadioOffDelayProcessorListener> mListeners;
    private RadioOffDelayProcessor mRadioOffDelayProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mListeners = new ArrayList<>();
        mListeners.add(mMockListener1);
        mListeners.add(mMockListener2);

        mRadioOffDelayProcessor = new RadioOffDelayProcessor(mListeners);
    }

    @Test(expected = IllegalArgumentException.class)
    public void listenersContainNull() {
        mListeners.add(null);
        mRadioOffDelayProcessor = new RadioOffDelayProcessor(mListeners);
    }

    @Test(expected = NullPointerException.class)
    public void listenersListIsNull() {
        mRadioOffDelayProcessor = new RadioOffDelayProcessor(null);
    }

    @Test
    public void onRadioOffDelayNotification() {
        int value = RADIO_OFF_DELAY_MAX_VALUE;
        doThrow(new RuntimeException("Error!")).when(mMockListener1).onRadioOffDelayChanged(value);
        mRadioOffDelayProcessor.onRadioOffDelayNotification(value);
        verify(mMockListener1, times(1)).onRadioOffDelayChanged(value);
        verify(mMockListener2, times(1)).onRadioOffDelayChanged(value);
    }

    @Test
    public void radioOffDelayValueNotChanged() {
        mRadioOffDelayProcessor.onRadioOffDelayNotification(0);
        verifyZeroInteractions(mMockListener1);
        verifyZeroInteractions(mMockListener2);
    }
}
