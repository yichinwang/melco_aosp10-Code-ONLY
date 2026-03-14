/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class SmcuRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Smcu {
    public SmcuRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Smcu.SXMError extractCapStatus(com.sxm.sxedl.Smcu.CapStatusObject output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Smcu.SXMError.fromValue(doGet("smcu/extractCapStatus", input, output, com.sxm.sxedl.Smcu.CapStatusObject.class));
    }
    @Override
    public com.sxm.sxedl.Smcu.SXMError extractCudsUpdateApplyStatus(com.sxm.sxedl.Smcu.ApplyStatusType output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Smcu.SXMError.fromValue(doGet("smcu/extractCudsUpdateApplyStatus", input, output, com.sxm.sxedl.Smcu.ApplyStatusType.class));
    }
    @Override
    public com.sxm.sxedl.Smcu.SXMError extractSmcuUpdateApplyStatus(com.sxm.sxedl.Smcu.ApplyStatusType output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Smcu.SXMError.fromValue(doGet("smcu/extractSmcuUpdateApplyStatus", input, output, com.sxm.sxedl.Smcu.ApplyStatusType.class));
    }
    @Override
    public com.sxm.sxedl.Smcu.SXMError extractSmcuUpdateRadio(com.sxm.sxedl.Smcu.Radio output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Smcu.SXMError.fromValue(doGet("smcu/extractSmcuUpdateRadio", input, output, com.sxm.sxedl.Smcu.Radio.class));
    }
    @Override
    public com.sxm.sxedl.Smcu.SXMError startStandalone() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Smcu.SXMError.fromValue(doPost("smcu/startStandalone", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Smcu.SXMError stopStandalone() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Smcu.SXMError.fromValue(doPost("smcu/stopStandalone", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Smcu.SXMError updateHostApply(com.sxm.sxedl.Smcu.AudioUpdateValid output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Smcu.SXMError.fromValue(doPost("smcu/updateHostApply", input, output, com.sxm.sxedl.Smcu.AudioUpdateValid.class));
    }
    @Override
    public com.sxm.sxedl.Smcu.SXMError uploadCap(com.sxm.sxedl.Binary input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Smcu.SXMError.fromValue(doPost("smcu/uploadCap", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Smcu.SXMError uploadCop(com.sxm.sxedl.Binary input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Smcu.SXMError.fromValue(doPost("smcu/uploadCop", input, output, com.sxm.sxedl.CObject.class));
    }
}
