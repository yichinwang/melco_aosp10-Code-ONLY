/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class EpgRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Epg {
    public EpgRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Epg.SXMError extract(com.sxm.sxedl.Epg.EpgExtractParam input, com.sxm.sxedl.Epg.EpgExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Epg.SXMError.fromValue(doGet("epg/extract", input, output, com.sxm.sxedl.Epg.EpgExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Epg.SXMError getDebugLevel(com.sxm.sxedl.Epg.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Epg.SXMError.fromValue(doGet("epg/getDebugLevel", input, output, com.sxm.sxedl.Epg.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.Epg.SXMError request() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Epg.SXMError.fromValue(doPost("epg/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Epg.SXMError setDebugLevel(com.sxm.sxedl.Epg.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Epg.SXMError.fromValue(doPost("epg/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Epg.SXMError start(com.sxm.sxedl.Epg.DataServiceStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Epg.SXMError.fromValue(doPost("epg/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Epg.SXMError status(com.sxm.sxedl.Epg.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Epg.SXMError.fromValue(doGet("epg/status", input, output, com.sxm.sxedl.Epg.Status.class));
    }
    @Override
    public com.sxm.sxedl.Epg.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Epg.SXMError.fromValue(doPost("epg/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Epg.SXMError version(com.sxm.sxedl.Epg.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Epg.SXMError.fromValue(doGet("epg/version", input, output, com.sxm.sxedl.Epg.Version.class));
    }
}
