/**
 * @file PersonalAccountServiceTest.java
 * @brief test case for PersonalAccountServiceCallback.class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Vishnu Muraleedharan.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.stub;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountCloudListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountDealerModeListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountEnggModeListener;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountKeyCallback;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ZERO;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief test case for PersonalAccountServiceCallback.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountServiceCallback.class, PersonalAccountManager.class
        , IPersonalAccountListener.class, ExternalInputKeyManager.class, LogUtility.class
        , IPersonalAccountEnggModeListener.class
        , IPersonalAccountKeyCallback.class, ExternalInputKeyServiceManager.class})
public class PersonalAccountServiceCallbackTest {

    /**
     * instance of ExternalInputKeyManager
     */
    @Mock
    ExternalInputKeyManager externalInputKeyManager;

    /**
     * instance of ExternalInputKeyServiceManager
     */
    @Mock
    ExternalInputKeyServiceManager mExternalInputKeyServiceManager;

    /**
     * instance of PersonalAccountServiceCallback
     */
    @InjectMocks
    private PersonalAccountServiceCallback mPersonalAccountServiceCallback;

    /**
     * instance of IPersonalAccountListener
     */
    @Mock
    private IPersonalAccountListener mIProfileListener;

    /**
     * instance of IPersonalAccountCloudListener
     */
    @Mock
    IPersonalAccountCloudListener mIPersonalAccountCloudListener;

    /**
     * instance of IPersonalAccountKeyCallback
     */
    @Mock
    private IPersonalAccountKeyCallback mIPersonalAccountKeyCallback;

    /**
     * instance of IPersonalAccountEnggModeListener
     */
    @Mock
    private IPersonalAccountEnggModeListener mIPersonalAccountEnggModeListener;

    /**
     * instance of IPersonalAccountDealerModeListener
     */
    @Mock
    private IPersonalAccountDealerModeListener mIPersonalAccountDealerModeListener;

    /**
     * instance of PersonalAccountManager
     */
    @Mock
    private PersonalAccountManager mPersonalAccountManagerInstance;

    /**
     * instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PersonalAccountManager.class);
        PowerMockito.mockStatic(IPersonalAccountListener.class);
        PowerMockito.mockStatic(IPersonalAccountEnggModeListener.class);
        PowerMockito.mockStatic(IPersonalAccountKeyCallback.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.mockStatic(ExternalInputKeyServiceManager.class);
        when(PersonalAccountManager.getAccountManagerInstance()).thenReturn(mPersonalAccountManagerInstance);
        when(ExternalInputKeyServiceManager.getInstance()).thenReturn(mExternalInputKeyServiceManager);
        when(LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);

        mPersonalAccountServiceCallback = new PersonalAccountServiceCallback();

    }

    /**
     * @brief method to test registerCallback() success.
     */
    @Test
    public void test_registerCallback_Success() throws NoSuchFieldException,
            IllegalAccessException {
        /*Field field = mPersonalAccountServiceCallback.getClass()
                .getDeclaredField("mProfileManagerInstance");
        field.setAccessible(true);
        field.set(mPersonalAccountServiceCallback, mPersonalAccountManagerInstance);*/
        mPersonalAccountServiceCallback.registerCallback(mIProfileListener);

    }

    /**
     * @brief method to test registerCallback() failure.
     */
    @Test
    public void test_registerCallback_Failure() {
        mPersonalAccountServiceCallback.registerCallback(null);
        verify(mPersonalAccountManagerInstance, times(DATA_VALUE_ZERO))
                .registerCallback(mIProfileListener);
    }

    /**
     * @brief method to test unRegisterCallback() success.
     */
    @Test
    public void test_unRegisterCallback_Success() throws NoSuchFieldException,
            IllegalAccessException {

        mPersonalAccountServiceCallback.unRegisterCallback(mIProfileListener);
        verify(mPersonalAccountManagerInstance, atLeast(DATA_VALUE_ONE))
                .unRegisterCallback(mIProfileListener);
    }

    /**
     * @brief method to test unRegisterCallback() failure.
     */
    @Test
    public void test_unRegisterCallback_Failure() {
        mPersonalAccountServiceCallback.unRegisterCallback(null);
        verify(mPersonalAccountManagerInstance, times(DATA_VALUE_ZERO))
                .unRegisterCallback(mIProfileListener);

    }

    /**
     * @brief method to test registerSyncConnection() success.
     */
    @Test
    public void test_registerSyncConnection_Success() {
        mPersonalAccountServiceCallback.registerSyncConnection();
    }

    /**
     * @brief method to test registerSyncConnection() failure.
     */
    @Test(expected = NullPointerException.class)
    public void test_registerSyncConnection_Failure() {
        PersonalAccountServiceCallback personalAccountServiceCallback = null;
        personalAccountServiceCallback.registerSyncConnection();
    }

    /**
     * @brief method to test registerEnggModeCallback
     */
    @Test
    public void test_registerEngineeringModeCallBack() {
        mPersonalAccountServiceCallback.registerEngineeringModeCallBack(mIPersonalAccountEnggModeListener);
        verify(mPersonalAccountManagerInstance, times(DATA_VALUE_ONE))
                .registerEnggModeCallback(mIPersonalAccountEnggModeListener);
    }

    /**
     * @brief method to test unregisterEngineeringModeCallBack
     */

    @Test
    public void test_unregisterEngineeringModeCallBack() {
        mPersonalAccountServiceCallback.unregisterEngineeringModeCallBack(mIPersonalAccountEnggModeListener);
        verify(mPersonalAccountManagerInstance, times(DATA_VALUE_ONE))
                .unRegisterEnggModeCallback(mIPersonalAccountEnggModeListener);
    } /**
     * @brief method to test registerEngineeringModeInterface
     */

    @Test
    public void test_registerEngineeringModeInterface() {
        mPersonalAccountServiceCallback.registerEngineeringModeInterface();
    }
    /**
     * @brief method to test addExternalInputKeyCallback
     */
    @Test
    public void test_addExternalInputKeyCallback() {
        mPersonalAccountServiceCallback.addExternalInputKeyCallback(mIPersonalAccountKeyCallback);
        verify(mExternalInputKeyServiceManager, times(DATA_VALUE_ONE))
                .registerAsyncExternalInputKeyCallBack(mIPersonalAccountKeyCallback);
    }
    /**
     * @brief method to test removeExternalInputKeyCallback
     */
    @Test
    public void test_removeExternalInputKeyCallback() throws NoSuchFieldException, IllegalAccessException {
        Field fieldContext = mPersonalAccountServiceCallback.getClass().getDeclaredField("mLogUtility");
        fieldContext.setAccessible(true);
        fieldContext.set(mPersonalAccountServiceCallback, mLogUtility);
        mPersonalAccountServiceCallback.removeExternalInputKeyCallback(mIPersonalAccountKeyCallback);
        verify(mExternalInputKeyServiceManager, times(DATA_VALUE_ONE))
                .unregisterAsyncExternalInputKeyCallBack(mIPersonalAccountKeyCallback);
    }
    /**
     * @brief method to test registerCloudInterfaces
     */
    @Test
    public void test_registerCloudInterfaces() {
        try {
            mPersonalAccountServiceCallback.registerCloudInterfaces();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }
    /**
     * @brief method to test registerDealerModeInterface
     */
    @Test
    public void test_registerDealerModeInterface() {
        mPersonalAccountServiceCallback.registerDealerModeInterface();
    }
    /**
     * @brief method to test registerDealerModeCallBack
     */

    @Test
    public void test_registerDealerModeCallBack() throws RemoteException {
        mPersonalAccountServiceCallback.registerDealerModeCallBack(mIPersonalAccountDealerModeListener);
    }
    /**
     * @brief method to test unregisterDealerModeCallBack
     */

    @Test
    public void test_unregisterDealerModeCallBack() {
        try {
            mPersonalAccountServiceCallback.unregisterDealerModeCallBack(mIPersonalAccountDealerModeListener);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }
    /**
     * @brief method to test registerProfileManagerCallBack
     */

    @Test
    public void test_registerProfileManagerCallBack() {
        try {
            mPersonalAccountServiceCallback.registerProfileManagerCallBack(mIPersonalAccountCloudListener);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }
    /**
     * @brief method to test unregisterProfileManagerCallBack
     */
    @Test
    public void test_unregisterProfileManagerCallBack() {
        try {
            mPersonalAccountServiceCallback.unregisterProfileManagerCallBack(mIPersonalAccountCloudListener);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief method to test removeExternalInputKeyCallback()
     */
    @Test
    public void test_removeExternalInputKeyCallbac_else() throws NoSuchFieldException, IllegalAccessException {
        when(ExternalInputKeyServiceManager.getInstance()).thenReturn(null);
        mPersonalAccountServiceCallback.removeExternalInputKeyCallback(null);
    }

    /**
     * @brief method to test addExternalInputKeyCallback()
     */
    @Test
    public void test_addExternalInputKeyCallback_else() throws NoSuchFieldException, IllegalAccessException {
        when(ExternalInputKeyServiceManager.getInstance()).thenReturn(null);
        mPersonalAccountServiceCallback.addExternalInputKeyCallback(null);
    }

}
