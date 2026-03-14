/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface CanFuel {

    static final String SERVICE_NAME = "canfuel";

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
     * Calls ::sxm_fuel_point_closest ::sxm_canfuel_point_closest
     * @param input SXMPoint
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.CanFuel.SXMError closest(com.sxm.sxedl.CanFuel.Point input, com.sxm.sxedl.CanFuel.CheckPointResponse output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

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
    public static enum FuelFourState {
        FUEL_FOUR_STATE_UNKNOWN(0),
        FUEL_FOUR_STATE_TRUE(1),
        FUEL_FOUR_STATE_RESERVED(2),
        FUEL_FOUR_STATE_FALSE(3);

        private int value;

        private FuelFourState(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static FuelFourState fromValue(int typeCode) {
            for (FuelFourState c : FuelFourState.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum Food {
        FOOD_UNKNOWN(0),
        SNACKS(1),
        RESTAURANT(2),
        NO_FOOD_SERVICE(3);

        private int value;

        private Food(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static Food fromValue(int typeCode) {
            for (Food c : Food.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum InterstateAccess {
        INTERSTATE_ACCESS_UNKNOWM(0),
        ACCESSIBLE_LESS_THAN_HALF_MILE(1),
        ACCESSIBLE_MORE_THAN_HALF_MILE(2),
        NO_INTERSTATE_ACCESS(3);

        private int value;

        private InterstateAccess(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static InterstateAccess fromValue(int typeCode) {
            for (InterstateAccess c : InterstateAccess.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum RepairService {
        REPAIR_SERVICE_UNKNOWN(0),
        OIL_CHANGE(1),
        FULL_REPAIR_SERVICE(2),
        SERVICE_NOT_AVAILABLE(3);

        private int value;

        private RepairService(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static RepairService fromValue(int typeCode) {
            for (RepairService c : RepairService.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum Store {
        STORE_UNKNOWN(0),
        CONVENIENCE_STORE(1),
        SUPERMARKET(2),
        STORE_NOT_AVAILABLE(3);

        private int value;

        private Store(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static Store fromValue(int typeCode) {
            for (Store c : Store.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum TruckStop {
        TRUCK_STOP_UNKNOWN(0),
        TRUCK_STOP_WITHOUT_HOTEL(1),
        TRUCK_STOP_WITH_HOTEL(2),
        NO_TRUCK_STOP(3);

        private int value;

        private TruckStop(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static TruckStop fromValue(int typeCode) {
            for (TruckStop c : TruckStop.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * Information about amenities at fuel station.
     */
    public static class FuelAmenities extends CObject {
        /** Optional */
        public com.sxm.sxedl.CanFuel.FuelFourState cashDiscount;
        /** Optional */
        public com.sxm.sxedl.CanFuel.Food food;
        /** Optional */
        public com.sxm.sxedl.CanFuel.InterstateAccess interstateAccess;
        /** Optional */
        public com.sxm.sxedl.CanFuel.FuelFourState open24h;
        /** Optional */
        public com.sxm.sxedl.CanFuel.RepairService repairService;
        /** Optional */
        public com.sxm.sxedl.CanFuel.FuelFourState roadService;
        /** Optional */
        public com.sxm.sxedl.CanFuel.Store store;
        /** Optional */
        public com.sxm.sxedl.CanFuel.TruckStop truckStop;
    }

    /**
     * 
     */
    public static enum FuelAge {
        SXM_FUEL_AGE_1DAYS(0),
        SXM_FUEL_AGE_2DAYS(1),
        SXM_FUEL_AGE_3DAYS(2),
        SXM_FUEL_AGE_3DAYS_PLUS(3),
        SXM_FUEL_OUT(15);

        private int value;

        private FuelAge(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static FuelAge fromValue(int typeCode) {
            for (FuelAge c : FuelAge.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * Info about prices at fuel station.
     */
    public static class FuelPrice extends CObject {
        /** Optional */
        public com.sxm.sxedl.CanFuel.FuelAge age;
        /** Optional */
        public Integer fueltype;
        /** Optional */
        public String fueltypename;
        /** Optional */
        public Double price;
        /** Optional */
        public String priceprint;
    }

    /**
     * See ::SXMFuelStation.
     */
    public static class FuelStation extends CObject {
        /** Optional */
        public String address;
        /** Optional */
        public com.sxm.sxedl.CanFuel.FuelAmenities amen;
        /** Optional */
        public String brand;
        /** Optional */
        public String city;
        /** Optional */
        public Double distance;
        /** Optional */
        public Integer extract_condition_flags;
        /** Optional */
        public Integer id;
        /** Optional */
        public Double lat;
        /** Optional */
        public Double lon;
        /** Optional */
        public String name;
        /** Optional */
        public String phone;
        /** Optional */
        public com.sxm.sxedl.CanFuel.FuelPrice[] prices;
        /** Optional */
        public String state;
        /** Optional */
        public Integer user_category_flags;
        /** Optional */
        public Integer version;
        /** Optional */
        public String zip;
    }

    /**
     * Fuel extract object.
     */
    public static class FuelExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.CanFuel.FuelStation[] data;
    }
    /**
     * Calls ::sxm_fuel_begin ::sxm_fuel_extract ::sxm_fuel_end or ::sxm_canfuel_begin ::sxm_canfuel_extract ::sxm_canfuel_end
     * @param output Fuel extract object.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.CanFuel.SXMError extract(com.sxm.sxedl.CanFuel.GeoExtractParam input, com.sxm.sxedl.CanFuel.FuelExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_fuel_point_furthest ::sxm_canfuel_point_furthest method
     * @param input SXMPoint
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.CanFuel.SXMError furthest(com.sxm.sxedl.CanFuel.Point input, com.sxm.sxedl.CanFuel.CheckPointResponse output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_canfuel_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.CanFuel.SXMError getDebugLevel(com.sxm.sxedl.CanFuel.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * see ::SXMFuelBrands.
     */
    public static class FuelBrands extends CObject {
        /** Optional */
        public String text;
    }

    /**
     * List of fuel brands.
     */
    public static class FuelGetBrandsResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.CanFuel.FuelBrands[] data;
    }
    /**
     * Calls ::sxm_fuel_get_brands_list ::sxm_canfuel_get_brands_list
     * @param output List of fuel brands.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.CanFuel.SXMError getFuelBrands(com.sxm.sxedl.CanFuel.FuelGetBrandsResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * see ::SXMFuelTypes.
     */
    public static class FuelTypes extends CObject {
        /** Optional */
        public String text;
        /** Optional */
        public Integer type;
    }

    /**
     * List of fuel types.
     */
    public static class FuelGetTypesResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.CanFuel.FuelTypes[] data;
    }
    /**
     * Calls ::sxm_fuel_get_types_list ::sxm_canfuel_get_types_list
     * @param output List of fuel types.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.CanFuel.SXMError getFuelTypes(com.sxm.sxedl.CanFuel.FuelGetTypesResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * SXMMBR
     */
    public static class MBR extends CObject {
        public com.sxm.sxedl.CanFuel.Point ll;
        public com.sxm.sxedl.CanFuel.Point ur;
    }
    /**
     * Calls ::sxm_canfuel_get_mbr ::sxm_fuel_get_mbr
     * @param output SXMMBR
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.CanFuel.SXMError getMbr(com.sxm.sxedl.CanFuel.MBR output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GeoModifyParam extends CObject {
        /** Optional */
        public com.sxm.sxedl.CanFuel.Point location;
        /** Optional */
        public com.sxm.sxedl.CanFuel.MBR mbr;
    }
    /**
     * Calls ::sxm_fuel_modify ::sxm_canfuel_modify
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.CanFuel.SXMError modify(com.sxm.sxedl.CanFuel.GeoModifyParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class PoiExtractParam extends CObject {
        /** Optional */
        public Integer extract_condition_flags;
        /** Optional */
        public com.sxm.sxedl.CanFuel.MBR mbr;
        /** Optional */
        public Integer user_category_flags;
    }
    /**
     * Calls ::sxm_fuel_poi_begin ::sxm_fuel_poi_extract_station ::sxm_fuel_poi_end
     * @param output Fuel extract object.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.CanFuel.SXMError poiextract(com.sxm.sxedl.CanFuel.PoiExtractParam input, com.sxm.sxedl.CanFuel.FuelExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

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
        public com.sxm.sxedl.CanFuel.PpoiSpec[] ppoiList;
    }
    /**
     * Calls ::sxm_fuel_set_ppoi_list
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.CanFuel.SXMError ppoiset(com.sxm.sxedl.CanFuel.PpoiSetParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_fuel_remove ::canfuel_remove
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.CanFuel.SXMError remove() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class GeoRequestParam extends CObject {
        /** Optional */
        public com.sxm.sxedl.CanFuel.Point location;
        public com.sxm.sxedl.CanFuel.MBR mbr;
    }
    /**
     * Calls ::sxm_fuel_request ::sxm_canfuel_request
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.CanFuel.SXMError request(com.sxm.sxedl.CanFuel.GeoRequestParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_canfuel_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.CanFuel.SXMError setDebugLevel(com.sxm.sxedl.CanFuel.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Data service start params
     */
    public static class DataServiceStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
    }
    /**
     * Calls ::sxm_canfuel_start
     * @param input Data service start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.CanFuel.SXMError start(com.sxm.sxedl.CanFuel.DataServiceStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
        public com.sxm.sxedl.CanFuel.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.CanFuel.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_canfuel_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.CanFuel.SXMError status(com.sxm.sxedl.CanFuel.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_canfuel_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.CanFuel.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_canfuel_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.CanFuel.SXMError version(com.sxm.sxedl.CanFuel.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DsEmptyEvent extends CObject {
    }

    /**
     * See ::sxm_canfuel_request callback.
     */
    public static class EvtDsCanfuelData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.canfuel.data";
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
     * See ::sxm_canfuel_set_ppoi_list callback.
     */
    public static class EvtDsCanfuelPpoi implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.canfuel.ppoi";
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
     * See ::sxm_canfuel_start callback.
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsCanfuelStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.canfuel.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsCanfuelData.class,
        EvtDsCanfuelPpoi.class,
        EvtDsCanfuelStatus.class
    };
}
