package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common;

import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Context;
import android.content.Intent;
import android.text.format.DateFormat;

import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;

import java.util.ArrayList;
import java.util.HashMap;

@PrepareForTest({PropertyCmdConstantTest.class ,LogUtility.class})
public class PropertyCmdConstantTest {
    /**
     * Member variable holds Radio setup List.
     */
    ArrayList<Integer> mRadioSetupList;

    /**
     * Member variable holds Sub Cmd Map.
     */
    HashMap<Integer, Integer> mSubCmdMap;
    /**
     * Member variable holds Radio setup List.
     */
    HashMap<Integer, Integer> mDateTimeMap;
    /**
     * Member variable holds  Phone Bluetooth List.
     */
    ArrayList<Integer> mPhoneBluetoothList;
    /**
     * Member variable holds Audio Settings List.
     */
    ArrayList<Integer> mAudioSettingsList;
    /**
     * Member variable holds Camera Settings List.
     */
    ArrayList<Integer> mCameraSettingsList;
    /**
     * Member variable holds Radio Setup Response List.
     */
    ArrayList<Integer> mRadioSetupResponseList;
    /**
     * Member variable holds System Date Time Map List.
     */
    HashMap<Integer, Integer> mSystemDateTimeMap;

    /**
     * Variable to store object of Context
     */
    @Mock
    Context mContext;
    /**
     * Variable to store object of LogUtility
     */

    @Mock
    LogUtility mLogUtility;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(LogUtility.class));
        mRadioSetupList = new PropertyCmdConstant()
                .radioSetupConstant();
    }

    /**
     * @brief Method to test radioSetupConstant method.
     */
    @Test
    public void test_radioSetupConstant() {
        mRadioSetupList = new PropertyCmdConstant()
                .radioSetupConstant();
        Assert.assertNotNull(mRadioSetupList);
    }

    /**
     * @brief Method to test radioSetupConstant method.
     */
    @Test
    public void test_propertyCmdMapConstant() {
        mSubCmdMap = new PropertyCmdConstant()
                .propertyCmdMapConstant();
        Assert.assertNotNull(mSubCmdMap);
    }

    /**
     * @brief Method to test dateAndTimeListConstant method.
     */
   @Test
   public void test_dateAndTimeListConstant() {
     mDateTimeMap = new PropertyCmdConstant().dateAndTimeListConstant(mContext);
     when(DateFormat.is24HourFormat(mContext)).thenReturn(true);
     Assert.assertNotNull(mDateTimeMap);
   }

    /**
     * @brief Method to test phoneBluetoothConstant method.
     */
    @Test
    public void test_phoneBluetoothConstant() {
        mPhoneBluetoothList = new PropertyCmdConstant().phoneBluetoothConstant();
        Assert.assertNotNull(mPhoneBluetoothList);
    }
    /**
     * @brief Method to test audioSettingsConstant method.
     */
    @Test
    public void test_audioSettingsConstant() {
        mAudioSettingsList = new PropertyCmdConstant().audioSettingsConstant();
        Assert.assertNotNull(mAudioSettingsList);
    }

    /**
     * @brief Method to test cameraSettingsConstant method.
     */
    @Test
    public void test_cameraSettingsConstant() {
        mCameraSettingsList = new PropertyCmdConstant().cameraSettingsConstant();
        Assert.assertNotNull(mCameraSettingsList);
    }

    /**
     * @brief Method to test radioSetupResponseConstant method.
     */
    @Test
    public void test_radioSetupResponseConstant() {
        mRadioSetupResponseList = new PropertyCmdConstant().radioSetupResponseConstant();
        Assert.assertNotNull(mRadioSetupResponseList);
    }

    /**
     * @brief Method to test getSystemTimeDateConstant method.
     */
    @Test
    public void test_getSystemTimeDateConstant() {
        mSystemDateTimeMap = new PropertyCmdConstant().getSystemTimeDateConstant();
        Assert.assertNotNull(mSystemDateTimeMap);
    }




}