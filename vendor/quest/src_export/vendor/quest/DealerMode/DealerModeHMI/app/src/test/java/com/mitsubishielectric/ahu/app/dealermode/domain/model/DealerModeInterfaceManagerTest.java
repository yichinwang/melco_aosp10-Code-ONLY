package com.mitsubishielectric.ahu.app.dealermode.domain.model;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.dealermode.data.DealerModeDataSource;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.DealerModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.IDealerModeServiceInterface;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @brief Test for DealerModeInterfaceManager class.
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class DealerModeInterfaceManagerTest {

    /**
     * variable to store mock object of DealerModeInterfaceManager.
     */
    @InjectMocks
    DealerModeInterfaceManager mDealerModeInterfaceManager;

    /**
     * Instance to store mock object of DealerModeInterfaceManager.
     */
    @Mock
    DealerModeInterfaceManager sInstance;

    /**
     * Instance to store mock object of DealerModeDataSource.
     */
    @Mock
    DealerModeDataSource mDealerModeDataStub;

    /**
     * Instance to store mock object of IDealerModeServiceInterface.
     */
    @Mock
    IDealerModeServiceInterface mDealerModeServiceInterface;

    /**
     * Instance to store mock object of DealerModeDetailModel.
     */
    @Mock
    DealerModeMainModel mDealerModeMainModel;

    /**
     * Instance to store mock object of DealerModeDetailModel.
     */
    @Mock
    DealerModeListModel mDealerModeListModel;


    /**
     * Method to be called before a test case
     *
     * @throws Exception: Handle unhandled exception
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }


    /**
     * Method to test bindService.
     */
    @Test
    public void test_bindService() {
        mDealerModeInterfaceManager.bindService(null);
    }

    /**
     * Method to test onServiceConnected.
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        when(mDealerModeServiceInterface.getStatus(anyInt())).thenReturn("getStatusResponse");
    }

    /**
     * Method to test onServiceDisconnected.
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        mDealerModeInterfaceManager.onServiceDisconnected(null);
    }

    /**
     * Method to test notifyStatus.
     */
    @Test
    public void test_notifyStatus() throws RemoteException {
        int kind = DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_SETTING_DATA;
        String value = "abc";
        mDealerModeInterfaceManager.notifyStatus(kind, value);
        verify(mDealerModeListModel, times(1)).notifyResult(kind, value);
    }

    /**
     * Method to test notifyStatus IGNITION_OFF
     */
    @Test
    public void test_notifyStatusIgnitionOff() throws RemoteException {
        int kind = DealerModeServiceInterfaceConstants.DealerModeKindId.IGNITION_OFF;
        String value = "abc";
        mDealerModeInterfaceManager.notifyStatus(kind, value);
        verify(mDealerModeMainModel, times(1)).exitDealerMode();
    }

    /**
     * Method to test notifyStatus for sw version.
     */
    @Test
    public void test_notifyStatus_swVersion() throws RemoteException {
        int kind = DealerModeServiceInterfaceConstants.DealerModeKindId.SW_VERSION_NUMBER;
        String value = "abc";
        mDealerModeInterfaceManager.notifyStatus(kind, value);
        verify(mDealerModeDataStub, times(1)).setDealerModeStatus(kind, value);
    }

    /**
     * Method to test getAllData.
     */
    @Test
    public void test_getAllData() throws RemoteException {
        mDealerModeInterfaceManager.getAllData();
        verify(mDealerModeServiceInterface, times(1))
                .getStatus(DealerModeServiceInterfaceConstants.DealerModeKindId.HW_PART_NUMBER);
    }

    /**
     * Method to test getAllData for invalid property Id.
     */
    @Test
    public void test_getAllData_invalid() throws RemoteException {
        mDealerModeInterfaceManager.getAllData();
        verify(mDealerModeServiceInterface, times(0))
                .getStatus(DealerModeServiceInterfaceConstants.DealerModeKindId.DOWNLOAD_EQ_SETTINGS);
    }

    /**
     * Method to test setStatus.
     */
    @Test
    public void test_setStatus() throws RemoteException {
        int kind = DealerModeServiceInterfaceConstants.DealerModeKindId.DOWNLOAD_EQ_SETTINGS;
        int value = 0;
        mDealerModeInterfaceManager.setStatus(kind, value);
        verify(mDealerModeServiceInterface, times(1))
                .setStatus(kind, value);
    }

}