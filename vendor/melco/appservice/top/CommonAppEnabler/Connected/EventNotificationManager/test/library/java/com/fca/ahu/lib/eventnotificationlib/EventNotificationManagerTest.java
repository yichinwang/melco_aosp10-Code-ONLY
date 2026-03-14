/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.eventnotificationlib;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import android.os.RemoteException;

import com.fca.ahu.lib.eventnotificationlib.EventNotificationManager;
import com.fca.uconnect.managers.IEventNotificationManager;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationserviceinterface.IFcaEventNotificationService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.Integer;
import java.util.Arrays;
import java.util.ArrayList;

@RunWith(PowerMockRunner.class)
public class EventNotificationManagerTest {

    private final int EVENT_CODE = 0;

    @Mock private IFcaEventNotificationService mIFcaEventNotificationServiceMock;

    private EventNotificationManager mEventNotificationManager;

    @Before
    public void setup() {
        mEventNotificationManager = new EventNotificationManager(mIFcaEventNotificationServiceMock);
    }

    @Test
    public void REF_14010_UT_001_constructorTest() {
        assertNotNull(new EventNotificationManager(mIFcaEventNotificationServiceMock));
    }

    @Test
    public void REF_14010_UT_002_set() throws Exception {
        when(mIFcaEventNotificationServiceMock.set(EVENT_CODE)).thenReturn(true);
        assertTrue(mEventNotificationManager.set(EVENT_CODE));
    }

    @Test
    public void REF_14010_UT_003_set_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaEventNotificationServiceMock).set(EVENT_CODE);
        assertFalse(mEventNotificationManager.set(EVENT_CODE));
    }

    @Test
    public void REF_14010_UT_004_remove() throws Exception {
        when(mIFcaEventNotificationServiceMock.remove(EVENT_CODE)).thenReturn(true);
        assertTrue(mEventNotificationManager.remove(EVENT_CODE));
    }

    @Test
    public void REF_14010_UT_005_remove_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaEventNotificationServiceMock).remove(EVENT_CODE);
        assertFalse(mEventNotificationManager.remove(EVENT_CODE));
    }

    @Test
    public void REF_14010_UT_006_getEvents() throws Exception {
        int[] providedEvents = {EVENT_CODE, EVENT_CODE, EVENT_CODE};

        when(mIFcaEventNotificationServiceMock.getEvents()).thenReturn(providedEvents);

        assertEquals(mEventNotificationManager.getEvents(), new ArrayList<Integer>(Arrays.asList((
                Arrays.stream(providedEvents).boxed().toArray(Integer[]::new)))));
    }

    @Test
    public void REF_14010_UT_007_getEvents_remoteException() throws Exception {
        doThrow(RemoteException.class).when(mIFcaEventNotificationServiceMock).getEvents();

        assertEquals(mEventNotificationManager.getEvents(),
                new ArrayList<Integer>(Arrays.asList(new Integer[0])));
    }

    @Test
    public void REF_14010_UT_008_getEvents_null() throws Exception {
        when(mIFcaEventNotificationServiceMock.getEvents()).thenReturn(null);

        assertEquals(mEventNotificationManager.getEvents(),
                new ArrayList<Integer>(Arrays.asList(new Integer[0])));
    }

    @Test
    public void REF_14010_UT_009_getManagerVersion() throws Exception {
        assertEquals(mEventNotificationManager.getManagerVersion(),
                IEventNotificationManager.version);
    }
}
