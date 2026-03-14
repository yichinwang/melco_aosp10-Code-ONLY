/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class IOManagerRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.IOManager {
    public IOManagerRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.IOManager.SXMError command(com.sxm.sxedl.IOManager.IOManagerCommand input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.IOManager.SXMError.fromValue(doPost("iomanager/command", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.IOManager.SXMError setDebugLevel(com.sxm.sxedl.IOManager.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.IOManager.SXMError.fromValue(doPost("iomanager/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
}
