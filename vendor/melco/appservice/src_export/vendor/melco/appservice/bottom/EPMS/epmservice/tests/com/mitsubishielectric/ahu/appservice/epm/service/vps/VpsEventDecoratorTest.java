package com.mitsubishielectric.ahu.appservice.epm.service.vps;

import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IVpsEventListener;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({IVpsEventListener.class, IVehiclePowerService.class})
public class VpsEventDecoratorTest {
    @Mock private IVpsEventListener mVpsEventListenerMock;

    @Mock private IVehiclePowerService mVehiclePowerServiceMock;

    private VpsEventDecorator mVpsEventDecorator;

    @Before
    public void setUp() {
        mVpsEventDecorator = new VpsEventDecorator(mVpsEventListenerMock, mVehiclePowerServiceMock);
    }

    @Test(expected = NullPointerException.class)
    public void on1stNullParameterConstructorMustThrowNullPointerException() {
        new VpsEventDecorator(null, mVehiclePowerServiceMock);
    }

    @Test(expected = NullPointerException.class)
    public void on2stNullParameterConstructorMustThrowNullPointerException() {
        new VpsEventDecorator(mVpsEventListenerMock, null);
    }

    @Test
    public void onAppRestart() {
        mVpsEventDecorator.onAppRestart();

        verify(mVpsEventListenerMock).onAppRestart();
        verify(mVehiclePowerServiceMock).notifyRestartComplete();
    }

    @Test
    public void onAppResume() {
        mVpsEventDecorator.onAppResume();

        verify(mVpsEventListenerMock).onAppResume();
        verify(mVehiclePowerServiceMock).notifyResumeComplete();
    }

    @Test
    public void onAppStart() {
        mVpsEventDecorator.onAppStart();

        verify(mVpsEventListenerMock).onAppStart();
        verify(mVehiclePowerServiceMock).notifyStartComplete();
    }

    @Test
    public void onAppStop() {
        mVpsEventDecorator.onAppStop();

        verify(mVpsEventListenerMock).onAppStop();
        verify(mVehiclePowerServiceMock).notifyStopComplete();
    }
}
