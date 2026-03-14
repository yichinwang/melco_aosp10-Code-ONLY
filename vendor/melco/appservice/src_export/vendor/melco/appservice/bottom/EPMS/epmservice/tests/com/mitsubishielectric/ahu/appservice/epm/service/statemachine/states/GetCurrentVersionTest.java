/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.method;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;
import com.mitsubishielectric.ahu.appservice.epm.service.diag.ISavedFwVersionSetter;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsFsmContext;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class GetCurrentVersionTest {
    @Mock private IEpmsStateMachine mIEpmsStateMachineMock;

    @Mock private IStartStopRequestHandler mStartStopRequestHandlerMock;

    @Mock private IEpmDaemonAdapter mEpmDaemonMock;

    @Mock private IEpmsFsmContext mContextMock;

    @Mock private ISavedFwVersionSetter mSavedFwVersionSetterMock;

    @InjectMocks private GetCurrentVersion mGetCurrentVersion;

    @Before
    public void setUp() {
        suppress(method(MLog.class, "i"));

        when(mIEpmsStateMachineMock.getContext()).thenReturn(mContextMock);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullDaemon() {
        mGetCurrentVersion =
                new GetCurrentVersion(
                        mIEpmsStateMachineMock,
                        mStartStopRequestHandlerMock,
                        null,
                        mSavedFwVersionSetterMock);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullSavedFwVersionSetter() {
        mGetCurrentVersion =
                new GetCurrentVersion(
                        mIEpmsStateMachineMock, mStartStopRequestHandlerMock, mEpmDaemonMock, null);
    }

    @Test
    public void onEnter() {
        mGetCurrentVersion.onEnter();

        verify(mEpmDaemonMock).requestVersion();
    }

    @Test
    public void onVersionRequestResultSetFwVersion() {
        final FwVersion fwVersion = new FwVersion();

        mGetCurrentVersion.onVersionRequestResult(fwVersion);

        verify(mSavedFwVersionSetterMock).setFwVersion(fwVersion);
    }

    @Test
    public void onVersionRequestResultNoErrorNormalOperation() {
        when(mContextMock.getUpdating()).thenReturn(false);
        when(mContextMock.getStartupResult()).thenReturn(EStartupResult.NO_ERROR_NORMAL_OPERATION);

        mGetCurrentVersion.onVersionRequestResult(new FwVersion());

        verify(mIEpmsStateMachineMock).transitionTo(StartDiagRead.class);
    }

    @Test
    public void onVersionRequestResultNoErrorUnderUpdate() {
        when(mContextMock.getUpdating()).thenReturn(false);
        when(mContextMock.getStartupResult()).thenReturn(EStartupResult.NO_ERROR_UNDER_UPDATE);

        mGetCurrentVersion.onVersionRequestResult(new FwVersion());

        verify(mIEpmsStateMachineMock).transitionTo(SwUpdate.class);
    }

    @Test
    public void onVersionRequestResultUpdatingTrue() {
        when(mContextMock.getUpdating()).thenReturn(true);

        mGetCurrentVersion.onVersionRequestResult(new FwVersion());

        verify(mIEpmsStateMachineMock).transitionTo(SwUpdate.class);
    }

    @Test
    public void onVersionRequestResultFirmwareOrConfigurationIsCorrupted() {
        when(mContextMock.getUpdating()).thenReturn(false);
        when(mContextMock.getStartupResult())
                .thenReturn(EStartupResult.FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED);

        mGetCurrentVersion.onVersionRequestResult(new FwVersion());

        verify(mIEpmsStateMachineMock).transitionTo(FirmwareOrConfigurationCorrupted.class);
    }
}
