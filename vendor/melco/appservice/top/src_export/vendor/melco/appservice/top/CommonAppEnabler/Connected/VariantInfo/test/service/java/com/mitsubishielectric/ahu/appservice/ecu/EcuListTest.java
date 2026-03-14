/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.ecu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;

import com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.ecu.EcuList;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
public class EcuListTest {

    private final String PROXI_KEY = "proxiKey";
    private final String CHANNEL_NAME = "channelName";
    private final String FRAME_NAME = "frameName";
    private final String SIGNAL_NAME = "signalName";
    private final String ECU_NAME = "ecuName";

    private final int EMPTY_LIST_SIZE = 0;

    private void verifyEcuItemSourceProxy(EcuList list) {
        int listLength = list.getCount();
        assertNotEquals(listLength, EMPTY_LIST_SIZE);

        for (int i = 0; i < listLength; i++) {
            EcuList.EcuItem item = list.getItem(i);
            assertFalse(item.getEcuName().isEmpty());
            assertFalse(((EcuList.EcuItemSourceProxi)item.getEcuSource()).getProxiKey().isEmpty());
        }
    }

    private void verifyEcuItemSourceCan(EcuList list) {
        int listLength = list.getCount();
        assertNotEquals(listLength, EMPTY_LIST_SIZE);
        for (int i = 0; i < listLength - 1; i++) {
            EcuList.EcuItem item = list.getItem(i);
            assertFalse(item.getEcuName().isEmpty());
            assertFalse(((EcuList.EcuItemSourceCan)item.getEcuSource()).getChannelName().isEmpty());
            assertFalse(((EcuList.EcuItemSourceCan)item.getEcuSource()).getFrameName().isEmpty());
            assertFalse(((EcuList.EcuItemSourceCan)item.getEcuSource()).getSignalName().isEmpty());
        }

        /*
         * for all PNET models, the last element in the EcuList is LTM which
         * always has an available  Can Signal Source
         */
        int lastIndex = listLength - 1;
        EcuList.EcuItem item = list.getItem(lastIndex);
        assertFalse(item.getEcuName().isEmpty());
        assertEquals(item.getEcuSourceType(),
                EcuList.EcuItemSource.ECU_ITEM_SOURCE_ALWAYS_AVAILABLE);
    }

    @Test
    public void REF_8406_UT_001_EcuList_EcuItemSourceProxi() {
        EcuList.EcuItemSourceProxi obj = new EcuList.EcuItemSourceProxi(PROXI_KEY);
        assertEquals(obj.getSourceType(), EcuList.EcuItemSource.ECU_ITEM_SOURCE_PROXY);
        assertEquals(obj.getProxiKey(), PROXI_KEY);
    }

    @Test
    public void REF_8406_UT_002_EcuList_EcuItemSourceCan() {
        EcuList.EcuItemSourceCan obj = new EcuList.EcuItemSourceCan(
                CHANNEL_NAME, FRAME_NAME, SIGNAL_NAME);
        assertEquals(obj.getSourceType(), EcuList.EcuItemSource.ECU_ITEM_SOURCE_CAN);
        assertEquals(obj.getChannelName(), CHANNEL_NAME);
        assertEquals(obj.getFrameName(), FRAME_NAME);
        assertEquals(obj.getSignalName(), SIGNAL_NAME);
    }

    @Test
    public void REF_8406_UT_003_EcuList_EcuItem() {
        EcuList.EcuItemSourceProxi source = new EcuList.EcuItemSourceProxi(PROXI_KEY);
        EcuList.EcuItem obj = new EcuList.EcuItem(ECU_NAME, source);
        assertEquals(obj.getEcuName(), ECU_NAME);
        assertEquals(obj.getEcuSource(), source);
        assertEquals(obj.getEcuSourceType(), EcuList.EcuItemSource.ECU_ITEM_SOURCE_PROXY);
    }

    @Test
    public void REF_8406_UT_004_EcuList_EcuItem_sourceAlwaysAvailable() {
        EcuList.EcuItem obj = new EcuList.EcuItem(ECU_NAME);
        assertEquals(obj.getEcuName(), ECU_NAME);
        assertEquals(obj.getEcuSource(), null);
        assertEquals(obj.getEcuSourceType(),
                EcuList.EcuItemSource.ECU_ITEM_SOURCE_ALWAYS_AVAILABLE);
    }

    @Test
    public void REF_8406_UT_005_EcuList_Ecus_ATL_DT() {
        EcuList obj = new Ecus_ATL_DT();
        verifyEcuItemSourceProxy(obj);
    }

    @Test
    public void REF_8406_UT_006_EcuList_Ecus_PNET_DJ_D2() {
        EcuList obj = new Ecus_PNET_DJ_D2();
        verifyEcuItemSourceCan(obj);
    }

    @Test
    public void REF_8406_UT_007_EcuList_Ecus_PNET_DT() {
        EcuList obj = new Ecus_PNET_DT();
        verifyEcuItemSourceCan(obj);
    }

    @Test
    public void REF_8406_UT_008_EcuList_Ecus_PNET_RU() {
        EcuList obj = new Ecus_PNET_RU();
        verifyEcuItemSourceCan(obj);
    }
}
