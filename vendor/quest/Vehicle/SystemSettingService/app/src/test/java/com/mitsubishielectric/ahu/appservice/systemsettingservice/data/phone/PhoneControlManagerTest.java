/**
 * @file       PhoneControlManagerTest.java
 * @brief      This file contains the Junit test cases for PhoneControlManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sarits
 */


package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.phone;

import android.content.Context;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.INotifyVehicle;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.IPhoneService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import android.os.IBinder;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;


/**
 * @brief Class contains the JUnit test cases for PhoneControlManager class.
 * All the test cases for methods in the PhoneControlManager is included in this class.
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*","org.robolectric.*","android.*"})
public class PhoneControlManagerTest {

    @Rule
    public PowerMockRule powerMockRule=new PowerMockRule();

    /**
     * Variable to store mocked object of IPhoneService.
     */
    @Mock
    private IPhoneService mPhoneService;

    /**
     * Variable to store mocked object of Context.
     */
    @Mock
    private Context mContext;


    @Mock
    LogUtility mLogUtility;

    /**
     * Variable to store mocked object of IBinder.
     */
    @Mock
    IBinder iBinder;

    /**
     * Variable to store mocked object of PhoneControlManager.
     */
    @InjectMocks
    private PhoneControlManager mPhoneControlManager;


    /**
     * @brief Private Method used to initialize the data members in LocationTracker class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */

    private void setPrivateField(String fieldName,Object value) throws Exception{
        Field privateField = mPhoneControlManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mPhoneControlManager, value);

    }

    /**
     * Method to be called before a test case
     */


    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
/*        PowerMockito.mockStatic(LogUtility.class);
        suppress(constructor(LogUtility.class));
       suppress(methodsDeclaredIn(LogUtility.class));
        mPhoneControlManager = PhoneControlManager.getInstance();
 */
    }

    /**
     * Method to test getInstance.
     */
    @Test
    public void testGetInstance() {
        PhoneControlManager.getInstance();
//        Assert.assertNotNull(mPhoneControlManager);
    }

    /**
     * Method to test bindPhoneService.
     */
    @Test
    public void testBindPhoneService() {
        mPhoneControlManager.bindPhoneService(null);
    }

    /**
     * Method to test getProperty when throws RemoteException.
     */
    @Test
    public void testGetPropertyInvalid() throws Exception {
        setPrivateField("mPhoneService",mPhoneService);
        int result = mPhoneControlManager.getProperty(VsmServiceInterfaceConstants.Kind.DEVICE_MAMAGER);
        Assert.assertEquals(0, result);
    }

    @Test
    public void testGetPropertyInvalid_else() throws Exception {
        //setPrivateField("mLoggerInstance",mLogUtility);
        setPrivateField("mPhoneService",null);
        int result = mPhoneControlManager.getProperty(VsmServiceInterfaceConstants.Kind.THREE_WAY_CALL_STATUS);
        Assert.assertEquals(0, result);
    }
    @Test
    public void testGetPropertyInvalid1() throws Exception {
        //setPrivateField("mLoggerInstance",mLogUtility);
        setPrivateField("mPhoneService",mPhoneService);
        int result = mPhoneControlManager.getProperty(111);
        Assert.assertEquals(0, result);
    }

    /**
     * Method to test notify call availability status.
     */
    @Test
    public void testActiveCallAvailabilityChanged() throws RemoteException{
        mPhoneControlManager.activeCallAvailabilityChanged(true);

    }

    @Test
    public void testActiveCallAvailabilityChanged_else() throws RemoteException{
        mPhoneControlManager.activeCallAvailabilityChanged(false);
    }

    /**
     * Method to test onServiceConnected
     */
    @Test
    public void testOnServiceConnected() throws RemoteException {
//        when(PhoneControlManager.Stub.asInterface(iBinder)).thenReturn((INotifyVehicle) mPhoneService);
        mPhoneControlManager.onServiceConnected(null, iBinder);
    }

    /**
     * Method to test onServiceDisconnected
     */
    @Test
    public void testactiveThreeWayCallAvailabilityChanged() throws RemoteException {
        mPhoneControlManager.activeThreeWayCallAvailabilityChanged(true);
    }

    @Test
    public void testactiveThreeWayCallAvailabilityChanged_else() throws RemoteException {
        mPhoneControlManager.activeThreeWayCallAvailabilityChanged(false);
    }


    /**
     * Method to test onServiceDisconnected
     */
    @Test
    public void testOnServiceDisconnected() throws RemoteException {
//        when(PhoneControlManager.Stub.asInterface(iBinder)).thenReturn((INotifyVehicle) mPhoneService);
        mPhoneControlManager.onServiceDisconnected(null);
    }


}