package com.mitsubishielectric.ahu.efw.cms;

import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;

import junit.framework.TestCase;

public class TransitionEventTest extends TestCase {

    public void testGetLink() {
        TransitionEvent event = TransitionEvent.findEventByOrdinal(TransitionEvent.EV_START_ANDROID_AUTO_FORCE.ordinal());

        assertEquals(DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE, event.getLinkType());
    }

    public void testIsStart() {
        TransitionEvent event = TransitionEvent.findEventByOrdinal(TransitionEvent.EV_START_CARPLAY_FORCE.ordinal());

        assertTrue(event.isStart());
    }

    public void testGetEvent() {
        TransitionEvent event = TransitionEvent.findEventByOrdinal(TransitionEvent.EV_START_CARPLAY_AUTO.ordinal());

        assertEquals(Constants.Events.EV_START_CARPLAY_AUTO, event.getEvent());
    }

    public void testGetDeviceMirrorMode() {
        TransitionEvent event = TransitionEvent.findEventByOrdinal(TransitionEvent.EV_START_CARPLAY_AUTO.ordinal());

        assertEquals(DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()
                , event.getDeviceMirrorMode());
    }

    public void testFindEventByOrdinal() {
        assertEquals(TransitionEvent.EV_CONNECT_USB, TransitionEvent.findEventByOrdinal(TransitionEvent.EV_CONNECT_USB.ordinal()));
    }

    public void testFindEventByOrdinalReturnsNull() {
        assertNull(TransitionEvent.findEventByOrdinal(-1));
        assertNull(TransitionEvent.findEventByOrdinal(TransitionEvent.values().length + 1));
    }

    public void testFindEventByIdReturnsNull() {
        assertNull(TransitionEvent.findEventById(Constants.Events.EV_INVALID_FORCE));
    }

    public void testFindEventById() {
        assertEquals(Constants.Events.EV_START_WIFI_ANDROID_AUTO_AUTO,
                TransitionEvent
                        .findEventById(Constants.Events.EV_START_WIFI_ANDROID_AUTO_AUTO)
                        .getEvent());
    }

    public void testFindEventByNameReturnsNull() {
        assertNull(TransitionEvent.findEventByName("Test String"));
    }

    public void testFindEventByNameIfValueIsNull() {
        assertNull(TransitionEvent.findEventByName(null));
    }

    public void testFindEventByName() {
        assertEquals(Constants.Events.EV_START_CARPLAY_AUTO,
                TransitionEvent
                        .findEventByName(TransitionEvent.EV_START_CARPLAY_AUTO.toString())
                        .getEvent());
    }

    public void testGetConnectionMode() {
        assertEquals(DeviceMirrorConst.ConnMode.MODE_DEFAULT_CONN,
                TransitionEvent
                        .findEventById(Constants.Events.EV_START_IPOD_FORCE)
                        .getConnectionMode());
    }
}
