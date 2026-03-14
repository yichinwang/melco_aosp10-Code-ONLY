/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Movies {

    static final String SERVICE_NAME = "movies";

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
    public static enum StadiumSeating {
        STADIUM_SEATING_UNKNOWN(0),
        STADIUM_SEATING(1),
        STADIUM_ROCKER_SEATING(2),
        NO_STADIUM_SEATING(3);

        private int value;

        private StadiumSeating(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static StadiumSeating fromValue(int typeCode) {
            for (StadiumSeating c : StadiumSeating.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class MovieAmenities extends CObject {
        /** Optional */
        public com.sxm.sxedl.Movies.StadiumSeating stadiumseating;
    }

    /**
     * 
     */
    public static enum RuntimeType {
        SIXTY_MINUTES_OR_LESS(0),
        THREE_HOURS_35_MINUTES_OR_MORE(1),
        COMPUTED_DURATION(2);

        private int value;

        private RuntimeType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static RuntimeType fromValue(int typeCode) {
            for (RuntimeType c : RuntimeType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class MovieObject extends CObject {
        /** Optional */
        public String[] anames;
        /** Optional */
        public Integer id;
        /** Optional */
        public Integer runtime;
        /** Optional */
        public com.sxm.sxedl.Movies.RuntimeType runtimetype;
        /** Optional */
        public String synopsis;
        /** Optional */
        public String title;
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
     * 
     */
    public static class MovieList extends CObject {
        /** Optional */
        public com.sxm.sxedl.Movies.MovieObject movieinfo;
        /** Optional */
        public Integer mvid;
        /** Optional */
        public String rating;
        /** Optional */
        public com.sxm.sxedl.Movies.Time[] starttimes;
    }

    /**
     * 
     */
    public static class MovieTheater extends CObject {
        /** Optional */
        public com.sxm.sxedl.Movies.MovieAmenities amenity;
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
        public com.sxm.sxedl.Movies.MovieList[] show;
        /** Optional */
        public Integer showc;
        /** Optional */
        public String st;
        /** Optional */
        public String street;
        /** Optional */
        public Integer user_category_flags;
        /** Optional */
        public Integer version;
        /** Optional */
        public String zip;
    }

    /**
     * Movies extract object
     */
    public static class MoviesExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Movies.MovieTheater[] data;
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
     * Calls ::sxm_movies_begin ::sxm_movies_extract ::sxm_movies_end
     * @param output Movies extract object
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Movies.SXMError extract(com.sxm.sxedl.Movies.GeoExtractParam input, com.sxm.sxedl.Movies.MoviesExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_movies_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Movies.SXMError getDebugLevel(com.sxm.sxedl.Movies.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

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
        public com.sxm.sxedl.Movies.Point ll;
        public com.sxm.sxedl.Movies.Point ur;
    }
    /**
     * Calls ::sxm_movies_get_mbr
     * @param output SXMMBR
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Movies.SXMError getMbr(com.sxm.sxedl.Movies.MBR output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GeoModifyParam extends CObject {
        /** Optional */
        public com.sxm.sxedl.Movies.Point location;
        /** Optional */
        public com.sxm.sxedl.Movies.MBR mbr;
    }
    /**
     * Calls ::sxm_movies_modify
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Movies.SXMError modify(com.sxm.sxedl.Movies.GeoModifyParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class PoiExtractParam extends CObject {
        /** Optional */
        public Integer extract_condition_flags;
        /** Optional */
        public com.sxm.sxedl.Movies.MBR mbr;
        /** Optional */
        public Integer user_category_flags;
    }
    /**
     * Calls ::sxm_movies_poi_begin ::sxm_movies_poi_extract_station ::sxm_movies_poi_end
     * @param output Movies extract object
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Movies.SXMError poiextract(com.sxm.sxedl.Movies.PoiExtractParam input, com.sxm.sxedl.Movies.MoviesExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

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
        public com.sxm.sxedl.Movies.PpoiSpec[] ppoiList;
    }
    /**
     * Calls ::sxm_movies_set_ppoi_list
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Movies.SXMError ppoiset(com.sxm.sxedl.Movies.PpoiSetParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_movies_remove
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Movies.SXMError remove() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class GeoRequestParam extends CObject {
        /** Optional */
        public com.sxm.sxedl.Movies.Point location;
        public com.sxm.sxedl.Movies.MBR mbr;
    }
    /**
     * Calls ::sxm_movies_request
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Movies.SXMError request(com.sxm.sxedl.Movies.GeoRequestParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_movies_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Movies.SXMError setDebugLevel(com.sxm.sxedl.Movies.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Data service start params
     */
    public static class DataServiceStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
    }
    /**
     * Calls ::sxm_movies_start
     * @param input Data service start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Movies.SXMError start(com.sxm.sxedl.Movies.DataServiceStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
        public com.sxm.sxedl.Movies.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.Movies.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_movies_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Movies.SXMError status(com.sxm.sxedl.Movies.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_movies_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Movies.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_movies_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Movies.SXMError version(com.sxm.sxedl.Movies.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DsEmptyEvent extends CObject {
    }

    /**
     * See ::sxm_movies_request callback
     */
    public static class EvtDsMoviesData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.movies.data";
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
     * See ::sxm_movies_set_ppoi_list callback
     */
    public static class EvtDsMoviesPpoi implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.movies.ppoi";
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
     * See ::sxm_movies_start callback
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsMoviesStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.movies.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsMoviesData.class,
        EvtDsMoviesPpoi.class,
        EvtDsMoviesStatus.class
    };
}
