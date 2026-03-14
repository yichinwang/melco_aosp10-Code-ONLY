/**
 * @file PersonalAccountInterfaceManagerTest.java
 * @brief This file contains test implementation of PersonalAccountInterfaceManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.domain.model;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountDealerModeInterface;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountDealerModeListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountServiceCallback;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

/**
 * @brief Test for PersonalAccountInterfaceManager class.
 */
@RunWith(PowerMockRunner.class)
public class PersonalAccountInterfaceManagerTest {

    /**
     * variable to store mock object of PersonalAccountInterfaceManager.
     */
    @InjectMocks
    PersonalAccountInterfaceManager mPersonalAccountInterfaceManager;

    @InjectMocks
    PersonalAccountInterfaceManager personalAccountInterfaceManager;

    /**
     * variable to store mock object of PersonalAccountInterfaceManager.
     */
    @Mock
    PersonalAccountInterfaceManager sInstance;

    /**
     * variable to store mock object of IPersonalAccountDealerModeInterface.
     */
    @Mock
    IPersonalAccountDealerModeInterface mIPersonalAccountInterface;

    /**
     * variable to store mock object of PersonalAccountServiceConnection.
     */
    @Mock
    PersonalAccountInterfaceManager.PersonalAccountServiceConnection mPersonalAccountServiceConnection;

    /**
     * variable to store mock object of IPersonalAccountEnggModeListener.
     */
    @Mock
    IPersonalAccountDealerModeListener mIPersonalAccountListener;

    /**
     * instance of IBinder
     */
    @Mock
    private IBinder mIBinder;

    /**
     * instance of ComponentName
     */
    @Mock
    private ComponentName mComponentName;

    /**
     * instance of Context
     */
    @Mock
    Context mContext;

    /**
     * instance of IPersonalAccountServiceCallback
     */
    @Mock
    IPersonalAccountServiceCallback mPersonalAccountServiceCallback;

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
     * @brief This method will run to reset singleton
     * instance and to close Db
     */
    @After
    public void tearDown() throws Exception {
        resetSingleton(PersonalAccountInterfaceManager.class, "sInstance");
    }

    /**
     * @param className: The SingleTon class name
     * @param fieldName: SingleTon field name
     * @brief Method to reset Singleton instance
     */
    private void resetSingleton(Class className, String fieldName) {
        Field instance;
        try {
            instance = className.getDeclaredField(fieldName);
            instance.setAccessible(true);
            instance.set(null, null);
        } catch (Exception e) {
            throw new RuntimeException();
        }
    }

    /**
     * @brief Test case to check getInstance() method
     */
    @Test
    public void test_getInstance() {
        personalAccountInterfaceManager = personalAccountInterfaceManager.getInstance();
        Assert.assertSame(mPersonalAccountInterfaceManager.getInstance(), personalAccountInterfaceManager);
    }

    /**
     * @brief Test case to check bindService() method
     */
    @Test
    public void test_bindService() {
        mPersonalAccountInterfaceManager.bindService(mContext);
    }

    /**
     * @brief Test case to check unbindService() method
     */
    @Test
    public void test_unbindService()throws RemoteException{
            mPersonalAccountInterfaceManager.unbindService(mContext);
    }

    /**
     * @brief Test case to check getUserAccountData() method
     */
    @Test
    public void test_getUserData() {
        Assert.assertNull(mPersonalAccountInterfaceManager.getUserAccountData());
    }

    /**
     * @brief Test case to check onServiceConnected() method
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        mPersonalAccountServiceConnection = mPersonalAccountInterfaceManager.new PersonalAccountServiceConnection();
        when(IPersonalAccountServiceCallback.Stub.asInterface(mIBinder)).thenReturn(mPersonalAccountServiceCallback);
        doThrow(RemoteException.class).when(mPersonalAccountServiceCallback).registerDealerModeInterface();
        mPersonalAccountServiceConnection.onServiceConnected(mComponentName, mIBinder);
    }

    /**
     * @brief Test case to check onServiceDisconnected() method
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        mPersonalAccountServiceConnection = mPersonalAccountInterfaceManager.new PersonalAccountServiceConnection();
        mPersonalAccountServiceConnection.onServiceDisconnected(mComponentName);
    }

    /**
     * @brief Test case to check restoreUserAccountData() method
     */
    @Test
    public void test_restoreUserData() throws Exception {
        mPersonalAccountInterfaceManager.restoreUserAccountData("");
        doThrow(RemoteException.class).when(mIPersonalAccountInterface).importDataFromDealerMode("");
        mPersonalAccountInterfaceManager.restoreUserAccountData("");
        Field restoreData = mPersonalAccountInterfaceManager.getClass().getDeclaredField("mIPersonalAccountInterface");
        restoreData.setAccessible(true);
        restoreData.set(mPersonalAccountInterfaceManager,null);
        mPersonalAccountInterfaceManager.restoreUserAccountData(null);
    }

    /**
     * @brief Test case to check exportAccountDataToEngineeringMode() method
     */
    @Test
    public void test_exportAccountDataToEngineeringMode() throws RemoteException {
        String result = mIPersonalAccountListener.exportSettingsDataToDealerMode(anyString());
        Assert.assertNull(result);
    }

}
