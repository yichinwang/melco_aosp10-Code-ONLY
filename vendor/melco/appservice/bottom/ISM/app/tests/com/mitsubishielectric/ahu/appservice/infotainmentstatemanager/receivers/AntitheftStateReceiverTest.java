/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IAntitheftNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.io.InvalidObjectException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class AntitheftStateReceiverTest {
    @Mock private IAntitheftNotificationProcessor mIAnthitheftProcessor;

    @InjectMocks private AntitheftStateReceiver mAntitheftStateReceiver;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ConstructorNullArgument1() {
        new AntitheftStateReceiver(null);
    }

    @Test
    public void notifyProcessorOn() throws InvalidObjectException {
        byte[] commandOn =
                new byte[] {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1};
        mAntitheftStateReceiver.notifyProcessor(commandOn);
        mAntitheftStateReceiver.notifyProcessor(commandOn);
        verify(mIAnthitheftProcessor, times(1)).onAntitheftStateChanged(true);
    }

    @Test
    public void notifyProcessorOff() throws InvalidObjectException {
        byte[] commandOn =
                new byte[] {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1};
        byte[] commandOff =
                new byte[] {1, 1, 1, 1, 1, 1, 1, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1};
        mAntitheftStateReceiver.notifyProcessor(commandOn);
        mAntitheftStateReceiver.notifyProcessor(commandOff);
        verify(mIAnthitheftProcessor, times(1)).onAntitheftStateChanged(false);
    }

    @Test(expected = InvalidObjectException.class)
    public void getDataStateInvalid() throws InvalidObjectException {
        byte[] commandInvalid =
                new byte[] {1, 1, 1, 1, 1, 1, 1, 3, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1};
        mAntitheftStateReceiver.notifyProcessor(commandInvalid);
    }
}
