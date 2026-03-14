/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class WxTabRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.WxTab {
    public WxTabRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.WxTab.SXMError closest(com.sxm.sxedl.WxTab.Point input, com.sxm.sxedl.WxTab.CheckPointResponse output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.WxTab.SXMError.fromValue(doGet("wxtab/closest", input, output, com.sxm.sxedl.WxTab.CheckPointResponse.class));
    }
    @Override
    public com.sxm.sxedl.WxTab.SXMError extractlocations(com.sxm.sxedl.WxTab.WxTabExtractParam input, com.sxm.sxedl.WxTab.WxTabLocationExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.WxTab.SXMError.fromValue(doGet("wxtab/extractlocations", input, output, com.sxm.sxedl.WxTab.WxTabLocationExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.WxTab.SXMError extractski(com.sxm.sxedl.WxTab.WxTabExtractParam input, com.sxm.sxedl.WxTab.WxTabSkiExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.WxTab.SXMError.fromValue(doGet("wxtab/extractski", input, output, com.sxm.sxedl.WxTab.WxTabSkiExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.WxTab.SXMError extractweather(com.sxm.sxedl.WxTab.WxTabExtractParam input, com.sxm.sxedl.WxTab.WxTabWeatherExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.WxTab.SXMError.fromValue(doGet("wxtab/extractweather", input, output, com.sxm.sxedl.WxTab.WxTabWeatherExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.WxTab.SXMError furthest(com.sxm.sxedl.WxTab.Point input, com.sxm.sxedl.WxTab.CheckPointResponse output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.WxTab.SXMError.fromValue(doGet("wxtab/furthest", input, output, com.sxm.sxedl.WxTab.CheckPointResponse.class));
    }
    @Override
    public com.sxm.sxedl.WxTab.SXMError getDebugLevel(com.sxm.sxedl.WxTab.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.WxTab.SXMError.fromValue(doGet("wxtab/getDebugLevel", input, output, com.sxm.sxedl.WxTab.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.WxTab.SXMError getMbr(com.sxm.sxedl.WxTab.MBR output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.WxTab.SXMError.fromValue(doGet("wxtab/getMbr", input, output, com.sxm.sxedl.WxTab.MBR.class));
    }
    @Override
    public com.sxm.sxedl.WxTab.SXMError modify(com.sxm.sxedl.WxTab.GeoModifyParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.WxTab.SXMError.fromValue(doPost("wxtab/modify", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.WxTab.SXMError poiextractski(com.sxm.sxedl.WxTab.PoiExtractParam input, com.sxm.sxedl.WxTab.WxTabSkiExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.WxTab.SXMError.fromValue(doGet("wxtab/poiextractski", input, output, com.sxm.sxedl.WxTab.WxTabSkiExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.WxTab.SXMError poiextractweather(com.sxm.sxedl.WxTab.PoiExtractWeatherParam input, com.sxm.sxedl.WxTab.WxTabWeatherExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.WxTab.SXMError.fromValue(doGet("wxtab/poiextractweather", input, output, com.sxm.sxedl.WxTab.WxTabWeatherExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.WxTab.SXMError ppoiset(com.sxm.sxedl.WxTab.PpoiSetParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.WxTab.SXMError.fromValue(doPost("wxtab/ppoiset", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.WxTab.SXMError remove() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.WxTab.SXMError.fromValue(doPost("wxtab/remove", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.WxTab.SXMError request(com.sxm.sxedl.WxTab.GeoRequestParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.WxTab.SXMError.fromValue(doPost("wxtab/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.WxTab.SXMError setDebugLevel(com.sxm.sxedl.WxTab.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.WxTab.SXMError.fromValue(doPost("wxtab/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.WxTab.SXMError start(com.sxm.sxedl.WxTab.DataServiceStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.WxTab.SXMError.fromValue(doPost("wxtab/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.WxTab.SXMError status(com.sxm.sxedl.WxTab.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.WxTab.SXMError.fromValue(doGet("wxtab/status", input, output, com.sxm.sxedl.WxTab.Status.class));
    }
    @Override
    public com.sxm.sxedl.WxTab.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.WxTab.SXMError.fromValue(doPost("wxtab/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.WxTab.SXMError version(com.sxm.sxedl.WxTab.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.WxTab.SXMError.fromValue(doGet("wxtab/version", input, output, com.sxm.sxedl.WxTab.Version.class));
    }
}
