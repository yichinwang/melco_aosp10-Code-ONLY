
/******************************************************************************/
/*                Copyright (c) 2016 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/
package com.sxm.sxedl.remote;
import com.sxm.sxedl.Binary;
import com.sxm.sxedl.CObject;
import com.sxm.sxedl.DlException;

public class Remote  {

    protected Executor mExecutor;

    public Remote(Executor executor) {
        mExecutor = executor;
    }

    protected <T extends CObject> int doGet(String path, Object in, T out, Class<T> o) throws DlException {
        return mExecutor.doGet(path, in, out, o);
    }

    protected <T extends CObject> int doPost(String path, Object in, T out, Class<T> o) throws DlException {
        return mExecutor.doPost(path, in, out, o);
    }

    protected <T extends Binary> int doGet(String path, Object in, Binary out, Class<T> o) throws DlException {
        return mExecutor.doGet(path, in, out, o);
    }
}
