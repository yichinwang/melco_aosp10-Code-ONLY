package com.mitsubishielectric.ahu.app.engmode.domain.model.siriusxm;

import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.engmode.common.components.EngModeProperty;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeDetailModel;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModePropertyPool;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.AntennaStatusInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.EngModeInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagnosticInterface;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ModuleVersionInfo;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmServiceInterfaceManager.class})
public class SiriusxmServiceInterfaceManagerTest {

    /**
     * variable to store object of ConnectivityInterfaceServiceManager
     */
    @InjectMocks
    SiriusxmServiceInterfaceManager mSiriusxmServiceInterfaceManager;

    /**
     * variable to store object of ISiriusxmDiagnosticInterface
     */
    @Mock ISiriusxmDiagnosticInterface mSiriusxmDiagInterface;

    /**
     * variable to store mock object of Context
     */
    @Mock
    Context mContext;

    /**
     * variable to store mock object of EngModeDetailModel
     */
    @Mock
    EngModeDetailModel mEngModeDetailModel;

    /**
     * variable to store mock object of EngModePropertyPool
     */
    @Mock
    EngModePropertyPool mEngModePropertyPool;

    /**
     * variable to store mock object of EngModeProperty
     */
    @Mock
    EngModeProperty mChangedEngModeId;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @After
    public void tearDown() {
    }

    @Test
    public void getInstance() {
        Assert.assertNotNull(mSiriusxmServiceInterfaceManager.getInstance());
    }

    @Test
    public void test_bindSiriusxmService() {
        mSiriusxmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        mSiriusxmServiceInterfaceManager.bindSiriusxmService(mContext);
    }

    @Test
    public void test_sendIvsmResetRequest() throws RemoteException {
        mSiriusxmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        try {
            Field field = mSiriusxmServiceInterfaceManager.getClass()
                    .getDeclaredField("mSiriusxmDiagInterface");
            field.setAccessible(true);
            field.set(mSiriusxmServiceInterfaceManager, mSiriusxmDiagInterface);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mSiriusxmServiceInterfaceManager.sendIvsmResetRequest(mEngModeDetailModel);
        verify(mSiriusxmDiagInterface, Mockito.times(1))
                .resetIvsm();
    }

    @Test
    public void test_sendBaselineResetRequest() throws RemoteException {
        mSiriusxmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        try {
            Field field = mSiriusxmServiceInterfaceManager.getClass()
                    .getDeclaredField("mSiriusxmDiagInterface");
            field.setAccessible(true);
            field.set(mSiriusxmServiceInterfaceManager, mSiriusxmDiagInterface);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mSiriusxmServiceInterfaceManager.sendBaselineResetRequest(mEngModeDetailModel);
        verify(mSiriusxmDiagInterface, Mockito.times(1))
                .baselineReset();
    }

    @Test
    public void test_setUartConnectionStatus() throws RemoteException {
        mSiriusxmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        try {
            Field field = mSiriusxmServiceInterfaceManager.getClass()
                    .getDeclaredField("mSiriusxmDiagInterface");
            field.setAccessible(true);
            field.set(mSiriusxmServiceInterfaceManager, mSiriusxmDiagInterface);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }        mSiriusxmServiceInterfaceManager.setUartConnectionStatus(true);
        verify(mSiriusxmDiagInterface, Mockito.times(1))
                .setUartConnectionEnabled(true);
    }

    @Test
    public void test_getUartConnectionStatusFromService() throws RemoteException {
        mSiriusxmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        try {
            Field field = mSiriusxmServiceInterfaceManager.getClass()
                    .getDeclaredField("mSiriusxmDiagInterface");
            field.setAccessible(true);
            field.set(mSiriusxmServiceInterfaceManager, mSiriusxmDiagInterface);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mSiriusxmServiceInterfaceManager.getUartConnectionStatusFromService();
        verify(mSiriusxmDiagInterface, Mockito.times(1))
                .getUartConnectionEnabled();
    }

    @Test
    public void test_getUartConnectionStatus() {
        Assert.assertNotNull(mSiriusxmDiagInterface);
        mSiriusxmServiceInterfaceManager.getUartConnectionStatus();
    }

    @Test(expected = NullPointerException.class)
    public void test_onNotifyEngModeParamsUpdate() throws RemoteException {
        mSiriusxmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        try {
            Field field = mSiriusxmServiceInterfaceManager.getClass()
                    .getDeclaredField("mSiriusxmDiagInterface");
            field.setAccessible(true);
            field.set(mSiriusxmServiceInterfaceManager, mSiriusxmDiagInterface);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        EngModeInfo engModeInfo = new EngModeInfo();
        mSiriusxmServiceInterfaceManager.onNotifyEngModeParamsUpdate(engModeInfo);
    }

    @Test
    public void test_onNotifyBaselineResetComplete() throws RemoteException {
        Assert.assertNotNull(mEngModeDetailModel);
        mSiriusxmServiceInterfaceManager.onNotifyBaselineResetComplete(true);
        verify(mEngModeDetailModel, Mockito.times(1))
                .notifyBaselineResetComplete(true);
    }

    @Test
    public void test_onNotifyResetIvsm() throws RemoteException {
        Assert.assertNotNull(mEngModeDetailModel);
        mSiriusxmServiceInterfaceManager.onNotifyResetIvsm(true);
        verify(mEngModeDetailModel, Mockito.times(1))
                .notifyResetIvsm(true);
    }

    @Test
    public void test_onNotifyUartConnectionEnabled() throws RemoteException {
        mSiriusxmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        try {
            Field field = mSiriusxmServiceInterfaceManager.getClass()
                    .getDeclaredField("mSiriusxmDiagInterface");
            field.setAccessible(true);
            field.set(mSiriusxmServiceInterfaceManager, mSiriusxmDiagInterface);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        mSiriusxmServiceInterfaceManager.onNotifyUartConnectionEnabled(true);
    }

    @Test
    public void test_unBindSiriusxmService() {
        mSiriusxmServiceInterfaceManager.unBindSiriusxmService(mContext);
    }

    /*
     * Method to test getModuleVersionInfo()
     */
    @Test
    public void test_getModuleVersionInfo() {
        mSiriusxmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        try {
            Field field = mSiriusxmServiceInterfaceManager.getClass()
                    .getDeclaredField("mSiriusxmDiagInterface");
            field.setAccessible(true);
            field.set(mSiriusxmServiceInterfaceManager, mSiriusxmDiagInterface);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        try {
            when(mSiriusxmDiagInterface.getModuleVersionInfo()).thenReturn(Mockito.mock(ModuleVersionInfo.class));
            Assert.assertNotNull(mSiriusxmServiceInterfaceManager.getModuleVersionInfo());
            verify(mSiriusxmDiagInterface, Mockito.times(1)).getModuleVersionInfo();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /*
     * Method to test getAntennaConnStatus()
     */
    @Test
    public void test_getAntennaConnStatus_NORMAL() {
        String result = null;
        mSiriusxmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        Whitebox.setInternalState(mSiriusxmServiceInterfaceManager, "mSiriusxmDiagInterface",
                mSiriusxmDiagInterface);
        AntennaStatusInfo antennaStatusInfo = new AntennaStatusInfo();
        antennaStatusInfo.setAntennaStatus(EngModeHmiConstants.RadioAntennaStatus.ANTENNA_STATUS_NORMAL);
        try {
            when(mSiriusxmDiagInterface.getAntennaStatusInfo()).thenReturn(antennaStatusInfo);
            result = mSiriusxmServiceInterfaceManager.getAntennaConnStatus();
            verify(mSiriusxmDiagInterface, Mockito.times(1)).getAntennaStatusInfo();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        Assert.assertNotNull(result);
        Assert.assertEquals(result, EngModeHmiConstants.AntennaStatus.ANTENNA_STATUS_NORMAL);


    }

    /*
     * Method to test getAntennaConnStatus()
     */
    @Test
    public void test_getAntennaConnStatus_OPEN() {
        String result = null;
        mSiriusxmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        Whitebox.setInternalState(mSiriusxmServiceInterfaceManager, "mSiriusxmDiagInterface",
                mSiriusxmDiagInterface);
        AntennaStatusInfo antennaStatusInfo = new AntennaStatusInfo();
        antennaStatusInfo.setAntennaStatus(EngModeHmiConstants.RadioAntennaStatus.ANTENNA_STATUS_OPEN);
        try {
            when(mSiriusxmDiagInterface.getAntennaStatusInfo()).thenReturn(antennaStatusInfo);
            result = mSiriusxmServiceInterfaceManager.getAntennaConnStatus();
            verify(mSiriusxmDiagInterface, Mockito.times(1)).getAntennaStatusInfo();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        Assert.assertNotNull(result);
        Assert.assertEquals(result, EngModeHmiConstants.AntennaStatus.ANTENNA_STATUS_OPEN);
    }

    /*
     * Method to test getAntennaConnStatus()
     */
    @Test
    public void test_getAntennaConnStatus_SHORT_GROUND() {
        String result = null;
        mSiriusxmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        Whitebox.setInternalState(mSiriusxmServiceInterfaceManager, "mSiriusxmDiagInterface",
                mSiriusxmDiagInterface);
        AntennaStatusInfo antennaStatusInfo = new AntennaStatusInfo();
        antennaStatusInfo.setAntennaStatus(EngModeHmiConstants.RadioAntennaStatus.ANTENNA_STATUS_SHORT_GROUND);
        try {
            when(mSiriusxmDiagInterface.getAntennaStatusInfo()).thenReturn(antennaStatusInfo);
            result = mSiriusxmServiceInterfaceManager.getAntennaConnStatus();
            verify(mSiriusxmDiagInterface, Mockito.times(1)).getAntennaStatusInfo();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        Assert.assertNotNull(result);
        Assert.assertEquals(result, EngModeHmiConstants.AntennaStatus.ANTENNA_STATUS_SHORT_GROUND);
    }

    /*
     * Method to test getAntennaConnStatus()
     */
    @Test
    public void test_getAntennaConnStatus_SHORT_BATTERY() {
        String result = null;
        mSiriusxmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        Whitebox.setInternalState(mSiriusxmServiceInterfaceManager, "mSiriusxmDiagInterface",
                mSiriusxmDiagInterface);
        AntennaStatusInfo antennaStatusInfo = new AntennaStatusInfo();
        antennaStatusInfo.setAntennaStatus(EngModeHmiConstants.RadioAntennaStatus.ANTENNA_STATUS_SHORT_BATTERY);
        try {
            when(mSiriusxmDiagInterface.getAntennaStatusInfo()).thenReturn(antennaStatusInfo);
            result = mSiriusxmServiceInterfaceManager.getAntennaConnStatus();
            verify(mSiriusxmDiagInterface, Mockito.times(1)).getAntennaStatusInfo();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        Assert.assertNotNull(result);
        Assert.assertEquals(result, EngModeHmiConstants.AntennaStatus.ANTENNA_STATUS_SHORT_BATTERY);
    }

    /*
     * Method to test getAntennaConnStatus()
     */
    @Test
    public void test_getAntennaConnStatus_SHORT_DEFAULT() {
        String result = null;
        mSiriusxmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        Whitebox.setInternalState(mSiriusxmServiceInterfaceManager, "mSiriusxmDiagInterface",
                mSiriusxmDiagInterface);
        AntennaStatusInfo antennaStatusInfo = new AntennaStatusInfo();
        antennaStatusInfo.setAntennaStatus(EngModeHmiConstants.INT_INVALID_VALUE);
        try {
            when(mSiriusxmDiagInterface.getAntennaStatusInfo()).thenReturn(antennaStatusInfo);
            result = mSiriusxmServiceInterfaceManager.getAntennaConnStatus();
            verify(mSiriusxmDiagInterface, Mockito.times(1)).getAntennaStatusInfo();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        Assert.assertNotNull(result);
        Assert.assertEquals(result, EngModeHmiConstants.ENGMODE_DEFAULT_VALUE);
    }

    /*
     * Method to test startEngMode()
     */
    @Test
    public void test_startEngMode_valid() {
        mSiriusxmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        Whitebox.setInternalState(mSiriusxmServiceInterfaceManager, "mSiriusxmDiagInterface",
                mSiriusxmDiagInterface);
        Whitebox.setInternalState(mSiriusxmServiceInterfaceManager, "mIsEngModeStared",
                false);
        try {
            mSiriusxmServiceInterfaceManager.startEngMode();
            verify(mSiriusxmDiagInterface, Mockito.times(1)).startEngMode();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /*
     * Method to test startEngMode()
     */
    @Test
    public void test_startEngMode_invalid() {
        mSiriusxmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        Whitebox.setInternalState(mSiriusxmServiceInterfaceManager, "mSiriusxmDiagInterface",
                mSiriusxmDiagInterface);
        Whitebox.setInternalState(mSiriusxmServiceInterfaceManager, "mIsEngModeStared",
                true);
        try {
            mSiriusxmServiceInterfaceManager.startEngMode();
            verify(mSiriusxmDiagInterface, Mockito.times(0)).startEngMode();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /*
     * Method to test stopEngMode()
     */
    @Test
    public void test_stopEngMode_valid() {
        mSiriusxmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        Whitebox.setInternalState(mSiriusxmServiceInterfaceManager, "mSiriusxmDiagInterface",
                mSiriusxmDiagInterface);
        Whitebox.setInternalState(mSiriusxmServiceInterfaceManager, "mIsEngModeStared",
                true);
        try {
            mSiriusxmServiceInterfaceManager.stopEngMode();
            verify(mSiriusxmDiagInterface, Mockito.times(1)).stopEngMode();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /*
     * Method to test stopEngMode()
     */
    @Test
    public void test_stopEngMode_invalid() {
        mSiriusxmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        Whitebox.setInternalState(mSiriusxmServiceInterfaceManager, "mSiriusxmDiagInterface",
                mSiriusxmDiagInterface);
        Whitebox.setInternalState(mSiriusxmServiceInterfaceManager, "mIsEngModeStared",
                false);
        try {
            mSiriusxmServiceInterfaceManager.stopEngMode();
            verify(mSiriusxmDiagInterface, Mockito.times(0)).stopEngMode();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /*
     * Method to test getSignalStrength()
     */
    @Test
    public void test_getSignalStrength_invalid() {
        mSiriusxmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        Whitebox.setInternalState(mSiriusxmServiceInterfaceManager, "mSignalStrength",
                EngModeHmiConstants.INT_INVALID_VALUE);
        String result = mSiriusxmServiceInterfaceManager.getSignalStrength();
        Assert.assertEquals(result, "");
    }

    /*
     * Method to test getSignalStrength()
     */
    @Test
    public void test_getSignalStrength_valid() {
        mSiriusxmServiceInterfaceManager = new SiriusxmServiceInterfaceManager();
        Whitebox.setInternalState(mSiriusxmServiceInterfaceManager, "mSignalStrength",
                23);
        String result = mSiriusxmServiceInterfaceManager.getSignalStrength();
        Assert.assertEquals(result, "23");
    }
}