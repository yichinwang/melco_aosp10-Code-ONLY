/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class WxalertsRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Wxalerts {
    public WxalertsRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Wxalerts.SXMError extract(com.sxm.sxedl.Wxalerts.WxAlertsExtractParam input, com.sxm.sxedl.Wxalerts.WxAlertsExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxalerts.SXMError.fromValue(doGet("wxalerts/extract", input, output, com.sxm.sxedl.Wxalerts.WxAlertsExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxalerts.SXMError getDebugLevel(com.sxm.sxedl.Wxalerts.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wxalerts.SXMError.fromValue(doGet("wxalerts/getDebugLevel", input, output, com.sxm.sxedl.Wxalerts.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.Wxalerts.SXMError modify(com.sxm.sxedl.Wxalerts.WxAlertsModifyParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wxalerts.SXMError.fromValue(doPost("wxalerts/modify", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wxalerts.SXMError remove() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wxalerts.SXMError.fromValue(doPost("wxalerts/remove", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wxalerts.SXMError request(com.sxm.sxedl.Wxalerts.WxAlertsRequestParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wxalerts.SXMError.fromValue(doPost("wxalerts/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wxalerts.SXMError setDebugLevel(com.sxm.sxedl.Wxalerts.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wxalerts.SXMError.fromValue(doPost("wxalerts/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wxalerts.SXMError start(com.sxm.sxedl.Wxalerts.DataServiceStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wxalerts.SXMError.fromValue(doPost("wxalerts/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wxalerts.SXMError status(com.sxm.sxedl.Wxalerts.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wxalerts.SXMError.fromValue(doGet("wxalerts/status", input, output, com.sxm.sxedl.Wxalerts.Status.class));
    }
    @Override
    public com.sxm.sxedl.Wxalerts.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wxalerts.SXMError.fromValue(doPost("wxalerts/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wxalerts.SXMError version(com.sxm.sxedl.Wxalerts.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wxalerts.SXMError.fromValue(doGet("wxalerts/version", input, output, com.sxm.sxedl.Wxalerts.Version.class));
    }
}
