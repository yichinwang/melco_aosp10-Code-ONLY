package com.mitsubishielectric.ahu.appservice.phoneservice.data.common;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Message;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.EmergencyConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceData;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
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

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Class used to test PhoneServiceUtilities
 */
@RunWith(RobolectricTestRunner.class)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({ScreenResolution.class, VehicleConfigManager.class, PhoneServiceManager.class})
public class PhoneServiceUtilitiesTest {

    /**
     * Instance of PowerMockRule.git add
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();

    /**
     * Instance of LogUtility
     */
    @Mock
    LogUtility sLoggerInstance;

    /**
     * Instance of Context
     */
    @Mock
    Context mContext;

    /**
     * Instance of Intent
     */
    @Mock
    private Intent mIntent;
    /**
     * Instance of Bundle
     */
    @Mock
    private Bundle mBundle;

    /**
     * Instance of PackageManager
     */
    @Mock
    private PackageManager mPackageManager;

    /**
     * Instance of VehicleConfigManager class.
     */
    VehicleConfigManager mVehicleConfigManager;

    /**
     * Instance of PhoneServiceUtilities
     */
    @InjectMocks
    PhoneServiceUtilities phoneServiceUtilities;

    /**
     * @brief setUp method to initialize all objects
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        phoneServiceUtilities=new PhoneServiceUtilities(mContext);
        ScreenResolution screenResolution=mock(ScreenResolution.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        when(ScreenResolution.getInstance(mContext)).thenReturn(screenResolution);
        when(screenResolution.getScreenSize()).thenReturn(6);
        mPackageManager=mock(PackageManager.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        mVehicleConfigManager = mock(VehicleConfigManager.class);
        PowerMockito.mockStatic(PhoneServiceManager.class);
        when(VehicleConfigManager.getInstance()).thenReturn(mVehicleConfigManager);
    }
    /**
     * @brief Test case for SendIntentToHmi
     */
    @Test
    public void test_sendIntentToHmi() throws Exception {
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        phoneServiceUtilities.sendIntentToHmi(null, null);
    }
    /**
     * @brief Test case for handleSendIntentToHmi
     */
    @Test
    public void test_handleSendIntentToHmi() throws Exception {
        when(mContext.getPackageManager()).thenReturn(mPackageManager);

        when(mPackageManager.queryBroadcastReceivers(any(),anyInt())).thenReturn(null);
        phoneServiceUtilities.handleSendIntentToHmi(mIntent, mBundle);
    }
    /**
     * @brief Test case for getByteConversion
     */
    @Test
    public void test_getByteConversion() throws Exception {
        int result = PhoneServiceUtilities.getByteConversion(null);
        Assert.assertEquals(0, result);
    }
    /**
     * @brief Test case for checkAlphaNumericCharacters
     */
    @Test
    public void test_checkAlphaNumericCharacters() throws Exception {
        boolean result = PhoneServiceUtilities.checkAlphaNumericCharacters("characterSequences");
        Assert.assertEquals(true, result);
    }
    /**
     * @brief Test case for convertIntoIpcCallType
     */
    @Test
    public void test_convertIntoIpcCallType() throws Exception {
        PhoneServiceUtilities.convertIntoIpcCallType(1);
        PhoneServiceUtilities.convertIntoIpcCallType(2);
        PhoneServiceUtilities.convertIntoIpcCallType(3);
        int result = PhoneServiceUtilities.convertIntoIpcCallType(0);

        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test case for formatContactNameForRegion
     */
    @Test
    public void test_formatContactNameForRegion() throws Exception {
        String result = PhoneServiceUtilities.formatContactNameForRegion(3, "contact Name");
        Assert.assertEquals("contactName", result);
    }

    /**
     * @brief Test case for formatContactNameForRegion with contactName is null
     */
    @Test
    public void test_formatContactNameForRegion_null() throws Exception {
        String result = PhoneServiceUtilities.formatContactNameForRegion(3, null);
        Assert.assertEquals("", result);
    }

    /**
     * @brief Test case for isWlVariant
     */
    @Test
    public void test_isWlVariant() throws Exception {
        boolean result = PhoneServiceUtilities.isWlVariant(mContext);
        Assert.assertEquals(result, true);
    }

    /**
     * @brief Test case for isWlVariant with ScreenResolution object null
     */
    @Test
    public void test_isWlVariant_screenResolutionnull() throws Exception {

        when(ScreenResolution.getInstance(mContext)).thenReturn(null);
        boolean result = PhoneServiceUtilities.isWlVariant(mContext);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test case for getContactNameForRegion with region equals 0
     */
    @Test
    public void test_getContactNameForRegion_regionZero() throws Exception {
        String result;
        result = PhoneServiceUtilities.getContactNameForRegion(0, "firstName", "lastName");
        Assert.assertEquals("firstName lastName", result);
    }

    /**
     * @brief Test case for getContactNameForRegion with region equals 3
     */
    @Test
    public void test_getContactNameForRegion_regionThree() throws Exception {
        String result;
        result = PhoneServiceUtilities.getContactNameForRegion(3, "firstName", "lastName");
        Assert.assertEquals("lastNamefirstName", result);
    }

    /**
     * @brief Test case for getContactNameForRegion with region equals -1
     */
    @Test
    public void test_getContactNameForRegion_regionMinusOne() throws Exception {
        String result;
        result = PhoneServiceUtilities.getContactNameForRegion(-1, "firstName", "lastName");
        Assert.assertEquals("firstName lastName", result);
    }

    /**
     * @brief Test case for getContactNameForRegion with firstName and lastName equals null
     */
    @Test
    public void test_getContactNameForRegion_firstNamenull() throws Exception {
        String result = PhoneServiceUtilities.getContactNameForRegion(0, null, null);
        Assert.assertEquals("", result);
    }

    /**
     * @brief Test case for logPrivateData to confirm whether product enabled or not and write log info if false
     */
    @Test
    public void test_logPrivateData_info() throws Exception {
        PhoneServiceUtilities.logPrivateData(228, "message", Log.INFO);
    }

    /**
     * @brief Test case for enforcePersonalInfoPermission
     */
    @Test
    public void test_enforcePersonalInfoPermission() throws Exception {
        PackageManager pm = mock(PackageManager.class);
        when(mContext.getPackageManager()).thenReturn(pm);
        phoneServiceUtilities.enforcePersonalInfoPermission("methodName");
    }

    /**
     * @brief Test case for logPrivateData to confirm whether product enabled or not and write log warn
     */
    @Test
    public void test_logPrivateData_warn() throws Exception {
        PhoneServiceUtilities.logPrivateData(228, "message",Log.WARN);
    }

    /**
     * @brief Test case for logPrivateData to confirm whether product enabled or not and write log warn
     */
    @Test
    public void test_logPrivateData() throws Exception {
        PhoneServiceUtilities.logPrivateData(228, "message", 0);
    }

    /**
     * @brief Test case for getInitials method.
     */
    @Test
    public void test_getInitials() throws Exception {
        Method method = PhoneServiceUtilities.class.getDeclaredMethod("getInitials", String.class);
        method.setAccessible(true);
        method.invoke(phoneServiceUtilities, "asdfghjkl");
    }

    /**
     * @brief Test case for isProductBuildEnabled to determine whether the product build is enabled or not
     */
    @Test
    public void test_isProductBuildEnabled() throws Exception {
        PhoneServiceUtilities.isProductBuildEnabled();
    }

    /**
     * @brief Test case for getProductEnabledStatus used to get current product enabled Status
     */
    @Test
    public void test_getProductEnabledStatus() throws Exception {
        boolean result = PhoneServiceUtilities.getProductEnabledStatus();
        Assert.assertEquals(result,false);
    }

    /**
     * @brief Test case for method  checkApacCharacters
     */
    @Test
    public void test_checkApacCharacters() throws Exception {
        boolean result = PhoneServiceUtilities.checkApacCharacters("123");
        Assert.assertEquals(result, true);
    }

    /**
     * @brief Test case for method  checkApacCharacters with characterSequences has KoreanSubString
     */
    @Test
    public void test_checkApacCharacters_hasKorean() throws Exception {
        boolean result = PhoneServiceUtilities.checkApacCharacters("HANGUL_JAMO");
        Assert.assertEquals(result, false);
    }

    /**
     * @brief Test case for method  hasKoreanSubString
     */
    @Test
    public void test_hasKoreanSubString() throws Exception {
        boolean result = PhoneServiceUtilities.hasKoreanSubString("123");
        Assert.assertEquals(result, false);
    }

    /**
     * @brief Test case for method hasChineseSubString
     */
    @Test
    public void test_hasChineseSubString() throws Exception {
        boolean result = PhoneServiceUtilities.hasChineseSubString("123");
        Assert.assertEquals(result, false);
    }

    /**
     * @brief Test case for method setMarketArea
     */
    @Test
    public void test_setMarketArea() throws Exception {
        phoneServiceUtilities.setMarketArea(1);
    }

    /**
     * @brief Test case for method setUniqueCoreSteeringWheel
     */
    @Test
    public void test_setUniqueCoreSteeringWheel() throws Exception {
        phoneServiceUtilities.setUniqueCoreSteeringWheel(true);
    }

    /**
     * @brief Test case for method getMarketArea
     */
    @Test
    public void test_getMarketArea() throws Exception {
        phoneServiceUtilities.setMarketArea(1);
        int result = phoneServiceUtilities.getMarketArea();
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Test case for method getCountryCode
     */
    @Test
    public void test_getCountryCode() throws Exception {
        int result = phoneServiceUtilities.getCountryCode();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test case for method handleMessage
     */
    @Test
    public void test_handleMessage() throws Exception {
        HashMap<String, PhoneServiceData> hashMap = new HashMap<String, PhoneServiceData>();
        PhoneServiceData data = new PhoneServiceData();
        data.setSendIntentToHmi(new Intent() , new Bundle());
        hashMap.put("id", data);
        Message message = mock(Message.class);
        message.what = PhoneServiceConstants.PhoneHmiNotificationHandlerIndices
                .POPUP_SEND_INTENT_TO_HMI;
        message.obj = null;
        Object obj = createInnerClassObject();
        Method privateMethod = obj.getClass().getDeclaredMethod("handleMessage", Message.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(obj, message);
        message.obj = hashMap;
        privateMethod.invoke(obj, message);
        message.what = -1;
        privateMethod.invoke(obj, message);
    }

    /**
     * @brief Private method to create innerclass object
     */
    public Object createInnerClassObject() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities$PhoneServiceUtilitiesEventHandler");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneServiceUtilities.class);
        constructor.setAccessible(true);
        return constructor.newInstance(phoneServiceUtilities);
    }

    /**
     * @brief Test case for method getScreenSize
     */
    @Test
    public void test_getScreenSize() throws Exception {
        int result = phoneServiceUtilities.getScreenSize(mContext);
        Assert.assertEquals(6, result);
    }

    /**
     * @brief Test case for method getScreenSize with screenResolution null
     */
    @Test
    public void test_getScreenSize_screenResolutionnull() throws Exception {
        when(ScreenResolution.getInstance(mContext)).thenReturn(null);
        int result = phoneServiceUtilities.getScreenSize(mContext);
        Assert.assertEquals(1, result);
    }

    /**
     * @brief Test case for method hasJapaneseSubString
     */
    @Test
    public void test_hasJapaneseSubString() throws Exception {
        String japanese = "ゲユりろゾ";
        Method method = phoneServiceUtilities.getClass().getDeclaredMethod("hasJapaneseSubString", String.class);
        method.setAccessible(true);
        boolean result = (boolean)method.invoke(phoneServiceUtilities , japanese);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test case for method hasJapaneseSubString with invalid string.
     */
    @Test
    public void test_hasJapaneseSubString_withoutJapaneseString() throws Exception {
        String japanese = "123";
        Method method = phoneServiceUtilities.getClass().getDeclaredMethod("hasJapaneseSubString", String.class);
        method.setAccessible(true);
        boolean result = (boolean)method.invoke(phoneServiceUtilities , japanese);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test case for method getApacCountryForSearchBasedOnText with inputString Japanese
     */
    @Test
    public void test_getApacCountryForSearchBasedOnText_inputStringJapanese() throws Exception {
        String japanese;
        japanese = "ゲユりろゾ";
        Assert.assertEquals(EmergencyConstants.COUNTRY_CODE_JAPAN ,
                phoneServiceUtilities.getApacCountryForSearchBasedOnText(japanese));
    }

    /**
     * @brief Test case for method getApacCountryForSearchBasedOnText with inputString Chinese
     */
    @Test
    public void test_getApacCountryForSearchBasedOnText_inputStringChinese() throws Exception {
        String chinese;
        chinese = "西艾弗";
        Assert.assertEquals(EmergencyConstants.COUNTRY_CODE_CHINA_MAINLAND,
                phoneServiceUtilities.getApacCountryForSearchBasedOnText(chinese));
    }

    /**
     * @brief Test case for method getApacCountryForSearchBasedOnText with inputString Korean
     */
    @Test
    public void test_getApacCountryForSearchBasedOnText_inputStringKorean() throws Exception {
        String korean;
        korean = "ㄷㅌ";
        Assert.assertEquals(EmergencyConstants.COUNTRY_CODE_SOUTH_KOREA,
                phoneServiceUtilities.getApacCountryForSearchBasedOnText(korean));
        Assert.assertEquals(PhoneServiceConstants.INVALID_COUNTRY_CODE,
                phoneServiceUtilities.getApacCountryForSearchBasedOnText("ABC"));
    }

    /**
     * @brief Test case for method getApacCountryForSearchBasedOnText with inputString others
     */
    @Test
    public void test_getApacCountryForSearchBasedOnText_inputString() throws Exception {
        Assert.assertEquals(PhoneServiceConstants.INVALID_COUNTRY_CODE,
                phoneServiceUtilities.getApacCountryForSearchBasedOnText("ABC"));
    }

    /**
     * @brief Test case for method getKoreanKeywords.
     */
    @Test
    public void test_getKoreanKeywords() throws Exception {
        String korean = "ㄷㅌ";
        ArrayList<String> stringList = new ArrayList<>();
        stringList.add("ㄷ");
        stringList.add("ㅌ");
        Assert.assertEquals(stringList , phoneServiceUtilities.getKoreanKeywords(korean));
    }

    /**
     * @brief Test case for method getIpcLogLabelFromInfoCode.
     */
    @Test
    public void test_getIpcLogLabelFromInfoCode() throws Exception {
        HashMap<Integer, String >hashMap = new HashMap<Integer, String>();
        hashMap.put(IpcManagerConstants.PhoneInfoCode.INCOMING_CALL, "Incoming call");
        hashMap.put(IpcManagerConstants.PhoneInfoCode.OUTGOING_CALL, "Outgoing call");
        hashMap.put(IpcManagerConstants.PhoneInfoCode.ACTIVE_CALL, "Active Call");
        hashMap.put(IpcManagerConstants.PhoneInfoCode.CALL_ENDED, "Call Ended");
        hashMap.put(IpcManagerConstants.PhoneInfoCode.CALL_HELD, "Call Held");
        hashMap.put(IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_ACTIVE_SECOND_INCOMING, "Multicall 1st Active 2nd Incoming");
        hashMap.put(IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_ACTIVE_SECOND_HELD, "Multicall 1st Active 2nd Held");
        hashMap.put(IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_ACTIVE_SECOND_ENDED, "Multicall 1st Active 2nd Ended");
        hashMap.put(IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_INCOMING_SECOND_OUTGOING, "Multicall 1st Incoming 2nd Outgoing");
        hashMap.put(IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_INCOMING_SECOND_HELD, "Multicall 1st Incoming 2nd Held");
        hashMap.put(IpcManagerConstants.PhoneInfoCode.DOUBLE_CALL_FIRST_OUTGOING_SECOND_HELD, "Multicall 1st Outgoing 2nd Held");
        hashMap.put(IpcManagerConstants.PhoneInfoCode.PHONE_READY, "Phone Ready");
        hashMap.put(IpcManagerConstants.PhoneInfoCode.PHONE_DISCONNECTED, "Phone Disconnected");
        hashMap.put(PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_CALL_ACTIVE, " 16 Call Active or Calling WL");
        hashMap.put(PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_NO_TEXT, " 15 NO TEXT WL");
        hashMap.put(PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_SECOND_PHONE_INCOMING_CALL, " 19 Second Phone Incoming call");
        hashMap.put(PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_INCOMING_CALL, " 3 Call Active or Calling WL");
        hashMap.put(PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_CALL_OUTGOING, " 16 Calling ");
        hashMap.put(PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTICALL_OUTGOING, " 16 Call Active or Calling WL Multicall outgoing");
        hashMap.put(PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTICALL_IGNORE, " 15 NO TEXT WL Multicall ignore ");
        hashMap.put(PhoneServiceConstants.IpcManagerHandlerCallback.IPC_WL_OR_MX_MULTIPHONE_IGNORE, " 15 NO TEXT WL MultiPhone ignore ");
        hashMap.put(IpcManagerConstants.PhoneInfoCode.CLEAR_PHONE, " CLEAR PHONE ");
        hashMap.put(IpcManagerConstants.PhoneInfoCode.OTHER, "");
        for (Map.Entry<Integer, String> entry : hashMap.entrySet()) {
            Assert.assertEquals(entry.getValue(), phoneServiceUtilities.getIpcLogLabelFromInfoCode(entry.getKey()));
        }
    }

    /**
     * @brief Test case for method getVehicleInfo.
     */
    @Test
    public void test_getVehicleInfo() throws Exception {
        Assert.assertEquals("", phoneServiceUtilities.getVehicleInfo());
    }

    /**
     * @brief Test case for method getResourceString.
     */
    @Test
    public void test_getResourceString() throws Exception {
        Context context = mock(Context.class);
        Resources value = mock(Resources.class);
        when(context.getResources()).thenReturn(value);
        when(value.getIdentifier("resourceName", "string", "hmi.common.resources")).thenReturn(1);
        phoneServiceUtilities.getResourceString(context,
                "resourceName");
    }

    /**
     * @brief Test case for isDtOrHdccOrRuAlexaVariant method.
     */
    @Test
    public void test_isDtOrHdccOrRuAlexaVariant() throws Exception {
        Context context = mock(Context.class);
        Field field = PhoneServiceUtilities.class.getDeclaredField("sIsAlexaInstalled");
        field.setAccessible(true);
        field.set(phoneServiceUtilities, true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        when(PhoneServiceManager.getInstance(context)).thenReturn(phoneServiceManager);
        when(phoneServiceManager.notifyVehicleInfo()).thenReturn("AAA");
        phoneServiceUtilities.isDtOrHdccOrRuAlexaVariant(context);
    }

    /**
     * @brief Test case for isDtOrHdccHybridAlexaVariant method.
     */
    @Test
    public void test_isDtOrHdccHybridAlexaVariant() throws Exception {
        Context context = mock(Context.class);
        Field field = PhoneServiceUtilities.class.getDeclaredField("sIsAlexaInstalled");
        field.setAccessible(true);
        field.set(phoneServiceUtilities, true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        when(PhoneServiceManager.getInstance(context)).thenReturn(phoneServiceManager);
        when(phoneServiceManager.notifyVehicleInfo()).thenReturn("AAA");
        phoneServiceUtilities.isDtOrHdccHybridAlexaVariant(context);
    }

    /**
     * @brief Test case for isDt25AlexaVariant method.
     */
    @Test
    public void test_isDt25AlexaVariant() throws Exception {
        Context context = mock(Context.class);
        Field field = PhoneServiceUtilities.class.getDeclaredField("sIsAlexaInstalled");
        field.setAccessible(true);
        field.set(phoneServiceUtilities, true);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        when(PhoneServiceManager.getInstance(context)).thenReturn(phoneServiceManager);
        when(phoneServiceManager.notifyVehicleInfo()).thenReturn("AAA");
        phoneServiceUtilities.isDt25AlexaVariant(context);
    }

    /**
     * @brief Test case for setAlexaInstalledStatus method.
     */
    @Test
    public void test_setAlexaInstalledStatus() throws Exception {
        phoneServiceUtilities.setAlexaInstalledStatus(true);
    }

    /**
     * @brief Test case for getAlexaInstalledStatus method.
     */
    @Test
    public void test_getAlexaInstalledStatus() throws Exception {
        phoneServiceUtilities.getAlexaInstalledStatus();
    }

    /**
     * @brief Test case for method getFinalNormalizedCharacter.
     */
    @Test
    public void test_getFinalNormalizedCharacter() throws Exception {
        Assert.assertNotNull(phoneServiceUtilities.getFinalNormalizedCharacter("inputCharacter"));
    }

    /**
     * @brief Test case for method getContactNameForApacRegionWithSpace.
     */
    @Test
    public void test_getContactNameForApacRegionWithSpace() throws Exception {
        Assert.assertNotNull(phoneServiceUtilities.getContactNameForApacRegionWithSpace("firstName",
                "lastName"));
    }

    /**
     * @brief Test case for method getContactNameForApacRegionWithSpace with parameters null.
     */
    @Test
    public void test_getContactNameForApacRegionWithSpace_withParametersNull() throws Exception {
        Assert.assertNotNull(phoneServiceUtilities.getContactNameForApacRegionWithSpace(null,
               null));
    }

    /**
     * @brief Test case for isDtOrHdccVariant
     */
    @Test
    public void isDtOrHdccVariant() throws Exception {
        Context context = mock(Context.class);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        when(PhoneServiceManager.getInstance(context)).thenReturn(phoneServiceManager);
        when(phoneServiceManager.notifyVehicleInfo()).thenReturn("AAA");
        boolean result = PhoneServiceUtilities.isDtOrHdccVariant(context);
        Assert.assertEquals(result, false);
    }

    /**
     * @brief Test case for isDtOrHdccOrRuVariant
     */
    @Test
    public void isDtOrHdccVehicleModel() throws Exception {
        Context context = mock(Context.class);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        when(PhoneServiceManager.getInstance(context)).thenReturn(phoneServiceManager);
        when(phoneServiceManager.notifyVehicleInfo()).thenReturn("AAA");
        boolean result = PhoneServiceUtilities.isDtOrHdccVehicleModel(context);
        Assert.assertEquals(result, false);
    }

    /**
     * @brief Test case for isDtOrHdccOrRuVariant
     */
    @Test
    public void isDtOrHdccOrRuVariant() throws Exception {
        Context context = mock(Context.class);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        when(PhoneServiceManager.getInstance(context)).thenReturn(phoneServiceManager);
        when(phoneServiceManager.notifyVehicleInfo()).thenReturn("AAA");
        boolean result = PhoneServiceUtilities.isDtOrHdccOrRuVariant(context);
        Assert.assertEquals(result, false);
    }

    /**
     * @brief Test case for isDt25Variant
     */
    @Test
    public void isDt25Variant() throws Exception {
        Context context = mock(Context.class);
        PhoneServiceManager phoneServiceManager = mock(PhoneServiceManager.class);
        when(PhoneServiceManager.getInstance(context)).thenReturn(phoneServiceManager);
        when(phoneServiceManager.notifyVehicleInfo()).thenReturn("AAA");
        boolean result = phoneServiceUtilities.isDt25Variant(context);
        Assert.assertEquals(result, false);
    }
}


