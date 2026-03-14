/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class FishMapRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.FishMap {
    public FishMapRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.FishMap.SXMError extract(com.sxm.sxedl.FishMap.FishMapExtractParam input, com.sxm.sxedl.FishMap.FishMapTilesMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.FishMap.SXMError.fromValue(doGet("fishmap/extract", input, output, com.sxm.sxedl.FishMap.FishMapTilesMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.FishMap.SXMError extractData(com.sxm.sxedl.FishMap.FishMapExtractParam input, com.sxm.sxedl.FishMap.FishMapTilesExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.FishMap.SXMError.fromValue(doGet("fishmap/extractData", input, output, com.sxm.sxedl.FishMap.FishMapTilesExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.FishMap.SXMError extractInfo(com.sxm.sxedl.FishMap.FishMapExtractInfoParam input, com.sxm.sxedl.FishMap.PTSProductInfo output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.FishMap.SXMError.fromValue(doGet("fishmap/extractInfo", input, output, com.sxm.sxedl.FishMap.PTSProductInfo.class));
    }
    @Override
    public com.sxm.sxedl.FishMap.SXMError extractRetransmissionTime(com.sxm.sxedl.FishMap.FishMapExtractRetransmissionTimeParam input, com.sxm.sxedl.FishMap.FishMapRetransmissionTimeUpdate output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.FishMap.SXMError.fromValue(doGet("fishmap/extractRetransmissionTime", input, output, com.sxm.sxedl.FishMap.FishMapRetransmissionTimeUpdate.class));
    }
    @Override
    public com.sxm.sxedl.FishMap.SXMError getDebugLevel(com.sxm.sxedl.FishMap.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.FishMap.SXMError.fromValue(doGet("fishmap/getDebugLevel", input, output, com.sxm.sxedl.FishMap.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.FishMap.SXMError getProducts(com.sxm.sxedl.FishMap.FishMapGetProductsParam input, com.sxm.sxedl.FishMap.PTSProducts output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.FishMap.SXMError.fromValue(doGet("fishmap/getProducts", input, output, com.sxm.sxedl.FishMap.PTSProducts.class));
    }
    @Override
    public com.sxm.sxedl.FishMap.SXMError getProductsDescriptions(com.sxm.sxedl.FishMap.FishMapGetProductsDescsParam input, com.sxm.sxedl.FishMap.FishMapProductsDescsExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.FishMap.SXMError.fromValue(doGet("fishmap/getProductsDescriptions", input, output, com.sxm.sxedl.FishMap.FishMapProductsDescsExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.FishMap.SXMError modify(com.sxm.sxedl.FishMap.FishMapModifyParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.FishMap.SXMError.fromValue(doPost("fishmap/modify", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.FishMap.SXMError remove(com.sxm.sxedl.FishMap.FishMapRemoveParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.FishMap.SXMError.fromValue(doPost("fishmap/remove", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.FishMap.SXMError request(com.sxm.sxedl.FishMap.FishMapRequestParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.FishMap.SXMError.fromValue(doPost("fishmap/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.FishMap.SXMError setDebugLevel(com.sxm.sxedl.FishMap.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.FishMap.SXMError.fromValue(doPost("fishmap/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.FishMap.SXMError start(com.sxm.sxedl.FishMap.FishMapStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.FishMap.SXMError.fromValue(doPost("fishmap/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.FishMap.SXMError status(com.sxm.sxedl.FishMap.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.FishMap.SXMError.fromValue(doGet("fishmap/status", input, output, com.sxm.sxedl.FishMap.Status.class));
    }
    @Override
    public com.sxm.sxedl.FishMap.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.FishMap.SXMError.fromValue(doPost("fishmap/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.FishMap.SXMError version(com.sxm.sxedl.FishMap.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.FishMap.SXMError.fromValue(doGet("fishmap/version", input, output, com.sxm.sxedl.FishMap.Version.class));
    }
}
