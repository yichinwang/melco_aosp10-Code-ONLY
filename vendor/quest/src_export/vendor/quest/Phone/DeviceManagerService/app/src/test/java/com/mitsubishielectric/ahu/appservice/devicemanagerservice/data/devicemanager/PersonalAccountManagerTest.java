/**
 * @file        PersonalAccountManagerTest.java
 * @brief       This class includes JUNIT
 *              testcase for PersonalAccountManager
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Binet B
 */

package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothProfile;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceManagerServiceLogIds;
import com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.DeviceServiceConstants;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.json.JSONObject;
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
import org.robolectric.annotation.Config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief This class includes JUNIT testcase for PersonalAccountManager
 */
@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({ LogUtility.class, PersonalAccountManager.class, BluetoothAdapter.class,
        IPersonalAccountListener.Stub.class, IPersonalAccountListenerService.Stub.class})
public class PersonalAccountManagerTest {

    /**
     * Instance of ContentResolver.
     */
    @Mock
    ContentResolver sContentResolver;

    /**
     * Instance of IPersonalAccountListenerService.
     */
    @Mock
    IPersonalAccountListenerService mIPersonalAccountListenerService;

    /**
     * Instance of PersonalAccountManager.
     */
    PersonalAccountManager mPersonalAccountManager;

    @Mock
    IPersonalAccountCallbacks mPersonalAccountCallbacks;

    @Mock
    Context mContext;

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * @brief This method will run to
     *         initialise the member variables before running test
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(IPersonalAccountListener.Stub.class));
        suppress(constructor(IPersonalAccountListenerService.Stub.class));
        suppress(methodsDeclaredIn(IPersonalAccountListenerService.Stub.class));
        mPersonalAccountCallbacks = mock(IPersonalAccountCallbacks.class);
        mPersonalAccountManager = new PersonalAccountManager(mPersonalAccountCallbacks, null);
        mContext = mock(Context.class);
        mPersonalAccountManager = new PersonalAccountManager(mPersonalAccountCallbacks, mContext);
    }

    /**
     * @brief test case for GetPersonalAccountDeviceData Method
     */
    @Test
    public void test_getPersonalAccountDeviceData() throws Exception {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("sContentResolver");
        field.setAccessible(true);
        field.set(mPersonalAccountManager,sContentResolver);
        Cursor personalAccountCursor = mock(Cursor.class);
        String personalActUrl = DeviceServiceConstants.PERSONAL_ACT_URL_CONTENT
                + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + DeviceServiceConstants.PERSONAL_ACT_URL_SLASH
                + PersonalAccountListenerConstants.PATH_PHONE;
        Uri uri = Uri.parse(personalActUrl);
        when(personalAccountCursor.moveToFirst()).thenReturn(true);
        String jsonString  = "{\n" +
                "      \""+DeviceServiceConstants.PERSONAL_ACT_KEY_FOR_FAV_DATA+"\":[\n" +
                "         {\n" +
                "            \"Call\":\"10\",\n" +
                "            \"Message\":\"50\"\n" +
                "         },\n" +
                "         {\n" +
                "            \"Call\":\"12\",\n" +
                "            \"Message\":\"264\"\n" +
                "         },\n]" +
                "    }";
        when(personalAccountCursor.getString(personalAccountCursor.getColumnIndex(
                        PersonalAccountListenerConstants.COLUMN_DATA_VALUE))).thenReturn(jsonString);
        when(sContentResolver.query(uri, null, null,
                new String[]{DeviceServiceConstants.PERSONAL_ACT_KEY_FOR_FAV_DATA},
                null)).thenReturn(personalAccountCursor);
        List<String> result = mPersonalAccountManager.getPersonalAccountDeviceData();
    }

    /**
     * @brief test case for GetPersonalAccountDeviceData Method with Null FavDataValue
     */
    @Test
    public void test_getPersonalAccountDeviceData_nullFavDataValue() throws Exception {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("sContentResolver");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, sContentResolver);
        Cursor personalAccountCursor = mock(Cursor.class);
        String personalActUrl = DeviceServiceConstants.PERSONAL_ACT_URL_CONTENT
                + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + DeviceServiceConstants.PERSONAL_ACT_URL_SLASH
                + PersonalAccountListenerConstants.PATH_PHONE;
        Uri uri = Uri.parse(personalActUrl);
        when(personalAccountCursor.moveToFirst()).thenReturn(true);
        when(sContentResolver.query(uri, null, null,
                new String[]{DeviceServiceConstants.PERSONAL_ACT_KEY_FOR_FAV_DATA},
                null)).thenReturn(personalAccountCursor);
        List<String> result = mPersonalAccountManager.getPersonalAccountDeviceData();
    }

    /**
     * @brief test case for GetPersonalAccountDeviceData Method with Null personalAccountCursor
     */
    @Test
    public void test_getPersonalAccountDeviceData_nullPersonalAccountCursore() throws Exception {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("sContentResolver");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, sContentResolver);
        Cursor personalAccountCursor = mock(Cursor.class);
        String personalActUrl = DeviceServiceConstants.PERSONAL_ACT_URL_CONTENT
                + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + DeviceServiceConstants.PERSONAL_ACT_URL_SLASH
                + PersonalAccountListenerConstants.PATH_PHONE;
        Uri uri = Uri.parse(personalActUrl);
        when(personalAccountCursor.moveToFirst()).thenReturn(true);
        when(sContentResolver.query(uri, null, null,
                new String[]{DeviceServiceConstants.PERSONAL_ACT_KEY_FOR_FAV_DATA},
                null)).thenReturn(null);
        List<String> result = mPersonalAccountManager.getPersonalAccountDeviceData();
    }

    /**
     * @brief test case for GetPersonalAccountDeviceData Method with Null sContentResolver
     */
    @Test
    public void test_getPersonalAccountDeviceData_nullContentResolver() throws Exception {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("sContentResolver");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, null);
        List<String> result = mPersonalAccountManager.getPersonalAccountDeviceData();
        field.set(mPersonalAccountManager, sContentResolver);
    }

    /**
     * @brief test case for SetPersonalAccountDeviceData Method
     */
    @Test
    public void test_setPersonalAccountDeviceData() throws Exception {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("sContentResolver");
        field.setAccessible(true);
        field.set(mPersonalAccountManager,sContentResolver);
        mPersonalAccountManager.setPersonalAccountDeviceData(Arrays.asList("String"));
    }

    /**
     * @brief test case for SetPersonalAccountDeviceData Method null sContentResolver
     */
    @Test
    public void test_setPersonalAccountDeviceData_nullContentResolver() throws Exception {
        Field field = mPersonalAccountManager.getClass().getDeclaredField("sContentResolver");
        field.setAccessible(true);
        field.set(mPersonalAccountManager, null);
        mPersonalAccountManager.setPersonalAccountDeviceData(Arrays.asList("String"));
        field.set(mPersonalAccountManager, sContentResolver);
    }

    /**
     * @brief test case for SetLastActiveState Method
     */
    @Test
    public void test_setLastActiveState() throws Exception {
        mockSharedPreferenceEditor();
        mPersonalAccountManager.setLastActiveState(0, 0, 0, 0, "activeCapability");
    }

    /**
     * @brief test case for clearLastActiveState Method
     */
    @Test
    public void test_clearLastActiveState() throws Exception {
        mockSharedPreferenceEditor();
        mPersonalAccountManager.clearLastActiveState();
    }

    /**
     * @brief test case for mocking iveState() throws Exception {
     *         mock
     */
    private void mockSharedPreferenceEditor() {
        SharedPreferences preferences = mock(SharedPreferences.class);
        when(mContext.getSharedPreferences(
                "DeviceManagerPreference", Context.MODE_PRIVATE)).thenReturn(preferences);
        when(preferences.edit()).thenReturn(mock(SharedPreferences.Editor.class));
    }

    /**
     * @brief test case for getLastActiveState Method
     */
    @Test
    public void test_getLastActiveState() throws Exception {
        SharedPreferences preferences = mock(SharedPreferences.class);
        when(mContext.getSharedPreferences(
                "DeviceManagerPreference", Context.MODE_PRIVATE)).thenReturn(preferences);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(DeviceServiceConstants.COLUMN_CONNECTION_MANAGER_DEV_ID,0);
        jsonObject.put(DeviceServiceConstants.COLUMN_PROFILE,0);
        jsonObject.put(DeviceServiceConstants.COLUMN_LAST_ACTIVE_STATE,0);
        jsonObject.put(DeviceServiceConstants.COLUMN_DEVICE_CONNECTION_TYPE,0);
        jsonObject.put(DeviceServiceConstants.COLUMN_LAST_ACTIVE_CAPABILITY,0);
        when(preferences.getString("lastModeData",
                DeviceServiceConstants.CONST_EMPTY)).thenReturn(jsonObject.toString());
        Map<String, Object> result = mPersonalAccountManager.getLastActiveState();
    }

    /**
     * @brief test case for parseJsonData Method
     */
    @Test
    public void test_parseJsonData() throws Exception {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("parseJsonData",
                        String.class);
        method.setAccessible(true);
        String jsonData = "{ \"PHONE_DEVICE_FAVORITE_DATA\":[\"Device one\", \"Device two\", \"Device three\"]}";
        method.invoke(mPersonalAccountManager,jsonData);
    }

    /**
     * @brief test case for parseLastActiveStateJson Method with lastActiveStateData empty
     */
    @Test
    public void test_parseLastActiveStateJson_lastActiveStateDataEmpty() throws Exception {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("parseLastActiveStateJson",
                        String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager,"");
    }

    /**
     * @brief test case for parseLastActiveStateJson Method
     */
    @Test
    public void test_parseLastActiveStateJson() throws Exception {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("parseLastActiveStateJson",
                        String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager,"{connection_manager_dev_id : 1, connection_profile : 2," +
                " last_active_state : 3, device_connection_type : 4, last_active_capability : \"5\"}");
    }

    /**
     * @brief test case for parseJsonData Method with empty data
     */
    @Test
    public void test_parseJsonData_favoriteDataEmpty() throws Exception {
        Method method = mPersonalAccountManager.getClass()
                .getDeclaredMethod("parseJsonData",
                        String.class);
        method.setAccessible(true);
        method.invoke(mPersonalAccountManager,"");
    }

    /**
     * @brief test case for NotifyPersonalAccountChange Method
     */
    @Test
    public void test_notifyPersonalAccountChange() throws Exception {
        mPersonalAccountManager.notifyPersonalAccountChange(0);
    }

    /**
     * @brief test case for AsInterface Method
     */
    /*@Test
    public void test_asInterface() throws Exception {
        IPersonalAccountListener result = PersonalAccountManager.asInterface(null);
    }*/

    /**
     * @brief Private method to create innerclass object for A2dpServiceConnection
     */

    private Object PersonalAccountServiceConnection_ServiceConnection() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager.PersonalAccountManager$PersonalAccountServiceConnection");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PersonalAccountManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mPersonalAccountManager);

    }

    /**
     * @brief   Test case to invoked the onServiceDisconnected method .
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {

        Object fieldValue = PersonalAccountServiceConnection_ServiceConnection();
        Method mMethod = fieldValue.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        mMethod.invoke(fieldValue, mock(ComponentName.class));
    }

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in PersonalAccountManager class
     */

    private void setPrivateField( String fieldName, Object value ) throws Exception {
        Field privateField = mPersonalAccountManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mPersonalAccountManager, value);
    }
}

