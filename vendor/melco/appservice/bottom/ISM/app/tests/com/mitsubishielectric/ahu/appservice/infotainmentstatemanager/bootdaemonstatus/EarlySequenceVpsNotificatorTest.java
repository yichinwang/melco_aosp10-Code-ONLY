package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonstatus;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IBootDaemonStatusListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({MLog.class, IBootDaemonStatusListener.class, VehiclePowerServiceManager.class})
public class EarlySequenceVpsNotificatorTest {
    @Mock private VehiclePowerServiceManager mVehiclePowerServiceManagerMock;
    @Mock private IBootDaemonStatusListener mBootDaemonStatusListenerMock;

    private EarlySequenceVpsNotificator mEarlySequenceVpsNotificator;

    @Before
    public void setUp() {
        PowerMockito.mockStatic(MLog.class);
        mEarlySequenceVpsNotificator =
                new EarlySequenceVpsNotificator(
                        mVehiclePowerServiceManagerMock, mBootDaemonStatusListenerMock);
    }

    @Test(expected = NullPointerException.class)
    public void on_1st_null_parameter_constructor_must_throw_NullPointerException() {
        new EarlySequenceVpsNotificator(null, mBootDaemonStatusListenerMock);
    }

    @Test(expected = NullPointerException.class)
    public void on_2st_null_parameter_constructor_must_throw_NullPointerException() {
        new EarlySequenceVpsNotificator(mVehiclePowerServiceManagerMock, null);
    }

    @Test
    public void notifyIsmReady() throws RemoteException {
        mEarlySequenceVpsNotificator.notifyIsmReady();

        verify(mVehiclePowerServiceManagerMock).ismReady(mBootDaemonStatusListenerMock);
    }

    @Test
    public void notifyIsmReadyRemoteException() throws RemoteException {
        doThrow(RemoteException.class)
                .when(mVehiclePowerServiceManagerMock)
                .ismReady(mBootDaemonStatusListenerMock);

        mEarlySequenceVpsNotificator.notifyIsmReady();
    }

    @Test
    public void sendEarlyServicesForcedCompletionRequest() throws RemoteException {
        mEarlySequenceVpsNotificator.sendEarlyServicesForcedCompletionRequest();

        verify(mVehiclePowerServiceManagerMock).forcedCompletionEarlyServices();
    }

    @Test
    public void sendEarlyServicesForcedCompletionRequestRemoteException() throws RemoteException {
        doThrow(RemoteException.class)
                .when(mVehiclePowerServiceManagerMock)
                .forcedCompletionEarlyServices();

        mEarlySequenceVpsNotificator.sendEarlyServicesForcedCompletionRequest();
    }

    @Test
    public void ismReadyFalse() {
        mEarlySequenceVpsNotificator.fullHmiIsDisplayed();
    }

    @Test
    public void EarlyHmiFinishedTrue() throws RemoteException {
        mEarlySequenceVpsNotificator.notifyIsmReady();
        mEarlySequenceVpsNotificator.fullHmiIsDisplayed();

        verify(mVehiclePowerServiceManagerMock).requestEndEarlyHmi();

        mEarlySequenceVpsNotificator.fullHmiIsDisplayed();
    }

    @Test
    public void fullHmiIsDisplayed() throws RemoteException {
        mEarlySequenceVpsNotificator.notifyIsmReady();
        mEarlySequenceVpsNotificator.fullHmiIsDisplayed();

        verify(mVehiclePowerServiceManagerMock).requestEndEarlyHmi();
    }

    @Test
    public void fullHmiIsDisplayedRemoteException() throws RemoteException {
        doThrow(RemoteException.class).when(mVehiclePowerServiceManagerMock).requestEndEarlyHmi();

        mEarlySequenceVpsNotificator.notifyIsmReady();
        mEarlySequenceVpsNotificator.fullHmiIsDisplayed();

        verify(mVehiclePowerServiceManagerMock).requestEndEarlyHmi();
    }

    @Test
    public void blackScreenIsDisplayed() throws RemoteException {
        mEarlySequenceVpsNotificator.notifyIsmReady();
        mEarlySequenceVpsNotificator.blackScreenIsDisplayed();

        verify(mVehiclePowerServiceManagerMock).requestEndEarlyHmi();
    }

    @Test
    public void blackScreenIsDisplayedRemoteException() throws RemoteException {
        doThrow(RemoteException.class).when(mVehiclePowerServiceManagerMock).requestEndEarlyHmi();

        mEarlySequenceVpsNotificator.notifyIsmReady();
        mEarlySequenceVpsNotificator.blackScreenIsDisplayed();

        verify(mVehiclePowerServiceManagerMock).requestEndEarlyHmi();
    }

    @Test
    public void blackScreenDateAndTimeDisplayed() throws RemoteException {
        mEarlySequenceVpsNotificator.notifyIsmReady();
        mEarlySequenceVpsNotificator.blackScreenDateAndTimeDisplayed();

        verify(mVehiclePowerServiceManagerMock).requestEndEarlyHmi();
    }

    @Test
    public void blackScreenDateAndTimeDisplayedRemoteException() throws RemoteException {
        doThrow(RemoteException.class).when(mVehiclePowerServiceManagerMock).requestEndEarlyHmi();

        mEarlySequenceVpsNotificator.notifyIsmReady();
        mEarlySequenceVpsNotificator.blackScreenDateAndTimeDisplayed();

        verify(mVehiclePowerServiceManagerMock).requestEndEarlyHmi();
    }

    @Test
    public void disclaimerDisplayed() throws RemoteException {
        mEarlySequenceVpsNotificator.notifyIsmReady();
        mEarlySequenceVpsNotificator.disclaimerDisplayed();

        verify(mVehiclePowerServiceManagerMock).requestEndEarlyHmi();
    }

    @Test
    public void disclaimerDisplayedRemoteException() throws RemoteException {
        doThrow(RemoteException.class).when(mVehiclePowerServiceManagerMock).requestEndEarlyHmi();

        mEarlySequenceVpsNotificator.notifyIsmReady();
        mEarlySequenceVpsNotificator.disclaimerDisplayed();

        verify(mVehiclePowerServiceManagerMock).requestEndEarlyHmi();
    }
}
