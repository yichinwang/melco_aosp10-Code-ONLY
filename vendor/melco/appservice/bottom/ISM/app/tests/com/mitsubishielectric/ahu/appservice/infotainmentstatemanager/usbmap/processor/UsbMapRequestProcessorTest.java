/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.usbmap.processor;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EUsbMapUpdate;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Arrays;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class UsbMapRequestProcessorTest {

    private static final EUsbMapUpdate OLD_STATUS = EUsbMapUpdate.NOT_AVAILABLE;
    private static final EUsbMapUpdate NEW_STATUS = EUsbMapUpdate.AVAILABLE;

    private IUsbMapRequestStatusProcessorListener mListener1 =
            mock(IUsbMapRequestStatusProcessorListener.class);
    private IUsbMapRequestStatusProcessorListener mListener2 =
            mock(IUsbMapRequestStatusProcessorListener.class);

    private final List<IUsbMapRequestStatusProcessorListener> mListeners =
            Arrays.asList(mListener1, mListener2);

    private UsbMapRequestProcessor mProcessor;

    public UsbMapRequestProcessorTest() {
        mProcessor = new UsbMapRequestProcessor(mListeners);
    }

    @Before
    public void setUp() {
        mockStatic(MLog.class);
    }

    @Test(expected = NullPointerException.class)
    public void createInstanceWithNullArg0() {
        new UsbMapRequestProcessor(null);
    }

    @Test
    public void onUsbMapStatusRequestNotificationWithOldStatus() {
        mProcessor.onUsbMapStatusRequestNotification(OLD_STATUS);

        verifyZeroInteractions(mListener1, mListener2);
    }

    @Test
    public void onUsbMapStatusRequestNotificationWithNewStatus() {
        mProcessor.onUsbMapStatusRequestNotification(NEW_STATUS);

        verify(mListener1, times(1)).onUsbMapRequestStatusChanged(NEW_STATUS);
        verify(mListener2, times(1)).onUsbMapRequestStatusChanged(NEW_STATUS);
    }

    @Test
    public void onUsbMapStatusRequestNotificationSeveralTimes() {
        mProcessor.onUsbMapStatusRequestNotification(NEW_STATUS);
        mProcessor.onUsbMapStatusRequestNotification(OLD_STATUS);

        verify(mListener1, times(1)).onUsbMapRequestStatusChanged(NEW_STATUS);
        verify(mListener2, times(1)).onUsbMapRequestStatusChanged(NEW_STATUS);

        verify(mListener1, times(1)).onUsbMapRequestStatusChanged(OLD_STATUS);
        verify(mListener2, times(1)).onUsbMapRequestStatusChanged(OLD_STATUS);
    }

    @Test
    public void onAppStop() {
        mProcessor.onUsbMapStatusRequestNotification(NEW_STATUS);
        mProcessor.onAppStop();

        verify(mListener1).onUsbMapRequestStatusChanged(NEW_STATUS);
        verify(mListener2).onUsbMapRequestStatusChanged(NEW_STATUS);

        verify(mListener1).onUsbMapRequestStatusChanged(OLD_STATUS);
        verify(mListener2).onUsbMapRequestStatusChanged(OLD_STATUS);
    }

    @Test
    public void onAppStart() {
        mProcessor.onAppStart();

        verifyZeroInteractions(mListener1);
        verifyZeroInteractions(mListener2);
    }

    @Test
    public void onAppRestart() {
        mProcessor.onAppRestart();

        verifyZeroInteractions(mListener1);
        verifyZeroInteractions(mListener2);
    }

    @Test
    public void onAppResume() {
        mProcessor.onAppResume();

        verifyZeroInteractions(mListener1);
        verifyZeroInteractions(mListener2);
    }
}
