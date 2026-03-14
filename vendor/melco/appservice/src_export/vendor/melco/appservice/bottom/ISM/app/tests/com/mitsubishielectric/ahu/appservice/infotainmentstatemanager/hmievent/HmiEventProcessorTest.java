/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmievent;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PowerMockIgnore({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
})
@PrepareForTest({VehiclePowerServiceManager.class, MLog.class})
public class HmiEventProcessorTest {
    private IHmiEventListener mMockListener1 = mock(IHmiEventListener.class);
    private IHmiEventListener mMockListener2 = mock(IHmiEventListener.class);
    private VehiclePowerServiceManager mVehiclePowerServiceManagerMock =
            mock(VehiclePowerServiceManager.class);

    private List<IHmiEventListener> mListeners;
    private HmiEventProcessor mHmiEventProcessor;

    @Before
    public void setUp() {
        mockStatic(MLog.class);

        mListeners = new ArrayList<>();
        mListeners.add(mMockListener1);
        mListeners.add(mMockListener2);

        mHmiEventProcessor = new HmiEventProcessor(mListeners, mVehiclePowerServiceManagerMock);
    }

    @Test(expected = IllegalArgumentException.class)
    public void listenersContainNull() {
        mListeners.add(null);
        mHmiEventProcessor = new HmiEventProcessor(mListeners, mVehiclePowerServiceManagerMock);
    }

    @Test(expected = NullPointerException.class)
    public void vehiclePowerServiceManagerIsNull() {
        mHmiEventProcessor = new HmiEventProcessor(mListeners, null);
    }

    @Test(expected = NullPointerException.class)
    public void listenersListIsNull() {
        mHmiEventProcessor = new HmiEventProcessor(null, mVehiclePowerServiceManagerMock);
    }

    @Test
    public void notifySplashScreenDisplayEnd() throws RemoteException {
        mHmiEventProcessor.splashScreenDisplayEnd();
        verify(mVehiclePowerServiceManagerMock, times(1))
                .printMarker("ISM: splashScreenDisplayEnd");
        verify(mMockListener1, times(1)).splashScreenDisplayEnd();
        verify(mMockListener2, times(1)).splashScreenDisplayEnd();
    }

    @Test
    public void notifyStartupAnimationDisplayEnd() throws RemoteException {
        mHmiEventProcessor.startupAnimationDisplayEnd();
        verify(mVehiclePowerServiceManagerMock, times(1))
                .printMarker("ISM: startupAnimationDisplayEnd");
        verify(mMockListener1, times(1)).startupAnimationDisplayEnd();
        verify(mMockListener2, times(1)).startupAnimationDisplayEnd();
    }

    @Test
    public void notifyBlackScreenDisplayEnd() throws RemoteException {
        mHmiEventProcessor.blackScreenIsDisplayed();
        verify(mVehiclePowerServiceManagerMock, times(1)).printMarker("ISM: blackScreenDisplayed");
        verify(mMockListener1, times(1)).blackScreenIsDisplayed();
        verify(mMockListener2, times(1)).blackScreenIsDisplayed();
    }

    @Test
    public void notifyBlackScreenDateAndTimeDisplayed() throws RemoteException {
        mHmiEventProcessor.blackScreenDateAndTimeDisplayed();
        verify(mVehiclePowerServiceManagerMock, times(1))
                .printMarker("ISM: blackScreenDateAndTimeDisplayed");
        verify(mMockListener1, times(1)).blackScreenDateAndTimeDisplayed();
        verify(mMockListener2, times(1)).blackScreenDateAndTimeDisplayed();
    }

    @Test
    public void notifyScreenOffDisplayed() throws RemoteException {
        mHmiEventProcessor.screenOffDisplayed();
        verify(mVehiclePowerServiceManagerMock, times(1)).printMarker("ISM: screenOffDisplayed");
        verify(mMockListener1, times(1)).screenOffDisplayed();
        verify(mMockListener2, times(1)).screenOffDisplayed();
    }

    @Test
    public void notifyFullHmiDisplayEnd() throws RemoteException {
        mHmiEventProcessor.fullHmiIsDisplayed();
        verify(mVehiclePowerServiceManagerMock, times(1)).printMarker("ISM: fullHmiDisplayed");
        verify(mMockListener1, times(1)).fullHmiIsDisplayed();
        verify(mMockListener2, times(1)).fullHmiIsDisplayed();
    }

    @Test
    public void notifyReadyToDisplayFullHmi() throws RemoteException {
        mHmiEventProcessor.readyToDisplayFullHmi();
        verify(mVehiclePowerServiceManagerMock, times(1)).printMarker("ISM: readyToDisplayFullHmi");
        verify(mMockListener1, times(1)).readyToDisplayFullHmi();
        verify(mMockListener2, times(1)).readyToDisplayFullHmi();
    }

    @Test
    public void notifyShutdownScreenDisplayEnd() {
        mHmiEventProcessor.shutdownScreenDisplayEnd();
        verify(mMockListener1, times(1)).shutdownScreenDisplayEnd();
        verify(mMockListener2, times(1)).shutdownScreenDisplayEnd();
    }

    @Test
    public void notifyDisclaimerDisplayed() {
        mHmiEventProcessor.disclaimerDisplayed();
        verify(mMockListener1).disclaimerDisplayed();
        verify(mMockListener2).disclaimerDisplayed();
    }

    @Test
    public void printMarkerRemoteException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVehiclePowerServiceManagerMock)
                .printMarker(anyString());

        mHmiEventProcessor.disclaimerDisplayed();

        verify(mVehiclePowerServiceManagerMock).printMarker(anyString());
        verify(mMockListener1).disclaimerDisplayed();
        verify(mMockListener2).disclaimerDisplayed();
    }
}
