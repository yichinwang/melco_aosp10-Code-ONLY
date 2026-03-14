/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice;

import static org.junit.Assert.assertNotNull;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventsDispatcher.*;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FirmwareEventsManager;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.SystemLoadMonitor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.reflect.Whitebox;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Queue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@RunWith(PowerMockRunner.class)
@PrepareForTest(fullyQualifiedNames = {
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventsDispatcher*",
        "com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.SystemLoadMonitor",
        "com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FirmwareEventsManager",
        "android.os.Bundle",
        "android.content.ComponentName"})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class EventsDispatcherTest {

    private final String SERVICE_CONTEXT_FIELD_NAME = "mServiceContext";
    private final String EVENTS_QUEUE_FIELD_NAME = "mEventsQueue";
    private final String EXECUTOR_FIELD_NAME = "mEventsExecutionThreadPool";
    private final String PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice";
    private final String CLASS_NAME = "SystemLoadMonitor";
    private final String ANY_EVENT = "event";

    private final int SOME_HASH = 234;
    private final int DEFAULT_HASHCODE = 0;

    @Mock private Context mContextMock;
    @Mock private Intent mIntentMock;
    @Mock private ScheduledExecutorService mScheduledExecutorServiceMock;
    @Mock private SystemLoadMonitor mSystemLoadMonitorMock;
    @Mock private Bundle mBundleMock;
    @Mock private FirmwareEventsManager mFirmwareEventsManagerMock;
    @Mock private ComponentName mComponentNameMock;

    @Captor private ArgumentCaptor<Runnable> mRunnableCaptor;

    private EventsDispatcher mEventsDispatcherInstance;

    @Before
    public void setup() throws Exception {
        mockStatic(Executors.class);
        mockStatic(MLog.class);
        mockStatic(FirmwareEventsManager.class);

        when(FirmwareEventsManager.getInstance()).thenReturn(mFirmwareEventsManagerMock);

        whenNew(Intent.class).withNoArguments().thenReturn(mIntentMock);

        mEventsDispatcherInstance = EventsDispatcher.getInstance();

        // clear events queue
        Queue<IEventBroadcastCommand> eventsQueue = Whitebox.
                getInternalState(mEventsDispatcherInstance, EVENTS_QUEUE_FIELD_NAME);
        eventsQueue.clear();
    }

    private void addEventToTheQueue() {
        when(mFirmwareEventsManagerMock.isEventActive(anyString())).thenReturn(true);
        when(mBundleMock.hashCode()).thenReturn(SOME_HASH);
        mEventsDispatcherInstance.addAppToSubscribers(FirmwareEventsManager.SCREEN_EVENT,
                PACKAGE_NAME, CLASS_NAME);
        mEventsDispatcherInstance.sendBroadcast(FirmwareEventsManager.SCREEN_EVENT, mBundleMock);
    }

    private void verifyAddAppToSubscribersAdded(String packageName, String className) {
        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_SUBSCRIBERS_OBTAINED,
                (FirmwareEventsManager.TUTORIAL_REQUEST + " / " + packageName + ":" + className));
    }

    private void verifyAddAppToSubscribersNotAdded(String unknownEventName) {
        verifyStatic(MLog.class);
        MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_EVENT_UNKNOWN, unknownEventName);
        verifyStatic(MLog.class, never());
        MLog.i(eq(FcaEventNotificationServiceLog.FUNC_ID),
                eq(FcaEventNotificationServiceLog.LOG_ID_SUBSCRIBERS_OBTAINED), anyString());
    }

    @Test
    public void REF_28668_UT_001_getInstance() {
        assertNotNull(EventsDispatcher.getInstance());
    }

    @Test
    public void REF_28668_UT_002_terminateTest_executorNull() {
        Whitebox.setInternalState(EventsDispatcher.class, EXECUTOR_FIELD_NAME,
                (ScheduledExecutorService)null);
        mEventsDispatcherInstance.terminate();

        verify(mScheduledExecutorServiceMock, never()).shutdown();
    }

    @Test
    public void REF_28668_UT_003_initializeTest() {
        mockStatic(SystemLoadMonitor.class);
        when(SystemLoadMonitor.getInstance()).thenReturn(mSystemLoadMonitorMock);
        when(Executors.newSingleThreadScheduledExecutor()).thenReturn(
                mScheduledExecutorServiceMock);

        mEventsDispatcherInstance.initialize(mContextMock);
        verify(mScheduledExecutorServiceMock).scheduleAtFixedRate(any(),
                eq((long)EventsDispatcher.DELAY_OF_EVENT_BROADCASTING),
                eq((long)EventsDispatcher.DELAY_OF_EVENT_BROADCASTING), eq(TimeUnit.MILLISECONDS));
    }

    @Test
    public void REF_28668_UT_004_sendBroadcast() {
        addEventToTheQueue();

        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_EVENT_ADDED_INTO_QUEUE,
                SOME_HASH, CLASS_NAME);
    }

    @Test
    public void REF_28668_UT_005_EventsExecutionRunnableTest() {
        mockStatic(SystemLoadMonitor.class);
        when(SystemLoadMonitor.getInstance()).thenReturn(mSystemLoadMonitorMock);
        when(Executors.newSingleThreadScheduledExecutor()).thenReturn(
                mScheduledExecutorServiceMock);

        mEventsDispatcherInstance.initialize(mContextMock);

        verify(mScheduledExecutorServiceMock).scheduleAtFixedRate(mRunnableCaptor.capture(),
                eq((long)EventsDispatcher.DELAY_OF_EVENT_BROADCASTING),
                eq((long)EventsDispatcher.DELAY_OF_EVENT_BROADCASTING), eq(TimeUnit.MILLISECONDS));

        Runnable obj = mRunnableCaptor.getValue();

        // events are present but systemLoad is high
        addEventToTheQueue();

        when(mSystemLoadMonitorMock.isSystemLoadHigh()).thenReturn(true);
        obj.run();
        verifyStatic(MLog.class, never());
        MLog.i(eq(FcaEventNotificationServiceLog.FUNC_ID),
                eq(FcaEventNotificationServiceLog.LOG_ID_SENT_BROADCAST), anyInt());

        // events are present and systemLoad isn`t high
        when(mSystemLoadMonitorMock.isSystemLoadHigh()).thenReturn(false);
        obj.run();
        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_SENT_BROADCAST, SOME_HASH);

        // events queue list is empty
        mockStatic(MLog.class);  // reset a static mock
        obj.run();
        verifyStatic(MLog.class, never());
        MLog.i(eq(FcaEventNotificationServiceLog.FUNC_ID),
                eq(FcaEventNotificationServiceLog.LOG_ID_SENT_BROADCAST), anyInt());
    }

    @Test
    public void REF_28668_UT_006_addAppToSubscribers() {
        mEventsDispatcherInstance.addAppToSubscribers(FirmwareEventsManager.TUTORIAL_REQUEST,
                PACKAGE_NAME, CLASS_NAME);

        verifyAddAppToSubscribersAdded(PACKAGE_NAME, CLASS_NAME);
    }

    @Test
    public void REF_28668_UT_007_addAppToSubscribers_eventExist() {
        mEventsDispatcherInstance.addAppToSubscribers(FirmwareEventsManager.TUTORIAL_REQUEST,
                PACKAGE_NAME, CLASS_NAME);

        verifyAddAppToSubscribersAdded(PACKAGE_NAME, CLASS_NAME);
    }

    @Test
    public void REF_28668_UT_008_addAppToSubscribers_eventNotExist() {
        mEventsDispatcherInstance.addAppToSubscribers(ANY_EVENT,
                PACKAGE_NAME, CLASS_NAME);

        verifyAddAppToSubscribersNotAdded(ANY_EVENT);
    }

    @Test
    public void REF_28668_UT_009_removeAppFromSubscribers() {
        mEventsDispatcherInstance.removeAppFromSubscribers(PACKAGE_NAME);

        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_SUBSCRIBERS_REMOVED, PACKAGE_NAME);
    }

    @Test
    public void REF_28668_UT_010_sendBroadcast_withNullBundle() {
        when(mFirmwareEventsManagerMock.isEventActive(anyString())).thenReturn(true);

        mEventsDispatcherInstance.addAppToSubscribers(FirmwareEventsManager.SCREEN_EVENT,
                PACKAGE_NAME, CLASS_NAME);
        mEventsDispatcherInstance.sendBroadcast(FirmwareEventsManager.SCREEN_EVENT, null);

        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_EVENT_ADDED_INTO_QUEUE,
                DEFAULT_HASHCODE, CLASS_NAME);
    }

    @Test
    public void REF_28668_UT_011_sendBroadcast_eventNotAcrive() {
        when(mFirmwareEventsManagerMock.isEventActive(anyString())).thenReturn(false);

        mEventsDispatcherInstance.sendBroadcast(FirmwareEventsManager.SCREEN_EVENT, null);

        verifyStatic(MLog.class);
        MLog.d(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_EVENT_DEACTIVATED,
                FirmwareEventsManager.SCREEN_EVENT);
    }

    @Test
    public void REF_28668_UT_012_sendBroadcast_unknownEventName() {
        mEventsDispatcherInstance.sendBroadcast(ANY_EVENT, null);

        verifyStatic(MLog.class);
        MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_EVENT_UNKNOWN, ANY_EVENT);
    }

    @Test
    public void REF_28668_UT_013_startActivity() {
        Whitebox.setInternalState(mEventsDispatcherInstance,
                SERVICE_CONTEXT_FIELD_NAME, mContextMock);
        when(mIntentMock.resolveActivity(any())).thenReturn(mComponentNameMock);

        mEventsDispatcherInstance.addAppToSubscribers(FirmwareEventsManager.SCREEN_EVENT,
                PACKAGE_NAME, CLASS_NAME);
        mEventsDispatcherInstance.startActivity(FirmwareEventsManager.SCREEN_EVENT);

        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_SENT_START_ACTIVITY,
                PACKAGE_NAME + " : " + CLASS_NAME);
    }

    @Test
    public void REF_28668_UT_014_startActivity_acivityIsNull() {
        when(mIntentMock.resolveActivity(any())).thenReturn(null);

        mEventsDispatcherInstance.startActivity(FirmwareEventsManager.SCREEN_EVENT);

        verifyStatic(MLog.class);
        MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_UNRESOLVED_ACTIVITY, CLASS_NAME);
    }


    @Test
    public void REF_28668_UT_015_terminateTest() {
        Whitebox.setInternalState(EventsDispatcher.class, EXECUTOR_FIELD_NAME,
                mScheduledExecutorServiceMock);

        when(mScheduledExecutorServiceMock.isShutdown()).thenReturn(false);

        mEventsDispatcherInstance.terminate();

        verify(mScheduledExecutorServiceMock).shutdown();
    }

    @Test
    public void REF_28668_UT_016_terminateTest_executorAlreadyShutdown() {
        Whitebox.setInternalState(EventsDispatcher.class, EXECUTOR_FIELD_NAME,
                mScheduledExecutorServiceMock);
        when(mScheduledExecutorServiceMock.isShutdown()).thenReturn(true);

        mEventsDispatcherInstance.terminate();

        verify(mScheduledExecutorServiceMock, never()).shutdown();
    }

    @Test
    public void REF_28668_UT_017_startActivity_ServiceContextNull() {
        Whitebox.setInternalState(mEventsDispatcherInstance,
                SERVICE_CONTEXT_FIELD_NAME, (Context)null);

        mEventsDispatcherInstance.startActivity(FirmwareEventsManager.SCREEN_EVENT);

        verifyStatic(MLog.class);
        MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_UNRESOLVED_ACTIVITY, CLASS_NAME);
    }

    @Test
    public void REF_28668_UT_018_startActivity_otherEventName() {
        Whitebox.setInternalState(mEventsDispatcherInstance,
                SERVICE_CONTEXT_FIELD_NAME, (Context)null);

        mEventsDispatcherInstance.startActivity(ANY_EVENT);

        verifyStatic(MLog.class);
        MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_EVENT_UNKNOWN, ANY_EVENT);
    }

    @Test
    public void REF_28668_UT_019_clearPendingEventCommands() {
        addEventToTheQueue();

        mEventsDispatcherInstance.clearPendingEventCommands(FirmwareEventsManager.SCREEN_EVENT);
    }
}
