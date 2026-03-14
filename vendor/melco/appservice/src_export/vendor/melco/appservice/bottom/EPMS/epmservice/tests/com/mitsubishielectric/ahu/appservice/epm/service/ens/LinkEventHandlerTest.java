/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.defaultConstructorIn;
import static org.powermock.api.support.membermodification.MemberMatcher.method;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.net.LinkAddress;
import android.os.Binder;
import android.os.ParcelUuid;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IUsbInterfaceEventListener;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.ens.IEnsEventTaskCreator;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.linkmonitor.ILinkEventListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Executor;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({Executor.class, LinkEventHandler.class, ILinkEventListener.class, Binder.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class LinkEventHandlerTest {
    @Mock private IEnsEventTaskCreator mEnsEventTaskCreatorMock;
    @Mock private Executor mExecutorMock;
    @Mock private IAvbInterfaceUuidProvider mUsbInterfaceUuidProviderMock;

    @Mock private IUsbInterfaceEventListener mUsbInterfaceEventListener;

    private ILinkEventListener mUutLinkEventHandler;

    private final Map<EEnsEvent, Runnable> mEEnsEventToRunnableMap;

    public LinkEventHandlerTest() {
        /** Initialize list with associated EEnsEvents to Runnable mocks */
        final Map<EEnsEvent, Runnable> eEnsEventToRunnableList = new EnumMap<>(EEnsEvent.class);
        for (final EEnsEvent eEnsEvent : EEnsEvent.values()) {
            eEnsEventToRunnableList.put(eEnsEvent, mock(Runnable.class));
        }
        mEEnsEventToRunnableMap = Collections.unmodifiableMap(eEnsEventToRunnableList);
    }

    @Before
    public void setUp() {
        suppress(defaultConstructorIn(Binder.class));
        suppress(method(MLog.class, "i"));
        suppress(method(MLog.class, "v"));

        mUutLinkEventHandler =
                new LinkEventHandler(
                        mEnsEventTaskCreatorMock,
                        mExecutorMock,
                        mUsbInterfaceUuidProviderMock,
                        mUsbInterfaceEventListener);

        /** Setup {@link IEnsEventTaskCreator} mock according to associated list */
        for (final EEnsEvent eEnsEvent : mEEnsEventToRunnableMap.keySet()) {
            when(mEnsEventTaskCreatorMock.createUsbConnectionNotificationTask(eEnsEvent))
                    .thenReturn(mEEnsEventToRunnableMap.get(eEnsEvent));
        }
    }

    @Test(expected = NullPointerException.class)
    public void on_1st_null_parameter_constructor_must_throw_NullPointerException() {
        new LinkEventHandler(
                null, mExecutorMock, mUsbInterfaceUuidProviderMock, mUsbInterfaceEventListener);
    }

    @Test(expected = NullPointerException.class)
    public void on_2nd_null_parameter_constructor_must_throw_NullPointerException() {
        new LinkEventHandler(
                mEnsEventTaskCreatorMock,
                null,
                mUsbInterfaceUuidProviderMock,
                mUsbInterfaceEventListener);
    }

    @Test(expected = NullPointerException.class)
    public void on_3rd_null_parameter_constructor_must_throw_NullPointerException() {
        new LinkEventHandler(
                mEnsEventTaskCreatorMock, mExecutorMock, null, mUsbInterfaceEventListener);
    }

    @Test(expected = NullPointerException.class)
    public void on_4th_null_parameter_constructor_must_throw_NullPointerException() {
        new LinkEventHandler(
                mEnsEventTaskCreatorMock, mExecutorMock, mUsbInterfaceUuidProviderMock, null);
    }

    @Test
    public void onAddMonitoringTarget_must_just_successfully_executed() throws RemoteException {
        mUutLinkEventHandler.onAddMonitoringTarget(new ParcelUuid(UUID.randomUUID()));
    }

    @Test
    public void onAddUnknownInterface_must_just_successfully_executed() throws RemoteException {
        mUutLinkEventHandler.onAddUnknownInterface("");
    }

    @Test
    public void onChangeLinkStateUnknownInterface_must_just_successfully_executed_with_true_state()
            throws RemoteException {
        mUutLinkEventHandler.onChangeLinkStateUnknownInterface("", true);
    }

    @Test
    public void onChangeLinkStateUnknownInterface_must_just_successfully_executed_with_false_state()
            throws RemoteException {
        mUutLinkEventHandler.onChangeLinkStateUnknownInterface("", false);
    }

    @Test
    public void onIpAddrAttachUnknownInterface_must_just_successfully_executed()
            throws RemoteException {
        mUutLinkEventHandler.onIpAddrAttachUnknownInterface("", mock(LinkAddress.class));
    }

    @Test
    public void onIpAddrDetachUnknownInterface_must_just_successfully_executed()
            throws RemoteException {
        mUutLinkEventHandler.onIpAddrDetachUnknownInterface("", mock(LinkAddress.class));
    }

    @Test
    public void must_pass_to_executor_corresponding_task_and_call_usb_listener()
            throws RemoteException {
        final ParcelUuid givenUuid = new ParcelUuid(UUID.randomUUID());
        when(mUsbInterfaceUuidProviderMock.getEavbUuid()).thenReturn(Optional.of(givenUuid));

        final LinkEventHandler uutLinkEventHandler =
                new LinkEventHandler(
                        mEnsEventTaskCreatorMock,
                        mExecutorMock,
                        mUsbInterfaceUuidProviderMock,
                        mUsbInterfaceEventListener);

        for (final EEnsEvent eEnsEvent : EEnsEvent.values()) {
            final boolean ensEventBool = EEnsEvent.toBoolean(eEnsEvent);
            uutLinkEventHandler.onChangeLinkState(givenUuid, ensEventBool);
            verify(mExecutorMock).execute(mEEnsEventToRunnableMap.get(eEnsEvent));
            if (ensEventBool) {
                verify(mUsbInterfaceEventListener).onUsbConnected();
            } else {
                verify(mUsbInterfaceEventListener).onUsbDisconnected();
            }
        }
    }

    @Test
    public void onChangeLinkState_must_not_pass_to_executor_task_according_to_different_uuid()
            throws RemoteException {
        for (final EEnsEvent eEnsEvent : EEnsEvent.values()) {
            mUutLinkEventHandler.onChangeLinkState(
                    new ParcelUuid(UUID.randomUUID()), EEnsEvent.toBoolean(eEnsEvent));
            verifyNoInteractions(mExecutorMock);
        }
    }

    @Test
    public void onChangeLinkState_must_not_pass_to_executor_task_according_to_default_uuid()
            throws RemoteException {
        for (final EEnsEvent eEnsEvent : EEnsEvent.values()) {
            mUutLinkEventHandler.onChangeLinkState(
                    new ParcelUuid(new UUID(0, 0)), EEnsEvent.toBoolean(eEnsEvent));
            verifyNoInteractions(mExecutorMock);
        }
    }

    @Test
    public void onIpAddrAttach_must_just_successfully_executed() throws RemoteException {
        mUutLinkEventHandler.onIpAddrAttach(
                new ParcelUuid(UUID.randomUUID()), mock(LinkAddress.class));
    }

    @Test
    public void onIpAddrDetach_must_just_successfully_executed() throws RemoteException {
        mUutLinkEventHandler.onIpAddrDetach(
                new ParcelUuid(UUID.randomUUID()), mock(LinkAddress.class));
    }

    @Test
    public void onRemoveLinkMonitoringTarget_must_just_successfully_executed()
            throws RemoteException {
        mUutLinkEventHandler.onRemoveLinkMonitoringTarget(new ParcelUuid(UUID.randomUUID()));
    }

    @Test
    public void onRemoveUnknownInterface_must_just_successfully_executed() throws RemoteException {
        mUutLinkEventHandler.onRemoveUnknownInterface("");
    }
}
