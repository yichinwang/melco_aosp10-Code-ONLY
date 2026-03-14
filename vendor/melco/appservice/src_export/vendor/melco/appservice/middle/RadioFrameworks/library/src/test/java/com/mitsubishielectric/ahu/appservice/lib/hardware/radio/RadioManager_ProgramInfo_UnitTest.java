package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import static org.junit.Assert.*;
import static org.junit.Assert.assertEquals;

import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import android.content.Context;
import android.os.BatteryStats;
import android.os.Bundle;
import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.CyclicLogCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.LogUtil;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.RadioCyclicLog;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RunWith(RobolectricTestRunner.class )
@Config(sdk = 27)
@PrepareForTest({LogUtil.class, Context.class, CyclicLogCommon.class,
        RadioCyclicLog.class, RadioMetadata.class})
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class RadioManager_ProgramInfo_UnitTest {

    RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();

    /*
     * UnitTest_ProgramInfo_1
     */

    @Test
    public void UnitTest_ProgramInfo_1() {

        ProgramSelector programSelector = mProgramInfo.getSelector();
        assertEquals(true, programSelector instanceof ProgramSelector);
    }

    /*
     * UnitTest_ProgramInfo_2
     */

    @Test
    public void UnitTest_ProgramInfo_2() {

        ProgramSelector.Identifier logicalId = mProgramInfo.getLogicalId();
        assertEquals(true, logicalId instanceof ProgramSelector.Identifier);
    }

    /*
     * UnitTest_ProgramInfo_3
     */

    @Test
    public void UnitTest_ProgramInfo_3() {

        ProgramSelector.Identifier physicalId = mProgramInfo.getPhysicalId();
        assertEquals(true, physicalId instanceof ProgramSelector.Identifier);
    }

    /*
     * UnitTest_ProgramInfo_4
     */

    @Test
    public void UnitTest_ProgramInfo_4() {

        Collection<ProgramSelector.Identifier> serviceLinkId = mProgramInfo.getServiceLinkId();
        assertEquals(serviceLinkId, mProgramInfo.getServiceLinkId());
    }

    /*
     * UnitTest_ProgramInfo_5
     */

    @Test
    public void UnitTest_ProgramInfo_5() throws NoSuchFieldException, IllegalAccessException {

        Field field = mProgramInfo.getClass().getDeclaredField("mBroadcastInfoFlags");
        field.setAccessible(true);
            
        assertEquals(0, field.get(mProgramInfo));  
    }

    /*
     * UnitTest_ProgramInfo_6
     */

    @Test
    public void UnitTest_ProgramInfo_6() {

        assertEquals(50, mProgramInfo.getSignalStrength());
    }

    /*
     * UnitTest_ProgramInfo_7
     */

    @Test
    public void UnitTest_ProgramInfo_7() {

        RadioMetadata radioMetadata = mProgramInfo.getMetadata();
        assertEquals(true, radioMetadata instanceof RadioMetadata);
    }

    /*
     * UnitTest_ProgramInfo_8
     */

    @Test
    public void UnitTest_ProgramInfo_8() {

        HashMap<String, String> map = new HashMap<>();
        assertEquals(map, mProgramInfo.getVendorInfo());  
    }

    /*
     * UnitTest_ProgramInfo_9
     */

    @Test
    public void UnitTest_ProgramInfo_9() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = null;
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 50, radioMetadata, null);

        serviceLinkId = Collections.emptyList();
        ArrayList<ProgramSelector.Identifier> linkIds = new ArrayList<ProgramSelector.Identifier>(serviceLinkId.size());
        assertEquals(linkIds, programInfo.getServiceLinkId());
    }

    /*
     * UnitTest_getBand_1
     */

    @Test
    public void UnitTest_getBand_1() {

        assertEquals(RadioStandard.BAND_FM, mProgramInfo.getBand());
    }

    /*
     * UnitTest_getServiceId_1
     */

    @Test
    public void UnitTest_getServiceId_1() {

        RadioManager.ServiceId service = mProgramInfo.getServiceId();
        assertEquals(true, service instanceof RadioManager.ServiceId);
    }

    /*
     * UnitTest_getServiceId_2
     */

    @Test
    public void UnitTest_getServiceId_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, null, null, serviceLinkId, 0, 50, radioMetadata, null);
        RadioManager.ServiceId service = programInfo.getServiceId();

        assertEquals(true, service instanceof RadioManager.ServiceId);
    }

    /*
     * UnitTest_getSelector_1
     */

    @Test
    public void UnitTest_getSelector_1() {

        ProgramSelector programSelector = mProgramInfo.getSelector();
        assertEquals(true, programSelector instanceof ProgramSelector);
    }

    /*
     * UnitTest_getLogicalId_1
     */

    @Test
    public void UnitTest_getLogicalId_1() {

        ProgramSelector.Identifier logicalId = mProgramInfo.getLogicalId();
        assertEquals(true, logicalId instanceof ProgramSelector.Identifier);
    }

    /*
     * UnitTest_getPhysicalId_1
     */

    @Test
    public void UnitTest_getPhysicalId_1() {

        ProgramSelector.Identifier physicalId = mProgramInfo.getPhysicalId();
        assertEquals(true, physicalId instanceof ProgramSelector.Identifier);
    }

    /*
     * UnitTest_getServiceLinkId_1
     */

    @Test
    public void UnitTest_getServiceLinkId_1() {

        ProgramSelector.Identifier identifiers = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 0);
        ProgramSelector.Identifier[] aryIdentifier ={identifiers};

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, aryIdentifier);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        serviceLinkId.add(identifiers);
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 50, radioMetadata, null);


        assertEquals(serviceLinkId, programInfo.getServiceLinkId());
    }

    /*
     * UnitTest_getBroadcastId_1
     */

    @Test
    public void UnitTest_getBroadcastId_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 50, null, null);

        assertEquals(0, programInfo.getBroadcastId());
    }

    /*
     * UnitTest_getBroadcastId_2
     */

    @Test
    public void UnitTest_getBroadcastId_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_VENDOR_TI_FREQUENCY, 16200);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_TI, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 50, null, null);

        assertEquals(0, programInfo.getBroadcastId());
    }

    /*
     * UnitTest_getBroadcastId_3
     */

    @Test
    public void UnitTest_getBroadcastId_3() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 50, radioMetadata, null);

        assertEquals(0, programInfo.getBroadcastId());
    }

    /*
     * UnitTest_getBroadcastId_4
     */

    @Test
    public void UnitTest_getBroadcastId_4() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 50, null, null);

        assertEquals(87500, programInfo.getBroadcastId());
    }

    /*
     * UnitTest_getBroadcastId_5
     */

    @Test
    public void UnitTest_getBroadcastId_5() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_HD_STATION_ID_EXT, 87500);

        ProgramSelector.Identifier[] secondaryIds = {new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_HD_STATION_ID_EXT, 87600)};

        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM_HD, identifier, secondaryIds);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 50, radioMetadata, null);

        // 暫定処理 ToDo 実装されたら修正する
        assertNotEquals(0, programInfo.getBroadcastId());
    }

    /*
     * UnitTest_getBroadcastId_6
     */

    @Test
    public void UnitTest_getBroadcastId_6() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_HD_STATION_ID_EXT, 87500);

        ProgramSelector.Identifier[] secondaryIds = {new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_HD_STATION_ID_EXT, 87600)};

        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM_HD, identifier, secondaryIds);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 50, radioMetadata, null);

        // 暫定処理 ToDo 実装されたら修正する
        assertNotEquals(0, programInfo.getBroadcastId());
    }

    /*
     * UnitTest_getBroadcastId_7
     */

    @Test
    public void UnitTest_getBroadcastId_7() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 50, null, null);

        assertEquals(0, programInfo.getBroadcastId());
    }

    /*
     * UnitTest_getBroadcastId_8
     */

    @Test
    public void UnitTest_getBroadcastId_8() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_INVALID, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 50, null, null);

        assertEquals(0, programInfo.getBroadcastId());
    }

    /*
     * UnitTest_getBroadcastId_9
     */

    @Test
    public void UnitTest_getBroadcastId_9() throws Exception {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM_HD, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 50, null, null);

        assertEquals(0, programInfo.getBroadcastId());
    }

    /*
     * UnitTest_getFrequency_1
     */

    @Test
    public void UnitTest_getFrequency_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 2392000);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();

        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000000da11e00);
        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 239200);

        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, logicalId, physicalId, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(2392000, programInfo.getFrequency());

    }

    /*
     * UnitTest_getFrequency_2
     */

    @Test
    public void UnitTest_getFrequency_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 89000);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();

        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000000da11e00);
        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 239200);

        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(89000, programInfo.getFrequency());

    }

    /*
     * UnitTest_getFrequency_3
     */

    @Test
    public void UnitTest_getFrequency_3() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_VENDOR_TI_FREQUENCY, 89000);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_TI, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();

        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000000da11e00);
        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 239200);

        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(89000, programInfo.getFrequency());

    }

    /*
     * UnitTest_getFrequency_4
     */

    @Test
    public void UnitTest_getFrequency_4() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_VENDOR_TI_FREQUENCY, 89000);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_INVALID, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();

        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000000da11e00);
        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 239200);

        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(0, programInfo.getFrequency());

    }

    /*
     * UnitTest_getFrequency_8
     */

    @Test
    public void UnitTest_getFrequency_8() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();

        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000000da11e00);
        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 239200);

        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, logicalId, physicalId, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(0, programInfo.getFrequency());

    }

//    /*
//     * UnitTest_getFrequency_1
//     */
//
//    @Test
//    @Ignore("SelectorクラスをPowerMockする必要があるので保留")
//    public void UnitTest_getFrequency_1() {
//
//    }
//
//    /*
//     * UnitTest_getFrequency_2
//     */
//
//    @Test
//    @Ignore("SelectorクラスをPowerMockする必要があるので保留")
//    public void UnitTest_getFrequency_2() {
//
//    }
//
//    /*
//     * UnitTest_getFrequency_3
//     */
//
//    @Test
//    @Ignore("SelectorクラスをPowerMockする必要があるので保留")
//    public void UnitTest_getFrequency_3() {
//
//    }
//
//    /*
//     * UnitTest_getFrequency_4
//     */
//
//    @Test
//    @Ignore("SelectorクラスをPowerMockする必要があるので保留")
//    public void UnitTest_getFrequency_4() {
//
//    }
//
//    /*
//     * UnitTest_getFrequency_5
//     */
//
//    @Test
//    @Ignore("SelectorクラスをPowerMockする必要があるので保留")
//    public void UnitTest_getFrequency_5() {
//
//    }
//
//    /*
//     * UnitTest_getFrequency_6
//     */
//
//    @Test
//    @Ignore("RadioMetadataの構成を見直す必要あり")
//    public void UnitTest_getFrequency_6() {
//
//        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
//        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
//        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
//        RadioMetadata radioMetadata = new RadioMetadata();
//
//        RadioManager.ProgramInfo programInfo =
//        new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);
//
//        assertEquals(0, programInfo.getFrequency());
//    }

    /*
     * UnitTest_getPtyCode_1
     */

    @Test
    public void UnitTest_getPtyCode_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioStandard.RDS_PTY_NONE, programInfo.getPtyCode());
    }

    /*
     * UnitTest_getPtyCode_2
     */

    @Test
    public void UnitTest_getPtyCode_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(0, programInfo.getPtyCode());

    }

    /*
     * UnitTest_getPtyCode_3
     */

    @Test
    public void UnitTest_getPtyCode_3() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(0, programInfo.getPtyCode());

    }

    /*
     * UnitTest_getPtyCode_4
     */

    @Test
    public void UnitTest_getPtyCode_4() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata.Builder builder = new RadioMetadata.Builder();
        RadioMetadata radioMetadata = builder.putInt(RadioMetadata.METADATA_KEY_RDS_PTY, RadioStandard.RDS_PTY_TEST).build();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioStandard.RDS_PTY_TEST, programInfo.getPtyCode());
    }

    /*
     * UnitTest_getPtyCode_5
     */

    @Test
    public void UnitTest_getPtyCode_5() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioStandard.RDS_PTY_NONE, programInfo.getPtyCode());
    }

    /*
     * UnitTest_getPtyCode_6
     */

    @Test
    public void UnitTest_getPtyCode_6() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, null, null);

        assertEquals(RadioStandard.RDS_PTY_NONE, programInfo.getPtyCode());
    }

    /*
     * UnitTest_getPtyCode_7
     */

    @Test
    public void UnitTest_getPtyCode_7() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioStandard.RDS_PTY_NONE, programInfo.getPtyCode());
    }

    /*
     * UnitTest_getPtyCode_8
     */

    @Test
    public void UnitTest_getPtyCode_8() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM_HD, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioStandard.RDS_PTY_NONE, programInfo.getPtyCode());
    }

    /*
     * UnitTest_getPtyCode_9
     */

    @Test
    public void UnitTest_getPtyCode_9() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM_HD, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioStandard.RDS_PTY_NONE, programInfo.getPtyCode());
    }

    /*
     * UnitTest_getPtyCode_10
     */

    @Test
    public void UnitTest_getPtyCode_10() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 50, radioMetadata, null);

        assertEquals(RadioStandard.RDS_PTY_NONE, programInfo.getPtyCode());
    }

    /*
     * UnitTest_getPtyCode_11
     */

    @Test
    public void UnitTest_getPtyCode_11() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 50, radioMetadata, null);

        assertEquals(RadioStandard.RDS_PTY_NONE, programInfo.getPtyCode());
    }

    /*
     * UnitTest_getGenre_1
     */

    @Test
    public void UnitTest_getGenre_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioStandard.GENRE_NONE, programInfo.getGenre(RadioStandard.PTY_TYPE_RDS));
    }

    /*
     * UnitTest_getGenre_2
     */

    @Test
    public void UnitTest_getGenre_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioStandard.GENRE_NONE, programInfo.getGenre(RadioStandard.PTY_TYPE_RDS));
    }

    /*
     * UnitTest_getGenre_3
     */

    @Test
    public void UnitTest_getGenre_3() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata.Builder builder = new RadioMetadata.Builder();

        RadioMetadata radioMetadata = builder.putInt(RadioMetadata.METADATA_KEY_RDS_PTY, RadioStandard.RDS_PTY_TEST).build();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioStandard.RDS_PTY_TEST, programInfo.getGenre(RadioStandard.PTY_TYPE_RDS));
    }

    /*
     * UnitTest_getGenre_5
     */

    @Test
    public void UnitTest_getGenre_5() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioStandard.GENRE_NONE, programInfo.getGenre(RadioStandard.PTY_TYPE_RDS));
    }

    /*
     * UnitTest_getGenre_6
     */

    @Test
    public void UnitTest_getGenre_6() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM_HD, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioStandard.GENRE_NONE, programInfo.getGenre(RadioStandard.PTY_TYPE_RDS));
    }

    /*
     * UnitTest_getGenre_7
     */

    @Test
    public void UnitTest_getGenre_7() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM_HD, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioStandard.GENRE_NONE, programInfo.getGenre(RadioStandard.PTY_TYPE_RDS));
    }

    /*
     * UnitTest_getGenre_8
     */

    @Test
    public void UnitTest_getGenre_8() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioStandard.GENRE_NONE, programInfo.getGenre(RadioStandard.PTY_TYPE_RDS));
    }

    /*
     * UnitTest_getGenre_9
     */

    @Test
    public void UnitTest_getGenre_9() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, null, null);

        assertEquals(RadioStandard.GENRE_NONE, programInfo.getGenre(RadioStandard.PTY_TYPE_RDS));
    }

    /*
     * UnitTest_getGenre_10
     */

    @Test
    public void UnitTest_getGenre_10() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioStandard.GENRE_NONE, programInfo.getGenre(RadioStandard.BAND_FM));
    }

    /*
     * UnitTest_getSubChannel_1
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_getSubChannel_1() {

        int value = 5;
        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_HD_SUBCHANNEL, value);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_HD_SUBCHANNEL, value);
        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_HD_SUBCHANNEL, value);

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, logicalId, physicalId, serviceLinkId, 0, 0, radioMetadata, null);

        int result = programInfo.getSubChannel();
        assertEquals(value + 1, result);
    }

    /*
     * UnitTest_getSubChannel_2
     */

    @Test
    public void UnitTest_getSubChannel_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 239200);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();


        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000000da11e00);
        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 239200);

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, logicalId, physicalId, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(0, programInfo.getSubChannel());
    }

    /*
     * UnitTest_getServiceName_1
     */

    @Test
    public void UnitTest_getServiceName_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getServiceName());
    }

    /*
     * UnitTest_getServiceName_2
     */

    @Test
    public void UnitTest_getServiceName_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getServiceName());
    }

    /*
     * UnitTest_getServiceName_3
     */

    @Test
    public void UnitTest_getServiceName_3() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getServiceName());
    }

    /*
     * UnitTest_getServiceName_4
     */

    @Test
    public void UnitTest_getServiceName_4() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM_HD, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getServiceName());

    }

    /*
     * UnitTest_getServiceName_5
     */

    @Test
    public void UnitTest_getServiceName_5() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM_HD, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getServiceName());

    }

    /*
     * UnitTest_getServiceName_6
     */

    @Test
    public void UnitTest_getServiceName_6() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(55, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getServiceName());

    }

    /*
     * UnitTest_getServiceName_7
     */

    @Test
    public void UnitTest_getServiceName_7() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM_HD, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getServiceName());
    }

    /*
     * UnitTest_getServiceName_8
     */

    @Test
    public void UnitTest_getServiceName_8() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getServiceName());
    }

    /*
     * UnitTest_getServiceName_9
     */

    @Test
    public void UnitTest_getServiceName_9() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, null, null);

        assertEquals("", programInfo.getServiceName());
    }

    /*
     * UnitTest_getServiceName_10
     */

    @Test
    public void UnitTest_getServiceName_10() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();


        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000000da11e00);
        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 239200);

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, logicalId, physicalId, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getServiceName());
    }

    /*
     * UnitTest_getServiceName_11
     */

    @Test
    public void UnitTest_getServiceName_11() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();

        RadioMetadata.Builder builder = new RadioMetadata.Builder();
        builder.putString(RadioMetadata.METADATA_KEY_RDS_PS,"ps name : aaaaaaa");
        RadioMetadata radioMetadata = builder.build();

        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000000da11e00);
        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 239200);

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, logicalId, physicalId, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("ps name : aaaaaaa", programInfo.getServiceName());
    }

    /*
     * UnitTest_getServiceName_12
     */

    @Test
    public void UnitTest_getServiceName_12() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 239200);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();

        RadioMetadata.Builder builder = new RadioMetadata.Builder();
        builder.putString(RadioMetadata.METADATA_KEY_DAB_SERVICE_LABEL_NAME, RadioMetadata.METADATA_KEY_ITEM_BAND);
        RadioMetadata radioMetadata = builder.build();

        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000000da11e00);
        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 239200);

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, logicalId, physicalId, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioMetadata.METADATA_KEY_ITEM_BAND, programInfo.getServiceName());
    }

    /*
     * UnitTest_getServiceShortName_1
     */

    @Test
    public void UnitTest_getServiceShortName_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getServiceShortName());
    }

    /*
     * UnitTest_getServiceShortName_2
     */

    @Test
    public void UnitTest_getServiceShortName_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getServiceShortName());
    }

    /*
     * UnitTest_getServiceShortName_3
     */

    @Test
    public void UnitTest_getServiceShortName_3() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getServiceShortName());
    }

    /*
     * UnitTest_getServiceShortName_4
     */

    @Test
    public void UnitTest_getServiceShortName_4() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM_HD, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getServiceShortName());
    }

    /*
     * UnitTest_getServiceShortName_5
     */

    @Test
    public void UnitTest_getServiceShortName_5() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM_HD, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getServiceShortName());
    }

    /*
     * UnitTest_getServiceShortName_6
     */

    @Test
    public void UnitTest_getServiceShortName_6() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(55, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getServiceShortName());
    }

    /*
     * UnitTest_getServiceShortName_6
     */

    @Test
    public void UnitTest_getServiceShortName_7() throws NoSuchFieldException, IllegalAccessException  {


        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(55, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        Field field = mProgramInfo.getClass().getDeclaredField("mMetadata");
        field.setAccessible(true);
        field.set(mProgramInfo, null);

        assertEquals("", programInfo.getServiceShortName());

    }

    /*
     * UnitTest_getServiceShortName_8
     */

    @Test
    public void UnitTest_getServiceShortName_8() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getServiceShortName());
    }

    /*
     * UnitTest_getServiceShortName_9
     */

    @Test
    public void UnitTest_getServiceShortName_9() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getServiceShortName());
    }

    /*
     * UnitTest_getServiceShortName_10
     */

    @Test
    public void UnitTest_getServiceShortName_10() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata.Builder().putString(RadioMetadata.METADATA_KEY_RDS_PS, RadioMetadata.METADATA_KEY_ICON).build();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioMetadata.METADATA_KEY_ICON, programInfo.getServiceShortName());
    }

    /*
     * UnitTest_getServiceShortName_11
     */

    @Test
    public void UnitTest_getServiceShortName_11() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata.Builder().putString(RadioMetadata.METADATA_KEY_DAB_SERVICE_LABEL_NAME_SHORT, RadioMetadata.METADATA_KEY_ICON).build();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioMetadata.METADATA_KEY_ICON, programInfo.getServiceShortName());
    }

    /*
     * UnitTest_getEmsembleName_1
     */

    @Test
    public void UnitTest_getEnsembleName_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getEnsembleName());
    }

    /*
     * UnitTest_getEmsembleName_2
     */

    @Test
    public void UnitTest_getEnsembleName_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, null, null);

        assertEquals("", programInfo.getEnsembleName());
    }

    /*
     * UnitTest_getEmsembleName_3
     */

    @Test
    public void UnitTest_getEnsembleName_3() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getEnsembleName());
    }

    /*
     * UnitTest_getEmsembleName_4
     */

    @Test
    public void UnitTest_getEnsembleName_4() throws Exception  {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();

        RadioMetadata radioMetadata = new RadioMetadata.Builder().putString(RadioMetadata.METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME, RadioMetadata.METADATA_KEY_ICON).build();



        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioMetadata.METADATA_KEY_ICON, programInfo.getEnsembleName());
    }

    /*
     * UnitTest_getEnsemblShorteName_1
     */

    @Test
    public void UnitTest_getEnsemblShorteName_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, null, null);

        assertEquals("", programInfo.getEnsemblShorteName());
    }

    /*
     * UnitTest_getEnsemblShorteName_2
     */

    @Test
    public void UnitTest_getEnsemblShorteName_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getEnsemblShorteName());
    }

    /*
     * UnitTest_getEnsemblShorteName_3
     */

    @Test
    public void UnitTest_getEnsemblShorteName_3() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata.Builder().putString(RadioMetadata.METADATA_KEY_DAB_ENSEMBLE_LABEL_NAME_SHORT, RadioMetadata.METADATA_KEY_ICON).build();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioMetadata.METADATA_KEY_ICON, programInfo.getEnsemblShorteName());
    }

    /*
     * UnitTest_getEnsemblShorteName_4
     */

    @Test
    public void UnitTest_getEnsemblShorteName_4() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getEnsemblShorteName());
    }

    /*
     * UnitTest_getEnsembleId_1
     */

    @Test
    public void UnitTest_getEnsembleId_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_ENSEMBLE, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);
        assertEquals(87500, programInfo.getEnsembleId());
    }

    /*
     * UnitTest_getEnsembleId_2
     */

    @Test
    @Ignore("programSelectorをMockする必要あり")
    public void UnitTest_getEnsembleId_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals("", programInfo.getEnsemblShorteName());
    }

    /*
     * UnitTest_getExtendedCountryCode_1
     */

    @Test
    public void UnitTest_getExtendedCountryCode_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(0, programInfo.getExtendedCountryCode());
    }

    /*
     * UnitTest_getExtendedCountryCode_2
     */

    @Test
    public void UnitTest_getExtendedCountryCode_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, null, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(0, programInfo.getExtendedCountryCode());
    }

    /*
     * UnitTest_getExtendedCountryCode_3
     */

    @Test
    public void UnitTest_getExtendedCountryCode_3() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000000da11e00);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(0xE0, programInfo.getExtendedCountryCode());
    }


//    /*
//     * UnitTest_getExtendedCountryCode_1
//     */
//
//    @Test
//    @Ignore("programSelectorをMockする必要あり")
//    public void UnitTest_getExtendedCountryCode_1() {
//
//        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
//        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
//        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
//        RadioMetadata radioMetadata = new RadioMetadata();
//
//        RadioManager.ProgramInfo programInfo =
//                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);
//
//        assertEquals("", programInfo.getEnsemblShorteName());
//    }
//
//    /*
//     * UnitTest_getExtendedCountryCode_2
//     */
//
//    @Test
//    @Ignore("programSelectorをMockする必要あり")
//    public void UnitTest_getExtendedCountryCode_2() {
//
//        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
//        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
//        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
//        RadioMetadata radioMetadata = new RadioMetadata();
//
//        RadioManager.ProgramInfo programInfo =
//                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);
//
//        assertEquals("", programInfo.getEnsemblShorteName());
//    }
//
//    /*
//     * UnitTest_getExtendedCountryCode_3
//     */
//
//    @Test
//    @Ignore("programSelectorをMockする必要あり")
//    public void UnitTest_getExtendedCountryCode_3() {
//
//        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
//        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
//        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
//        RadioMetadata radioMetadata = new RadioMetadata();
//
//        RadioManager.ProgramInfo programInfo =
//                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);
//
//        assertEquals("", programInfo.getEnsemblShorteName());
//    }

    /*
     * UnitTest_getSCIdS_1
     */

    @Test
    public void UnitTest_getSCIdS_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(0, programInfo.getSCIdS());
    }

    /*
     * UnitTest_getSCIdS_2
     */

    @Test
    public void UnitTest_getSCIdS_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, null, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(0, programInfo.getSCIdS());
    }

    /*
     * UnitTest_getSCIdS_3
     */

    @Test
    public void UnitTest_getSCIdS_3() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000000da11e0F);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(15, programInfo.getSCIdS());
    }

//    /*
//     * UnitTest_getSCIdS_1
//     */
//
//    @Test
//    @Ignore("programSelectorをMockする必要あり")
//    public void UnitTest_getSCIdS_1() {
//
//        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
//        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
//        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
//        RadioMetadata radioMetadata = new RadioMetadata();
//
//        RadioManager.ProgramInfo programInfo =
//                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);
//
//        assertEquals("", programInfo.getEnsemblShorteName());
//    }
//
//    /*
//     * UnitTest_getSCIdS_2
//     */
//
//    @Test
//    @Ignore("programSelectorをMockする必要あり")
//    public void UnitTest_getSCIdS_2() {
//
//        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
//        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
//        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
//        RadioMetadata radioMetadata = new RadioMetadata();
//
//        RadioManager.ProgramInfo programInfo =
//                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);
//
//        assertEquals("", programInfo.getEnsemblShorteName());
//    }
//
//    /*
//     * UnitTest_getSCIdS_3
//     */
//
//    @Test
//    @Ignore("programSelectorをMockする必要あり")
//    public void UnitTest_getSCIdS_3() {
//
//        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
//        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
//        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
//        RadioMetadata radioMetadata = new RadioMetadata();
//
//        RadioManager.ProgramInfo programInfo =
//                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);
//
//        assertEquals("", programInfo.getEnsemblShorteName());
//    }

    /*
     * UnitTest_getDabSCIdSType_1
     */

    @Test
//    @Ignore("programSelectorをMockする必要あり")
    public void UnitTest_getDabSCIdSType_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();

        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000000da11e00);
        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 239200);

        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, logicalId, physicalId, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioStandard.DAB_SCIDS_TYPE_PRIMARY, programInfo.getDabSCIdSType());
    }

    /*
     * UnitTest_getDabSCIdSType_2
     */

    @Test
    public void UnitTest_getDabSCIdSType_2() {

        ProgramSelector.Identifier[] secondary = new ProgramSelector.Identifier[]{ new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, RadioStandard.HDRADIO_SUBCHANNEL_SPS1) };

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, secondary);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();

        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000001da11e00);
        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 239200);

        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, logicalId, physicalId, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioStandard.DAB_SCIDS_TYPE_PRIMARYWITHSECONDARY, programInfo.getDabSCIdSType());
    }

    /*
     * UnitTest_getDabSCIdSType_3
     */

    @Test
    public void UnitTest_getDabSCIdSType_3() {

        ProgramSelector.Identifier[] secondary = new ProgramSelector.Identifier[]{ new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, RadioStandard.HDRADIO_SUBCHANNEL_SPS1) };

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, secondary);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();

        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000001da11e0F);
        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 239200);

        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, logicalId, physicalId, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(0x0F, programInfo.getDabSCIdSType());
    }

    /*
     * UnitTest_getDabSCIdSType_4
     */

    @Test
    public void UnitTest_getDabSCIdSType_4() {

        ProgramSelector.Identifier[] secondary = new ProgramSelector.Identifier[]{ new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, RadioStandard.HDRADIO_SUBCHANNEL_SPS1) };

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, secondary);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();

        ProgramSelector.Identifier logicalId = null;
        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 239200);

        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, logicalId, physicalId, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioStandard.DAB_SCIDS_TYPE_PRIMARY, programInfo.getDabSCIdSType());
    }

    /*
     * UnitTest_getDabSCIdSType_5
     */

    @Test
    public void UnitTest_getDabSCIdSType_5() {

        int value = 0xFF;
        final long DAB_SID_EXT_MASK_TYPE_SCIDS              = 0x0000000F;

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, value);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();



        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals((value & DAB_SID_EXT_MASK_TYPE_SCIDS), programInfo.getDabSCIdSType());
    }

    /*
     * UnitTest_getDabSCIdSType_6
     */

    @Test
    public void UnitTest_getDabSCIdSType_6() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector.Identifier identifier_second = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000001da11e00);

        ProgramSelector.Identifier[] secondaryIds = {identifier_second};

        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, secondaryIds);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();

        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000000da11e00);
        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 239200);

        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, logicalId, physicalId, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(RadioStandard.DAB_SCIDS_TYPE_PRIMARYWITHSECONDARY, programInfo.getDabSCIdSType());
    }

//    /*
//     * UnitTest_getDabSCIdSType_2
//     */
//
//    @Test
//    @Ignore("programSelectorをMockする必要あり")
//    public void UnitTest_getDabSCIdSType_2() {
//
//        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
//        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
//        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
//        RadioMetadata radioMetadata = new RadioMetadata();
//
//        RadioManager.ProgramInfo programInfo =
//                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);
//
//        assertEquals("", programInfo.getEnsemblShorteName());
//    }
//
//    /*
//     * UnitTest_getDabSCIdSType_3
//     */
//
//    @Test
//    @Ignore("programSelectorをMockする必要あり")
//    public void UnitTest_getDabSCIdSType_3() {
//
//        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
//        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
//        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
//        RadioMetadata radioMetadata = new RadioMetadata();
//
//        RadioManager.ProgramInfo programInfo =
//                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);
//
//        assertEquals("", programInfo.getEnsemblShorteName());
//    }
//
//    /*
//     * UnitTest_getDabSCIdSType_4
//     */
//
//    @Test
//    @Ignore("programSelectorをMockする必要あり")
//    public void UnitTest_getDabSCIdSType_4() {
//
//        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
//        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
//        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
//        RadioMetadata radioMetadata = new RadioMetadata();
//
//        RadioManager.ProgramInfo programInfo =
//                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);
//
//        assertEquals("", programInfo.getEnsemblShorteName());
//    }
//
//    /*
//     * UnitTest_getDabSCIdSType_5
//     */
//
//    @Test
//    @Ignore("programSelectorをMockする必要あり")
//    public void UnitTest_getDabSCIdSType_5() {
//
//        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
//        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
//        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
//        RadioMetadata radioMetadata = new RadioMetadata();
//
//        RadioManager.ProgramInfo programInfo =
//                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);
//
//        assertEquals("", programInfo.getEnsemblShorteName());
//    }
//
//    /*
//     * UnitTest_getDabSCIdSType_6
//     */
//
//    @Test
//    @Ignore("programSelectorをMockする必要あり")
//    public void UnitTest_getDabSCIdSType_6() {
//
//        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
//        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
//        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
//        RadioMetadata radioMetadata = new RadioMetadata();
//
//        RadioManager.ProgramInfo programInfo =
//                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);
//
//        assertEquals("", programInfo.getEnsemblShorteName());
//    }
//
//    /*
//     * UnitTest_getDabSCIdSType_7
//     */
//
//    @Test
//    @Ignore("programSelectorをMockする必要あり")
//    public void UnitTest_getDabSCIdSType_7() {
//
//        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
//        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
//        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
//        RadioMetadata radioMetadata = new RadioMetadata();
//
//        RadioManager.ProgramInfo programInfo =
//                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);
//        assertEquals("", programInfo.getEnsemblShorteName());
//    }
//
//    /*
//     * UnitTest_getDabSCIdSType_8
//     */
//
//    @Test
//    @Ignore("programSelectorをMockする必要あり")
//    public void UnitTest_getDabSCIdSType_8() {
//
//        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
//        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
//        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
//        RadioMetadata radioMetadata = new RadioMetadata();
//
//        RadioManager.ProgramInfo programInfo =
//                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);
//
//        assertEquals("", programInfo.getEnsemblShorteName());
//    }
//
//    /*
//     * UnitTest_getDabSCIdSType_9
//     */
//
//    @Test
//    @Ignore("programSelectorをMockする必要あり")
//    public void UnitTest_getDabSCIdSType_9() {
//
//        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
//        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
//        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
//        RadioMetadata radioMetadata = new RadioMetadata();
//
//        RadioManager.ProgramInfo programInfo =
//                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);
//
//        assertEquals("", programInfo.getEnsemblShorteName());
//    }

    /*
     * UnitTest_getPrimaryServiceId_1
     */

    @Test
//    @Ignore("programSelectorをMockする必要あり")
    public void UnitTest_getPrimaryServiceId_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 1749280);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000000da11e00);
        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 239200);

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, logicalId, physicalId, serviceLinkId, 0, 0, radioMetadata, null);

//        RadioManager radioManager = Mockito.mock(RadioManager.class);
//        Mockito.when(radioManager.setAnnouncementListener(any(), any(), any())).thenReturn(RadioCommon.STATUS_OK);

        ProgramSelector primarySelector = ProgramSelector.createPrimaryComponentSelectorFromProgramInfo(selector.getBand(), physicalId, logicalId);
        RadioManager.ServiceId primaryServiceId = RadioManager.ServiceId.createSelectorServiceId(primarySelector);

        assertEquals(primaryServiceId, programInfo.getPrimaryServiceId());
    }

    /*
     * UnitTest_getPrimaryServiceId_2
     */

    @Test
//    @Ignore("programSelectorをMockする必要あり")
    public void UnitTest_getPrimaryServiceId_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 1749280);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000000da11e00);
        ProgramSelector.Identifier physicalId = null;

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, logicalId, physicalId, serviceLinkId, 0, 0, radioMetadata, null);

//        RadioManager radioManager = Mockito.mock(RadioManager.class);
//        Mockito.when(radioManager.setAnnouncementListener(any(), any(), any())).thenReturn(RadioCommon.STATUS_OK);

        boolean result = false;
        try {
            programInfo.getPrimaryServiceId();
        } catch (UnsupportedOperationException e) {
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_getPrimaryServiceId_3
     */

    @Test
//    @Ignore("programSelectorをMockする必要あり")
    public void UnitTest_getPrimaryServiceId_3() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 1749280);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        ProgramSelector.Identifier logicalId = null;
        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 239200);

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, logicalId, physicalId, serviceLinkId, 0, 0, radioMetadata, null);

//        RadioManager radioManager = Mockito.mock(RadioManager.class);
//        Mockito.when(radioManager.setAnnouncementListener(any(), any(), any())).thenReturn(RadioCommon.STATUS_OK);

        boolean result = false;
        try {
            programInfo.getPrimaryServiceId();
        } catch (UnsupportedOperationException e) {
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_getPrimaryServiceId_4
     */

    @Test
    public void UnitTest_getPrimaryServiceId_4() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 1749280);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        boolean result = false;
        try {
            programInfo.getPrimaryServiceId();
        } catch (UnsupportedOperationException e) {
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_getPrimaryServiceId_5
     */

    @Test
//    @Ignore("programSelectorをMockする必要あり")
    public void UnitTest_getPrimaryServiceId_5() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 1749280);
        ProgramSelector.Identifier identifier_second = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000001da11e00);
        ProgramSelector.Identifier[] secondaryIds = {identifier_second};

        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, secondaryIds);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000000da11e00);
        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 239200);

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, logicalId, physicalId, serviceLinkId, 0, 0, radioMetadata, null);

        ProgramSelector primarySelector = ProgramSelector.createPrimaryComponentSelector(selector);
        RadioManager.ServiceId primaryServiceId = RadioManager.ServiceId.createSelectorServiceId(primarySelector);

        assertEquals(primaryServiceId, programInfo.getPrimaryServiceId());
    }

    /*
     * UnitTest_isTuned_1
     */

    @Test
    public void UnitTest_isTuned_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        //放送局情報ビット10000
        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 16, 0, radioMetadata, null);

        assertEquals(true, programInfo.isTuned());
    }

    /*
     * UnitTest_isTuned_2
     */

    @Test
    public void UnitTest_isTuned_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        //放送局情報ビット0
        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(false, programInfo.isTuned());

    }

    /*
     * UnitTest_isStereo_1
     */

    @Test
    public void UnitTest_isStereo_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        //放送局情報ビット10000
        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 1000, 0, radioMetadata, null);

        assertEquals(true, programInfo.isStereo());

    }

    /*
     * UnitTest_isStereo_2
     */

    @Test
    public void UnitTest_isStereo_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        //放送局情報ビット0
        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(false, programInfo.isStereo());

    }

    /*
     * UnitTest_isDigital_1
     */

    @Test
    public void UnitTest_isDigital_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 194298);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(true, programInfo.isDigital());

    }

    /*
     * UnitTest_isDigital_2
     */

    @Test
    public void UnitTest_isDigital_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 53100);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(false, programInfo.isDigital());

    }

        /*
     * UnitTest_isDigital_3
     */

    @Test
    public void UnitTest_isDigital_3() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        //放送局情報ビット0
        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(false, programInfo.isDigital());

    }

    /*
     * UnitTest_isDigital_4
     */

    @Test
    public void UnitTest_isDigital_4() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_VENDOR_TI_FREQUENCY, 53100);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_TI, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(false, programInfo.isDigital());

    }

    /*
     * UnitTest_isDigital_5
     */

    @Test
    public void UnitTest_isDigital_5() throws NoSuchFieldException, IllegalAccessException  {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_VENDOR_START, 53100);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_TI, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, null, identifier, serviceLinkId, 0, 0, radioMetadata, null);


        assertEquals(true, programInfo.isDigital());

    }

    /*
     * UnitTest_isDigital_6
     */

    @Test
    public void UnitTest_isDigital_6() throws NoSuchFieldException, IllegalAccessException  {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SCID, 53100);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_TI, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, null, identifier, serviceLinkId, 0, 0, radioMetadata, null);


        assertEquals(true, programInfo.isDigital());

    }


    /*
     * UnitTest_isLive_1
     */

    @Test
    public void UnitTest_isLive_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        //放送局情報ビット0
        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 1, 0, radioMetadata, null);

        assertEquals(true, programInfo.isLive());

    }

    /*
     * UnitTest_isLive_2
     */

    @Test
    public void UnitTest_isLive_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        //放送局情報ビット0
        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(false, programInfo.isLive());

    }

    /*
     * UnitTest_isMuted_1
     */

    @Test
    public void UnitTest_isMuted_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        //放送局情報ビット10
        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 10, 0, radioMetadata, null);

        assertEquals(true, programInfo.isMuted());

    }

    /*
     * UnitTest_isMuted_2
     */

    @Test
    public void UnitTest_isMuted_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        //放送局情報ビット0
        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(false, programInfo.isMuted());

    }

    /*
     * UnitTest_isTrafficProgram_1
     */

    @Test
    public void UnitTest_isTrafficProgram_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        //放送局情報ビット0
        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, RadioManager.BROADCASTINFO_FLAG_TRAFFIC_PROGRAM, 0, radioMetadata, null);

        assertEquals(true, programInfo.isTrafficProgram());

    }

    /*
     * UnitTest_isTrafficProgram_2
     */

    @Test
    public void UnitTest_isTrafficProgram_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(false, programInfo.isTrafficProgram());
    }

    /*
     * UnitTest_isTrafficAnnouncementActive_1
     */

    @Test
    public void UnitTest_isTrafficAnnouncementActive_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, RadioManager.BROADCASTINFO_FLAG_TRAFFIC_ANNOUNCEMENT, 0, radioMetadata, null);

        assertEquals(true, programInfo.isTrafficAnnouncementActive());
    }

    /*
     * UnitTest_isTrafficAnnouncementActive_2
     */

    @Test
    public void UnitTest_isTrafficAnnouncementActive_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, RadioManager.BROADCASTINFO_FLAG_DAB_EXPLICIT_HARD_LINK, 0, radioMetadata, null);

        assertEquals(false, programInfo.isTrafficAnnouncementActive());
    }

    /*
     * UnitTest_isServiceLink_1
     */

    @Test
    public void UnitTest_isServiceLink_1() throws Exception {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager radioManager = RadioManager.getInstance();
        Field field = RadioManager.class.getDeclaredField("BROADCASTINFO_FLAG_MASK_SERVICE_LINK");
        field.setAccessible(true);
        int BROADCASTINFO_FLAG_MASK_SERVICE_LINK = (int) field.get(radioManager);

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, BROADCASTINFO_FLAG_MASK_SERVICE_LINK, 0, radioMetadata, null);

        assertEquals(true, programInfo.isServiceLink());
    }

    /*
     * UnitTest_isServiceLink_2
     */

    @Test
    public void UnitTest_isServiceLink_2() throws Exception {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(false, programInfo.isServiceLink());
    }

    /*
     * UnitTest_isDabLink_1
     */

    @Test
    public void UnitTest_isDabLink_1() throws Exception {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager radioManager = RadioManager.getInstance();
        Field field = RadioManager.class.getDeclaredField("BROADCASTINFO_FLAG_MASK_DAB_LINK");
        field.setAccessible(true);
        int BROADCASTINFO_FLAG_MASK_DAB_LINK = (int) field.get(radioManager);

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, BROADCASTINFO_FLAG_MASK_DAB_LINK, 0, radioMetadata, null);

        assertEquals(true, programInfo.isDabLink());
    }

    /*
     * UnitTest_isDabLink_2
     */

    @Test
    public void UnitTest_isDabLink_2() throws Exception {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(false, programInfo.isDabLink());
    }

    /*
     * UnitTest_isFmLink_1
     */

    @Test
    public void UnitTest_isFmLink_1() throws Exception {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager radioManager = RadioManager.getInstance();
        Field field = RadioManager.class.getDeclaredField("BROADCASTINFO_FLAG_MASK_FM_LINK");
        field.setAccessible(true);
        int BROADCASTINFO_FLAG_MASK_FM_LINK = (int) field.get(radioManager);

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, BROADCASTINFO_FLAG_MASK_FM_LINK, 0, radioMetadata, null);

        assertEquals(true, programInfo.isFmLink());
    }

    /*
     * UnitTest_isFmLink_2
     */

    @Test
    public void UnitTest_isFmLink_2() throws Exception {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(false, programInfo.isFmLink());
    }

    /*
     * UnitTest_getServiceLinkStatus_1
     */

    @Test
    public void UnitTest_getServiceLinkStatus_1() throws Exception {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager radioManager = RadioManager.getInstance();
        Field field = RadioManager.class.getDeclaredField("BROADCASTINFO_FLAG_MASK_SERVICE_LINK");
        field.setAccessible(true);
        int BROADCASTINFO_FLAG_MASK_SERVICE_LINK = (int) field.get(radioManager);

        Field field2 = RadioManager.class.getDeclaredField("BROADCASTINFO_FLAG_MASK_FM_LINK");
        field2.setAccessible(true);
        int BROADCASTINFO_FLAG_MASK_FM_LINK = (int) field2.get(radioManager);

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, BROADCASTINFO_FLAG_MASK_FM_LINK, 0, radioMetadata, null);

        int answer = (programInfo.getBroadcastInfoFlags() & BROADCASTINFO_FLAG_MASK_SERVICE_LINK);

        assertEquals(answer, programInfo.getServiceLinkStatus());
    }

    /*
     * UnitTest_getBroadcastInfoFlags_1
     */

    @Test
    public void UnitTest_getBroadcastInfoFlags_1() throws Exception {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager radioManager = RadioManager.getInstance();
        Field field = RadioManager.class.getDeclaredField("BROADCASTINFO_FLAG_MASK_FM_LINK");
        field.setAccessible(true);
        int BROADCASTINFO_FLAG_MASK_FM_LINK = (int) field.get(radioManager);


        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, BROADCASTINFO_FLAG_MASK_FM_LINK, 0, radioMetadata, null);

        assertEquals(BROADCASTINFO_FLAG_MASK_FM_LINK, programInfo.getBroadcastInfoFlags());
    }

    /*
     * UnitTest_isRds_1
     */

    @Test
    public void UnitTest_isRds_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, RadioManager.BROADCASTINFO_FLAG_TRAFFIC_ANNOUNCEMENT, 0, radioMetadata, null);


        assertEquals(false, programInfo.isRds());

    }

    /*
     * UnitTest_isRds_2
     */

    @Test
    public void UnitTest_isRds_2() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, RadioManager.BROADCASTINFO_FLAG_TRAFFIC_ANNOUNCEMENT, 0, radioMetadata, null);

        assertEquals(true, programInfo.isRds());

    }

    /*
     * UnitTest_isRds_3
     */

    @Test
    public void UnitTest_isRds_3() throws NoSuchFieldException, IllegalAccessException  {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector.Identifier identifier2 = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector.Identifier[] secondary = new ProgramSelector.Identifier[]{ identifier2 };

        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier2, identifier, serviceLinkId, RadioManager.BROADCASTINFO_FLAG_TRAFFIC_ANNOUNCEMENT, 0, radioMetadata, null);

//        Field field = mProgramInfo.getClass().getDeclaredField("mLogicalId");
//        field.setAccessible(true);
//        field.set(mProgramInfo, null);


        assertEquals(true, programInfo.isRds());

    }

    /*
     * UnitTest_isRds_4
     */

    @Test
    public void UnitTest_isRds_4() throws NoSuchFieldException, IllegalAccessException  {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, RadioManager.BROADCASTINFO_FLAG_TRAFFIC_ANNOUNCEMENT, 0, radioMetadata, null);

        Field field = programInfo.getClass().getDeclaredField("mLogicalId");
        field.setAccessible(true);
        field.set(programInfo, null);


        assertEquals(false, programInfo.isRds());

    }


    /*
     * UnitTest_getSignalStrength_1
     */

    @Test
    @Ignore("RadioMetadataの構成を見直す必要あり")
    public void UnitTest_getSignalStrength_1() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        assertEquals(0, mProgramInfo.getSignalStrength());
    }

    /*
     * UnitTest_getMetadata_1
     */

    @Test
    public void UnitTest_getMetadata_1() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        RadioMetadata radioMetadata = mProgramInfo.getMetadata();
        assertEquals(true, radioMetadata instanceof RadioMetadata);
    }

    /*
     * UnitTest_getVendorInfo_2
     */

    @Test
    public void UnitTest_getVendorInfo_2() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        HashMap<String, String> map = new HashMap<>();
        assertEquals(map, mProgramInfo.getVendorInfo());  
    }

    /*
     * UnitTest_ProgramInfo_10
     */

    @Test
    public void UnitTest_ProgramInfo_10() throws Exception {

        Parcel parcel = Parcel.obtain();
        mProgramInfo.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.ProgramInfo.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ProgramInfo parcelProgramInfo = (RadioManager.ProgramInfo)cnst.newInstance(parcel);

        assertEquals(mProgramInfo.getSelector(), parcelProgramInfo.getSelector());
    }

    /*
     * UnitTest_ProgramInfo_11
     */

    @Test
    public void UnitTest_ProgramInfo_11() throws Exception {

        Parcel parcel = Parcel.obtain();
        mProgramInfo.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.ProgramInfo.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ProgramInfo parcelProgramInfo = (RadioManager.ProgramInfo)cnst.newInstance(parcel);

        assertEquals(mProgramInfo.getLogicalId(), parcelProgramInfo.getLogicalId());
    }

    /*
     * UnitTest_ProgramInfo_12
     */

    @Test
    public void UnitTest_ProgramInfo_12() throws Exception {

        Parcel parcel = Parcel.obtain();
        mProgramInfo.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.ProgramInfo.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ProgramInfo parcelProgramInfo = (RadioManager.ProgramInfo)cnst.newInstance(parcel);

        assertEquals(mProgramInfo.getPhysicalId(), parcelProgramInfo.getPhysicalId());
    }

    /*
     * UnitTest_ProgramInfo_13
     */

    @Test
    public void UnitTest_ProgramInfo_13() throws Exception {

        Parcel parcel = Parcel.obtain();
        mProgramInfo.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.ProgramInfo.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ProgramInfo parcelProgramInfo = (RadioManager.ProgramInfo)cnst.newInstance(parcel);

        assertEquals(mProgramInfo.getServiceLinkId(), parcelProgramInfo.getServiceLinkId());
    }

    /*
     * UnitTest_ProgramInfo_14
     */

    @Test
    public void UnitTest_ProgramInfo_14() throws Exception {

        Parcel parcel = Parcel.obtain();
        mProgramInfo.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.ProgramInfo.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ProgramInfo parcelProgramInfo = (RadioManager.ProgramInfo)cnst.newInstance(parcel);

        assertEquals(mProgramInfo.getBroadcastInfoFlags(), parcelProgramInfo.getBroadcastInfoFlags());
    }

    /*
     * UnitTest_ProgramInfo_15
     */

    @Test
    public void UnitTest_ProgramInfo_15() throws Exception {

        Parcel parcel = Parcel.obtain();
        mProgramInfo.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.ProgramInfo.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ProgramInfo parcelProgramInfo = (RadioManager.ProgramInfo)cnst.newInstance(parcel);

        assertEquals(mProgramInfo.getSignalStrength(), parcelProgramInfo.getSignalStrength());
    }

    /*
     * UnitTest_ProgramInfo_16
     */

    @Test
    public void UnitTest_ProgramInfo_16() throws Exception {

        Parcel parcel = Parcel.obtain();
        mProgramInfo.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.ProgramInfo.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ProgramInfo parcelProgramInfo = (RadioManager.ProgramInfo)cnst.newInstance(parcel);
        RadioMetadata radioMetadata = parcelProgramInfo.getMetadata();

        assertEquals(true, radioMetadata instanceof RadioMetadata);
    }

    /*
     * UnitTest_ProgramInfo_17
     */

    @Test
    public void UnitTest_ProgramInfo_17() throws Exception {

        Parcel parcel = Parcel.obtain();
        mProgramInfo.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.ProgramInfo.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ProgramInfo parcelProgramInfo = (RadioManager.ProgramInfo)cnst.newInstance(parcel);

        assertEquals(mProgramInfo.getVendorInfo(), parcelProgramInfo.getVendorInfo());
    }

    /*
     * UnitTest_createFromParcel_10
     */

    @Test
    public void UnitTest_createFromParcel_11() throws Exception {

        Parcel parcel = Parcel.obtain();
        mProgramInfo.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.ProgramInfo programInfo = RadioManager.ProgramInfo.CREATOR.createFromParcel(parcel);

        assertEquals(true, programInfo instanceof RadioManager.ProgramInfo);
    }

    /*
     * UnitTest_newArray_6
     */

    @Test
    public void UnitTest_newArray_6() {

        int size = 1;
        RadioManager.ProgramInfo[] programInfos = RadioManager.ProgramInfo.CREATOR.newArray(size);
        RadioManager.ProgramInfo[] testProgramInfos = new RadioManager.ProgramInfo[size];

        assertArrayEquals(programInfos, testProgramInfos);
    }

    /*
     * UnitTest_writeToParcel_28
     */

    @Test
    public void UnitTest_writeToParcel_28() {

        Parcel parcel = Parcel.obtain();
        mProgramInfo.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.ProgramInfo testProgramInfo =
                RadioManager.ProgramInfo.CREATOR.createFromParcel(parcel);

        assertEquals(mProgramInfo.getSelector(), testProgramInfo.getSelector());
    }

    /*
     * UnitTest_writeToParcel_29
     */

    @Test
    public void UnitTest_writeToParcel_29() {

        Parcel parcel = Parcel.obtain();
        mProgramInfo.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.ProgramInfo testProgramInfo =
                RadioManager.ProgramInfo.CREATOR.createFromParcel(parcel);

        assertEquals(mProgramInfo.getLogicalId(), testProgramInfo.getLogicalId());
    }

    /*
     * UnitTest_writeToParcel_30
     */

    @Test
    public void UnitTest_writeToParcel_30() {

        Parcel parcel = Parcel.obtain();
        mProgramInfo.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.ProgramInfo testProgramInfo =
                RadioManager.ProgramInfo.CREATOR.createFromParcel(parcel);

        assertEquals(mProgramInfo.getPhysicalId(), testProgramInfo.getPhysicalId());
    }

    /*
     * UnitTest_writeToParcel_31
     */

    @Test
    public void UnitTest_writeToParcel_31() {

        Parcel parcel = Parcel.obtain();
        mProgramInfo.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.ProgramInfo testProgramInfo =
                RadioManager.ProgramInfo.CREATOR.createFromParcel(parcel);

        assertEquals(mProgramInfo.getServiceLinkId(), testProgramInfo.getServiceLinkId());
    }

    /*
     * UnitTest_writeToParcel_32
     */

    @Test
    public void UnitTest_writeToParcel_32() {

        Parcel parcel = Parcel.obtain();
        mProgramInfo.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.ProgramInfo testProgramInfo =
                RadioManager.ProgramInfo.CREATOR.createFromParcel(parcel);

        assertEquals(mProgramInfo.getBroadcastInfoFlags(), testProgramInfo.getBroadcastInfoFlags());
    }

    /*
     * UnitTest_writeToParcel_33
     */

    @Test
    public void UnitTest_writeToParcel_33() {

        Parcel parcel = Parcel.obtain();
        mProgramInfo.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.ProgramInfo testProgramInfo =
                RadioManager.ProgramInfo.CREATOR.createFromParcel(parcel);

        assertEquals(mProgramInfo.getSignalStrength(), testProgramInfo.getSignalStrength());
    }

    /*
     * UnitTest_writeToParcel_34
     */

    @Test
    public void UnitTest_writeToParcel_34() {

        Parcel parcel = Parcel.obtain();
        mProgramInfo.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.ProgramInfo testProgramInfo =
                RadioManager.ProgramInfo.CREATOR.createFromParcel(parcel);
        RadioMetadata radioMetadata = testProgramInfo.getMetadata();

        assertEquals(true, radioMetadata instanceof RadioMetadata);
    }

    /*
     * UnitTest_writeToParcel_35
     */

    @Test
    public void UnitTest_writeToParcel_35() {

        Parcel parcel = Parcel.obtain();
        mProgramInfo.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.ProgramInfo testProgramInfo =
                RadioManager.ProgramInfo.CREATOR.createFromParcel(parcel);

        assertEquals(mProgramInfo.getVendorInfo(), testProgramInfo.getVendorInfo());
    }

    /*
     * UnitTest_describeContents_6
     */
    @Test
    public void UnitTest_describeContents_6() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        assertEquals(0, mProgramInfo.describeContents());
    }

    /*
     * UnitTest_toString_6
     */
    @Test
    public void UnitTest_toString_6() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        String str = mProgramInfo.toString();
        boolean flgNotEqual = !str.equals("");

        // 空文字以外の文字列返却をOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_toString_7
     */
    @Test
    public void UnitTest_toString_7() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, RadioManager.BROADCASTINFO_FLAG_TRAFFIC_ANNOUNCEMENT, 0, radioMetadata, null);



        String str = programInfo.toString();
        boolean flgNotEqual = !str.equals("");

        // 空文字以外の文字列返却をOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_toString_8
     */
    @Test
    public void UnitTest_toString_8() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, RadioManager.BROADCASTINFO_FLAG_TRAFFIC_ANNOUNCEMENT, 0, radioMetadata, null);

        String str = programInfo.toString();
        boolean flgNotEqual = !str.equals("");

        // 空文字以外の文字列返却をOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_toString_9
     */
    @Test
    public void UnitTest_toString_9() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, RadioManager.BROADCASTINFO_FLAG_TRAFFIC_ANNOUNCEMENT, 0, radioMetadata, null);

        String str = programInfo.toString();
        boolean flgNotEqual = !str.equals("");

        // 空文字以外の文字列返却をOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_hashCode_7
     */
    @Test
    public void UnitTest_hashCode_7() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        int hash = mProgramInfo.hashCode();
        boolean flgNotEqual = false;
        if(hash != 0) {
            flgNotEqual = true;
        }

        // 0でなければをOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_equals_40
     */

    @Test
    public void UnitTest_equals_40() {

        ProgramSelector.Identifier identifier =
            new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        serviceLinkId.add(identifier);
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo = 
            new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 50, radioMetadata, null);

        RadioManager.ProgramInfo programInfoTest =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 50, radioMetadata, null);


        assertEquals(true, programInfo.equals(programInfoTest));
    }

    /*
     * UnitTest_equals_41
     */
    @Test
    public void UnitTest_equals_41() {

        ProgramSelector.Identifier identifier = 
            new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        serviceLinkId.add(identifier);
        RadioManager.ProgramInfo programInfo = 
            new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, null, null);

        assertEquals(true, programInfo.equals(programInfo));
    }

    /*
     * UnitTest_equals_42
     */
    @Test
    public void UnitTest_equals_42() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        Object target = new Object();
        boolean flgEqual = mProgramInfo.equals(target);
        
        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_43
     */
    @Test
    public void UnitTest_equals_43() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        ProgramSelector.Identifier identifier = 
            new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_AM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        serviceLinkId.add(identifier);
        RadioManager.ProgramInfo programInfo = 
            new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, null, null);

        assertEquals(false, mProgramInfo.equals(programInfo));
    }

    /*
     * UnitTest_equals_44
     */
    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_equals_44() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        ProgramSelector.Identifier identifier = 
            new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_VENDOR_PRIMARY_START, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        serviceLinkId.add(identifier);
        RadioManager.ProgramInfo programInfo = 
            new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, null, null);

        assertEquals(false, mProgramInfo.equals(programInfo));
    }

    /*
     * UnitTest_equals_45
     */
    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_equals_45() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        ProgramSelector.Identifier identifier = 
            new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector.Identifier identifierPhycal = 
            new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_VENDOR_PRIMARY_START, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        serviceLinkId.add(identifier);
        RadioManager.ProgramInfo programInfo = 
            new RadioManager.ProgramInfo(selector, identifier, identifierPhycal, serviceLinkId, 0, 0, null, null);

        assertEquals(false, mProgramInfo.equals(programInfo));
    }

    /*
     * UnitTest_equals_46
     */
    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_equals_46() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        ProgramSelector.Identifier identifier = 
            new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector.Identifier identifierPhycal = 
            new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_VENDOR_PRIMARY_START, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        serviceLinkId.add(identifierPhycal);
        RadioManager.ProgramInfo programInfo = 
            new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, null, null);

        assertEquals(false, mProgramInfo.equals(programInfo));
    }

    /*
     * UnitTest_equals_47
     */
    @Test
    public void UnitTest_equals_47() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        ProgramSelector.Identifier identifier = 
            new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        serviceLinkId.add(identifier);
        RadioManager.ProgramInfo programInfo = 
            new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 1, 0, null, null);

        assertEquals(false, mProgramInfo.equals(programInfo));
    }

    /*
     * UnitTest_equals_48
     */
    @Test
    public void UnitTest_equals_48() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        ProgramSelector.Identifier identifier = 
            new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        serviceLinkId.add(identifier);
        RadioManager.ProgramInfo programInfo = 
            new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 1, null, null);

        assertEquals(false, mProgramInfo.equals(programInfo));
    }

    /*
     * UnitTest_equals_49
     */
    @Test
    public void UnitTest_equals_49() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        ProgramSelector.Identifier identifier = 
            new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        serviceLinkId.add(identifier);
        RadioMetadata radioMetadata = new RadioMetadata();
        RadioManager.ProgramInfo programInfo =
            new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(false, mProgramInfo.equals(programInfo));
    }

    /*
     * UnitTest_equals_50
     */
    @Test
    public void UnitTest_equals_50() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        ProgramSelector.Identifier identifier = 
            new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        serviceLinkId.add(identifier);
        //Test用にvendorInfoに仮のデータを挿入
        Map<String, String> vendorInfo = new HashMap<>();
        vendorInfo.put("Test", "1");
        RadioManager.ProgramInfo programInfo = 
            new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, null, vendorInfo);

        assertEquals(false, mProgramInfo.equals(programInfo));
    }

    /*
     * UnitTest_equals_176
     */
    @Test
    public void UnitTest_equals_176() {
        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        assertEquals(false, mProgramInfo.equals(null));
    }

    /*
     * UnitTest_equals_177
     */
    @Test
    public void UnitTest_equals_177() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        ProgramSelector.Identifier identifier =
                new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector.Identifier identifier2 =
                new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY, 225648);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        serviceLinkId.add(identifier);
        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier2, identifier, serviceLinkId, 0, 1, null, null);

        assertEquals(false, mProgramInfo.equals(programInfo));
    }

    /*
     * UnitTest_equals_178
     */
    @Test
    public void UnitTest_equals_178() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        ProgramSelector.Identifier identifier =
                new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 50, 50, null, null);

        assertEquals(false, mProgramInfo.equals(programInfo));
    }

    /*
     * UnitTest_equals_179
     */
    @Test
    public void UnitTest_equals_179() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        ProgramSelector.Identifier identifier =
                new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 500, radioMetadata, null);

        assertEquals(false, mProgramInfo.equals(programInfo));
    }

    /*
     * UnitTest_equals_180
     */
    @Test
    public void UnitTest_equals_180() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        ProgramSelector.Identifier identifier =
                new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = null;

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 50, radioMetadata, null);

        assertEquals(false, mProgramInfo.equals(programInfo));
    }

    /*
     * UnitTest_equals_181
     */
    @Test
    public void UnitTest_equals_181() {

        ProgramSelector.Identifier identifier =
                new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();
        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");

        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 50, radioMetadata, vendorInfos);
        RadioManager.ProgramInfo mProgramInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 50, radioMetadata, null);

        assertEquals(false, mProgramInfo.equals(programInfo));
    }

    /*
     * UnitTest_clone_2
     */

    @Test
    public void UnitTest_clone_1() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();

        RadioManager.ProgramInfo testProgramInfo = mProgramInfo.cloneInstance();
        assertEquals(mProgramInfo, testProgramInfo);
    }

    /*
     * UnitTest_getPiCode_1
     */

    @Test
    public void UnitTest_getPiCode_1() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        ProgramSelector.Identifier identifier =
                new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        serviceLinkId.add(identifier);
        RadioMetadata radioMetadata = new RadioMetadata();
        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(0, mProgramInfo.getPiCode() );

    }

    /*
     * UnitTest_getPiCode_2
     */

    @Test
    public void UnitTest_getPiCode_2() throws Exception {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        ProgramSelector.Identifier identifier =
                new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        serviceLinkId.add(identifier);
        RadioMetadata radioMetadata = new RadioMetadata();
        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        Field field = programInfo.getClass().getDeclaredField("mLogicalId");
        field.setAccessible(true);
        field.set(programInfo, null);


        assertEquals(0, programInfo.getPiCode() );

    }

    /*
     * UnitTest_getPiCode_3
     */

    @Test
    public void UnitTest_getPiCode_3() {

        RadioManager.ProgramInfo mProgramInfo = Prepare_ProgramInfo();
        ProgramSelector.Identifier identifier =
                new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 87500);
        ProgramSelector.Identifier identifier2 =
                new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier2, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        serviceLinkId.add(identifier);
        RadioMetadata radioMetadata = new RadioMetadata();
        RadioManager.ProgramInfo programInfo =
                new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 0, radioMetadata, null);

        assertEquals(87500, programInfo.getPiCode() );

    }

    public RadioManager.ProgramInfo Prepare_ProgramInfo() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        List<ProgramSelector.Identifier> serviceLinkId = new ArrayList<ProgramSelector.Identifier>();
        RadioMetadata radioMetadata = new RadioMetadata();

        return new RadioManager.ProgramInfo(selector, identifier, identifier, serviceLinkId, 0, 50, radioMetadata, null);
    }

}
