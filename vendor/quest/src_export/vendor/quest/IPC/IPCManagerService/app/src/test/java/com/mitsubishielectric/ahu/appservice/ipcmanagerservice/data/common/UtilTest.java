/**
 * @file       UtilTest.java
 * @brief      Test class for Util.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common;

import android.os.Parcelable;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.BevInfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.CherokeeInfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.DucatoInfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.DuvInfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.MxInfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.PromasterInfo;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.RenegadeInfoCode;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.StradaInfoCode;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.TipoInfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.ToroInfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.ToroMcaInfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.Vehicle363InfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.infodata.Vehicle376InfoData;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.CpuComServiceConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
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
import java.lang.reflect.Method;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Junit test class for the Util.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({Util.class, VCString.class, VCByte.class,Parcelable.class, VehicleCfgManager.class, VehicleConfigManager.class})
public class UtilTest {

    /**
     * Variable to store instance of Util.
     */
    @InjectMocks
    Util mUtil;

    /**
     * Variable to store instance of VCByte.
     */
    @Mock
    VCByte vcByte;

    /**
     * Variable to store instance of VCString.
     */
    @Mock
    VCString vcString;

    /**
     * Variable to store instance of VehicleCfgManager.
     */
    @Mock
    VehicleCfgManager mVehicleCfgManager;

    /**
     * Variable to store instance of VehicleConfigManager.
     */
    @Mock
    VehicleConfigManager vehicleConfigManager;


    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        VCByte vcByte = mock(VCByte.class);
        VCString vcString = mock(VCString.class);
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
    }

    /**
     * @brief Method to check getInstance.
     */
    @Test
    public void test_getInstance() throws Exception {
        Util result = Util.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check getDirectionIdList.
     */
    @Test
    public void test_getDirectionIdList() throws Exception {
        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new ToroInfoData());
        Assert.assertNotNull(mUtil.getDirectionIdList(IpcManagerConstants.Direction.EAST));
    }

    /**
     * @brief Method to check getActualInfoCode of audio.
     */
    @Test
    public void test_getActualInfoCode_media() throws Exception {
        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new ToroInfoData());
        Assert.assertNotNull(mUtil.getActualInfoCode(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO));
        Assert.assertNotNull(mUtil.getActualInfoCode(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA));
    }

    /**
     * @brief Method to check getActualInfoCode of audio.
     */
    @Test
    public void test_getActualInfoCode_media_metaData() throws Exception {
        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new ToroInfoData());
        Assert.assertNotNull(mUtil.getActualInfoCode(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                IpcServiceManagerConstants.MessageDataType.TELEMATIC_META_DATA));
    }

    /**
     * @brief Method to check getActualInfoCode of phone.
     */
    @Test
    public void test_getActualInfoCode_phone() throws Exception {
        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new ToroInfoData());
        Assert.assertNotNull(mUtil.getActualInfoCode(IpcManagerConstants.PhoneInfoCode.CALL_HELD,
                IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE));
    }

    /**
     * @brief Method to check getActualInfoCode of phoneBrowser.
     */
    @Test
    public void test_getActualInfoCode_phoneBrowser() throws Exception {
        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new ToroInfoData());
        Assert.assertNotNull(mUtil.getActualInfoCode(IpcManagerConstants.PhoneBrowsingInfoCode.EMPTY_CALL_LIST,
                IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_BROWSER));
    }

    /**
     * @brief Method to check getActualInfoCode of navigation Turn by turn.
     */
    @Test
    public void test_getActualInfoCode_navigation() throws Exception {
        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new Vehicle363InfoData());
        Assert.assertNotNull(mUtil.getActualInfoCode(IpcManagerConstants.NavigationInfoCode.NAVIGATION,
                IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN));
    }

    /**
     * @brief Method to check getClearInfoCode of media.
     */
    @Test
    public void test_getClearInfoCode_media() throws Exception {
        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new ToroInfoData());
        Assert.assertEquals(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                mUtil.getClearInfoCode(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO));
    }

    /**
     * @brief Method to check getClearInfoCode of media.
     */
    @Test
    public void test_getClearInfoCode_media_metaData() throws Exception {
        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new ToroInfoData());
        Assert.assertEquals(IpcManagerConstants.MediaInfoCode.CLEAR_AUDIO,
                mUtil.getClearInfoCode(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO));
    }


    /**
     * @brief Method to check getClearInfoCode of phone.
     */
    @Test
    public void test_getClearInfoCode_phone() throws Exception {
        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new ToroInfoData());
        Assert.assertEquals(IpcManagerConstants.PhoneInfoCode.CLEAR_PHONE,
                mUtil.getClearInfoCode(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE));
    }

    /**
     * @brief Method to check getClearInfoCode of phoneBrowsing.
     */
    @Test
    public void test_getClearInfoCode_phoneBrowsing() throws Exception {
        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new ToroInfoData());
        Assert.assertEquals(IpcManagerConstants.PhoneBrowsingInfoCode.CLEAR_BROWSING,
                mUtil.getClearInfoCode(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE_BROWSER));
    }

    /**
     * @brief Method to check getClearInfoCode of Navigation Tutn By Turn.
     */
    @Test
    public void test_getClearInfoCode_navigation() throws Exception {
        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new Vehicle363InfoData());
        Assert.assertEquals(IpcManagerConstants.NavigationInfoCode.CLEAR_NAVIGATION,
                mUtil.getClearInfoCode(IpcServiceManagerConstants.MessageDataType.TELEMATIC_NAVIGATION_TURN_BY_TURN));
    }

    /**
     * @brief Method to check getFrameTiming.
     */
    @Test
    public void test_getFrameTiming_parameterSmall() {
        int result = mUtil.getFrameTiming(IpcServiceManagerConstants.MultiFrameSize.SMALL);
        Assert.assertEquals(IpcServiceManagerConstants.MultiFrameWaitTime.SMALL, result);
    }

    /**
     * @brief Method to check getFrameTiming.
     */
    @Test
    public void test_getFrameTimingMedium_parameterMedium() {
        int result = mUtil.getFrameTiming(IpcServiceManagerConstants.MultiFrameSize.MEDIUM);
    }

    /**
     * @brief Method to check getFrameTiming.
     */
    @Test
    public void test_getFrameTimingLong_parameterLong() {
        int result = mUtil.getFrameTiming(IpcServiceManagerConstants.MultiFrameSize.LONG);
        Assert.assertEquals(IpcServiceManagerConstants.MultiFrameWaitTime.LONG, result);
    }

    /**
     * @brief Method to check get call symbol for incoming call.
     */
    @Test
    public void test_getCallSymbol_incoming() {
        int[] inCmgData = getMsbLsbUtf16(IpcServiceManagerConstants.CallType.IN_COMING_CALL);
        byte[] result = mUtil.getCallSymbol(IpcManagerConstants.PhoneBrowsingCallListType.INCOMING_CALL);
        Assert.assertArrayEquals(new byte[]{(byte) inCmgData[0], (byte) inCmgData[1]}, result);
    }

    /**
     * @brief Method to check get call symbol for outgoing call.
     */
    @Test
    public void test_getCallSymbol_outgoing() {
        int[] outGoingData = getMsbLsbUtf16(IpcServiceManagerConstants.CallType.OUT_GOING_CALL);
        byte[] result = mUtil.getCallSymbol(IpcManagerConstants.PhoneBrowsingCallListType.OUT_GOING_CALL);
        Assert.assertArrayEquals(new byte[]{(byte) outGoingData[0], (byte) outGoingData[1]}, result);
    }

    /**
     * @brief Method to check get call symbol for missed call.
     */
    @Test
    public void test_getCallSymbol_missed() {
        int[] missedCallData = getMsbLsbUtf16(IpcServiceManagerConstants.CallType.MISSED_CALL);
        byte[] result = mUtil.getCallSymbol(IpcManagerConstants.PhoneBrowsingCallListType.MISSED_CALL);
        Assert.assertArrayEquals(new byte[]{(byte) missedCallData[0], (byte) missedCallData[1]}, result);
    }

    /**
     * @brief Method to check get call symbol for invalid input.
     */
    @Test
    public void test_getCallSymbol_invalid() {
        int[] incomingCallData = getMsbLsbUtf16(IpcServiceManagerConstants.CallType.IN_COMING_CALL);
        byte[] result = mUtil.getCallSymbol(IpcServiceManagerConstants.INVALID_INT_VALUE);
        Assert.assertArrayEquals(new byte[]{(byte) incomingCallData[0], (byte) incomingCallData[1]}, result);
    }

    /**
     * @brief Method to check get call symbol for favourite.
     */
    @Test
    public void test_getCallSymbol_favourite() {
        int[] favData = getMsbLsbUtf16(IpcServiceManagerConstants.CallType.FAVOURITE_CONTACT);
        byte[] result = mUtil.getCallSymbol(IpcManagerConstants.PhoneBrowsingCallListType.FAVOURITE_CONTACT);
        Assert.assertArrayEquals(new byte[]{(byte) favData[0], (byte) favData[1]}, result);
    }

    /**
     * @brief Method to check get utf 16 msb lsb.
     */
    @Test
    public void test_getUtf16MsbLsb() {
        char in = 's';
        int[] msbLsb = getMsbLsbUtf16(in);
        byte[] result = mUtil.getUtf16MsbLsb(in);
        Assert.assertArrayEquals(new byte[]{(byte) msbLsb[0], (byte) msbLsb[1]}, result);
    }

    /**
     * @brief Method to check getVehicleModelName() method.
     */
    @Test
    public void test_getVehicleModelName() throws Exception {
        vcByte.value = 1;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        vcString.value =
                IpcServiceManagerConstants.VehicleModel.TORO;
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_PHONE_REPETITION, vcByte)).thenReturn(0);

        PowerMockito.when(vehicleConfigManager.getString("VEHICLE_MODEL", vcString)).thenReturn(1);

        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new ToroInfoData());
        String result = mUtil.getVehicleModelName();
        Assert.assertEquals(IpcServiceManagerConstants.VehicleModel.TORO, result);
    }

    /**
     * @brief Method to check isVehicleCherokee() method.
     */
    @Test
    public void test_isVehicleCherokee() throws Exception {
        vcByte.value = 1;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        vcString.value =
                IpcServiceManagerConstants.VehicleModel.CHEROKEE;
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_PHONE_REPETITION, vcByte)).thenReturn(0);

        PowerMockito.when(vehicleConfigManager.getString("VEHICLE_MODEL", vcString)).thenReturn(1);

        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new CherokeeInfoData());
        boolean result = mUtil.isVehicleCherokee();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to check isVehicleMx() method.
     */
    @Test
    public void test_isVehicleMx() throws Exception {
        vcByte.value = 1;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        vcString.value =
                IpcServiceManagerConstants.VehicleModel.MX;
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_PHONE_REPETITION, vcByte)).thenReturn(0);

        PowerMockito.when(vehicleConfigManager.getString("VEHICLE_MODEL", vcString)).thenReturn(1);

        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new MxInfoData());
        boolean result = mUtil.isVehicleMx();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to check isVehicleBev() method.
     */
    @Test
    public void test_isVehicleBev() throws Exception {
        vcByte.value = 1;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        vcString.value =
                IpcServiceManagerConstants.VehicleModel.BEV;
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_PHONE_REPETITION, vcByte)).thenReturn(0);

        PowerMockito.when(vehicleConfigManager.getString("VEHICLE_MODEL", vcString)).thenReturn(1);

        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new BevInfoData());
        boolean result = mUtil.isVehicleBev();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to check isVehicleStrada() method.
     */
    @Test
    public void test_isVehicleToro() throws Exception {
        vcByte.value = 1;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        vcString.value =
                IpcServiceManagerConstants.VehicleModel.TORO;
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_PHONE_REPETITION, vcByte)).thenReturn(0);

        PowerMockito.when(vehicleConfigManager.getString("VEHICLE_MODEL", vcString)).thenReturn(1);

        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new ToroInfoData());
        boolean result = mUtil.isVehicleToro();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to check isVehicleStrada() method.
     */
    @Test
    public void test_isVehicleStrada() throws Exception {
        vcByte.value = 1;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        vcString.value =
                IpcServiceManagerConstants.VehicleModel.STRADA;
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_PHONE_REPETITION, vcByte)).thenReturn(0);

        PowerMockito.when(vehicleConfigManager.getString("VEHICLE_MODEL", vcString)).thenReturn(1);


        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new StradaInfoCode());
        boolean result = mUtil.isVehicleStrada();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to check isVehicleRenegade() method.
     */
    @Test
    public void test_isVehicleRenegade() throws Exception {
        mUtil.isVehicleRenegade();
    }

    /**
     * @brief Method to check isVehicleRenegade() method.
     */
    @Test
    public void test_isVehicleRenegadeMca() throws Exception {
        mUtil.isVehicleRenegadeMca();
    }

    /**
     * @brief Method to check isVehicleToroMca() method.
     */
    @Test
    public void test_isVehicleToroMca() throws Exception {
        vcByte.value = 1;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        vcString.value =
                IpcServiceManagerConstants.VehicleModel.TORO_MCA;
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_PHONE_REPETITION, vcByte)).thenReturn(0);

        PowerMockito.when(vehicleConfigManager.getString("VEHICLE_MODEL", vcString)).thenReturn(1);

        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new ToroMcaInfoData());
        boolean result = mUtil.isVehicleToroMca();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to check isVehicleDucato() method.
     */
    @Test
    public void test_isVehicleDucato() throws Exception {
        vcByte.value = 1;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        vcString.value =
                IpcServiceManagerConstants.VehicleModel.DUCATO;
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_PHONE_REPETITION, vcByte)).thenReturn(0);

        PowerMockito.when(vehicleConfigManager.getString("VEHICLE_MODEL", vcString)).thenReturn(1);

        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new DucatoInfoData());
        boolean result = mUtil.isVehicleDucato();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to check isVehicle363() method.
     */
    @Test
    public void test_isVehicle363() throws Exception {
        vcByte.value = 1;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        vcString.value =
                IpcServiceManagerConstants.VehicleModel.VEHICLE_363;
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_PHONE_REPETITION, vcByte)).thenReturn(0);

        PowerMockito.when(vehicleConfigManager.getString("VEHICLE_MODEL", vcString)).thenReturn(1);

        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new Vehicle363InfoData());
        boolean result = mUtil.isVehicle363();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to check isVehicle376() method.
     */
    @Test
    public void test_isVehicle376() throws Exception {
        vcByte.value = 1;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        vcString.value =
                IpcServiceManagerConstants.VehicleModel.VEHICLE_376;
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_PHONE_REPETITION, vcByte)).thenReturn(0);

        PowerMockito.when(vehicleConfigManager.getString("VEHICLE_MODEL", vcString)).thenReturn(1);

        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new Vehicle376InfoData());
        boolean result = mUtil.isVehicle376();
        Assert.assertEquals(true, result);
    }


    /**
     * @brief Method to check isVehicle376() method.
     */

    /**
     * @brief Method to check isVehicle376() method.
     */
    @Test
    public void test_isVehicleDuv() throws Exception {
        vcByte.value = 1;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        vcString.value =
                IpcServiceManagerConstants.VehicleModel.DUV598;
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_PHONE_REPETITION, vcByte)).thenReturn(0);

        PowerMockito.when(vehicleConfigManager.getString("VEHICLE_MODEL", vcString)).thenReturn(1);

        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new DuvInfoData());
        boolean result = mUtil.isVehicleDuv();
        Assert.assertEquals(true, result);
    }


    /**
     * @brief Method to check isVehicleTipo() method.
     */
    @Test
    public void test_isVehicleTipo() throws Exception {
        vcByte.value = 1;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        vcString.value =
                IpcServiceManagerConstants.VehicleModel.DUV598;
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_PHONE_REPETITION, vcByte)).thenReturn(0);

        PowerMockito.when(vehicleConfigManager.getString("VEHICLE_MODEL", vcString)).thenReturn(1);

        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new TipoInfoData());
        boolean result = mUtil.isVehicleTipo();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to check isPhoneRepetition() method.
     */
    @Test
    public void test_isPhoneRepetition() {

        boolean result = mUtil.isPhoneRepetition();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to check isAudioRepetition() method.
     */
    @Test
    public void test_isAudioRepetition() {

        boolean result = mUtil.isAudioRepetition();
        Assert.assertEquals(false, result);
    }


    /**
     * @brief Method to check isPhoneRepetition() method.
     */
    @Test
    public void test_isNavRepetition() {

        boolean result = mUtil.isNavRepetition();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to check isPhoneRepetition() method.
     */
    @Test
    public void test_isSteeringWheelControlAvailable() {

        boolean result = mUtil.isSteeringWheelControlAvailable();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to check getPropertyValueMap() method.
     */
    @Test
    public void test_getPropertyValueMap() {

        Map result = mUtil.getPropertyValueMap();
        Assert.assertNotNull(result);
    }


    /**
     * @brief Method to check center button info code.
     */
    @Test
    public void test_getCenterClusterButton() throws Exception {
        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new CherokeeInfoData());
        Assert.assertSame(IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.MUTE,
                mUtil.getCenterClusterButton(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO
                        + "" + IpcManagerConstants.MediaInfoCode.FM));
    }

    /*
     * Method to test prepare center button info code for invalid input.
     */
    @Test
    public void test_prepareCenterInfoCodeId_invalid() throws Exception {
        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new CherokeeInfoData());
        Assert.assertNull(mUtil.getCenterClusterButton(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE
                + "" + IpcManagerConstants.PhoneInfoCodeForCherokee.SECOND_PHONE_INCOMING_CALL));
    }

    /*
     * Method to test prepare left button info code.
     */
    @Test
    public void test_prepareLeftArrowInfoCodeId() throws Exception {
        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new CherokeeInfoData());
        Byte info = mUtil.getLeftArrowClusterButton(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO
                + "" + IpcManagerConstants.MediaInfoCode.AUX);
        Assert.assertSame(info, IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.BLANK);
    }

    /*
     * Method to test prepare left button info code for invalid input.
     */
    @Test
    public void test_prepareLeftArrowInfoCodeId_invalid() throws Exception {
        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new CherokeeInfoData());
        Byte info = mUtil.getLeftArrowClusterButton(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE
                + "" + IpcManagerConstants.PhoneInfoCodeForCherokee.SECOND_PHONE_INCOMING_CALL);
        Assert.assertNull(info);
    }

    /*
     * Method to test prepare center button info code.
     */
    @Test
    public void test_prepareRightArrowInfoCodeId() throws Exception {
        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new CherokeeInfoData());
        Byte info = mUtil.getRightArrowClusterButton(IpcServiceManagerConstants.MessageDataType.TELEMATIC_AUDIO
                + "" + IpcManagerConstants.MediaInfoCode.CAR_PLAY);
        Assert.assertSame(info, IpcServiceManagerConstants.ClusterButtonValueForCherokeeAndMx.NEXT);
    }

    /*
     * Method to test prepare right button info code for invalid input.
     */
    @Test
    public void test_prepareRightArrowInfoCodeId_invalid() throws Exception {
        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new CherokeeInfoData());
        Byte info = mUtil.getRightArrowClusterButton(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE
                + "" + IpcManagerConstants.PhoneInfoCodeForCherokee.SECOND_PHONE_INCOMING_CALL);
        Assert.assertNull(info);
    }

    /**
     * @param input UTF-16 char code.
     * @return array of msb and lsb.
     * @brief Method to get the msb and lsb of the given UTF-16 code.
     */
    private int[] getMsbLsbUtf16(char input) {
        int msb = ((input & 0xFF00) >> 8);
        int lsb = (input & 0x00FF);
        return new int[]{msb, lsb};
    }

    /*
     * Method to test getLanguageConstantValue for Language Type ENGLISH.
     */
    @Test
    public void test_getLanguageConstantValue_English() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.ENGLISH);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.ENGLISH);
    }

    @Test
    public void test_getLanguageConstantValue_CZECH() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.CZECH);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.CZECH);
    }


    @Test
    public void test_getLanguageConstantValue_SLOVAKIAN() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.SLOVAKIAN);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.SLOVAKIAN);
    }
    @Test
    public void test_getLanguageConstantValue_HUNGARIAN() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.HUNGARIAN);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.HUNGARIAN);
    }
    @Test
    public void test_getLanguageConstantValue_HINDI() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.HINDI);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.HINDI);
    }
    /*
     * Method to test getLanguageConstantValue for Language Type ITALIAN.
     */
    @Test
    public void test_getLanguageConstantValue_ITALIAN() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.ITALIAN);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.ITALIAN);
    }

    /*
     * Method to test getLanguageConstantValue for Language Type DEUTSCH.
     */
    @Test
    public void test_getLanguageConstantValue_DEUTSCH() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.DEUTSCH);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.DEUTSCH);
    }

    /*
     * Method to test getLanguageConstantValue for Language Type ESPANOL.
     */
    @Test
    public void test_getLanguageConstantValue_ESPANOL() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.ESPANOL);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.ESPANOL);
    }

    /*
     * Method to test getLanguageConstantValue for Language Type FRANCAIS.
     */
    @Test
    public void test_getLanguageConstantValue_FRANCAIS() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.FRANCAIS);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.FRANCAIS);
    }

    /*
     * Method to test getLanguageConstantValue for Language Type PORTUGUES.
     */
    @Test
    public void test_getLanguageConstantValue_PORTUGUES() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.PORTUGUES);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.PORTUGUES);
    }

    /*
     * Method to test getLanguageConstantValue for Language Type POLISH.
     */
    @Test
    public void test_getLanguageConstantValue_POLISH() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.POLISH);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.POLISH);
    }


    /*
     * Method to test getLanguageConstantValue for Language Type DUTCH.
     */
    @Test
    public void test_getLanguageConstantValue_DUTCH() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.DUTCH);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.DUTCH);
    }

    /*
     * Method to test getLanguageConstantValue for Language Type BRAZILIAN.
     */
    @Test
    public void test_getLanguageConstantValue_BRAZILIAN() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.BRAZILIAN);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.BRAZILIAN);
    }

    /*
     * Method to test getLanguageConstantValue for Language Type TURKISH.
     */
    @Test
    public void test_getLanguageConstantValue_TURKISH() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.TURKISH);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.TURKISH);
    }

    /*
     * Method to test getLanguageConstantValue for Language Type MEXICAN.
     */
    @Test
    public void test_getLanguageConstantValue_MEXICAN() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.MEXICAN);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.MEXICAN);
    }

    /*
     * Method to test getLanguageConstantValue for Language Type ENGLISH_US.
     */
    @Test
    public void test_getLanguageConstantValue_ENGLISH_US() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.ENGLISH_US);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.ENGLISH_US);
    }

    /*
     * Method to test getLanguageConstantValue for Language Type CANADIAN.
     */
    @Test
    public void test_getLanguageConstantValue_CANADIAN() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.CANADIAN);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.CANADIAN);
    }

    /*
     * Method to test getLanguageConstantValue for Language Type RUSSIAN.
     */
    @Test
    public void test_getLanguageConstantValue_RUSSIAN() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.RUSSIAN);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.RUSSIAN);
    }

    /*
     * Method to test getLanguageConstantValue for Language Type CHINESE.
     */
    @Test
    public void test_getLanguageConstantValue_CHINESE() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.CHINESE);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.CHINESE);
    }

    /*
     * Method to test getLanguageConstantValue for Language Type JAPANESE.
     */
    @Test
    public void test_getLanguageConstantValue_JAPANESE() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.JAPANESE);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.JAPANESE);
    }

    /*
     * Method to test getLanguageConstantValue for Language Type KOREAN.
     */
    @Test
    public void test_getLanguageConstantValue_KOREAN() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.KOREAN);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.KOREAN);
    }

    /*
     * Method to test getLanguageConstantValue for Language Type ARABIC.
     */
    @Test
    public void test_getLanguageConstantValue_ARABIC() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(CpuComServiceConstants.Language.ARABIC);
        Assert.assertEquals(result, IpcManagerConstants.LanguageId.ARABIC);
    }

    /*
     * Method to test getLanguageConstantValue for Default Language Type.
     */
    @Test
    public void test_getLanguageConstantValue_Default() throws Exception {
        int result = Util.getInstance().getLanguageConstantValue(-1);
        Assert.assertEquals(result, IpcManagerConstants.Kind.SETTINGS_SNA);
    }

    /*
     * Method to test getPhoneRepetitionResponseValue.
     */
    @Test
    public void test_getPhoneRepetitionResponseValue() throws Exception {
        int result = Util.getInstance().getPhoneRepetitionResponseValue(IpcManagerConstants.INITIAL_VALUE);
        Assert.assertEquals(result, IpcManagerConstants.INITIAL_VALUE_ONE);
    }

    /*
     * Method to test getNavRepetitionResponseValue.
     */
    @Test
    public void test_getNavRepetitionResponseValue() throws Exception {
        int result = Util.getInstance().getNavRepetitionResponseValue(IpcManagerConstants.INVALID_VALUE);
        Assert.assertEquals(result, IpcManagerConstants.INITIAL_VALUE);
    }

    /*
     * Method to test getPhoneRepetitionProxy for REPETITION_PRESENT case.
     */
    @Test
    public void test_getPhoneRepetitionProxy() throws Exception {
        vcByte.value = 1;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_PHONE_REPETITION, vcByte)).thenReturn(0);

        Util.getInstance().getPhoneRepetitionProxy();

        boolean result = Util.getInstance().isPhoneRepetition();

        Assert.assertEquals(result, true);
    }

    /*
     * Method to test getPhoneRepetitionProxy for REPETITION_ABSENT case.
     */
    @Test
    public void test_getPhoneRepetitionProxy_RepAbsent() throws Exception {
        vcByte.value = 0;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_PHONE_REPETITION, vcByte)).thenReturn(0);

        Util.getInstance().getPhoneRepetitionProxy();

        boolean result = Util.getInstance().isPhoneRepetition();

        Assert.assertEquals(result, false);
    }

    /*
     * Method to test getPhoneRepetitionProxy for default case.
     */
    @Test
    public void test_getPhoneRepetitionProxy_Default() throws Exception {
        vcByte.value = -1;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_PHONE_REPETITION, vcByte)).thenReturn(0);

        Util.getInstance().getPhoneRepetitionProxy();

        boolean result = Util.getInstance().isPhoneRepetition();

        Assert.assertEquals(result, false);
    }

    /*
     * Method to test getNavRepetitionProxy for REPETITION_PRESENT case.
     */
    @Test
    public void test_getNavRepetitionProxy() throws Exception {
        vcByte.value = 1;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_NAV_REPETITION, vcByte)).thenReturn(0);

        Util.getInstance().getNavRepetitionProxy();

        boolean result = Util.getInstance().isNavRepetition();

        Assert.assertEquals(result, true);
    }

    /*
     * Method to test getNavRepetitionProxy for REPETITION_ABSENT case.
     */
    @Test
    public void test_getNavRepetitionProxy_RepAbsent() throws Exception {
        vcByte.value = 0;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_NAV_REPETITION, vcByte)).thenReturn(0);

        Util.getInstance().getNavRepetitionProxy();

        boolean result = Util.getInstance().isNavRepetition();

        Assert.assertEquals(result, false);
    }

    /*
     * Method to test getNavRepetitionProxy for default case.
     */
    @Test
    public void test_getNavRepetitionProxy_Default() throws Exception {
        vcByte.value = -1;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_NAV_REPETITION, vcByte)).thenReturn(0);

        Util.getInstance().getNavRepetitionProxy();

        boolean result = mUtil.isNavRepetition();

        Assert.assertEquals(result, false);
    }


    /*
     * Method to test getSteeringWheelControlProxy for STEERING_WHEEL_CONTROL_PRESENT case.
     */
    @Test
    public void test_getSteeringWheelControlProxy_Present() throws Exception {
        vcByte.value = 1;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .STEERING_WHEEL_CONTROL_PROXI, vcByte)).thenReturn(0);

        Util.getInstance().getSteeringWheelControlProxy();

        boolean result = Util.getInstance().isSteeringWheelControlAvailable();

        Assert.assertEquals(result, true);
    }

    /*
     * Method to test getSteeringWheelControlProxy for STEERING_WHEEL_CONTROL_ABSENT case.
     */
    @Test
    public void test_getSteeringWheelControlProxy_Absent() throws Exception {
        vcByte.value = 0;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .STEERING_WHEEL_CONTROL_PROXI, vcByte)).thenReturn(0);

        Util.getInstance().getSteeringWheelControlProxy();

        boolean result = Util.getInstance().isSteeringWheelControlAvailable();

        Assert.assertEquals(result, false);
    }

    /*
     * Method to test getSteeringWheelControlProxy for default case.
     */
    @Test
    public void test_getSteeringWheelControlProxy() throws Exception {
        vcByte.value = -1;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .STEERING_WHEEL_CONTROL_PROXI, vcByte)).thenReturn(0);

        Util.getInstance().getSteeringWheelControlProxy();

        boolean result = Util.getInstance().isSteeringWheelControlAvailable();

        Assert.assertEquals(result, false);
    }


    /**
     * @brief Method to check isVehiclePromasterInfo() method.
     */
    @Test
    public void test_isVehiclePromasterInfo() throws Exception {
        vcByte.value = 1;
        PowerMockito.whenNew(VCByte.class).withNoArguments().thenReturn(vcByte);

        vcString.value =
                IpcServiceManagerConstants.VehicleModel.PROMASTER;
        PowerMockito.whenNew(VCString.class).withNoArguments().thenReturn(vcString);

        Field fieldContext = mUtil.getClass().getDeclaredField("mVehicleCfgManager");
        fieldContext.setAccessible(true);
        fieldContext.set(mUtil, mVehicleCfgManager);

        when(mVehicleCfgManager.getByte(IpcServiceManagerConstants.VehicleProxy
                .PROXY_PHONE_REPETITION, vcByte)).thenReturn(0);

        PowerMockito.when(vehicleConfigManager.getString("VEHICLE_MODEL", vcString)).thenReturn(1);

        Field iDataNotifier = mUtil.getClass().getDeclaredField("mIDataNotifier");
        iDataNotifier.setAccessible(true);
        iDataNotifier.set(mUtil, new PromasterInfo());
        boolean result = mUtil.isVehiclePromaster();
        Assert.assertEquals(true, result);
    }

    @Test
    public void test_vehicleConfigServiceBinderReceived() {
        mUtil.vehicleConfigServiceBinderReceived();
    }

    @Test
    public void test_notifyMetaDataProcessingStatus() {
        mUtil.notifyMetaDataProcessingStatus(true);
    }

    @Test
    public void test_getNavRepetitionStatus() {
        mUtil.getNavRepetitionStatus();
    }

    @Test
    public void test_notifyNavRepetition() {
        mUtil.notifyNavRepetition(1);
    }
    @Test
    public void test_isVehicleRu() {
        mUtil.isVehicleRu();
    }
    @Test
    public void test_isVehicleDs() {
        mUtil.isVehicleDs();
    }
    @Test
    public void test_isVehicleDt() {
        mUtil.isVehicleDt();
    }

    @Test
    public void test_isVehicleDjD2() {
        mUtil.isVehicleDjD2();
    }
    @Test
    public void test_notifyTurnByTurnProcessingStatus() {
        mUtil.notifyTurnByTurnProcessingStatus(true);
    }

    @Test
    public void test_getMsbLsbUtf16() throws Exception {
        Method methodGetMsbLsbUtf16 = mUtil.getClass().getDeclaredMethod("getMsbLsbUtf16", char.class);
        methodGetMsbLsbUtf16.setAccessible(true);
        methodGetMsbLsbUtf16.invoke(mUtil,'a');
    }

    @Test
    public void test_getmTurnByTurnInfoMessage() throws Exception {
        mUtil.setmTurnByTurnInfoMessage(null);
        Assert.assertNull(mUtil.getmTurnByTurnInfoMessage());
    }

    @Test
    public void test_initializeInfoCodeDataClass() throws Exception {
        Method methodInitialize = mUtil.getClass().getDeclaredMethod("initializeInfoCodeDataClass", String.class);
        methodInitialize.setAccessible(true);
        String[] vehicleName = {IpcServiceManagerConstants.VehicleModel.MX,
                IpcServiceManagerConstants.VehicleModel.CHEROKEE,
                IpcServiceManagerConstants.VehicleModel.TORO,
                IpcServiceManagerConstants.VehicleModel.BEV,
                IpcServiceManagerConstants.VehicleModel.STRADA,
                IpcServiceManagerConstants.VehicleModel.TORO_MCA,
                IpcServiceManagerConstants.VehicleModel.RENEGADE,
                IpcServiceManagerConstants.VehicleModel.DUCATO,
                IpcServiceManagerConstants.VehicleModel.TIPO,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_363,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_376,
                IpcServiceManagerConstants.VehicleModel.DUV598,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_DJD2,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_DT,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_DS,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_RU,
                IpcServiceManagerConstants.VehicleModel.PROMASTER,
                null,
                ""
        };
        for (String i : vehicleName
        ) {
            methodInitialize.invoke(mUtil, i);
        }
    }

    @Test
    public void test_getCpuComClockAndDateConstantValue() throws Exception{
        mUtil.getCpuComClockAndDateConstantValue(1);
    }


    @Test
    public void test_isAudioOffSupport() throws Exception{
        mUtil.isAudioOffSupport();
    }

    @Test
    public void test_isMuteStatusSupport() throws Exception{
        mUtil.isMuteStatusSupport();
    }
    @Test
    public void test_getStringResource() throws Exception{
        mUtil.getStringResource(2);
    }

    @Test
    public void test_isSendOnlySignal() throws Exception{
        mUtil.isSendOnlySignal(2);
    }
    @Test
    public void test_getTurnByTurnProcessingStatus() throws Exception{
        mUtil.getTurnByTurnProcessingStatus();
    }

    @Test
    public void test_getIpcVehicleSetupDT25Data() throws Exception{
        Assert.assertNotNull( mUtil.getIpcVehicleSetupDT25Data());
    }

    @Test
    public void test_getIpcVehicleSetup2DT25Data() throws Exception{
        Assert.assertNotNull(mUtil.getIpcVehicleSetup2DT25Data());
    }

    @Test
    public void test_getIpcVehicleSetup4Data() throws Exception{
        Assert.assertNotNull(mUtil.getIpcVehicleSetup4Data());
    }

    @Test
    public void test_getIpcVehicleSetup3Data() throws Exception{
        Assert.assertNotNull(mUtil.getIpcVehicleSetup3Data());
    }

    @Test
    public void test_getIpcVehicleSetup2Data() throws Exception{
        Assert.assertNotNull(mUtil.getIpcVehicleSetup2Data());
    }

    @Test
    public void test_getIpcVehicleSetupWlData() throws Exception{
        Assert.assertNotNull(mUtil.getIpcVehicleSetupWlData());
    }

    @Test
    public void test_getIpcVehicleSetupData() throws Exception{
        Assert.assertNotNull(mUtil.getIpcVehicleSetupData());
    }

    @Test
    public void test_getIsTelematicAckReceived() {
        mUtil.setIsTelematicAckReceived(true);
        Assert.assertTrue(mUtil.getIsTelematicAckReceived());
    }

    @Test
    public void test_ismIsInvalidValuesReceived() {
        mUtil.setmIsInvalidValuesReceived(true);
        Assert.assertTrue(mUtil.ismIsInvalidValuesReceived());
    }

    @Test
    public void test_getIsIgnStatusOff() {
        mUtil.setIsIgnStatusOff(true);
        Assert.assertTrue(mUtil.getIsIgnStatusOff());
    }

    @Test
    public void test_getIsSendRequestAfterIgnOn() {
        mUtil.setIsSendRequestAfterIgnOn(true);
        Assert.assertTrue(mUtil.getIsSendRequestAfterIgnOn());
    }

    @Test
    public void test_getIsSendRequest2AfterIgnOn() {
        mUtil.setIsSendRequest2AfterIgnOn(true);
        Assert.assertTrue(mUtil.getIsSendRequest2AfterIgnOn());
    }

    @Test
    public void test_getIsSendRequest4AfterIgnOn() {
        mUtil.setIsSendRequest4AfterIgnOn(true);
        Assert.assertTrue(mUtil.getIsSendRequest4AfterIgnOn());
    }

    @Test
    public void test_getIsSendRequest3AfterIgnOn() {
        mUtil.setIsSendRequest3AfterIgnOn(true);
        Assert.assertTrue(mUtil.getIsSendRequest3AfterIgnOn());
    }

    @Test
    public void test_isValidForRequestedCarline_wlDt25() {
        String[] vehicleModel= new String[]{IpcServiceManagerConstants.VehicleModel.CHEROKEE,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25};
        for (String model : vehicleModel) {
            mUtil.isValidForRequestedCarline(VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ_WL,
                    model);
        }
    }

    @Test
    public void test_isValidForRequestedCarline() {
        String[] vehicleModel= new String[]{IpcServiceManagerConstants.VehicleModel.BEV,
        IpcServiceManagerConstants.VehicleModel.MX,
        IpcServiceManagerConstants.VehicleModel.RENEGADE,
        IpcServiceManagerConstants.VehicleModel.PROMASTER,
        "Default"};
        for (String model : vehicleModel) {
            mUtil.isValidForRequestedCarline(VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ,
                    model);
        }
    }
}