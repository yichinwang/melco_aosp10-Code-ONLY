/**
 * @file PersonalAccountModelTest.java
 * @brief Test class for PersonalAccountModel class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED
 * @author Chinchu Jose A
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.PhoneShortcutManager;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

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
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.mockito.Mockito.*;
/**
 * @brief This class is used for testing PersonalAccountModel.
 */
@Config(manifest = Config.NONE)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest(PhoneShortcutManager.class)
@RunWith(RobolectricTestRunner.class)
public class PersonalAccountModelTest {

    /**
     * Instance of PowerMockRule
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();

    /**
     * Instance of  PhoneCallbackManagerModel.
     */
    @Mock
    PhoneCallbackManagerModel mPhoneCallbackManagerModel;
    /**
     * Instance of ContentResolver.
     */
    @Mock
    ContentResolver mContentResolver;
    /**
     * Instance of  PersonalAccountModel.
     */
    @InjectMocks
    PersonalAccountModel personalAccountModel;
    /**
     * @brief Method used set testcases.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }
    /**
     * @brief Method used set testcases.
     */
    @Test
    public void testGetInstance() throws Exception {
        IPersonalAccountModel result = PersonalAccountModel.getInstance(null);
        Assert.assertNotEquals(0, result);
    }

    /**
     * @brief Test function used to test setListener
     */
    @Test
    public void test_setListener() throws Exception {
        Method method = PersonalAccountModel.class.getDeclaredMethod("setListener");
        method.setAccessible(true);
        method.invoke(personalAccountModel);
    }
    /**
     * @brief Method used test SetLastViewedTab.
     */
    @Test
    public void testSetLastViewedTab() throws Exception {
        personalAccountModel.setLastViewedTab(0);
    }
    /**
     * @brief Method used test test GetLastViewedTab.
     */
    @Test
    public void testGetLastViewedTab() throws Exception {
        int result = personalAccountModel.getLastViewedTab();
        Assert.assertNotEquals(0, result);
    }
    /**
     * @brief Method used test GetPersonalAccountPhoneData.
     */
    @Test
    public void testGetPersonalAccountPhoneData() throws Exception {
        Field field = personalAccountModel.getClass().getDeclaredField("mContentResolver");
        field.setAccessible(true);
        field.set(personalAccountModel,mContentResolver);
        personalAccountModel.getPersonalAccountPhoneData();
    }
    /**
     * @brief Method used test SetPersonalAccountData.
     */
    @Test
    public void testSetPersonalAccountData() throws Exception {
        Field field = personalAccountModel.getClass().getDeclaredField("mContentResolver");
        field.setAccessible(true);
        field.set(personalAccountModel,mContentResolver);
        personalAccountModel.setPersonalAccountData();
    }
    /**
     * @brief Method used test OnPersonalAccountStatusChanged.
     */
    @Test
    public void testOnPersonalAccountStatusChanged() throws Exception {
        PhoneShortcutManager phoneShortcutManager=mock(PhoneShortcutManager.class);
        PowerMockito.mockStatic(PhoneShortcutManager.class);
        when(PhoneShortcutManager.getInstance()).thenReturn(phoneShortcutManager);
        Field field = personalAccountModel.getClass().getDeclaredField("mContentResolver");
        field.setAccessible(true);
        field.set(personalAccountModel,mock(ContentResolver.class));
        personalAccountModel.onPersonalAccountStatusChanged(0);
    }
    /**
     * @brief Method used test AddListener.
     */
    @Test
    public void testAddListener() throws Exception {
        personalAccountModel.addListener();
    }
    /**
     * @brief Method used test syncPersonalShortcutWidgetSizeData.
     */
    @Test
    public void testSyncPersonalShortcutWidgetSizeData() throws Exception {
        Method method = PersonalAccountModel.class.getDeclaredMethod("syncPersonalShortcutWidgetSizeData");
        method.setAccessible(true);
        mContentResolver = mock(ContentResolver.class);
        setPrivateField("mContentResolver",mContentResolver);
        //setPrivateField("persona");
        String personalActUrl = PhoneHmiConstants.PERSONAL_ACT_URL_CONTENT
                + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + PhoneHmiConstants.PERSONAL_ACT_URL_SLASH
                + PersonalAccountListenerConstants.PATH_PHONE;
        Uri uri = Uri.parse(personalActUrl);
        when(mContentResolver.query(uri, null,
                null,
                new String[]{"WIDGET_SIZE"},
                null)).thenReturn(mock(Cursor.class));

        method.invoke(personalAccountModel);
    }
    /**
     * @brief Method used test getPersonalAccountShortcutData.
     */
    @Test
    public void testGetPersonalAccountShortcutData() throws Exception {
        personalAccountModel.getPersonalAccountShortcutData();
    }
    /**
     * @brief Method used test RemoveListener.
     */
    @Test
    public void testRemoveListener() throws Exception {
        personalAccountModel.removeListener();
    }

    /**
     * @brief Method used test parseJsonData.
     */
    @Test
    public void testParseJsonData() throws Exception {
        Method method = PersonalAccountModel.class.getDeclaredMethod("parseJsonData",
                String.class);
        method.setAccessible(true);
        method.invoke(personalAccountModel,  "");
    }
//    /**
//     * @brief Method used test removeWidgetSizeJsonData.
//     */
//    @Test
//    public void testRemoveWidgetSizeJsonData() throws Exception {
//        Method method = PersonalAccountModel.class.getDeclaredMethod("removeWidgetSizeJsonData");
//        method.setAccessible(true);
//        method.invoke(personalAccountModel,1);
//    }

    /**
     * @brief Method used test createJsonData.
     */
    @Test
    public void testCreateJsonData() throws Exception {

        Method method = PersonalAccountModel.class.getDeclaredMethod("createJsonData");
        method.setAccessible(true);
        method.invoke(personalAccountModel);
    }

    /**
     * @brief Method to set value to private fields in Personalaccountmodel
     * @param fieldName: Name of the field
     * @param value: Value for the field
     */
    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = personalAccountModel.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(personalAccountModel, value);

    }
    /**
     * @brief Method used test updateWidgetSize.
     */
    @Test
    public void testUpdateWidgetSize() throws Exception {
        Field field = personalAccountModel.getClass().getDeclaredField("mContentResolver");
        field.setAccessible(true);
        field.set(personalAccountModel,mContentResolver);
        personalAccountModel.updateWidgetSize(1,true,"1");
    }


    /**
     * @brief Method used test syncPersonalShortcutWidgetSizeData.
     */

    @Test
    public void test_syncPersonalShortcutWidgetSizeData() throws Exception{
        setPrivateField("mContentResolver",mock(ContentResolver.class));
        Method method = PersonalAccountModel.class.getDeclaredMethod("syncPersonalShortcutWidgetSizeData");
        method.setAccessible(true);
        method.invoke(personalAccountModel);
    }
    /**
     * @brief Method used test parseShortcutWidgetSizeData.
     */
    @Test
    public void test_parseShortcutWidgetSizeData() throws Exception{
        Method method = PersonalAccountModel.class.getDeclaredMethod("parseShortcutWidgetSizeData",String.class);
        method.setAccessible(true);
        method.invoke(personalAccountModel,"test");
    }
    /**
     * @brief Method used test updateShortCutData.
     */

    @Test
    public void test_updateShortCutData() throws Exception{
        ContentResolver contentResolver = mock(ContentResolver.class);
        String personalActUrl = PhoneHmiConstants.PERSONAL_ACT_URL_CONTENT
                + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + PhoneHmiConstants.PERSONAL_ACT_URL_SLASH
                + PersonalAccountListenerConstants.PATH_PHONE;
        Uri uri = Uri.parse(personalActUrl);
        when(mContentResolver.update(uri, mock(ContentValues.class),
                null, null)).thenReturn(PhoneHmiConstants.PERSONAL_ACT_INVALID_RESULT_INDEX);
        setPrivateField("mContentResolver",contentResolver);
        Method method = personalAccountModel.getClass().getDeclaredMethod("updateShortCutData",int.class, boolean.class, FavoriteContactData.class);
        method.setAccessible(true);
        method.invoke(personalAccountModel,1,true, mock(FavoriteContactData.class));
    }
    /**
     * @brief Method used test updateWidgetSize.
     */

    @Test
    public void test_updateWidgetSize() throws Exception{
        ContentResolver contentResolver = mock(ContentResolver.class);
        String personalActUrl = PhoneHmiConstants.PERSONAL_ACT_URL_CONTENT
                + PersonalAccountListenerConstants.PA_PROVIDER_NAME
                + PhoneHmiConstants.PERSONAL_ACT_URL_SLASH
                + PersonalAccountListenerConstants.PATH_PHONE;
        Uri uri = Uri.parse(personalActUrl);
        when(mContentResolver.update(uri, mock(ContentValues.class),
                null, null)).thenReturn(PhoneHmiConstants.PERSONAL_ACT_INVALID_RESULT_INDEX);
        setPrivateField("mContentResolver",contentResolver);
        Method method = personalAccountModel.getClass().getDeclaredMethod("updateWidgetSize", int.class, boolean.class, String.class);
        method.setAccessible(true);
        method.invoke(personalAccountModel,1,true, "mock(FavoriteContactData.class)");
    }

    /**
     * @brief Method used test readWidgetSizeFromProfile.
     */

    @Test
    public void testReadWidgetSizeFromProfile() throws Exception {
        String result = personalAccountModel.readWidgetSizeFromProfile(1);
        Assert.assertNotEquals(0, result);
    }


}