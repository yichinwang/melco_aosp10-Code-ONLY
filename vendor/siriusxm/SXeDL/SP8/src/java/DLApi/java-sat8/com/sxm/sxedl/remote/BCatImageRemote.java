/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class BCatImageRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.BCatImage {
    public BCatImageRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.BCatImage.SXMError extract(com.sxm.sxedl.BCatImage.BCatImageExtractParam input, com.sxm.sxedl.BCatImage.BcatImage output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.BCatImage.SXMError.fromValue(doGet("bcatimage/extract", input, output, com.sxm.sxedl.BCatImage.BcatImage.class));
    }
    @Override
    public com.sxm.sxedl.BCatImage.SXMError extractAssignmentTable(com.sxm.sxedl.BCatImage.BCatImageAssignmentTable output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.BCatImage.SXMError.fromValue(doGet("bcatimage/extractAssignmentTable", input, output, com.sxm.sxedl.BCatImage.BCatImageAssignmentTable.class));
    }
    @Override
    public com.sxm.sxedl.BCatImage.SXMError extractById(com.sxm.sxedl.BCatImage.BCatImgExtractByIdParam input, com.sxm.sxedl.BCatImage.BcatImage output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.BCatImage.SXMError.fromValue(doGet("bcatimage/extractById", input, output, com.sxm.sxedl.BCatImage.BcatImage.class));
    }
    @Override
    public com.sxm.sxedl.BCatImage.SXMError extractVersion(com.sxm.sxedl.BCatImage.BCatImageVersionExtractParam input, com.sxm.sxedl.BCatImage.Version output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.BCatImage.SXMError.fromValue(doGet("bcatimage/extractVersion", input, output, com.sxm.sxedl.BCatImage.Version.class));
    }
    @Override
    public com.sxm.sxedl.BCatImage.SXMError getDebugLevel(com.sxm.sxedl.BCatImage.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.BCatImage.SXMError.fromValue(doGet("bcatimage/getDebugLevel", input, output, com.sxm.sxedl.BCatImage.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.BCatImage.SXMError request() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.BCatImage.SXMError.fromValue(doPost("bcatimage/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.BCatImage.SXMError setDebugLevel(com.sxm.sxedl.BCatImage.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.BCatImage.SXMError.fromValue(doPost("bcatimage/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.BCatImage.SXMError start(com.sxm.sxedl.BCatImage.DataServiceStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.BCatImage.SXMError.fromValue(doPost("bcatimage/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.BCatImage.SXMError status(com.sxm.sxedl.BCatImage.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.BCatImage.SXMError.fromValue(doGet("bcatimage/status", input, output, com.sxm.sxedl.BCatImage.Status.class));
    }
    @Override
    public com.sxm.sxedl.BCatImage.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.BCatImage.SXMError.fromValue(doPost("bcatimage/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.BCatImage.SXMError version(com.sxm.sxedl.BCatImage.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.BCatImage.SXMError.fromValue(doGet("bcatimage/version", input, output, com.sxm.sxedl.BCatImage.Version.class));
    }
}
