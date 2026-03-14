package com.siriusxm.dlapiunittests.gen7;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.Binary;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.Fwu;
import com.sxm.sxedl.SxmEvent;
import com.sxm.sxedl.remote.Executor;

import java.io.ByteArrayInputStream;
import java.io.FilterInputStream;
import java.io.InputStream;
import java.io.IOException;

public class FwuTest extends DlTestCase {
	
    private EventStream getEventStream() {
        return getEventStream(Fwu.SERVICE_NAME, Fwu.EVENTS);
    }

    int fwuSize = 20480;

    public void testGetStatus0() throws DlException {
        Fwu a = getBrokenFwu();
        assertNotNull("Null Fwu", a);

        Fwu.Status out = new Fwu.Status();
        try {
            a.status(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch(DlException e) {
            // expected
        }
    }

    public void testGetStatus1() throws DlException {
        Fwu a = getFwu();
        assertNotNull("Null Fwu", a);

        Fwu.Status out = new Fwu.Status();
        Fwu.SXMError err = a.status(out);
        assertEquals("Wrong error code", Fwu.SXMError.SXM_ERR_OK, err);
        assertEquals(Fwu.ServiceStatus.SXM_SERVICE_STOPPED, out.service);
        assertEquals(Fwu.ServiceSubStatus.SXM_SUBS_UNKNOWN, out.substate);
    }

    public void testGetProgress0() throws DlException {
        Fwu a = getBrokenFwu();
        assertNotNull("Null Fwu", a);

        Fwu.FwuProgress out = new Fwu.FwuProgress();
        try {
            a.progress(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch(DlException e) {
            // expected
        }
    }

    public void testGetProgress1() throws DlException {
        Fwu a = getFwu();
        assertNotNull("Null Fwu", a);

        Fwu.FwuProgress out = new Fwu.FwuProgress();
        Fwu.SXMError err = a.progress(out);
        assertEquals("Wrong error code", Fwu.SXMError.SXM_ERR_OK, err);
        assertEquals(123, out.percentCompleted.intValue());
    }

    public void testUpload0() throws DlException {
        Fwu a = getBrokenFwu();
        assertNotNull("Null Fwu", a);

        Binary in = new Binary();
        in.setInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            a.upload(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch(DlException e) {
            // expected
        }
    }

    private void uploadImage(Fwu a) throws DlException {
        byte[] arr = new byte[fwuSize];
        for(int i = 0; i < arr.length; i++) {
            arr[i] = (byte)i;
        }
        ByteArrayInputStream is = new ByteArrayInputStream(arr);

        Binary in = new Binary();
        in.setInputStream(is, arr.length);
        Fwu.SXMError err = a.upload(in);
        assertEquals("Wrong error code", Fwu.SXMError.SXM_ERR_OK, err);
    }

    private void uploadBrokenImage(Fwu a) throws DlException {
        byte[] arr = new byte[fwuSize];
        for(int i = 0; i < arr.length; i++) {
            arr[i] = (byte)i;
        }
        ByteArrayInputStream is = new ByteArrayInputStream(arr);

        Binary in = new Binary();
        in.setInputStream(is, arr.length + 1);
        try {
            a.upload(in);
            fail("Exception must be thrown for incorrect length");
        } catch(DlException e) {
            // expected
        }
    }

    public void testUpload1() throws DlException {
        Fwu a = getFwu();
        assertNotNull("Null Fwu", a);
        uploadImage(a);
    }

    public void testUploadBroken() throws DlException {
        Fwu a = getFwu();
        assertNotNull("Null Fwu", a);
        uploadBrokenImage(a);
    }

    private static class TestInputStream extends FilterInputStream  {
        public TestInputStream(InputStream is) {
            super(is);
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            return super.read(b, off, 250);
        }
    }

    /*
     * Tests that upload() works fine with the InputStreams providing data in portions.
     */
    public void testChunkedUpload1() throws DlException {
        Fwu a = getFwu();
        assertNotNull("Null Fwu", a);

        byte[] arr = new byte[fwuSize];
        for(int i = 0; i < arr.length; i++) {
            arr[i] = (byte)i;
        }
        ByteArrayInputStream is = new ByteArrayInputStream(arr);

        Binary in = new Binary();
        in.setInputStream(new TestInputStream(is), arr.length);
        Fwu.SXMError err = a.upload(in);
        assertEquals("Wrong error code", Fwu.SXMError.SXM_ERR_OK, err);
    }

    public void testStart0() throws DlException {
        Fwu a = getBrokenFwu();
        assertNotNull("Null Fwu", a);

        try {
            a.start(new Fwu.FwuStartParams());
            fail("Exception must be thrown if server can not be connected");
        } catch(DlException e) {
            // expected
        }
    }

    void start(Fwu a) throws DlException {
        a.stop();   // stop just in case it was started
        uploadImage(a);
        Fwu.FwuStartParams in = new Fwu.FwuStartParams();
        in.dbgLvl = -1;
        Fwu.SXMError err = a.start(in);
        assertEquals("Wrong error code", Fwu.SXMError.SXM_ERR_OK, err);
    }

    public void testStart1() throws DlException {
        Fwu a = getFwu();
        assertNotNull("Null Fwu", a);
        start(a);
    }

    public void testStop0() throws DlException {
        Fwu a = getBrokenFwu();
        assertNotNull("Null Fwu", a);

        try {
            a.stop();
            fail("Exeption must be thrown if server can not be connected");
        } catch(DlException e) {
            // expected
        }
    }

    public void testStop1() throws DlException {
        Fwu a = getFwu();
        assertNotNull("Null Fwu", a);
        start(a);
        Fwu.SXMError err = a.stop();
        assertEquals("Wrong error code", Fwu.SXMError.SXM_ERR_OK, err);
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             Fwu.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(Fwu.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    /**
     * Check there is EvtFwuResult event in "fwu" event stream.
     */
    public void testEvtFwuResult() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        Fwu a = getFwu();
        assertNotNull("Null Fwu", a);
        start(a);

        SxmEvent e = fetchEvent(s, Fwu.EvtFwuResult.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Fwu.EvtFwuResult.NAME, e.getName());
        assertTrue(e instanceof Fwu.EvtFwuResult);

        Fwu.EvtFwuResult event  = (Fwu.EvtFwuResult)e;

        assertEquals("Wrong code data", Fwu.SXMError.SXM_ERR_OK, event.getData().code);
    }

    /**
     * Check there is EvtFwuProgress event in "fwu" event stream.
     */
    public void testEvtFwuProgress() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        Fwu a = getFwu();
        assertNotNull("Null Fwu", a);
        start(a);

        SxmEvent e = fetchEvent(s, Fwu.EvtFwuProgress.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Fwu.EvtFwuProgress.NAME, e.getName());
        assertTrue(e instanceof Fwu.EvtFwuProgress);

        Fwu.EvtFwuProgress event  = (Fwu.EvtFwuProgress)e;

        assertEquals("Wrong progress data", 1000, event.getData().percentCompleted.intValue());
    }

    /**
     * Check there is EvtFwuRadioinfo event in "fwu" event stream.
     */
    public void testEvtFwuRadioinfo() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        s.read(); // read EvtStreamId. make sure it is connected

        Fwu a = getFwu();
        assertNotNull("Null Fwu", a);
        Fwu.FwuStartParams in = new Fwu.FwuStartParams();
        in.dbgLvl = -1;
        in.getRadioInfoOnly = true;
        Fwu.SXMError err = a.start(in);
        assertEquals("Wrong error code", Fwu.SXMError.SXM_ERR_OK, err);

        SxmEvent e = fetchEvent(s, Fwu.EvtFwuRadioinfo.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Fwu.EvtFwuRadioinfo.NAME, e.getName());
        assertTrue(e instanceof Fwu.EvtFwuRadioinfo);

        Fwu.EvtFwuRadioinfo event  = (Fwu.EvtFwuRadioinfo)e;

        //code
        assertEquals("Wrong code data", Fwu.SXMError.SXM_ERR_OK, event.getData().code);

        Fwu.Radio out = event.getData().radio;

        // radio
        assertTrue(checkArray(out.type, 3));
        assertTrue(checkArray(out.hw_rev, 3));
        assertTrue(checkArray(out.sw_rev, 3));
        assertTrue(checkArray(out.bb_rev, 3));
        assertTrue(checkArray(out.hdec_rev, 3));
        assertTrue(checkArray(out.rf_rev, 3));
        assertTrue(checkArray(out.spl_rev, 3));
        assertTrue(out.cap.slave);
        assertTrue(out.cap.extended);
        assertTrue(out.cap.recording);
        assertTrue(out.cap.ir);
        assertTrue(out.cap.advIR);
        assertTrue(out.cap.expSmartFavs);
        assertTrue(out.cap.ipAuth);
        assertEquals(0x7f, out.cap.rawValue);
        assertEquals(1, out.blen);
        assertEquals(2, out.max_smf);
        assertEquals(3, out.max_tmix);
        assertEquals(4, out.max_sptfl);
        assertEquals(5, out.max_twnow);
    }
}
