/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.BT_ADDRESS;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_BT_PHONE;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.os.Parcel;

import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.ParcelableQuery;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class ParcelableQueryTest {


    @Test
    public void testDescribeContent() {
        ParcelableQuery<DeviceQuery, DeviceInformation> query =
                new ParcelableQuery<DeviceQuery, DeviceInformation>() {
                    @Override
                    public int describeContents() {
                        return super.describeContents();
                    }
                };

        assertEquals(0, query.describeContents());
    }

    @Test
    public void testApplyString() {
        DeviceQuery query = new DeviceQuery().hasCapability(CAP_BT_PHONE);
        DeviceInformation d1 = new DeviceInformation();
        d1.setCapability(CAP_BT_PHONE);
        DeviceInformation d2 = new DeviceInformation();

        List<DeviceInformation> devices = Arrays.asList(d1, d2);

        Parcel p = new Parcel();
        p.writeParcelable(query, 0);
        DeviceQuery restored = p.readParcelable(DeviceQuery.class.getClassLoader());

        List<DeviceInformation> queryResult = restored.eval(devices);
        assertEquals(1, queryResult.size());
        assertTrue(queryResult.get(0).getCapabilities().contains(CAP_BT_PHONE));
    }

    @Test
    public void testAppy() {
        String mac = "AB:AB:AB:AB:AB:AB";

        DeviceQuery query = new DeviceQuery().hasBTMac();
        DeviceInformation d1 = new DeviceInformation();
        d1.setExtraData(BT_ADDRESS, mac);
        DeviceInformation d2 = new DeviceInformation();

        List<DeviceInformation> devices = Arrays.asList(d1, d2);

        Parcel p = new Parcel();
        p.writeParcelable(query, 0);
        DeviceQuery restored = p.readParcelable(DeviceQuery.class.getClassLoader());

        List<DeviceInformation> queryResult = restored.eval(devices);
        assertEquals(1, queryResult.size());
        assertEquals(mac, queryResult.get(0).getExtraData(BT_ADDRESS));
    }

    @Test
    public void testAppyInt() {
        DeviceQuery query = new DeviceQuery().fromId(1);
        DeviceInformation d1 = new DeviceInformation();
        d1.setId(1);
        DeviceInformation d2 = new DeviceInformation();

        List<DeviceInformation> devices = Arrays.asList(d1, d2);

        Parcel p = new Parcel();
        p.writeParcelable(query, 0);
        DeviceQuery restored = p.readParcelable(DeviceQuery.class.getClassLoader());

        List<DeviceInformation> queryResult = restored.eval(devices);
        assertEquals(1, queryResult.size());
        assertEquals(1, queryResult.get(0).getId());
    }

    @Test
    public void testApplyQuery() {
        DeviceQuery query = new DeviceQuery().fromId(1).or(new DeviceQuery().fromId(2));
        DeviceInformation d1 = new DeviceInformation();
        d1.setId(1);
        DeviceInformation d2 = new DeviceInformation();
        d2.setId(5);
        DeviceInformation d3 = new DeviceInformation();
        d3.setId(2);
        DeviceInformation d4 = new DeviceInformation();


        List<DeviceInformation> devices = Arrays.asList(d1, d2, d3, d4);

        Parcel p = new Parcel();
        p.writeParcelable(query, 0);
        DeviceQuery restored = p.readParcelable(DeviceQuery.class.getClassLoader());

        List<DeviceInformation> queryResult = restored.eval(devices);
        assertEquals(2, queryResult.size());
        assertEquals(1, queryResult.get(0).getId());
        assertEquals(2, queryResult.get(1).getId());
    }

    @Test
    public void testApplyTwoString() {
        String mac = "AB:AB:AB:AB:AB:AB";
        DeviceQuery query = new DeviceQuery().matchExtra(BT_ADDRESS, mac);
        DeviceInformation d1 = new DeviceInformation();
        d1.setExtraData(BT_ADDRESS, mac);
        DeviceInformation d2 = new DeviceInformation();

        List<DeviceInformation> devices = Arrays.asList(d1, d2);

        Parcel p = new Parcel();
        p.writeParcelable(query, 0);
        DeviceQuery restored = p.readParcelable(DeviceQuery.class.getClassLoader());

        List<DeviceInformation> queryResult = restored.eval(devices);
        assertEquals(1, queryResult.size());
        assertEquals(mac, queryResult.get(0).getExtraData(BT_ADDRESS));
    }

    @Test
    public void testApplyIntArray() {
        int[] mas = {1, 2, 3};
        DeviceQuery query = new DeviceQuery().fromIds(mas);
        DeviceInformation d1 = new DeviceInformation();
        d1.setId(1);
        DeviceInformation d2 = new DeviceInformation();
        d2.setId(5);
        DeviceInformation d3 = new DeviceInformation();
        d3.setId(2);
        DeviceInformation d4 = new DeviceInformation();

        List<DeviceInformation> devices = Arrays.asList(d1, d2, d3, d4);

        Parcel p = new Parcel();
        p.writeParcelable(query, 0);
        DeviceQuery restored = p.readParcelable(DeviceQuery.class.getClassLoader());

        List<DeviceInformation> queryResult = restored.eval(devices);
        assertEquals(2, queryResult.size());
        assertEquals(1, queryResult.get(0).getId());
        assertEquals(2, queryResult.get(1).getId());
    }

    @Test
    public void testNewArrayWithException() {
        assertNull(DeviceQuery.CREATOR.newArray(-1));
    }

    @Test
    public void testNewArray() {
        DeviceQuery[] deviceQueries = DeviceQuery.CREATOR.newArray(5);
        assertNotNull(deviceQueries);
        assertEquals(5, deviceQueries.length);
    }
}