/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class IvsmRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Ivsm {
    public IvsmRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Ivsm.SXMError acknowledge(com.sxm.sxedl.Ivsm.IvsmAckParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Ivsm.SXMError.fromValue(doPost("ivsm/acknowledge", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Ivsm.SXMError currentAcknowledgmentType(com.sxm.sxedl.Ivsm.IvsmAckTypeResult output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Ivsm.SXMError.fromValue(doPost("ivsm/currentAcknowledgmentType", input, output, com.sxm.sxedl.Ivsm.IvsmAckTypeResult.class));
    }
    @Override
    public com.sxm.sxedl.Ivsm.SXMError extract(com.sxm.sxedl.Ivsm.IvsmExtractParam input, com.sxm.sxedl.Ivsm.IvsmExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Ivsm.SXMError.fromValue(doGet("ivsm/extract", input, output, com.sxm.sxedl.Ivsm.IvsmExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Ivsm.SXMError extractassignment(com.sxm.sxedl.Ivsm.IvsmAssignmentExtractResult output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Ivsm.SXMError.fromValue(doGet("ivsm/extractassignment", input, output, com.sxm.sxedl.Ivsm.IvsmAssignmentExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Ivsm.SXMError extractclip(com.sxm.sxedl.Ivsm.IvsmClipExtractParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Ivsm.SXMError.fromValue(doGet("ivsm/extractclip", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Ivsm.SXMError extractlogo(com.sxm.sxedl.Ivsm.IvsmClipExtractParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Ivsm.SXMError.fromValue(doGet("ivsm/extractlogo", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Ivsm.SXMError getDebugLevel(com.sxm.sxedl.Ivsm.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Ivsm.SXMError.fromValue(doGet("ivsm/getDebugLevel", input, output, com.sxm.sxedl.Ivsm.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.Ivsm.SXMError getintparam(com.sxm.sxedl.Ivsm.IvsmCfgIntParam input, com.sxm.sxedl.Ivsm.IvsmCfgIntParamResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Ivsm.SXMError.fromValue(doGet("ivsm/getintparam", input, output, com.sxm.sxedl.Ivsm.IvsmCfgIntParamResult.class));
    }
    @Override
    public com.sxm.sxedl.Ivsm.SXMError gettextparam(com.sxm.sxedl.Ivsm.IvsmCfgTxtParam input, com.sxm.sxedl.Ivsm.IvsmCfgTxtParamResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Ivsm.SXMError.fromValue(doGet("ivsm/gettextparam", input, output, com.sxm.sxedl.Ivsm.IvsmCfgTxtParamResult.class));
    }
    @Override
    public com.sxm.sxedl.Ivsm.SXMError remove() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Ivsm.SXMError.fromValue(doPost("ivsm/remove", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Ivsm.SXMError request(com.sxm.sxedl.Ivsm.IvsmRequestParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Ivsm.SXMError.fromValue(doPost("ivsm/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Ivsm.SXMError setDebugLevel(com.sxm.sxedl.Ivsm.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Ivsm.SXMError.fromValue(doPost("ivsm/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Ivsm.SXMError start(com.sxm.sxedl.Ivsm.IvsmStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Ivsm.SXMError.fromValue(doPost("ivsm/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Ivsm.SXMError status(com.sxm.sxedl.Ivsm.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Ivsm.SXMError.fromValue(doGet("ivsm/status", input, output, com.sxm.sxedl.Ivsm.Status.class));
    }
    @Override
    public com.sxm.sxedl.Ivsm.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Ivsm.SXMError.fromValue(doPost("ivsm/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Ivsm.SXMError version(com.sxm.sxedl.Ivsm.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Ivsm.SXMError.fromValue(doGet("ivsm/version", input, output, com.sxm.sxedl.Ivsm.Version.class));
    }
}
