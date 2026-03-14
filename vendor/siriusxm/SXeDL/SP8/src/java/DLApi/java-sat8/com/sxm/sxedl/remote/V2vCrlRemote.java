/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class V2vCrlRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.V2vCrl {
    public V2vCrlRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.V2vCrl.SXMError extract(com.sxm.sxedl.V2vCrl.V2vCrlExtractResult output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.V2vCrl.SXMError.fromValue(doGet("v2vcrl/extract", input, output, com.sxm.sxedl.V2vCrl.V2vCrlExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.V2vCrl.SXMError extractcrl(com.sxm.sxedl.V2vCrl.V2vCrlExtractParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.V2vCrl.SXMError.fromValue(doGet("v2vcrl/extractcrl", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.V2vCrl.SXMError getDebugLevel(com.sxm.sxedl.V2vCrl.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.V2vCrl.SXMError.fromValue(doGet("v2vcrl/getDebugLevel", input, output, com.sxm.sxedl.V2vCrl.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.V2vCrl.SXMError remove() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.V2vCrl.SXMError.fromValue(doPost("v2vcrl/remove", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.V2vCrl.SXMError request(com.sxm.sxedl.V2vCrl.V2vCrlRequestParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.V2vCrl.SXMError.fromValue(doPost("v2vcrl/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.V2vCrl.SXMError setDebugLevel(com.sxm.sxedl.V2vCrl.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.V2vCrl.SXMError.fromValue(doPost("v2vcrl/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.V2vCrl.SXMError start(com.sxm.sxedl.V2vCrl.DataServiceStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.V2vCrl.SXMError.fromValue(doPost("v2vcrl/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.V2vCrl.SXMError status(com.sxm.sxedl.V2vCrl.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.V2vCrl.SXMError.fromValue(doGet("v2vcrl/status", input, output, com.sxm.sxedl.V2vCrl.Status.class));
    }
    @Override
    public com.sxm.sxedl.V2vCrl.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.V2vCrl.SXMError.fromValue(doPost("v2vcrl/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.V2vCrl.SXMError version(com.sxm.sxedl.V2vCrl.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.V2vCrl.SXMError.fromValue(doGet("v2vcrl/version", input, output, com.sxm.sxedl.V2vCrl.Version.class));
    }
}
