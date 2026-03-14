/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface FishMap {

    static final String SERVICE_NAME = "fishmap";

    /**
     * Input parameters to extract FishMap metadata or data.
     */
    public static class FishMapExtractParam extends CObject {
        public int productId;
        public String reqName;
        /** Optional */
        public int[] tileUids;
    }

    /**
     * See ::SXMTime.
     */
    public static class Time extends CObject {
        public int day;
        public int hour;
        public int min;
        public int mon;
        public int sec;
        public int year;
    }

    /**
     * See ::SXMResultCode.
     */
    public static enum SXMError {
        SXM_ERR_OK(0),
        SXM_ERR_BUSY(1),
        SXM_ERR_ERROR(2),
        SXM_ERR_FAULT(3),
        SXM_ERR_INVAL(4),
        SXM_ERR_NOENT(5),
        SXM_ERR_NOMEM(6),
        SXM_ERR_PIPE(7),
        SXM_ERR_STATE(8),
        SXM_ERR_THREAD(9),
        SXM_ERR_TIMEOUT(10),
        SXM_ERR_CORRUPT(11),
        SXM_ERR_UNSUPPORTED(12),
        SXM_ERR_RESOURCE(13),
        SXM_ERR_UPDATING(14),
        SXM_ERR_RESET(15),
        SXM_ERR_NO_DB(16),
        SXM_ERR_BAD_DB(17),
        SXM_ERR_NO_LOCS(514),
        SXM_ERR_BAD_LOCS(515),
        SXM_ERR_NO_STATES(516),
        SXM_ERR_BAD_STATES(517),
        SXM_ERR_NO_SUBNOTIFICATION(518),
        SXM_ERR_BAD_CRC(600),
        SXM_ERR_PATHFILE_ERROR(601),
        SXM_ERR_LINK_ESTABLISHED(700),
        SXM_ERR_LINK_PENDING(701),
        SXM_ERR_LINK_LOSS(702),
        SXM_ERR_MOD_TEMP_CRITICAL(703),
        SXM_ERR_MOD_RECONFIGURATION(704),
        SXM_ERR_OTHER(65520),
        SXM_ERR_PARAM(65521);

        private int value;

        private SXMError(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SXMError fromValue(int typeCode) {
            for (SXMError c : SXMError.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * see ::SXMPTSProductType
     */
    public static enum PTSProductType {
        SXM_PTS_CONTOUR_LINE(0),
        SXM_PTS_RECOMMENDATION_AREAS(1);

        private int value;

        private PTSProductType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static PTSProductType fromValue(int typeCode) {
            for (PTSProductType c : PTSProductType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * SXMPoint
     */
    public static class Point extends CObject {
        public double lat;
        public double lon;
    }

    /**
     * SXMMBR
     */
    public static class MBR extends CObject {
        public com.sxm.sxedl.FishMap.Point ll;
        public com.sxm.sxedl.FishMap.Point ur;
    }

    /**
     * see ::SXMPTSExtractHeader
     */
    public static class PTSMetadata extends CObject {
        /** Optional */
        public com.sxm.sxedl.FishMap.Time endTime;
        /** Optional */
        public com.sxm.sxedl.FishMap.SXMError error;
        /** Optional */
        public Integer internalSxeIndex;
        /** Optional */
        public Integer internalSxeSize;
        /** Optional */
        public com.sxm.sxedl.FishMap.Time issueTime;
        /** Optional */
        public Integer productId;
        /** Optional */
        public com.sxm.sxedl.FishMap.PTSProductType productType;
        /** Optional */
        public com.sxm.sxedl.FishMap.Time startTime;
        /** Optional */
        public com.sxm.sxedl.FishMap.MBR tileMbr;
        /** Optional */
        public Integer tileSignature;
        /** Optional */
        public Integer tileUid;
    }

    /**
     * List of tiles headers (only metadata).
     */
    public static class FishMapTilesMetadataExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.FishMap.PTSMetadata[] headers;
    }
    /**
     * Calls ::sxm_fishmap_extract_header
     * @param input Input parameters to extract FishMap metadata or data.
     * @param output List of tiles headers (only metadata).
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.FishMap.SXMError extract(com.sxm.sxedl.FishMap.FishMapExtractParam input, com.sxm.sxedl.FishMap.FishMapTilesMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::SXMPTSContour.
     */
    public static class PTSContour extends CObject {
        /** Optional */
        public com.sxm.sxedl.FishMap.Point[] points;
        /** Optional */
        public Double value;
    }

    /**
     * See ::SXMPTSPolygon.
     */
    public static class PTSPolygon extends CObject {
        /** Optional */
        public com.sxm.sxedl.FishMap.Point[] points;
        /** Optional */
        public Integer recommendation;
    }

    /**
     * Tile header (metadata) and all data. See ::SXMPTSContourData, ::SXMPTSRecommendationData and ::SXMPTSExtractHeader.
     */
    public static class PTSTile extends CObject {
        /** Optional */
        public com.sxm.sxedl.FishMap.PTSContour[] contours;
        /** Optional */
        public com.sxm.sxedl.FishMap.SXMError error;
        /** Optional */
        public com.sxm.sxedl.FishMap.PTSMetadata header;
        /** Optional */
        public com.sxm.sxedl.FishMap.PTSPolygon[] recommendations;
    }

    /**
     * List of tiles (including all data).
     */
    public static class FishMapTilesExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.FishMap.PTSTile[] tiles;
    }
    /**
     * Calls ::sxm_fishmap_extract_data and ::sxm_fishmap_extract_header and ::sxm_fishmap_extract_information
     * @param input Input parameters to extract FishMap metadata or data.
     * @param output List of tiles (including all data).
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.FishMap.SXMError extractData(com.sxm.sxedl.FishMap.FishMapExtractParam input, com.sxm.sxedl.FishMap.FishMapTilesExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Input parameters to extract product info.
     */
    public static class FishMapExtractInfoParam extends CObject {
        public int productId;
        public String reqName;
    }

    /**
     * see ::SXMPTSInformationOfExtract
     */
    public static class PTSProductInfo extends CObject {
        /** Optional */
        public Integer extractCount;
        /** Optional */
        public Integer productId;
        /** Optional */
        public com.sxm.sxedl.FishMap.PTSProductType productType;
    }
    /**
     * Calls ::sxm_fishmap_extract_information
     * @param input Input parameters to extract product info.
     * @param output see ::SXMPTSInformationOfExtract
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.FishMap.SXMError extractInfo(com.sxm.sxedl.FishMap.FishMapExtractInfoParam input, com.sxm.sxedl.FishMap.PTSProductInfo output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Input parameters to extract retransmission time.
     */
    public static class FishMapExtractRetransmissionTimeParam extends CObject {
        public int productId;
    }

    /**
     * 
     */
    public static class FishMapRetransmissionTimeUpdate extends CObject {
        /** Optional */
        public Integer productId;
        /** Optional */
        public com.sxm.sxedl.FishMap.Time timestamp;
    }
    /**
     * Calls ::sxm_fishmap_extract_retransmission_time
     * @param input Input parameters to extract retransmission time.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.FishMap.SXMError extractRetransmissionTime(com.sxm.sxedl.FishMap.FishMapExtractRetransmissionTimeParam input, com.sxm.sxedl.FishMap.FishMapRetransmissionTimeUpdate output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_fishmap_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.FishMap.SXMError getDebugLevel(com.sxm.sxedl.FishMap.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Input parameters to get current list of FishMap products for the specified product type.
     */
    public static class FishMapGetProductsParam extends CObject {
        /** Optional */
        public com.sxm.sxedl.FishMap.PTSProductType productType;
    }

    /**
     * Lists of currently received products by product types. See ::SXMPTSPset.
     */
    public static class PTSProducts extends CObject {
        /** Optional */
        public int[] contourProductIds;
        /** Optional */
        public int[] recommendationProductIds;
    }
    /**
     * Calls ::sxm_fishmap_get_products
     * @param input Input parameters to get current list of FishMap products for the specified product type.
     * @param output Lists of currently received products by product types. See ::SXMPTSPset.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.FishMap.SXMError getProducts(com.sxm.sxedl.FishMap.FishMapGetProductsParam input, com.sxm.sxedl.FishMap.PTSProducts output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Input parameters to get FishMap products descriptions with or without content.
     */
    public static class FishMapGetProductsDescsParam extends CObject {
        /** Optional */
        public Boolean extractContent;
        public com.sxm.sxedl.FishMap.PTSProducts products;
    }

    /**
     * Range and step of contour product values. See ::SXMPTSProductContourDescription::value_xxx.
     */
    public static class PTSContourValueDesc extends CObject {
        /** Optional */
        public Integer max;
        /** Optional */
        public Integer min;
        /** Optional */
        public String unitName;
    }

    /**
     * Description of contour type product with contour value description. See ::SXMPTSProductContourDescription.
     */
    public static class PTSContourProductDesc extends CObject {
        /** Optional */
        public Integer productId;
        /** Optional */
        public String productName;
        /** Optional */
        public Integer productSignature;
        /** Optional */
        public String productText;
        /** Optional */
        public com.sxm.sxedl.FishMap.PTSProductType productType;
        /** Optional */
        public com.sxm.sxedl.FishMap.PTSContourValueDesc value;
    }

    /**
     * See ::SXMPTSRecommendation.
     */
    public static class PTSRecommendation extends CObject {
        /** Optional */
        public String name;
        /** Optional */
        public String text;
    }

    /**
     * Description of recommendation type product with list of recommendations. See ::SXMPTSProductRecommendationDescription.
     */
    public static class PTSRecommendationProductDesc extends CObject {
        /** Optional */
        public com.sxm.sxedl.FishMap.SXMError error;
        /** Optional */
        public Integer productId;
        /** Optional */
        public String productName;
        /** Optional */
        public Integer productSignature;
        /** Optional */
        public String productText;
        /** Optional */
        public com.sxm.sxedl.FishMap.PTSProductType productType;
        /** Optional */
        public com.sxm.sxedl.FishMap.PTSRecommendation[] recommendations;
    }

    /**
     * Lists of products descriptions by product types.
     */
    public static class FishMapProductsDescsExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.FishMap.PTSContourProductDesc[] contourDescs;
        /** Optional */
        public com.sxm.sxedl.FishMap.PTSRecommendationProductDesc[] recommendationDescs;
    }
    /**
     * Calls ::sxm_fishmap_get_contour_products_descriptions, ::sxm_fishmap_get_recommendation_products_descriptions and ::sxm_fishmap_get_recommendation_products_descriptions_content
     * @param input Input parameters to get FishMap products descriptions with or without content.
     * @param output Lists of products descriptions by product types.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.FishMap.SXMError getProductsDescriptions(com.sxm.sxedl.FishMap.FishMapGetProductsDescsParam input, com.sxm.sxedl.FishMap.FishMapProductsDescsExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Input parameters to modify existing FishMap request.
     */
    public static class FishMapModifyParam extends CObject {
        /** Optional */
        public com.sxm.sxedl.FishMap.MBR mbr;
        /** Optional */
        public com.sxm.sxedl.FishMap.PTSProducts products;
        public String reqName;
    }
    /**
     * Calls ::sxm_fishmap_modify
     * @param input Input parameters to modify existing FishMap request.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.FishMap.SXMError modify(com.sxm.sxedl.FishMap.FishMapModifyParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Input parameters to remove existing FishMap request.
     */
    public static class FishMapRemoveParam extends CObject {
        public String reqName;
    }
    /**
     * Calls ::sxm_fishmap_remove
     * @param input Input parameters to remove existing FishMap request.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.FishMap.SXMError remove(com.sxm.sxedl.FishMap.FishMapRemoveParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Input parameters to create FishMap request.
     */
    public static class FishMapRequestParam extends CObject {
        public com.sxm.sxedl.FishMap.MBR mbr;
        public com.sxm.sxedl.FishMap.PTSProducts products;
        public String reqName;
    }
    /**
     * Calls ::sxm_fishmap_request
     * @param input Input parameters to create FishMap request.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.FishMap.SXMError request(com.sxm.sxedl.FishMap.FishMapRequestParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_fishmap_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.FishMap.SXMError setDebugLevel(com.sxm.sxedl.FishMap.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * FishMap data service start params
     */
    public static class FishMapStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
        public boolean isCFileUsed;
    }
    /**
     * Calls ::sxm_fishmap_start
     * @param input FishMap data service start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.FishMap.SXMError start(com.sxm.sxedl.FishMap.FishMapStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static enum ServiceStatus {
        SXM_SERVICE_OK(0),
        SXM_SERVICE_STOPPED(1),
        SXM_SERVICE_STOPPING(2);

        private int value;

        private ServiceStatus(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ServiceStatus fromValue(int typeCode) {
            for (ServiceStatus c : ServiceStatus.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum ServiceSubStatus {
        SXM_SUBS_NONE(0),
        SXM_SUBS_PARTIAL(1),
        SXM_SUBS_FULL(2),
        SXM_SUBS_UNKNOWN(3);

        private int value;

        private ServiceSubStatus(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ServiceSubStatus fromValue(int typeCode) {
            for (ServiceSubStatus c : ServiceSubStatus.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class Status extends CObject {
        /** Optional */
        public com.sxm.sxedl.FishMap.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.FishMap.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_fishmap_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.FishMap.SXMError status(com.sxm.sxedl.FishMap.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_fishmap_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.FishMap.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_fishmap_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.FishMap.SXMError version(com.sxm.sxedl.FishMap.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class FishMapDataEvent extends CObject {
        /** Optional */
        public com.sxm.sxedl.FishMap.PTSProductInfo productInfo;
        /** Optional */
        public String reqName;
    }

    /**
     * See ::sxm_fishmap_request callback and ::sxm_fishmap_extract_information.
     */
    public static class EvtDsFishmapData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.fishmap.data";
        @Override
        public String getName() { return NAME; }

        public static class Data extends FishMapDataEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * Updated list of FishMap products of the specified type.
     */
    public static class FishMapProductsUpdate extends CObject {
        /** Optional */
        public com.sxm.sxedl.FishMap.PTSProductType productType;
    }

    /**
     * See ::sxm_fishmap_start callback (type = ::SXM_CALLBACK_PTS_PRODUCTS_UPDATE)
     */
    public static class EvtDsFishmapProductsUpdate implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.fishmap.products.update";
        @Override
        public String getName() { return NAME; }

        public static class Data extends FishMapProductsUpdate {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * See ::sxm_fishmap_request_retransmission_time callback
     */
    public static class EvtDsFishmapRetransmissionTime implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.fishmap.retransmission.time";
        @Override
        public String getName() { return NAME; }

        public static class Data extends FishMapRetransmissionTimeUpdate {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static class DsStatusEvent extends CObject {
        /** Optional */
        public Integer param;
        /** Optional */
        public Integer type;
    }

    /**
     * See ::sxm_fishmap_start callback (except for type = ::SXM_CALLBACK_PTS_PRODUCTS_UPDATE).
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsFishmapStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.fishmap.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsFishmapData.class,
        EvtDsFishmapProductsUpdate.class,
        EvtDsFishmapRetransmissionTime.class,
        EvtDsFishmapStatus.class
    };
}
