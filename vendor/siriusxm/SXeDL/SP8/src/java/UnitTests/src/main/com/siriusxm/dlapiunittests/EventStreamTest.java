package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.Audio;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;
import com.sxm.sxedl.Eventhub;
import com.sxm.sxedl.Wbmd;

import java.io.IOException;

public class EventStreamTest extends DlTestCase {

    public void testStreamID0() throws DlException, IOException {

        // concatenate Audio and Wbmd event arrays
        Class<?> events[] = new Class<?>[Audio.EVENTS.length + Wbmd.EVENTS.length];
        System.arraycopy(Audio.EVENTS, 0, events, 0, Audio.EVENTS.length);
        System.arraycopy(Wbmd.EVENTS,  0, events, Audio.EVENTS.length, Wbmd.EVENTS.length);

        EventStream s = getEventStream(Eventhub.SERVICE_NAME, events);
        assertNotNull("Null EventStream", s);

        SxmEvent e;
        // SxmEvent.StreamID may not be the first to come.
        while ((e = s.read()).getName() != SxmEvent.StreamID.NAME);
        s.close();

        assertTrue(e instanceof SxmEvent.StreamID);

        SxmEvent.StreamID streamid  = (SxmEvent.StreamID)e;

        assertNotNull(streamid.getData().id);
    }

    public void testStreamID1() throws DlException, IOException {
        EventStream s = getEventStream(Eventhub.SERVICE_NAME, new Class<?>[]{});
        assertNotNull("Null EventStream", s);

        SxmEvent e;
        // SxmEvent.StreamID may not be the first to come.
        while ((e = s.read()).getName() != SxmEvent.StreamID.NAME);
        s.close();

        assertEquals(SxmEvent.StreamID.NAME, e.getName());
        assertTrue(e instanceof SxmEvent.StreamID);

        SxmEvent.StreamID streamid  = (SxmEvent.StreamID)e;
		
        assertNotNull(streamid.getData().id);
    }

    public void testStreamClose1() throws DlException, IOException {
        EventStream s = getEventStream(Eventhub.SERVICE_NAME, new Class<?>[]{});
        assertNotNull("Null EventStream", s);

        SxmEvent e = s.read();
        s.close();

        try {
            e = s.read();
            fail("exception must be thrown");
        } catch(DlException ex) {
            // expected
        }
    }

    public void testStreamClose2() throws DlException, IOException {
        final EventStream s = getEventStream(Eventhub.SERVICE_NAME, new Class<?>[]{});

        class ControlParams {
            public boolean closed = false;
            public boolean ok = false;
        }

        final ControlParams cp = new ControlParams();

        assertNotNull("Null EventStream", s);

        Thread t = new Thread() {
            @Override
            public void run() {
                for(;;) {
                    try {
                        SxmEvent e = s.read();
                        assertNotNull(e);
                    } catch(DlException ex) {
                        synchronized (cp) {
                            if (cp.closed) {
                                cp.ok = true;
                            }
                        }
                        break;
                    }
                }
            }
        };
        t.start();

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            fail("Interrupted");
        }

        synchronized (cp) {
            cp.closed = true;
            s.close();
        }

        try {
            t.join(1000);
        } catch (InterruptedException e) {
            fail("Interrupted");
        }

        assertTrue(cp.ok);
    }
}
