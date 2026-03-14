/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters;

import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.FCA_ACCOUNT_EDIT_PROFILE;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.FCA_ACCOUNT_GET_STARTED_COMPLETE;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.FCA_ACCOUNT_LOCAL_PROFILE_COMPLETE;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.TUTORIAL_REQUEST;
import static com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants.OperationStatus.CLOUD_ACCOUNT_DATA_LOADED;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.os.Binder;
import android.os.RemoteException;

import com.fca.uconnect.managers.IEventNotificationManager;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.EventsDispatcher;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FcaEventNotificationServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FirmwareEventsManager;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.PersonalAccountAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountEventNotificationInterface;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants.OperationStatus;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, Binder.class, EventsDispatcher.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class PersonalAccountAdapterTest {

    @Mock private IPersonalAccountListenerService mIPersonalAccountListenerServiceMock;
    @Mock private IPersonalAccountEventNotificationInterface
            mIPersonalAccountEventNotificationInterfaceMock;
    @Mock private EventsDispatcher mEventsDispatcherMock;

    @Captor private ArgumentCaptor<IPersonalAccountListener> mIPersonalAccountListenerCaptor;

    private PersonalAccountAdapter mPersonalAccountAdapterInstance;

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mockStatic(MLog.class);

        mPersonalAccountAdapterInstance = PersonalAccountAdapter.getInstance();
    }

    @Test
    public void REF_13813_UT_001_PersonalAccountAdapter_getInstance() {
        assertNotNull(PersonalAccountAdapter.getInstance());
    }

    @Test
    public void REF_13813_UT_002_PersonalAccountAdapter_initializeConnection() throws Exception {
        when(mIPersonalAccountListenerServiceMock.registerEventNotificationInterface()).thenReturn(
                mIPersonalAccountEventNotificationInterfaceMock);

        assertTrue(mPersonalAccountAdapterInstance.initializeConnection(
                mIPersonalAccountListenerServiceMock));
        verify(mIPersonalAccountListenerServiceMock).registerCallBack(any());

        // coverage when adapter already init
        reset(mIPersonalAccountListenerServiceMock);
        assertTrue(mPersonalAccountAdapterInstance.initializeConnection(
                mIPersonalAccountListenerServiceMock));
        verify(mIPersonalAccountListenerServiceMock).registerCallBack(any());
        verify(mIPersonalAccountListenerServiceMock).unregisterCallback(any());
    }

    @Test
    public void REF_13813_UT_003_PersonalAccountAdapter_initializeConnection_throwRemoteException()
            throws Exception {
        when(mIPersonalAccountListenerServiceMock.registerEventNotificationInterface()).thenReturn(
                mIPersonalAccountEventNotificationInterfaceMock);
        doThrow(RemoteException.class).when(
                mIPersonalAccountListenerServiceMock).registerCallBack(any());

        assertFalse(mPersonalAccountAdapterInstance.initializeConnection(
                mIPersonalAccountListenerServiceMock));
        verifyStatic(MLog.class);
        MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_PERSONAL_ACC_EXCEPTION_REG_CALLBACKS);
    }

    @Test
    public void REF_13813_UT_004_PersonalAccountAdapter_terminateConnection() throws Exception {
        when(mIPersonalAccountListenerServiceMock.registerEventNotificationInterface()).thenReturn(
                mIPersonalAccountEventNotificationInterfaceMock);
        mPersonalAccountAdapterInstance.initializeConnection(mIPersonalAccountListenerServiceMock);

        assertTrue(mPersonalAccountAdapterInstance.terminateConnection());
        verify(mIPersonalAccountListenerServiceMock).unregisterCallback(any());

        // coverage when adapter uninit
        reset(mIPersonalAccountListenerServiceMock);
        assertTrue(mPersonalAccountAdapterInstance.terminateConnection());
        verify(mIPersonalAccountListenerServiceMock, never()).unregisterCallback(any());
    }

    @Test
    public void REF_13813_UT_005_PersonalAccountAdapter_terminateConnection_throwRemoteException()
            throws Exception {
        when(mIPersonalAccountListenerServiceMock.registerEventNotificationInterface()).thenReturn(
                mIPersonalAccountEventNotificationInterfaceMock);
        mPersonalAccountAdapterInstance.initializeConnection(mIPersonalAccountListenerServiceMock);
        doThrow(RemoteException.class).when(mIPersonalAccountListenerServiceMock).
                unregisterCallback(any());

        assertTrue(mPersonalAccountAdapterInstance.terminateConnection());
        verifyStatic(MLog.class);
        MLog.w(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_PERSONAL_ACC_EXCEPTION_UNREG_CALLBACKS);
    }

    @Test
    public void REF_13813_UT_006_PersonalAccountAdapter_set_success() throws Exception {
        when(mIPersonalAccountListenerServiceMock.registerEventNotificationInterface()).thenReturn(
                mIPersonalAccountEventNotificationInterfaceMock);
        mPersonalAccountAdapterInstance.initializeConnection(mIPersonalAccountListenerServiceMock);

        when(mIPersonalAccountEventNotificationInterfaceMock.setEvent(
                IEventNotificationManager.EVENT_CPA_CONNECTED)).thenReturn(OperationStatus.SUCCESS);

        assertTrue(mPersonalAccountAdapterInstance.set(
                IEventNotificationManager.EVENT_CPA_CONNECTED));
    }

    @Test
    public void REF_13813_UT_007_PersonalAccountAdapter_set_throwRemoteException()
            throws Exception {
        when(mIPersonalAccountListenerServiceMock.registerEventNotificationInterface()).thenReturn(
                mIPersonalAccountEventNotificationInterfaceMock);
        mPersonalAccountAdapterInstance.initializeConnection(mIPersonalAccountListenerServiceMock);

        doThrow(RemoteException.class).when(mIPersonalAccountEventNotificationInterfaceMock).
                setEvent(IEventNotificationManager.EVENT_CPA_CONNECTED);

        assertFalse(mPersonalAccountAdapterInstance.set(
                IEventNotificationManager.EVENT_CPA_CONNECTED));

        verifyStatic(MLog.class);
        MLog.w(eq(FcaEventNotificationServiceLog.FUNC_ID),
                eq(FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION),
                anyString());
    }

    @Test
    public void REF_13813_UT_008_PersonalAccountAdapter_set_adapterNotInit() throws Exception {
        mPersonalAccountAdapterInstance.terminateConnection();

        assertFalse(mPersonalAccountAdapterInstance.set(
                IEventNotificationManager.EVENT_CPA_CONNECTED));
    }

    @Test
    public void REF_13813_UT_009_PersonalAccountAdapter_remove_success() throws Exception {
        when(mIPersonalAccountListenerServiceMock.registerEventNotificationInterface()).thenReturn(
                mIPersonalAccountEventNotificationInterfaceMock);
        mPersonalAccountAdapterInstance.initializeConnection(mIPersonalAccountListenerServiceMock);

        when(mIPersonalAccountEventNotificationInterfaceMock.removeEvent(
                IEventNotificationManager.EVENT_CPA_CONNECTED)).thenReturn(OperationStatus.SUCCESS);

        assertTrue(mPersonalAccountAdapterInstance.remove(
                IEventNotificationManager.EVENT_CPA_CONNECTED));
    }

    @Test
    public void REF_13813_UT_010_PersonalAccountAdapter_remove_throwRemoteException()
            throws Exception {
        when(mIPersonalAccountListenerServiceMock.registerEventNotificationInterface()).thenReturn(
                mIPersonalAccountEventNotificationInterfaceMock);
        mPersonalAccountAdapterInstance.initializeConnection(mIPersonalAccountListenerServiceMock);

        doThrow(RemoteException.class).when(mIPersonalAccountEventNotificationInterfaceMock).
                removeEvent(IEventNotificationManager.EVENT_CPA_CONNECTED);

        assertFalse(mPersonalAccountAdapterInstance.remove(
                IEventNotificationManager.EVENT_CPA_CONNECTED));

        verifyStatic(MLog.class);
        MLog.w(eq(FcaEventNotificationServiceLog.FUNC_ID),
                eq(FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION),
                anyString());
    }

    @Test
    public void REF_13813_UT_011_PersonalAccountAdapter_remove_adapterNotInit() throws Exception {
        mPersonalAccountAdapterInstance.terminateConnection();

        assertFalse(mPersonalAccountAdapterInstance.remove(
                IEventNotificationManager.EVENT_CPA_CONNECTED));
    }

    @Test
    public void REF_13813_UT_012_PersonalAccountAdapter_getEvents_success() throws Exception {
        when(mIPersonalAccountListenerServiceMock.registerEventNotificationInterface()).thenReturn(
                mIPersonalAccountEventNotificationInterfaceMock);
        mPersonalAccountAdapterInstance.initializeConnection(mIPersonalAccountListenerServiceMock);

        int[] arrayEvents = {IEventNotificationManager.EVENT_TUTORIALS_COMPLETE,
                IEventNotificationManager.EVENT_CPA_CONNECTED};
        when(mIPersonalAccountEventNotificationInterfaceMock.getEvents()).thenReturn(arrayEvents);

        assertArrayEquals(mPersonalAccountAdapterInstance.getEvents(), arrayEvents);
    }

    @Test
    public void REF_13813_UT_013_PersonalAccountAdapter_getEvents_throwRemoteException()
            throws Exception {
        when(mIPersonalAccountListenerServiceMock.registerEventNotificationInterface()).thenReturn(
                mIPersonalAccountEventNotificationInterfaceMock);
        mPersonalAccountAdapterInstance.initializeConnection(mIPersonalAccountListenerServiceMock);

        doThrow(RemoteException.class).when(mIPersonalAccountEventNotificationInterfaceMock).
                getEvents();

        assertArrayEquals(mPersonalAccountAdapterInstance.getEvents(), new int[0]);

        verifyStatic(MLog.class);
        MLog.w(eq(FcaEventNotificationServiceLog.FUNC_ID),
                eq(FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION),
                anyString());
    }

    @Test
    public void REF_13813_UT_014_PersonalAccountAdapter_getEvents_adapterNotInit()
            throws Exception {
        mPersonalAccountAdapterInstance.terminateConnection();

        assertArrayEquals(mPersonalAccountAdapterInstance.getEvents(), new int[0]);
    }

    @Test
    public void REF_13813_UT_015_PersonalAccountAdapter_notifyPersonalAccountChange()
            throws Exception {
        when(mIPersonalAccountListenerServiceMock.registerEventNotificationInterface()).thenReturn(
                mIPersonalAccountEventNotificationInterfaceMock);
        mPersonalAccountAdapterInstance.initializeConnection(mIPersonalAccountListenerServiceMock);
        verify(mIPersonalAccountListenerServiceMock).registerCallBack(
                mIPersonalAccountListenerCaptor.capture());

        IPersonalAccountListener callback = mIPersonalAccountListenerCaptor.getValue();

        mockStatic(EventsDispatcher.class);
        when(EventsDispatcher.getInstance()).thenReturn(mEventsDispatcherMock);

        callback.notifyPersonalAccountChange(TUTORIAL_REQUEST);
        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID,
                FcaEventNotificationServiceLog.LOG_ID_EVENT, TUTORIAL_REQUEST);
        verify(mEventsDispatcherMock).startActivity(FirmwareEventsManager.TUTORIAL_REQUEST);

        callback.notifyPersonalAccountChange(FCA_ACCOUNT_LOCAL_PROFILE_COMPLETE);
        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID, FcaEventNotificationServiceLog.LOG_ID_EVENT,
                FCA_ACCOUNT_LOCAL_PROFILE_COMPLETE);
        verify(mEventsDispatcherMock).startActivity(FirmwareEventsManager.CPA_NEW_LOGIN);

        callback.notifyPersonalAccountChange(FCA_ACCOUNT_EDIT_PROFILE);
        verifyStatic(MLog.class);
        MLog.i(FcaEventNotificationServiceLog.FUNC_ID, FcaEventNotificationServiceLog.LOG_ID_EVENT,
                FCA_ACCOUNT_EDIT_PROFILE);
        verify(mEventsDispatcherMock).startActivity(FirmwareEventsManager.CPA_EDIT_LOGIN);

        // coverage of the default case
        callback.notifyPersonalAccountChange(CLOUD_ACCOUNT_DATA_LOADED);
    }
}
