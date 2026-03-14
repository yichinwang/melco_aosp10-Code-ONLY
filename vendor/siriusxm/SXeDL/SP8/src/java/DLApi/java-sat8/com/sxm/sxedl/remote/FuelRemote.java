/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class FuelRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Fuel {
    public FuelRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Fuel.SXMError closest(com.sxm.sxedl.Fuel.Point input, com.sxm.sxedl.Fuel.CheckPointResponse output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Fuel.SXMError.fromValue(doGet("fuel/closest", input, output, com.sxm.sxedl.Fuel.CheckPointResponse.class));
    }
    @Override
    public com.sxm.sxedl.Fuel.SXMError extract(com.sxm.sxedl.Fuel.GeoExtractParam input, com.sxm.sxedl.Fuel.FuelExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Fuel.SXMError.fromValue(doGet("fuel/extract", input, output, com.sxm.sxedl.Fuel.FuelExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Fuel.SXMError furthest(com.sxm.sxedl.Fuel.Point input, com.sxm.sxedl.Fuel.CheckPointResponse output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Fuel.SXMError.fromValue(doGet("fuel/furthest", input, output, com.sxm.sxedl.Fuel.CheckPointResponse.class));
    }
    @Override
    public com.sxm.sxedl.Fuel.SXMError getDebugLevel(com.sxm.sxedl.Fuel.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Fuel.SXMError.fromValue(doGet("fuel/getDebugLevel", input, output, com.sxm.sxedl.Fuel.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.Fuel.SXMError getFuelBrands(com.sxm.sxedl.Fuel.FuelGetBrandsResult output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Fuel.SXMError.fromValue(doGet("fuel/getFuelBrands", input, output, com.sxm.sxedl.Fuel.FuelGetBrandsResult.class));
    }
    @Override
    public com.sxm.sxedl.Fuel.SXMError getFuelTypes(com.sxm.sxedl.Fuel.FuelGetTypesResult output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Fuel.SXMError.fromValue(doGet("fuel/getFuelTypes", input, output, com.sxm.sxedl.Fuel.FuelGetTypesResult.class));
    }
    @Override
    public com.sxm.sxedl.Fuel.SXMError getMbr(com.sxm.sxedl.Fuel.MBR output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Fuel.SXMError.fromValue(doGet("fuel/getMbr", input, output, com.sxm.sxedl.Fuel.MBR.class));
    }
    @Override
    public com.sxm.sxedl.Fuel.SXMError modify(com.sxm.sxedl.Fuel.GeoModifyParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Fuel.SXMError.fromValue(doPost("fuel/modify", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Fuel.SXMError poiextract(com.sxm.sxedl.Fuel.PoiExtractParam input, com.sxm.sxedl.Fuel.FuelExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Fuel.SXMError.fromValue(doGet("fuel/poiextract", input, output, com.sxm.sxedl.Fuel.FuelExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Fuel.SXMError ppoiset(com.sxm.sxedl.Fuel.PpoiSetParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Fuel.SXMError.fromValue(doPost("fuel/ppoiset", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Fuel.SXMError remove() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Fuel.SXMError.fromValue(doPost("fuel/remove", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Fuel.SXMError request(com.sxm.sxedl.Fuel.GeoRequestParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Fuel.SXMError.fromValue(doPost("fuel/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Fuel.SXMError setDebugLevel(com.sxm.sxedl.Fuel.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Fuel.SXMError.fromValue(doPost("fuel/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Fuel.SXMError start(com.sxm.sxedl.Fuel.DataServiceStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Fuel.SXMError.fromValue(doPost("fuel/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Fuel.SXMError status(com.sxm.sxedl.Fuel.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Fuel.SXMError.fromValue(doGet("fuel/status", input, output, com.sxm.sxedl.Fuel.Status.class));
    }
    @Override
    public com.sxm.sxedl.Fuel.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Fuel.SXMError.fromValue(doPost("fuel/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Fuel.SXMError version(com.sxm.sxedl.Fuel.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Fuel.SXMError.fromValue(doGet("fuel/version", input, output, com.sxm.sxedl.Fuel.Version.class));
    }
}
