/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Sport {

    static final String SERVICE_NAME = "sports";

    /**
     * 
     */
    public static class ExtractParam extends CObject {
        public String name;
        public int tableid;
    }

    /**
     * 
     */
    public static class AutoRanking extends CObject {
        /** Optional */
        public String driver;
        /** Optional */
        public Integer laps;
        /** Optional */
        public String make;
        /** Optional */
        public String number;
        /** Optional */
        public String rank;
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
    public static class AutoSchedule extends CObject {
        /** Optional */
        public Integer laps;
        /** Optional */
        public Integer nationchan;
        /** Optional */
        public String race;
        /** Optional */
        public com.sxm.sxedl.Sport.AutoRanking[] ranking;
        /** Optional */
        public com.sxm.sxedl.Sport.Time starttime;
        /** Optional */
        public Integer state;
        /** Optional */
        public String track;
        /** Optional */
        public String winner;
    }

    /**
     * 
     */
    public static class AutoScheduleExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Sport.AutoSchedule[] data;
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
     * Extracts data from cached tables.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sport.SXMError extractautorankedevents(com.sxm.sxedl.Sport.ExtractParam input, com.sxm.sxedl.Sport.AutoScheduleExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class GolfRanking extends CObject {
        /** Optional */
        public String player;
        /** Optional */
        public String rank;
        /** Optional */
        public String score;
    }

    /**
     * 
     */
    public static class GolfSchedule extends CObject {
        /** Optional */
        public String course;
        /** Optional */
        public Integer nationchan;
        /** Optional */
        public Integer purse;
        /** Optional */
        public com.sxm.sxedl.Sport.GolfRanking[] ranking;
        /** Optional */
        public com.sxm.sxedl.Sport.Time starttime;
        /** Optional */
        public Integer state;
        /** Optional */
        public String tourney;
        /** Optional */
        public Integer yards;
    }

    /**
     * 
     */
    public static class GolfScheduleExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Sport.GolfSchedule[] data;
        /** Optional */
        public com.sxm.sxedl.Sport.Time tableepoch;
    }
    /**
     * Extracts data from cached tables.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sport.SXMError extractgolfrankedevents(com.sxm.sxedl.Sport.ExtractParam input, com.sxm.sxedl.Sport.GolfScheduleExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class H2HEvent extends CObject {
        /** Optional */
        public Integer afid;
        /** Optional */
        public String afname;
        /** Optional */
        public Integer clock;
        /** Optional */
        public String division;
        /** Optional */
        public String homeabbr;
        /** Optional */
        public Integer homechan;
        /** Optional */
        public String homefullname;
        /** Optional */
        public Integer homeid;
        /** Optional */
        public String homenick;
        /** Optional */
        public Integer homescore;
        /** Optional */
        public Integer nationchan;
        /** Optional */
        public Integer result;
        /** Optional */
        public com.sxm.sxedl.Sport.Time starttime;
        /** Optional */
        public Integer state;
        /** Optional */
        public Integer tableage;
        /** Optional */
        public Integer tableix;
        /** Optional */
        public String visitabbr;
        /** Optional */
        public Integer visitchan;
        /** Optional */
        public String visitfullname;
        /** Optional */
        public Integer visitid;
        /** Optional */
        public String visitnick;
        /** Optional */
        public Integer visitscore;
    }

    /**
     * 
     */
    public static class H2HHeader extends CObject {
        /** Optional */
        public Integer afid;
        /** Optional */
        public String afname;
    }

    /**
     * 
     */
    public static class H2HExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Sport.H2HEvent[] data;
        /** Optional */
        public com.sxm.sxedl.Sport.H2HHeader header;
    }
    /**
     * Extracts data from cached tables.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sport.SXMError extracth2h(com.sxm.sxedl.Sport.ExtractParam input, com.sxm.sxedl.Sport.H2HExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class LeaguesExtractParam extends CObject {
        /** Optional */
        public Integer leagueid;
        /** Optional */
        public Integer sportid;
    }

    /**
     * 
     */
    public static class LeagueObject extends CObject {
        /** Optional */
        public Integer gdref;
        /** Optional */
        public Integer id;
        /** Optional */
        public String longname;
        /** Optional */
        public String name;
        /** Optional */
        public Boolean season;
        /** Optional */
        public String shortname;
        /** Optional */
        public com.sxm.sxedl.Sport.LeagueObject[] subleagues;
        /** Optional */
        public Boolean toplevel;
    }

    /**
     * 
     */
    public static class LeaguesExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Sport.LeagueObject[] data;
    }
    /**
     * Extracts data from cached tables.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sport.SXMError extractleagues(com.sxm.sxedl.Sport.LeaguesExtractParam input, com.sxm.sxedl.Sport.LeaguesExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class NewsExtractResult extends CObject {
        /** Optional */
        public String[] data;
        /** Optional */
        public com.sxm.sxedl.Sport.Time tableepoch;
    }
    /**
     * Extracts data from cached tables.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sport.SXMError extractnews(com.sxm.sxedl.Sport.ExtractParam input, com.sxm.sxedl.Sport.NewsExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class SportsExtractParam extends CObject {
        /** Optional */
        public Integer sportid;
    }

    /**
     * 
     */
    public static class SportObject extends CObject {
        /** Optional */
        public Integer id;
        /** Optional */
        public String name;
    }

    /**
     * 
     */
    public static class SportsExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Sport.SportObject[] data;
    }
    /**
     * Extracts data from cached tables.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sport.SXMError extractsports(com.sxm.sxedl.Sport.SportsExtractParam input, com.sxm.sxedl.Sport.SportsExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class TeamsExtractParam extends CObject {
        public String name;
        /** Optional */
        public Integer teamid;
    }

    /**
     * 
     */
    public static class TeamObject extends CObject {
        /** Optional */
        public String abbr;
        /** Optional */
        public com.sxm.sxedl.Sport.H2HEvent[] events;
        /** Optional */
        public Integer id;
        /** Optional */
        public String name;
        /** Optional */
        public String nick;
    }

    /**
     * 
     */
    public static class TeamsExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Sport.TeamObject[] data;
    }
    /**
     * Extracts data from cached tables.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sport.SXMError extractteams(com.sxm.sxedl.Sport.TeamsExtractParam input, com.sxm.sxedl.Sport.TeamsExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_sports_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sport.SXMError getDebugLevel(com.sxm.sxedl.Sport.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class SportsRequestParam extends CObject {
        public int leagueid;
        public String name;
    }
    /**
     * Calls ::sxm_sports_remove.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sport.SXMError remove(com.sxm.sxedl.Sport.SportsRequestParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_sports_request.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sport.SXMError request(com.sxm.sxedl.Sport.SportsRequestParam input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_sports_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sport.SXMError setDebugLevel(com.sxm.sxedl.Sport.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Data service start params
     */
    public static class DataServiceStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
    }
    /**
     * Calls ::sxm_sports_start.
     * @param input Data service start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sport.SXMError start(com.sxm.sxedl.Sport.DataServiceStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
        public com.sxm.sxedl.Sport.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.Sport.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_sports_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sport.SXMError status(com.sxm.sxedl.Sport.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_sports_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sport.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_sports_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Sport.SXMError version(com.sxm.sxedl.Sport.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum InfoType {
        UNKNOWN(0),
        NEWS(1),
        H2H(2),
        GOLF_RANKED_EVENT(3),
        AUTO_RANKED_EVENT(4);

        private int value;

        private InfoType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static InfoType fromValue(int typeCode) {
            for (InfoType c : InfoType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum SportsDataType {
        SXM_SPORTS_TABLE(8),
        SXM_SPORTS_UPDATED(128);

        private int value;

        private SportsDataType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SportsDataType fromValue(int typeCode) {
            for (SportsDataType c : SportsDataType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class SportsDsDataEvent extends CObject {
        /** Optional */
        public Integer leagueid;
        /** Optional */
        public String leaguename;
        /** Optional */
        public String name;
        /** Optional */
        public Integer param;
        /** Optional */
        public Integer tableage;
        /** Optional */
        public com.sxm.sxedl.Sport.InfoType tableclass;
        /** Optional */
        public com.sxm.sxedl.Sport.Time tableepoch;
        /** Optional */
        public Integer tableid;
        /** Optional */
        public String tablename;
        /** Optional */
        public com.sxm.sxedl.Sport.SportsDataType type;
    }

    /**
     * See ::sxm_sports_request callback
     */
    public static class EvtDsSportsData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.sports.data";
        @Override
        public String getName() { return NAME; }

        public static class Data extends SportsDsDataEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    /**
     * 
     */
    public static enum SportsStatusCode {
        SXM_CALLBACK_ERROR(0),
        SXM_SERVICE_STOPPED(1),
        SXM_CALLBACK_SUBS(4),
        SXM_CALLBACK_SPORTS(100),
        SXM_CALLBACK_SPORTS_UPDATING(101),
        SXM_CALLBACK_SPORTS_UPDATED(102);

        private int value;

        private SportsStatusCode(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SportsStatusCode fromValue(int typeCode) {
            for (SportsStatusCode c : SportsStatusCode.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class SportsDsStatusEvent extends CObject {
        /** Optional */
        public Integer param;
        /** Optional */
        public com.sxm.sxedl.Sport.SportsStatusCode type;
    }

    /**
     * See ::sxm_sports_start callback
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsSportsStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.sports.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends SportsDsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsSportsData.class,
        EvtDsSportsStatus.class
    };
}
