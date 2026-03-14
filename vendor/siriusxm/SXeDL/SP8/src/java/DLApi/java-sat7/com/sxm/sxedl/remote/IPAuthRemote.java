/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class IPAuthRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.IPAuth {
    public IPAuthRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.IPAuth.SXMError authState() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.IPAuth.SXMError.fromValue(doPost("ipauth/authState", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.IPAuth.SXMError deviceAuth(com.sxm.sxedl.IPAuth.IPDeviceAuthIn input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.IPAuth.SXMError.fromValue(doPost("ipauth/deviceAuth", input, output, com.sxm.sxedl.CObject.class));
    }
}
