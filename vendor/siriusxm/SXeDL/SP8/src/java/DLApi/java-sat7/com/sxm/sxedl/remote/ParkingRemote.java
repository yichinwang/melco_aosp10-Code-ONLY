/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class ParkingRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Parking {
    public ParkingRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Parking.SXMError closest(com.sxm.sxedl.Parking.Point input, com.sxm.sxedl.Parking.CheckPointResponse output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Parking.SXMError.fromValue(doGet("parking/closest", input, output, com.sxm.sxedl.Parking.CheckPointResponse.class));
    }
    @Override
    public com.sxm.sxedl.Parking.SXMError extract(com.sxm.sxedl.Parking.GeoExtractParam input, com.sxm.sxedl.Parking.ParkingExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Parking.SXMError.fromValue(doGet("parking/extract", input, output, com.sxm.sxedl.Parking.ParkingExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Parking.SXMError furthest(com.sxm.sxedl.Parking.Point input, com.sxm.sxedl.Parking.CheckPointResponse output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Parking.SXMError.fromValue(doGet("parking/furthest", input, output, com.sxm.sxedl.Parking.CheckPointResponse.class));
    }
    @Override
    public com.sxm.sxedl.Parking.SXMError getDebugLevel(com.sxm.sxedl.Parking.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Parking.SXMError.fromValue(doGet("parking/getDebugLevel", input, output, com.sxm.sxedl.Parking.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.Parking.SXMError getMbr(com.sxm.sxedl.Parking.MBR output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Parking.SXMError.fromValue(doGet("parking/getMbr", input, output, com.sxm.sxedl.Parking.MBR.class));
    }
    @Override
    public com.sxm.sxedl.Parking.SXMError modify(com.sxm.sxedl.Parking.GeoModifyParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Parking.SXMError.fromValue(doPost("parking/modify", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Parking.SXMError poiextract(com.sxm.sxedl.Parking.PoiExtractParam input, com.sxm.sxedl.Parking.ParkingExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Parking.SXMError.fromValue(doGet("parking/poiextract", input, output, com.sxm.sxedl.Parking.ParkingExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Parking.SXMError ppoiset(com.sxm.sxedl.Parking.PpoiSetParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Parking.SXMError.fromValue(doPost("parking/ppoiset", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Parking.SXMError remove() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Parking.SXMError.fromValue(doPost("parking/remove", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Parking.SXMError request(com.sxm.sxedl.Parking.GeoRequestParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Parking.SXMError.fromValue(doPost("parking/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Parking.SXMError setDebugLevel(com.sxm.sxedl.Parking.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Parking.SXMError.fromValue(doPost("parking/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Parking.SXMError start(com.sxm.sxedl.Parking.DataServiceStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Parking.SXMError.fromValue(doPost("parking/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Parking.SXMError status(com.sxm.sxedl.Parking.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Parking.SXMError.fromValue(doGet("parking/status", input, output, com.sxm.sxedl.Parking.Status.class));
    }
    @Override
    public com.sxm.sxedl.Parking.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Parking.SXMError.fromValue(doPost("parking/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Parking.SXMError version(com.sxm.sxedl.Parking.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Parking.SXMError.fromValue(doGet("parking/version", input, output, com.sxm.sxedl.Parking.Version.class));
    }
}
