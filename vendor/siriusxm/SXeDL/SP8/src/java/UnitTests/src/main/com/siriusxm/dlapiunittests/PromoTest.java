
package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.Binary;
import com.sxm.sxedl.CObject;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;
import com.sxm.sxedl.Promo;

import java.io.IOException;


public class PromoTest extends DlTestCase {
    
    private void startPromo(Promo s) throws DlException {
        assertNotNull("Null Promo", s);
        Promo.DataServiceStartParams in = new Promo.DataServiceStartParams();
        in.dbgLvl = 1;

        Promo.SXMError err = s.start(in);
        assertEquals("Wrong error code", Promo.SXMError.SXM_ERR_OK, err);
    }

    private EventStream getEventStream() {
        return getEventStream(Promo.SERVICE_NAME, Promo.EVENTS);
    }

    /* Test startService */
    public void testStartService() throws DlException {
        Promo s = getPromo();
        assertNotNull("Null Promo", s);
        startPromo(s);
    }

    /* Test normal get version */
    public void testVersion() throws DlException {
        Promo s = getPromo();
        assertNotNull("Null Promo", s);

        Promo.Version out = new Promo.Version();

        Promo.SXMError err = s.version(out);
        assertEquals("Wrong version value", 1, out.version);
    }

    /* Test get version with broken url. DlException expected */
    public void testVersionBroken() throws DlException {
        Promo s = getBrokenPromo();
        assertNotNull("Null Promo", s);

        Promo.Version out = new Promo.Version();

        try {
            Promo.SXMError err = s.version(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get debug level */
    public void testGetDebugLevel() throws DlException {
        Promo s = getPromo();
        assertNotNull("Null Promo", s);

        Promo.DebugLevel out = new Promo.DebugLevel();

        Promo.SXMError err = s.getDebugLevel(out);
        assertEquals("Wrong error code", Promo.SXMError.SXM_ERR_OK, err);
    }

    /* Test get debug level with broken url. DlException expected */
    public void testGetDebugLevelBroken() throws DlException {
        Promo s = getBrokenPromo();
        assertNotNull("Null Promo", s);

        Promo.DebugLevel out = new Promo.DebugLevel();

        try {
            Promo.SXMError err = s.getDebugLevel(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal set debug level */
    public void testSetDebugLevel() throws DlException {
        Promo s = getPromo();
        assertNotNull("Null Promo", s);

        Promo.DebugLevel in = new Promo.DebugLevel();

        /* Test normal set debug level with valid parameters */
        in.level = 1;
        Promo.SXMError err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Promo.SXMError.SXM_ERR_OK, err);

        /* Test normal set debug level with invalid parameters */
        in.level = 0;
        err = s.setDebugLevel(in);
        assertEquals("Wrong error code", Promo.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test set debug level with broken url. DlException expected */
    public void testSetDebugLevelBroken() throws DlException {
        Promo s = getBrokenPromo();
        assertNotNull("Null Promo", s);

        Promo.DebugLevel in = new Promo.DebugLevel();

        try {
            Promo.SXMError err = s.setDebugLevel(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get status */
    public void testStatus() throws DlException {
        Promo s = getPromo();
        assertNotNull("Null Promo", s);

        Promo.Status out = new Promo.Status();

        Promo.SXMError err = s.status(out);
        assertEquals("Wrong error code", Promo.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null service", out.service);
        assertEquals("Wrong service value", 1, out.service.value());
        assertNotNull("Null substate", out.substate);
        assertEquals("Wrong substate value", 2, out.substate.value());
    }

    /* Test get status with broken url. DlException expected */
    public void testStatusBroken() throws DlException {
        Promo s = getBrokenPromo();
        assertNotNull("Null Promo", s);

        Promo.Status out = new Promo.Status();

        try {
            Promo.SXMError err = s.status(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal request */
    public void testRequest() throws DlException {
        Promo s = getPromo();
        assertNotNull("Null Promo", s);
        Promo.SXMError err = s.request();
        assertEquals("Wrong error code", Promo.SXMError.SXM_ERR_OK, err);

    }

    /* Test request with broken url. DlException expected */
    public void testRequestBroken() throws DlException {
        Promo s = getBrokenPromo();
        assertNotNull("Null Sport", s);

        try {
            Promo.SXMError err = s.request();
            fail("Missing exception");
        } catch (DlException e) {

        }

    }

    /* Test normal extractPromoImage */
    public void testExtractPromoImage() throws DlException {
        Promo s = getPromo();
        assertNotNull("Null Promo", s);

        Promo.PromoExtractParam in = new Promo.PromoExtractParam();
        Binary out = new Binary();

        //Test extract with invalid params
        in.promoKey = 1;
        Promo.SXMError err = s.extractPromoImage(in, out);
        assertEquals("Wrong error code", Promo.SXMError.SXM_ERR_PARAM, err);

        //Test extract with valid params
        in.promoKey = 5;
        err = s.extractPromoImage(in, out);
        assertEquals("Wrong error code", Promo.SXMError.SXM_ERR_OK, err);
        assertTrue("Wrong data from input stream", checkBinary(out.getInputStream(), (byte) 1));
    }

    /* Test extractPromoImage with broken url. DlException expected */
    public void testExtractPromoImageBroken() throws DlException {
        Promo s = getBrokenPromo();
        assertNotNull("Null Promo", s);

        Promo.PromoExtractParam in = new Promo.PromoExtractParam();
        Binary out = new Binary();

        try {
            in.promoKey = 5;
            Promo.SXMError err = s.extractPromoImage(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extractPromoInfo */
    public void testExtractPromoInfo() throws DlException {
        Promo s = getPromo();
        assertNotNull("Null Promo", s);

        Promo.PromoExtractParam in = new Promo.PromoExtractParam();
        Promo.PromoInfo out = new Promo.PromoInfo();

        //check  with invalid params
        in.promoKey = 1;
        Promo.SXMError err = s.extractPromoInfo(in, out);
        assertEquals("Wrong error code", Promo.SXMError.SXM_ERR_PARAM, err);

        //check with valid params
        in.promoKey = 5;
        err = s.extractPromoInfo(in, out);
        assertEquals("Wrong error code", Promo.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong promoKey field", new Integer(1), out.promoKey);
        assertNotNull("Null expires", out.expires);
        assertEquals("Wrong expires.year field", 2, out.expires.year);
        assertEquals("Wrong expires.mon field", 3, out.expires.mon);
        assertEquals("Wrong expires.day field", 4, out.expires.day);
        assertEquals("Wrong expires.hour field", 5, out.expires.hour);
        assertEquals("Wrong expires.min field", 6, out.expires.min);
        assertEquals("Wrong text1 field", "text1", out.text1);
        assertEquals("Wrong text2 field", "text2", out.text2);
        assertEquals("Wrong text3 field", "text3", out.text3);
        assertEquals("Wrong live field", new Integer(7), out.live);
        assertEquals("Wrong display field", new Integer(8), out.display);
        assertNotNull("Null start", out.start);
        assertEquals("Wrong start.year field", 9, out.start.year);
        assertEquals("Wrong start.mon field", 10, out.start.mon);
        assertEquals("Wrong start.day field", 11, out.start.day);
        assertEquals("Wrong start.hour field", 12, out.start.hour);
        assertEquals("Wrong start.min field", 13, out.start.min);
        assertEquals("Wrong code field", Promo.Code.SXM_PROMO_CODE_EVENT, out.code);
        assertEquals("Wrong promoCode field", new Integer(14), out.promoCode);
        assertEquals("Wrong wsid field", new Integer(15), out.wsid);
        assertEquals("Wrong ipref field", new Integer(16), out.ipref);
        assertEquals("Wrong eventId field", new Integer(17), out.eventID);
        assertEquals("Wrong aodref field", new Integer(18), out.aodRef);
        assertEquals("Wrong imagesize field", new Integer(19), out.imageSize);
    }

    /* Test extractPromoInfo with broken url. DlException expected */
    public void testExtractPromoInfoBroken() throws DlException {
        Promo s = getBrokenPromo();
        assertNotNull("Null Promo", s);

        Promo.PromoExtractParam in = new Promo.PromoExtractParam();
        Promo.PromoInfo out = new Promo.PromoInfo();

        try {
            in.promoKey = 5;
            Promo.SXMError err = s.extractPromoInfo(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             Promo.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(Promo.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    /* Check there is EvtDsPromoStatus event in "promo" event stream. */
    public void testEvtDsPromoStatus0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        Promo srv = getPromo();
        assertNotNull("Null Promo", srv);
        
        Promo.DataServiceStartParams in = new Promo.DataServiceStartParams();
        srv.start(in);
        
        SxmEvent e = fetchEvent(s, Promo.EvtDsPromoStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Promo.EvtDsPromoStatus.NAME, e.getName());
        assertTrue(e instanceof Promo.EvtDsPromoStatus);

        Promo.EvtDsPromoStatus event = (Promo.EvtDsPromoStatus)e;

        assertEquals(1, event.getData().type.intValue());
        assertEquals(2, event.getData().param.intValue());
    }

    /* Check there is EvtDsPromoData event in "promo" event stream. */
    public void testEvtDsPromoData0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        Promo srv = getPromo();
        assertNotNull("Null Promo", srv);
        
        Promo.DataServiceStartParams in = new Promo.DataServiceStartParams();
        srv.start(in);
        
        SxmEvent e = fetchEvent(s, Promo.EvtDsPromoData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Promo.EvtDsPromoData.NAME, e.getName());
        assertTrue(e instanceof Promo.EvtDsPromoData);

        Promo.EvtDsPromoData event = (Promo.EvtDsPromoData)e;

        assertEquals(555, event.getData().promoKey.intValue());
    }
}
