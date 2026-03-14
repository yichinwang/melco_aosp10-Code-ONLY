/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class GdRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Gd {
    public GdRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Gd.SXMError extract(com.sxm.sxedl.Gd.GdExtractParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Gd.SXMError.fromValue(doGet("gd/extract", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Gd.SXMError getDebugLevel(com.sxm.sxedl.Gd.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Gd.SXMError.fromValue(doGet("gd/getDebugLevel", input, output, com.sxm.sxedl.Gd.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.Gd.SXMError getDmis(com.sxm.sxedl.Gd.GdGetDmisParam input, com.sxm.sxedl.Gd.GdDmis output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Gd.SXMError.fromValue(doGet("gd/getDmis", input, output, com.sxm.sxedl.Gd.GdDmis.class));
    }
    @Override
    public com.sxm.sxedl.Gd.SXMError modify(com.sxm.sxedl.Gd.GdModifyParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Gd.SXMError.fromValue(doPost("gd/modify", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Gd.SXMError remove(com.sxm.sxedl.Gd.GdRemoveParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Gd.SXMError.fromValue(doPost("gd/remove", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Gd.SXMError request(com.sxm.sxedl.Gd.GdRequestParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Gd.SXMError.fromValue(doPost("gd/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Gd.SXMError setDebugLevel(com.sxm.sxedl.Gd.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Gd.SXMError.fromValue(doPost("gd/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Gd.SXMError start(com.sxm.sxedl.Gd.DataServiceStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Gd.SXMError.fromValue(doPost("gd/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Gd.SXMError status(com.sxm.sxedl.Gd.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Gd.SXMError.fromValue(doGet("gd/status", input, output, com.sxm.sxedl.Gd.Status.class));
    }
    @Override
    public com.sxm.sxedl.Gd.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Gd.SXMError.fromValue(doPost("gd/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Gd.SXMError version(com.sxm.sxedl.Gd.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Gd.SXMError.fromValue(doGet("gd/version", input, output, com.sxm.sxedl.Gd.Version.class));
    }
}
