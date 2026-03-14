/**
 * @file       DealerModeInterfaceManagerTest.java
 * @brief      This file contains test implementation of DealerModeInterfaceManagerTest class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */
package com.mitsubishielectric.ahu.app.dealermode.presentation.presenter;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.dealermode.domain.model.DealerModeInterfaceManager;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.DealerModeServiceInterfaceConstants;
import com.mitsubishielectric.ahu.lib.dealermodeserviceinterface.IDealerModeServiceInterface;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Test for VehicleServiceInterfaceManager class.
 */
@RunWith(PowerMockRunner.class)
public class DealerModeInterfaceManagerTest {

    /**
     * Constants to denote DATA VALUE ONE.
     */
    public static final int DATA_VALUE_ONE = 1;

    /**
     * variable to store object of ServiceInterfaceManager
     */
    @InjectMocks
    DealerModeInterfaceManager mDealerModeInterfaceManager;

    /**
     * Instance of DealerModeMainModel.
     */
    @Mock
    Context mContext;

    /**
     * Instance of IDealerModeServiceInterface.
     */
    @Mock
    private IDealerModeServiceInterface mDealerModeServiceInterface ;

    /**
     * Instance of ComponentName.
     */
    ComponentName name;

    /**
     * Instance of IBinder.
     */
    IBinder service;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp(){

    }

    /**
     * Method to test bind service.
     */
    @Test
    public void test_bindService(){
        mDealerModeInterfaceManager.bindService(mContext);
    }

    /**
     * Method to test unbind service.
     */
    @Test
    public void test_unbindService(){
        mDealerModeInterfaceManager.unbindService(mContext);
    }


    /**
     * Method to test getData.
     */
    @Test
    public void test_getAllData(){
        mDealerModeInterfaceManager.getAllData();
        try {
            Mockito.verify(mDealerModeServiceInterface,Mockito.times(DATA_VALUE_ONE))
                    .getStatus(DealerModeServiceInterfaceConstants.DealerModeKindId.HW_PART_NUMBER);
            Mockito.verify(mDealerModeServiceInterface,Mockito.times(DATA_VALUE_ONE))
                    .getStatus(DealerModeServiceInterfaceConstants.DealerModeKindId.SERIAL_NUMBER);
            Mockito.verify(mDealerModeServiceInterface,Mockito.times(DATA_VALUE_ONE))
                    .getStatus(DealerModeServiceInterfaceConstants.DealerModeKindId.EQ_VERSION);
            Mockito.verify(mDealerModeServiceInterface,Mockito.times(DATA_VALUE_ONE))
                    .getStatus(DealerModeServiceInterfaceConstants.DealerModeKindId.SW_VERSION_NUMBER);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * Method to be called after a test case to release the resources
     */
    @After
    public void tearDown() {
        mDealerModeInterfaceManager = null;
        mDealerModeServiceInterface = null;
    }

    /**
     * Method to test onServiceConnected
     */
    @Test
    public void test_onServiceConnected(){
        mDealerModeInterfaceManager.onServiceConnected(name,service);
    }

}
