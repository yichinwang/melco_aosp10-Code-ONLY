
/******************************************************************************/
/*                Copyright (c) 2016 Sirius XM Radio Inc.                     */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Radio Inc.                 */
/*                                                                            */
/******************************************************************************/
package com.sxm.sxedl;

public interface Dl {
    static final String SERVICE_NAME = "dl";
//-------------- ENUMS-----------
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
        SXM_ERR_OTHER(65520),
        SXM_ERR_PARAM(65521);

        private int value;

        private SXMError (int value) { this.value = value; }

        @com.fasterxml.jackson.annotation.JsonValue
        public int value() { return value; }

        public String toString() { return String.valueOf(value); }

        @com.fasterxml.jackson.annotation.JsonCreator
        public static SXMError fromValue(int typeCode) {
            for (SXMError c: SXMError.values())
                if (c.value == typeCode) return c;
            throw new IllegalArgumentException("Invalid type code: " + typeCode);
        }
    };


//-------------- STRUCTURES-----------
/** 
 * SXe DL version
 */ 
public static class DlVersion extends CObject {
    /** Optional */
    public String version;
    /** Optional */
    public String apiVersion;
    /** Optional */
    public Integer releaseMonth;
    /** Optional */
    public Integer releaseDay;
    /** Optional */
    public Integer releaseYear;
    /** Optional */
    public Integer minorVersion;
    /** Optional */
    public Integer majorVersion;
    /** Optional */
    public Integer incVersion;
}

//-------------- METHODS-----------
/** 
 * Returns SXe DL version
 */ 
public SXMError version(DlVersion output) throws DlException;  // HTTP Method: GET

}
