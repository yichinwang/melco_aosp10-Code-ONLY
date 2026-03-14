/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class CanFuelRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.CanFuel {
    public CanFuelRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.CanFuel.SXMError closest(com.sxm.sxedl.CanFuel.Point input, com.sxm.sxedl.CanFuel.CheckPointResponse output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.CanFuel.SXMError.fromValue(doGet("canfuel/closest", input, output, com.sxm.sxedl.CanFuel.CheckPointResponse.class));
    }
    @Override
    public com.sxm.sxedl.CanFuel.SXMError extract(com.sxm.sxedl.CanFuel.GeoExtractParam input, com.sxm.sxedl.CanFuel.FuelExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.CanFuel.SXMError.fromValue(doGet("canfuel/extract", input, output, com.sxm.sxedl.CanFuel.FuelExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.CanFuel.SXMError furthest(com.sxm.sxedl.CanFuel.Point input, com.sxm.sxedl.CanFuel.CheckPointResponse output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.CanFuel.SXMError.fromValue(doGet("canfuel/furthest", input, output, com.sxm.sxedl.CanFuel.CheckPointResponse.class));
    }
    @Override
    public com.sxm.sxedl.CanFuel.SXMError getDebugLevel(com.sxm.sxedl.CanFuel.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.CanFuel.SXMError.fromValue(doGet("canfuel/getDebugLevel", input, output, com.sxm.sxedl.CanFuel.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.CanFuel.SXMError getFuelBrands(com.sxm.sxedl.CanFuel.FuelGetBrandsResult output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.CanFuel.SXMError.fromValue(doGet("canfuel/getFuelBrands", input, output, com.sxm.sxedl.CanFuel.FuelGetBrandsResult.class));
    }
    @Override
    public com.sxm.sxedl.CanFuel.SXMError getFuelTypes(com.sxm.sxedl.CanFuel.FuelGetTypesResult output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.CanFuel.SXMError.fromValue(doGet("canfuel/getFuelTypes", input, output, com.sxm.sxedl.CanFuel.FuelGetTypesResult.class));
    }
    @Override
    public com.sxm.sxedl.CanFuel.SXMError getMbr(com.sxm.sxedl.CanFuel.MBR output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.CanFuel.SXMError.fromValue(doGet("canfuel/getMbr", input, output, com.sxm.sxedl.CanFuel.MBR.class));
    }
    @Override
    public com.sxm.sxedl.CanFuel.SXMError modify(com.sxm.sxedl.CanFuel.GeoModifyParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.CanFuel.SXMError.fromValue(doPost("canfuel/modify", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.CanFuel.SXMError poiextract(com.sxm.sxedl.CanFuel.PoiExtractParam input, com.sxm.sxedl.CanFuel.FuelExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.CanFuel.SXMError.fromValue(doGet("canfuel/poiextract", input, output, com.sxm.sxedl.CanFuel.FuelExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.CanFuel.SXMError ppoiset(com.sxm.sxedl.CanFuel.PpoiSetParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.CanFuel.SXMError.fromValue(doPost("canfuel/ppoiset", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.CanFuel.SXMError remove() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.CanFuel.SXMError.fromValue(doPost("canfuel/remove", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.CanFuel.SXMError request(com.sxm.sxedl.CanFuel.GeoRequestParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.CanFuel.SXMError.fromValue(doPost("canfuel/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.CanFuel.SXMError setDebugLevel(com.sxm.sxedl.CanFuel.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.CanFuel.SXMError.fromValue(doPost("canfuel/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.CanFuel.SXMError start(com.sxm.sxedl.CanFuel.DataServiceStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.CanFuel.SXMError.fromValue(doPost("canfuel/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.CanFuel.SXMError status(com.sxm.sxedl.CanFuel.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.CanFuel.SXMError.fromValue(doGet("canfuel/status", input, output, com.sxm.sxedl.CanFuel.Status.class));
    }
    @Override
    public com.sxm.sxedl.CanFuel.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.CanFuel.SXMError.fromValue(doPost("canfuel/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.CanFuel.SXMError version(com.sxm.sxedl.CanFuel.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.CanFuel.SXMError.fromValue(doGet("canfuel/version", input, output, com.sxm.sxedl.CanFuel.Version.class));
    }
}
