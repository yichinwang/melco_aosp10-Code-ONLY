/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;


import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;
import org.junit.jupiter.api.Assertions;

import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;

public class DeviceQueryTest {
    static List<DeviceInformation> BASE_LIST = new ArrayList<DeviceInformation>();
    static{
        BASE_LIST.add(new DeviceInformation(0));
        BASE_LIST.add(new DeviceInformation(1));
        BASE_LIST.add(new DeviceInformation(2));
        BASE_LIST.add(new DeviceInformation(3));
        BASE_LIST.add(new DeviceInformation(4));
        BASE_LIST.add(new DeviceInformation(5));

        BASE_LIST.get(1).setCapability(DeviceCapability.CAP_ANDROIDAUTO);
        BASE_LIST.get(1).setCapability(DeviceCapability.CAP_BT_AUDIO);
        BASE_LIST.get(1).setCapability(DeviceCapability.CAP_BT_PHONE);
        BASE_LIST.get(1).setCapabilityState(DeviceCapability.CAP_BT_AUDIO, DeviceCapabilityState.ACTIVE);
        BASE_LIST.get(1).setExtraData(Constants.DeviceInfoKey.BT_ADDRESS, "00:00:00:00:00:01");

        BASE_LIST.get(2).setCapability(DeviceCapability.CAP_ANDROIDAUTO);
        BASE_LIST.get(2).setCapability(DeviceCapability.CAP_WIFI_ANDROIDAUTO);
        BASE_LIST.get(2).setCapability(DeviceCapability.CAP_BT_AUDIO);
        BASE_LIST.get(2).setCapability(DeviceCapability.CAP_BT_PHONE);
        BASE_LIST.get(2).setExtraData(Constants.DeviceInfoKey.BT_ADDRESS, "00:00:00:00:00:02");

        BASE_LIST.get(3).setCapability(DeviceCapability.CAP_CARPLAY);
        BASE_LIST.get(3).setCapability(DeviceCapability.CAP_BT_AUDIO);
        BASE_LIST.get(3).setCapability(DeviceCapability.CAP_BT_PHONE);
        BASE_LIST.get(3).setCapabilityState(DeviceCapability.CAP_CARPLAY, DeviceCapabilityState.ACTIVE);
        BASE_LIST.get(3).setExtraData(Constants.DeviceInfoKey.BT_ADDRESS, "00:00:00:00:00:03");

        BASE_LIST.get(4).setCapability(DeviceCapability.CAP_CARPLAY);
        BASE_LIST.get(4).setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
        BASE_LIST.get(4).setCapability(DeviceCapability.CAP_BT_AUDIO);
        BASE_LIST.get(4).setCapability(DeviceCapability.CAP_BT_PHONE);
        BASE_LIST.get(4).setExtraData(Constants.DeviceInfoKey.BT_ADDRESS, "00:00:00:00:00:04");
        BASE_LIST.get(4).setExtraData("aaa","ccc");

        BASE_LIST.get(5).setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
        BASE_LIST.get(5).setCapabilityState(DeviceCapability.CAP_WIFI_CARPLAY,
                DeviceCapabilityState.ACTIVE);
        BASE_LIST.get(5).setExtraData(Constants.DeviceInfoKey.BT_ADDRESS, "00:00:00:00:00:05");
        BASE_LIST.get(5).setConnected(Constants.ConnectionMethodKey.CONN_USB);
        BASE_LIST.get(5).setExtraData("aaa","bbb");
    }

    @Test
    public void get_all() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery().eval(BASE_LIST);
        assertEquals(BASE_LIST.size(), ret.size());
    }


    @Test
    public void collect_id() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery().fromId(4).eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(1, ret.size());
        assertEquals(4, ret.get(0).getId());
    }

    @Test
    public void collect_id_none() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery().fromId(411).eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(0, ret.size());
    }

    @Test
    public void collect_ids_couple() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery().fromIds(new int[]{2, 5}).eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(2, ret.size());
        assertEquals(2, ret.get(0).getId());
        assertEquals(5, ret.get(1).getId());
    }

    @Test
    public void collect_ids_none() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery().fromIds(new int[]{100, 1111}).eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(0, ret.size());
    }

    @Test
    public void collect_ids_empty() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery().fromIds(new int[]{}).eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(0, ret.size());
    }

    @Test
    public void collect_cap_carplay() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery().hasCapability(DeviceCapability.CAP_CARPLAY).eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(2, ret.size());
        assertEquals(3, ret.get(0).getId());
        assertEquals(4, ret.get(1).getId());
    }

    @Test
    public void collect_cap_none() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery().hasCapability(DeviceCapability.CAP_CARLIFE).eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(0, ret.size());
    }

    @Test
    public void collect_actcap_carplay() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery().actCapability(DeviceCapability.CAP_CARPLAY).eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(1, ret.size());
        assertEquals(3, ret.get(0).getId());
    }

    @Test
    public void collect_actcap_none() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery().actCapability(DeviceCapability.CAP_CARLIFE).eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(0, ret.size());
    }

    @Test
    public void has_btmac() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery().hasBTMac().eval(BASE_LIST);
        assertEquals(5, ret.size());
        assertNotEquals(0, ret.get(0).getId());
        assertNotEquals(0, ret.get(1).getId());
        assertNotEquals(0, ret.get(2).getId());
        assertNotEquals(0, ret.get(3).getId());
        assertNotEquals(0, ret.get(4).getId());
    }

    @Test
    public void collect_btmac() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery().eqBTMac("00:00:00:00:00:04").eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(1, ret.size());
        assertEquals(4, ret.get(0).getId());
    }

    @Test
    public void collect_btmac_none() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery().eqBTMac("01:00:00:00:00:04").eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(0, ret.size());
    }

    @Test
    public void collect_btmac_null() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery().eqBTMac(null).eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(1, ret.size());
        assertEquals(0, ret.get(0).getId());
    }


    @Test
    public void and_chain() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery()
                .hasCapability(DeviceCapability.CAP_BT_AUDIO)
                .and(q->q
                        .hasCapability(DeviceCapability.CAP_CARPLAY))
                .eval(BASE_LIST);

        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(2, ret.size());
        assertEquals(3, ret.get(0).getId());
        assertEquals(4, ret.get(1).getId());
    }
    @Test
    public void and_chain2() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery()
                .hasCapability(DeviceCapability.CAP_CARPLAY)
                .and(q->q
                        .hasCapability(DeviceCapability.CAP_WIFI_CARPLAY))
                .eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(1, ret.size());
        assertEquals(4, ret.get(0).getId());
    }

    @Test
    public void or_chain() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery()
                .hasCapability(DeviceCapability.CAP_ANDROIDAUTO)
                .or(q->q
                        .hasCapability(DeviceCapability.CAP_CARPLAY))
                .eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(4, ret.size());
        assertEquals(1, ret.get(0).getId());
        assertEquals(2, ret.get(1).getId());
        assertEquals(3, ret.get(2).getId());
        assertEquals(4, ret.get(3).getId());
    }
    @Test
    public void or_chain2() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery()
                .hasCapability(DeviceCapability.CAP_CARPLAY)
                .or(q->q
                        .hasCapability(DeviceCapability.CAP_WIFI_CARPLAY))
                .eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(3, ret.size());
        assertEquals(3, ret.get(0).getId());
        assertEquals(4, ret.get(1).getId());
        assertEquals(5, ret.get(2).getId());
    }

    @Test
    public void xor_chain() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery()
                .hasCapability(DeviceCapability.CAP_ANDROIDAUTO)
                .xor(q->q
                        .hasCapability(DeviceCapability.CAP_CARPLAY))
                .eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(4, ret.size());
        assertEquals(1, ret.get(0).getId());
        assertEquals(2, ret.get(1).getId());
        assertEquals(3, ret.get(2).getId());
        assertEquals(4, ret.get(3).getId());
    }

    @Test
    public void xor_chain2() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery()
                .hasCapability(DeviceCapability.CAP_CARPLAY)
                .xor(q->q
                        .hasCapability(DeviceCapability.CAP_WIFI_CARPLAY))
                .eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(2, ret.size());
        assertEquals(3, ret.get(0).getId());
        assertEquals(5, ret.get(1).getId());
    }

    @Test
    public void xor_chain2_reverse() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery()
                .hasCapability(DeviceCapability.CAP_WIFI_CARPLAY)
                .xor(q->q
                        .hasCapability(DeviceCapability.CAP_CARPLAY))
                .eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(2, ret.size());
        assertEquals(3, ret.get(0).getId());
        assertEquals(5, ret.get(1).getId());
    }

    @Test
    public void exclude_chain() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery()
                .hasCapability(DeviceCapability.CAP_ANDROIDAUTO)
                .exclude(q->q.hasCapability(DeviceCapability.CAP_WIFI_ANDROIDAUTO))
                .eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(1, ret.size());
        assertEquals(1, ret.get(0).getId());
    }

    @Test
    public void nothave_cap() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery()
                .nothaveCapability(DeviceCapability.CAP_CARPLAY)
                .and(q->q.nothaveCapability(DeviceCapability.CAP_WIFI_CARPLAY))
                .eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(3, ret.size());
        assertEquals(0, ret.get(0).getId());
        assertEquals(1, ret.get(1).getId());
        assertEquals(2, ret.get(2).getId());
    }

    @Test
    public void act_cap() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery()
                .actCapability(DeviceCapability.CAP_WIFI_CARPLAY)
                .eval(BASE_LIST);
        assertEquals(1, ret.size());
        assertEquals(5, ret.get(0).getId());
    }


    @Test
    public void notact_cap1() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery()
                .notActCapability(DeviceCapability.CAP_WIFI_CARPLAY)
                .eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(5, ret.size());
        assertEquals(0, ret.get(0).getId());
        assertEquals(4, ret.get(4).getId());
    }

    @Test
    public void notact_cap2() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery()
                .hasCapability(DeviceCapability.CAP_WIFI_CARPLAY)
                .and(q->q.notActCapability(DeviceCapability.CAP_WIFI_CARPLAY))
                .eval(BASE_LIST);
        assertEquals(1, ret.size());
        assertEquals(4, ret.get(0).getId());
    }

    @Test
    public void disact_cap() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery()
                .hasCapability(DeviceCapability.CAP_WIFI_CARPLAY)
                .and(q->q.disactCapability(DeviceCapability.CAP_WIFI_CARPLAY))
                .eval(BASE_LIST);
        assertEquals(1, ret.size());
        assertEquals(4, ret.get(0).getId());
    }

    @Test
    public void notdisact_cap() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery()
                .hasCapability(DeviceCapability.CAP_WIFI_CARPLAY)
                .and(q->q.notDisactCapability(DeviceCapability.CAP_WIFI_CARPLAY))
                .eval(BASE_LIST);
        assertEquals(1, ret.size());
        assertEquals(5, ret.get(0).getId());
    }

    @Test
    public void get_connected() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery()
                .isConnected(Constants.ConnectionMethodKey.CONN_USB)
                .eval(BASE_LIST);
        assertEquals(1, ret.size());
        assertEquals(5, ret.get(0).getId());
    }

    @Test
    public void get_notconnected() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery()
                .isNotConnected(Constants.ConnectionMethodKey.CONN_USB)
                .eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(5, ret.size());
        assertEquals(4, ret.get(4).getId());
    }

    @Test
    public void match_extra() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery()
                .matchExtra("aaa","bbb")
                .eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(1, ret.size());
        assertEquals(5, ret.get(0).getId());
    }

    @Test
    public void notmatch_extra() throws Exception{
        List<DeviceInformation> ret = new DeviceQuery()
                .notMatchExtra("aaa","bbb")
                .eval(BASE_LIST);
        ret.sort((a,b)->a.getId()-b.getId());
        assertEquals(5, ret.size());
        assertNotEquals(5, ret.get(4).getId());
    }


    @Test
    public void illegal1() throws Exception{
        DeviceQuery a = new DeviceQuery();

        a.and(a);
        Assertions.assertThrows(IllegalArgumentException.class, () -> a.eval(BASE_LIST));
    }

    @Test
    public void illegal2() throws Exception{
        DeviceQuery a = new DeviceQuery();
        DeviceQuery b = new DeviceQuery();

        a.and(b);
        b.and(a);
        Assertions.assertThrows(IllegalArgumentException.class, () -> a.eval(BASE_LIST));
    }

    @Test
    public void illegal3() throws Exception{
        DeviceQuery a = new DeviceQuery();
        DeviceQuery b = new DeviceQuery();

        a.or(b);
        b.or(a);
        Assertions.assertThrows(IllegalArgumentException.class, () -> a.eval(BASE_LIST));
    }

    @Test
    public void illegal4() throws Exception{
        DeviceQuery a = new DeviceQuery();
        DeviceQuery b = new DeviceQuery();

        a.xor(b);
        b.xor(a);
        Assertions.assertThrows(IllegalArgumentException.class, () -> a.eval(BASE_LIST));
    }

    @Test
    public void illegal5() throws Exception{
        DeviceQuery a = new DeviceQuery();
        DeviceQuery b = new DeviceQuery();

        a.exclude(b);

        b.exclude(a);
        Assertions.assertThrows(IllegalArgumentException.class, () -> a.eval(BASE_LIST));
    }

    @Test
    public void testToString() {
        DeviceQuery q = new DeviceQuery()
                .hasBTMac()
                .exclude(new DeviceQuery().disactCapability("aa"));
        assertEquals("[op:1, op:7,p:[op:12,p:aa]]", q.toString());
    }
}

