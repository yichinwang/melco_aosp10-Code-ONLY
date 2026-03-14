/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class CaRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Ca {
    public CaRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Ca.SXMError extractAuthDetailedStatus(com.sxm.sxedl.Ca.AuthDetailedStatus output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Ca.SXMError.fromValue(doGet("ca/extractAuthDetailedStatus", input, output, com.sxm.sxedl.Ca.AuthDetailedStatus.class));
    }
    @Override
    public com.sxm.sxedl.Ca.SXMError extractAuthStatus(com.sxm.sxedl.Ca.AuthStatus output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Ca.SXMError.fromValue(doGet("ca/extractAuthStatus", input, output, com.sxm.sxedl.Ca.AuthStatus.class));
    }
    @Override
    public com.sxm.sxedl.Ca.SXMError extractPackage(com.sxm.sxedl.Ca.Package output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Ca.SXMError.fromValue(doGet("ca/extractPackage", input, output, com.sxm.sxedl.Ca.Package.class));
    }
    @Override
    public com.sxm.sxedl.Ca.SXMError getAuthPellet(com.sxm.sxedl.Ca.AuthPelletExtractResult output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Ca.SXMError.fromValue(doGet("ca/getAuthPellet", input, output, com.sxm.sxedl.Ca.AuthPelletExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Ca.SXMError getIpDeviceAuth(com.sxm.sxedl.Ca.IPDeviceAuthIn input, com.sxm.sxedl.Ca.IpDeviceAuthExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Ca.SXMError.fromValue(doGet("ca/getIpDeviceAuth", input, output, com.sxm.sxedl.Ca.IpDeviceAuthExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Ca.SXMError selectPackage(com.sxm.sxedl.Ca.SelectPackageIn input, com.sxm.sxedl.Ca.CapErrorResponse output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Ca.SXMError.fromValue(doPost("ca/selectPackage", input, output, com.sxm.sxedl.Ca.CapErrorResponse.class));
    }
    @Override
    public com.sxm.sxedl.Ca.SXMError setCaContainer(com.sxm.sxedl.Binary input, com.sxm.sxedl.Ca.CapErrorResponse output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Ca.SXMError.fromValue(doPost("ca/setCaContainer", input, output, com.sxm.sxedl.Ca.CapErrorResponse.class));
    }
}
