/******************************************************************************/
/*                Copyright (c) 2020 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/

package com.sxm.sxedl;
public interface States {

    static final String SERVICE_NAME = "states";

    /**
     * 
     */
    public static class ParamId extends CObject {
        public int id;
    }

    /**
     * State abbreviation/name for a given index
     */
    public static class StateAbbrNameResult extends CObject {
        public String result;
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
     * Calls ::sxm_states_abbr.
     * @param output State abbreviation/name for a given index
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.States.SXMError statesAbbr(com.sxm.sxedl.States.ParamId input, com.sxm.sxedl.States.StateAbbrNameResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * SXMPoint
     */
    public static class Point extends CObject {
        public double lat;
        public double lon;
    }

    /**
     * id: state index; point: point to check
     */
    public static class StateInsideIn extends CObject {
        public int id;
        public com.sxm.sxedl.States.Point point;
    }

    /**
     * TRUE if point is withing state, otherwise FALSE
     */
    public static class StateInsideResult extends CObject {
        public boolean result;
    }
    /**
     * Calls ::sxm_states_inside.
     * @param input id: state index; point: point to check
     * @param output TRUE if point is withing state, otherwise FALSE
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.States.SXMError statesInside(com.sxm.sxedl.States.StateInsideIn input, com.sxm.sxedl.States.StateInsideResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    /**
     * 
     */
    public static enum ChkLvl {
        CHECK_AT_STATE_MBR(0),
        CHECK_EACH_COUNTY_MBR(1);

        private int value;

        private ChkLvl(int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static ChkLvl fromValue(int typeCode) {
            for (ChkLvl c : ChkLvl.values()) {
                if (c.value == typeCode) return c;
            }
            throw new IllegalArgumentException("Invalid type code : " + typeCode);
        }
    }

    /**
     * SXMMBR
     */
    public static class MBR extends CObject {
        public com.sxm.sxedl.States.Point ll;
        public com.sxm.sxedl.States.Point ur;
    }

    /**
     * lvl: determines level of checking; mbr: bounding rectangle to be checked
     */
    public static class StateLookupIn extends CObject {
        public com.sxm.sxedl.States.ChkLvl lvl;
        public com.sxm.sxedl.States.MBR mbr;
    }

    /**
     * List of states/county are contained inside an mbr.
     */
    public static class StateLookupResult extends CObject {
        public int[] states;
    }
    /**
     * Calls ::sxm_states_lookup.
     * @param input lvl: determines level of checking; mbr: bounding rectangle to be checked
     * @param output List of states/county are contained inside an mbr.
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.States.SXMError statesLookup(com.sxm.sxedl.States.StateLookupIn input, com.sxm.sxedl.States.StateLookupResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET
    /**
     * Calls ::sxm_states_name.
     * @param output State abbreviation/name for a given index
     * @return See ::SXMResultCode.
     */
    public com.sxm.sxedl.States.SXMError statesName(com.sxm.sxedl.States.ParamId input, com.sxm.sxedl.States.StateAbbrNameResult output) throws com.sxm.sxedl.DlException;  // HTTP Method: GET

    public static final Class<?> EVENTS[] = new Class<?>[]{
    };
}
