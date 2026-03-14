/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface WxTab {

    static final String SERVICE_NAME = "wxtab";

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
     * Calls ::sxm_wxtab_point_closest method
     * @param input SXMPoint
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.WxTab.SXMError closest(com.sxm.sxedl.WxTab.Point input, com.sxm.sxedl.WxTab.CheckPointResponse output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WxTabForecastsExtractParam extends CObject {
        /** Optional */
        public Boolean fc_03_hours;
        /** Optional */
        public Boolean fc_36_hours;
        /** Optional */
        public Boolean fc_current;
        /** Optional */
        public Boolean fc_friday;
        /** Optional */
        public Boolean fc_monday;
        /** Optional */
        public Boolean fc_saturday;
        /** Optional */
        public Boolean fc_sunday;
        /** Optional */
        public Boolean fc_thursday;
        /** Optional */
        public Boolean fc_tuesday;
        /** Optional */
        public Boolean fc_wednesday;
    }

    /**
     * 
     */
    public static enum LocationType {
        SXM_WXTAB_EXTRACT_WEATHER(0),
        SXM_WXTAB_EXTRACT_SKI(1);

        private int value;

        private LocationType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static LocationType fromValue(int typeCode) {
            for (LocationType c : LocationType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class WxTabExtractParam extends CObject {
        /** Optional */
        public com.sxm.sxedl.WxTab.WxTabForecastsExtractParam fc;
        /** Optional */
        public Double lat;
        /** Optional */
        public Integer list_size;
        /** Optional */
        public Double lon;
        /** Optional */
        public Integer start_index;
        /** Optional */
        public Integer state;
        /** Optional */
        public com.sxm.sxedl.WxTab.LocationType type;
    }

    /**
     * 
     */
    public static class WxTabLocation extends CObject {
        /** Optional */
        public Double distance;
        /** Optional */
        public Integer extract_condition_flags;
        /** Optional */
        public String icao;
        /** Optional */
        public Double icod;
        /** Optional */
        public Integer id;
        /** Optional */
        public Double lat;
        /** Optional */
        public Double lon;
        /** Optional */
        public String name;
        /** Optional */
        public Integer state;
        /** Optional */
        public Integer user_category_flags;
    }

    /**
     * 
     */
    public static class WxTabLocationExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.WxTab.WxTabLocation[] data;
    }
    /**
     * Calls ::sxm_wxtab_locations_begin ::sxm_wxtab_locations_extract_ski ::sxm_wxtab_locations_end
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.WxTab.SXMError extractlocations(com.sxm.sxedl.WxTab.WxTabExtractParam input, com.sxm.sxedl.WxTab.WxTabLocationExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class WxTabSkiConditions extends CObject {
        /** Optional */
        public Integer bmax;
        /** Optional */
        public Integer bmin;
        /** Optional */
        public Integer boarding;
        /** Optional */
        public Integer event;
        /** Optional */
        public Integer grooming;
        /** Optional */
        public Integer lifts;
        /** Optional */
        public Integer making;
        /** Optional */
        public Integer new_snow;
        /** Optional */
        public Integer night;
        /** Optional */
        public Integer snow;
        /** Optional */
        public Integer status;
        /** Optional */
        public Integer temp;
        /** Optional */
        public Integer trails;
        /** Optional */
        public Integer wind;
    }

    /**
     * 
     */
    public static class WxTabSki extends CObject {
        /** Optional */
        public com.sxm.sxedl.WxTab.WxTabSkiConditions conditions;
        /** Optional */
        public com.sxm.sxedl.WxTab.WxTabLocation location;
    }

    /**
     * 
     */
    public static class WxTabSkiExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.WxTab.WxTabSki[] data;
    }
    /**
     * Calls ::sxm_wxtab_begin ::sxm_wxtab_extract_ski ::sxm_wxtab_end
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.WxTab.SXMError extractski(com.sxm.sxedl.WxTab.WxTabExtractParam input, com.sxm.sxedl.WxTab.WxTabSkiExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum WxForecastType {
        SXM_WXTAB_FORECAST_CURRENT_CONDITIONS(0),
        SXM_WXTAB_FORECAST_0_3_HOURS(1),
        SXM_WXTAB_FORECAST_3_6_HOURS(2),
        SXM_WXTAB_FORECAST_SUNDAY(3),
        SXM_WXTAB_FORECAST_MONDAY(4),
        SXM_WXTAB_FORECAST_TUESDAY(5),
        SXM_WXTAB_FORECAST_WEDNESDAY(6),
        SXM_WXTAB_FORECAST_THURSDAY(7),
        SXM_WXTAB_FORECAST_FRIDAY(8),
        SXM_WXTAB_FORECAST_SATURDAY(9);

        private int value;

        private WxForecastType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static WxForecastType fromValue(int typeCode) {
            for (WxForecastType c : WxForecastType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class WxTabForecast extends CObject {
        /** Optional */
        public Integer airq;
        /** Optional */
        public Integer amount;
        /** Optional */
        public Integer cloud;
        /** Optional */
        public Integer event;
        /** Optional */
        public com.sxm.sxedl.WxTab.WxForecastType forecast_id;
        /** Optional */
        public Integer humidity;
        /** Optional */
        public Integer pollen;
        /** Optional */
        public Integer pop;
        /** Optional */
        public Integer ptype;
        /** Optional */
        public Integer temp_cur;
        /** Optional */
        public Integer temp_max;
        /** Optional */
        public Integer temp_min;
        /** Optional */
        public Integer uv;
        /** Optional */
        public Integer wdir;
        /** Optional */
        public Integer wspeed;
    }

    /**
     * 
     */
    public static class WxTabWeather extends CObject {
        /** Optional */
        public com.sxm.sxedl.WxTab.WxTabForecast[] data;
        /** Optional */
        public com.sxm.sxedl.WxTab.WxTabLocation location;
    }

    /**
     * 
     */
    public static class WxTabWeatherExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.WxTab.WxTabWeather[] data;
    }
    /**
     * Calls ::sxm_wxtab_begin ::sxm_wxtab_extract_weather ::sxm_wxtab_end
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.WxTab.SXMError extractweather(com.sxm.sxedl.WxTab.WxTabExtractParam input, com.sxm.sxedl.WxTab.WxTabWeatherExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_wxtab_point_furthest method
     * @param input SXMPoint
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.WxTab.SXMError furthest(com.sxm.sxedl.WxTab.Point input, com.sxm.sxedl.WxTab.CheckPointResponse output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_wxtab_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.WxTab.SXMError getDebugLevel(com.sxm.sxedl.WxTab.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * SXMMBR
     */
    public static class MBR extends CObject {
        public com.sxm.sxedl.WxTab.Point ll;
        public com.sxm.sxedl.WxTab.Point ur;
    }
    /**
     * Calls ::sxm_wxtab_get_mbr
     * @param output SXMMBR
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.WxTab.SXMError getMbr(com.sxm.sxedl.WxTab.MBR output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GeoModifyParam extends CObject {
        /** Optional */
        public com.sxm.sxedl.WxTab.Point location;
        /** Optional */
        public com.sxm.sxedl.WxTab.MBR mbr;
    }
    /**
     * Calls ::sxm_wxtab_modify
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.WxTab.SXMError modify(com.sxm.sxedl.WxTab.GeoModifyParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class PoiExtractParam extends CObject {
        /** Optional */
        public Integer extract_condition_flags;
        /** Optional */
        public com.sxm.sxedl.WxTab.MBR mbr;
        /** Optional */
        public Integer user_category_flags;
    }
    /**
     * Calls ::sxm_wxtab_poi_begin ::sxm_wxtab_poi_extract_ski ::sxm_wxtab_poi_end
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.WxTab.SXMError poiextractski(com.sxm.sxedl.WxTab.PoiExtractParam input, com.sxm.sxedl.WxTab.WxTabSkiExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class PoiExtractWeatherParam extends CObject {
        /** Optional */
        public Integer extract_condition_flags;
        /** Optional */
        public com.sxm.sxedl.WxTab.WxTabForecastsExtractParam fc;
        /** Optional */
        public com.sxm.sxedl.WxTab.MBR mbr;
        /** Optional */
        public Integer user_category_flags;
    }
    /**
     * Calls ::sxm_wxtab_poi_begin ::sxm_wxtab_poi_extract_weather ::sxm_wxtab_poi_end
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.WxTab.SXMError poiextractweather(com.sxm.sxedl.WxTab.PoiExtractWeatherParam input, com.sxm.sxedl.WxTab.WxTabWeatherExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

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
        public com.sxm.sxedl.WxTab.PpoiSpec[] ppoiList;
    }
    /**
     * Calls ::sxm_wxtab_set_ppoi_list
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.WxTab.SXMError ppoiset(com.sxm.sxedl.WxTab.PpoiSetParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_wxtab_remove
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.WxTab.SXMError remove() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class GeoRequestParam extends CObject {
        /** Optional */
        public com.sxm.sxedl.WxTab.Point location;
        public com.sxm.sxedl.WxTab.MBR mbr;
    }
    /**
     * Calls ::sxm_wxtab_request
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.WxTab.SXMError request(com.sxm.sxedl.WxTab.GeoRequestParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_wxtab_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.WxTab.SXMError setDebugLevel(com.sxm.sxedl.WxTab.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Data service start params
     */
    public static class DataServiceStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
    }
    /**
     * Calls ::sxm_wxtab_start
     * @param input Data service start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.WxTab.SXMError start(com.sxm.sxedl.WxTab.DataServiceStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
        public com.sxm.sxedl.WxTab.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.WxTab.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_wxtab_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.WxTab.SXMError status(com.sxm.sxedl.WxTab.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_wxtab_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.WxTab.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_wxtab_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.WxTab.SXMError version(com.sxm.sxedl.WxTab.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DsEmptyEvent extends CObject {
    }

    /**
     * See ::sxm_wxtab_request callback
     */
    public static class EvtDsWxtabData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.wxtab.data";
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
     * See ::sxm_wxtab_set_ppoi_list callback
     */
    public static class EvtDsWxtabPpoi implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.wxtab.ppoi";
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
     * See ::sxm_wxtab_start callback
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsWxtabStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.wxtab.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsWxtabData.class,
        EvtDsWxtabPpoi.class,
        EvtDsWxtabStatus.class
    };
}
