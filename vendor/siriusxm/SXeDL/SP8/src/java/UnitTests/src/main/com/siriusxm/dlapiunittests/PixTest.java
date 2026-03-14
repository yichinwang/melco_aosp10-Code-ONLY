package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.Audio;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class PixTest extends DlTestCase {

    private static void checkPixImage(Audio.PixImage img) {
        assertEquals("Wrong pix image class", img.imageClass, Audio.PixImageClass.SXM_IMAGE_PIX_DEFAULT);
        assertEquals("wrong id", img.id, 1);
        assertEquals("wrong action", img.action, 2);
        assertEquals("wrong pid", img.pid, 3);
        assertEquals("wrong duration", img.duration, 4);
        assertEquals("wrong caption", img.caption, "caption");
        
        final Audio.Image limg = img.img;
        assertEquals("Wrong image format", limg.format, Audio.ImageFormat.SXM_IMAGE_JPEG);
        assertEquals("wrong image size", limg.size.intValue(), 10);
        
        final Audio.ImageDesc limgdescr = limg.desc;
        assertEquals("wrong image type", limgdescr.type, "type");
        assertEquals("wrong image module", limgdescr.module, "module");
        assertEquals("wrong image file", limgdescr.file, "file.file");
    }

    private EventStream getEventStream() {
        return getEventStream(Audio.SERVICE_NAME, Audio.EVENTS);
    }
    
    public void testStatus0() throws DlException {
        Audio s = getAudio();
        assertNotNull("Null Audio", s);

        Audio.Status out = new Audio.Status();

        Audio.SXMError err = s.pixStatus(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals(Audio.ServiceStatus.SXM_SERVICE_OK, out.service);
        assertEquals(Audio.ServiceSubStatus.SXM_SUBS_FULL, out.substate);
    }

    /**
     * Check there is SxmAudioPix event in "audio" event stream.
     */
    public void testPixEvent0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioPix.NAME, 2 * 1000);
        s.close();

        assertNotNull(e);
        assertEquals(Audio.EvtAudioPix.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioPix);

        Audio.EvtAudioPix event  = (Audio.EvtAudioPix)e;

        assertEquals(3, event.getData().type.intValue());
        assertEquals(2, event.getData().param.intValue());
    }

    /**
     * Check there is SxmAudioPixRequest event in "audio" event stream.
     */
    public void testPixRequestEvent0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioPixRequest.NAME, 2 * 1000);
        s.close();

        assertNotNull(e);
        assertEquals(Audio.EvtAudioPixRequest.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioPixRequest);

        Audio.EvtAudioPixRequest event  = (Audio.EvtAudioPixRequest)e;

        assertEquals(1, event.getData().sid);
        assertEquals(333, event.getData().pid);
    }

    /**
     * Tests pixStatus
     */
    public void testPixStatus() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.Status out = new Audio.Status();

        Audio.SXMError err = a.pixStatus(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        assertEquals("Wrong service", Audio.ServiceStatus.SXM_SERVICE_OK, out.service);
        assertEquals("Wrong substate", Audio.ServiceSubStatus.SXM_SUBS_FULL, out.substate);
    }

    /**
     * Tests broken pixStatus
     */
    public void testPixStatusBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.Status out = new Audio.Status();

            Audio.SXMError err = a.pixStatus(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests pixExtractImage
     */
    public void testPixExtractImage() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.PixIn in = new Audio.PixIn();
        Audio.PixImage out = new Audio.PixImage();

        //Check fo invalid sid
        in.sid = 0;
        in.pid = 4;

        Audio.SXMError err = a.pixExtractImage(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check fo invalid pid
        in.sid = 3;
        in.pid = 0;

        err = a.pixExtractImage(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check fo valid params
        in.sid = 3;
        in.pid = 4;

        err = a.pixExtractImage(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        checkPixImage(out);
    }


    /**
     * Tests broken pixExtractImage
     */
    public void testPixExtractImageBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.PixIn in = new Audio.PixIn();
            Audio.PixImage out = new Audio.PixImage();
            Audio.SXMError err = a.pixExtractImage(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

    /**
     * Tests pixVersion
     */
    public void testPixVersion() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.DataBaseVersion out = new Audio.DataBaseVersion();

        Audio.SXMError err = a.pixVersion(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version", 100, out.version);
    }

    /**
     * Tests broken pixVersion
     */
    public void testPixVersionBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.DataBaseVersion out = new Audio.DataBaseVersion();
            Audio.SXMError err = a.pixVersion(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }

}
