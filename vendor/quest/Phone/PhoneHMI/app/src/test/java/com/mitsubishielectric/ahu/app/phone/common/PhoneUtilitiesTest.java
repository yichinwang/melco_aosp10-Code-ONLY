/**
 * @file      PhoneUtilitiesTest.java
 * @brief     Test class for PhoneUtilities class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Prabeesh P
 */
package com.mitsubishielectric.ahu.app.phone.common;

import android.app.Application;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.provider.ContactsContract;
import android.text.BidiFormatter;
import android.widget.ImageView;
import android.widget.TextView;

import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile.ResourceHandler;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.*;

@Config(manifest = Config.NONE)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({LogUtility.class,  PhoneBaseModel.class, ScreenResolution.class, BidiFormatter.class, ResourceHandler.class})
@RunWith(RobolectricTestRunner.class)
public class PhoneUtilitiesTest {

    /**
     * Instance of PowerMockRule
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();

    /**
     * Instance of Context class.
     */
    @Mock
    private Context mContext;

    /**
     * Instance of PhoneUtilities class.
     */
    @InjectMocks
    private PhoneUtilities mPhoneUtilities;

    /**
     * Instance of CallData
     */
    @Mock
    private CallData mCallData;

    /**
     * Instance of PhoneBaseModel
     */
    @Mock
    private PhoneBaseModel mPhoneBaseModel;

    /**
     * Instance of TextView
     */
    @Mock
    TextView mTvDeviceName;

    /**
     * Instance of Resources
     */
    @Mock
    Resources resources;

    /**
     * Constructor of Test class to inject the mock objects
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        Application application = RuntimeEnvironment.application;
        mContext = application.getApplicationContext();
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(6);
        mPhoneBaseModel=mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(mPhoneBaseModel);
        BidiFormatter bidiFormatter=mock(BidiFormatter.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);
        when(bidiFormatter.unicodeWrap(anyString())).thenReturn("a");
    }

    /**
     * @brief Test function used to  test GetFloatFromId
     */
    @Test
    public void test_getFloatFromId() throws Exception {
        float result = mPhoneUtilities.getFloatFromId(null, 0);
        Assert.assertEquals(0f, result, 0);
    }

    /**
     * @brief Test function used to  test GetResourceString
     */
    @Test
    public void test_getResourceString() throws Exception {
        String result = mPhoneUtilities.getResourceString(mContext, null);
        Assert.assertEquals("", result);
    }

    /**
     * @brief Test function used to  test GetResourceString
     */
    @Test
    public void test_getResourceStringContextNull() throws Exception {
        String result = mPhoneUtilities.getResourceString(null, null);
        Assert.assertEquals("", result);
    }
    /**
     * @brief Test function used to  test getIsoCodeFromCountryCode
     */
    @Test
    public void test_getIsoCodeFromCountryCode() throws Exception {
        Method method = PhoneUtilities.class.getDeclaredMethod("getIsoCodeFromCountryCode", int.class);
        method.setAccessible(true);
        method.invoke(mPhoneUtilities, 1);
    }

    /**
     * @brief Test function used to  test getIsoCodeFromCountryCode for custom variant country code
     */
    @Test
    public void test_getIsoCodeFromCountryCodeCustomVariant() throws Exception {
        Method method = PhoneUtilities.class.getDeclaredMethod("getIsoCodeFromCountryCode", int.class);
        method.setAccessible(true);
        method.invoke(mPhoneUtilities, -1);
    }

    /**
     * @brief Test function used to  test GetResourceString
     */
    @Test
    public void test_getResourceStringWithInvalidReference() throws Exception {
        String result = mPhoneUtilities.getResourceString(mContext, -1);
        Assert.assertEquals("", result);
    }

    /**
     * @brief Test function used to  test GetResourceString
     */
    @Test
    public void test_getResourceStringWithReferenceContextNull() throws Exception {
        String result = mPhoneUtilities.getResourceString(null, -1);
        Assert.assertEquals("", result);
    }

    /**
     * @brief Test function used to  test GetScreenSize
     */
    @Test
    public void test_getScreenSize() throws Exception {
        int result = mPhoneUtilities.getScreenSize(mContext);
        Assert.assertEquals(6, result);
    }

    /**
     * @brief Test function used to  test GetScreenSize with null
     */
    @Test
    public void test_getScreenSizeNull() throws Exception {
        int result = mPhoneUtilities.getScreenSize(null);
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Test function used to  test countOfAllSpecialCharacters
     */
    @Test
    public void test_countOfAllSpecialCharacters() throws Exception {
        int result = mPhoneUtilities.countOfAllSpecialCharacters("input");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to  test countOfAllSpecialCharacters with  null
     */
    @Test
    public void test_countOfAllSpecialCharactersNull() throws Exception {
        int result = mPhoneUtilities.countOfAllSpecialCharacters(null);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to  test isCarPlayRecentAndFavoriteRequired
     */
    @Test
    public void test_isCarPlayRecentAndFavoriteRequired() throws Exception {
        boolean result = mPhoneUtilities.isCarPlayRecentAndFavoriteRequired();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used to  test displaySignalStrengthIcon
     */
    @Test
    public void test_displaySignalStrengthIconNull() throws Exception {
        Method method = PhoneUtilities.class
                .getDeclaredMethod("displaySignalStrengthIcon",
                        ImageView.class,
                        Context.class,
                        Integer.TYPE);
        method.setAccessible(true);
        method.invoke(mPhoneUtilities, null, mContext, 1);
    }
    /**
     * @brief Test function used to  test getNormalisedText
     */
    @Test
    public void test_getNormalisedText() throws Exception {
        String result = mPhoneUtilities.getNormalisedText("text");
        Assert.assertEquals("text", result);
    }
    /**
     * @brief Test function used to  test getNormalisedText when text is null
     */
    @Test
    public void test_getNormalisedTextNull() throws Exception {
        String result = mPhoneUtilities.getNormalisedText(null);
        Assert.assertEquals(null, result);
    }
    /**
     * @brief Test function used to  test getVariantSpecificKeypadTabId
     */
    @Test
    public void test_getVariantSpecificKeypadTabId() throws Exception {
        int result = mPhoneUtilities.getVariantSpecificKeypadTabId(mContext);
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Test function used to  test formatPhoneNumber
     */
    @Test
    public void test_formatPhoneNumber() throws Exception {
        String result = mPhoneUtilities.formatPhoneNumber("00");
        Assert.assertEquals("00", result);
    }
    /**
     * @brief Test function used to  test displayBatteryIcon
     */
    @Test
    public void test_displayBatteryIcon() throws Exception {
        Method method = PhoneUtilities.class.getDeclaredMethod("displayBatteryIcon", ImageView.class, Context.class, String.class);
        method.setAccessible(true);
        method.invoke(mPhoneUtilities, null, mContext, "text");
    }
    /**
     * @brief Test function used to  test isTenPointOneLVariant
     */
    @Test
    public void test_isTenPointOneLVariant() throws Exception {
        boolean result = mPhoneUtilities.isTenPointOneLVariant(mContext);
        Assert.assertEquals(false, result);
    }
    /**
     * @brief Test function used to  test isEightPointFour
     */
    @Test
    public void test_isEightPointFour() throws Exception {
        boolean result = mPhoneUtilities.isEightPointFour(mContext);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used to  test getShowStatusOfGoToDeviceManagerFragment
     */
    @Test
    public void test_getShowStatusOfGoToDeviceManagerFragment() throws Exception {
        boolean result = mPhoneUtilities.getShowStatusOfGoToDeviceManagerFragment();
        Assert.assertEquals(false, result);
    }


    /**
     * @brief Test function used to  test ApplyPhoneNumberRuleForRegion for japan
     */
    @Test
    public void test_applyPhoneNumberRuleForRegion_japan() throws Exception {
        PhoneBaseModel phoneBaseModel=mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        when(phoneBaseModel.getRegion()).thenReturn(3);
        when(phoneBaseModel.getVehicleVariant()).thenReturn(101);
        when(phoneBaseModel.getVariantCountryCode()).thenReturn(6);
        String result = mPhoneUtilities.applyPhoneNumberRuleForRegion("a");
        Assert.assertEquals("a", result);
    }

    /**
     * @brief Test function used to  test ApplyPhoneNumberRuleForRegion for korea
     */
    @Test
    public void test_applyPhoneNumberRuleForRegion_korea() throws Exception {
        PhoneBaseModel phoneBaseModel=mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        when(phoneBaseModel.getRegion()).thenReturn(3);
        when(phoneBaseModel.getVehicleVariant()).thenReturn(101);
        when(phoneBaseModel.getVariantCountryCode()).thenReturn(176);
        String result = mPhoneUtilities.applyPhoneNumberRuleForRegion("a");
        Assert.assertEquals("a", result);
    }

    /**
     * @brief Test function used to  test ApplyPhoneNumberRuleForRegion for china
     */
    @Test
    public void test_applyPhoneNumberRuleForRegion_china() throws Exception {
        PhoneBaseModel phoneBaseModel=mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        when(phoneBaseModel.getRegion()).thenReturn(3);
        when(phoneBaseModel.getVehicleVariant()).thenReturn(101);
        when(phoneBaseModel.getVariantCountryCode()).thenReturn(16);
        String result = mPhoneUtilities.applyPhoneNumberRuleForRegion("a");
        Assert.assertEquals("a", result);
    }

    /**
     * @brief Test function used to  test ApplyPhoneNumberRuleForRegion when default
     */
    @Test
    public void test_applyPhoneNumberRuleForRegion_default() throws Exception {
        PhoneBaseModel phoneBaseModel=mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        when(phoneBaseModel.getRegion()).thenReturn(3);
        when(phoneBaseModel.getVehicleVariant()).thenReturn(101);
        when(phoneBaseModel.getVariantCountryCode()).thenReturn(-1);
        String result = mPhoneUtilities.applyPhoneNumberRuleForRegion("a");
        Assert.assertEquals("a", result);
    }

    /**
     * @brief Test function used to  test ApplyPhoneNumberRuleForRegion for other country code
     */
    @Test
    public void test_applyPhoneNumberRuleForRegion_other() throws Exception {
        PhoneBaseModel phoneBaseModel=mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        when(phoneBaseModel.getRegion()).thenReturn(3);
        when(phoneBaseModel.getVehicleVariant()).thenReturn(100);
        String result = mPhoneUtilities.applyPhoneNumberRuleForRegion("a");
        Assert.assertEquals("a", result);
    }

    /**
     * @brief Test function used to  test ApplyPhoneNumberRuleForRegion when not apac
     */
    @Test
    public void test_applyPhoneNumberRuleForRegion_notAPAC() throws Exception {
        PhoneBaseModel phoneBaseModel=mock(PhoneBaseModel.class);
        PowerMockito.mockStatic(PhoneBaseModel.class);
        when(PhoneBaseModel.getInstance()).thenReturn(phoneBaseModel);
        when(phoneBaseModel.getRegion()).thenReturn(0);
        String result = mPhoneUtilities.applyPhoneNumberRuleForRegion("a");
        Assert.assertEquals("a", result);
    }

    /**
     * @brief Test function used to  test ApplyPhoneNumberRuleForRegion when contact number is empty
     */
    @Test
    public void test_applyPhoneNumberRuleForRegion_empty() throws Exception {
        String result = mPhoneUtilities.applyPhoneNumberRuleForRegion("");
        Assert.assertEquals("", result);
    }

    /**
     * @brief Test function used to  test GetContactNameFromRegion
     */
    @Test
    public void test_getContactNameFromRegion() throws Exception {
        String result = mPhoneUtilities.getContactNameFromRegion(PhoneHmiConstants.MARKET_TYPE_APAC,
                "nationalNumber");
        Assert.assertEquals("nationalNumber", result);
    }

    /**
     * @brief Test function used to  test GetContactNameFromRegion
     */
    @Test
    public void test_getContactNameFromRegionNotApac() throws Exception {
        String result = mPhoneUtilities.getContactNameFromRegion(2,
                "nationalNumber");
        Assert.assertEquals("nationalNumber", result);
    }

    /**
     * @brief Test function used to  test GetContactNameFromRegion with null
     */
    @Test
    public void test_getContactNameFromRegionNull() throws Exception {
        String result = mPhoneUtilities.getContactNameFromRegion(0,
                null);
        Assert.assertEquals("", result);
    }

    /**
     * @brief Test function used to  test GetDisplayNameFromRegion with null
     */
    @Test
    public void test_getDisplayNameFromRegionNull() throws Exception {
        String result = mPhoneUtilities.getDisplayNameFromRegion(0, null, null);
        Assert.assertEquals("", result);
    }

    /**
     * @brief Test function used to  test GetDisplayNameFromRegion
     */
    @Test
    public void test_getDisplayNameFromRegion() throws Exception {
        String result = mPhoneUtilities.getDisplayNameFromRegion(0, "firstName", "LastName");
        Assert.assertEquals("firstName LastName", result);
    }

    /**
     * @brief Test function used to  test GetDisplayNameFromRegion
     */
    @Test
    public void test_getDisplayNameFromRegionApac() throws Exception {
        String result = mPhoneUtilities.getDisplayNameFromRegion(3, "firstName", "LastName");
        Assert.assertEquals("LastName firstName", result);
    }

    /**
     * @brief Test function used to  test GetDisplayNameFromRegion
     */
    @Test
    public void test_getDisplayNameFromRegionDefault() throws Exception {
        String result = mPhoneUtilities.getDisplayNameFromRegion(-1, "firstName", "LastName");
        Assert.assertEquals("firstName LastName", result);
    }

    /**
     * @brief Test function used to  test GetDrawableResource with null
     */
    @Test
    public void test_getDrawableResourceNull() throws Exception {
        Drawable result = mPhoneUtilities.getDrawableResource(null, "resourceName");
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test function used to  test GetDrawableResource with null
     */
    @Test
    public void test_getDrawableResource() throws Exception {
        Drawable result = mPhoneUtilities.getDrawableResource(mContext, "resourceName");
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test function used to  test GetDrawableLocalResource with null
     */
    @Test
    public void test_getDrawableLocalResourceNull() throws Exception {
        Drawable result = mPhoneUtilities.getDrawableLocalResource(null, "resourceName");
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test function used to  test GetDrawableLocalResource
     */
    @Test
    public void test_getDrawableLocalResource() throws Exception {
        Drawable result = mPhoneUtilities.getDrawableLocalResource(mContext, "resourceName");
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test function used to  test GetAttributeId with null
     */
    @Test
    public void test_getAttributeIdNull() throws Exception {
        int result = mPhoneUtilities.getAttributeId(null, "resourceName");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to  test GetAttributeId
     */
    @Test
    public void test_getAttributeId() throws Exception {
        int result = mPhoneUtilities.getAttributeId(mContext, "resourceName");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to  test GetResourceColor
     */
    @Test
    public void test_getResourceColor() throws Exception {
        int result = mPhoneUtilities.getResourceColor(mContext, "resourceName");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to  test GetResourceColor with colorCont with null
     */
    @Test
    public void test_getResourceColorCont() throws Exception {
        int result = mPhoneUtilities.getResourceColor(null, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to  test GetResourceDimen with null
     */
    @Test
    public void test_getResourceDimenNull() throws Exception {
        float result = mPhoneUtilities.getResourceDimen(null, "resourceName");
        Assert.assertEquals(0f, result, 0);
    }

    /**
     * @brief Test function used to  test GetResourceDimen
     */
    @Test
    public void test_getResourceDimen() throws Exception {
        float result = mPhoneUtilities.getResourceDimen(mContext, "resourceName");
        Assert.assertEquals(0f, result, 0);
    }

    /**
     * @brief Test function used to  test GetResourceFont with null
     */
    @Test
    public void test_getResourceFontNull() throws Exception {
        Typeface result = mPhoneUtilities.getResourceFont(null, "resourceName");
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test function used to  test GetResourceFont with null
     */
    @Test
    public void test_getResourceFont() throws Exception {
        Typeface result = mPhoneUtilities.getResourceFont(mContext, "resourceName");
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test function used to  test GetDrawableFromResourceHandler with null
     */
    @Test
    public void test_getDrawableFromResourceHandler() throws Exception {
        Drawable sampleDrawable = mock(Drawable.class);
        PowerMockito.mockStatic(ResourceHandler.class);
        when(ResourceHandler.getDrawableImage(anyObject(), anyString())).thenReturn(sampleDrawable);

        Drawable result = mPhoneUtilities.getDrawableFromResourceHandler(mContext, "resourceName");

       Assert.assertEquals(sampleDrawable, result);
    }

    /**
     * @brief Test function used to  test GetResourceId
     */
    @Test
    public void test_getResourceId() throws Exception {
        int result = mPhoneUtilities.getResourceId(mContext, "resourceName");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to  test GetNumberCategoryType with null
     */
    @Test
    public void test_getNumberCategoryType() throws Exception {
        String result = mPhoneUtilities.getNumberCategoryType(null, 0);
        Assert.assertEquals("", result);
    }

    /**
     * @brief Test function used to  test GetNumberCategoryType with type home with null
     */
    @Test
    public void test_getNumberCategoryTypeHome() throws Exception {
        int type = ContactsContract.CommonDataKinds.Phone.TYPE_HOME;
        String result = mPhoneUtilities.getNumberCategoryType(null, type);
        Assert.assertEquals("", result);
    }

    /**
     * @brief Test function used to  test GetNumberCategoryType with type mobile with null
     */
    @Test
    public void test_getNumberCategoryTypeMobile() throws Exception {
        int type = ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE;
        String result = mPhoneUtilities.getNumberCategoryType(null, type);
        Assert.assertEquals("", result);
    }

    /**
     * @brief Test function used to  test GetNumberCategoryType with type work with null
     */
    @Test
    public void test_getNumberCategoryTypeWork() throws Exception {
        int type = ContactsContract.CommonDataKinds.Phone.TYPE_WORK;
        String result = mPhoneUtilities.getNumberCategoryType(null, type);
        Assert.assertEquals("", result);
    }

    /**
     * @brief Test function used to  test GetRoamingStatus
     */
    @Test
    public void test_getRoamingStatus() throws Exception {
        boolean result = mPhoneUtilities.getRoamingStatus(0);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test function used to  test GetRoamingStatus
     */
    @Test
    public void test_getRoamingStatusEMEA() throws Exception {
        boolean result = mPhoneUtilities.getRoamingStatus(1);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used to  test GetFormattedCallTime
     */
    @Test
    public void test_getFormattedCallTime() throws Exception {
        Calendar calendar=mock(Calendar.class);
        PowerMockito.mockStatic(Calendar.class);
        when(Calendar.getInstance()).thenReturn(calendar);
        when(calendar.get(Calendar.HOUR_OF_DAY)).thenReturn(11);
        String inputCallDateTime = "2022-12-01 12:00:00";
        String result = mPhoneUtilities.getFormattedCallTime(mContext, inputCallDateTime, "callDate");
        String expectedOutput = "December 1,2022";
        Assert.assertEquals(expectedOutput, result);
    }
    /**
     * @brief Test function used to  test GetFormattedCallTime with null
     */
    @Test
    public void test_getFormattedCallTimeNull() throws Exception {
        String result = mPhoneUtilities.getFormattedCallTime(null, null, null);
        Assert.assertEquals("", result);
    }
    /**
     * @brief Test function used to  test GetContactImage with null
     */
    @Test
    public void test_getContactImageNull() throws Exception {
        Bitmap result = mPhoneUtilities.getContactImage(null, 0);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test function used to  test GetContactImage with null
     */
    @Test
    public void test_getContactImage() throws Exception {
        Bitmap result = mPhoneUtilities.getContactImage(mContext, 0);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test function used to  test GetCallCount
     */
    @Test
    public void test_getCallCount() throws Exception {
        List<CallData> mCallDataList = new ArrayList<>();
        CallData callData = new CallData(4,"8787665544",
                4,"12:34:AD:55","91",true,
                true,true,true);
        mCallDataList.add(callData);
        int result = mPhoneUtilities.getCallCount(mCallDataList);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used to  test FormatCallDuration
     */
    @Test
    public void test_formatCallDuration() throws Exception {
        String result = mPhoneUtilities.formatCallDuration(0L);
        Assert.assertEquals("00:00", result);
    }
    /**
     * @brief Test function used to  test FormatCallDuration
     */
    @Test
    public void test_formatCallDurationNull() throws Exception {
        String result = mPhoneUtilities.formatCallDuration(0);
        Assert.assertEquals("00:00", result);
    }
    /**
     * @brief Test function used to  test CallStateMsgDisplay
     */
    @Test
    public void test_callStateMsgDisplay() throws Exception {
        String result = mPhoneUtilities.callStateMsgDisplay(-1, mContext, "devInfo");
        Assert.assertEquals("", result);
    }

    /**
     * @brief Test function used to  test CallStateMsgDisplay with call state terminated
     */
    @Test
    public void test_callStateMsgDisplayCallStateTerminated() throws Exception {
        int type = CallData.CALL_STATE_TERMINATED;
        String result = mPhoneUtilities.callStateMsgDisplay(type, mContext, "devInfo");
        Assert.assertEquals("", result);
    }

    /**
     * @brief Test function used to  test CallStateMsgDisplay with call state active
     */
    @Test
    public void test_callStateMsgDisplayCallStateActive() throws Exception {
        int type = CallData.CALL_STATE_ACTIVE;
        String result = mPhoneUtilities.callStateMsgDisplay(type, mContext, "devInfo");
        Assert.assertEquals("", result);
    }

    /**
     * @brief Test function used to  test CallStateMsgDisplay with call state dialing
     */
    @Test
    public void test_callStateMsgDisplayCallStateDialing() throws Exception {
        int type = CallData.CALL_STATE_DIALING;
        String result = mPhoneUtilities.callStateMsgDisplay(type, mContext, "devInfo");
        Assert.assertEquals("", result);
    }

    /**
     * @brief Test function used to  test CallStateMsgDisplay with call state hold
     */
    @Test
    public void test_callStateMsgDisplayCallStateHold() throws Exception {
        int type = CallData.CALL_STATE_HOLD;
        String result = mPhoneUtilities.callStateMsgDisplay(type, mContext, "devInfo");
        Assert.assertEquals("", result);
    }

    /**
     * @brief Test function used to  test CheckDeviceName
     */
    @Test
    public void test_checkDeviceName() throws Exception {
        String result = mPhoneUtilities.checkDeviceName(mContext, "deviceName");
        Assert.assertEquals("deviceName", result);
    }
    /**
     * @brief Test function used to  test CheckDeviceName when device name is null
     */
    @Test
    public void test_checkDeviceNameNull() throws Exception {
        String result = mPhoneUtilities.checkDeviceName(mContext, null);
        Assert.assertEquals("", result);
    }
    /**
     * @brief Test function used to  test IsEightPointFourOrTenPointOneVariant with null
     */
    @Test
    public void test_isEightPointFourOrTenPointOneVariant() throws Exception {
        boolean result = mPhoneUtilities.isEightPointFourOrTenPointOneVariant(null);
        Assert.assertEquals(false, result);
    }
    /**
     * @brief Test function used to  test isTenPointTwoFiveOrSevenVariant with null
     */
    @Test
    public void test_isTenPointTwoFiveOrSevenVariantNULL() throws Exception {
        boolean result = mPhoneUtilities.isTenPointTwoFiveOrSevenVariant(null);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test function used to  test isTenPointTwoFiveOrSevenVariant
     */
    @Test
    public void test_isTenPointTwoFiveOrSevenVariant() throws Exception {
        boolean result = mPhoneUtilities.isTenPointTwoFiveOrSevenVariant(mContext);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test function used to  test IsTenPointOnePortraitVariant with null
     */
    @Test
    public void test_isTenPointOnePortraitVariantNull() throws Exception {
        boolean result = mPhoneUtilities.isTenPointOnePortraitVariant(null);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test function used to  test IsTenPointOnePortraitVariant
     */
    @Test
    public void test_isTenPointOnePortraitVariant() throws Exception {
        boolean result = mPhoneUtilities.isTenPointOnePortraitVariant(mContext);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test function used to  test GetContactInitialName
     */
    @Test
    public void test_getContactInitialName() throws Exception {
        String result = mPhoneUtilities.getContactInitialName("firstName", "lastName", 0);
        Assert.assertEquals("FL", result);
    }

    /**
     * @brief Test function used to  test GetShowStatusOfNoPhoneConnectedScreen
     */
    @Test
    public void test_getShowStatusOfNoPhoneConnectedScreen() throws Exception {
        boolean result = mPhoneUtilities.getShowStatusOfNoPhoneConnectedScreen();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test function used to  test DisplayBatteryCharge with null
     */
    @Test
    public void test_displayBatteryCharge() throws Exception {
        mPhoneUtilities.displayBatteryCharge(0, null, null);
    }
    /**
     * @brief Test function used to  test displayBatteryCharge with strength one with null
     */
    @Test
    public void test_displayBatteryChargeSignalLevelZero() throws Exception {
        int type = PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_ZERO;
        mPhoneUtilities.displayBatteryCharge(type, null, mContext);
    }
    /**
     * @brief Test function used to  test displayBatteryCharge with strength one with null
     */
    @Test
    public void test_displayBatteryChargeSignalLevelOne() throws Exception {
        int type = PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_ONE;
        mPhoneUtilities.displayBatteryCharge(type, null, mContext);
    }

    /**
     * @brief Test function used to  test displayBatteryCharge with strength two with null
     */
    @Test
    public void test_displayBatteryChargeSignalLevelTwo() throws Exception {
        int type = PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_TWO;
        mPhoneUtilities.displayBatteryCharge(type, null, mContext);
    }

    /**
     * @brief Test function used to  test displayBatteryCharge with strength three with null
     */
    @Test
    public void test_displayBatteryChargeSignalLevelThree() throws Exception {
        int type = PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_THREE;
        mPhoneUtilities.displayBatteryCharge(type, null, mContext);
    }

    /**
     * @brief Test function used to  test displayBatteryCharge with strength four with null
     */
    @Test
    public void test_displayBatteryChargeSignalLevelFour() throws Exception {
        int type = PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_FOUR;
        mPhoneUtilities.displayBatteryCharge(type, null, mContext);
    }

    /**
     * @brief Test function used to  test displayBatteryCharge with strength five with null
     */
    @Test
    public void test_displayBatteryChargeSignalLevelFive() throws Exception {
        int type = PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_FIVE;
        mPhoneUtilities.displayBatteryCharge(type, null, mContext);
    }

    /**
     * @brief Test function used to  test displayBatteryCharge default with null
     */
    @Test
    public void test_displayBatteryChargeDefault() throws Exception {
        int type = -1;
        mPhoneUtilities.displayBatteryCharge(type, null, mContext);
    }


    /**
     * @brief Test function used to  test displayBatteryCharge with signal strength one and with context as null
     */
    @Test
    public void test_displayBatteryChargeLevelZeroWithContextNull() throws Exception {
        int type = PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_ZERO;
        mPhoneUtilities.displayBatteryCharge(type, null, null);
    }

    /**
     * @brief Test function used to  test displayBatteryCharge with signal strength one and with context as null
     */
    @Test
    public void test_displayBatteryChargeLevelOneWithContextNull() throws Exception {
        int type = PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_ONE;
        mPhoneUtilities.displayBatteryCharge(type, null, null);
    }

    /**
     * @brief Test function used to  test displayBatteryCharge with signal strength two and with context as null
     */
    @Test
    public void test_displayBatteryChargeLevelTwoWithContextNull() throws Exception {
        int type = PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_TWO;
        mPhoneUtilities.displayBatteryCharge(type, null, null);
    }

    /**
     * @brief Test function used to  test displayBatteryCharge with signal strength three and with context as null
     */
    @Test
    public void test_displayBatteryChargeLevelThreeWithContextNull() throws Exception {
        int type = PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_THREE;
        mPhoneUtilities.displayBatteryCharge(type, null, null);
    }

    /**
     * @brief Test function used to  test displayBatteryCharge with signal strength four and with context as null
     */
    @Test
    public void test_displayBatteryChargeLevelFourWithContextNull() throws Exception {
        int type = PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_FOUR;
        mPhoneUtilities.displayBatteryCharge(type, null, null);
    }

    /**
     * @brief Test function used to  test displayBatteryCharge with signal strength five and with context as null
     */
    @Test
    public void test_displayBatteryChargeLevelFiveWithContextNull() throws Exception {
        int type = PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_FIVE;
        mPhoneUtilities.displayBatteryCharge(type, null, null);
    }

    /**
     * @brief Test function used to  test displayBatteryCharge with signal strength five and with context as null
     */
    @Test
    public void test_displayBatteryChargeLevelDefaultWithContextNull() throws Exception {
        int type = -1;
        mPhoneUtilities.displayBatteryCharge(type, null, null);
    }

    /**
     * @brief Test function used to  test displayBatteryChargeLevelFiveWithContextNull
     *
     * when charge level is zero for 10.1L screen
     */
    @Test
    public void test_test_displayBatteryChargeLevelZero_tenPointOneL() throws Exception {
        int type = PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_ZERO;
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(7);
        mPhoneUtilities.displayBatteryCharge(type, null, mContext);
    }
    /**
     * @brief Test function used to  test displayBatteryCharge
     * when charge level is one for 10.1L screen
     */
    @Test
    public void test_test_displayBatteryChargeLevelOne_tenPointOneL() throws Exception {
        int type = PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_ONE;
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(7);
        mPhoneUtilities.displayBatteryCharge(type, null, mContext);
    }
    /**
     * @brief Test function used to  test displayBatteryCharge
     * when charge level is two for 10.1L screen
     */
    @Test
    public void test_test_displayBatteryChargeLevelTwo_tenPointOneL() throws Exception {
        int type = PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_TWO;
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(7);
        mPhoneUtilities.displayBatteryCharge(type, null, mContext);
    }
    /**
     * @brief Test function used to  test displayBatteryCharge
     * when charge level is three for 10.1L screen
     */
    @Test
    public void test_test_displayBatteryChargeLevelThree_tenPointOneL() throws Exception {
        int type = PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_THREE;
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(7);
        mPhoneUtilities.displayBatteryCharge(type, null, mContext);
    }

    /**
     * @brief Test function used to  test displayBatteryCharge
     * when charge level is four for 10.1L screen
     */
    @Test
    public void test_test_displayBatteryChargeLevelFour_tenPointOneL() throws Exception {
        int type = PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_FOUR;
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(7);
        mPhoneUtilities.displayBatteryCharge(type, null, mContext);
    }

    /**
     * @brief Test function used to  test displayBatteryCharge
     * when charge level is five for 10.1L screen
     */
    @Test
    public void test_test_displayBatteryChargeLevelFive_tenPointOneL() throws Exception {
        int type = PhoneHmiConstants.BatteryLevel.BATTERY_LEVEL_FIVE;
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(7);
        mPhoneUtilities.displayBatteryCharge(type, null, mContext);
    }

    /**
     * @brief Test function used to  test displayBatteryCharge
     *when charge level is default for 10.1L screen
     */
    @Test
    public void test_test_displayBatteryChargeLevelDefault_tenPointOneL() throws Exception {
        int type = -1;
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(7);
        mPhoneUtilities.displayBatteryCharge(type, null, mContext);
    }


    /**
     * @brief Test function used to test DisplaySignalStrength
     */
    @Test
    public void test_displaySignalStrength() throws Exception {
        mPhoneUtilities.displaySignalStrength(0,
                null, mContext);
    }

    /**
     * @brief Test function used to test displaySignalStrength when signal level is one for 10.1L
     */
    @Test
    public void test_displaySignalStrengthLevelOne_tenPointOneL() throws Exception {
        int type = PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_ONE;
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(7);
        mPhoneUtilities.displaySignalStrength(type, null, mContext);
    }

    /**
     * @brief Test function used to test displaySignalStrength  when signal level is two for 10.1L
     */
    @Test
    public void test_displaySignalStrengthLevelTwo_tenPointOneL() throws Exception {
        int type = PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_TWO;
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(7);
        mPhoneUtilities.displaySignalStrength(type, null, mContext);
    }

    /**
     * @brief Test function used to test displaySignalStrengthLevel when signal level is three for 10.1L
     */
    @Test
    public void test_displaySignalStrengthLevelThree_tenPointOneL() throws Exception {
        int type = PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_THREE;
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(7);
        mPhoneUtilities.displaySignalStrength(type, null, mContext);
    }
    /**
     * @brief Test function used to test displaySignalStrengthLevel when signal level is four for 10.1L
     */
    @Test
    public void test_displaySignalStrengthLevelFour_tenPointOneL() throws Exception {
        int type = PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_FOUR;
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(7);
        mPhoneUtilities.displaySignalStrength(type, null, mContext);
    }
    /**
     * @brief Test function used to test displaySignalStrengthLevel when signal level is five for 10.1L
     */
    @Test
    public void test_displaySignalStrengthLevelFive_tenPointOneL() throws Exception {
        int type = PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_FIVE;
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(7);
        mPhoneUtilities.displaySignalStrength(type, null, mContext);
    }

    /**
     * @brief Test function used to test displaySignalStrengthLevel when signal level is default for 10.1L
     */
    @Test
    public void test_displaySignalStrengthLevelDefault_tenPointOneL() throws Exception {
        int type = -1;
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(7);
        mPhoneUtilities.displaySignalStrength(type, null, mContext);
    }

    /**
     * @brief Test function used to  test DisplaySignalStrength when signal level is zero for variant is 10.25
     */
    @Test
    public void test_displaySignalStrength_isTenPointTwoFiveVariant() throws Exception {
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(5);
        mPhoneUtilities.displaySignalStrength(0, null, mContext);
    }

    /**
     * @brief Test function used to  test DisplaySignalStrength with signal strength one when variant is 10.25
     */
    @Test
    public void test_displaySignalStrengthSignalLevelOne_isTenPointTwoFiveVariant() throws Exception {
        int type = PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_ONE;
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(5);
        mPhoneUtilities.displaySignalStrength(type, null, mContext);
    }

    /**
     * @brief Test function used to  test DisplaySignalStrength with signal strength two when variant is 10.25
     */
    @Test
    public void test_displaySignalStrengthSignalLevelTwo_isTenPointTwoFiveVariant() throws Exception {
        int type = PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_TWO;
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(5);
        mPhoneUtilities.displaySignalStrength(type, null, mContext);
    }

    /**
     * @brief Test function used to  test DisplaySignalStrength with signal strength three when variant is 10.25
     */
    @Test
    public void test_displaySignalStrengthSignalLevelThree_isTenPointTwoFiveVariant() throws Exception {
        int type = PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_THREE;
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(5);
        mPhoneUtilities.displaySignalStrength(type, null, mContext);
    }

    /**
     * @brief Test function used to  test DisplaySignalStrength with signal strength four when variant is 10.25
     */
    @Test
    public void test_displaySignalStrengthSignalLevelFour_isTenPointTwoFiveVariant() throws Exception {
        int type = PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_FOUR;
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(5);
        mPhoneUtilities.displaySignalStrength(type, null, mContext);
    }

    /**
     * @brief Test function used to  test DisplaySignalStrength with signal strength five when variant is 10.25
     */
    @Test
    public void test_displaySignalStrengthSignalLevelFive_isTenPointTwoFiveVariant() throws Exception {
        int type = PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_FIVE;
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(5);
        mPhoneUtilities.displaySignalStrength(type, null, mContext);
    }

    /**
     * @brief Test function used to  test displaySignalStrength with signal strength one
     */
    @Test
    public void test_displaySignalStrengthSignalLevelOne() throws Exception {
        int type = PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_ONE;
        mPhoneUtilities.displaySignalStrength(type, null, mContext);
    }

    /**
     * @brief Test function used to  test displaySignalStrength with signal strength two
     */
    @Test
    public void test_displaySignalStrengthSignalLevelTwo() throws Exception {
        int type = PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_TWO;
        mPhoneUtilities.displaySignalStrength(type, null, mContext);
    }

    /**
     * @brief Test function used to  test displaySignalStrength with signal strength three
     */
    @Test
    public void test_displaySignalStrengthSignalLevelThree() throws Exception {
        int type = PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_THREE;
        mPhoneUtilities.displaySignalStrength(type, null, mContext);
    }

    /**
     * @brief Test function used to  test displaySignalStrength with signal strength four
     */
    @Test
    public void test_displaySignalStrengthSignalLevelFour() throws Exception {
        int type = PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_FOUR;
        mPhoneUtilities.displaySignalStrength(type, null, mContext);
    }

    /**
     * @brief Test function used to  test displaySignalStrength with signal strength five
     */
    @Test
    public void test_displaySignalStrengthSignalLevelFive() throws Exception {
        int type = PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_FIVE;
        mPhoneUtilities.displaySignalStrength(type, null, mContext);
    }

    /**
     * @brief Test function used to  test displaySignalStrength with signal strength one and with context as null
     */
    @Test
    public void test_displaySignalStrengthLevelOneWithContextNull() throws Exception {
        int type = PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_ONE;
        mPhoneUtilities.displaySignalStrength(type, null, null);
    }

    /**
     * @brief Test function used to  test displaySignalStrength with signal strength two and with context as null
     */
    @Test
    public void test_displaySignalStrengthLevelTwoWithContextNull() throws Exception {
        int type = PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_TWO;
        mPhoneUtilities.displaySignalStrength(type, null, null);
    }

    /**
     * @brief Test function used to  test displaySignalStrength with signal strength three and with context as null
     */
    @Test
    public void test_displaySignalStrengthLevelThreeWithContextNull() throws Exception {
        int type = PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_THREE;
        mPhoneUtilities.displaySignalStrength(type, null, null);
    }

    /**
     * @brief Test function used to  test displaySignalStrength with signal strength four and with context as null
     */
    @Test
    public void test_displaySignalStrengthLevelFourWithContextNull() throws Exception {
        int type = PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_FOUR;
        mPhoneUtilities.displaySignalStrength(type, null, null);
    }

    /**
     * @brief Test function used to  test displaySignalStrength with signal strength five and with context as null
     */
    @Test
    public void test_displaySignalStrengthLevelFiveWithContextNull() throws Exception {
        int type = PhoneHmiConstants.SignalLevel.SIGNAL_LEVEL_FIVE;
        mPhoneUtilities.displaySignalStrength(type, null, null);
    }

    /**
     * @brief Test function used to  test displaySignalStrength  default signal strength with mContext is null
     */
    @Test
    public void test_displaySignalStrengthDefaultWithContextNull() throws Exception {
        int type = -1;
        mPhoneUtilities.displaySignalStrength(type, null, null);
    }

    /**
     * @brief Test function used to  test getSectionName
     */
    @Test
    public void test_getSectionName() throws Exception {
        String result = mPhoneUtilities.getSectionName(0, null);
        Assert.assertEquals(result, "");

    }

    /**
     * @brief Test function used to  test normaliseText
     */
    @Test
    public void test_normaliseText() throws Exception {
        String result = mPhoneUtilities.normaliseText("text");
        Assert.assertEquals(result, "TEXT");

    }

    /**
     * @brief Test function used to  test isdeviceNameTruncated
     */
    @Test
    public void test_isDeviceNameTruncated() throws Exception {
        Boolean result = mPhoneUtilities.isdeviceNameTruncated(mTvDeviceName,"text", 1);
        Assert.assertEquals(result, false);
    }

    /**
     * @brief Test function used to  test getDeviceNameWidth
     */
    @Test
    public void test_getDeviceNameWidth() throws Exception {
        int result = mPhoneUtilities.getDeviceNameWidth(true, null, true, true);
        Assert.assertEquals(result, 0);
    }

    /**
     * @brief Test function used to  test unicodeWrap
     */
    @Test
    public void test_unicodeWrap() throws Exception {
        BidiFormatter bidiFormatter=mock(BidiFormatter.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);
        when(bidiFormatter.unicodeWrap(anyString())).thenReturn("text");
        String result = mPhoneUtilities.unicodeWrap("text");
        Assert.assertEquals(result, "text");
    }

    /**
     * @brief Test function used to  test isLatamVariant
     */
    @Test
    public void test_isLatamVariant() throws Exception {
        Boolean result = mPhoneUtilities.isLatamVariant(0, mContext);
        Assert.assertEquals(result, false);
    }

    /**
     * @brief Test function used to  test getDeviceNameTranslationText when context is null
     */
    @Test
    public void test_getDeviceNameTranslationText() throws Exception {
        String result = mPhoneUtilities.getDeviceNameTranslationText("devicename", null, true, "text");
        Assert.assertEquals(result, "devicename");
    }

    /**
     * @brief Test function used to  test getDeviceNameTranslationText
     */
    @Test
    public void test_getDeviceNameTranslationText_withContext() throws Exception {
        String result = mPhoneUtilities.getDeviceNameTranslationText("devicename", mContext, true, "text");
        Assert.assertEquals(result, "");

    }

    /**
     * @brief Test function used to  test findSearchTextLengthFromFormattedResult
     */
    @Test
    public void test_findSearchTextLengthFromFormattedResult() throws Exception {
        int result = mPhoneUtilities.findSearchTextLengthFromFormattedResult("Searchnumner", "number");
        Assert.assertEquals(result, 6);
    }

    /**
     * @brief Test function used to  test isSpecialCharacterPresent
     */
    @Test
    public void test_isSpecialCharacterPresent() throws Exception {
        mPhoneUtilities.isSpecialCharacterPresent("phoneNumber");
    }

    /**
     * @brief Test function used to  test getPhoneNumberDisplayFormatForRegion
     */
    @Test
    public void test_getPhoneNumberDisplayFormatForRegion() throws Exception {
        int[] arrayCountryCode = {100, 8};
        String[] phoneNumber = {"+39066784343", "02032293753"};
        String[] arrayActualNumber = {"+39 06 678 4343","02032293753"};
        for (int i = 0; i < arrayCountryCode.length; i++) {
            String result = PhoneUtilities.getPhoneNumberDisplayFormatForRegion(arrayCountryCode[i], phoneNumber[i]);
            Assert.assertEquals(result,arrayActualNumber[i]);
        }
    }

    /**
     * @brief Test function used to  test getPhoneNumberDisplayFormatForRegion with null contact number.
     */
    @Test
    public void test_getPhoneNumberDisplayFormatForRegionNull() throws Exception {
        int countryCode = 100;
        String actualNumber = "";
        String result = PhoneUtilities.getPhoneNumberDisplayFormatForRegion(countryCode, null);
        Assert.assertEquals(result, actualNumber);
    }

    /**
     * @brief Test function used to  test getAsYouTypeNumberFormatForRegion.
     */
    @Test
    public void test_getContactAsYouTypeNumberFromRegion() throws Exception {
        String phoneNumber = "+39066784343";
        String result = PhoneUtilities.getAsYouTypeNumberFormatForRegion(100, phoneNumber);
        Assert.assertEquals(result,"+39 06 678 4343");
    }

    /**
     * @brief Test function used to  test getTimerStatusOfCarLifeNoPhoneConnectedPopup
     */
    @Test
    public void test_getTimerStatusOfCarLifeNoPhoneConnectedPopup() throws Exception {
        Boolean result = mPhoneUtilities.getTimerStatusOfCarLifeNoPhoneConnectedPopup();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test function used to  test getMaxDeviceNameSizeLimit when multi phone is enabled
     */
    @Test
    public void test_getMaxDeviceNameSizeLimit_multiPhoneEnabled() throws Exception {
        int result = mPhoneUtilities.getMaxDeviceNameSizeLimit(mContext, true);
        Assert.assertEquals(6, result);
    }

    /**
     * @brief Test function used to  test getMaxDeviceNameSizeLimit
     */
    @Test
    public void test_getMaxDeviceNameSizeLimit() throws Exception {
        int result = mPhoneUtilities.getMaxDeviceNameSizeLimit(mContext, false);
        Assert.assertEquals(10, result);
    }

    /**
     * @brief Test function used to  test getCarLifeActivityClosedStatus
     */
    @Test
    public void test_getCarLifeActivityClosedStatus() throws Exception {
        Boolean result = mPhoneUtilities.getCarLifeActivityClosedStatus();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test function used for isTempDevice
     */
    @Test
    public void test_isTempDevice() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setBluetoothAddress(null);
        deviceData.setProjectionCapabilities("android_auto");
        Assert.assertTrue(mPhoneUtilities.isTempDevice(deviceData));
    }

    @Test
    public void test_checkDateBelongsToLastWeek() throws Exception{
        Date logDate = mock(Date.class);
        Date toDate = mock(Date.class);
        Method method = mPhoneUtilities.getClass().getDeclaredMethod("checkDateBelongsToLastWeek", Date.class, Date.class);
        method.setAccessible(true);
        method.invoke(mPhoneBaseModel, logDate,toDate);

    }
}

