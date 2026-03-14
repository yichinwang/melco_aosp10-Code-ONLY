/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Wxagw {

    static final String SERVICE_NAME = "wxagw";

    /**
     * 
     */
    public static class GwsExtractParam extends CObject {
        public String name;
    }

    /**
     * 
     */
    public static enum GwsProductId {
        GWS_PROD_ID_NARM_CORE(1),
        GWS_PROD_ID_LIGHTNING(2),
        GWS_PROD_ID_CONUS_METAR(3),
        GWS_PROD_ID_CONUS_TAF(4),
        GWS_PROD_ID_SEA_SURFACE_TEMPERATURE(5),
        GWS_PROD_ID_CLOUD_TOP_IMAGE(6),
        GWS_PROD_ID_NEXRAD(7),
        GWS_PROD_ID_AIRMET(8),
        GWS_PROD_ID_NARM_REST(10),
        GWS_PROD_ID_GTG(11),
        GWS_PROD_ID_TFR(12),
        GWS_PROD_ID_CITY_FCST(14),
        GWS_PROD_ID_HIRES_TFR(15),
        GWS_PROD_ID_MARINE_METAR(16),
        GWS_PROD_ID_MARINE_OBS(17),
        GWS_PROD_ID_MARINE_FCST(18),
        GWS_PROD_ID_MARINE_WARN(19),
        GWS_PROD_ID_TWS(20),
        GWS_PROD_ID_RADAR_COVERAGE(21),
        GWS_PROD_ID_MARINE_WATCHBOX(22),
        GWS_PROD_ID_ECHO_TOP(27),
        GWS_PROD_ID_CANADA_MARINE(28),
        GWS_PROD_ID_OCONUS_METAR(29),
        GWS_PROD_ID_OCONUS_TAF(30),
        GWS_PROD_ID_SST_HIRES_ATLANTIC(31),
        GWS_PROD_ID_SST_HIRES_PACIFIC(32),
        GWS_PROD_ID_PIREP(33),
        GWS_PROD_ID_STATION_LIST(34),
        GWS_PROD_ID_ICING(36),
        GWS_PROD_ID_FREEZING_0H(38),
        GWS_PROD_ID_SV_0H(43),
        GWS_PROD_ID_SFP_0H(48),
        GWS_PROD_ID_SFP_12H(49),
        GWS_PROD_ID_SFP_24H(50),
        GWS_PROD_ID_SFP_36H(51),
        GWS_PROD_ID_SFP_48H(52),
        GWS_PROD_ID_FW_HIRES_0H(56),
        GWS_PROD_ID_FW_HIRES_3H(57),
        GWS_PROD_ID_FW_HIRES_6H(58),
        GWS_PROD_ID_FW_HIRES_9H(59),
        GWS_PROD_ID_FW_HIRES_12H(60),
        GWS_PROD_ID_FW_HIRES_18H(61),
        GWS_PROD_ID_FW_HIRES_24H(62),
        GWS_PROD_ID_TST(64),
        GWS_PROD_ID_GLWH_FCST_0H(66),
        GWS_PROD_ID_GLWH_FCST_3H(67),
        GWS_PROD_ID_GLWH_FCST_6H(68),
        GWS_PROD_ID_GLWH_FCST_9H(69),
        GWS_PROD_ID_GLWH_FCST_12H(70),
        GWS_PROD_ID_GLWH_FCST_18H(71),
        GWS_PROD_ID_GLWH_FCST_24H(72),
        GWS_PROD_ID_GLWP_FCST_0H(73),
        GWS_PROD_ID_GLWP_FCST_3H(74),
        GWS_PROD_ID_GLWP_FCST_6H(75),
        GWS_PROD_ID_GLWP_FCST_9H(76),
        GWS_PROD_ID_GLWP_FCST_12H(77),
        GWS_PROD_ID_GLWP_FCST_18H(78),
        GWS_PROD_ID_GLWP_FCST_24H(79),
        GWS_PROD_ID_GLWD_FCST_0H(80),
        GWS_PROD_ID_GLWD_FCST_3H(81),
        GWS_PROD_ID_GLWD_FCST_6H(82),
        GWS_PROD_ID_GLWD_FCST_9H(83),
        GWS_PROD_ID_GLWD_FCST_12H(84),
        GWS_PROD_ID_GLWD_FCST_18H(85),
        GWS_PROD_ID_GLWD_FCST_24H(86),
        GWS_PROD_ID_NSWH_FCST_0H(88),
        GWS_PROD_ID_NSWH_FCST_3H(89),
        GWS_PROD_ID_NSWH_FCST_6H(90),
        GWS_PROD_ID_NSWH_FCST_9H(91),
        GWS_PROD_ID_NSWH_FCST_12H(92),
        GWS_PROD_ID_NSWH_FCST_18H(93),
        GWS_PROD_ID_NSWH_FCST_24H(94),
        GWS_PROD_ID_ESA(95),
        GWS_PROD_ID_WINDS_ALOFT(96),
        GWS_PROD_ID_TEMPS_ALOFT(97),
        GWS_PROD_ID_OSWH_FCST_0H(99),
        GWS_PROD_ID_OSWH_FCST_3H(100),
        GWS_PROD_ID_OSWH_FCST_6H(101),
        GWS_PROD_ID_OSWH_FCST_9H(102),
        GWS_PROD_ID_OSWH_FCST_12H(103),
        GWS_PROD_ID_OSWH_FCST_18H(104),
        GWS_PROD_ID_OSWH_FCST_24H(105),
        GWS_PROD_ID_OSWH_FCST_36H(106),
        GWS_PROD_ID_OSWH_FCST_48H(107),
        GWS_PROD_ID_OSWP_FCST_0H(108),
        GWS_PROD_ID_OSWP_FCST_3H(109),
        GWS_PROD_ID_OSWP_FCST_6H(110),
        GWS_PROD_ID_OSWP_FCST_9H(111),
        GWS_PROD_ID_OSWP_FCST_12H(112),
        GWS_PROD_ID_OSWP_FCST_18H(113),
        GWS_PROD_ID_OSWP_FCST_24H(114),
        GWS_PROD_ID_OSWP_FCST_36H(115),
        GWS_PROD_ID_OSWP_FCST_48H(116),
        GWS_PROD_ID_OSWD_FCST_0H(117),
        GWS_PROD_ID_OSWD_FCST_3H(118),
        GWS_PROD_ID_OSWD_FCST_6H(119),
        GWS_PROD_ID_OSWD_FCST_9H(120),
        GWS_PROD_ID_OSWD_FCST_12H(121),
        GWS_PROD_ID_OSWD_FCST_18H(122),
        GWS_PROD_ID_OSWD_FCST_24H(123),
        GWS_PROD_ID_OSWD_FCST_36H(124),
        GWS_PROD_ID_OSWD_FCST_48H(125),
        GWS_PROD_ID_FW_LORES_COMP_0H(130),
        GWS_PROD_ID_FW_LORES_0H(131),
        GWS_PROD_ID_FW_LORES_3H(132),
        GWS_PROD_ID_FW_LORES_6H(133),
        GWS_PROD_ID_FW_LORES_9H(134),
        GWS_PROD_ID_FW_LORES_12H(135),
        GWS_PROD_ID_FW_LORES_18H(136),
        GWS_PROD_ID_FW_LORES_24H(137),
        GWS_PROD_ID_FW_LORES_36H(138),
        GWS_PROD_ID_FW_LORES_48H(139),
        GWS_PROD_ID_HFR_BREF_CONUS(142),
        GWS_PROD_ID_HFR_BREF_OCONUS(143),
        GWS_PROD_ID_CR_CORE(144),
        GWS_PROD_ID_AIRMET_CANADA(145),
        GWS_PROD_ID_AIRMET_MEXICO(146),
        GWS_PROD_ID_CWA_CONUS(147),
        GWS_PROD_ID_FR_CREF_30(148),
        GWS_PROD_ID_FR_BREF_180_CORE(149),
        GWS_PROD_ID_FR_BREF_180_NON_CORE(150),
        GWS_PROD_ID_SUA_CONUS(152),
        GWS_PROD_ID_ENHANCED_CLOUD(155);

        private int value;

        private GwsProductId(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GwsProductId fromValue(int typeCode) {
            for (GwsProductId c : GwsProductId.values()) {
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
        public com.sxm.sxedl.Wxagw.Point ll;
        public com.sxm.sxedl.Wxagw.Point ur;
    }

    /**
     * 
     */
    public static enum ProductType {
        PRODUCT_TYPE_OTHER(0),
        PRODUCT_TYPE_RASTER(1);

        private int value;

        private ProductType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ProductType fromValue(int typeCode) {
            for (ProductType c : ProductType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class GwsHeader extends CObject {
        /** Optional */
        public Boolean cropped;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsProductId id;
        /** Optional */
        public Integer issue;
        /** Optional */
        public com.sxm.sxedl.Wxagw.MBR mbr;
        /** Optional */
        public Integer tile_count;
        /** Optional */
        public Integer tile_index;
        /** Optional */
        public com.sxm.sxedl.Wxagw.ProductType type;
        /** Optional */
        public Integer valid;
    }

    /**
     * 
     */
    public static class GwsRaster extends CObject {
        /** Optional */
        public Integer depth;
        /** Optional */
        public Integer ncols;
        /** Optional */
        public Integer nrows;
        /** Optional */
        public int[] off;
        /** Optional */
        public Integer planes;
        /** Optional */
        public int[] prec;
        /** Optional */
        public Integer size;
    }

    /**
     * 
     */
    public static class GwsTileMetadata extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsHeader header;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsRaster raster;
        /** Optional */
        public String url;
    }

    /**
     * 
     */
    public static class GwsTileMetadataExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsTileMetadata[] data;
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
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError airmetExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GwsExtractTileParam extends CObject {
        /** Optional */
        public Boolean extractRasterRawDataWithoutCropping;
        public int issue;
        public String name;
        public int tileID;
    }

    /**
     * 
     */
    public static enum AirmetSubType {
        SURFACE_TURBULENCE(0),
        ALOFT_TURBULENCE(1),
        ICING(2),
        MOUNTAIN_OBSCURATION(3),
        IFR(4),
        HIGH_SURFACE_WINDS(5),
        UNKNOWN(255);

        private int value;

        private AirmetSubType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static AirmetSubType fromValue(int typeCode) {
            for (AirmetSubType c : AirmetSubType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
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
     * See ::SXMWxAdvisories and ::SXMWxAirmet.
     */
    public static class GwsWarningBulletins extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.Time end;
        /** Optional */
        public String id;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Time issue;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Point[] points;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Time start;
        /** Optional */
        public String text;
    }

    /**
     * 
     */
    public static class GwsAirmet extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.AirmetSubType sub_type;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsWarningBulletins wb;
    }

    /**
     * 
     */
    public static enum SigmetSubType {
        CONVECTIVE(0),
        SURFACE_TURBULENCE(1),
        ICING(2),
        VISIBILITY(3),
        VOLCANIC_ERUPTION(4),
        ALOFT_TURBULENCE(5),
        UNKNOWN(255);

        private int value;

        private SigmetSubType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SigmetSubType fromValue(int typeCode) {
            for (SigmetSubType c : SigmetSubType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class GwsSigmet extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.SigmetSubType sub_type;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsWarningBulletins wb;
    }

    /**
     * 
     */
    public static enum WatchboxSubType {
        THUNDERSTORM(0),
        TORNADO(1),
        UNKNOWN(255);

        private int value;

        private WatchboxSubType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static WatchboxSubType fromValue(int typeCode) {
            for (WatchboxSubType c : WatchboxSubType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class GwsWatchbox extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.WatchboxSubType sub_type;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsWarningBulletins wb;
    }

    /**
     * 
     */
    public static class GwsWarningBulletinsArray extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsAirmet[] airmets;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsSigmet[] sigmets;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsWatchbox[] watchboxes;
    }

    /**
     * 
     */
    public static class GwsTileListOfAirmet extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsWarningBulletinsArray lines;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsWarningBulletinsArray points;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsWarningBulletinsArray polygons;
    }
    /**
     * list of AIRMETs/SIGMETs for CONUS
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError airmetExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfAirmet output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError airmetcanadaExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * list of AIRMETs/SIGMETs for Canada
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError airmetcanadaExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfAirmet output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError airmetmexicoExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * list of AIRMETs/SIGMETs for Mexico
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError airmetmexicoExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfAirmet output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError canadamarineExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum CanMsgBulletinType {
        TYPE_SPACE(32),
        TYPE_A(65),
        TYPE_F(70),
        TYPE_N(78),
        TYPE_O(79),
        TYPE_S(83),
        TYPE_W(87),
        TYPE_Y(89);

        private int value;

        private CanMsgBulletinType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static CanMsgBulletinType fromValue(int typeCode) {
            for (CanMsgBulletinType c : CanMsgBulletinType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class GwsCanMessage extends CObject {
        /** Optional */
        public String code;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Time end;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Time start;
        /** Optional */
        public String text;
        /** Optional */
        public com.sxm.sxedl.Wxagw.CanMsgBulletinType type;
        /** Optional */
        public String[] zones;
    }

    /**
     * 
     */
    public static class GwsTileListOfCanMessage extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsCanMessage[] messages;
    }
    /**
     * list of CanMessage for Canadian Marine Text
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError canadamarineExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfCanMessage output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError cityfcstExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GwsCity extends CObject {
        /** Optional */
        public String name;
        /** Optional */
        public String phrase1;
        /** Optional */
        public String phrase2;
        /** Optional */
        public String phrase3;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Point point;
        /** Optional */
        public String time1;
        /** Optional */
        public String time2;
        /** Optional */
        public String time3;
    }

    /**
     * 
     */
    public static class GwsTileListOfCity extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsCity[] cities;
    }
    /**
     * city forecast
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError cityfcstExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfCity output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Cloud Top Image
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError cloudtopExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError cloudtopExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Enhanced Cloud Top Image
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError cloudtopenhancedExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError cloudtopenhancedExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum GwsType {
        GWS_MARINE_AVIATION(0),
        GWS_MARINE(1),
        GWS_AVIATION(2),
        GWS_AUTOMOTIVE(3);

        private int value;

        private GwsType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GwsType fromValue(int typeCode) {
            for (GwsType c : GwsType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class GwsProduct extends CObject {
        public String desc;
        public com.sxm.sxedl.Wxagw.GwsProductId id;
        public boolean raster;
        public String shortName;
    }

    /**
     * 
     */
    public static class GwsConfig extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsType gwsType;
        public com.sxm.sxedl.Wxagw.GwsProduct[] prodList;
    }
    /**
     * Returns list of valid products
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError config(com.sxm.sxedl.Wxagw.GwsConfig output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError conusmetarExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Flight Rules.
     */
    public static enum GwsFlightRules {
        GWS_FLIGHT_RULES_UNKNOWN(0),
        GWS_FLIGHT_RULES_VFR(1),
        GWS_FLIGHT_RULES_MVFR(2),
        GWS_FLIGHT_RULES_IFR(3),
        GWS_FLIGHT_RULES_LIFR(4),
        GWS_FLIGHT_RULES_LESS_THAN_CAT1(5),
        GWS_FLIGHT_RULES_ERROR(6);

        private int value;

        private GwsFlightRules(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GwsFlightRules fromValue(int typeCode) {
            for (GwsFlightRules c : GwsFlightRules.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * Worst weather phenomena class.
     */
    public static enum GwsWorstWeather {
        GWS_WORST_WEATHER_NONE(0),
        GWS_WORST_WEATHER_LIQUID_PRECIP(1),
        GWS_WORST_WEATHER_SOLID_PRECIP(2),
        GWS_WORST_WEATHER_HAZARDOUS(3);

        private int value;

        private GwsWorstWeather(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GwsWorstWeather fromValue(int typeCode) {
            for (GwsWorstWeather c : GwsWorstWeather.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class GwsWeatherFlags extends CObject {
        /** Optional */
        public Boolean obscurations;
        /** Optional */
        public Integer windDir;
        /** Optional */
        public Integer windSpeed;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsWorstWeather worstWeather;
    }

    /**
     * 
     */
    public static class GwsGraphicalWeatherReport extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsFlightRules flightRules;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsWeatherFlags weather;
    }

    /**
     * See SXMWxMetar.
     */
    public static class GwsMetar extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsGraphicalWeatherReport graphicalReport;
        /** Optional */
        public String icao;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Time issueTime;
        /** Optional */
        public String metar;
    }

    /**
     * 
     */
    public static class GwsTileListOfMetar extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsMetar[] metars;
    }
    /**
     * list of metar
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError conusmetarExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfMetar output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError conustafExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GwsTafCondition extends CObject {
        /** Optional */
        public Integer end;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsGraphicalWeatherReport graphicalReport;
        /** Optional */
        public Integer start;
    }

    /**
     * See SXMWxTaf
     */
    public static class GwsTaf extends CObject {
        /** Optional */
        public String icao;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Time issueTime;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsTafCondition[] prevailingConditions;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsTafCondition[] probabilityConditions;
        /** Optional */
        public String taf;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsTafCondition[] temporaryConditions;
    }

    /**
     * 
     */
    public static class GwsTileListOfTaf extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsTaf[] tafs;
    }
    /**
     * list of taf
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError conustafExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfTaf output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError cwaconusExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GwsTileListOfAdvisories extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsWarningBulletins[] polygons;
    }
    /**
     * list of Advisories for CONUS
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError cwaconusExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfAdvisories output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Echo Top
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError echotopExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError echotopExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError esaExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Storm attribute object. See ::SXMWxStorm.
     */
    public static class GwsStorm extends CObject {
        /** Optional */
        public Integer echotop;
        /** Optional */
        public Integer g2gShear;
        /** Optional */
        public Integer heading;
        /** Optional */
        public Integer hour;
        /** Optional */
        public String icao;
        /** Optional */
        public String id;
        /** Optional */
        public Boolean isHailPositive;
        /** Optional */
        public Boolean isHailProbable;
        /** Optional */
        public Boolean isMesocyclonic;
        /** Optional */
        public Boolean isTornadicDebrisSignature;
        /** Optional */
        public Boolean isTornadicVortexSignature;
        /** Optional */
        public Integer maxDbz;
        /** Optional */
        public Integer maxHailSize;
        /** Optional */
        public Integer min;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Point point;
        /** Optional */
        public Integer speed;
        /** Optional */
        public Integer startHour;
        /** Optional */
        public Integer startMin;
        /** Optional */
        public Integer vil;
        /** Optional */
        public Integer vilDensity;
    }

    /**
     * List of storm attribute objects.
     */
    public static class GwsTileListOfStorm extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsStorm[] storms;
    }
    /**
     * list of storm objects for Enhanced Storm Attributes
     * @param output List of storm attribute objects.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError esaExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfStorm output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GwsExtractProductHeaderParam extends CObject {
        public String name;
        public int tile;
    }

    /**
     * See SXMWxmaProductHeader/SXMWxagwProductHeader.
     */
    public static class GwsProductHeader extends CObject {
        /** Optional */
        public Integer datalength;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsHeader header;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsRaster raster;
    }
    /**
     * Calls ::sxm_wxagw_get_header
     * @param output See SXMWxmaProductHeader/SXMWxagwProductHeader.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError extract(com.sxm.sxedl.Wxagw.GwsExtractProductHeaderParam input, com.sxm.sxedl.Wxagw.GwsProductHeader output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GwsExtractRawDataParam extends CObject {
        public int issue;
        public String name;
        public int tile;
    }
    /**
     * Calls ::sxm_wxagw_extract_data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError extractData(com.sxm.sxedl.Wxagw.GwsExtractRawDataParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * precipitation intensity data for Forecast Radar (Base REFlectivity) t+180 NARM Core Tiles
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError frbref180coreExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError frbref180coreExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * precipitation intensity data for Forecast Radar (Base REFlectivity) t+180 NARM Additional Tiles
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError frbref180noncoreExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError frbref180noncoreExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * precipitation intensity data for Forecast Radar (Composite REFlectivity) t+30
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError frcref30Extract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError frcref30Extractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError freezing0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Freezing Level Contour Shape
     */
    public static class GwsShapeFreezing extends CObject {
        /** Optional */
        public Integer height;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Point[] points;
    }

    /**
     * 
     */
    public static class GwsShapeFront extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.Point[] points;
        /** Optional */
        public Integer type;
    }

    /**
     * 
     */
    public static class GwsShapeIsobar extends CObject {
        /** Optional */
        public Integer millibar;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Point[] points;
    }

    /**
     * 
     */
    public static enum PressureType {
        PRESSURE_TYPE_UNKNOWN(0),
        PRESSURE_TYPE_HIGH(1),
        PRESSURE_TYPE_LOW(2);

        private int value;

        private PressureType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static PressureType fromValue(int typeCode) {
            for (PressureType c : PressureType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class GwsShapePressureCenter extends CObject {
        /** Optional */
        public Integer millibar;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Point point;
        /** Optional */
        public com.sxm.sxedl.Wxagw.PressureType type;
    }

    /**
     * Visibility Level Contour Shape
     */
    public static class GwsShapeVisibility extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.Point[] points;
        /** Optional */
        public Integer visibility;
    }

    /**
     * 
     */
    public static class GwsTileListOfShapeSFP extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsShapeFreezing[] freezing;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsShapeFront[] fronts;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsShapeIsobar[] isobars;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsShapePressureCenter[] pressure_centers;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsShapeVisibility[] visibility;
    }
    /**
     * list of shapes (freezing) for Freezing Level 0 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError freezing0hExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * wind speed and direction data for Hi Res Forecast Winds - 0 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwhires0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwhires0hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * wind speed and direction data for Hi Res Forecast Winds - 12 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwhires12hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwhires12hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * wind speed and direction data for Hi Res Forecast Winds - 18 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwhires18hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwhires18hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * wind speed and direction data for Hi Res Forecast Winds - 24 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwhires24hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwhires24hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * wind speed and direction data for Hi Res Forecast Winds - 3 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwhires3hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwhires3hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * wind speed and direction data for Hi Res Forecast Winds - 6 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwhires6hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwhires6hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * wind speed and direction data for Hi Res Forecast Winds - 9 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwhires9hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwhires9hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * wind speed and direction data for Forecast Winds - 0 hr low res
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwlores0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwlores0hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * wind speed and direction data for Forecast Winds - 12 hr low res
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwlores12hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwlores12hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * wind speed and direction data for Forecast Winds - 18 hr low res
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwlores18hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwlores18hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * wind speed and direction data for Forecast Winds - 24 hr low res
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwlores24hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwlores24hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * wind speed and direction data for Forecast Winds - 36 hr low res
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwlores36hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwlores36hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * wind speed and direction data for Forecast Winds - 3 hr low res
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwlores3hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwlores3hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * wind speed and direction data for Forecast Winds - 48 hr low res
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwlores48hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwlores48hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * wind speed and direction data for Forecast Winds - 6 hr low res
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwlores6hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwlores6hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * wind speed and direction data for Forecast Winds - 9 hr low res
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwlores9hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError fwlores9hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_wxagw_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError getDebugLevel(com.sxm.sxedl.Wxagw.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::SXMWxmaTierStatusValues
     */
    public static enum GwsTierStatus {
        SXM_WXMA_TIER_UNKNOWN(0),
        SXM_WXMA_TIER_DISABLED(1),
        SXM_WXMA_TIER_ENABLED(2);

        private int value;

        private GwsTierStatus(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GwsTierStatus fromValue(int typeCode) {
            for (GwsTierStatus c : GwsTierStatus.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::SxmWxmaTier
     */
    public static enum GwsTierType {
        SXM_WXMA_MARINE_TIER_A(0),
        SXM_WXMA_MARINE_TIER_B(1),
        SXM_WXMA_MARINE_TIER_C(2),
        SXM_WXMA_AVIATION_TIER_A(3),
        SXM_WXMA_AVIATION_TIER_B(4),
        SXM_WXMA_AVIATION_TIER_C(5);

        private int value;

        private GwsTierType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GwsTierType fromValue(int typeCode) {
            for (GwsTierType c : GwsTierType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * See ::SXMWxmaTierStatus
     */
    public static class GwsTier extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsTierStatus status;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsTierType type;
    }

    /**
     * See ::SXMWxmaTierStatus
     */
    public static class GwsTiers extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsTier[] tiers;
    }
    /**
     * Method is unsupported by wxagw data service.
     * @param output See ::SXMWxmaTierStatus
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError getTiersStatus(com.sxm.sxedl.Wxagw.GwsTiers output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * direction data for Great Lake Forecast Wave - 0 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst0hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * direction data for Great Lake Forecast Wave - 12 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst12hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst12hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * direction data for Great Lake Forecast Wave - 18 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst18hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst18hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * direction data for Great Lake Forecast Wave - 24 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst24hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst24hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * direction data for Great Lake Forecast Wave - 3 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst3hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst3hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * direction data for Great Lake Forecast Wave - 6 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst6hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst6hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * direction data for Great Lake Forecast Wave - 9 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst9hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwdfcst9hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Great Lake Forecast Wave - 0 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst0hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Great Lake Forecast Wave - 12 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst12hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst12hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Great Lake Forecast Wave - 18 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst18hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst18hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Great Lake Forecast Wave - 24 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst24hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst24hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Great Lake Forecast Wave - 3 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst3hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst3hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Great Lake Forecast Wave - 6 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst6hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst6hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Great Lake Forecast Wave - 9 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst9hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwhfcst9hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * period data for Great Lake Forecast Wave - 0 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst0hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * period data for Great Lake Forecast Wave - 12 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst12hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst12hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * period data for Great Lake Forecast Wave - 18 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst18hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst18hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * period data for Great Lake Forecast Wave - 24 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst24hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst24hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * period data for Great Lake Forecast Wave - 3 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst3hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst3hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * period data for Great Lake Forecast Wave - 6 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst6hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst6hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * period data for Great Lake Forecast Wave - 9 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst9hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError glwpfcst9hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Graphical Turbulence Guidance(GTG): Turbulence Severity
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError gtgExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError gtgExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * precipitation intensity data for High-Frequency Radar (Base REFlectivity, CONUS)
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError hfrbrefconusExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError hfrbrefconusExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * precipitation intensity data for High-Frequency Radar (Base REFlectivity, Non-CONUS)
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError hfrbrefoconusExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError hfrbrefoconusExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError hirestfrExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Temporary Flight Restrictions (TFR) region altitude datum.
     */
    public static enum GwsTfrAltitudeDatum {
        GWS_TFR_ALTDATUM_AGL(1),
        GWS_TFR_ALTDATUM_AMSL(2),
        GWS_TFR_ALTDATUM_UNKNOWN(3);

        private int value;

        private GwsTfrAltitudeDatum(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GwsTfrAltitudeDatum fromValue(int typeCode) {
            for (GwsTfrAltitudeDatum c : GwsTfrAltitudeDatum.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * Temporary Flight Restrictions (TFR) region shape type.
     */
    public static enum GwsTfrRegionShape {
        GWS_TFR_REG_SHAPE_RADIUS(1),
        GWS_TFR_REG_SHAPE_POLYGON(2),
        GWS_TFR_REG_SHAPE_MULTIPOINT(3),
        GWS_TFR_REG_SHAPE_PENDING(4);

        private int value;

        private GwsTfrRegionShape(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GwsTfrRegionShape fromValue(int typeCode) {
            for (GwsTfrRegionShape c : GwsTfrRegionShape.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * Temporary Flight Restrictions (TFR) time range object. See ::SXMWxTfr::times.
     */
    public static class GwsTfrTimeRange extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.Time end;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Time start;
    }

    /**
     * Temporary Flight Restrictions (TFR) region object. See ::SXMWxTfr::region.
     */
    public static class GwsTfrRegion extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsTfrAltitudeDatum datum;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Point[] points;
        /** Optional */
        public Integer radius;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsTfrRegionShape shape;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsTfrTimeRange[] times;
        /** Optional */
        public Integer upper;
    }

    /**
     * Temporary Flight Restrictions (TFR) object type.
     */
    public static enum GwsTfrType {
        GWS_TFR_TYPE_UNKNOWN(0),
        GWS_TFR_TYPE_OTHER(1),
        GWS_TFR_TYPE_FIRE(2),
        GWS_TFR_TYPE_PRESIDENTIAL(3),
        GWS_TFR_TYPE_NUCLEAR(4),
        GWS_TFR_TYPE_STADIUM(5);

        private int value;

        private GwsTfrType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GwsTfrType fromValue(int typeCode) {
            for (GwsTfrType c : GwsTfrType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * Temporary Flight Restrictions (TFR) object. See ::SXMWxTfr.
     */
    public static class GwsTfr extends CObject {
        /** Optional */
        public String id;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsTfrRegion[] regions;
        /** Optional */
        public String text;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsTfrType type;
    }

    /**
     * List of Temporary Flight Restrictions (TFR) objects.
     */
    public static class GwsTileListOfTfr extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsTfr[] tfrs;
    }
    /**
     * list of Temporary Flight Restrictions (High Resolution of Point Coordinates)
     * @param output List of Temporary Flight Restrictions (TFR) objects.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError hirestfrExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfTfr output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Icing Nowcast: Current Icing Severity (CIS) and Supercooled Large Droplet (SLD)
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError icingExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError icingExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError lightningExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GwsTileListOfPoint extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.Point[] points;
    }
    /**
     * list of points (lat, lon) for Lightning
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError lightningExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfPoint output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError marinefcstExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GwsTileListOfMessage extends CObject {
        /** Optional */
        public String[] messages;
    }
    /**
     * list of Message
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError marinefcstExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfMessage output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError marinemetarExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum CloudCoverType {
        ZERO(0),
        ONE_OCTA_OR_LESS(1),
        TWO_OCTAS(2),
        THREE_OCTAS(3),
        FOUR_OCTAS(4),
        FIVE_OCTAS(5),
        SIX_OCTAS(6),
        SEVEN_OCTAS(7),
        EIGHT_OCTAS(8),
        SKY_OBSCURED_BY_FOG(9),
        SKY_PARTIALLY_OBSCURED(10),
        SCATTERD(11),
        BROKEN(12),
        FEW(13),
        RESERVED(14),
        CLOUD_COVER_IS_INDISCERNIBLE(15);

        private int value;

        private CloudCoverType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static CloudCoverType fromValue(int typeCode) {
            for (CloudCoverType c : CloudCoverType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum CloudDistributionForAviation {
        SKY_CLEAR(0),
        FEW_CD(1),
        SCATTERED(2),
        BROKEN_CD(3),
        OVERCAST(4),
        RESERVED_CD(5),
        SCATTERED_BROKEN(6),
        BROKEN_OVERCAST(7),
        ISOLATED(8),
        ISOLATED_EMBEDDED(9),
        OCCASIONAL(10),
        OCCASIONAL_EMBEDDED(11),
        FREQUENT(12),
        DENSE_CD(13),
        LAYERS(14),
        OBSC(15),
        EMBD(16),
        FREQUENT_EMBD(17),
        MISSING_VALUE_CD(31);

        private int value;

        private CloudDistributionForAviation(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static CloudDistributionForAviation fromValue(int typeCode) {
            for (CloudDistributionForAviation c : CloudDistributionForAviation.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum CloudType {
        CIRRUS(0),
        CIRROCUMULUS(1),
        CIRROSTRATUS(2),
        ALTOCUMULUS(3),
        ALTOSTRATUS(4),
        NIMBOSTRATUS(5),
        STRATOCUMULUS(6),
        STRATUS(7),
        CUMULUS(8),
        CUMULONIMBUS(9),
        NO_CH_CLOUDS(10),
        CIRRUS_FIBRATUS(11),
        CIRRUS_SPISSATUS(12),
        CIRRUS_SPISSATUS_CUMULONIMBOGENITUS(13),
        CIRRUS_UNCINUS(14),
        CIRRUS_AND_CIRROSTRATUS(15),
        CIRRUS_AND_CIRROSTRATUS_45(16),
        CIRROSTRATUS_COVER_WHOLE_SKY(17),
        CIRROSTRATUS_NOT_ENTIRELY_COVER(18),
        CIRROCUMULUS_ALONE(19),
        NO_CM_CLOUDS(20),
        ALTOSTRATUS_TRANSLUCIDUS(21),
        ALTOSTRATUS_OPACUS_OR_NIMBOSTRATUS(22),
        ALTOCUMULUS_TRANSLUCIDUS(23),
        PATCHES_OF_ALTOCUMULUS_TRANSLUCIDUS(24),
        ALTOCUMULUS_TRANSLUCIDUS_IN_BANDS(25),
        ALTOCUMULUS_CUMULOGENITUS(26),
        ALTOCUMULUS_TRANSLUCIDUS_OR_OPACUS(27),
        ALTOCUMULUS_CASTELLANUS(28),
        ALTOCUMULUS_OF_CHAOTIC_SKY(29),
        NO_CL_CLOUDS(30),
        CUMULUS_HUMILIS(31),
        CUMULUS_MEDIOCRIS(32),
        CUMULONIMBUS_CALVUS(33),
        STRATOCUMULUS_CUMULOGENITUS(34),
        SC_OTHER_THAN_SC_CUMULOGENITUS(35),
        STRATUS_NEBULOSUS(36),
        STRATUS_FRACTUS(37),
        CUMULUS_AND_STRATOCUMULUS(38),
        CUMULONIMBUS_CAPILLATUS(39),
        CH(40),
        CM(41),
        CL(42),
        CLOUD_NOT_VISIBLE(59),
        CH_CLOUDS_INVISIBLE(60),
        CM_CLOUDS_INVISIBLE(61),
        CL_CLOUDS_INVISIBLE(62),
        MISSING_VALUE_CLOUD(63);

        private int value;

        private CloudType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static CloudType fromValue(int typeCode) {
            for (CloudType c : CloudType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class CloudObs extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.CloudDistributionForAviation coverage;
        /** Optional */
        public Double height;
        /** Optional */
        public com.sxm.sxedl.Wxagw.CloudType type;
    }

    /**
     * 
     */
    public static enum CharacterOfObscuration {
        NO_CHANGE(0),
        SHALLOW(1),
        PATCHES(2),
        PARTIAL(3),
        FREEZING(4),
        LOW_DRIFTING(5),
        BLOWING(6),
        CO_INCREASING(7),
        CO_DECREASING(8),
        IN_SUSPENSION_IN_THE_AIR(9),
        WALL(10),
        DENSE(11),
        WHITEOUT(12),
        DRIFTING_AND_BLOWING(13),
        CO_MISSING_VALUE(14);

        private int value;

        private CharacterOfObscuration(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static CharacterOfObscuration fromValue(int typeCode) {
            for (CharacterOfObscuration c : CharacterOfObscuration.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum CharacterOfPrecipitation {
        NO_PRECIPITATION(0),
        CONTINUOUS(1),
        INTERMITTENT(2),
        SHOWER(3),
        NOT_REACHING_GROUND(4),
        DEPOSITION(5),
        CP_MISSING_VALUE(6);

        private int value;

        private CharacterOfPrecipitation(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static CharacterOfPrecipitation fromValue(int typeCode) {
            for (CharacterOfPrecipitation c : CharacterOfPrecipitation.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum IntensityOfPhenomenon {
        NO_PHENOMENA(0),
        LIGHT(1),
        MODERATE(2),
        HEAVY(3),
        VIOLENT(4),
        SEVERE(5),
        VERY_SEVERE(6),
        IP_MISSING_VALUE(7);

        private int value;

        private IntensityOfPhenomenon(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static IntensityOfPhenomenon fromValue(int typeCode) {
            for (IntensityOfPhenomenon c : IntensityOfPhenomenon.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class PrecipitationObs extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.CharacterOfObscuration obsChar;
        /** Optional */
        public String[] obscuration;
        /** Optional */
        public String[] occuranceTime;
        /** Optional */
        public String[] otherPhenom;
        /** Optional */
        public com.sxm.sxedl.Wxagw.CharacterOfPrecipitation precipChar;
        /** Optional */
        public com.sxm.sxedl.Wxagw.IntensityOfPhenomenon precipIntents;
        /** Optional */
        public String[] precipType;
    }

    /**
     * 
     */
    public static enum PressureTendencyType {
        INC_THEN_DEC(0),
        INC_THEN_STEADY(1),
        INCREASING(2),
        DEC_OR_STADY_THEN_INC(3),
        STEADY(4),
        DEC_THEN_INC(5),
        DEC_THEN_STEADY(6),
        DECREASING(7),
        STEADY_OR_INC_THEN_DEC(8),
        MISSING_VALUE(15);

        private int value;

        private PressureTendencyType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static PressureTendencyType fromValue(int typeCode) {
            for (PressureTendencyType c : PressureTendencyType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum TendancyOfRvr {
        INCREASING_RVR(0),
        DECREASING_RVR(1),
        NO_DISTINCT_CHANGE_RVR(2),
        MISSING_VALUE_RVR(3);

        private int value;

        private TendancyOfRvr(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static TendancyOfRvr fromValue(int typeCode) {
            for (TendancyOfRvr c : TendancyOfRvr.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class RvrObs extends CObject {
        /** Optional */
        public String runwayId;
        /** Optional */
        public com.sxm.sxedl.Wxagw.TendancyOfRvr tendancy;
        /** Optional */
        public Double visualRange;
    }

    /**
     * 
     */
    public static enum StationType {
        METAR_AUTOMATIC(0),
        METAR_MANNED(1),
        METAR_HYBRID(2),
        SHIP(3),
        CMAN_STATION(4),
        BUOY(5),
        DRIFTING_BUOY(6),
        COAST_GUARD_STATION(7),
        PRIVATE_WEATHER_STATION(8),
        OTHER_LANDBASED_STATION(30);

        private int value;

        private StationType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static StationType fromValue(int typeCode) {
            for (StationType c : StationType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class WindObs extends CObject {
        /** Optional */
        public Integer direction;
        /** Optional */
        public Double speed;
        /** Optional */
        public Integer timeInc;
    }

    /**
     * 
     */
    public static class GwsStationReport extends CObject {
        /** Optional */
        public Double altimeter;
        /** Optional */
        public com.sxm.sxedl.Wxagw.CloudCoverType cloudCoverage;
        /** Optional */
        public com.sxm.sxedl.Wxagw.CloudObs[] cloudObs;
        /** Optional */
        public Integer day;
        /** Optional */
        public Double dewpoint;
        /** Optional */
        public Integer heightAboveStation;
        /** Optional */
        public com.sxm.sxedl.Wxagw.CloudType highCloudType;
        /** Optional */
        public Double horizontalVisibility;
        /** Optional */
        public Integer hour;
        /** Optional */
        public Double lat;
        /** Optional */
        public String locationId;
        /** Optional */
        public Double lon;
        /** Optional */
        public Integer lowCloudCoverage;
        /** Optional */
        public com.sxm.sxedl.Wxagw.CloudType lowCloudType;
        /** Optional */
        public Double maxTemp24;
        /** Optional */
        public Double maxTemp6;
        /** Optional */
        public Integer midCloudCoverage;
        /** Optional */
        public com.sxm.sxedl.Wxagw.CloudType midCloudType;
        /** Optional */
        public Double minTemp24;
        /** Optional */
        public Double minTemp6;
        /** Optional */
        public Integer minute;
        /** Optional */
        public Integer month;
        /** Optional */
        public Integer numPrevObs;
        /** Optional */
        public Integer numberOfCloudObs;
        /** Optional */
        public Integer numberOfRvrObs;
        /** Optional */
        public Integer numberOfWeatherObs;
        /** Optional */
        public Integer peakWindDirection;
        /** Optional */
        public Integer peakWindHour;
        /** Optional */
        public Integer peakWindMinute;
        /** Optional */
        public Double peakWindSpeed;
        /** Optional */
        public Double precip;
        /** Optional */
        public Double precipLast24;
        /** Optional */
        public Double precipLast6;
        /** Optional */
        public Double precipLastHour;
        /** Optional */
        public com.sxm.sxedl.Wxagw.PrecipitationObs[] precipObs;
        /** Optional */
        public Integer precipTime;
        /** Optional */
        public Double pressureChange;
        /** Optional */
        public com.sxm.sxedl.Wxagw.PressureTendencyType pressureTend;
        /** Optional */
        public com.sxm.sxedl.Wxagw.RvrObs[] rvrObs;
        /** Optional */
        public Double seaLevelPressure;
        /** Optional */
        public Integer shipDirection;
        /** Optional */
        public Integer shipSpeed;
        /** Optional */
        public Double snowDepth;
        /** Optional */
        public Integer startHourPrev;
        /** Optional */
        public Integer startMinutePrev;
        /** Optional */
        public String stationId;
        /** Optional */
        public com.sxm.sxedl.Wxagw.StationType stationType;
        /** Optional */
        public Integer swellDirection1;
        /** Optional */
        public Integer swellDirection2;
        /** Optional */
        public Integer swellHeight1;
        /** Optional */
        public Integer swellHeight2;
        /** Optional */
        public Integer swellPeriod1;
        /** Optional */
        public Integer swellPeriod2;
        /** Optional */
        public Double temperature;
        /** Optional */
        public Integer tidalElevation;
        /** Optional */
        public Integer variableWindDirection1;
        /** Optional */
        public Integer variableWindDirection2;
        /** Optional */
        public Double verticalVisibility;
        /** Optional */
        public Double waterTemp;
        /** Optional */
        public Double waveHeight;
        /** Optional */
        public Integer wavePeriod;
        /** Optional */
        public Integer windDirection;
        /** Optional */
        public Double windGustSpeed;
        /** Optional */
        public com.sxm.sxedl.Wxagw.WindObs[] windObs;
        /** Optional */
        public Double windSpeed;
        /** Optional */
        public Double windSpeed10;
        /** Optional */
        public Double windSpeed20;
        /** Optional */
        public Double windWaveHeight;
        /** Optional */
        public Integer windWavePeriod;
        /** Optional */
        public Integer year;
    }

    /**
     * 
     */
    public static class GwsBufr extends CObject {
        /** Optional */
        public Integer category;
        /** Optional */
        public Integer center;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Time date;
        /** Optional */
        public Integer edition;
        /** Optional */
        public Integer fmt;
        /** Optional */
        public Integer length;
        /** Optional */
        public Integer local_version;
        /** Optional */
        public Integer master_version;
        /** Optional */
        public Integer nds;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsStationReport[] reports;
        /** Optional */
        public Integer s2;
        /** Optional */
        public Integer sequence;
        /** Optional */
        public Integer sub_category;
        /** Optional */
        public Integer sub_center;
        /** Optional */
        public Integer table;
    }

    /**
     * 
     */
    public static class GwsTileListOfBufr extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsBufr[] bufrs;
    }
    /**
     * list of BUFR for Marine Metar
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError marinemetarExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfBufr output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError marineobsExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * list of BUFR for Marine Observation
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError marineobsExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfBufr output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError marinewarnExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * list of Message
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError marinewarnExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfMessage output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError marinewatchboxExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * list of warnings for Marine Watchbox
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError marinewatchboxExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfAirmet output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GwsModifyParam extends CObject {
        /** Optional */
        public int[] extProdList;
        /** Optional */
        public com.sxm.sxedl.Wxagw.MBR mbr;
        public String name;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsProductId[] prodList;
    }
    /**
     * Calls ::sxm_wxagw_modify ::sxm_wxma_modify
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError modify(com.sxm.sxedl.Wxagw.GwsModifyParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * precipitation intensity data for North American Radar Mosaic (NARM) - rest of tiles
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError narmrestExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError narmrestExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * precipitation intensity data for Composite Reflectivity core tiles
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError nccrExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError nccrExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError nexradExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GwsEchotop extends CObject {
        /** Optional */
        public Integer echotop;
        /** Optional */
        public Boolean hail_positive;
        /** Optional */
        public Boolean hail_probable;
        /** Optional */
        public Integer heading;
        /** Optional */
        public Integer hour;
        /** Optional */
        public String id;
        /** Optional */
        public Boolean mesocyclonic;
        /** Optional */
        public Integer minute;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Point point;
        /** Optional */
        public Integer speed;
        /** Optional */
        public Boolean tornadic;
    }

    /**
     * 
     */
    public static class GwsTileListOfEchotop extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsEchotop[] echotops;
    }
    /**
     * list of echotop objects for NEXRAD Storm Cells
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError nexradExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfEchotop output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * precipitation intensity data for NARM - core tiles
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError nowradExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError nowradExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Near Shore Wave - 0 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst0hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Near Shore Wave - 12 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst12hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst12hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Near Shore Wave - 18 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst18hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst18hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Near Shore Wave - 24 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst24hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst24hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Near Shore Wave - 3 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst3hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst3hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Near Shore Wave - 6 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst6hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst6hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Near Shore Wave - 9 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst9hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError nswhfcst9hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oconusmetarExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * list of metar
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oconusmetarExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfMetar output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oconustafExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * list of taf
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oconustafExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfTaf output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * direction data for Off Shore Forecast Wave - 0 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst0hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * direction data for Off Shore Forecast Wave - 12 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst12hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst12hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * direction data for Off Shore Forecast Wave - 18 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst18hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst18hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * direction data for Off Shore Forecast Wave - 24 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst24hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst24hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * direction data for Off Shore Forecast Wave - 36 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst36hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst36hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * direction data for Off Shore Forecast Wave - 3 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst3hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst3hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * direction data for Off Shore Forecast Wave - 48 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst48hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst48hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * direction data for Off Shore Forecast Wave - 6 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst6hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst6hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * direction data for Off Shore Forecast Wave - 9 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst9hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswdfcst9hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Off Shore Forecast Wave - 0 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst0hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Off Shore Forecast Wave - 12 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst12hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst12hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Off Shore Forecast Wave - 18 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst18hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst18hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Off Shore Forecast Wave - 24 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst24hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst24hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Off Shore Forecast Wave - 36 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst36hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst36hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Off Shore Forecast Wave - 3 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst3hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst3hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Off Shore Forecast Wave - 48 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst48hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst48hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Off Shore Forecast Wave - 6 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst6hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst6hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * height data for Off Shore Forecast Wave - 9 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst9hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswhfcst9hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * period data for Off Shore Forecast Wave - 0 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst0hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * period data for Off Shore Forecast Wave - 12 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst12hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst12hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * period data for Off Shore Forecast Wave - 18 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst18hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst18hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * period data for Off Shore Forecast Wave - 24 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst24hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst24hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * period data for Off Shore Forecast Wave - 36 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst36hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst36hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * period data for Off Shore Forecast Wave - 3 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst3hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst3hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * period data for Off Shore Forecast Wave - 48 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst48hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst48hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * period data for Off Shore Forecast Wave - 6 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst6hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst6hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * period data for Off Shore Forecast Wave - 9 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst9hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError oswpfcst9hExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError pirepExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Weather Report Type
     */
    public static enum GwsPirepReportType {
        REPORT_TYPE_PIREP(0),
        REPORT_TYPE_AIREP(1);

        private int value;

        private GwsPirepReportType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GwsPirepReportType fromValue(int typeCode) {
            for (GwsPirepReportType c : GwsPirepReportType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * PIREP/AIREP Header Portion
     */
    public static class GwsPirepHeaderRecord extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.Time date;
        /** Optional */
        public Integer direction;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Point location;
        /** Optional */
        public String navFix;
        /** Optional */
        public Integer range;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsPirepReportType type;
    }

    /**
     * PIREP/AIREP Icing/Turbulence Frequency
     */
    public static enum GwsPirepITFrequency {
        PIREP_IT_FREQ_NOT_REPORTED(0),
        PIREP_IT_FREQ_INTERMITTENT(1),
        PIREP_IT_FREQ_OCCASIONAL(2),
        PIREP_IT_FREQ_CONTINUOUS(3);

        private int value;

        private GwsPirepITFrequency(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GwsPirepITFrequency fromValue(int typeCode) {
            for (GwsPirepITFrequency c : GwsPirepITFrequency.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * PIREP/AIREP Icing/Turbulence Intensity
     */
    public static enum GwsPirepITIntensity {
        PIREP_IT_INTENSITY_UNKNOWN(0),
        PIREP_IT_INTENSITY_NONE(1),
        PIREP_IT_INTENSITY_LIGHT(2),
        PIREP_IT_INTENSITY_MODERATE(3),
        PIREP_IT_INTENSITY_SEVERE(4),
        PIREP_IT_INTENSITY_EXTREME(5);

        private int value;

        private GwsPirepITIntensity(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GwsPirepITIntensity fromValue(int typeCode) {
            for (GwsPirepITIntensity c : GwsPirepITIntensity.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * PIREP/AIREP Icing/Turbulence Type
     */
    public static enum GwsPirepITType {
        PIREP_ICING_TYPE_UNKNOWN(0),
        PIREP_ICING_TYPE_RIME(1),
        PIREP_ICING_TYPE_MIXED(2),
        PIREP_ICING_TYPE_CLEAR(3),
        PIREP_TURBULENCE_TYPE_UNKNOWN(10),
        PIREP_TURBULENCE_TYPE_TURBULENCE(11),
        PIREP_TURBULENCE_TYPE_CHOP(12);

        private int value;

        private GwsPirepITType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GwsPirepITType fromValue(int typeCode) {
            for (GwsPirepITType c : GwsPirepITType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * PIREP/AIREP Icing/Turbulence Record Portion
     */
    public static class GwsPirepIcingTurbulenceRecord extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsPirepITFrequency frequency;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsPirepITIntensity intensity;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Point location;
        /** Optional */
        public Integer lower;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsPirepITType type;
        /** Optional */
        public Integer upper;
        /** Optional */
        public Boolean urgent;
    }

    /**
     * PIREP/AIREP Urgent Phenomena Type
     */
    public static enum GwsPirepUrgentPhenomenaType {
        PIREP_UPHEN_TYPE_UNKNOWN(0),
        PIREP_UPHEN_TYPE_LL_WS_REPORT(1),
        PIREP_UPHEN_TYPE_TORNADO_FUNNELCLOUD_WATERSPOUT(2),
        PIREP_UPHEN_TYPE_HAIL(3),
        PIREP_UPHEN_TYPE_VOLCANIC_ASH_CLOUDS(4);

        private int value;

        private GwsPirepUrgentPhenomenaType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GwsPirepUrgentPhenomenaType fromValue(int typeCode) {
            for (GwsPirepUrgentPhenomenaType c : GwsPirepUrgentPhenomenaType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * PIREP/AIREP Other Phenomena Record Portion
     */
    public static class GwsPirepOtherPhenomenaRecord extends CObject {
        /** Optional */
        public Integer length;
        /** Optional */
        public Integer start;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsPirepUrgentPhenomenaType type;
    }

    /**
     * PIREP/AIREP Sky Condition Cloud Cover Type
     */
    public static enum GwsPirepSCCloudCoverType {
        PIREP_CLCOVER_TYPE_NA(0),
        PIREP_CLCOVER_TYPE_CLEAR(1),
        PIREP_CLCOVER_TYPE_SCATTERED(2),
        PIREP_CLCOVER_TYPE_BROKEN(3),
        PIREP_CLCOVER_TYPE_OVERCAST(4),
        PIREP_CLCOVER_TYPE_OBSCURED(5);

        private int value;

        private GwsPirepSCCloudCoverType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GwsPirepSCCloudCoverType fromValue(int typeCode) {
            for (GwsPirepSCCloudCoverType c : GwsPirepSCCloudCoverType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * PIREP/AIREP Sky Condition Comment Type
     */
    public static enum GwsPirepSCCommentType {
        PIREP_COMMENT_TYPE_NA(0),
        PIREP_COMMENT_TYPE_IMC(1),
        PIREP_COMMENT_TYPE_VMC(2),
        PIREP_COMMENT_TYPE_BTW(3),
        PIREP_COMMENT_TYPE_OTP(4);

        private int value;

        private GwsPirepSCCommentType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GwsPirepSCCommentType fromValue(int typeCode) {
            for (GwsPirepSCCommentType c : GwsPirepSCCommentType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * PIREP/AIREP Sky Condition Record Portion
     */
    public static class GwsPirepSkyConditionRecord extends CObject {
        /** Optional */
        public Integer cloudBase;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsPirepSCCloudCoverType cloudCover;
        /** Optional */
        public Integer cloudHeight;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsPirepSCCommentType comment;
    }

    /**
     * PIREP/AIREP Flight Mode
     */
    public static enum GwsPirepFlightMode {
        PIREP_FLIGHT_MODE_UNKNOWN(0),
        PIREP_FLIGHT_MODE_CLIMB(1),
        PIREP_FLIGHT_MODE_DESCENT(2),
        PIREP_FLIGHT_MODE_ENROUTE(3);

        private int value;

        private GwsPirepFlightMode(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GwsPirepFlightMode fromValue(int typeCode) {
            for (GwsPirepFlightMode c : GwsPirepFlightMode.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * PIREP/AIREP Weather Record Portion
     */
    public static class GwsPirepWetherRecord extends CObject {
        /** Optional */
        public Integer airTemp;
        /** Optional */
        public Integer altitude;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsPirepFlightMode mode;
        /** Optional */
        public Integer visibility;
        /** Optional */
        public Integer windDir;
        /** Optional */
        public Integer windSpeed;
    }

    /**
     * See ::SXMWxPirep
     */
    public static class GwsPirepReport extends CObject {
        /** Optional */
        public String acType;
        /** Optional */
        public String formatted;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsPirepHeaderRecord header;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsPirepIcingTurbulenceRecord[] icing;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsPirepOtherPhenomenaRecord[] other;
        /** Optional */
        public String raw;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsPirepSkyConditionRecord[] skyCond;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsPirepIcingTurbulenceRecord[] turbulence;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsPirepWetherRecord weather;
    }

    /**
     * List of PIREPs/AIREPs
     */
    public static class GwsTileListOfPirep extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsPirepReport[] aireps;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsPirepReport[] pireps;
    }
    /**
     * list of Pilot/Aircraft Weather Reports (PIREPs/AIREPs)
     * @param output List of PIREPs/AIREPs
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError pirepExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfPirep output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError radarcoverageExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See SXMWxRadarCoverage.
     */
    public static class GwsRadarSiteStatus extends CObject {
        /** Optional */
        public String siteId;
        /** Optional */
        public Boolean status;
    }

    /**
     * 
     */
    public static class GwsTileListOfRadarSiteStatus extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsRadarSiteStatus[] records;
    }
    /**
     * List of Radar (NARM) Site Status
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError radarcoverageExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfRadarSiteStatus output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GwsRemoveParam extends CObject {
        public String name;
    }
    /**
     * Calls ::sxm_wxagw_remove ::sxm_wxma_remove
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError remove(com.sxm.sxedl.Wxagw.GwsRemoveParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class GwsRequestParam extends CObject {
        /** Optional */
        public int[] extProdList;
        /** Optional */
        public com.sxm.sxedl.Wxagw.MBR mbr;
        public String name;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsProductId[] prodList;
    }
    /**
     * Calls ::sxm_wxagw_request ::sxm_wxma_request
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError request(com.sxm.sxedl.Wxagw.GwsRequestParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_wxagw_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError setDebugLevel(com.sxm.sxedl.Wxagw.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError spf0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * list of shapes (fronts, isobars, pressure centers) for Surface Features/Press 0 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError spf0hExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError spf12hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * list of shapes (fronts, isobars, pressure centers) for Surface Features/Press 12 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError spf12hExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError spf24hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * list of shapes (fronts, isobars, pressure centers) for Surface Features/Press 24 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError spf24hExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError spf36hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * list of shapes (fronts, isobars, pressure centers) for Surface Features/Press 36 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError spf36hExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError spf48hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * list of shapes (fronts, isobars, pressure centers) for Surface Features/Press 48 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError spf48hExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * temperature data for Sea Surface Temperature
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError sstExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError sstExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * temperature data for Hi Res Sea Surface Temperatures Atlantic
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError sstatlanticExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError sstatlanticExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * temperature data for Hi Res Sea Surface Temperatures Pacific
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError sstpacificExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError sstpacificExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Gws data service start params
     */
    public static class GwsStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsType gwsType;
    }
    /**
     * Calls ::sxm_wxagw_start
     * @param input Gws data service start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError start(com.sxm.sxedl.Wxagw.GwsStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError stationlistExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Aviation stations classification by importance.
     */
    public static enum GwsAviationStationClass {
        GWS_AVIASTATION_CLASS_1_MOST_IMPORTANT(1),
        GWS_AVIASTATION_CLASS_2(2),
        GWS_AVIASTATION_CLASS_3(3),
        GWS_AVIASTATION_CLASS_4(4),
        GWS_AVIASTATION_CLASS_5(5),
        GWS_AVIASTATION_CLASS_6_LEAST_IMPORTANT(6);

        private int value;

        private GwsAviationStationClass(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GwsAviationStationClass fromValue(int typeCode) {
            for (GwsAviationStationClass c : GwsAviationStationClass.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * Aviation Station object. See ::SXMWxStation.
     */
    public static class GwsAviationStation extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsAviationStationClass declutter;
        /** Optional */
        public String icao;
        /** Optional */
        public Integer id;
        /** Optional */
        public String name;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Point point;
        /** Optional */
        public String state;
        /** Optional */
        public Integer version;
    }

    /**
     * List of Aviation Station objects.
     */
    public static class GwsTileListOfStation extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsAviationStation[] stations;
    }
    /**
     * list of Aviation Stations
     * @param output List of Aviation Station objects.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError stationlistExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfStation output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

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
        public com.sxm.sxedl.Wxagw.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.Wxagw.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_wxagw_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError status(com.sxm.sxedl.Wxagw.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_wxagw_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError sttracksExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GwsStormDesc extends CObject {
        public String id;
        public String name;
    }

    /**
     * 
     */
    public static enum PositionType {
        UNKNOWN(0),
        HISTORIC(1),
        CURRENT(2),
        FORECAST(3);

        private int value;

        private PositionType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static PositionType fromValue(int typeCode) {
            for (PositionType c : PositionType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum StormType {
        TYPE_UNKNOWN(0),
        TROPICAL_DISTURBANCE(1),
        HURRICANE_CAT_1(2),
        HURRICANE_CAT_2(3),
        HURRICANE_CAT_3(4),
        HURRICANE_CAT_4(5),
        HURRICANE_CAT_5(6),
        TROPICAL_STORM(7),
        TROPICAL_DEPRESSION(8),
        TYPHOON(9),
        SUPER_TYPHOON(10),
        TROPICAL_CYCLONE(11);

        private int value;

        private StormType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static StormType fromValue(int typeCode) {
            for (StormType c : StormType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class GwsStormPos extends CObject {
        public com.sxm.sxedl.Wxagw.Time date;
        /** Optional */
        public Integer direction;
        public int gusts;
        public int max_winds;
        public com.sxm.sxedl.Wxagw.Point point;
        public com.sxm.sxedl.Wxagw.PositionType position_type;
        public int pressure;
        public int sequence;
        /** Optional */
        public Integer speed;
        public com.sxm.sxedl.Wxagw.StormType storm_type;
    }

    /**
     * 
     */
    public static class GwsWindRadii extends CObject {
        public com.sxm.sxedl.Wxagw.Point[] points;
        public int sequence;
        public int wind_speed;
    }

    /**
     * 
     */
    public static class GwsStormTrack extends CObject {
        public com.sxm.sxedl.Wxagw.GwsStormDesc storm_desc;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsStormPos[] storm_pos;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsWindRadii[] wind_radii;
    }

    /**
     * 
     */
    public static class GwsTileListOfShapeTST extends CObject {
        public com.sxm.sxedl.Wxagw.GwsStormTrack[] storm_tracks;
    }
    /**
     * list of shapes (storm description, storm position, wind radii) for Tropical Storm Tracks
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError sttracksExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfShapeTST output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError suaconusExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * list of Temporary Flight Restrictions for Continental U.S. Special Use Airspace
     * @param output List of Temporary Flight Restrictions (TFR) objects.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError suaconusExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfTfr output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError sv0hExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * list of shapes (visibility) for Surface Visibility 0 hr
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError sv0hExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfShapeSFP output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError tempsaloftExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * Pressure units.
     */
    public static enum GwsGridPressureUnits {
        GWS_GRID_PRESSURE_IN_METERS(0),
        GWS_GRID_PRESSURE_IN_MILLIBARS(1);

        private int value;

        private GwsGridPressureUnits(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GwsGridPressureUnits fromValue(int typeCode) {
            for (GwsGridPressureUnits c : GwsGridPressureUnits.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * Grid record type.
     */
    public static enum GwsGridType {
        GWS_GRID_TYPE_WIND_SPEED(0),
        GWS_GRID_TYPE_WIND_DIRECTION(1),
        GWS_GRID_TYPE_TEMPERATURE(2);

        private int value;

        private GwsGridType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static GwsGridType fromValue(int typeCode) {
            for (GwsGridType c : GwsGridType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class GwsGrid extends CObject {
        /** Optional */
        public Double dlat;
        /** Optional */
        public Double dlon;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Point end;
        /** Optional */
        public int[] grid;
        /** Optional */
        public Integer level;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsGridPressureUnits level_type;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Time model;
        /** Optional */
        public Integer nx;
        /** Optional */
        public Integer ny;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsGridType parameter;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Point start;
        /** Optional */
        public com.sxm.sxedl.Wxagw.Time valid;
    }

    /**
     * 
     */
    public static class GwsTileListOfGrid extends CObject {
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsGrid[] grids;
    }
    /**
     * temps aloft
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError tempsaloftExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfGrid output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError tfrExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * list of Temporary Flight Restrictions
     * @param output List of Temporary Flight Restrictions (TFR) objects.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError tfrExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfTfr output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError twsExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * list of Message for Tropical Weather Statements
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError twsExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfMessage output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_wxagw_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError version(com.sxm.sxedl.Wxagw.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * wind speed and direction data for Forecast Winds - comp 0 hr low res
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError windsExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return binary data
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError windsExtractraster(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Binary output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Return metadata for product
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError windsaloftExtract(com.sxm.sxedl.Wxagw.GwsExtractParam input, com.sxm.sxedl.Wxagw.GwsTileMetadataExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * winds aloft
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Wxagw.SXMError windsaloftExtractplain(com.sxm.sxedl.Wxagw.GwsExtractTileParam input, com.sxm.sxedl.Wxagw.GwsTileListOfGrid output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GwsEvent extends CObject {
        /** Optional */
        public Integer extProd;
        /** Optional */
        public String name;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsProductId prod;
        /** Optional */
        public Integer tile;
        /** Optional */
        public Integer tileCnt;
    }

    /**
     * New data available
     */
    public static class EvtDsWxagwData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.wxagw.data";
        @Override
        public String getName() { return NAME; }

        public static class Data extends GwsEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static class GwsProductEvent extends CObject {
        /** Optional */
        public Boolean enabled;
        /** Optional */
        public Integer extProd;
        /** Optional */
        public com.sxm.sxedl.Wxagw.GwsProductId prod;
    }

    /**
     * New product availability
     */
    public static class EvtDsWxagwProduct implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.wxagw.product";
        @Override
        public String getName() { return NAME; }

        public static class Data extends GwsProductEvent {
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
     * See ::sxm_wxagw_start callback
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsWxagwStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.wxagw.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsWxagwData.class,
        EvtDsWxagwProduct.class,
        EvtDsWxagwStatus.class
    };
}
