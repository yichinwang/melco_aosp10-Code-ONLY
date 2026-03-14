/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class HapRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Hap {
    public HapRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Hap.SXMError hapAbortPlayback() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Hap.SXMError.fromValue(doPost("hap/hapAbortPlayback", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Hap.SXMError hapExtractPlaybackInfo(com.sxm.sxedl.Hap.HapPlaybackInfo output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Hap.SXMError.fromValue(doGet("hap/hapExtractPlaybackInfo", input, output, com.sxm.sxedl.Hap.HapPlaybackInfo.class));
    }
    @Override
    public com.sxm.sxedl.Hap.SXMError hapIsPlaybackInProgress(com.sxm.sxedl.Hap.HapState output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Hap.SXMError.fromValue(doGet("hap/hapIsPlaybackInProgress", input, output, com.sxm.sxedl.Hap.HapState.class));
    }
    @Override
    public com.sxm.sxedl.Hap.SXMError hapPausePlayback() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Hap.SXMError.fromValue(doPost("hap/hapPausePlayback", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Hap.SXMError hapResumePlayback() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Hap.SXMError.fromValue(doPost("hap/hapResumePlayback", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Hap.SXMError hapStartPlayback(com.sxm.sxedl.Hap.HapPlaybackParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Hap.SXMError.fromValue(doPost("hap/hapStartPlayback", input, output, com.sxm.sxedl.CObject.class));
    }
}
