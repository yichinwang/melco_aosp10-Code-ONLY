package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.Audio;
import com.sxm.sxedl.CObject;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.Hap;
import com.sxm.sxedl.SxmEvent;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.remote.HapRemote;

import java.io.IOException;

public class HapTest extends DlTestCase {

    public Hap getHap() throws DlException {
        Hap a = new HapRemote(getExecutor());
        return a;
    }

    public Hap getBrokenHap() throws DlException {
        Hap a = new HapRemote(getBrokenExecutor());
        return a;
    }

    private EventStream getEventStream() {
        return getEventStream(Hap.SERVICE_NAME, Hap.EVENTS);
    }
    /**
     * Tests hapStartPlayback
     */
    public void testHapStartPlayback() throws DlException {
        Hap a = getHap();
        assertNotNull("Null Audio", a);

        Hap.HapPlaybackParam in = new Hap.HapPlaybackParam();
        in.type = Hap.IvsmMessageDisplayType.SXM_IVSM_DISP_TYPE_SUBS_NOTIFICATION;
        Hap.SXMError err = a.hapStartPlayback(in);
        assertEquals("Wrong error code", Hap.SXMError.SXM_ERR_PARAM, err);

        in.type = Hap.IvsmMessageDisplayType.SXM_IVSM_DISP_TYPE_ONE_TOUCH;
        err = a.hapStartPlayback(in);
        assertEquals("Wrong error code", Hap.SXMError.SXM_ERR_OK, err);
    }

    /**
     * Tests broken hapStartPlayback
     */
    public void testHapStartPlaybackBroken() throws DlException {
        Hap a = getBrokenHap();
        assertNotNull("Null Audio", a);
        try {
            Hap.HapPlaybackParam in = new Hap.HapPlaybackParam();
            in.type = Hap.IvsmMessageDisplayType.SXM_IVSM_DISP_TYPE_ONE_TOUCH;
            Hap.SXMError err = a.hapStartPlayback(in);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests hapAbortPlayback
     */
    public void testHapAbortPlayback() throws DlException {
        Hap a = getHap();
        assertNotNull("Null Audio", a);

        assertEquals("Wrong error code", Hap.SXMError.SXM_ERR_OK, a.hapAbortPlayback());
    }

    /**
     * Tests broken hapAbortPlayback
     */
    public void testHapAbortPlaybackBroken() throws DlException {
        Hap a = getBrokenHap();
        assertNotNull("Null Audio", a);
        try {
            Hap.SXMError err = a.hapAbortPlayback();
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests hapPausePlayback
     */
    public void testHapPausePlayback() throws DlException {
        Hap a = getHap();
        assertNotNull("Null Audio", a);

        assertEquals("Wrong error code", Hap.SXMError.SXM_ERR_OK, a.hapPausePlayback());
    }

    /**
     * Tests broken hapPausePlayback
     */
    public void testHapPausePlaybackBroken() throws DlException {
        Hap a = getBrokenHap();
        assertNotNull("Null Audio", a);
        try {
            Hap.SXMError err = a.hapPausePlayback();
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests hapResumePlayback
     */
    public void testHapResumePlayback() throws DlException {
        Hap a = getHap();
        assertNotNull("Null Audio", a);

        assertEquals("Wrong error code", Hap.SXMError.SXM_ERR_OK, a.hapResumePlayback());
    }

    /**
     * Tests broken hapResumePlayback
     */
    public void testHapResumePlaybackBroken() throws DlException {
        Hap a = getBrokenHap();
        assertNotNull("Null Audio", a);
        try {
            Hap.SXMError err = a.hapResumePlayback();
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests hapIsPlaybackInProgress
     */
    public void testHapIsPlaybackInProgress() throws DlException {
        Hap a = getHap();
        assertNotNull("Null Audio", a);
        Hap.HapState out = new Hap.HapState();

        Hap.SXMError err = a.hapIsPlaybackInProgress(out);
        assertEquals("Wrong error code", Hap.SXMError.SXM_ERR_OK, err);

        assertTrue("Wrong state", out.state);
    }

    /**
     * Tests broken hapIsPlaybackInProgress
     */
    public void testHapIsPlaybackInProgressBroken() throws DlException {
        Hap a = getBrokenHap();
        assertNotNull("Null Audio", a);
        Hap.HapState out = new Hap.HapState();

        try {
            Hap.SXMError err = a.hapIsPlaybackInProgress(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests hapExtractPlaybackInfo
     */
    public void testHapExtractPlaybackInfo() throws DlException {
        Hap a = getHap();
        assertNotNull("Null Audio", a);
        Hap.HapPlaybackInfo out = new Hap.HapPlaybackInfo();

        Hap.SXMError err = a.hapExtractPlaybackInfo(out);
        assertEquals("Wrong error code", Hap.SXMError.SXM_ERR_OK, err);

        assertEquals("Wrong error code", Hap.HapPlaybackStatus.HAP_PLAYBACK_PLAYING, out.playbackStatus);
        assertEquals("Wrong error code", 2, out.currentFragmentIndex);
        assertEquals("Wrong error code", 3, out.currentProgress);
        assertEquals("Wrong error code", 4, out.overallProgress);
    }

    /**
     * Tests broken hapExtractPlaybackInfo
     */
    public void testHapExtractPlaybackInfoBroken() throws DlException {
        Hap a = getBrokenHap();
        assertNotNull("Null Audio", a);
        Hap.HapPlaybackInfo out = new Hap.HapPlaybackInfo();

        try {
            Hap.SXMError err = a.hapExtractPlaybackInfo(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Check there is EvtAudioHap event in "audio" event stream.
     */
    public void testEvtAudioHap() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        s.read();
        Hap a = getHap();
        assertNotNull("Null Audio", a);

        Hap.HapPlaybackParam in = new Hap.HapPlaybackParam();
        in.type = Hap.IvsmMessageDisplayType.SXM_IVSM_DISP_TYPE_SUBS_NOTIFICATION;
        Hap.SXMError err = a.hapStartPlayback(in);

        SxmEvent e = fetchEvent(s, Hap.EvtHapData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Hap.EvtHapData.NAME, e.getName());
        assertTrue(e instanceof Hap.EvtHapData);

        Hap.EvtHapData event = (Hap.EvtHapData)e;

        assertEquals(Hap.HapOperationType.HAP_OP_PLAYBACK_ABORT, event.getData().type);
        assertEquals(Hap.HapOperationResult.HAP_RESULT_FAIL_SXI_TIMEOUT, event.getData().result);
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             Hap.SXMError.SXM_ERR_OK.value(),
             executor.doGet(Hap.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }
}
