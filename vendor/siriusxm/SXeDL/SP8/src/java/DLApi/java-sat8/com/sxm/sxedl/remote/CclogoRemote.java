/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class CclogoRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Cclogo {
    public CclogoRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Cclogo.SXMError extract(com.sxm.sxedl.Cclogo.CclogoExtractParam input, com.sxm.sxedl.Cclogo.CcLogoImage output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Cclogo.SXMError.fromValue(doGet("cclogo/extract", input, output, com.sxm.sxedl.Cclogo.CcLogoImage.class));
    }
    @Override
    public com.sxm.sxedl.Cclogo.SXMError extractAssignmentTable(com.sxm.sxedl.Cclogo.CcLogoAssignmentTable output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Cclogo.SXMError.fromValue(doGet("cclogo/extractAssignmentTable", input, output, com.sxm.sxedl.Cclogo.CcLogoAssignmentTable.class));
    }
    @Override
    public com.sxm.sxedl.Cclogo.SXMError extractById(com.sxm.sxedl.Cclogo.CclogoExtractByIdParam input, com.sxm.sxedl.Cclogo.CcLogoImage output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Cclogo.SXMError.fromValue(doGet("cclogo/extractById", input, output, com.sxm.sxedl.Cclogo.CcLogoImage.class));
    }
    @Override
    public com.sxm.sxedl.Cclogo.SXMError extractVersion(com.sxm.sxedl.Cclogo.CclogoVerExtractParam input, com.sxm.sxedl.Cclogo.Version output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Cclogo.SXMError.fromValue(doGet("cclogo/extractVersion", input, output, com.sxm.sxedl.Cclogo.Version.class));
    }
    @Override
    public com.sxm.sxedl.Cclogo.SXMError getDebugLevel(com.sxm.sxedl.Cclogo.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Cclogo.SXMError.fromValue(doGet("cclogo/getDebugLevel", input, output, com.sxm.sxedl.Cclogo.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.Cclogo.SXMError request() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Cclogo.SXMError.fromValue(doPost("cclogo/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Cclogo.SXMError resetVersionTable() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Cclogo.SXMError.fromValue(doPost("cclogo/resetVersionTable", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Cclogo.SXMError setDebugLevel(com.sxm.sxedl.Cclogo.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Cclogo.SXMError.fromValue(doPost("cclogo/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Cclogo.SXMError start(com.sxm.sxedl.Cclogo.DataServiceStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Cclogo.SXMError.fromValue(doPost("cclogo/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Cclogo.SXMError status(com.sxm.sxedl.Cclogo.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Cclogo.SXMError.fromValue(doGet("cclogo/status", input, output, com.sxm.sxedl.Cclogo.Status.class));
    }
    @Override
    public com.sxm.sxedl.Cclogo.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Cclogo.SXMError.fromValue(doPost("cclogo/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Cclogo.SXMError version(com.sxm.sxedl.Cclogo.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Cclogo.SXMError.fromValue(doGet("cclogo/version", input, output, com.sxm.sxedl.Cclogo.Version.class));
    }
}
