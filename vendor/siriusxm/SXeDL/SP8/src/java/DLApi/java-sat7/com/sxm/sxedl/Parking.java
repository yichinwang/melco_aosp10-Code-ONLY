/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Parking {

    static final String SERVICE_NAME = "parking";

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
     * Calls ::sxm_point_parking_closest method
     * @param input SXMPoint
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Parking.SXMError closest(com.sxm.sxedl.Parking.Point input, com.sxm.sxedl.Parking.CheckPointResponse output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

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
    public static enum ParkingType {
        UNKNOWN_PARKINGTYPE(0),
        PARKING_STRUCTURE(1),
        PARKING_LOT(2),
        STREET_PARKING(3);

        private int value;

        private ParkingType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ParkingType fromValue(int typeCode) {
            for (ParkingType c : ParkingType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum ValetAndSelfParking {
        UNKNOWN_VALETSELF(0),
        SELF_PARKING_ONLY(1),
        VALET_PARKING_ONLY(2),
        SELF_AND_VALET_PARKING(3);

        private int value;

        private ValetAndSelfParking(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ValetAndSelfParking fromValue(int typeCode) {
            for (ValetAndSelfParking c : ValetAndSelfParking.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class ParkingAmenities extends CObject {
        /** Optional */
        public com.sxm.sxedl.Parking.FourState airport;
        /** Optional */
        public com.sxm.sxedl.Parking.FourState cash;
        /** Optional */
        public com.sxm.sxedl.Parking.FourState creditDebitCards;
        /** Optional */
        public com.sxm.sxedl.Parking.FourState metroLoc;
        /** Optional */
        public com.sxm.sxedl.Parking.FourState open24h;
        /** Optional */
        public com.sxm.sxedl.Parking.FourState overnightParking;
        /** Optional */
        public com.sxm.sxedl.Parking.ParkingType parkingType;
        /** Optional */
        public com.sxm.sxedl.Parking.FourState reservations;
        /** Optional */
        public com.sxm.sxedl.Parking.FourState rv;
        /** Optional */
        public com.sxm.sxedl.Parking.FourState security;
        /** Optional */
        public com.sxm.sxedl.Parking.FourState suvVan;
        /** Optional */
        public com.sxm.sxedl.Parking.FourState tollTag;
        /** Optional */
        public com.sxm.sxedl.Parking.ValetAndSelfParking valetSelf;
    }

    /**
     * 
     */
    public static class ParkingFullness extends CObject {
        /** Optional */
        public Integer full0;
        /** Optional */
        public Integer full1;
        /** Optional */
        public Integer full2;
        /** Optional */
        public Integer full3;
        /** Optional */
        public Integer full4;
    }

    /**
     * 
     */
    public static enum StatusParking {
        PARKING_OPEN(0),
        PARKING_CLOSED(1),
        NO_INFO(2),
        PARKING_OPEN_AND_SPECIAL_RATES(3);

        private int value;

        private StatusParking(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static StatusParking fromValue(int typeCode) {
            for (StatusParking c : StatusParking.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class ParkingLocation extends CObject {
        /** Optional */
        public String address;
        /** Optional */
        public String address_sec;
        /** Optional */
        public com.sxm.sxedl.Parking.ParkingAmenities amen;
        /** Optional */
        public Integer avail_time;
        /** Optional */
        public Integer capacity;
        /** Optional */
        public String city;
        /** Optional */
        public String comment;
        /** Optional */
        public String[] days;
        /** Optional */
        public Double distance;
        /** Optional */
        public Integer ebird;
        /** Optional */
        public Integer event;
        /** Optional */
        public Integer extract_condition_flags;
        /** Optional */
        public com.sxm.sxedl.Parking.ParkingFullness fullness;
        /** Optional */
        public Integer height;
        /** Optional */
        public Integer height_sec;
        /** Optional */
        public Integer id;
        /** Optional */
        public Double lat;
        /** Optional */
        public Double lat_sec;
        /** Optional */
        public Double lon;
        /** Optional */
        public Double lon_sec;
        /** Optional */
        public String name;
        /** Optional */
        public Integer numtotal;
        /** Optional */
        public Integer other;
        /** Optional */
        public String phone;
        /** Optional */
        public Integer price_day;
        /** Optional */
        public Integer price_hour;
        /** Optional */
        public Integer saturday_day;
        /** Optional */
        public int[] saturday_hour;
        /** Optional */
        public String state;
        /** Optional */
        public com.sxm.sxedl.Parking.StatusParking status;
        /** Optional */
        public Integer sunday_day;
        /** Optional */
        public int[] sunday_hour;
        /** Optional */
        public Integer user_category_flags;
        /** Optional */
        public Integer version;
        /** Optional */
        public Integer weekday_day;
        /** Optional */
        public int[] weekday_hour;
        /** Optional */
        public String zip;
    }

    /**
     * Parking extract object
     */
    public static class ParkingExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Parking.ParkingLocation[] data;
    }
    /**
     * Calls ::sxm_parking_begin ::sxm_parking_extract ::sxm_parking_end
     * @param output Parking extract object
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Parking.SXMError extract(com.sxm.sxedl.Parking.GeoExtractParam input, com.sxm.sxedl.Parking.ParkingExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_point_parking_furthest method
     * @param input SXMPoint
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Parking.SXMError furthest(com.sxm.sxedl.Parking.Point input, com.sxm.sxedl.Parking.CheckPointResponse output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_parking_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Parking.SXMError getDebugLevel(com.sxm.sxedl.Parking.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * SXMMBR
     */
    public static class MBR extends CObject {
        public com.sxm.sxedl.Parking.Point ll;
        public com.sxm.sxedl.Parking.Point ur;
    }
    /**
     * Calls ::sxm_parking_get_mbr
     * @param output SXMMBR
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Parking.SXMError getMbr(com.sxm.sxedl.Parking.MBR output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GeoModifyParam extends CObject {
        /** Optional */
        public com.sxm.sxedl.Parking.Point location;
        /** Optional */
        public com.sxm.sxedl.Parking.MBR mbr;
    }
    /**
     * Calls ::sxm_parking_modify
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Parking.SXMError modify(com.sxm.sxedl.Parking.GeoModifyParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class PoiExtractParam extends CObject {
        /** Optional */
        public Integer extract_condition_flags;
        /** Optional */
        public com.sxm.sxedl.Parking.MBR mbr;
        /** Optional */
        public Integer user_category_flags;
    }
    /**
     * Calls ::sxm_parking_poi_begin ::sxm_parking_poi_extract_station ::sxm_parking_poi_end
     * @param output Parking extract object
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Parking.SXMError poiextract(com.sxm.sxedl.Parking.PoiExtractParam input, com.sxm.sxedl.Parking.ParkingExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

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
        public com.sxm.sxedl.Parking.PpoiSpec[] ppoiList;
    }
    /**
     * Calls ::sxm_parking_set_ppoi_list
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Parking.SXMError ppoiset(com.sxm.sxedl.Parking.PpoiSetParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_parking_remove
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Parking.SXMError remove() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class GeoRequestParam extends CObject {
        /** Optional */
        public com.sxm.sxedl.Parking.Point location;
        public com.sxm.sxedl.Parking.MBR mbr;
    }
    /**
     * Calls ::sxm_parking_request
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Parking.SXMError request(com.sxm.sxedl.Parking.GeoRequestParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_parking_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Parking.SXMError setDebugLevel(com.sxm.sxedl.Parking.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Data service start params
     */
    public static class DataServiceStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
    }
    /**
     * Calls ::sxm_parking_start
     * @param input Data service start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Parking.SXMError start(com.sxm.sxedl.Parking.DataServiceStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
        public com.sxm.sxedl.Parking.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.Parking.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_parking_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Parking.SXMError status(com.sxm.sxedl.Parking.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_parking_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Parking.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_parking_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Parking.SXMError version(com.sxm.sxedl.Parking.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DsEmptyEvent extends CObject {
    }

    /**
     * See ::sxm_parking_request callback
     */
    public static class EvtDsParkingData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.parking.data";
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
     * See ::sxm_parking_set_ppoi_list callback
     */
    public static class EvtDsParkingPpoi implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.parking.ppoi";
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
     * See ::sxm_parking_start callback
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsParkingStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.parking.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsParkingData.class,
        EvtDsParkingPpoi.class,
        EvtDsParkingStatus.class
    };
}
