
/******************************************************************************/
/*                Copyright (c) 2016 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/
package com.sxm.sxedl.remote;
import com.sxm.sxedl.CObject;
import com.sxm.sxedl.Dl;
import com.sxm.sxedl.DlException;
public class DlRemote extends Remote implements Dl {
public DlRemote(Executor executor) {
    super(executor);
}
/** 
 * Returns SXe DL version
 */ 
@Override
public SXMError version(DlVersion output) throws DlException {
    CObject input = null;
    SXMError e =  SXMError.fromValue(doGet("dl/version", input, output, DlVersion.class));
    return e;
}

}
