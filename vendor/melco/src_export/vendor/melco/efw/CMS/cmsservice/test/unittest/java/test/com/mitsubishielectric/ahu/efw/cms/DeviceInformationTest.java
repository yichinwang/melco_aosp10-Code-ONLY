/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.cms;

import java.lang.reflect.Constructor;
import java.util.*;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState;

import android.os.Parcel;

import junit.framework.TestCase;

public class DeviceInformationTest extends TestCase {

    @Test
    public void testConstructors() throws Exception {
        DeviceInformation t = new DeviceInformation();
        assertEquals(0, t.getId());
        t = new DeviceInformation(5);
        assertEquals(5, t.getId());
        assertEquals(0, t.getType());
        assertTrue(t.getName().isEmpty());
        assertEquals(DeviceCapability.CAP_INVALID, t.getLastActiveCapability());
        assertTrue(t.getCapabilities().isEmpty());
        assertTrue(t.getCapabilityStatus().isEmpty());
        assertTrue(t.getExtraData().isEmpty());
    }

    @Test
    public void testAccessors() throws Exception {
        DeviceInformation t = new DeviceInformation(2);
        assertEquals(2, t.getId());
        t.setId(3);
        assertEquals(3, t.getId());
        t.setType(4);
        assertEquals(4, t.getType());
        t.setName("five");
        assertEquals("five", t.getName());
        t.setState("six");
        assertEquals("six", t.getState());

        assertEquals(DeviceCapability.CAP_INVALID, t.getLastActiveCapability());
        t.setLastActiveCapability("act");
        assertEquals("act", t.getLastActiveCapability());
        t.setLastActiveCapability(null);
        assertEquals(DeviceCapability.CAP_INVALID, t.getLastActiveCapability());
    }

    @Test
    public void testConnected() throws Exception {
        DeviceInformation t = new DeviceInformation();
        assertTrue(t.getConnected().isEmpty());
        t.setConnected("seven");
        assertTrue(t.getConnected().contains("seven"));
        t.setConnected("eight");
        assertTrue(t.getConnected().contains("seven"));
        assertTrue(t.getConnected().contains("eight"));
        t.setConnected("nine");
        assertTrue(t.getConnected().contains("seven"));
        assertTrue(t.getConnected().contains("eight"));
        assertTrue(t.getConnected().contains("nine"));
        assertFalse(t.getConnected().contains("elevator"));

        t.unsetConnected("seven");
        assertFalse(t.getConnected().contains("seven"));
        assertTrue(t.getConnected().contains("eight"));
        assertTrue(t.getConnected().contains("nine"));
        t.unsetConnected("nine");
        assertTrue(t.getConnected().contains("eight"));
        assertFalse(t.getConnected().contains("nine"));
        t.unsetConnected("eight");
        assertFalse(t.getConnected().contains("eight"));
        assertTrue(t.getConnected().isEmpty());
    }

    @Test
    public void testCapabilities() throws Exception {
        DeviceInformation t = new DeviceInformation();
        assertTrue(t.getCapabilities().isEmpty());
        t.setCapability("one");
        assertTrue(t.getCapabilities().contains("one"));
        t.setCapability("two");
        assertTrue(t.getCapabilities().contains("one"));
        assertTrue(t.getCapabilities().contains("two"));
        t.setCapability("0");
        assertTrue(t.getCapabilities().contains("one"));
        assertTrue(t.getCapabilities().contains("two"));
        assertTrue(t.getCapabilities().contains("0"));
        assertFalse(t.getCapabilities().contains("elevator"));

        t.unsetCapability("one");
        assertFalse(t.getCapabilities().contains("one"));
        assertTrue(t.getCapabilities().contains("two"));
        assertTrue(t.getCapabilities().contains("0"));
        t.unsetCapability("0");
        assertTrue(t.getCapabilities().contains("two"));
        assertFalse(t.getCapabilities().contains("0"));
        t.unsetCapability("two");
        assertFalse(t.getCapabilities().contains("two"));
        assertTrue(t.getCapabilities().isEmpty());

    }

    @Test
    public void testCapabilityState() throws Exception {
        DeviceInformation t = new DeviceInformation();
        assertEquals(DeviceCapabilityState.DISACTIVE, t.getCapabilityState("cap1"));
        t.setCapabilityState("cap1",1);
        t.setCapabilityState("cap2",2);
        t.setCapabilityState("cap3",DeviceCapabilityState.DISPOSING);
        assertEquals(1, t.getCapabilityState("cap1"));
        assertEquals(2, t.getCapabilityState("cap2"));
        assertEquals(DeviceCapabilityState.DISPOSING, t.getCapabilityState("cap3"));
        t.setCapabilityState("cap1",DeviceCapabilityState.ACTIVE);
        t.setCapabilityState("cap2",DeviceCapabilityState.DISPOSING);
        assertEquals(DeviceCapabilityState.ACTIVE,    t.getCapabilityState("cap1"));
        assertEquals(DeviceCapabilityState.DISPOSING, t.getCapabilityState("cap2"));

        Set<String> cset = t.getActiveCapabilities();
        assertEquals(1, cset.size());
        assertTrue(cset.contains("cap1"));

        cset = t.getDisposingCapabilities();
        assertEquals(2, cset.size());
        assertTrue(cset.contains("cap2"));
        assertTrue(cset.contains("cap3"));


        Map<String, Integer> m = t.getCapabilityStatus();
        assertTrue(DeviceCapabilityState.ACTIVE == m.get("cap1"));
        assertTrue(DeviceCapabilityState.DISPOSING == m.get("cap2"));
        assertTrue(DeviceCapabilityState.DISPOSING == m.get("cap3"));
        assertEquals(3, m.size());
    }

    @Test
    public void testExtraData() throws Exception {
        DeviceInformation t = new DeviceInformation();
        assertTrue(t.getExtraData().isEmpty());
        assertNull(t.getExtraData("cap1"));
        t.setExtraData("cap1","1");
        assertEquals("1", t.getExtraData("cap1"));
        t.setExtraData("cap2","2");
        t.setExtraData("cap3","3");
        assertEquals("1", t.getExtraData("cap1"));
        assertEquals("2", t.getExtraData("cap2"));
        assertEquals("3", t.getExtraData("cap3"));
        t.setExtraData("cap1","0");
        assertEquals("0", t.getExtraData("cap1"));
    }

    @Test
    public void testMerge() throws Exception {
        DeviceInformation t = new DeviceInformation(1);
        DeviceInformation other = new DeviceInformation(2);
        DeviceInformation someDevice = new DeviceInformation(3);
        t.setName("t1");
        other.setName("other");
        t.setCapability("cap5");
        other.setCapability("cap6");
        t.setCapabilityState("cap1", DeviceCapabilityState.STANDBY);
        other.setCapabilityState("cap1", DeviceCapabilityState.DISPOSING);
        other.setCapabilityState("cap2", DeviceCapabilityState.ACTIVE);
        someDevice.setCapabilityState("cap2", DeviceCapabilityState.STANDBY);
        someDevice.setCapabilityState("cap3", DeviceCapabilityState.STANDBY);
        t.setExtraData("one","1");
        other.setExtraData("two","2");
        t.setConnected("seven");
        other.setConnected("eight");

        t.merge(other);
        t.merge(someDevice);

        assertEquals(1, t.getId());
        assertEquals("t1", t.getName());
        assertEquals("1", t.getExtraData("one"));
        assertEquals("2", t.getExtraData("two"));
        assertEquals(DeviceCapabilityState.DISPOSING, t.getCapabilityState("cap1"));
        assertEquals(DeviceCapabilityState.ACTIVE, t.getCapabilityState("cap2"));
        assertEquals(DeviceCapabilityState.STANDBY, t.getCapabilityState("cap3"));

        assertTrue(t.getCapabilities().contains("cap5"));

        assertTrue(t.getCapabilities().contains("cap6"));

        assertTrue(t.getConnected().contains("seven"));
        assertTrue(t.getConnected().contains("eight"));
    }

    @Test
    public void testDeviceCapability() throws Exception {
        Collection<String> all = DeviceCapability.ALL_CAPABILITIES;
        assertTrue(all.contains(DeviceCapability.CAP_INVALID));
        assertTrue(all.contains(DeviceCapability.CAP_CARPLAY));
        assertTrue(all.contains(DeviceCapability.CAP_WIFI_CARPLAY));
        assertTrue(all.contains(DeviceCapability.CAP_ANDROIDAUTO));
        assertTrue(all.contains(DeviceCapability.CAP_WIFI_ANDROIDAUTO));
        assertTrue(all.contains(DeviceCapability.CAP_USB_IPOD));

        List<String> proj = DeviceCapability.getProjectionCapabilities();
        assertTrue(proj.contains(DeviceCapability.CAP_CARPLAY));
        assertTrue(proj.contains(DeviceCapability.CAP_WIFI_CARPLAY));
        assertTrue(proj.contains(DeviceCapability.CAP_ANDROIDAUTO));
        assertTrue(proj.contains(DeviceCapability.CAP_WIFI_ANDROIDAUTO));
        assertTrue(proj.contains(DeviceCapability.CAP_USB_IPOD));


        Constructor<DeviceCapability> con = DeviceCapability.class.getDeclaredConstructor();
        con.setAccessible(true);
        DeviceCapability devcap = con.newInstance((Object[])null);
        con.setAccessible(false);
        assertNotNull(devcap.CAP_INVALID);

    }

    @Test
    public void testDeviceCapabilityState() throws Exception {
        assertFalse(DeviceCapabilityState.isAvailableState(1<<8));
        assertTrue(DeviceCapabilityState.isAvailableState(DeviceCapabilityState.DISACTIVE));
        assertTrue(DeviceCapabilityState.isAvailableState(DeviceCapabilityState.STANDBY));
        assertTrue(DeviceCapabilityState.isAvailableState(DeviceCapabilityState.ACTIVE));
        assertTrue(DeviceCapabilityState.isAvailableState(DeviceCapabilityState.DISPOSING));

        Constructor<DeviceCapabilityState> con = DeviceCapabilityState.class.getDeclaredConstructor();
        con.setAccessible(true);
        DeviceCapabilityState dc = con.newInstance((Object[])null);
        con.setAccessible(false);
        assertEquals(0, dc.DISACTIVE);
    }

    @Test
    public void testParcel() throws Exception {
        DeviceInformation t = new DeviceInformation(3);
        t.setType(4);
        t.setName("five");
        t.setState("six");
        t.setLastActiveCapability("act");

        t.setConnected("seven");
        t.setConnected("eight");

        t.setCapability("one");
        t.setCapability("two");
        t.setCapabilityState("cap1",1);
        t.setCapabilityState("cap2",2);

        t.setExtraData("e1","x1");
        t.setExtraData("e2","x2");
        t.setExtraData("e3","x3");
        assertEquals(3, t.getExtraData().size());

        assertEquals(0, t.describeContents());

        Parcel parcel = new Parcel();
        assertTrue(100 < parcel.SIZE);

        t.writeToParcel(parcel, 0);

        DeviceInformation[] del = DeviceInformation.CREATOR.newArray(5);
        assertEquals(5, del.length);

        DeviceInformation unpacked = DeviceInformation.CREATOR.createFromParcel(parcel);

        assertNotNull(unpacked);
        assertEquals(3, unpacked.getId());
        assertEquals(4, unpacked.getType());
        assertEquals("five", unpacked.getName());

        assertTrue(unpacked.getCapabilities().contains("one"));
        assertTrue(unpacked.getCapabilities().contains("two"));
        assertEquals(2, unpacked.getCapabilities().size());

        assertTrue(unpacked.getConnected().contains("seven"));
        assertTrue(unpacked.getConnected().contains("eight"));
        assertEquals(2, unpacked.getConnected().size());

        assertEquals(1, unpacked.getCapabilityState("cap1"));
        assertEquals(2, unpacked.getCapabilityState("cap2"));
        Map<String, Integer> m = unpacked.getCapabilityStatus();
        assertEquals(2, m.size());

        assertEquals(3, unpacked.getExtraData().size());
        assertEquals("x1", unpacked.getExtraData("e1"));
        assertEquals("x2", unpacked.getExtraData("e2"));
        assertEquals("x3", unpacked.getExtraData("e3"));

        assertEquals("act", unpacked.getLastActiveCapability());
    }

    // tests will be ignored due to log flooding
//    @Test
//    public void testConcurrentSetModification() throws InterruptedException {
//        DeviceInformation di = new DeviceInformation(29);
//
//        new Thread(() -> {
//            boolean add = false;
//            while (true) {
//                if (add) {
//                    di.setCapability(DeviceCapability.CAP_ANDROIDAUTO);
//                    add = false;
//                } else {
//                    di.unsetCapability(DeviceCapability.CAP_ANDROIDAUTO);
//                    add = true;
//                }
//            }
//        }).start();
//        Thread.sleep(300);
//        for (int i = 0; i < 100000; i ++) {
//            Parcel p = new Parcel();
//            di.writeToParcel(p, 0);
//
//            DeviceInformation.CREATOR.createFromParcel(p);
//        }
//    }
//
//    @Test
//    public void testConcurrentMapModification() throws InterruptedException {
//        DeviceInformation di = new DeviceInformation(29);
//
//        new Thread(() -> {
//            boolean add = false;
//            while (true) {
//                if (add) {
//                    di.setExtraData(Constants.DeviceInfoKey.PROJECTION_START, DeviceCapability.CAP_ANDROIDAUTO);
//                    add = false;
//                } else {
//                    di.setExtraData(Constants.DeviceInfoKey.PROJECTION_START, null);
//                    add = true;
//                }
//            }
//        }).start();
//        Thread.sleep(300);
//        for (int i = 0; i < 100000; i ++) {
//            Parcel p = new Parcel();
//            di.writeToParcel(p, 0);
//
//            DeviceInformation.CREATOR.createFromParcel(p);
//        }
//    }
}
