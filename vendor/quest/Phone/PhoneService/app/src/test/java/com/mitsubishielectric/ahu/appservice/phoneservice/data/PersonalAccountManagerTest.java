/**
 * @file PersonalAccountManagerTest.java
 * @brief Test class for CallStateManager
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED
 * @author Chinchu Jose A
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.database.Cursor;
import android.net.Uri;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.IPersonalAccountCallBacks;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PersonalAccountManager;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback
        .IPersonalAccountListenerService;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.json.JSONArray;
import org.json.JSONObject;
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
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Test class for PersonalAccountManagerTest.
 */
@Config(manifest = Config.NONE)
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({PersonalAccountManager.class, IPersonalAccountListenerService.class})
public class PersonalAccountManagerTest {

    /**
     * Instance of PersonalAccountManager class.
     */
    @Mock
    Context mContext;

    /**
     * Instance of  IPersonalAccountListenerService
     */
    @Mock
    private IPersonalAccountListenerService mIPersonalAccountListenerService;

    /**
     * Instance of  IPersonalAccountCallBacks
     */
    @Mock
    IPersonalAccountCallBacks mIPersonalAccountCallBacks;

    /**
     * Instance of PersonalAccountManager class.
     */
    PersonalAccountManager mPersonalAccountManager;

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    /**
     * @brief Private Method used to initialize the data members in PersonalAccountManager class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName,Object value) throws Exception{

        Field privateField = mPersonalAccountManager.getClass().getDeclaredField(fieldName);

        privateField.setAccessible(true);
        privateField.set(mPersonalAccountManager, value);

    }

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(IPersonalAccountListener.Stub.class));
        PowerMockito.mockStatic(IPersonalAccountListenerService.Stub.class);
        mIPersonalAccountCallBacks = mock(IPersonalAccountCallBacks.class);
        ContentResolver contentResolver=mock(ContentResolver.class);
        mContext = PowerMockito.mock(Context.class);
        when(mContext.getContentResolver()).thenReturn(contentResolver);
        mPersonalAccountManager=new PersonalAccountManager(mContext,mIPersonalAccountCallBacks);
    }

    /**
     * @brief  test case to run bindPersonalAccountService
     */
    @Test
    public void test_bindPersonalAccountService() throws Exception {
        mPersonalAccountManager.bindPersonalAccountService(mContext);
    }

    /**
     * @brief  test case to run GetEmergencyNumbers
     */
    @Test
    public void test_getEmergencyNumbers() throws Exception {
        List<String> result = mPersonalAccountManager.getEmergencyNumbers();
        Assert.assertNotEquals(Arrays.<String>asList("String"), result);
    }

    /**
     * @brief  test case to run GetEmergencyNumbers with mContentResolver null
     */
    @Test
    public void test_getEmergencyNumbers_withContentResolvernull() throws Exception {
        setPrivateField("mContentResolver", null);
        List<String> result = mPersonalAccountManager.getEmergencyNumbers();
        Assert.assertNotEquals(Arrays.<String>asList("String"), result);
    }

    /**
     * @brief  test case to run GetEmergencyNumbers with personalAccountCursor not null
     */
    @Test
    public void test_getEmergencyNumbers_withPersonalAccountCursor() throws Exception {
        ContentResolver mContentResolver = mock(ContentResolver.class);
        setPrivateField("mContentResolver", mContentResolver);
        String personalActUrl = PhoneServiceConstants.PERSONAL_ACT_URL_CONTENT
                + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + PhoneServiceConstants.PERSONAL_ACT_URL_SLASH
                + PersonalAccountListenerConstants.PATH_PHONE;
        Uri uri = Uri.parse(personalActUrl);
        Cursor personalAccountCursor = mock(Cursor.class);
        when(mContentResolver.query(uri, null, null,
                new String[]{PhoneServiceConstants.PERSONAL_ACT_KEY_FOR_EMGNCY_DATA},
                null)).thenReturn(personalAccountCursor);
        when(personalAccountCursor.moveToFirst()).thenReturn(true);
        List<String> result = mPersonalAccountManager.getEmergencyNumbers();
        Assert.assertNotEquals(Arrays.<String>asList("String"), result);
    }

    /**
     * @brief  test case to run GetEmergencyNumbers with emergencyData not null
     */
    @Test
    public void test_getEmergencyNumbers_withEmergencyData() throws Exception {
        ContentResolver mContentResolver = mock(ContentResolver.class);
        setPrivateField("mContentResolver", mContentResolver);
        String personalActUrl = PhoneServiceConstants.PERSONAL_ACT_URL_CONTENT
                + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + PhoneServiceConstants.PERSONAL_ACT_URL_SLASH
                + PersonalAccountListenerConstants.PATH_PHONE;
        Uri uri = Uri.parse(personalActUrl);
        Cursor personalAccountCursor = mock(Cursor.class);
        when(mContentResolver.query(uri, null, null,
                new String[]{PhoneServiceConstants.PERSONAL_ACT_KEY_FOR_EMGNCY_DATA},
                null)).thenReturn(personalAccountCursor);
        when(personalAccountCursor.moveToFirst()).thenReturn(true);
        when(personalAccountCursor.getString(
                personalAccountCursor.getColumnIndex(
                        PersonalAccountListenerConstants.COLUMN_DATA_VALUE))).thenReturn("AA");
        List<String> result = mPersonalAccountManager.getEmergencyNumbers();
        Assert.assertNotEquals(Arrays.<String>asList("String"), result);
    }

    /**
     * @brief  test case to run EmergencyNumbers
     * 
     */
    @Test
    public void test_setEmergencyNumbers() throws Exception {
        List<String> list=new ArrayList<>();
        list.add("String");
        ContentResolver mContentResolver = mock(ContentResolver.class);
        setPrivateField("mContentResolver", mContentResolver);
        boolean result = mPersonalAccountManager.setEmergencyNumbers(list);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief  test case to run EmergencyNumbers with mContentResolver null
     *
     */
    @Test
    public void test_setEmergencyNumbers_withContentResolvernull() throws Exception {
        List<String> list=new ArrayList<>();
        list.add("String");
        setPrivateField("mContentResolver", null);
        boolean result = mPersonalAccountManager.setEmergencyNumbers(list);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief  test case to run NotifyPersonalAccountChange
     * 
     */
    @Test
    public void test_notifyPersonalAccountChange() throws Exception {
        mPersonalAccountManager.notifyPersonalAccountChange(0);
    }

    /**
     * @brief Private method to create Object for  InnerClass of PersonalAccountManager
     */
    private Object createInnerClassobject(String innerClassName) throws Exception
    {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.PersonalAccountManager$"+innerClassName);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PersonalAccountManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mPersonalAccountManager);
    }

    /**
     * @brief Testcase for test onServiceConnected method
     */
    @Test
    public void test_onServiceConnected() throws Exception {

        Object personalAccountServiceConnection=createInnerClassobject("PersonalAccountServiceConnection");
        Method privateMethod = null;

        privateMethod = personalAccountServiceConnection.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class,IBinder.class);
        privateMethod.setAccessible(true);

        IBinder iBinder=mock(IBinder.class);
        when(IPersonalAccountListenerService.Stub.asInterface(iBinder)).thenReturn(mIPersonalAccountListenerService);
        privateMethod.invoke(personalAccountServiceConnection,null,iBinder);

    }

    /**
     * @brief Testcase for test onServiceDisconnected method
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {

        Object personalAccountServiceConnection=createInnerClassobject("PersonalAccountServiceConnection");
        Method privateMethod = null;

        privateMethod = personalAccountServiceConnection.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        privateMethod.setAccessible(true);

        ComponentName componentName=mock(ComponentName.class);
        privateMethod.invoke(personalAccountServiceConnection,componentName);

    }

    /**
     * @brief Testcase for test parseJsonData method
     */
    @Test
    public void test_parseJsonData() throws Exception {
        Method privateMethod = null;
        privateMethod = mPersonalAccountManager.getClass().getDeclaredMethod("parseJsonData", String.class);
        privateMethod.setAccessible(true);
        String inputString = "Account Information";
        privateMethod.invoke(mPersonalAccountManager,inputString);
    }

    /**
     * @brief Testcase for test parseJsonData method with emergencyData null
     */
    @Test
    public void test_parseJsonData_withEmergencyDatanull() throws Exception {
        Method privateMethod = null;
        privateMethod = mPersonalAccountManager.getClass().getDeclaredMethod("parseJsonData", String.class);
        privateMethod.setAccessible(true);
        String inputString = null;
        privateMethod.invoke(mPersonalAccountManager,inputString);

    }

}

