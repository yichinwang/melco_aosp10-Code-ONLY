/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class SxiRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Sxi {
    public SxiRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Sxi.SXMError extractRadio(com.sxm.sxedl.Sxi.Radio output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Sxi.SXMError.fromValue(doGet("sxi/extractRadio", input, output, com.sxm.sxedl.Sxi.Radio.class));
    }
}
