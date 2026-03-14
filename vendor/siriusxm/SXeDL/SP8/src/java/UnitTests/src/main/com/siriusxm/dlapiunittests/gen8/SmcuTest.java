package com.siriusxm.dlapiunittests.gen8;

import com.sxm.sxedl.Binary;
import com.sxm.sxedl.CObject;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.Smcu;
import com.sxm.sxedl.SxmEvent;
import com.sxm.sxedl.remote.Executor;

import java.io.ByteArrayInputStream;
import java.io.FilterInputStream;
import java.io.InputStream;
import java.io.IOException;

public class SmcuTest extends DlTestCase {

    final int smcuSize = 20480;

    private void checkRadio(Smcu.Radio obj) {
        assertEquals("Wrong 'radioIdString' field", "radioId", obj.radioIdString);
        assertTrue(checkArray(obj.ivsmId, 5));
        assertEquals("Wrong 'moduleId' field", Smcu.ModuleId.GEN8_CE_TEST_PRODUCT, obj.moduleId);
        assertEquals("Wrong 'tunerId' field", Smcu.TunerId.NXP_MODEL_TBD, obj.tunerId);
        assertEquals("Wrong 'moduleHwVersion' field", 3, obj.moduleHwVersion);
        assertEquals("Wrong 'tunerHwVersion' field", 4, obj.tunerHwVersion);
        assertEquals("Wrong 'copfwVersionA' field", 5, obj.copfwVersionA);
        assertEquals("Wrong 'copfwVersionB' field", 6, obj.copfwVersionB);
        assertEquals("Wrong 'copfwVersionC' field", 7, obj.copfwVersionC);
        assertEquals("Wrong 'capfwVersion' field", 8, obj.capfwVersion);
        assertEquals("Wrong 'sxi8VersionA' field", 11, obj.sxi8VersionA);
        assertEquals("Wrong 'sxi8VersionB' field", 12, obj.sxi8VersionB);
        assertEquals("Wrong 'capabilities' field", 13, obj.capabilities);
        assertEquals("Wrong 'max_smf' field", 24, obj.max_smf);
        assertEquals("Wrong 'max_tmix' field", 1, obj.max_tmix);
        assertEquals("Wrong 'max_sptfl' field", 5, obj.max_sptfl);
        assertEquals("Wrong 'blen' field", 3600, obj.blen);
        assertEquals("Wrong 'tunerFWVersionA' field", 14, obj.tunerFWVersionA);
        assertEquals("Wrong 'tunerFWVersionB' field", 15, obj.tunerFWVersionB);
        assertEquals("Wrong 'tunerFWVersionC' field", 16, obj.tunerFWVersionC);
    }

    private void checkApplyStatus(Smcu.ApplyStatusType obj) {
        assertEquals("Wrong state", Smcu.ApplyStatusState.SXM_USTATE_APPLYING, obj.state);
        assertEquals("Wrong fail_code", Smcu.SXMError.SXM_ERR_THREAD, obj.fail_code);
        assertEquals("Wrong COPFileName", "COPFileName", obj.COPFileName);
        assertEquals("Wrong COPFileStatus", Smcu.ApplyStatusFileStatus.SXM_FILESTATE_SUCCESS, obj.COPFileStatus);
        assertEquals("Wrong COPFileComplete", 10, obj.COPFileComplete.intValue());
        assertEquals("Wrong ModFwuCopErrorCode", Smcu.ModFwuErrorCode.SXM_APPLY_PKT_ERR_DEFAULT, obj.ModFwuCopErrorCode);
        assertEquals("Wrong CAPFileName", "CAPFileName", obj.CAPFileName);
        assertEquals("Wrong CAPFileStatus", Smcu.ApplyStatusFileStatus.SXM_FILESTATE_SUCCESS, obj.CAPFileStatus);
        assertEquals("Wrong CAPFileComplete", 20, obj.CAPFileComplete.intValue());
        assertEquals("Wrong ModFwuCapErrorCode", Smcu.ModFwuErrorCode.SXM_APPLY_PKT_ERR_DEFAULT, obj.ModFwuCapErrorCode);
    }

    private void checkCapStatus(Smcu.CapStatusObject obj) {
        assertEquals("Wrong status", Smcu.CapStatus.SXM_CAPFW_INOPERABLE, obj.status);
    }
    
    private EventStream getEventStream() {
        return getEventStream(Smcu.SERVICE_NAME, Smcu.EVENTS);
    }

    public void testUploadCop0() throws DlException {
        Smcu a = getBrokenSmcu();
        assertNotNull("Null Smcu", a);

        Binary in = new Binary();
        in.setInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            a.uploadCop(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch(DlException e) {
            // expected
        }
    }

    private void uploadCopImage(Smcu a) throws DlException {
        byte[] arr = new byte[smcuSize];
        for(int i = 0; i < arr.length; i++) {
            arr[i] = (byte)i;
        }
        ByteArrayInputStream is = new ByteArrayInputStream(arr);

        Binary in = new Binary();
        in.setInputStream(is, arr.length);
        Smcu.SXMError err = a.uploadCop(in);
        assertEquals("Wrong error code", Smcu.SXMError.SXM_ERR_OK, err);
    }

    private void uploadCopBrokenImage(Smcu a) throws DlException {
        byte[] arr = new byte[smcuSize];
        for(int i = 0; i < arr.length; i++) {
            arr[i] = (byte)i;
        }
        ByteArrayInputStream is = new ByteArrayInputStream(arr);

        Binary in = new Binary();
        in.setInputStream(is, arr.length + 1);
        try {
            a.uploadCop(in);
            fail("Exception must be thrown for incorrect length");
        } catch(DlException e) {
            // expected
        }
    }

    public void testUploadCop1() throws DlException {
        Smcu a = getSmcu();
        assertNotNull("Null Smcu", a);
        uploadCopImage(a);
    }

    public void testUploadCopBroken() throws DlException {
        Smcu a = getSmcu();
        assertNotNull("Null Smcu", a);
        uploadCopBrokenImage(a);
    }

    public void testUploadCap0() throws DlException {
        Smcu a = getBrokenSmcu();
        assertNotNull("Null Smcu", a);

        Binary in = new Binary();
        in.setInputStream(new ByteArrayInputStream(new byte[0]));
        try {
            a.uploadCap(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch(DlException e) {
            // expected
        }
    }

    private void uploadCapImage(Smcu a) throws DlException {
        byte[] arr = new byte[smcuSize];
        for(int i = 0; i < arr.length; i++) {
            arr[i] = (byte)i;
        }
        ByteArrayInputStream is = new ByteArrayInputStream(arr);

        Binary in = new Binary();
        in.setInputStream(is, arr.length);
        Smcu.SXMError err = a.uploadCap(in);
        assertEquals("Wrong error code", Smcu.SXMError.SXM_ERR_OK, err);
    }

    private void uploadCapBrokenImage(Smcu a) throws DlException {
        byte[] arr = new byte[smcuSize];
        for(int i = 0; i < arr.length; i++) {
            arr[i] = (byte)i;
        }
        ByteArrayInputStream is = new ByteArrayInputStream(arr);

        Binary in = new Binary();
        in.setInputStream(is, arr.length + 1);
        try {
            a.uploadCap(in);
            fail("Exception must be thrown for incorrect length");
        } catch(DlException e) {
            // expected
        }
    }

    public void testUploadCap1() throws DlException {
        Smcu a = getSmcu();
        assertNotNull("Null Smcu", a);
        uploadCapImage(a);
    }

    public void testUploadCapBroken() throws DlException {
        Smcu a = getSmcu();
        assertNotNull("Null Smcu", a);
        uploadCapBrokenImage(a);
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
     * Tests that uploadCop() works fine with the InputStreams providing data in portions.
     */
    public void testChunkedUploadCop1() throws DlException {
        Smcu a = getSmcu();
        assertNotNull("Null Smcu", a);

        byte[] arr = new byte[smcuSize];
        for(int i = 0; i < arr.length; i++) {
            arr[i] = (byte)i;
        }
        ByteArrayInputStream is = new ByteArrayInputStream(arr);

        Binary in = new Binary();
        in.setInputStream(new TestInputStream(is), arr.length);
        Smcu.SXMError err = a.uploadCop(in);
        assertEquals("Wrong error code", Smcu.SXMError.SXM_ERR_OK, err);
    }

    /*
     * Tests that uploadCap() works fine with the InputStreams providing data in portions.
     */
    public void testChunkedUploadCap1() throws DlException {
        Smcu a = getSmcu();
        assertNotNull("Null Smcu", a);

        byte[] arr = new byte[smcuSize];
        for(int i = 0; i < arr.length; i++) {
            arr[i] = (byte)i;
        }
        ByteArrayInputStream is = new ByteArrayInputStream(arr);

        Binary in = new Binary();
        in.setInputStream(new TestInputStream(is), arr.length);
        Smcu.SXMError err = a.uploadCap(in);
        assertEquals("Wrong error code", Smcu.SXMError.SXM_ERR_OK, err);
    }

    public void testStartStandalone0() throws DlException {
        Smcu a = getBrokenSmcu();
        assertNotNull("Null Smcu", a);

        try {
            a.startStandalone();
            fail("Exception must be thrown if server can not be connected");
        } catch(DlException e) {
            // expected
        }
    }

    public void testStartStandalone1() throws DlException {
        Smcu a = getSmcu();
        assertNotNull("Null Smcu", a);
        Smcu.SXMError err = a.startStandalone();
        assertEquals("Wrong error code", Smcu.SXMError.SXM_ERR_OK, err);
    }

    public void testStopStandalone0() throws DlException {
        Smcu a = getBrokenSmcu();
        assertNotNull("Null Smcu", a);

        try {
            a.stopStandalone();
            fail("Exeption must be thrown if server can not be connected");
        } catch(DlException e) {
            // expected
        }
    }

    public void testStopStandalone1() throws DlException {
        Smcu a = getSmcu();
        assertNotNull("Null Smcu", a);
        Smcu.SXMError err = a.stopStandalone();
        assertEquals("Wrong error code", Smcu.SXMError.SXM_ERR_OK, err);
    }
    

    public void testExtractSmcuUpdateApplyStatus0() throws DlException {
        Smcu a = getBrokenSmcu();
        assertNotNull("Null Smcu", a);

        Smcu.ApplyStatusType out = new Smcu.ApplyStatusType();
        try {
            a.extractSmcuUpdateApplyStatus(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch(DlException e) {
            // expected
        }
    }

    public void testExtractSmcuUpdateApplyStatus1() throws DlException {
        Smcu a = getSmcu();
        assertNotNull("Null Smcu", a);

        Smcu.ApplyStatusType out = new Smcu.ApplyStatusType();
        Smcu.SXMError err = a.extractSmcuUpdateApplyStatus(out);
        assertEquals("Wrong error code", Smcu.SXMError.SXM_ERR_OK, err);
        checkApplyStatus(out);
    }

    public void testExtractCudsUpdateApplyStatus0() throws DlException {
        Smcu a = getBrokenSmcu();
        assertNotNull("Null Smcu", a);

        Smcu.ApplyStatusType out = new Smcu.ApplyStatusType();
        try {
            a.extractCudsUpdateApplyStatus(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch(DlException e) {
            // expected
        }
    }

    public void testExtractCudsUpdateApplyStatus1() throws DlException {
        Smcu a = getSmcu();
        assertNotNull("Null Smcu", a);

        Smcu.ApplyStatusType out = new Smcu.ApplyStatusType();
        Smcu.SXMError err = a.extractCudsUpdateApplyStatus(out);
        assertEquals("Wrong error code", Smcu.SXMError.SXM_ERR_OK, err);
        checkApplyStatus(out);
    }

    public void testExtractCapStatus0() throws DlException {
        Smcu a = getBrokenSmcu();
        assertNotNull("Null Smcu", a);

        Smcu.CapStatusObject out = new Smcu.CapStatusObject();
        try {
            a.extractCapStatus(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch(DlException e) {
            // expected
        }
    }

    public void testExtractCapStatus1() throws DlException {
        Smcu a = getSmcu();
        assertNotNull("Null Smcu", a);

        Smcu.CapStatusObject out = new Smcu.CapStatusObject();
        Smcu.SXMError err = a.extractCapStatus(out);
        assertEquals("Wrong error code", Smcu.SXMError.SXM_ERR_OK, err);
        checkCapStatus(out);
    }

    public void testExtractSmcuUpdateRadio0() throws DlException {
        Smcu a = getBrokenSmcu();
        assertNotNull("Null Smcu", a);

        Smcu.Radio out = new Smcu.Radio();
        try {
            a.extractSmcuUpdateRadio(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch(DlException e) {
            // expected
        }
    }

    public void testExtractSmcuUpdateRadio1() throws DlException {
        Smcu a = getSmcu();
        assertNotNull("Null Smcu", a);

        Smcu.Radio out = new Smcu.Radio();
        Smcu.SXMError err = a.extractSmcuUpdateRadio(out);
        assertEquals("Wrong error code", Smcu.SXMError.SXM_ERR_OK, err);
        checkRadio(out);
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             Smcu.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(Smcu.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }


    private void startUploadUpdate(Smcu a) throws DlException {
        a.stopStandalone();   // stop just in case it was started

        Smcu.SXMError err = a.startStandalone();
        assertEquals("Wrong error code", Smcu.SXMError.SXM_ERR_OK, err);

        uploadCopImage(a);
        uploadCapImage(a);

        Smcu.AudioUpdateValid out = new Smcu.AudioUpdateValid();
        err = a.updateHostApply(out);
        assertEquals("Wrong error code", Smcu.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong COPResult", Smcu.SXMError.SXM_ERR_OK, out.COPResult);
        assertEquals("Wrong CAPResult", Smcu.SXMError.SXM_ERR_NOENT, out.CAPResult);
    }

    public void testUpdateHostApply0() throws DlException {
        Smcu a = getBrokenSmcu();
        assertNotNull("Null Smcu", a);

        Smcu.AudioUpdateValid out = new Smcu.AudioUpdateValid();
        try {
            a.updateHostApply(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch(DlException e) {
            // expected
        }
    }

    public void testUpdateHostApply1() throws DlException {
        Smcu a = getSmcu();
        assertNotNull("Null Smcu", a);

        Smcu.SXMError err = a.updateHostApply(null);
        assertEquals("Wrong error code", Smcu.SXMError.SXM_ERR_PARAM, err);
        
        Smcu.AudioUpdateValid out = new Smcu.AudioUpdateValid();
        err = a.updateHostApply(out);
        assertEquals("Wrong error code", Smcu.SXMError.SXM_ERR_PIPE, err);

        startUploadUpdate(a);
    }

    /**
     * Check there is EvtSmcuHostUpdateApplyStatus event in "smcu" event stream.
     */
    public void testEvtSmcuHostUpdateApplyStatus() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        Smcu a = getSmcu();
        assertNotNull("Null Smcu", a);
        startUploadUpdate(a);

        SxmEvent e = fetchEvent(s, Smcu.EvtSmcuHostUpdateApplyStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Smcu.EvtSmcuHostUpdateApplyStatus.NAME, e.getName());
        assertTrue(e instanceof Smcu.EvtSmcuHostUpdateApplyStatus);

        Smcu.EvtSmcuHostUpdateApplyStatus event = (Smcu.EvtSmcuHostUpdateApplyStatus)e;

        checkApplyStatus(event.getData());
    }

    /**
     * Check there is EvtSmcuHostUpdateApplyDone event in "smcu" event stream.
     */
    public void testEvtSmcuHostUpdateApplyDone() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        Smcu a = getSmcu();
        assertNotNull("Null Smcu", a);
        startUploadUpdate(a);

        SxmEvent e = fetchEvent(s, Smcu.EvtSmcuHostUpdateApplyDone.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Smcu.EvtSmcuHostUpdateApplyDone.NAME, e.getName());
        assertTrue(e instanceof Smcu.EvtSmcuHostUpdateApplyDone);

        Smcu.EvtSmcuHostUpdateApplyDone event = (Smcu.EvtSmcuHostUpdateApplyDone)e;

        checkApplyStatus(event.getData());
    }

    /**
     * Check there is EvtSmcuCudsUpdateApplyStatus event in "smcu" event stream.
     */
    public void testEvtSmcuCudsUpdateApplyStatus() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        Smcu a = getSmcu();
        assertNotNull("Null Smcu", a);
        startUploadUpdate(a);

        SxmEvent e = fetchEvent(s, Smcu.EvtSmcuCudsUpdateApplyStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Smcu.EvtSmcuCudsUpdateApplyStatus.NAME, e.getName());
        assertTrue(e instanceof Smcu.EvtSmcuCudsUpdateApplyStatus);

        Smcu.EvtSmcuCudsUpdateApplyStatus event = (Smcu.EvtSmcuCudsUpdateApplyStatus)e;

        checkApplyStatus(event.getData());
    }
    
    /**
     * Check there is EvtSmcuCapStatus event in "smcu" event stream.
     */
    public void testEvtSmcuCapStatus() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        Smcu a = getSmcu();
        assertNotNull("Null Smcu", a);
        startUploadUpdate(a);

        SxmEvent e = fetchEvent(s, Smcu.EvtSmcuCapStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Smcu.EvtSmcuCapStatus.NAME, e.getName());
        assertTrue(e instanceof Smcu.EvtSmcuCapStatus);

        Smcu.EvtSmcuCapStatus event = (Smcu.EvtSmcuCapStatus)e;

        checkCapStatus(event.getData());
    }
}
