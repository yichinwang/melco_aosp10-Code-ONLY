/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class EvRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Ev {
    public EvRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Ev.SXMError closest(com.sxm.sxedl.Ev.Point input, com.sxm.sxedl.Ev.CheckPointResponse output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Ev.SXMError.fromValue(doGet("ev/closest", input, output, com.sxm.sxedl.Ev.CheckPointResponse.class));
    }
    @Override
    public com.sxm.sxedl.Ev.SXMError extract(com.sxm.sxedl.Ev.GeoExtractParam input, com.sxm.sxedl.Ev.EvExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Ev.SXMError.fromValue(doGet("ev/extract", input, output, com.sxm.sxedl.Ev.EvExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Ev.SXMError furthest(com.sxm.sxedl.Ev.Point input, com.sxm.sxedl.Ev.CheckPointResponse output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Ev.SXMError.fromValue(doGet("ev/furthest", input, output, com.sxm.sxedl.Ev.CheckPointResponse.class));
    }
    @Override
    public com.sxm.sxedl.Ev.SXMError getChargerDescList(com.sxm.sxedl.Ev.EvChargerDescFullList output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Ev.SXMError.fromValue(doGet("ev/getChargerDescList", input, output, com.sxm.sxedl.Ev.EvChargerDescFullList.class));
    }
    @Override
    public com.sxm.sxedl.Ev.SXMError getDebugLevel(com.sxm.sxedl.Ev.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Ev.SXMError.fromValue(doGet("ev/getDebugLevel", input, output, com.sxm.sxedl.Ev.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.Ev.SXMError getMbr(com.sxm.sxedl.Ev.MBR output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Ev.SXMError.fromValue(doGet("ev/getMbr", input, output, com.sxm.sxedl.Ev.MBR.class));
    }
    @Override
    public com.sxm.sxedl.Ev.SXMError logo(com.sxm.sxedl.Ev.EvLogoRequestParam input, com.sxm.sxedl.Ev.EVLogo output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Ev.SXMError.fromValue(doGet("ev/logo", input, output, com.sxm.sxedl.Ev.EVLogo.class));
    }
    @Override
    public com.sxm.sxedl.Ev.SXMError modify(com.sxm.sxedl.Ev.GeoModifyParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Ev.SXMError.fromValue(doPost("ev/modify", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Ev.SXMError poiextract(com.sxm.sxedl.Ev.PoiExtractParam input, com.sxm.sxedl.Ev.EvExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Ev.SXMError.fromValue(doGet("ev/poiextract", input, output, com.sxm.sxedl.Ev.EvExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Ev.SXMError ppoiset(com.sxm.sxedl.Ev.PpoiSetParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Ev.SXMError.fromValue(doPost("ev/ppoiset", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Ev.SXMError remove() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Ev.SXMError.fromValue(doPost("ev/remove", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Ev.SXMError request(com.sxm.sxedl.Ev.GeoRequestParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Ev.SXMError.fromValue(doPost("ev/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Ev.SXMError setDebugLevel(com.sxm.sxedl.Ev.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Ev.SXMError.fromValue(doPost("ev/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Ev.SXMError start(com.sxm.sxedl.Ev.DataServiceStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Ev.SXMError.fromValue(doPost("ev/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Ev.SXMError status(com.sxm.sxedl.Ev.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Ev.SXMError.fromValue(doGet("ev/status", input, output, com.sxm.sxedl.Ev.Status.class));
    }
    @Override
    public com.sxm.sxedl.Ev.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Ev.SXMError.fromValue(doPost("ev/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Ev.SXMError version(com.sxm.sxedl.Ev.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Ev.SXMError.fromValue(doGet("ev/version", input, output, com.sxm.sxedl.Ev.Version.class));
    }
}
