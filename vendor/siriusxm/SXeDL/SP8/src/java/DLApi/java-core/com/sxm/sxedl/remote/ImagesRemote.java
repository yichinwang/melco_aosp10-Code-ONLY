/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class ImagesRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Images {
    public ImagesRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Images.SXMError content(com.sxm.sxedl.Images.Image input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Images.SXMError.fromValue(doGet("images/content", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Images.SXMError path(com.sxm.sxedl.Images.Image input, com.sxm.sxedl.Images.ImagePathOut output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Images.SXMError.fromValue(doGet("images/path", input, output, com.sxm.sxedl.Images.ImagePathOut.class));
    }
}
