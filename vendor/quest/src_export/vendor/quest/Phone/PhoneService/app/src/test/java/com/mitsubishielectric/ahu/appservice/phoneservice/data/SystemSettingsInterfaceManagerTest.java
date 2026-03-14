/**
 * @file        SystemSettingsInterfaceManagerTest.java
 * @brief       This class creates a connection with System Settings service class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Midhun Mohan N
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({SystemSettingsInterfaceManager.class})
public class SystemSettingsInterfaceManagerTest {

    /**
     * Instance of the SystemSettingsInterfaceManager
     */
    private SystemSettingsInterfaceManager mSystemSettingsInterfaceManager;

    /**
     * Instance of the ISystemSettingServiceInterface
     */
    private ISystemSettingServiceInterface mSystemSettingServiceInterface;

    /**
     * Instance of the ISystemSettingsServiceNotifications
     */
    @Mock
    private ISystemSettingsServiceNotifications mSystemSettingsServiceNotifications;

    /**
     * Instance of the SystemSettingsInterfaceManager
     */
    @InjectMocks
    private SystemSettingsInterfaceManager mSystemSettingsInterfaceManagerMock;

    /**
     * Instance of the Context
     */
    @Mock
    private Context mContext;

    /**
     * Instance of the ComponentName
     */
    @Mock
    private ComponentName mComponentName;

    /**
     * Instance of the IBinder
     */
    @Mock
    private IBinder mIBinder;

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {

        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        MockitoAnnotations.initMocks(this);
        mSystemSettingsInterfaceManager = SystemSettingsInterfaceManager.getInstance();
    }

    /**
     * @brief Private Method used to initialize the data members in SystemSettingsInterfaceManager class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName,Object value) throws Exception{
        Field privateField = mSystemSettingsInterfaceManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mSystemSettingsInterfaceManager, value);

    }

    /**
     * @brief test case to run getInstance method.
     */
    @Test
    public void test_getInstance() throws Exception {
        SystemSettingsInterfaceManager systemSettingsInterfaceManager = null;
        Field audioDataMap = mSystemSettingsInterfaceManager.getClass().getDeclaredField("sInstance");
        audioDataMap.setAccessible(true);
        audioDataMap.set(mSystemSettingsInterfaceManager, systemSettingsInterfaceManager);
        SystemSettingsInterfaceManager result = SystemSettingsInterfaceManager.getInstance();
        Assert.assertEquals(SystemSettingsInterfaceManager.getInstance(), result);
    }

    /**
     * @brief test case to run onServiceDisconnected method
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        ComponentName componentName = mock(ComponentName.class);
        setPrivateField("mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        mSystemSettingsInterfaceManager.onServiceDisconnected(componentName);
    }

    /**
     * @brief test case to run onServiceDisconnected method with mSystemSettingServiceInterface null.
     */
    @Test
    public void test_onServiceDisconnected_withSystemSettingServiceInterfacenull() throws Exception {
        ComponentName componentName = mock(ComponentName.class);
        setPrivateField("mSystemSettingServiceInterface", null);
        mSystemSettingsInterfaceManager.onServiceDisconnected(componentName);
    }

    /**
     * @brief test case to run handleNotificationMissedCallsMessage method
     */
    @Test
    public void test_handleNotificationMissedCallsMessage() throws Exception {
        Method privateMethod = mSystemSettingsInterfaceManager.getClass()
                .getDeclaredMethod("handleNotificationMissedCallsMessage", boolean.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mSystemSettingsInterfaceManager, true);
    }

    /**
     * @brief test case to run handlePopUpDisplayInCluster method
     */
    @Test
    public void test_handlePopUpDisplayInCluster() throws Exception {
        Method privateMethod = mSystemSettingsInterfaceManager.getClass()
                .getDeclaredMethod("handlePopUpDisplayInCluster", boolean.class);
        privateMethod.setAccessible(true);
        setPrivateField("mIsPopUpInClusterEnabled", false);
        setPrivateField("mPreviousPopUpInCluster", true);
        setPrivateField("mSystemSettingsServiceNotifications", mSystemSettingsServiceNotifications);
        privateMethod.invoke(mSystemSettingsInterfaceManager, true);
    }

    /**
     * @brief test case to run handlePhoneRepetitionEnableStatus method
     */
    @Test
    public void test_handlePhoneRepetitionEnableStatus() throws Exception {
        Method privateMethod = mSystemSettingsInterfaceManager.getClass()
                .getDeclaredMethod("handlePhoneRepetitionEnableStatus", boolean.class);
        privateMethod.setAccessible(true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mSystemSettingsServiceNotifications", mSystemSettingsServiceNotifications);
        privateMethod.invoke(mSystemSettingsInterfaceManager, true);
    }

    /**
     * @brief test case to run handlePhoneRepetitionEnableStatus method with mSystemSettingsServiceNotifications null.
     */
    @Test
    public void test_handlePhoneRepetitionEnableStatus_withSystemSettingsServiceNotificationsnull() throws Exception {
        Method privateMethod = mSystemSettingsInterfaceManager.getClass()
                .getDeclaredMethod("handlePhoneRepetitionEnableStatus", boolean.class);
        privateMethod.setAccessible(true);
        setPrivateField("mIsPhoneRepetitionEnabled", true);
        setPrivateField("mSystemSettingsServiceNotifications", null);
        privateMethod.invoke(mSystemSettingsInterfaceManager, true);
    }

    /**
     * @brief test case to run getStatus method
     */
    @Test
    public void test_getStatus() throws Exception {
        Method privateMethod = mSystemSettingsInterfaceManager.getClass()
                .getDeclaredMethod("getStatus", int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mSystemSettingsInterfaceManager, 0);
        Assert.assertEquals(0,privateMethod.invoke(mSystemSettingsInterfaceManager, 0));
    }

    /**
     * @brief test case to run getSystemStatus method
     */
    @Test
    public void test_getSystemStatus() throws Exception {
        Assert.assertEquals(false, mSystemSettingsInterfaceManager.
                getSystemStatus(PhoneConstants.SystemSettings.NOTIFICATION_MISSED_CALLS_MESSAGE));
        Assert.assertEquals(false, mSystemSettingsInterfaceManager.
                getSystemStatus(PhoneConstants.SystemSettings.PHONE_POP_UPS_DISPLAY_IN_CLUSTER));
        Assert.assertEquals(false, mSystemSettingsInterfaceManager.
                getSystemStatus(PhoneConstants.SystemSettings.PHONE_REPETITION_STATUS));
        Assert.assertEquals(false, mSystemSettingsInterfaceManager.
                getSystemStatus(-1));
    }

    /**
     * @brief test case to run notifyStatus method
     */
    @Test
    public void test_notifyStatus() throws Exception {
        int[] kind = {167, 111, 2020, 12};
        for (int value : kind) {
            mSystemSettingsInterfaceManager.notifyStatus(value, 1);
        }
    }

    /**
     * @brief test case to run initValues method
     */
    @Test
    public void test_initValues() throws Exception {
        Method privateMethod = mSystemSettingsInterfaceManager.getClass()
                .getDeclaredMethod("initValues");
        privateMethod.setAccessible(true);
        setPrivateField("mSystemSettingServiceInterface", null);
        privateMethod.invoke(mSystemSettingsInterfaceManager);
    }

    /**
     * @brief test case to run initValues method with mSystemSettingServiceInterface
     */
    @Test
    public void test_initValues_withSystemSettingServiceInterface() throws Exception {
        Method privateMethod = mSystemSettingsInterfaceManager.getClass()
                .getDeclaredMethod("initValues");
        privateMethod.setAccessible(true);
        setPrivateField("mSystemSettingServiceInterface", mSystemSettingServiceInterface);
        privateMethod.invoke(mSystemSettingsInterfaceManager);
    }

    /**
     * @brief test case to run setListener method
     */
    @Test
    public void test_setListener() throws Exception {
        mSystemSettingsInterfaceManager.setListener(mSystemSettingsServiceNotifications);
    }

}
