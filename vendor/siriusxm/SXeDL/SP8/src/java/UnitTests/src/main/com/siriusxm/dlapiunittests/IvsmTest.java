package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.CObject;
import com.sxm.sxedl.Ivsm;
import com.sxm.sxedl.Ivsm.IvsmSubsType;
import com.sxm.sxedl.Binary;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class IvsmTest extends DlTestCase {
    
    private void startIvsm(Ivsm s) throws DlException {
        assertNotNull("Null Ivsm", s);
        Ivsm.IvsmStartParams in = new Ivsm.IvsmStartParams();
        in.dbgLvl = 1;
        in.subscriptionType = IvsmSubsType.SXM_IVSM_SUBS_TYPE_ALL;
        in.newStart = true;
        Ivsm.SXMError err = s.start(in);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_OK, err);
    }

    private EventStream getEventStream() {
        return getEventStream(Ivsm.SERVICE_NAME, Ivsm.EVENTS);
    }

    /* Test startService */
    public void testStartService() throws DlException {
        Ivsm s = getIvsm();
        assertNotNull("Null Ivsm", s);
        startIvsm(s);
    }

    /* Test get status */
    public void testStatus0() throws DlException {
        Ivsm s = getIvsm();
        assertNotNull("Null Ivsm", s);

        Ivsm.Status out = new Ivsm.Status();

        Ivsm.SXMError err = s.status(out);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null service", out.service);
        assertEquals("Wrong service value", 1, out.service.value());
        assertNotNull("Null substate", out.substate);
        assertEquals("Wrong substate value", 2, out.substate.value());
    }

    /* Test get status with broken url. DlException expected */
    public void testStatus1() throws DlException {
        Ivsm s = getBrokenIvsm();
        assertNotNull("Null Ivsm", s);

        Ivsm.Status out = new Ivsm.Status();

        try {
            Ivsm.SXMError err = s.status(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test get version */
    public void testVersion0() throws DlException {
        Ivsm s = getIvsm();
        assertNotNull("Null Ivsm", s);

        Ivsm.Version out = new Ivsm.Version();

        Ivsm.SXMError err = s.version(out);
        assertEquals("Wrong version value", 1, out.version);
    }

    /* Test get version with broken url. DlException expected */
    public void testVersion1() throws DlException {
        Ivsm s = getBrokenIvsm();
        assertNotNull("Null Ivsm", s);

        Ivsm.Version out = new Ivsm.Version();

        try {
            Ivsm.SXMError err = s.version(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test get debug level */
    public void testGetDebug0() throws DlException {
        Ivsm s = getIvsm();
        assertNotNull("Null Ivsm", s);

        Ivsm.DebugLevel out = new Ivsm.DebugLevel();

        Ivsm.SXMError err = s.getDebugLevel(out);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong level", out.level, 1);
    }

    /* Test get debug level with broken url. DlException expected */
    public void testGetDebug1() throws DlException {
        Ivsm s = getBrokenIvsm();
        assertNotNull("Null Ivsm", s);

        Ivsm.DebugLevel out = new Ivsm.DebugLevel();

        try {
            Ivsm.SXMError err = s.getDebugLevel(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal set debug level with valid parameters */
    public void testSetDebug0() throws DlException {
        Ivsm s = getIvsm();
        assertNotNull("Null Ivsm", s);
        Ivsm.DebugLevel db = new Ivsm.DebugLevel();
        db.level = 1;
        Ivsm.SXMError err = s.setDebugLevel(db);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_OK, err);
    }

    /* Test normal set debug level without required parameters */
    public void testSetDebug1() throws DlException {
        Ivsm s = getIvsm();
        assertNotNull("Null Ivsm", s);
        Ivsm.SXMError err = s.setDebugLevel(null);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test set debug level with broken url. DlException expected */
    public void testSetDebug2() throws DlException {
        Ivsm s = getBrokenIvsm();
        assertNotNull("Null Ivsm", s);
        try {
            Ivsm.DebugLevel db = new Ivsm.DebugLevel();
            db.level = 1;
            Ivsm.SXMError err = s.setDebugLevel(db);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }
    /* Test normal extractlogo */
    public void testExtractLogo() throws DlException {
        Ivsm s = getIvsm();
        assertNotNull("Null Ivsm", s);

        Ivsm.IvsmClipExtractParam in = new Ivsm.IvsmClipExtractParam();
        Binary out = new Binary();

        //check for invalid id
        in.id = 555;
        Ivsm.SXMError err = s.extractlogo(in, out);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_PARAM, err);

        //check for valid id
        in.id = 777;
        err = s.extractlogo(in, out);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_OK, err);


        assertTrue("Wrong data from input stream", checkBinary(out.getInputStream(), (byte) 1));
    }

    /* Test extractlogo with broken url. DlException expected */
    public void testExtractLogoBroken() throws DlException {
        Ivsm s = getBrokenIvsm();
        assertNotNull("Null Ivsm", s);
        try {
            Ivsm.IvsmClipExtractParam in = new Ivsm.IvsmClipExtractParam();
            Binary out = new Binary();
            Ivsm.SXMError err = s.extractlogo(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal extractclip */
    public void testExtractClip() throws DlException {
        Ivsm s = getIvsm();
        assertNotNull("Null Ivsm", s);

        Ivsm.IvsmClipExtractParam in = new Ivsm.IvsmClipExtractParam();
        Binary out = new Binary();

        //check for invalid id
        in.id = 555;
        Ivsm.SXMError err = s.extractclip(in, out);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_PARAM, err);

        //check for valid id
        in.id = 777;
        err = s.extractclip(in, out);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_OK, err);


        assertTrue("Wrong data from input stream", checkBinary(out.getInputStream(), (byte) 1));
    }

    /* Test extractclip with broken url. DlException expected */
    public void testExtractClipBroken() throws DlException {
        Ivsm s = getBrokenIvsm();
        assertNotNull("Null Ivsm", s);
        try {
            Ivsm.IvsmClipExtractParam in = new Ivsm.IvsmClipExtractParam();
            Binary out = new Binary();
            Ivsm.SXMError err = s.extractclip(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal extract */
    public void testExtract() throws DlException {
        Ivsm s = getIvsm();
        assertNotNull("Null Ivsm", s);

        Ivsm.IvsmExtractResult out = new Ivsm.IvsmExtractResult();
        Ivsm.IvsmExtractParam in = new Ivsm.IvsmExtractParam();

        //check for invalid type
        in.type = Ivsm.IvsmMessageDisplayType.SXM_IVSM_DISP_TYPE_SUBS_NOTIFICATION;
        Ivsm.SXMError err = s.extract(in, out);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_PARAM, err);

        //check for valid type
        in.type = Ivsm.IvsmMessageDisplayType.SXM_IVSM_DISP_TYPE_ONE_TOUCH;
        err = s.extract(in, out);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null clipurl", out.clipurl);
        assertEquals("Wrong clipurl value", "clipurl", out.clipurl);
        assertNotNull("Null logourl", out.logourl);
        assertEquals("Wrong logourl value", "logourl", out.logourl);
        assertNotNull("Null msg", out.msg);
        assertEquals("Wrong msgUid value", 777, out.msg.msgUid.intValue());
        assertEquals("Wrong recipeId value", 20, out.msg.recipeId.intValue());

        // Time
        assertEquals(1961, out.msg.endTime.year);
        assertEquals(1, out.msg.endTime.sec);
        assertEquals(7, out.msg.endTime.min);
        assertEquals(9, out.msg.endTime.hour);
        assertEquals(12, out.msg.endTime.day);
        assertEquals(4, out.msg.endTime.mon);

        assertEquals("Wrong  msgType value",Ivsm.IvsmMtype.SXM_IVSM_MTYPE_END_OF_TRIAL, out.msg.msgType);
        assertEquals("Wrong textShort value", "textShort", out.msg.textShort);
        assertEquals("Wrong textLong value", "textLong", out.msg.textLong);
        assertEquals("Wrong phone value", "123456789", out.msg.phone);
        assertEquals("Wrong tuneSid value", 2, out.msg.tuneSid.intValue());
        assertNotNull("Null clipProps", out.clipProps);
        assertEquals("Wrong status value", Ivsm.IvsmClipStatus.SXM_IVSM_CLIP_STATUS_COLLECTED, out.clipProps.status);
        assertEquals("Wrong encoderType value", 5, out.clipProps.encoderType.intValue());
        assertEquals("Wrong bitrate value", 6, out.clipProps.bitrate.intValue());
        assertEquals("Wrong numDataBytes value", 7, out.clipProps.numDataBytes.intValue());
        assertEquals("Wrong status value", Ivsm.IvsmClipStatus.SXM_IVSM_CLIP_STATUS_PENDING, out.logoProps.status);
        assertEquals("Wrong encoderType value", 2, out.logoProps.encoderType.intValue());
        assertEquals("Wrong bitrate value", 3, out.logoProps.bitrate.intValue());
        assertEquals("Wrong numDataBytes value", 4, out.logoProps.numDataBytes.intValue());
    }

    /* Test extract with broken url. DlException expected */
    public void testExtractBroken() throws DlException {
        Ivsm s = getBrokenIvsm();
        assertNotNull("Null Ivsm", s);
        try {
            Ivsm.IvsmExtractResult out = new Ivsm.IvsmExtractResult();
            Ivsm.IvsmExtractParam in = new Ivsm.IvsmExtractParam();
            Ivsm.SXMError err = s.extract(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal acknowledge */
    public void testAcknowledge() throws DlException {
        Ivsm s = getIvsm();
        assertNotNull("Null Ivsm", s);

        Ivsm.IvsmAckParam in = new Ivsm.IvsmAckParam();

        //check for invalid ackType
        in.ackType = Ivsm.IvsmAckType.SXM_IVSM_ACK_NORMAL;
        in.msgUid = 777;
        Ivsm.SXMError err = s.acknowledge(in);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_PARAM, err);

        //check for invalid id
        in.ackType = Ivsm.IvsmAckType.SXM_IVSM_ACK_HIDE;
        in.msgUid = 555;
        err = s.acknowledge(in);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_PARAM, err);

        //check for valid ackType
        in.ackType = Ivsm.IvsmAckType.SXM_IVSM_ACK_HIDE;
        in.msgUid = 777;
        err = s.acknowledge(in);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_OK, err);
    }

    /* Test acknowledge with broken url. DlException expected */
    public void testAcknowledgeBroken() throws DlException {
        Ivsm s = getBrokenIvsm();
        assertNotNull("Null Ivsm", s);
        try {
            Ivsm.IvsmAckParam in = new Ivsm.IvsmAckParam();
            Binary out = new Binary();
            Ivsm.SXMError err = s.acknowledge(in);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal currentAcknowledgementType */
    public void testCurrentAcknowledgementType() throws DlException {
        Ivsm s = getIvsm();
        assertNotNull("Null Ivsm", s);
        Ivsm.IvsmAckTypeResult out = new Ivsm.IvsmAckTypeResult();
        Ivsm.SXMError err = s.currentAcknowledgmentType(out);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong acknowledgement type", Ivsm.IvsmAckType.SXM_IVSM_ACK_HIDE, out.ackType);
 
    }

    /* Test currentAcknowledgementType with broken url. DlException expected */
    public void testCurrentAcknowledgementTypeBroken() throws DlException {
        Ivsm s = getBrokenIvsm();
        assertNotNull("Null Ivsm", s);
        try {
            Ivsm.IvsmAckTypeResult out = new Ivsm.IvsmAckTypeResult();
            Ivsm.SXMError err = s.currentAcknowledgmentType(out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }
    
    
    /* Test normal getintparam */
    public void testGetIntparam() throws DlException {
        Ivsm s = getIvsm();
        assertNotNull("Null Ivsm", s);

        Ivsm.IvsmCfgIntParam in = new Ivsm.IvsmCfgIntParam();
        Ivsm.IvsmCfgIntParamResult out = new Ivsm.IvsmCfgIntParamResult();

        //check for invalid tag
        in.tag = Ivsm.IvsmIntParamTag.SXM_IVSM_CFG_PARAM_REMIND_ME_LATER_DELAY;
        Ivsm.SXMError err = s.getintparam(in, out);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_PARAM, err);

        //check for valid tag
        in.tag = Ivsm.IvsmIntParamTag.SXM_IVSM_CFG_PARAM_DEFAULT_TUNE_SID;
        err = s.getintparam(in, out);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null ret", out.ret);
        assertEquals("Wrong ret value", 100, out.ret.intValue());
    }

    /* Test getintparam with broken url. DlException expected */
    public void testGetIntparamBroken() throws DlException {
        Ivsm s = getBrokenIvsm();
        assertNotNull("Null Ivsm", s);
        try {
            Ivsm.IvsmCfgIntParam in = new Ivsm.IvsmCfgIntParam();
            Ivsm.IvsmCfgIntParamResult out = new Ivsm.IvsmCfgIntParamResult();
            Ivsm.SXMError err = s.getintparam(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal gettxtparam */
    public void testGetTxtparam() throws DlException {
        Ivsm s = getIvsm();
        assertNotNull("Null Ivsm", s);

        Ivsm.IvsmCfgTxtParam in = new Ivsm.IvsmCfgTxtParam();
        Ivsm.IvsmCfgTxtParamResult out = new Ivsm.IvsmCfgTxtParamResult();

        //check for valid tag
        in.tag = Ivsm.IvsmTxtParamTag.SXM_IVSM_CFG_PARAM_IP_URL;
        Ivsm.SXMError err = s.gettextparam(in, out);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null ret", out.ret);
        assertEquals("Wrong ret value", "txtparam", out.ret);
    }

    /* Test gettxtparam with broken url. DlException expected */
    public void testGetTxtparamBroken() throws DlException {
        Ivsm s = getBrokenIvsm();
        assertNotNull("Null Ivsm", s);
        try {
            Ivsm.IvsmCfgTxtParam in = new Ivsm.IvsmCfgTxtParam();
            Ivsm.IvsmCfgTxtParamResult out = new Ivsm.IvsmCfgTxtParamResult();
            Ivsm.SXMError err = s.gettextparam(in, out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal remove */
    public void testRemove() throws DlException {
        Ivsm s = getIvsm();
        assertNotNull("Null Ivsm", s);
        Ivsm.SXMError err = s.remove();
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_OK, err);
    }

    /* Test remove with broken url. DlException expected */
    public void testRemoveBroken() throws DlException {
        Ivsm s = getBrokenIvsm();
        assertNotNull("Null Ivsm", s);
        try {
            Ivsm.SXMError err = s.remove();
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test normal request */
    public void testRequest() throws DlException {
        Ivsm s = getIvsm();
        assertNotNull("Null Ivsm", s);

        Ivsm.IvsmRequestParam in = new Ivsm.IvsmRequestParam();

        // Check for empty param
        Ivsm.SXMError err = s.request(in);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_PARAM, err);

        // Check for valid param
        in.isAssignment = true;
        in.isAudioClip = true;
        in.isMainRecipe = true;
        in.isFtaRecipe = true;
        in.isMessage = true;
        in.isConfig = true;
        in.isHideFlags = true;
        
        err = s.request(in);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_OK, err);
    }


    /* Test request with broken url. DlException expected */
    public void testRequestBroken() throws DlException {
        Ivsm s = getBrokenIvsm();
        assertNotNull("Null Ivsm", s);

        Ivsm.IvsmRequestParam in = new Ivsm.IvsmRequestParam();
        in.isAssignment = true;
        in.isAudioClip = true;
        in.isMainRecipe = true;
        in.isFtaRecipe = true;
        in.isMessage = true;
        in.isConfig = true;
        in.isHideFlags = true;

        try {
            Ivsm.SXMError err = s.request(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extractassignment */
    public void testExtractAssignment() throws DlException {
        Ivsm s = getIvsm();
        assertNotNull("Null Ivsm", s);

        Ivsm.IvsmAssignmentExtractResult out = new Ivsm.IvsmAssignmentExtractResult();

        Ivsm.SXMError err = s.extractassignment(out);
        assertEquals("Wrong error code", Ivsm.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null ret", out.ret);
        assertEquals("Wrong mainRecipeId value", 77, out.ret.mainRecipeId.intValue());
        assertEquals("Wrong mainRecipeSignature value", 66, out.ret.mainRecipeSignature.intValue());
        assertEquals("Wrong ftaRecipeId value", 55, out.ret.ftaRecipeId.intValue());
        assertEquals("Wrong ftaRecipeSignature value", 56, out.ret.ftaRecipeSignature.intValue());

        assertNotNull("Null receiptTime", out.ret.assignmentReceiptTime);
        assertEquals("Wrong sec value", 1, out.ret.assignmentReceiptTime.sec);
        assertEquals("Wrong min value", 2, out.ret.assignmentReceiptTime.min);
        assertEquals("Wrong hour value", 3, out.ret.assignmentReceiptTime.hour);
        assertEquals("Wrong day value", 4, out.ret.assignmentReceiptTime.day);
        assertEquals("Wrong mon value", 5, out.ret.assignmentReceiptTime.mon);
        assertEquals("Wrong year value", 2016, out.ret.assignmentReceiptTime.year);

        assertNotNull("Null audioRefDate", out.ret.audioRefDate);
        assertEquals("Wrong sec value", 6, out.ret.audioRefDate.sec);
        assertEquals("Wrong min value", 7, out.ret.audioRefDate.min);
        assertEquals("Wrong hour value", 8, out.ret.audioRefDate.hour);
        assertEquals("Wrong day value", 9, out.ret.audioRefDate.day);
        assertEquals("Wrong mon value", 10, out.ret.audioRefDate.mon);
        assertEquals("Wrong year value", 2017, out.ret.audioRefDate.year);

        assertNotNull("Null dataRefDate", out.ret.dataRefDate);
        assertEquals("Wrong sec value", 11, out.ret.dataRefDate.sec);
        assertEquals("Wrong min value", 12, out.ret.dataRefDate.min);
        assertEquals("Wrong hour value", 13, out.ret.dataRefDate.hour);
        assertEquals("Wrong day value", 14, out.ret.dataRefDate.day);
        assertEquals("Wrong mon value", 7, out.ret.dataRefDate.mon);
        assertEquals("Wrong year value", 2018, out.ret.dataRefDate.year);

        assertTrue(out.ret.savedHideFlags.isTrialWelcome);
        assertTrue(out.ret.savedHideFlags.isWinbackGawb);
        assertTrue(out.ret.savedHideFlags.isSelfActivateTrial);
        assertTrue(out.ret.savedHideFlags.isSelfPayEngagement);
        assertTrue(out.ret.savedHideFlags.isSpecialOffer);

        assertFalse(out.ret.savedHideFlags.isEndOfTrial);
        assertFalse(out.ret.savedHideFlags.isFta);
        assertFalse(out.ret.savedHideFlags.isSelfPayOnboarding);
        assertFalse(out.ret.savedHideFlags.isSelfPayNonPay);
        assertFalse(out.ret.savedHideFlags.isSelfPay);

        assertNotNull("Null ftaAssignmentSignature", out.ret.ftaAssignmentSignature);
        assertEquals("Wrong ftaAssignmentSignature value",168, out.ret.ftaAssignmentSignature.intValue());
        assertEquals("Wrong hideFlagsReceiptTime.sec value", out.ret.hideFlagsReceiptTime.sec, 12);
        assertEquals("Wrong hideFlagsReceiptTime.min value", out.ret.hideFlagsReceiptTime.min, 8);
        assertEquals("Wrong hideFlagsReceiptTime.hour value", out.ret.hideFlagsReceiptTime.hour, 14);
        assertEquals("Wrong hideFlagsReceiptTime.day value", out.ret.hideFlagsReceiptTime.day, 15);
        assertEquals("Wrong hideFlagsReceiptTime.mon value", out.ret.hideFlagsReceiptTime.mon, 8);
        assertEquals("Wrong hideFlagsReceiptTime.year value", out.ret.hideFlagsReceiptTime.year, 2019);
        assertEquals("Wrong hideFlagsSignature value", out.ret.hideFlagsSignature.intValue(), 108);

        assertTrue(out.ret.receivedHideFlags.isTrialWelcome);
        assertTrue(out.ret.receivedHideFlags.isWinbackGawb);
        assertTrue(out.ret.receivedHideFlags.isSelfActivateTrial);
        assertTrue(out.ret.receivedHideFlags.isSelfPayEngagement);
        assertTrue(out.ret.receivedHideFlags.isSpecialOffer);

        assertFalse(out.ret.receivedHideFlags.isEndOfTrial);
        assertFalse(out.ret.receivedHideFlags.isFta);
        assertFalse(out.ret.receivedHideFlags.isSelfPayOnboarding);
        assertFalse(out.ret.receivedHideFlags.isSelfPayNonPay);
        assertFalse(out.ret.receivedHideFlags.isSelfPay);
    }

    /* Test extractassignment with broken url. DlException expected */
    public void testExtractAssignmentBroken() throws DlException {
        Ivsm s = getBrokenIvsm();
        assertNotNull("Null Ivsm", s);
        try {
            Ivsm.IvsmAssignmentExtractResult out = new Ivsm.IvsmAssignmentExtractResult();
            Ivsm.SXMError err = s.extractassignment(out);
            fail("Missing exception");
        } catch (DlException e) {
            //expected
        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             Ivsm.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(Ivsm.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    /* Check there is EvtDsIvsmStatus event in "ivsm" event stream. */
    public void testEvtDsIvsmStatus0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, Ivsm.EvtDsIvsmStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Ivsm.EvtDsIvsmStatus.NAME, e.getName());
        assertTrue(e instanceof Ivsm.EvtDsIvsmStatus);

        Ivsm.EvtDsIvsmStatus event = (Ivsm.EvtDsIvsmStatus)e;

        assertEquals(1, event.getData().type.intValue());
        assertEquals(2, event.getData().param.intValue());
    }

    /* Check there is EvtDsIvsmData event in "ivsm" event stream. */
    public void testEvtDsIvsmData0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, Ivsm.EvtDsIvsmData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(Ivsm.EvtDsIvsmData.NAME, e.getName());
        assertTrue(e instanceof Ivsm.EvtDsIvsmData);

        Ivsm.EvtDsIvsmData event = (Ivsm.EvtDsIvsmData)e;

        assertTrue(event.getData().isAssignment);
        assertTrue(event.getData().isMainRecipe);
        assertTrue(event.getData().isFtaRecipe);
        assertTrue(event.getData().isAudioClip);
        assertTrue(event.getData().isMessage);
        assertTrue(event.getData().isConfig);
        assertTrue(event.getData().isHideFlags);
    }
}
