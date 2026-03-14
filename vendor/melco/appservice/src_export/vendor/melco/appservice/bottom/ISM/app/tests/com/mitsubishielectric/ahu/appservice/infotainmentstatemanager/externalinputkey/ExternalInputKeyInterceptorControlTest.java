package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.externalinputkey;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.EXTERNAL_INPUT_KEY_SERVICE;
import static org.junit.Assert.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class ExternalInputKeyInterceptorControlTest {
    private static final String NOT_RELATED_SERVICE = "SomeServiceName";
    @Mock private IExternalInputKeyInterceptor mExternalInputKeyInterceptorMock;

    private ExternalInputKeyInterceptorControl mExtInKeyControl;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        mExtInKeyControl = new ExternalInputKeyInterceptorControl(mExternalInputKeyInterceptorMock);
    }

    @Test(expected = NullPointerException.class)
    public void externalInputKeyInterceptorIsNull() {
        mExtInKeyControl = new ExternalInputKeyInterceptorControl(null);
    }

    @Test
    public void activateKeyInterceptionDuringIdle() {
        mExtInKeyControl.onStateChanged(ESystemState.IDLE);
        verify(mExternalInputKeyInterceptorMock, times(1)).keyInterceptionOn();
    }

    @Test
    public void deactivateKeyInterceptionWhenSystemStateNotIdle() {
        for (ESystemState state : ESystemState.values()) {
            if (state != ESystemState.IDLE) {
                mExtInKeyControl.onStateChanged(state);
            }
        }
        verify(mExternalInputKeyInterceptorMock, times(ESystemState.values().length - 1))
                .keyInterceptionOff();
    }

    @Test
    public void onFwServiceRestartedInterceptionActive() {
        mExtInKeyControl.onStateChanged(ESystemState.IDLE);
        mExtInKeyControl.onFwServiceRestarted(EXTERNAL_INPUT_KEY_SERVICE, null);

        verify(mExternalInputKeyInterceptorMock, times(2)).keyInterceptionOn();
    }

    @Test
    public void onFwServiceRestartedInterceptionNotActive() {
        mExtInKeyControl.onStateChanged(ESystemState.FULL);
        mExtInKeyControl.onFwServiceRestarted(EXTERNAL_INPUT_KEY_SERVICE, null);

        verify(mExternalInputKeyInterceptorMock, times(1)).keyInterceptionOff();
    }

    @Test
    public void onFwServiceRestartedNotRelatedService() {
        mExtInKeyControl.onStateChanged(ESystemState.IDLE);
        mExtInKeyControl.onFwServiceRestarted(NOT_RELATED_SERVICE, null);

        verify(mExternalInputKeyInterceptorMock, times(1)).keyInterceptionOn();
    }
}
