/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface Phonetics {

    static final String SERVICE_NAME = "phonetics";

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
     * Calls ::sxm_phn_cfile_clean
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Phonetics.SXMError cleanCfile() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Current versions of the Phonetics tables. Indexes in Array are from the PhoneticsTable enum
     */
    public static class Versions extends CObject {
        public int[] versions;
    }
    /**
     * Calls ::sxm_phn_get_versions
     * @param output Current versions of the Phonetics tables. Indexes in Array are from the PhoneticsTable enum
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Phonetics.SXMError extractVersion(com.sxm.sxedl.Phonetics.Versions output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * See ::SXM_PHN_TABLES
     */
    public static enum PhoneticsTable {
        SXM_PHN_CHANNEL(0),
        SXM_PHN_CATEGORY(1),
        SXM_PHN_TRAFFIC(2),
        SXM_PHN_TEAMS(3),
        SXM_PHN_LEAGUES(4),
        SXM_PHN_ICHANNEL(5),
        SXM_PHN_ICATEGORY(6);

        private int value;

        private PhoneticsTable(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static PhoneticsTable fromValue(int typeCode) {
            for (PhoneticsTable c : PhoneticsTable.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static enum PhoneticsType {
        SXM_PHN_PRIMARY(0),
        SXM_PHN_ALTERNATE(1),
        SXM_PHN_ALL(2);

        private int value;

        private PhoneticsType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static PhoneticsType fromValue(int typeCode) {
            for (PhoneticsType c : PhoneticsType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class StringExParam extends CObject {
        public int id;
        /** Optional */
        public Integer lid;
        public com.sxm.sxedl.Phonetics.PhoneticsTable tid;
        public com.sxm.sxedl.Phonetics.PhoneticsType type;
    }

    /**
     * 
     */
    public static enum PhoneticsLanguage {
        SXM_PHN_ENGLISH(0),
        SXM_PHN_SPANISH(1),
        SXM_PHN_FRENCH(2);

        private int value;

        private PhoneticsLanguage(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static PhoneticsLanguage fromValue(int typeCode) {
            for (PhoneticsLanguage c : PhoneticsLanguage.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class Sampa extends CObject {
        /** Optional */
        public com.sxm.sxedl.Phonetics.PhoneticsLanguage lang;
        /** Optional */
        public String sampa;
    }

    /**
     * See ::SXMPhnObject
     */
    public static enum PhoneticsObjectType {
        SXM_PHN_ICAT_TYPE_CATEGORY(0),
        SXM_PHN_ICAT_TYPE_SUPERCATEGORY(1);

        private int value;

        private PhoneticsObjectType(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static PhoneticsObjectType fromValue(int typeCode) {
            for (PhoneticsObjectType c : PhoneticsObjectType.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * 
     */
    public static class PhnObject extends CObject {
        /** Optional */
        public Integer id;
        /** Optional */
        public int[] lgl;
        /** Optional */
        public com.sxm.sxedl.Phonetics.Sampa[] other;
        /** Optional */
        public com.sxm.sxedl.Phonetics.Sampa sampa;
        /** Optional */
        public com.sxm.sxedl.Phonetics.PhoneticsTable tid;
        /** Optional */
        public com.sxm.sxedl.Phonetics.PhoneticsObjectType type;
        /** Optional */
        public Integer version;
    }
    /**
     * Calls ::sxm_phn_begin ::sxm_phn_extract ::sxm_phn_end
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Phonetics.SXMError extractstring(com.sxm.sxedl.Phonetics.StringExParam input, com.sxm.sxedl.Phonetics.PhnObject output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class TableExParam extends CObject {
        /** Optional */
        public Integer num;
        public com.sxm.sxedl.Phonetics.PhoneticsTable tid;
    }

    /**
     * SX-9845-0322 Phonetics extract object
     */
    public static class PhoneticsExtractResult extends CObject {
        /** Optional */
        public com.sxm.sxedl.Phonetics.PhnObject[] data;
    }
    /**
     * Calls ::sxm_phn_begin ::sxm_phn_extract ::sxm_phn_end
     * @param output SX-9845-0322 Phonetics extract object
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Phonetics.SXMError extracttable(com.sxm.sxedl.Phonetics.TableExParam input, com.sxm.sxedl.Phonetics.PhoneticsExtractResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class DebugLevel extends CObject {
        public int level;
    }
    /**
     * Calls ::sxm_phonetics_get_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Phonetics.SXMError getDebugLevel(com.sxm.sxedl.Phonetics.DebugLevel output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_phn_request
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Phonetics.SXMError request() throws com.sxm.sxedl.DlException;  // HTTP Method: POST
    /**
     * Calls ::sxm_phonetics_set_debug.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Phonetics.SXMError setDebugLevel(com.sxm.sxedl.Phonetics.DebugLevel input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * Data service start params
     */
    public static class DataServiceStartParams extends CObject {
        /** Optional */
        public Integer dbgLvl;
    }
    /**
     * Calls ::sxm_phonetics_start
     * @param input Data service start params
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Phonetics.SXMError start(com.sxm.sxedl.Phonetics.DataServiceStartParams input) throws com.sxm.sxedl.DlException;  // HTTP Method: POST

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
        public com.sxm.sxedl.Phonetics.ServiceStatus service;
        /** Optional */
        public com.sxm.sxedl.Phonetics.ServiceSubStatus substate;
    }
    /**
     * Calls ::sxm_phonetics_status.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Phonetics.SXMError status(com.sxm.sxedl.Phonetics.Status output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_phonetics_stop.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Phonetics.SXMError stop() throws com.sxm.sxedl.DlException;  // HTTP Method: POST

    /**
     * 
     */
    public static class PhnTbl extends CObject {
        /** Optional */
        public Integer curver;
        /** Optional */
        public Integer newver;
    }

    /**
     * 
     */
    public static class PhnTD extends CObject {
        /** Optional */
        public Integer aumask;
        /** Optional */
        public Integer autrack;
        /** Optional */
        public Integer labels;
        /** Optional */
        public Integer version;
    }

    /**
     * 
     */
    public static class PhnTables extends CObject {
        /** Optional */
        public com.sxm.sxedl.Phonetics.PhnTbl[] tbl;
        /** Optional */
        public com.sxm.sxedl.Phonetics.PhnTD[] td;
    }
    /**
     * Calls ::sxm_phn_begin ::sxm_phn_extract ::sxm_phn_end
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Phonetics.SXMError tables(com.sxm.sxedl.Phonetics.PhnTables output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class Version extends CObject {
        public int version;
    }
    /**
     * Calls ::sxm_phonetics_get_version.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.Phonetics.SXMError version(com.sxm.sxedl.Phonetics.Version output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static class PhoneticsDataEvent extends CObject {
        /** Optional */
        public com.sxm.sxedl.Phonetics.PhoneticsTable tid;
        /** Optional */
        public Integer ver;
    }

    /**
     * See ::sxm_phn_request callback
     */
    public static class EvtDsPhoneticsData implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.phonetics.data";
        @Override
        public String getName() { return NAME; }

        public static class Data extends PhoneticsDataEvent {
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
     * See ::sxm_phn_start callback
     * This event notification is sticky, it is retransmitted to newly connected client.
     */
    public static class EvtDsPhoneticsStatus implements com.sxm.sxedl.SxmEvent {

        public static final String NAME = "sxm.ds.phonetics.status";
        @Override
        public String getName() { return NAME; }

        public static class Data extends DsStatusEvent {
        }
        private final Data mData = new Data();
        @Override
        public Data getData() { return mData; }
    }

    public static final Class<?> EVENTS[] = new Class<?>[]{
        EvtDsPhoneticsData.class,
        EvtDsPhoneticsStatus.class
    };
}
