/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class SxeRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Sxe {
    public SxeRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Sxe.SXMError configure(com.sxm.sxedl.Sxe.SxeConfiguration input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Sxe.SXMError.fromValue(doPost("sxe/configure", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Sxe.SXMError getSdkConfig(com.sxm.sxedl.Sxe.SdkConfig output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Sxe.SXMError.fromValue(doGet("sxe/getSdkConfig", input, output, com.sxm.sxedl.Sxe.SdkConfig.class));
    }
    @Override
    public com.sxm.sxedl.Sxe.SXMError linkTestMode(com.sxm.sxedl.Sxe.LinkTestModeState input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Sxe.SXMError.fromValue(doPost("sxe/linkTestMode", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Sxe.SXMError sdkCfilesClean() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Sxe.SXMError.fromValue(doPost("sxe/sdkCfilesClean", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Sxe.SXMError setSdkConfig(com.sxm.sxedl.Sxe.SdkConfig input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Sxe.SXMError.fromValue(doPost("sxe/setSdkConfig", input, output, com.sxm.sxedl.CObject.class));
    }
}
