/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Ev {

    static final String SERVICE_NAME = "ev";

    /**
     * SXMPoint
     */
    public static class Point extends CObject {
        public double lat;
        public double lon;
    }

    /**
     * 
     */
    public static class CheckPointResponse extends CObject {
        public double distance;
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
     * Calls ::sxm_point_ev_closest method
     * @param input SXMPoint
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ev.SXMError closest(com.sxm.sxedl.Ev.Point input, com.sxm.sxedl.Ev.CheckPointResponse output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GeoExtractParam extends CObject {
        /** Optional */
        public Double lat;
        /** Optional */
        public Integer list_size;
        /** Optional */
        public Double lon;
        /** Optional */
        public Integer start_index;
    }

    /**
     * 
     */
    public static enum FourState {
        FOUR_STATE_UNKNOWN(0),
        FOUR_STATE_TRUE(1),
        FOUR_STATE_FALSE(2),
        FOUR_STATE_RESERVED(3);

        private int value;

        private FourState(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static FourState fromValue(int typeCode) {
            for (FourState c : FourState.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum AccessType {
        ACCESS_UNKNOWN(0),
        PUBLIC_ACCESS(1),
        RESTRICTED_ACCESS(2),
        NO_PUBLIC_ACCESS(3);

        private int value;

        private AccessType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static AccessType fromValue(int typeCode) {
            for (AccessType c : AccessType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class EvAmenities extends CObject {
        /** Optional */
        public com.sxm.sxedl.Ev.FourState acceptCards;
        /** Optional */
        public com.sxm.sxedl.Ev.FourState acceptCash;
        /** Optional */
        public com.sxm.sxedl.Ev.FourState acceptReservation;
        /** Optional */
        public com.sxm.sxedl.Ev.AccessType access;
        /** Optional */
        public com.sxm.sxedl.Ev.FourState open24h;
        /** Optional */
        public com.sxm.sxedl.Ev.FourState serviceCards;
    }

    /**
     * see ::SXMEVChargerDesc
     */
    public static class EvChargerDesc extends CObject {
        /** Optional */
        public String ldesc;
        /** Optional */
        public String sdesc;
    }

    /**
     * 
     */
    public static class EvCharger extends CObject {
        /** Optional */
        public Integer available;
        /** Optional */
        public com.sxm.sxedl.Ev.EvChargerDesc desc;
        /** Optional */
        public Integer inuse;
        /** Optional */
        public Integer offline;
        /** Optional */
        public Integer total;
        /** Optional */
        public Integer type;
    }

    /**
     * 
     */
    public static class EvLocation extends CObject {
        /** Optional */
        public String addr;
        /** Optional */
        public com.sxm.sxedl.Ev.EvAmenities amenity;
        /** Optional */
        public String brand;
        /** Optional */
        public com.sxm.sxedl.Ev.EvCharger[] charger;
        /** Optional */
        public String city;
        /** Optional */
        public Integer ctauver;
        /** Optional */
        public Double distance;
        /** Optional */
        public Integer extract_condition_flags;
        /** Optional */
        public Integer id;
        /** Optional */
        public Double lat;
        /** Optional */
        public String ldesc;
        /** Optional */
        public Integer logo;
        /** Optional */
        public Double lon;
        /** Optional */
        public String name;
        /** Optional */
        public String phone;
        /** Optional */
        public String state;
        /** Optional */
        public Integer time;
        /** Optional */
        public Integer user_category_flags;
        /** Optional */
        public Integer version;
        /** Optional */
        public String zip;
    }

    /**
     * Ev extract object
     */
    public static class EvExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Ev.EvLocation[] data;
    }
    /**
     * Calls ::sxm_ev_begin ::sxm_ev_extract ::sxm_ev_end
     * @param output Ev extract object
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ev.SXMError extract(com.sxm.sxedl.Ev.GeoExtractParam input, com.sxm.sxedl.Ev.EvExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_point_ev_furthest method
     * @param input SXMPoint
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ev.SXMError furthest(com.sxm.sxedl.Ev.Point input, com.sxm.sxedl.Ev.CheckPointResponse output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * see ::SXMEVChargerDescFull
     */
    public static class EvChargerDescFull extends CObject {
        /** Optional */
        public Integer ctauver;
        /** Optional */
        public com.sxm.sxedl.Ev.EvChargerDesc desc;
        /** Optional */
        public Integer type;
    }

    /**
     * Full list of available charger descriptions (it can contain duplicates).
     */
    public static class EvChargerDescFullList extends CObject {
        /** Optional */
        public com.sxm.sxedl.Ev.EvChargerDescFull[] descs;
    }
    /**
     * Calls ::sxm_ev_get_chargerdesc_list
     * @param output Full list of available charger descriptions (it can contain duplicates).
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ev.SXMError getChargerDescList(com.sxm.sxedl.Ev.EvChargerDescFullList output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_ev_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ev.SXMError getDebugLevel(com.sxm.sxedl.Ev.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * SXMMBR
     */
    public static class MBR extends CObject {
        public com.sxm.sxedl.Ev.Point ll;
        public com.sxm.sxedl.Ev.Point ur;
    }
    /**
     * Calls ::sxm_ev_get_mbr
     * @param output SXMMBR
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ev.SXMError getMbr(com.sxm.sxedl.Ev.MBR output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum EvLogoType {
        TYPE_LOGO_LORES(0),
        TYPE_LOGO_MIDRES(1),
        TYPE_LOGO_HIRES(2);

        private int value;

        private EvLogoType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static EvLogoType fromValue(int typeCode) {
            for (EvLogoType c : EvLogoType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class EvLogoRequestParam extends CObject {
        public int id;
        public com.sxm.sxedl.Ev.EvLogoType type;
    }

    /**
     * 
     */
    public static class ImageDesc extends CObject {
        /** Optional */
        public String file;
        /** Optional */
        public String module;
        /** Optional */
        public String type;
    }

    /**
     * 
     */
    public static enum ImageFormat {
        SXM_IMAGE_UNKNOWN(0),
        SXM_IMAGE_JPEG(1),
        SXM_IMAGE_PNG(2),
        SXM_IMAGE_SVG(3),
        SXM_IMAGE_WEBP(4),
        SXM_IMAGE_SVGZ(5);

        private int value;

        private ImageFormat(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ImageFormat fromValue(int typeCode) {
            for (ImageFormat c : ImageFormat.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class Image extends CObject {
        /** Optional */
        public com.sxm.sxedl.Ev.ImageDesc desc;
        public com.sxm.sxedl.Ev.ImageFormat format;
        /** Optional */
        public Integer size;
    }

    /**
     * See ::SXMEVLogo.
     */
    public static class EVLogo extends CObject {
        public com.sxm.sxedl.Ev.Image img;
    }
    /**
     * Calls ::sxm_ev_get_logo
     * @param output See ::SXMEVLogo.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ev.SXMError logo(com.sxm.sxedl.Ev.EvLogoRequestParam input, com.sxm.sxedl.Ev.EVLogo output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GeoModifyParam extends CObject {
        /** Optional */
        public com.sxm.sxedl.Ev.Point location;
        /** Optional */
        public com.sxm.sxedl.Ev.MBR mbr;
    }
    /**
     * Calls ::sxm_ev_modify
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ev.SXMError modify(com.sxm.sxedl.Ev.GeoModifyParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class PoiExtractParam extends CObject {
        /** Optional */
        public Integer extract_condition_flags;
        /** Optional */
        public com.sxm.sxedl.Ev.MBR mbr;
        /** Optional */
        public Integer user_category_flags;
    }
    /**
     * Calls ::sxm_ev_poi_begin ::sxm_ev_poi_extract_location ::sxm_ev_poi_end
     * @param output Ev extract object
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ev.SXMError poiextract(com.sxm.sxedl.Ev.PoiExtractParam input, com.sxm.sxedl.Ev.EvExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class PpoiSpec extends CObject {
        public int ppoi_id;
        public int type_flags;
    }

    /**
     * 
     */
    public static class PpoiSetParam extends CObject {
        /** Optional */
        public com.sxm.sxedl.Ev.PpoiSpec[] ppoiList;
    }
    /**
     * Calls ::sxm_ev_set_ppoi_list
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ev.SXMError ppoiset(com.sxm.sxedl.Ev.PpoiSetParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_ev_remove
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ev.SXMError remove() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class GeoRequestParam extends CObject {
        /** Optional */
        public com.sxm.sxedl.Ev.Point location;
        public com.sxm.sxedl.Ev.MBR mbr;
    }
    /**
     * Calls ::sxm_ev_request
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ev.SXMError request(com.sxm.sxedl.Ev.GeoRequestParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_ev_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ev.SXMError setDebugLevel(com.sxm.sxedl.Ev.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Data service start params
     */
    public static class DataServiceStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
    }
    /**
     * Calls ::sxm_ev_start
     * @param input Data service start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ev.SXMError start(com.sxm.sxedl.Ev.DataServiceStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
        public com.sxm.sxedl.Ev.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.Ev.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_ev_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ev.SXMError status(com.sxm.sxedl.Ev.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_ev_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ev.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_ev_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Ev.SXMError version(com.sxm.sxedl.Ev.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DsEmptyEvent extends CObject {
    }

    /**
     * See ::sxm_ev_request callback.
     */
    public static class EvtDsEvData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.ev.data";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsEmptyEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static class PpoiDataEvent extends CObject {
        /** Optional */
        public Integer flags;
    }

    /**
     * See ::sxm_ev_set_ppoi_list callback.
     */
    public static class EvtDsEvPpoi implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.ev.ppoi";
        @Override
        public String getName() { return NAME; }

        public static class Data extends PpoiDataEvent {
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
     * See ::sxm_ev_start callback.
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsEvStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.ev.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsEvData.class,
        EvtDsEvPpoi.class,
        EvtDsEvStatus.class
    };
}
