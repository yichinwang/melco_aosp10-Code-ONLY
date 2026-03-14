package com.siriusxm.dlapiunittests.gen7;

import com.sxm.sxedl.Audio;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class IgsTest extends DlTestCase {

    private void checkIgsImage(Audio.IgsImage img) {
        assertEquals("Wrong igs image class", img.imageClass, Audio.IgsImageClass.SXM_IMAGE_CATEGORY);
        assertEquals("wrong id", img.id.intValue(), 1);

        final Audio.IgsImageId imgid = img.imageID;
        assertEquals("wrong reference id", imgid.ref_id, 1);
        assertEquals("wrong sequence number", imgid.seq_num.intValue(), 2);
        assertEquals("wrong revision number", imgid.rev_num.intValue(), 3);
        assertEquals("wrong sxmClass", imgid.sxmClass, Audio.IgsImageClass.SXM_IMAGE_CHANNEL);
        assertEquals("wrong image type", imgid.type, Audio.ImageType.SXM_IGS_SECONDARY);
        
        final Audio.Image limg = img.img;
        assertEquals("Wrong igs image format", limg.format, Audio.ImageFormat.SXM_IMAGE_JPEG);
        assertEquals("wrong igs image size", limg.size.intValue(), 10);
        
        final Audio.ImageDesc limgdescr = limg.desc;
        assertEquals("wrong igs image type", limgdescr.type, "type");
        assertEquals("wrong igs image module", limgdescr.module, "module");
        assertEquals("wrong igs image file", limgdescr.file, "file.file");
    }
    
    private EventStream getEventStream() {
        return getEventStream(Audio.SERVICE_NAME, Audio.EVENTS);
    }

    public void testStatus0() throws DlException {
        Audio s = getAudio();
        assertNotNull("Null Audio", s);

        Audio.Status out = new Audio.Status();

        Audio.SXMError err = s.igsStatus(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals(Audio.ServiceStatus.SXM_SERVICE_OK, out.service);
        assertEquals(Audio.ServiceSubStatus.SXM_SUBS_FULL, out.substate);
    }

    /**
     * Check there is SxmAudioIgs event in "audio" event stream.
     */
    public void testIgsEvent0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioIgs.NAME, 2 * 1000);
        s.close();

        assertNotNull(e);
        assertEquals(Audio.EvtAudioIgs.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioIgs);

        Audio.EvtAudioIgs event  = (Audio.EvtAudioIgs)e;

        assertEquals(2, event.getData().type.intValue());
        assertEquals(1, event.getData().param.intValue());
    }

    /**
     * Check there is SxmAudioIgsRequest event in "audio" event stream.
     */
    public void testIgsRequestEvent0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        SxmEvent e = fetchEvent(s, Audio.EvtAudioIgsRequest.NAME, 2 * 1000);
        s.close();

        assertNotNull(e);
        assertEquals(Audio.EvtAudioIgsRequest.NAME, e.getName());
        assertTrue(e instanceof Audio.EvtAudioIgsRequest);

        Audio.EvtAudioIgsRequest event  = (Audio.EvtAudioIgsRequest)e;

        assertEquals(1, event.getData().id);
        assertEquals(Audio.IgsImageClass.SXM_IMAGE_CHANNEL, event.getData().sxmClass);
        assertEquals(Audio.ImageType.SXM_IGS_SECONDARY, event.getData().type);
    }

    /**
     * Tests igsGetGraphic
     */
    public void testIgsGetGraphic() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.IgsIn in = new Audio.IgsIn();
        Audio.IgsImage out = new Audio.IgsImage();

        //Check for invalid imageClass
        in.imageClass = Audio.IgsImageClass.SXM_IMAGE_CATEGORY;
        in.imageType = Audio.ImageType.SXM_IGS_SECONDARY;
        in.id = 7;

        Audio.SXMError err = a.igsGetGraphic(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for invalid imageType
        in.imageClass = Audio.IgsImageClass.SXM_IMAGE_CHANNEL;
        in.imageType = Audio.ImageType.SXM_IGS_BACKGROUND;
        in.id = 7;

        err = a.igsGetGraphic(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for invalid id
        in.imageClass = Audio.IgsImageClass.SXM_IMAGE_CHANNEL;
        in.imageType = Audio.ImageType.SXM_IGS_SECONDARY;
        in.id = 0;

        err = a.igsGetGraphic(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //Check for valid params
        in.imageClass = Audio.IgsImageClass.SXM_IMAGE_CHANNEL;
        in.imageType = Audio.ImageType.SXM_IGS_SECONDARY;
        in.id = 7;

        err = a.igsGetGraphic(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);

        checkIgsImage(out);
    }


    /**
     * Tests broken igsGetGraphic
     */
    public void testIgsGetGraphicBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.IgsIn in = new Audio.IgsIn();
            Audio.IgsImage out = new Audio.IgsImage();

            a.igsGetGraphic(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }
    
    /**
     * Tests broken IgsGetGraphicByRef
     */
    public void testIgsGetGraphicByRefBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.IgsImageId in = new Audio.IgsImageId();
            Audio.IgsImage out = new Audio.IgsImage();

            a.igsGetGraphicByRef(in, out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }
    
    
    /**
     * Tests IgsGetGraphicByRef
     */
    public void testIgsGetGraphicByRef() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.IgsImageId in = new Audio.IgsImageId();
        Audio.IgsImage out = new Audio.IgsImage();

        final int invalid_value = 9999;
        //Check for invalid ref_id
        in.ref_id       = invalid_value;
        in.seq_num      = 2;
        in.rev_num      = 3;
        in.sxmClass = Audio.IgsImageClass.SXM_IMAGE_CHANNEL;
        in.type = Audio.ImageType.SXM_IGS_SECONDARY;

        Audio.SXMError err = a.igsGetGraphicByRef(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check invalid seq_num
        in.ref_id       = 1;
        in.seq_num      = invalid_value;
        in.rev_num      = 3;
        in.sxmClass = Audio.IgsImageClass.SXM_IMAGE_CHANNEL;
        in.type = Audio.ImageType.SXM_IGS_SECONDARY;
        
        err = a.igsGetGraphicByRef(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check invalid rev_num
        in.ref_id       = 1;
        in.seq_num      = 2;
        in.rev_num      = invalid_value;
        in.sxmClass = Audio.IgsImageClass.SXM_IMAGE_CHANNEL;
        in.type = Audio.ImageType.SXM_IGS_SECONDARY;
        
        err = a.igsGetGraphicByRef(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check invalid image_spec
        in.ref_id       = 1;
        in.seq_num      = 2;
        in.rev_num      = 3;
        in.sxmClass = Audio.IgsImageClass.SXM_IMAGE_CATEGORY;
        in.type = Audio.ImageType.SXM_IGS_PRIMARY;
        
        err = a.igsGetGraphicByRef(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_PARAM, err);

        //check valid data
        in.ref_id       = 1;
        in.seq_num      = 2;
        in.rev_num      = 3;
        in.sxmClass = Audio.IgsImageClass.SXM_IMAGE_CHANNEL;
        in.type = Audio.ImageType.SXM_IGS_SECONDARY;
        
        err = a.igsGetGraphicByRef(in, out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
       
        checkIgsImage(out);
    }

    /**
     * Tests igsVersion
     */
    public void testIgsVersion() throws DlException {
        Audio a = getAudio();
        assertNotNull("Null Audio", a);

        Audio.DataBaseVersion out = new Audio.DataBaseVersion();

        Audio.SXMError err = a.igsVersion(out);
        assertEquals("Wrong error code", Audio.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version", 200, out.version);
    }

    /**
     * Tests broken igsVersion
     */
    public void testIgsVersionBroken() throws DlException {
        Audio a = getBrokenAudio();
        assertNotNull("Null Audio", a);
        try {
            Audio.DataBaseVersion out = new Audio.DataBaseVersion();
            a.igsVersion(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }
}