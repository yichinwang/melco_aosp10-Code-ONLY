/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.cmsdclient;

import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.cms.cmsdclient.CmsMsgType;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.CmsSocketMessage;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdListener;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.UEventListener;

import junit.framework.TestCase;

import java.util.Collections;
import java.util.Map;

public class UEventListenerTest extends TestCase {

    private static final String UEVENT_STRING_WITH_MSG =
            "add@/class/input/input9/mouse2 "
            + "ACTION=add "
            + "DEVPATH=/class/input/input9/mouse2 "
            + "SUBSYSTEM=input "
            + "SEQNUM=1064 "
            + "PHYSDEVPATH=/devices/pci0000:00/0000:00:1d.1/usb2/2-2/2-2:1.0 "
            + "PHYSDEVBUS=usb "
            + "PHYSDEVDRIVER=usbhid "
            + "MAJOR=13 "
            + "MINOR=34 ";

    private static final String UEVENT_WITHOUT_MSG =
            "DRIVER=xhci_hcd "
            + "PCI_CLASS=C0330 "
            + "PCI_ID=8086:A36D "
            + "PCI_SUBSYS_ID=103C:847B "
            + "PCI_SLOT_NAME=0000:00:14.0 "
            + "MODALIAS=pci:v00008086d0000A36Dsv0000103Csd0000847Bbc0Csc03i30 ";

    public void testHandleMessage() {
        MockCmsdListener extListener = new MockCmsdListener();
        CmsSocketMessage expectedMsg = new CmsSocketMessage(
                CmsMsgType.UEVENT_MSG);
        CmsSocketMessage socketMsgAp = new CmsSocketMessage(
                CmsMsgType.GET_AP_CURRENT_CHANNEL_MSG);
        CmsSocketMessage socketMsgUEvent = new CmsSocketMessage(
                CmsMsgType.UEVENT_MSG);
        socketMsgUEvent.setPayload(UEVENT_STRING_WITH_MSG.getBytes());
        UEventListener uEventListener = new UEventListener(extListener);

        uEventListener.handleMessage(socketMsgAp);
        Map<String, String> uEvent = extListener.getEventMap();
        assertTrue(uEvent.isEmpty());

        uEventListener.handleMessage(socketMsgUEvent);
        uEvent = extListener.getEventMap();
        assertEquals(10, uEvent.size());
        assertEquals("add@/class/input/input9/mouse2", uEvent.get("MESSAGE"));
        assertEquals("add", uEvent.get("ACTION"));
        assertEquals("/class/input/input9/mouse2", uEvent.get("DEVPATH"));
        assertEquals("1064", uEvent.get("SEQNUM"));
        assertEquals("usbhid", uEvent.get("PHYSDEVDRIVER"));
        assertEquals("34", uEvent.get("MINOR"));

        socketMsgUEvent.setPayload(UEVENT_WITHOUT_MSG.getBytes());
        uEventListener.handleMessage(socketMsgUEvent);
        uEvent = extListener.getEventMap();
        assertEquals(6, uEvent.size());
        assertEquals("xhci_hcd", uEvent.get("DRIVER"));
        assertEquals("103C:847B", uEvent.get("PCI_SUBSYS_ID"));
        assertEquals("pci:v00008086d0000A36Dsv0000103Csd0000847Bbc0Csc03i30",
                uEvent.get("MODALIAS"));

        socketMsgUEvent.setPayload(new byte[0]);
        uEventListener.handleMessage(socketMsgUEvent);
        uEvent = extListener.getEventMap();
        assertTrue(uEvent.isEmpty());
    }

    private static class MockCmsdListener implements ICmsdListener {

        private Map<String, String> mEventMap = Collections.emptyMap();

        @Override
        public void handleUEvent(@NonNull Map<String, String> receivedEvent) {
            mEventMap = receivedEvent;
        }

        public Map<String, String> getEventMap() {
            return mEventMap;
        }
    }
}
