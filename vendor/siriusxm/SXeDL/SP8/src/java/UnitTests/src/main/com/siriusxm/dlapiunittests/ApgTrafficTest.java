/******************************************************************************/
/*                Copyright (c) 2016 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/
/*
 IMPORTANGE LEGAL NOTICE: The TMC codes and tables supplied by SiriusXM
 contain licensed materials from TomTom and may be used solely in  connection 
 with SiriusXM Traffic products.
 The TMC codes and tables may not be embedded in any vehicle navigation
 system, unless such vehicle already has licensed TMC codes from TomTom or
 another licensor as part of an existing map license.

 Licensed materials from TomTom including its maps and/or TMC codes and 
 tables are used in production, testing or delivery of SiriusXM Traffic 
 products. The following copyright notices apply to such materials:

 (c) 2006-2016 TomTom.  All rights reserved.  This material is proprietary 
 and the subject of copyright protection, database right protection and 
 other intellectual property rights owned or licensed to TomTom.  
 The product includes information copied with permission from Canadian authorities, 
 including 
 (c) Canada Post Corporation and Department of Natural Resources Canada, All rights reserved.  
 The use of this material is subject to the terms of a License Agreement.  
 You will be held liable for any unauthorized copying or disclosure of this material. 
 Adapted from Statistics Canada: Boundary Files, 2011 Census; Road Network File, 2014; 
 and Census Population and Dwelling Count Highlight Tables, 2011 Census. 
 This does not constitute an endorsement by Statistics Canada of this product.
*/

package com.siriusxm.dlapiunittests;

import com.sxm.sxedl.ApgTraffic;
import com.sxm.sxedl.CObject;
import com.sxm.sxedl.DlException;
import com.sxm.sxedl.remote.Executor;
import com.sxm.sxedl.EventStream;
import com.sxm.sxedl.SxmEvent;

import java.io.IOException;

public class ApgTrafficTest extends DlTestCase {

    int[] int_valid = { 1, 1, 1 };
    int[] int_invalid = { 0, 0, 0 };
    int[] int_invalid_size = { 1 };

    private ApgTraffic.MBR getValidMbr() {
        ApgTraffic.MBR mbr = new ApgTraffic.MBR();
        mbr.ll = new ApgTraffic.Point();
        mbr.ur = new ApgTraffic.Point();
        mbr.ll.lat = 20.0;
        mbr.ll.lon = -130.0;
        mbr.ur.lat = 50.0;
        mbr.ur.lon = -60.0;
        return mbr;
    }
    
    private void startApgTraffic(ApgTraffic s) throws DlException {
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.DataServiceStartParams in = new ApgTraffic.DataServiceStartParams();
        in.dbgLvl = 1;
        ApgTraffic.SXMError err = s.start(in);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_OK, err);
    }

    private EventStream getEventStream() {
        return getEventStream(ApgTraffic.SERVICE_NAME, ApgTraffic.EVENTS);
    }

    /* Test startService */
    public void testStartService() throws DlException {
        ApgTraffic s = getApgTraffic();
        assertNotNull("Null ApgTraffic", s);
        startApgTraffic(s);
    }
    
    /* Test normal extract version */
    public void testExtractVersion() throws DlException {
        ApgTraffic s = getApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApogeeVersion out = new ApgTraffic.ApogeeVersion();

        ApgTraffic.SXMError err = s.extractVersion(out);

        assertEquals("Version method failed", ApgTraffic.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version loc value", 1, out.verLoc);
        assertEquals("Wrong version ptrn value", 2, out.verPtrn);
        assertEquals("Wrong version ramp value", 3, out.verRamp);
    }

    /* Test extract version with broken url. DlException expected */
    public void testExtractVersionBroken() throws DlException {
        ApgTraffic s = getBrokenApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApogeeVersion out = new ApgTraffic.ApogeeVersion();

        try {
            ApgTraffic.SXMError err = s.extractVersion(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get version */
    public void testVersion() throws DlException {
        ApgTraffic s = getApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.Version out = new ApgTraffic.Version();
        ApgTraffic.SXMError err = s.version(out);

        assertEquals("Version method failed", ApgTraffic.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong version value", 123, out.version);
    }

    /* Test get version with broken url. DlException expected */
    public void testVersionBroken() throws DlException {
        ApgTraffic s = getBrokenApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.Version out = new ApgTraffic.Version();
        try {
            ApgTraffic.SXMError err = s.version(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get debug level */
    public void testGetDebugLevel() throws DlException {
        ApgTraffic s = getApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.DebugLevel out = new ApgTraffic.DebugLevel();

        ApgTraffic.SXMError err = s.getDebugLevel(out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_OK, err);
    }

    /* Test get debug level with broken url. DlException expected */
    public void testGetDebugLevelBroken() throws DlException {
        ApgTraffic s = getBrokenApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.DebugLevel out = new ApgTraffic.DebugLevel();

        try {
            ApgTraffic.SXMError err = s.getDebugLevel(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal set debug level */
    public void testSetDebugLevel() throws DlException {
        ApgTraffic s = getApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.DebugLevel in = new ApgTraffic.DebugLevel();

        /* Test normal set debug level with valid parameters */
        in.level = 1;
        ApgTraffic.SXMError err = s.setDebugLevel(in);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_OK, err);

        /* Test normal set debug level with invalid parameters */
        in.level = 0;
        err = s.setDebugLevel(in);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);
    }

    /* Test set debug level with broken url. DlException expected */
    public void testSetDebugLevelBroken() throws DlException {
        ApgTraffic s = getBrokenApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.DebugLevel in = new ApgTraffic.DebugLevel();

        try {
            ApgTraffic.SXMError err = s.setDebugLevel(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal get status */
    public void testStatus() throws DlException {
        ApgTraffic s = getApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.Status out = new ApgTraffic.Status();

        ApgTraffic.SXMError err = s.status(out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_OK, err);
        assertNotNull("Null service", out.service);
        assertEquals("Wrong service value", 1, out.service.value());
        assertNotNull("Null substate", out.substate);
        assertEquals("Wrong substate value", 2, out.substate.value());
    }

    /* Test get status with broken url. DlException expected */
    public void testStatusBroken() throws DlException {
        ApgTraffic s = getBrokenApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.Status out = new ApgTraffic.Status();

        try {
            ApgTraffic.SXMError err = s.status(out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal request */
    public void testRequest() throws DlException {
        int[] types_valid = { 1, 1, 1 };
        int[] types_invalid = { 0, 0, 0 };
        int[] types_invalid_size = { 1 };

        ApgTraffic s = getApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApgTrafficRequestParam in = new ApgTraffic.ApgTrafficRequestParam();

        // Check for null mbr and null location
        in.mbr = null;
        in.types = null;
        in.name = null;
        ApgTraffic.SXMError err = s.request(in);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for inavlid mbr
        in.mbr = getValidMbr();
        in.mbr.ll.lon = 0;
        in.types = types_valid;
        in.name = "name";
        err = s.request(in);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid name
        in.mbr = getValidMbr();
        in.types = types_valid;
        in.name = "invalid";
        err = s.request(in);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid types
        in.mbr = getValidMbr();
        in.name = "name";
        in.types = types_invalid;
        err = s.request(in);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for types invalid size
        in.mbr = getValidMbr();
        in.name = "name";
        in.types = types_invalid_size;
        err = s.request(in);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for valid params
        in.mbr = getValidMbr();
        in.name = "name";
        in.types = types_valid;
        err = s.request(in);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_OK, err);
    }

    /* Test request with broken url. DlException expected */
    public void testRequestBroken() throws DlException {
        int[] types_valid = { 1, 1, 1 };
        ApgTraffic s = getBrokenApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApgTrafficRequestParam in = new ApgTraffic.ApgTrafficRequestParam();
        in.mbr = getValidMbr();
        in.name = "name";
        in.types = types_valid;

        try {
            ApgTraffic.SXMError err = s.request(in);
            fail("Missing exception");
        } catch (DlException e) {

        }

    }

    /* Test normal modify */
    public void testModify() throws DlException {
        int[] types_valid = { 1, 1, 1 };
        int[] types_invalid = { 0, 0, 0 };
        int[] types_invalid_size = { 1 };

        ApgTraffic s = getApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApgTrafficRequestParam in = new ApgTraffic.ApgTrafficRequestParam();

        // Check for null mbr and null location
        in.mbr = null;
        in.types = null;
        in.name = null;
        ApgTraffic.SXMError err = s.modify(in);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for inavlid mbr
        in.mbr = getValidMbr();
        in.mbr.ll.lon = 0;
        in.types = types_valid;
        in.name = "name";
        err = s.modify(in);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid name
        in.mbr = getValidMbr();
        in.types = types_valid;
        in.name = "invalid";
        err = s.modify(in);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid types
        in.mbr = getValidMbr();
        in.name = "name";
        in.types = types_invalid;
        err = s.modify(in);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for types invalid size
        in.mbr = getValidMbr();
        in.name = "name";
        in.types = types_invalid_size;
        err = s.modify(in);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for valid params
        in.mbr = getValidMbr();
        in.name = "name";
        in.types = types_valid;
        err = s.modify(in);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_OK, err);

    }

    /* Test modify with broken url. DlException expected */
    public void testModifyBroken() throws DlException {
        int[] types_valid = { 1, 1, 1 };
        ApgTraffic s = getBrokenApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApgTrafficRequestParam in = new ApgTraffic.ApgTrafficRequestParam();
        in.mbr = getValidMbr();
        in.name = "name";
        in.types = types_valid;

        try {
            ApgTraffic.SXMError err = s.modify(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal remove */
    public void testRemove() throws DlException {
        ApgTraffic s = getApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApgTrafficRemoveParam in = new ApgTraffic.ApgTrafficRemoveParam();

        // Check for null name
        in.name = null;
        ApgTraffic.SXMError err = s.remove(in);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid name
        in.name = "invalid";
        err = s.remove(in);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for valid name
        in.name = "name";
        err = s.remove(in);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_OK, err);
    }

    /* Test remove with broken url. DlException expected */
    public void testRemoveBroken() throws DlException {
        ApgTraffic s = getBrokenApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApgTrafficRemoveParam in = new ApgTraffic.ApgTrafficRemoveParam();
        in.name = "name";

        try {
            ApgTraffic.SXMError err = s.remove(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extractramp */
    public void testExtractramp() throws DlException {
        ApgTraffic s = getApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApgTrafficExtractParam in = new ApgTraffic.ApgTrafficExtractParam();
        ApgTraffic.ApogeeRampExtractResult out = new ApgTraffic.ApogeeRampExtractResult();

        // Check for null out param
        in.name = "name";
        in.type = 1;
        in.subType = 2;
        in.bsaref = int_valid;
        in.changed = true;
        ApgTraffic.SXMError err = s.extractramp(in, null);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid name
        in.name = "invalid";
        in.type = 1;
        in.subType = 2;
        in.bsaref = int_valid;
        in.changed = true;
        err = s.extractramp(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid type
        in.name = "name";
        in.type = 0;
        in.subType = 2;
        in.bsaref = int_valid;
        in.changed = true;
        err = s.extractramp(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid subType
        in.name = "name";
        in.type = 1;
        in.subType = 1;
        in.bsaref = int_valid;
        in.changed = true;
        err = s.extractramp(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid bsaref
        in.name = "name";
        in.type = 1;
        in.subType = 2;
        in.bsaref = int_invalid;
        in.changed = true;
        err = s.extractramp(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid changed
        in.name = "name";
        in.type = 1;
        in.subType = 2;
        in.bsaref = int_valid;
        in.changed = false;
        err = s.extractramp(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for valid params
        in.name = "name";
        in.type = 1;
        in.subType = 2;
        in.bsaref = int_valid;
        in.changed = true;
        err = s.extractramp(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);
        assertNotNull("NULL element in array", out.data[0]);

        ApgTraffic.ApogeeRampExtractObject obj = out.data[0];
        assertEquals("Wrong bsa", new Integer(1), obj.bsaref);
        assertNotNull("Null ramp[]", obj.ramp);
        assertEquals("Wrong array size", 1, obj.ramp.length);
        assertNotNull("NULL element in array", obj.ramp[0]);
        ApgTraffic.ApogeeRampVector rVec = obj.ramp[0];
        assertEquals("Wrong index", new Integer(1), rVec.index);

        assertNotNull("Null flow[]", rVec.flow);
        assertEquals("Wrong array size", 1, rVec.flow.length);
        assertEquals("Wrong flow item", 1, rVec.flow[0]);

        assertNotNull("Null tmc[]", rVec.tmc);
        assertEquals("Wrong array size", 1, rVec.tmc.length);
        assertEquals("Wrong tmc item", 1, rVec.tmc[0]);

        assertNotNull("Null type[]", rVec.type);
        assertEquals("Wrong array size", 1, rVec.type.length);
        assertEquals("Wrong type item", 1, rVec.type[0]);
    }

    /* Test extractramp with broken url. DlException expected */
    public void testExtractrampBroken() throws DlException {
        ApgTraffic s = getBrokenApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApgTrafficExtractParam in = new ApgTraffic.ApgTrafficExtractParam();
        ApgTraffic.ApogeeRampExtractResult out = new ApgTraffic.ApogeeRampExtractResult();
        in.name = "name";
        in.type = 1;
        in.subType = 2;
        in.bsaref = int_valid;
        in.changed = true;

        try {
            ApgTraffic.SXMError err = s.extractramp(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal getstoredrampdata */
    public void testGetstoredrampdata() throws DlException {
        ApgTraffic s = getApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApgTrafficExtractParam in = new ApgTraffic.ApgTrafficExtractParam();
        ApgTraffic.ApogeeRampExtractResult out = new ApgTraffic.ApogeeRampExtractResult();

        // Check for null out param
        in.name = "name";
        in.type = 1;
        in.subType = 2;
        in.bsaref = int_valid;
        in.changed = true;
        ApgTraffic.SXMError err = s.getstoredrampdata(in, null);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid name
        in.name = "invalid";
        in.type = 1;
        in.subType = 2;
        in.bsaref = int_valid;
        in.changed = true;
        err = s.getstoredrampdata(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid type
        in.name = "name";
        in.type = 0;
        in.subType = 2;
        in.bsaref = int_valid;
        in.changed = true;
        err = s.getstoredrampdata(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid subType
        in.name = "name";
        in.type = 1;
        in.subType = 1;
        in.bsaref = int_valid;
        in.changed = true;
        err = s.getstoredrampdata(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid bsaref
        in.name = "name";
        in.type = 1;
        in.subType = 2;
        in.bsaref = int_invalid;
        in.changed = true;
        err = s.getstoredrampdata(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid changed
        in.name = "name";
        in.type = 1;
        in.subType = 2;
        in.bsaref = int_valid;
        in.changed = false;
        err = s.getstoredrampdata(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for valid params
        in.name = "name";
        in.type = 1;
        in.subType = 2;
        in.bsaref = int_valid;
        in.changed = true;
        err = s.getstoredrampdata(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);
        assertNotNull("NULL element in array", out.data[0]);

        ApgTraffic.ApogeeRampExtractObject obj = out.data[0];
        assertEquals("Wrong bsa", new Integer(1), obj.bsaref);
        assertNotNull("Null ramp[]", obj.ramp);
        assertEquals("Wrong array size", 1, obj.ramp.length);
        assertNotNull("NULL element in array", obj.ramp[0]);
        ApgTraffic.ApogeeRampVector rVec = obj.ramp[0];
        assertEquals("Wrong index", new Integer(1), rVec.index);

        assertNotNull("Null flow[]", rVec.flow);
        assertEquals("Wrong array size", 1, rVec.flow.length);
        assertEquals("Wrong flow item", 1, rVec.flow[0]);

        assertNotNull("Null tmc[]", rVec.tmc);
        assertEquals("Wrong array size", 1, rVec.tmc.length);
        assertEquals("Wrong tmc item", 1, rVec.tmc[0]);

        assertNotNull("Null type[]", rVec.type);
        assertEquals("Wrong array size", 1, rVec.type.length);
        assertEquals("Wrong type item", 1, rVec.type[0]);
    }

    /* Test getstoredrampdata with broken url. DlException expected */
    public void testGetstoredrampdataBroken() throws DlException {
        ApgTraffic s = getBrokenApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApgTrafficExtractParam in = new ApgTraffic.ApgTrafficExtractParam();
        ApgTraffic.ApogeeRampExtractResult out = new ApgTraffic.ApogeeRampExtractResult();
        in.name = "name";
        in.type = 1;
        in.subType = 2;
        in.bsaref = int_valid;
        in.changed = true;

        try {
            ApgTraffic.SXMError err = s.getstoredrampdata(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extractflow */
    public void testExtractflow() throws DlException {
        ApgTraffic s = getApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApgTrafficExtractParam in = new ApgTraffic.ApgTrafficExtractParam();
        ApgTraffic.ApogeeFlowExtractResult out = new ApgTraffic.ApogeeFlowExtractResult();

        // Check for null params
        in.name = null;
        in.type = 1;
        in.bsaref = null;
        in.changed = null;
        ApgTraffic.SXMError err = s.extractflow(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid name
        in.name = "invalid";
        in.type = 1;
        in.bsaref = int_valid;
        in.changed = true;
        err = s.extractflow(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid type
        in.name = "name";
        in.type = 0;
        in.bsaref = int_valid;
        in.changed = true;
        err = s.extractflow(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid bsaref
        in.name = "name";
        in.type = 1;
        in.bsaref = int_invalid;
        in.changed = true;
        err = s.extractflow(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for bsaref invalid size
        in.name = "name";
        in.type = 1;
        in.bsaref = int_invalid_size;
        in.changed = true;
        err = s.extractflow(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid changed
        in.name = "name";
        in.type = 1;
        in.bsaref = int_valid;
        in.changed = false;
        err = s.extractflow(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for valid params
        in.name = "name";
        in.type = 1;
        in.bsaref = int_valid;
        in.changed = true;
        err = s.extractflow(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);
        assertNotNull("NULL element in array", out.data[0]);

        ApgTraffic.ApogeeFlowExtractObject obj = out.data[0];
        assertEquals("Wrong c1", new Integer(1), obj.c1);
        assertEquals("Wrong c2", new Integer(2), obj.c2);
        assertEquals("Wrong bsa", new Integer(3), obj.bsaref);
        assertEquals("Wrong offset", new Integer(4), obj.offset);
        assertNotNull("Null time", obj.time);
        ApgTraffic.Time t = obj.time;
        assertEquals("Wrong day", 3, t.day);
        assertEquals("Wrong hour", 4, t.hour);
        assertEquals("Wrong min", 5, t.min);
        assertEquals("Wrong mon", 2, t.mon);
        assertEquals("Wrong sec", 6, t.sec);
        assertEquals("Wrong year", 1, t.year);
        assertNotNull("Null flow[]", obj.flow);
        assertEquals("Wrong array size", 1, obj.flow.length);
        assertNotNull("NULL element in array", obj.flow[0]);
        ApgTraffic.ApogeeFlowVector fVec = obj.flow[0];
        assertEquals("Wrong lanetype", new Integer(1), fVec.lanetype);
        assertEquals("Wrong changed", new Boolean(true), fVec.changed);
        assertEquals("Wrong tmc_end", new Integer(3), fVec.tmc_end);
        assertEquals("Wrong tmc_start", new Integer(2), fVec.tmc_start);
        assertNotNull("Null negative", fVec.negative);
        assertNotNull("Null flow[]", fVec.negative.flow);
        assertEquals("Wrong array size", 1, fVec.negative.flow.length);
        assertEquals("Wrong value", 1, fVec.negative.flow[0]);
        assertNotNull("Null speed[]", fVec.negative.speed);
        assertEquals("Wrong array size", 1, fVec.negative.speed.length);
        assertEquals("Wrong value", 1, fVec.negative.speed[0]);
        assertNotNull("Null positive", fVec.positive);
        assertNotNull("Null flow[]", fVec.positive.flow);
        assertEquals("Wrong array size", 1, fVec.positive.flow.length);
        assertEquals("Wrong value", 1, fVec.positive.flow[0]);
        assertNotNull("Null speed[]", fVec.positive.speed);
        assertEquals("Wrong array size", 1, fVec.positive.speed.length);
        assertEquals("Wrong value", 1, fVec.positive.speed[0]);

    }

    /* Test extractflow with broken url. DlException expected */
    public void testExtractflowBroken() throws DlException {
        ApgTraffic s = getBrokenApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApgTrafficExtractParam in = new ApgTraffic.ApgTrafficExtractParam();
        ApgTraffic.ApogeeFlowExtractResult out = new ApgTraffic.ApogeeFlowExtractResult();
        in.name = "name";
        in.type = 1;
        in.bsaref = int_valid;
        in.changed = true;

        try {
            ApgTraffic.SXMError err = s.extractflow(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extractci */
    public void testExtractci() throws DlException {
        ApgTraffic s = getApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApgTrafficExtractParam in = new ApgTraffic.ApgTrafficExtractParam();
        ApgTraffic.ApogeeCIMessageExtractResult out = new ApgTraffic.ApogeeCIMessageExtractResult();

        // Check for null params
        in.name = null;
        in.type = 1;
        in.bsaref = null;
        in.changed = null;
        ApgTraffic.SXMError err = s.extractci(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid name
        in.name = "invalid";
        in.type = 1;
        in.bsaref = int_valid;
        in.changed = true;
        err = s.extractci(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid type
        in.name = "name";
        in.type = 0;
        in.bsaref = int_valid;
        in.changed = true;
        err = s.extractci(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid bsaref
        in.name = "name";
        in.type = 1;
        in.bsaref = int_invalid;
        in.changed = true;
        err = s.extractci(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for bsaref invalid size
        in.name = "name";
        in.type = 1;
        in.bsaref = int_invalid_size;
        in.changed = true;
        err = s.extractci(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid changed
        in.name = "name";
        in.type = 1;
        in.bsaref = int_valid;
        in.changed = false;
        err = s.extractci(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for valid params
        in.name = "name";
        in.type = 1;
        in.bsaref = int_valid;
        in.changed = true;
        err = s.extractci(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_OK, err);

        assertNotNull("Null data[]", out.data);
        assertEquals("Wrong array size", 1, out.data.length);
        assertNotNull("NULL element in array", out.data[0]);

        ApgTraffic.ApogeeCIMessageExtractObject obj = out.data[0];
        assertEquals("Wrong bsaref", new Integer(1), obj.bsaref);
        assertNotNull("Null ci[]", obj.ci);
        assertEquals("Wrong array size", 1, obj.ci.length);
        assertNotNull("NULL element in array", obj.ci[0]);
        ApgTraffic.ApogeeCIMessage ci = obj.ci[0];
        assertEquals("Wrong etype", new Integer(2), ci.etype);
        assertEquals("Wrong event", new Integer(1), ci.event);
        assertEquals("Wrong severity", new Integer(3), ci.severity);
        assertEquals("Wrong text", "text", ci.text);
        assertEquals("Wrong ID", new Integer(34589), ci.id);
        assertEquals("Wrong Sequence", new Integer(123), ci.sequence);

        assertNotNull("Null ll", ci.ll);
        ApgTraffic.ApogeeCIEventGeo ll = ci.ll;
        assertEquals("Wrong desc", "desc", ll.desc);
        assertNotNull("Null geo", ll.geo);
        assertEquals("Wrong lon", new Double(2.0), ll.geo.lon);
        assertEquals("Wrong lat", new Double(1.0), ll.geo.lat);

        assertNotNull("Null tmc", ci.tmc);
        ApgTraffic.ApogeeCIEventTmc tmc = ci.tmc;
        assertEquals("Wrong direction", new Integer(3), tmc.direction);
        assertEquals("Wrong extent", new Integer(4), tmc.extent);
        assertEquals("Wrong offset", new Integer(2), tmc.offset);
        assertEquals("Wrong start_offset", new Integer(6), tmc.start_offset);
        assertEquals("Wrong start_tmc", new Integer(5), tmc.start_tmc);
        assertEquals("Wrong tmc", new Integer(1), tmc.tmc);
    }

    /* Test extractci with broken url. DlException expected */
    public void testExtractciBroken() throws DlException {
        ApgTraffic s = getBrokenApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApgTrafficExtractParam in = new ApgTraffic.ApgTrafficExtractParam();
        ApgTraffic.ApogeeCIMessageExtractResult out = new ApgTraffic.ApogeeCIMessageExtractResult();
        in.name = "name";
        in.type = 1;
        in.bsaref = int_valid;
        in.changed = true;

        try {
            ApgTraffic.SXMError err = s.extractci(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal extractrequest */
    public void testExtractRequest() throws DlException {
        ApgTraffic s = getApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApgExtractRequestParam in = new ApgTraffic.ApgExtractRequestParam();
        ApgTraffic.ApgExtractRequestResult out = new ApgTraffic.ApgExtractRequestResult();

        // Check for invalid name (null pointer)
        in.name = null;
        ApgTraffic.SXMError err = s.extractrequest(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for incorrect name
        in.name = "invalid";
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for valid data
        in.name = "name";
        err = s.extractrequest(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_OK, err);
        final int SXM_APOGEE_MAX_REQ_BSAREF_COUNT = 2;
        assertEquals(out.bsaref.length, SXM_APOGEE_MAX_REQ_BSAREF_COUNT);

        for (int i = 0; i < SXM_APOGEE_MAX_REQ_BSAREF_COUNT; i++) {
            assertEquals(out.bsaref[i], i);
        }
    }

    /* Test extractsxmrequest with broken url. DlException expected */
    public void testExtractRequestBroken() throws DlException {
        ApgTraffic s = getBrokenApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApgExtractRequestParam in = new ApgTraffic.ApgExtractRequestParam();
        ApgTraffic.ApgExtractRequestResult out = new ApgTraffic.ApgExtractRequestResult();
        in.name = "name";
        try {
            ApgTraffic.SXMError err = s.extractrequest(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal getforecast */
    public void testGetForecastRequest() throws DlException {
        ApgTraffic s = getApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApgGetForecastParam in = new ApgTraffic.ApgGetForecastParam();
        ApgTraffic.ApgGetForecastResult out = new ApgTraffic.ApgGetForecastResult();

        // Check for invalid name (null pointer)
        in.name = null;
        in.bsaref = 254;
        in.subType = 3;
        ApgTraffic.SXMError err = s.getforecast(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for incorrect name
        in.name = "invalid";
        in.bsaref = 254;
        in.subType = 3;
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for incorrect bsaref
        in.name = "name";
        in.bsaref = 7;
        in.subType = 3;
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);
        
        // Check for incorrect subType
        in.name = "name";
        in.bsaref = 254;
        in.subType = 7;
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);
        
        // Check for valid data
        in.name = "name";
        in.bsaref = 254;
        in.subType = 3;
        err = s.getforecast(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong Time -> year", 2017, out.time.year);
        assertEquals("Wrong Time -> mon", 2, out.time.mon);
        assertEquals("Wrong Time -> day", 2, out.time.day);
        assertEquals("Wrong Time -> hour", 12, out.time.hour);
        assertEquals("Wrong Time -> min", 50, out.time.min);

        assertEquals("Wrong count value", 1, out.count.intValue());
        assertEquals("Wrong delta value", 3, out.delta.intValue());
    }

    /* Test getforecast with broken url. DlException expected */
    public void testGetForecastRequestBroken() throws DlException {
        ApgTraffic s = getBrokenApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApgGetForecastParam in = new ApgTraffic.ApgGetForecastParam();
        ApgTraffic.ApgGetForecastResult out = new ApgTraffic.ApgGetForecastResult();
        in.name = "name";
        try {
            ApgTraffic.SXMError err = s.getforecast(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal getpredictive */
    public void testGetPredictiveRequest() throws DlException {
        ApgTraffic s = getApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApgGetPredictiveParam in = new ApgTraffic.ApgGetPredictiveParam();
        ApgTraffic.ApgGetPredictiveResult out = new ApgTraffic.ApgGetPredictiveResult();

        // Check for invalid name (null pointer)
        in.name = null;
        in.bsaref = 254;
        ApgTraffic.SXMError err = s.getpredictive(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for invalid bsaref
        in.name = "name";
        in.bsaref = 7;
        err = s.getpredictive(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for incorrect name
        in.name = "invalid";
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_PARAM, err);

        // Check for valid data
        in.name = "name";
        in.bsaref = 254;
        err = s.getpredictive(in, out);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_OK, err);
        assertEquals("Wrong Time -> year", 2017, out.time.year);
        assertEquals("Wrong Time -> mon", 2, out.time.mon);
        assertEquals("Wrong Time -> day", 2, out.time.day);
        assertEquals("Wrong Time -> hour", 12, out.time.hour);
        assertEquals("Wrong Time -> min", 50, out.time.min);

        final int APOGEE_IMPL_PRED_DATASET_COUNT = 4;
        for (int icount = 0; icount < APOGEE_IMPL_PRED_DATASET_COUNT; icount++) {
            assertEquals("Wrong predict offset", icount, out.offset[icount]);
        }
    }

    /* Test getpredictive with broken url. DlException expected */
    public void testGetPredictiveRequestBroken() throws DlException {
        ApgTraffic s = getBrokenApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApgGetPredictiveParam in = new ApgTraffic.ApgGetPredictiveParam();
        ApgTraffic.ApgGetPredictiveResult out = new ApgTraffic.ApgGetPredictiveResult();
        in.name = "name";
        try {
            ApgTraffic.SXMError err = s.getpredictive(in, out);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test normal setfilterdebug */
    public void testSetFilterDebugRequest() throws DlException {
        ApgTraffic s = getApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApogeeSetFiterDebugParam in = new ApgTraffic.ApogeeSetFiterDebugParam();

        // Check for valid data
        in.dsi = 1;
        in.dmi = 2;
        in.enable = true;
        ApgTraffic.SXMError err = s.setfilterdebug(in);
        assertEquals("Wrong error code", ApgTraffic.SXMError.SXM_ERR_OK, err);

    }

    /* Test setfilterdebug with broken url. DlException expected */
    public void testSetFilterDebugRequestBroken() throws DlException {
        ApgTraffic s = getBrokenApgTraffic();
        assertNotNull("Null ApgTraffic", s);

        ApgTraffic.ApogeeSetFiterDebugParam in = new ApgTraffic.ApogeeSetFiterDebugParam();
        in.dsi = 1;
        in.dmi = 2;
        in.enable = true;
        try {
            ApgTraffic.SXMError err = s.setfilterdebug(in);
            fail("Missing exception");
        } catch (DlException e) {

        }
    }

    /* Test schema */
    public void testSchema() throws DlException {
        Executor executor = getExecutor();
        CObject out = null;
        assertEquals("Wrong error code", 
             ApgTraffic.SXMError.SXM_ERR_OK.value(), 
             executor.doGet(ApgTraffic.SERVICE_NAME + "/.schema", null, out, CObject.class));
    }

    /* Check there is EvtDsApgtrafficStatus event in "apgtraffic" event stream. */
    public void testEvtDsApgtrafficStatus0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);
        
        testStartService();
        
        SxmEvent e = fetchEvent(s, ApgTraffic.EvtDsApgtrafficStatus.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(ApgTraffic.EvtDsApgtrafficStatus.NAME, e.getName());
        assertTrue(e instanceof ApgTraffic.EvtDsApgtrafficStatus);

        ApgTraffic.EvtDsApgtrafficStatus event = (ApgTraffic.EvtDsApgtrafficStatus) e;

        assertEquals(1, event.getData().type.intValue());
        assertEquals(2, event.getData().param.intValue());
    }

    /* Check there is EvtDsApgtrafficData event in "apgtraffic" event stream. */
    public void testEvtDsApgtrafficData0() throws DlException, IOException {
        EventStream s = getEventStream();
        assertNotNull("Null EventStream", s);

        testStartService();

        SxmEvent e = fetchEvent(s, ApgTraffic.EvtDsApgtrafficData.NAME, 2 * 1000);
        s.close();
        assertNotNull(e);
        assertEquals(ApgTraffic.EvtDsApgtrafficData.NAME, e.getName());
        assertTrue(e instanceof ApgTraffic.EvtDsApgtrafficData);

        ApgTraffic.EvtDsApgtrafficData event = (ApgTraffic.EvtDsApgtrafficData) e;

        assertEquals("name", event.getData().name);
        assertTrue(event.getData().types.length > 0);
        assertEquals(ApgTraffic.ApogeeDataType.SXM_APOGEE_REQ_FORECAST, event.getData().types[0]);
        assertEquals(255, event.getData().bsaref.intValue());
        assertTrue(event.getData().changed);
    }
}
