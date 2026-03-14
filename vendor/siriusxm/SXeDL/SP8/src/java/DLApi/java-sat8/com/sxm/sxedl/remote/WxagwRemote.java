/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class WxagwRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Wxagw {
    public WxagwRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError airmetExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/airmet/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError airmetExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfAirmet output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/airmet/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfAirmet.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError airmetcanadaExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/airmetcanada/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError airmetcanadaExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfAirmet output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/airmetcanada/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfAirmet.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError airmetmexicoExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/airmetmexico/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError airmetmexicoExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfAirmet output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/airmetmexico/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfAirmet.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError canadamarineExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/canadamarine/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError canadamarineExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfCanMessage output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/canadamarine/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfCanMessage.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError cityfcstExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/cityfcst/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError cityfcstExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfCity output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/cityfcst/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfCity.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError cloudtopExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/cloudtop/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError cloudtopExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/cloudtop/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError cloudtopenhancedExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/cloudtopenhanced/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError cloudtopenhancedExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/cloudtopenhanced/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError config(com.sxm.sxedl.Wxagw.GwsConfig output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/config", input, output, com.sxm.sxedl.Wxagw.GwsConfig.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError conusmetarExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/conusmetar/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError conusmetarExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfMetar output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/conusmetar/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfMetar.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError conustafExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/conustaf/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError conustafExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfTaf output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/conustaf/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfTaf.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError cwaconusExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/cwaconus/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError cwaconusExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfAdvisories output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/cwaconus/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfAdvisories.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError echotopExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/echotop/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError echotopExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/echotop/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError esaExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/esa/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError esaExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfStorm output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/esa/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfStorm.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError extract(com.sxm.sxedl.Wxagw.GwsExtractProductHeaderParam input, com.sxm.sxedl.Wxagw.GwsProductHeader output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/extract", input, output, com.sxm.sxedl.Wxagw.GwsProductHeader.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError extractData(com.sxm.sxedl.Wxagw.GwsExtractRawDataParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/extractData", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError frbref180coreExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/frbref180core/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError frbref180coreExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/frbref180core/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError frbref180noncoreExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/frbref180noncore/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError frbref180noncoreExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/frbref180noncore/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError frcref30Extract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/frcref30/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError frcref30Extractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/frcref30/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError freezing0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/freezing0h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError freezing0hExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/freezing0h/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwhires0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwhires0h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwhires0hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwhires0h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwhires12hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwhires12h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwhires12hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwhires12h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwhires18hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwhires18h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwhires18hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwhires18h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwhires24hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwhires24h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwhires24hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwhires24h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwhires3hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwhires3h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwhires3hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwhires3h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwhires6hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwhires6h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwhires6hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwhires6h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwhires9hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwhires9h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwhires9hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwhires9h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwlores0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwlores0h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwlores0hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwlores0h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwlores12hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwlores12h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwlores12hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwlores12h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwlores18hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwlores18h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwlores18hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwlores18h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwlores24hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwlores24h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwlores24hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwlores24h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwlores36hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwlores36h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwlores36hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwlores36h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwlores3hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwlores3h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwlores3hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwlores3h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwlores48hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwlores48h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwlores48hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwlores48h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwlores6hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwlores6h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwlores6hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwlores6h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwlores9hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwlores9h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError fwlores9hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/fwlores9h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError getDebugLevel(com.sxm.sxedl.Wxagw.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/getDebugLevel", input, output, com.sxm.sxedl.Wxagw.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError getTiersStatus(com.sxm.sxedl.Wxagw.GwsTiers output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/getTiersStatus", input, output, com.sxm.sxedl.Wxagw.GwsTiers.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwdfcst0h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst0hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwdfcst0h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst12hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwdfcst12h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst12hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwdfcst12h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst18hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwdfcst18h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst18hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwdfcst18h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst24hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwdfcst24h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst24hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwdfcst24h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst3hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwdfcst3h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst3hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwdfcst3h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst6hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwdfcst6h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst6hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwdfcst6h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst9hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwdfcst9h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst9hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwdfcst9h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwhfcst0h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst0hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwhfcst0h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst12hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwhfcst12h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst12hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwhfcst12h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst18hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwhfcst18h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst18hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwhfcst18h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst24hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwhfcst24h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst24hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwhfcst24h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst3hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwhfcst3h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst3hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwhfcst3h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst6hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwhfcst6h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst6hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwhfcst6h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst9hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwhfcst9h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst9hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwhfcst9h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwpfcst0h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst0hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwpfcst0h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst12hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwpfcst12h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst12hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwpfcst12h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst18hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwpfcst18h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst18hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwpfcst18h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst24hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwpfcst24h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst24hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwpfcst24h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst3hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwpfcst3h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst3hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwpfcst3h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst6hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwpfcst6h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst6hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwpfcst6h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst9hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwpfcst9h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst9hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/glwpfcst9h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError gtgExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/gtg/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError gtgExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/gtg/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError hfrbrefconusExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/hfrbrefconus/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError hfrbrefconusExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/hfrbrefconus/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError hfrbrefoconusExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/hfrbrefoconus/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError hfrbrefoconusExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/hfrbrefoconus/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError hirestfrExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/hirestfr/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError hirestfrExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfTfr output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/hirestfr/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfTfr.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError icingExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/icing/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError icingExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/icing/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError lightningExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/lightning/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError lightningExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfPoint output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/lightning/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfPoint.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError marinefcstExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/marinefcst/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError marinefcstExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfMessage output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/marinefcst/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfMessage.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError marinemetarExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/marinemetar/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError marinemetarExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfBufr output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/marinemetar/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfBufr.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError marineobsExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/marineobs/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError marineobsExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfBufr output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/marineobs/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfBufr.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError marinewarnExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/marinewarn/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError marinewarnExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfMessage output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/marinewarn/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfMessage.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError marinewatchboxExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/marinewatchbox/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError marinewatchboxExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfAirmet output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/marinewatchbox/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfAirmet.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError modify(com.sxm.sxedl.Wxagw.GwsModifyParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doPost("wxagw/modify", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError narmrestExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/narmrest/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError narmrestExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/narmrest/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError nccrExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/nccr/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError nccrExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/nccr/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError nexradExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/nexrad/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError nexradExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfEchotop output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/nexrad/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfEchotop.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError nowradExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/nowrad/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError nowradExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/nowrad/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/nswhfcst0h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst0hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/nswhfcst0h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst12hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/nswhfcst12h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst12hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/nswhfcst12h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst18hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/nswhfcst18h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst18hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/nswhfcst18h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst24hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/nswhfcst24h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst24hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/nswhfcst24h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst3hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/nswhfcst3h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst3hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/nswhfcst3h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst6hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/nswhfcst6h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst6hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/nswhfcst6h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst9hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/nswhfcst9h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst9hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/nswhfcst9h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oconusmetarExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oconusmetar/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oconusmetarExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfMetar output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oconusmetar/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfMetar.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oconustafExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oconustaf/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oconustafExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfTaf output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oconustaf/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfTaf.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswdfcst0h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst0hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswdfcst0h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst12hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswdfcst12h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst12hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswdfcst12h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst18hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswdfcst18h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst18hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswdfcst18h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst24hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswdfcst24h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst24hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswdfcst24h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst36hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswdfcst36h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst36hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswdfcst36h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst3hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswdfcst3h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst3hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswdfcst3h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst48hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswdfcst48h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst48hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswdfcst48h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst6hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswdfcst6h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst6hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswdfcst6h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst9hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswdfcst9h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst9hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswdfcst9h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswhfcst0h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst0hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswhfcst0h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst12hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswhfcst12h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst12hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswhfcst12h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst18hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswhfcst18h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst18hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswhfcst18h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst24hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswhfcst24h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst24hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswhfcst24h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst36hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswhfcst36h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst36hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswhfcst36h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst3hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswhfcst3h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst3hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswhfcst3h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst48hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswhfcst48h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst48hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswhfcst48h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst6hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswhfcst6h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst6hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswhfcst6h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst9hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswhfcst9h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst9hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswhfcst9h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswpfcst0h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst0hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswpfcst0h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst12hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswpfcst12h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst12hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswpfcst12h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst18hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswpfcst18h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst18hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswpfcst18h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst24hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswpfcst24h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst24hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswpfcst24h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst36hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswpfcst36h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst36hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswpfcst36h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst3hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswpfcst3h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst3hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswpfcst3h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst48hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswpfcst48h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst48hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswpfcst48h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst6hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswpfcst6h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst6hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswpfcst6h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst9hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswpfcst9h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst9hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/oswpfcst9h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError pirepExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/pirep/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError pirepExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfPirep output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/pirep/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfPirep.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError radarcoverageExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/radarcoverage/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError radarcoverageExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfRadarSiteStatus output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/radarcoverage/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfRadarSiteStatus.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError remove(com.sxm.sxedl.Wxagw.GwsRemoveParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doPost("wxagw/remove", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError request(com.sxm.sxedl.Wxagw.GwsRequestParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doPost("wxagw/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError setDebugLevel(com.sxm.sxedl.Wxagw.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doPost("wxagw/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError spf0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/spf0h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError spf0hExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/spf0h/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError spf12hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/spf12h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError spf12hExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/spf12h/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError spf24hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/spf24h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError spf24hExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/spf24h/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError spf36hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/spf36h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError spf36hExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/spf36h/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError spf48hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/spf48h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError spf48hExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/spf48h/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError sstExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/sst/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError sstExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/sst/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError sstatlanticExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/sstatlantic/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError sstatlanticExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/sstatlantic/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError sstpacificExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/sstpacific/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError sstpacificExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/sstpacific/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError start(com.sxm.sxedl.Wxagw.GwsStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doPost("wxagw/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError stationlistExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/stationlist/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError stationlistExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfStation output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/stationlist/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfStation.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError status(com.sxm.sxedl.Wxagw.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/status", input, output, com.sxm.sxedl.Wxagw.Status.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doPost("wxagw/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError sttracksExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/sttracks/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError sttracksExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfShapeTST output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/sttracks/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfShapeTST.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError suaconusExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/suaconus/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError suaconusExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfTfr output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/suaconus/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfTfr.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError sv0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/sv0h/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError sv0hExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/sv0h/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError tempsaloftExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/tempsaloft/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError tempsaloftExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfGrid output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/tempsaloft/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfGrid.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError tfrExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/tfr/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError tfrExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfTfr output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/tfr/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfTfr.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError twsExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/tws/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError twsExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfMessage output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/tws/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfMessage.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError version(com.sxm.sxedl.Wxagw.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/version", input, output, com.sxm.sxedl.Wxagw.Version.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError windsExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/winds/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError windsExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/winds/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError windsaloftExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/windsaloft/extract", input, output, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxagw.SXMError windsaloftExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfGrid output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxagw.SXMError.fromValue(doGet("wxagw/windsaloft/extractplain", input, output, com.sxm.sxedl.Wxagw.GwsTileListOfGrid.class));
    }
}
