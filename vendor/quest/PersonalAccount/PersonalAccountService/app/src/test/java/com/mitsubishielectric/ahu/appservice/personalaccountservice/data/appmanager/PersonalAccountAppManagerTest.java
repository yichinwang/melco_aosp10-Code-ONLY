/**
 * @file PersonalAccountDatabaseTest.java
 * @brief Test class for PersonalAccountDatabase.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Shimly Ramesh.
 */
package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.appmanager;

import android.content.Context;
import android.os.IBinder;

import com.fca.uconnectservice.ISecondAppStsCallback;
import com.fca.uconnectservice.ISecondAppStsManager;
import com.fca.uconnectservice.SecondAppSts;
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

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants.DATA_VALUE_ONE;
import static org.mockito.Mockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({PersonalAccountAppManager.class, LogUtility.class, ISecondAppStsCallback.class,SecondAppSts.class})
public class PersonalAccountAppManagerTest {

    /**
     * Instance of Context
     */
    @Mock
    Context mContext;

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;
    /**
     * Instance of ISecondAppStsCallback
     */
    @Mock
    ISecondAppStsCallback secondAppStsCallback;

    /**
     * Instance of SecondAppSts
     */
    SecondAppSts[] updateStatus;

    /**
     * Instance of ISecondAppStsManager
     */
    ISecondAppStsManager mISecondAppStsManager;

    /**
     * Instance of PersonalAccountAppManager
     */
    @InjectMocks
    private PersonalAccountAppManager personalAccountAppManager;


    /**
     * @brief Method to set up the instances
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.personalaccountservice.data.appmanager.PersonalAccountAppManager$SecondAppStsCallback");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PersonalAccountAppManager.class);
        constructor.setAccessible(true);

        suppress(constructor(ISecondAppStsCallback.Stub.class));

        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ISecondAppStsCallback.class);
        PowerMockito.mockStatic(SecondAppSts.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
    }

    /**
     * @brief Method to test getInstance
     */
    @Test
    public void testGetInstance() throws Exception {
        personalAccountAppManager = PersonalAccountAppManager.getInstance();
    }

    /**
     * @brief Method to test bindAppManagerService
     */
    @Test
    public void testBindAppManagerService() throws Exception {
        personalAccountAppManager.bindAppManagerService(mContext);
    }


    /**
     * @brief Method to test onServiceConnected
     */
    @Test
    public void testOnServiceConnected_Ibinder() throws Exception {
        IBinder iBinder = mock(IBinder.class);
        personalAccountAppManager.onServiceConnected(null, iBinder);
    }

    /**
     * @brief Method to test onServiceConnected for null case
     */
    @Test
    public void testOnServiceConnected() throws Exception {
        personalAccountAppManager.onServiceConnected(null, null);
    }

    /**
     * @brief Method to test onServiceDisconnected
     */
    @Test
    public void testOnServiceDisconnected() throws Exception {
        personalAccountAppManager.onServiceDisconnected(null);
    }

    /**
     * @brief Method to test onServiceDisconnected for null case
     */
    @Test
    public void testonServiceDisconnected_null() throws Exception {
        Field privateField = personalAccountAppManager.getClass().getDeclaredField("mContext");
        privateField.setAccessible(true);
        privateField.set(personalAccountAppManager, null);
        personalAccountAppManager.onServiceDisconnected(null);
    }

    /**
     * @brief Method to test onServiceDisconnected
     */
    @Test
    public void testupdateAppsStatus() throws Exception {
        SecondAppSts[] updateStatus = new SecondAppSts[0];
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.personalaccountservice.data.appmanager.PersonalAccountAppManager$SecondAppStsCallback");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PersonalAccountAppManager.class);
        constructor.setAccessible(true);
        Object object = constructor.newInstance(personalAccountAppManager);

        Method method = innerClass.getDeclaredMethod("onSecondAppStsChange", SecondAppSts[].class);
        method.setAccessible(true);
        method.invoke(object, updateStatus);
    }

    /**
     * @brief Method to test updateStatus
     */
    @Test
    public void test_updateAppsStatus() throws Exception {
        SecondAppSts[] updateStatus= new SecondAppSts[DATA_VALUE_ONE];
        Method method = personalAccountAppManager.getClass().getDeclaredMethod("updateAppsStatus", SecondAppSts[].class);
        method.setAccessible(true);
        method.invoke(personalAccountAppManager, updateStatus);
    }
}