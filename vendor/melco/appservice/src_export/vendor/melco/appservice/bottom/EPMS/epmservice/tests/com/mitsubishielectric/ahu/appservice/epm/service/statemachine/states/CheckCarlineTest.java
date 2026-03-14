/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.vc.IVehicleDataProvider;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class CheckCarlineTest {
    @Mock private IEpmsStateMachine mIEpmsStateMachineMock;

    @Mock private IStartStopRequestHandler mStartStopRequestHandlerMock;

    @Mock private IVehicleDataProvider mIVehicleDataProviderMock;

    @InjectMocks private CheckCarline mCheckCarline;

    @Test(expected = NullPointerException.class)
    public void constructorWithNullProvider() {
        mCheckCarline =
                new CheckCarline(mIEpmsStateMachineMock, mStartStopRequestHandlerMock, null);
    }

    @Test
    public void onEnterVehicleModelGCherokee() {
        when(mIVehicleDataProviderMock.getVehicleModel()).thenReturn("G.Cherokee");

        mCheckCarline.onEnter();

        verify(mIEpmsStateMachineMock).transitionTo(ConnectToVps.class);
    }

    @Test
    public void onEnterVehicleModelDTYearEqual25() {
        when(mIVehicleDataProviderMock.getVehicleModel()).thenReturn("DT");
        when(mIVehicleDataProviderMock.getVehicleYear()).thenReturn((byte) 25);

        mCheckCarline.onEnter();

        verify(mIEpmsStateMachineMock).transitionTo(ConnectToVps.class);
    }

    @Test
    public void onEnterVehicleModelDTYearGreater25() {
        when(mIVehicleDataProviderMock.getVehicleModel()).thenReturn("DT");
        when(mIVehicleDataProviderMock.getVehicleYear()).thenReturn((byte) 33);

        mCheckCarline.onEnter();

        verify(mIEpmsStateMachineMock).transitionTo(ConnectToVps.class);
    }

    @Test
    public void onEnterVehicleModelInvalidYear() {
        when(mIVehicleDataProviderMock.getVehicleModel()).thenReturn("DT");
        when(mIVehicleDataProviderMock.getVehicleYear()).thenReturn((byte) 24);
        mCheckCarline.onEnter();

        verify(mIEpmsStateMachineMock).transitionTo(InvalidCarline.class);
    }

    @Test
    public void onEnterTransitionToInvalidCarline() {
        mCheckCarline.onEnter();

        verify(mIEpmsStateMachineMock).transitionTo(InvalidCarline.class);
    }
}
