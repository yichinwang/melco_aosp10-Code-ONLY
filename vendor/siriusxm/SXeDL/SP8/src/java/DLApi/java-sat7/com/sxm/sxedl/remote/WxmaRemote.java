/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl.remote;
public class WxmaRemote extends com.sxm.sxedl.remote.Remote implements com.sxm.sxedl.Wxma {
    public WxmaRemote(com.sxm.sxedl.remote.Executor executor) {
        super(executor);
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError airmetExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/airmet/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError airmetExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfAirmet output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/airmet/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfAirmet.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError airmetcanadaExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/airmetcanada/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError airmetcanadaExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfAirmet output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/airmetcanada/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfAirmet.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError airmetmexicoExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/airmetmexico/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError airmetmexicoExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfAirmet output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/airmetmexico/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfAirmet.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError canadamarineExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/canadamarine/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError canadamarineExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfCanMessage output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/canadamarine/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfCanMessage.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError cityfcstExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/cityfcst/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError cityfcstExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfCity output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/cityfcst/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfCity.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError cloudtopExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/cloudtop/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError cloudtopExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/cloudtop/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError cloudtopenhancedExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/cloudtopenhanced/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError cloudtopenhancedExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/cloudtopenhanced/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError config(com.sxm.sxedl.Wxma.GwsConfig output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/config", input, output, com.sxm.sxedl.Wxma.GwsConfig.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError conusmetarExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/conusmetar/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError conusmetarExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfMetar output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/conusmetar/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfMetar.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError conustafExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/conustaf/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError conustafExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfTaf output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/conustaf/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfTaf.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError cwaconusExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/cwaconus/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError cwaconusExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfAdvisories output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/cwaconus/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfAdvisories.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError echotopExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/echotop/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError echotopExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/echotop/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError esaExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/esa/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError esaExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfStorm output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/esa/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfStorm.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError extract(com.sxm.sxedl.Wxma.GwsExtractProductHeaderParam input, com.sxm.sxedl.Wxma.GwsProductHeader output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/extract", input, output, com.sxm.sxedl.Wxma.GwsProductHeader.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError extractData(com.sxm.sxedl.Wxma.GwsExtractRawDataParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/extractData", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError frbref180coreExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/frbref180core/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError frbref180coreExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/frbref180core/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError frbref180noncoreExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/frbref180noncore/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError frbref180noncoreExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/frbref180noncore/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError frcref30Extract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/frcref30/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError frcref30Extractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/frcref30/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError freezing0hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/freezing0h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError freezing0hExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/freezing0h/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfShapeSFP.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwhires0hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwhires0h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwhires0hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwhires0h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwhires12hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwhires12h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwhires12hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwhires12h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwhires18hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwhires18h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwhires18hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwhires18h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwhires24hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwhires24h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwhires24hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwhires24h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwhires3hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwhires3h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwhires3hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwhires3h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwhires6hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwhires6h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwhires6hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwhires6h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwhires9hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwhires9h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwhires9hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwhires9h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwlores0hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwlores0h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwlores0hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwlores0h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwlores12hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwlores12h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwlores12hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwlores12h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwlores18hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwlores18h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwlores18hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwlores18h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwlores24hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwlores24h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwlores24hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwlores24h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwlores36hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwlores36h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwlores36hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwlores36h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwlores3hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwlores3h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwlores3hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwlores3h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwlores48hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwlores48h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwlores48hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwlores48h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwlores6hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwlores6h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwlores6hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwlores6h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwlores9hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwlores9h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError fwlores9hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/fwlores9h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError getDebugLevel(com.sxm.sxedl.Wxma.DebugLevel output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/getDebugLevel", input, output, com.sxm.sxedl.Wxma.DebugLevel.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError getTiersStatus(com.sxm.sxedl.Wxma.GwsTiers output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/getTiersStatus", input, output, com.sxm.sxedl.Wxma.GwsTiers.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwdfcst0hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwdfcst0h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwdfcst0hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwdfcst0h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwdfcst12hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwdfcst12h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwdfcst12hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwdfcst12h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwdfcst18hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwdfcst18h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwdfcst18hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwdfcst18h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwdfcst24hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwdfcst24h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwdfcst24hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwdfcst24h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwdfcst3hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwdfcst3h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwdfcst3hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwdfcst3h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwdfcst6hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwdfcst6h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwdfcst6hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwdfcst6h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwdfcst9hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwdfcst9h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwdfcst9hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwdfcst9h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwhfcst0hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwhfcst0h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwhfcst0hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwhfcst0h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwhfcst12hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwhfcst12h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwhfcst12hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwhfcst12h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwhfcst18hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwhfcst18h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwhfcst18hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwhfcst18h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwhfcst24hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwhfcst24h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwhfcst24hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwhfcst24h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwhfcst3hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwhfcst3h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwhfcst3hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwhfcst3h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwhfcst6hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwhfcst6h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwhfcst6hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwhfcst6h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwhfcst9hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwhfcst9h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwhfcst9hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwhfcst9h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwpfcst0hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwpfcst0h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwpfcst0hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwpfcst0h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwpfcst12hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwpfcst12h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwpfcst12hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwpfcst12h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwpfcst18hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwpfcst18h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwpfcst18hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwpfcst18h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwpfcst24hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwpfcst24h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwpfcst24hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwpfcst24h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwpfcst3hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwpfcst3h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwpfcst3hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwpfcst3h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwpfcst6hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwpfcst6h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwpfcst6hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwpfcst6h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwpfcst9hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwpfcst9h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError glwpfcst9hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/glwpfcst9h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError gtgExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/gtg/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError gtgExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/gtg/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError hfrbrefconusExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/hfrbrefconus/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError hfrbrefconusExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/hfrbrefconus/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError hfrbrefoconusExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/hfrbrefoconus/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError hfrbrefoconusExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/hfrbrefoconus/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError hirestfrExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/hirestfr/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError hirestfrExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfTfr output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/hirestfr/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfTfr.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError icingExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/icing/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError icingExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/icing/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError lightningExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/lightning/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError lightningExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfPoint output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/lightning/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfPoint.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError marinefcstExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/marinefcst/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError marinefcstExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfMessage output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/marinefcst/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfMessage.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError marinemetarExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/marinemetar/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError marinemetarExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfBufr output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/marinemetar/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfBufr.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError marineobsExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/marineobs/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError marineobsExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfBufr output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/marineobs/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfBufr.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError marinewarnExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/marinewarn/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError marinewarnExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfMessage output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/marinewarn/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfMessage.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError marinewatchboxExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/marinewatchbox/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError marinewatchboxExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfAirmet output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/marinewatchbox/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfAirmet.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError modify(com.sxm.sxedl.Wxma.GwsModifyParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doPost("wxma/modify", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError narmrestExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/narmrest/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError narmrestExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/narmrest/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError nccrExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/nccr/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError nccrExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/nccr/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError nexradExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/nexrad/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError nexradExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfEchotop output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/nexrad/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfEchotop.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError nowradExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/nowrad/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError nowradExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/nowrad/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError nswhfcst0hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/nswhfcst0h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError nswhfcst0hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/nswhfcst0h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError nswhfcst12hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/nswhfcst12h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError nswhfcst12hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/nswhfcst12h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError nswhfcst18hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/nswhfcst18h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError nswhfcst18hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/nswhfcst18h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError nswhfcst24hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/nswhfcst24h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError nswhfcst24hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/nswhfcst24h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError nswhfcst3hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/nswhfcst3h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError nswhfcst3hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/nswhfcst3h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError nswhfcst6hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/nswhfcst6h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError nswhfcst6hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/nswhfcst6h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError nswhfcst9hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/nswhfcst9h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError nswhfcst9hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/nswhfcst9h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oconusmetarExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oconusmetar/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oconusmetarExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfMetar output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oconusmetar/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfMetar.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oconustafExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oconustaf/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oconustafExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfTaf output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oconustaf/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfTaf.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswdfcst0hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswdfcst0h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswdfcst0hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswdfcst0h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswdfcst12hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswdfcst12h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswdfcst12hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswdfcst12h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswdfcst18hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswdfcst18h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswdfcst18hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswdfcst18h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswdfcst24hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswdfcst24h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswdfcst24hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswdfcst24h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswdfcst36hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswdfcst36h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswdfcst36hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswdfcst36h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswdfcst3hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswdfcst3h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswdfcst3hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswdfcst3h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswdfcst48hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswdfcst48h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswdfcst48hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswdfcst48h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswdfcst6hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswdfcst6h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswdfcst6hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswdfcst6h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswdfcst9hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswdfcst9h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswdfcst9hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswdfcst9h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswhfcst0hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswhfcst0h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswhfcst0hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswhfcst0h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswhfcst12hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswhfcst12h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswhfcst12hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswhfcst12h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswhfcst18hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswhfcst18h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswhfcst18hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswhfcst18h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswhfcst24hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswhfcst24h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswhfcst24hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswhfcst24h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswhfcst36hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswhfcst36h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswhfcst36hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswhfcst36h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswhfcst3hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswhfcst3h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswhfcst3hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswhfcst3h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswhfcst48hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswhfcst48h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswhfcst48hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswhfcst48h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswhfcst6hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswhfcst6h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswhfcst6hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswhfcst6h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswhfcst9hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswhfcst9h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswhfcst9hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswhfcst9h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswpfcst0hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswpfcst0h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswpfcst0hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswpfcst0h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswpfcst12hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswpfcst12h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswpfcst12hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswpfcst12h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswpfcst18hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswpfcst18h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswpfcst18hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswpfcst18h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswpfcst24hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswpfcst24h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswpfcst24hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswpfcst24h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswpfcst36hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswpfcst36h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswpfcst36hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswpfcst36h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswpfcst3hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswpfcst3h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswpfcst3hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswpfcst3h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswpfcst48hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswpfcst48h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswpfcst48hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswpfcst48h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswpfcst6hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswpfcst6h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswpfcst6hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswpfcst6h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswpfcst9hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswpfcst9h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError oswpfcst9hExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/oswpfcst9h/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError pirepExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/pirep/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError pirepExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfPirep output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/pirep/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfPirep.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError radarcoverageExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/radarcoverage/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError radarcoverageExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfRadarSiteStatus output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/radarcoverage/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfRadarSiteStatus.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError remove(com.sxm.sxedl.Wxma.GwsRemoveParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doPost("wxma/remove", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError request(com.sxm.sxedl.Wxma.GwsRequestParam input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doPost("wxma/request", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError setDebugLevel(com.sxm.sxedl.Wxma.DebugLevel input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doPost("wxma/setDebugLevel", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError spf0hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/spf0h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError spf0hExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/spf0h/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfShapeSFP.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError spf12hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/spf12h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError spf12hExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/spf12h/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfShapeSFP.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError spf24hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/spf24h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError spf24hExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/spf24h/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfShapeSFP.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError spf36hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/spf36h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError spf36hExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/spf36h/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfShapeSFP.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError spf48hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/spf48h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError spf48hExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/spf48h/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfShapeSFP.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError sstExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/sst/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError sstExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/sst/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError sstatlanticExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/sstatlantic/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError sstatlanticExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/sstatlantic/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError sstpacificExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/sstpacific/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError sstpacificExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/sstpacific/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError start(com.sxm.sxedl.Wxma.GwsStartParams input) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doPost("wxma/start", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError stationlistExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/stationlist/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError stationlistExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfStation output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/stationlist/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfStation.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError status(com.sxm.sxedl.Wxma.Status output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/status", input, output, com.sxm.sxedl.Wxma.Status.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError stop() throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        com.sxm.sxedl.CObject output = null;
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doPost("wxma/stop", input, output, com.sxm.sxedl.CObject.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError sttracksExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/sttracks/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError sttracksExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfShapeTST output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/sttracks/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfShapeTST.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError suaconusExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/suaconus/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError suaconusExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfTfr output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/suaconus/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfTfr.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError sv0hExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/sv0h/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError sv0hExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/sv0h/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfShapeSFP.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError tempsaloftExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/tempsaloft/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError tempsaloftExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfGrid output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/tempsaloft/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfGrid.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError tfrExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/tfr/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError tfrExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfTfr output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/tfr/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfTfr.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError twsExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/tws/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError twsExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfMessage output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/tws/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfMessage.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError version(com.sxm.sxedl.Wxma.Version output) throws com.sxm.sxedl.DlException {
        com.sxm.sxedl.CObject input = null;
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/version", input, output, com.sxm.sxedl.Wxma.Version.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError windsExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/winds/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError windsExtractraster(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/winds/extractraster", input, output, com.sxm.sxedl.Binary.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError windsaloftExtract(com.sxm.sxedl.Wxma.GwsExtractParam input, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/windsaloft/extract", input, output, com.sxm.sxedl.Wxma.GwsTileMetadataExtractResult.class));
    }
    @Override
    public com.sxm.sxedl.Wxma.SXMError windsaloftExtractplain(com.sxm.sxedl.Wxma.GwsExtractTileParam input, com.sxm.sxedl.Wxma.GwsTileListOfGrid output) throws com.sxm.sxedl.DlException {
        return com.sxm.sxedl.Wxma.SXMError.fromValue(doGet("wxma/windsaloft/extractplain", input, output, com.sxm.sxedl.Wxma.GwsTileListOfGrid.class));
    }
}
