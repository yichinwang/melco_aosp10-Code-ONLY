/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class FwuRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Fwu {
    public FwuRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Fwu.SXMError progress(com.sxm.sxedl.Fwu.FwuProgress output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Fwu.SXMError.fromValue(doGet("fwu/progress", input, output, com.sxm.sxedl.Fwu.FwuProgress.class));
    }
    @Override
    public com.sxm.sxedl.Fwu.SXMError start(com.sxm.sxedl.Fwu.FwuStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Fwu.SXMError.fromValue(doPost("fwu/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Fwu.SXMError status(com.sxm.sxedl.Fwu.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Fwu.SXMError.fromValue(doGet("fwu/status", input, output, com.sxm.sxedl.Fwu.Status.class));
    }
    @Override
    public com.sxm.sxedl.Fwu.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Fwu.SXMError.fromValue(doPost("fwu/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Fwu.SXMError upload(com.sxm.sxedl.Binary input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Fwu.SXMError.fromValue(doPost("fwu/upload", input, output, com.sxm.sxedl.CObject.class));
    }
}
