/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class V2vRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.V2v {
    public V2vRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.V2v.SXMError extract(com.sxm.sxedl.V2v.V2vExtractParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.V2v.SXMError.fromValue(doGet("v2v/extract", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.V2v.SXMError getDebugLevel(com.sxm.sxedl.V2v.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.V2v.SXMError.fromValue(doGet("v2v/getDebugLevel", input, output, com.sxm.sxedl.V2v.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.V2v.SXMError remove() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.V2v.SXMError.fromValue(doPost("v2v/remove", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.V2v.SXMError request() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.V2v.SXMError.fromValue(doPost("v2v/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.V2v.SXMError setDebugLevel(com.sxm.sxedl.V2v.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.V2v.SXMError.fromValue(doPost("v2v/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.V2v.SXMError start(com.sxm.sxedl.V2v.DataServiceStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.V2v.SXMError.fromValue(doPost("v2v/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.V2v.SXMError status(com.sxm.sxedl.V2v.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.V2v.SXMError.fromValue(doGet("v2v/status", input, output, com.sxm.sxedl.V2v.Status.class));
    }
    @Override
    public com.sxm.sxedl.V2v.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.V2v.SXMError.fromValue(doPost("v2v/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.V2v.SXMError version(com.sxm.sxedl.V2v.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.V2v.SXMError.fromValue(doGet("v2v/version", input, output, com.sxm.sxedl.V2v.Version.class));
    }
}
