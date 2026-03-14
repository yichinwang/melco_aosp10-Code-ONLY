/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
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

package com.sxm.sxedl.remote;
public class ApgTrafficRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.ApgTraffic {
    public ApgTrafficRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.ApgTraffic.SXMError extractVersion(com.sxm.sxedl.ApgTraffic.ApogeeVersion output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.ApgTraffic.SXMError.fromValue(doGet("apgtraffic/extractVersion", input, output, com.sxm.sxedl.ApgTraffic.ApogeeVersion.class));
    }
    @Override
    public com.sxm.sxedl.ApgTraffic.SXMError extractci(com.sxm.sxedl.ApgTraffic.ApgTrafficExtractParam input, com.sxm.sxedl.ApgTraffic.ApogeeCIMessageExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.ApgTraffic.SXMError.fromValue(doGet("apgtraffic/extractci", input, output, com.sxm.sxedl.ApgTraffic.ApogeeCIMessageExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.ApgTraffic.SXMError extractflow(com.sxm.sxedl.ApgTraffic.ApgTrafficExtractParam input, com.sxm.sxedl.ApgTraffic.ApogeeFlowExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.ApgTraffic.SXMError.fromValue(doGet("apgtraffic/extractflow", input, output, com.sxm.sxedl.ApgTraffic.ApogeeFlowExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.ApgTraffic.SXMError extractramp(com.sxm.sxedl.ApgTraffic.ApgTrafficExtractParam input, com.sxm.sxedl.ApgTraffic.ApogeeRampExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.ApgTraffic.SXMError.fromValue(doGet("apgtraffic/extractramp", input, output, com.sxm.sxedl.ApgTraffic.ApogeeRampExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.ApgTraffic.SXMError extractrequest(com.sxm.sxedl.ApgTraffic.ApgExtractRequestParam input, com.sxm.sxedl.ApgTraffic.ApgExtractRequestResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.ApgTraffic.SXMError.fromValue(doGet("apgtraffic/extractrequest", input, output, com.sxm.sxedl.ApgTraffic.ApgExtractRequestResult.class));
    }
    @Override
    public com.sxm.sxedl.ApgTraffic.SXMError getDebugLevel(com.sxm.sxedl.ApgTraffic.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.ApgTraffic.SXMError.fromValue(doGet("apgtraffic/getDebugLevel", input, output, com.sxm.sxedl.ApgTraffic.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.ApgTraffic.SXMError getforecast(com.sxm.sxedl.ApgTraffic.ApgGetForecastParam input, com.sxm.sxedl.ApgTraffic.ApgGetForecastResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.ApgTraffic.SXMError.fromValue(doGet("apgtraffic/getforecast", input, output, com.sxm.sxedl.ApgTraffic.ApgGetForecastResult.class));
    }
    @Override
    public com.sxm.sxedl.ApgTraffic.SXMError getpredictive(com.sxm.sxedl.ApgTraffic.ApgGetPredictiveParam input, com.sxm.sxedl.ApgTraffic.ApgGetPredictiveResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.ApgTraffic.SXMError.fromValue(doGet("apgtraffic/getpredictive", input, output, com.sxm.sxedl.ApgTraffic.ApgGetPredictiveResult.class));
    }
    @Override
    public com.sxm.sxedl.ApgTraffic.SXMError getstoredrampdata(com.sxm.sxedl.ApgTraffic.ApgTrafficExtractParam input, com.sxm.sxedl.ApgTraffic.ApogeeRampExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.ApgTraffic.SXMError.fromValue(doGet("apgtraffic/getstoredrampdata", input, output, com.sxm.sxedl.ApgTraffic.ApogeeRampExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.ApgTraffic.SXMError modify(com.sxm.sxedl.ApgTraffic.ApgTrafficRequestParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.ApgTraffic.SXMError.fromValue(doPost("apgtraffic/modify", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.ApgTraffic.SXMError remove(com.sxm.sxedl.ApgTraffic.ApgTrafficRemoveParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.ApgTraffic.SXMError.fromValue(doPost("apgtraffic/remove", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.ApgTraffic.SXMError request(com.sxm.sxedl.ApgTraffic.ApgTrafficRequestParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.ApgTraffic.SXMError.fromValue(doPost("apgtraffic/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.ApgTraffic.SXMError setDebugLevel(com.sxm.sxedl.ApgTraffic.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.ApgTraffic.SXMError.fromValue(doPost("apgtraffic/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.ApgTraffic.SXMError setfilterdebug(com.sxm.sxedl.ApgTraffic.ApogeeSetFiterDebugParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.ApgTraffic.SXMError.fromValue(doPost("apgtraffic/setfilterdebug", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.ApgTraffic.SXMError start(com.sxm.sxedl.ApgTraffic.DataServiceStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.ApgTraffic.SXMError.fromValue(doPost("apgtraffic/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.ApgTraffic.SXMError status(com.sxm.sxedl.ApgTraffic.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.ApgTraffic.SXMError.fromValue(doGet("apgtraffic/status", input, output, com.sxm.sxedl.ApgTraffic.Status.class));
    }
    @Override
    public com.sxm.sxedl.ApgTraffic.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.ApgTraffic.SXMError.fromValue(doPost("apgtraffic/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.ApgTraffic.SXMError version(com.sxm.sxedl.ApgTraffic.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.ApgTraffic.SXMError.fromValue(doGet("apgtraffic/version", input, output, com.sxm.sxedl.ApgTraffic.Version.class));
    }
}
