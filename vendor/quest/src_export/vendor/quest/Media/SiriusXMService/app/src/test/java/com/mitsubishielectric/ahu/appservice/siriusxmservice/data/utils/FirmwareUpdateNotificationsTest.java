/*
 * @file      FirmwareUpdateNotificationsTest.java
 * @brief     SiriusXM testing class file for FirmwareUpdateNotifications.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Chandrima K P
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.os.Handler;
import android.os.Message;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
        Message.class,
        Handler.class,
        FirmwareUpdateNotifications.class})
@PowerMockListener(AnnotationEnabler.class)
public class FirmwareUpdateNotificationsTest {
    @Mock
    Handler mDiagnosticHandler;
    @InjectMocks
    FirmwareUpdateNotifications firmwareUpdateNotifications;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

    }

    @Test
    public void testOnProgressUpdate() throws Exception {
        TestUtils.setFieldValue("mDiagnosticHandler", firmwareUpdateNotifications, mDiagnosticHandler);
        Message message = mock(Message.class);
        int progress = 0;
        when(mDiagnosticHandler.obtainMessage(
                SiriusxmConstants.AIDL_NOTIFY_FW_UP_PROGRESS,progress)).thenReturn(message);
        firmwareUpdateNotifications.onProgressUpdate(0);
    }

    @Test
    public void testOnStatusUpdate() throws Exception {
        TestUtils.setFieldValue("mDiagnosticHandler", firmwareUpdateNotifications, mDiagnosticHandler);
        Message message = mock(Message.class);
        int status = 0;
        when(mDiagnosticHandler.obtainMessage(
                SiriusxmConstants.AIDL_NOTIFY_FW_UP_PROGRESS,status)).thenReturn(message);
        firmwareUpdateNotifications.onStatusUpdate(0);
    }

}

