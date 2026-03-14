package com.siriusxm.dlapiunittests.gen7;

import com.sxm.sxedl.DlException;
import com.sxm.sxedl.Sxi;

public class SxiTest extends DlTestCase {
	
    /* Test normal sxi */
    public void testTonegen() throws DlException {
        Sxi s = getSxi();
        assertNotNull("Null Sxi", s);
        Sxi.ToneGenIn in = new Sxi.ToneGenIn();
        in.toneFreqControl = 1;
        in.alertType = Sxi.AlertType.USER_ALERT_1;
        in.leftRightEnable = Sxi.LeftRightChannels.BOTH_ENABLED;
        in.toneVolumeAdj = -3;

        Sxi.SXMError err = s.tonegen(in);
        assertEquals("Wrong error code", Sxi.SXMError.SXM_ERR_OK, err);
    }

    /* Test tonegen with broken url. DlException expected */
    public void testTonegenBroken() throws DlException {
        Sxi s = getBrokenSxi();
        assertNotNull("Null Sxi", s);

        try {
            Sxi.ToneGenIn in = new Sxi.ToneGenIn();
            in.toneFreqControl = 1;
            in.alertType = Sxi.AlertType.USER_ALERT_1;
            in.leftRightEnable = Sxi.LeftRightChannels.BOTH_ENABLED;
            in.toneVolumeAdj = -3;
            s.tonegen(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Tests that package command works fine*/
    public void testPkg() throws DlException {
        Sxi s = getSxi();
        assertNotNull("Null Sxi", s);
        Sxi.PackageOptions in = new Sxi.PackageOptions();
        //Check for valid params
        in.option = Sxi.FAOptions.FA_OPTION_SELECT;
        in.pkgIndex = 3;
        
        Sxi.SXMError err = s.pkg(in);
        assertEquals("Wrong error code", Sxi.SXMError.SXM_ERR_OK, err);
    }

 /* Tests package command with broken server*/
    public void testPkgBroken() throws DlException {
        Sxi s = getBrokenSxi();
        assertNotNull("Null Sxi", s);
        try {
            Sxi.PackageOptions in = new Sxi.PackageOptions();
            in.option = Sxi.FAOptions.FA_OPTION_SELECT;
            in.pkgIndex = 3;
            s.pkg(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Tests that extractRadio command works fine*/
    public void testExtractRadio() throws DlException {
        Sxi s = getSxi();
        assertNotNull("Null Sxi", s);
        Sxi.Radio out = new Sxi.Radio();
        Sxi.SXMError err = s.extractRadio(out);
        assertEquals("Wrong error code", Sxi.SXMError.SXM_ERR_OK, err);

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
        assertEquals(20, out.blen);
        assertEquals(17, out.max_smf);
        assertEquals(18, out.max_tmix);
        assertEquals(19, out.max_sptfl);
        assertEquals(5, out.max_twnow);
    }

 /* Tests extractRadio command with broken server*/
    public void testExtractRadioBroken() throws DlException {
        Sxi s = getBrokenSxi();
        assertNotNull("Null Sxi", s);
        try {
            Sxi.Radio out = new Sxi.Radio();
            s.extractRadio(out);
            fail("Exeption must be thrown if server can not be connected");
        } catch (DlException e) {
            // expected
        }
    }
}

