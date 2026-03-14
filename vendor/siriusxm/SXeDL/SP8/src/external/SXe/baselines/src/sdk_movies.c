/************************************************************************
 *                                                                      *
 *            Build and Analyse the movies files                        *
 *            ==================================                        *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Create and dump tfile; analyse cfile                              *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "movies"

#include <locale.h>
#include "sdkfiles.h"

#define SDKFILES_BUILDER
#include "movies/sxm_movies_internal.h"
#undef SDKFILES_BUILDER

/* T-File */
#define MOVIES_TFILE_SCHEMA_VERSION         2
#define MOVIE_T_DATA_SIZE                   (1 << 19)
#define MOVIES_BLOCK_SIZE                   (4096) /* Optimized for size of ratings table */
#define MOVIES_ROOT_SIZE                    (MOVIES_BLOCK_SIZE * 2)
#define MOVIES_BLOCKS_COUNT                 (389)
#define MOVIES_MAX_RSYSVER                  (0xF)

#define MOVIES_BASELINE_AMEN_FIELD_LENGTH   (4)
#define MOVIES_PSV_LINE_SIZE_MAX            (1024)

#define MOVIES_BUFFER_SIZE                  (4000U)

/** Per-region data size limit, in bytes, including index data */
#define MOVIES_REGION_DATA_SIZE_MAX         (300000U)

/* Stand Alone Section */
#ifdef SDKFILES_STANDALONE_BUILD

/* TQL tables definition */
typedef struct 
{
    uint state, id;
    short ver;
    const char *name, *address,
               *city, *zip, *phone;
    double lat, lon;
    short amen1, amen2;
} Theater;

SXMTQL_TABLES()
    SXMTQL_TABLE(theaters)
        SXMTQL_COLUMN(state, INT, Theater, state)
        SXMTQL_COLUMN(id, INT, Theater, id)
        SXMTQL_COLUMN(ver, INT, Theater, ver)
        SXMTQL_COLUMN(name, STR, Theater, name)
        SXMTQL_COLUMN(address, STR, Theater, address)
        SXMTQL_COLUMN(city, STR, Theater, city)
        SXMTQL_COLUMN(zip, STR, Theater, zip)
        SXMTQL_COLUMN(phone, STR, Theater, phone)
        SXMTQL_COLUMN(lat, REAL, Theater, lat)
        SXMTQL_COLUMN(lon, REAL, Theater, lon)
        SXMTQL_COLUMN(amen1, INT, Theater, amen1)
        SXMTQL_COLUMN(amen2, INT, Theater, amen2)
    SXMTQL_TABLE_END()
SXMTQL_TABLES_END()

#endif /* #ifdef SDKFILES_STANDALONE_BUILD */

/*******************************************************************************
 *
 * Function    :  encode_movie_amen
 *
 * Description :  Encodes amenities character representation into the binary form.
 *
 * Parameters  :
 *          1  :  amen = 4 character string representing Amenities.
 *
 * Returns     :  Encoded amenities value.
 *
 * Note        :  Valid characters are 'U'=0, 'A'=1, 'B'=2, 'N'=3
 *
 ********************************************************************************/
static unsigned char encode_movie_amen(const char *amen)
{
    unsigned char ret = 0;
    int ix;

    if (strlen(amen) != MOVIES_BASELINE_AMEN_FIELD_LENGTH) {
        WARN_SDK("AMEN field (%s) size is invalid (%u != %u)",
            amen, strlen(amen), MOVIES_BASELINE_AMEN_FIELD_LENGTH);
        return 0;
    }

    for (ix = 0; ix < MOVIES_BASELINE_AMEN_FIELD_LENGTH; ix++)
    {
        ret = (unsigned char)(ret << 2);
        switch (amen[ix])
        {
            case 'A': ret |= 0x01; break;
            case 'B': ret |= 0x02; break;
            case 'N': ret |= 0x03; break;
            case 'U': break; /* Unknown */
            default:
                WARN_SDK("Unexpected AMEN value: %c from %s",
                    amen[ix], amen);
                break;
        }
    }

    return ret;
}

/*******************************************************************************
 *
 * Function    :  save_to_db
 *
 * Description :  Allocates new blocks for table and stores to database.
 *
 * Parameters  :
 *          1  :  pStream = pointer to the data stream
 *          2  :  stateID = State ID. (0 for ratings table)
 *          3  :  pRootIndex = pointer to the root index block
 *          4  :  pData = pointer to the index data or ratings.
 *          5  :  dataSize = Size of pData contents.
 *
 * Returns     :  SXM_E_OK on success
 *
 * Note        :
 *
 ********************************************************************************/
static int save_to_db( SXMTFileStream *pStream, int stateID,
                       ushort *pRootIndex, void *pData, size_t dataSize )
{
    int rc;
    uint start, blockc;

    /* Write the index area or ratings table to front of stream */
    sxm_tstream_write(pStream, pData, dataSize, TRUE);

    rc = sxm_tstream_commit(pStream, &start, &blockc);
    if (rc == SXM_E_OK) {
        pRootIndex[2 * stateID] = (ushort)start;
        pRootIndex[2 * stateID + 1] = (ushort)blockc;
        DEBUG_SDK("Saved %s (%3d) [%2u block(s) at %3u].",
            (stateID)?"StateID":"Ratings",
            stateID, blockc, start);

        rc = sxm_tstream_clean(pStream);
    }
    return rc;
}

static int build_theaters(SXMTFile *pDbFile, SxmCsvParser *pPsv, uint *pMaxVer)
{
    int rc = SXM_E_OK;
    SXMTFileStream *pStream = NULL;
    uint *theaterIndex; /* offset index (1 int/index). 
                           Index 0 contain last valid theater id */

    switch (0) { default: {

        ushort *pRootIndex = NULL;
        int iver, istate, iid, ilon, ilat, ia1, ia2, iname, iaddr, icity, izip, iphone;
        int prevState = -1;

        theaterIndex = (uint *)sxe_malloc(sizeof(uint) * (MOVIES_MAX_THID + 1));
        if (theaterIndex == NULL) {
            rc = SXM_E_NOMEM;
            PLOG_SDK("Failed to allocate block size %u",
                sizeof(uint) * (MOVIES_MAX_THID + 1));
            break;
        }

        memset(&theaterIndex[1], 0xff, sizeof(uint) * MOVIES_MAX_THID);
        theaterIndex[0] = 0;

        /* Read fields indexes */

        istate = sxm_csv_index(pPsv, "STATE");
        if (istate < 0) {
            WARN_SDK("Column 'STATE' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iver = sxm_csv_index(pPsv, "VER");
        if (iver < 0) {
            WARN_SDK("Column 'VER' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iid = sxm_csv_index(pPsv, "ID");
        if (iid < 0) {
            WARN_SDK("Column 'ID' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ilon = sxm_csv_index(pPsv, "LON");
        if (ilon < 0) {
            WARN_SDK("Column 'LON' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ilat = sxm_csv_index(pPsv, "LAT");
        if (ilat < 0) {
            WARN_SDK("Column 'LAT' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ia1 = sxm_csv_index(pPsv, "AMEN1");
        if (ia1 < 0) {
            WARN_SDK("Column 'AMEN1' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ia2 = sxm_csv_index(pPsv, "AMEN2");
        if (ia2 < 0) {
            WARN_SDK("Column 'AMEN2' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iname = sxm_csv_index(pPsv, "NAME");
        if (iname < 0) {
            WARN_SDK("Column 'NAME' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iaddr = sxm_csv_index(pPsv, "ADDR");
        if (iaddr < 0) {
            WARN_SDK("Column 'ADDR' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        icity = sxm_csv_index(pPsv, "CITY");
        if (icity < 0) {
            WARN_SDK("Column 'CITY' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        izip = sxm_csv_index(pPsv, "ZIP");
        if (izip < 0) {
            WARN_SDK("Column 'ZIP' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iphone = sxm_csv_index(pPsv, "PHONE");
        if (iphone < 0) {
            WARN_SDK("Column 'PHONE' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        /* Get pointer to index block */
        pRootIndex = (ushort*)sxm_tfile_root(pDbFile);
        if (NULL == pRootIndex) {
            WARN_SDK("Failed to get root data");
            rc = SXM_E_ERROR;
            break;
        }

        /* Create the stream for update */
        rc = sxm_tstream_create(pDbFile, &pStream);
        if (rc != SXM_E_OK)
        {
            WARN_SDK("Failed to create stream (%s)", sxm_sdk_format_result(rc));
            break;
        }

        while (SXM_E_OK == rc)
        {
            int ver ,state, id;
            fix lat, lon;
            const char *pText;

            rc = sxm_csv_next_line(pPsv);
            if (SXM_E_OK != rc)
            {
                if (SXM_E_NOENT == rc)
                {
                    rc = SXM_E_OK;
                }

                break;
            }

            /* Read and verify STATE */
            rc = sxm_csv_get_int_val(pPsv, (uint)istate, &state);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get STATE. Line: %u",
                          sxm_csv_current_line(pPsv));
                break;
            }

            if (!IS_IN_RANGE(state, 1, STATEGRID_MAX_STATE))
            {
                /* Ignore unsupported value */
                WARN_SDK("Unsupported STATE: %d. Line: %u",
                          state, sxm_csv_current_line(pPsv));
                continue;
            }

            /* Read and verify ID */
            rc = sxm_csv_get_int_val(pPsv, (uint)iid, &id);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get ID. Line: %u",
                          sxm_csv_current_line(pPsv));
                break;
            }

            if (!IS_IN_RANGE(id, 1, MOVIES_MAX_THID))
            {
                /* Ignore unsupported value */
                WARN_SDK("Unsupported theater ID: %d"
                          " in state %d. Line: %u",
                          id, state, sxm_csv_current_line(pPsv));
                continue;
            }

            /* Read and verify VER */
            rc = sxm_csv_get_int_val(pPsv, (uint)iver, &ver);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get VER. Line: %u",
                          sxm_csv_current_line(pPsv));
                break;
            }

            if (ver < 0)
            {
                /* Ignore unsupported value */
                WARN_SDK("Unsupported VER: %d. Line: %u",
                          ver, sxm_csv_current_line(pPsv));
                continue;
            }

            if ((uint)ver > *pMaxVer)
            {
                *pMaxVer = (uint)ver;
            }

            /* Regions in the files go in order,
                so if we see the region change,
                it's time to save the region data. */
            if (state != prevState)
            {
                if (prevState > 0)
                {
                    /* Check the whole Region's data size */
                    if (MOVIES_REGION_DATA_SIZE_MAX <=
                        (sxm_tstream_tell(pStream) + ((theaterIndex[0] + 1) * sizeof(uint)))) {

                        region_size_warning(prevState,
                                            (theaterIndex[0] + 1) * sizeof(uint),
                                            sxm_tstream_tell(pStream),
                                            MOVIES_REGION_DATA_SIZE_MAX);
                    }

                    rc = save_to_db(pStream, prevState,
                                    pRootIndex, theaterIndex,
                                    (theaterIndex[0] + 1) * sizeof(uint));
                    if (rc != SXM_E_OK)
                    {
                        WARN_SDK("Failed to save state %d (%s)",
                                 prevState, sxm_sdk_format_result(rc));
                        break;
                    }
                }

                /* Reset all the indices to 0XFF
                   and set [0] (the tally) to zero as well. */
                memset(&theaterIndex[1], 0xff, sizeof(uint) * MOVIES_MAX_THID);
                theaterIndex[0] = 0;

                prevState = state;
            }

            /* Read LAT */
            rc = sxm_csv_get_fix_val(pPsv, (uint)ilat, &lat);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get LAT. Line: %u",
                          sxm_csv_current_line(pPsv));
                break;
            }

            /* Read LON */
            rc = sxm_csv_get_fix_val(pPsv, (uint)ilon, &lon);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get LON. Line: %u",
                          sxm_csv_current_line(pPsv));
                break;
            }

            theaterIndex[id] = (uint)sxm_tstream_tell(pStream);
            sput4(pStream, lon);
            sput4(pStream, lat);
            sput2(pStream, (short)ver);
            pText = sxm_csv_str_val(pPsv, (uint)ia1, NULL);
            sput1(pStream, encode_movie_amen(pText));
            pText = sxm_csv_str_val(pPsv, (uint)ia2, NULL);
            sput1(pStream, encode_movie_amen(pText));

            pText = sxm_csv_str_val(pPsv, (uint)iname, NULL);
            if (strlen(pText) < SXM_MOVIES_NAME_SIZE_MAX)
            {
                sputs(pStream, pText);
            }
            else
            {
                char truncatedName[SXM_MOVIES_NAME_SIZE_MAX];
                memcpy(truncatedName, pText, SXM_MOVIES_NAME_SIZE_MAX - 1);
                truncatedName[SXM_MOVIES_NAME_SIZE_MAX - 1] = '\0';
                sputs(pStream, truncatedName);

                string_limit_warning("NAME", pText,
                                     SXM_MOVIES_NAME_SIZE_MAX,
                                     truncatedName,
                                     sxm_csv_current_line(pPsv));
            }

            pText = sxm_csv_str_val(pPsv, (uint)iaddr, NULL);
            if (strlen(pText) < SXM_MOVIES_ADDRESS_SIZE_MAX)
            {
                sputs(pStream, pText);
            }
            else
            {
                char truncatedAddress[SXM_MOVIES_ADDRESS_SIZE_MAX];
                memcpy(truncatedAddress, pText, SXM_MOVIES_ADDRESS_SIZE_MAX - 1);
                truncatedAddress[SXM_MOVIES_ADDRESS_SIZE_MAX - 1] = '\0';
                sputs(pStream, truncatedAddress);

                string_limit_warning("ADDR", pText,
                                     SXM_MOVIES_ADDRESS_SIZE_MAX,
                                     truncatedAddress,
                                     sxm_csv_current_line(pPsv));
            }

            pText = sxm_csv_str_val(pPsv, (uint)icity, NULL);
            if (strlen(pText) < SXM_MOVIES_CITY_SIZE_MAX)
            {
                sputs(pStream, pText);
            }
            else
            {
                char truncatedCity[SXM_MOVIES_CITY_SIZE_MAX];
                memcpy(truncatedCity, pText, SXM_MOVIES_CITY_SIZE_MAX - 1);
                truncatedCity[SXM_MOVIES_CITY_SIZE_MAX - 1] = '\0';
                sputs(pStream, truncatedCity);

                string_limit_warning("CITY", pText,
                                     SXM_MOVIES_CITY_SIZE_MAX,
                                     truncatedCity,
                                     sxm_csv_current_line(pPsv));
            }

            pText = sxm_csv_str_val(pPsv, (uint)izip, NULL);
            if (strlen(pText) < SXM_MOVIES_ZIP_SIZE_MAX)
            {
                sputs(pStream, pText);
            }
            else
            {
                char truncatedZip[SXM_MOVIES_ZIP_SIZE_MAX];
                memcpy(truncatedZip, pText, SXM_MOVIES_ZIP_SIZE_MAX - 1);
                truncatedZip[SXM_MOVIES_ZIP_SIZE_MAX - 1] = '\0';
                sputs(pStream, truncatedZip);

                string_limit_warning("ZIP", pText,
                                     SXM_MOVIES_ZIP_SIZE_MAX,
                                     truncatedZip,
                                     sxm_csv_current_line(pPsv));
            }

            /* Verify phone format */
            pText = sxm_csv_str_val(pPsv, (uint)iphone, NULL);
            if (strlen(pText) < SXM_MOVIES_PHONE_SIZE_MAX)
            {
                sputs(pStream, pText);
            }
            else
            {
                char truncatedPhone[SXM_MOVIES_PHONE_SIZE_MAX];
                memcpy(truncatedPhone, pText, SXM_MOVIES_PHONE_SIZE_MAX - 1);
                truncatedPhone[SXM_MOVIES_PHONE_SIZE_MAX - 1] = '\0';
                sputs(pStream, truncatedPhone);

                string_limit_warning("PHONE", pText,
                                     SXM_MOVIES_PHONE_SIZE_MAX,
                                     truncatedPhone,
                                     sxm_csv_current_line(pPsv));
            }

            /* Align to the next unit */
            salign(pStream, sizeof(uint));

            /* Index[0] is our "max index"/"max # of records" */
            if ((uint)id > theaterIndex[0])
            {
                theaterIndex[0] = (uint)id;
            }
        }

        if ((rc == SXM_E_OK) && (prevState > 0))
        {
            /* Check the whole Region's data size */
            if (MOVIES_REGION_DATA_SIZE_MAX <=
                (sxm_tstream_tell(pStream) + ((theaterIndex[0] + 1) * sizeof(uint)))) {

                region_size_warning(prevState,
                                    (theaterIndex[0] + 1) * sizeof(uint),
                                    sxm_tstream_tell(pStream),
                                    MOVIES_REGION_DATA_SIZE_MAX);
            }

            rc = save_to_db(pStream, prevState,
                            pRootIndex, theaterIndex,
                            (theaterIndex[0] + 1) * sizeof(uint));
            if (rc != SXM_E_OK)
            {
                WARN_SDK("Failed to save state %d (%s)",
                         prevState, sxm_sdk_format_result(rc));
            }
        }

    }} /* switch(0) { default: { */

    if (NULL != pStream)
    {
        sxm_tstream_destroy(pStream);
    }

    if (NULL != theaterIndex)
    {
        sxe_free(theaterIndex);
    }

    return rc;
}

static int build_ratings(SXMTFile *pDbFile, SxmCsvParser *pPsv)
{
    int rc = SXM_E_OK;
    byte *pData = NULL;
    SXMTFileStream *pStream = NULL;

    switch(0) { default: {

        ushort *pRootIndex = NULL;
        int irsysver, iscode, istext, ircode, irtext;
        int maxver = 0;

        /* Reset all the valid fields to 0 and rsysver to an invalid value. */
        pData = (byte*)sxe_calloc(1, MOVIES_RATINGS_SIZE);
        if (pData == NULL)
        {
            WARN_SDK("Failed to allocate 'data'");
            rc = SXM_E_NOMEM;
            break;
        }

        /* Read fields indexes */

        irsysver = sxm_csv_index(pPsv, "RSYSVER");
        if (irsysver < 0) {
            WARN_SDK("Column 'RSYSVER' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iscode = sxm_csv_index(pPsv, "SCODE");
        if (iscode < 0) {
            WARN_SDK("Column 'SCODE' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        istext = sxm_csv_index(pPsv, "STEXT");
        if (istext < 0) {
            WARN_SDK("Column 'STEXT' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ircode = sxm_csv_index(pPsv, "RCODE");
        if (ircode < 0) {
            WARN_SDK("Column 'RCODE' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        irtext = sxm_csv_index(pPsv, "RTEXT");
        if (irtext < 0) {
            WARN_SDK("Column 'RTEXT' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        /* Get pointer to index block */
        pRootIndex = (ushort*)sxm_tfile_root(pDbFile);
        if (NULL == pRootIndex) {
            WARN_SDK("Failed to get root data");
            rc = SXM_E_ERROR;
            break;
        }

        /* Create the stream for update */
        rc = sxm_tstream_create(pDbFile, &pStream);
        if (rc != SXM_E_OK)
        {
            WARN_SDK("Failed to create stream (%s)", sxm_sdk_format_result(rc));
            break;
        }

        while (SXM_E_OK == rc)
        {
            int rsysver, scode, rcode;
            char *pTextPointer = NULL;
            const char *pReadText = NULL;

            rc = sxm_csv_next_line(pPsv);
            if (SXM_E_OK != rc)
            {
                if (SXM_E_NOENT == rc)
                {
                    rc = SXM_E_OK;
                }

                break;
            }

            /* Read and verify RSYSVER */
            rc = sxm_csv_get_int_val(pPsv, (uint)irsysver, &rsysver);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get RSYSVER. Line: %u",
                          sxm_csv_current_line(pPsv));
                break;
            }

            if (!IS_IN_RANGE(rsysver, 0, MOVIES_MAX_RSYSVER))
            {
                WARN_SDK("Unsupported RSYSVER: %d. Line: %u",
                          rsysver, sxm_csv_current_line(pPsv));
                continue;
            }

            /* Read and verify SCODE */
            rc = sxm_csv_get_int_val(pPsv, (uint)iscode, &scode);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get SCODE. Line: %u",
                          sxm_csv_current_line(pPsv));
                break;
            }

            if (!IS_IN_RANGE(scode, 0, MOVIES_MAX_SCODE))
            {
                WARN_SDK("Unsupported SCODE: %d. Line: %u",
                          scode, sxm_csv_current_line(pPsv));
                continue;
            }

            /* Read and verify RCODE */
            rc = sxm_csv_get_int_val(pPsv, (uint)ircode, &rcode);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get RCODE. Line: %u",
                          sxm_csv_current_line(pPsv));
                break;
            }

            if (!IS_IN_RANGE(rcode, 0, MOVIES_MAX_RCODE))
            {
                WARN_SDK("Unsupported RCODE: %d. Line: %u",
                          rcode, sxm_csv_current_line(pPsv));
                continue;
            }

            /* Read and verify STEXT */
            pReadText = sxm_csv_str_val(pPsv, (uint)istext, NULL);
            pTextPointer = (char*)(pData + 1 + (scode * MOVIES_RATINGS_ROW_SZ));
            if (*pTextPointer != '\0')
            {
                /* Exisiting Scode */
                if (strncmp(pTextPointer, pReadText, MOVIES_MAX_SCODE_TEXT) != 0)
                {
                    WARN_SDK("STEXT mismatch: %s != %s. Line: %u",
                              pReadText, pTextPointer, sxm_csv_current_line(pPsv));
                    rc = SXM_E_ERROR;
                    break;
                }
            }
            else
            {
                /* New Scode */
                strncpy(pTextPointer, pReadText, MOVIES_MAX_SCODE_TEXT - 1);
                pTextPointer[MOVIES_MAX_SCODE_TEXT - 1] = '\0';
                if (strlen(pReadText) >= MOVIES_MAX_SCODE_TEXT)
                {
                    string_limit_warning("STEXT", pReadText,
                                         MOVIES_MAX_SCODE_TEXT,
                                         pTextPointer,
                                         sxm_csv_current_line(pPsv));
                }
            }

            /* Read and verify RTEXT */
            pReadText = sxm_csv_str_val(pPsv, (uint)irtext, NULL);
            pTextPointer += MOVIES_MAX_SCODE_TEXT + (rcode * MOVIES_MAX_RCODE_TEXT);
            if (*pTextPointer != '\0')
            {
                /* Exisiting Rcode */
                WARN_SDK("SCODE %d: RCODE %d already defined. Line: %u",
                          scode, rcode, sxm_csv_current_line(pPsv));
                rc = SXM_E_ERROR;
                break;
            }
            else
            {
                /* New Rcode */
                strncpy(pTextPointer, pReadText, MOVIES_MAX_RCODE_TEXT - 1);
                pTextPointer[MOVIES_MAX_RCODE_TEXT - 1] = '\0';
                if (strlen(pReadText) >= MOVIES_MAX_RCODE_TEXT)
                {
                    string_limit_warning("RTEXT", pReadText,
                                         MOVIES_MAX_RCODE_TEXT,
                                         pTextPointer,
                                         sxm_csv_current_line(pPsv));
                }
            }

            if (rsysver > maxver)
            {
                maxver = rsysver;
            }
        }

        if (SXM_E_OK == rc)
        {
            pData[0] = (byte)maxver;
            rc = save_to_db(pStream, 0, pRootIndex, pData, MOVIES_RATINGS_SIZE);
            if (rc != SXM_E_OK)
            {
                WARN_SDK("Failed to save ratings table (%s)", sxm_sdk_format_result(rc));
            }
        }

    }} /* switch(0) { default: { */

    if (NULL != pStream)
    {
        sxm_tstream_destroy(pStream);
    }

    if (NULL != pData)
    {
        sxe_free(pData);
    }

    return rc;
}

typedef struct
{
    SXMTFile *pDbFile;
    uint maxVersion;
    const SXMFilesInput *pFilesInput;
    BOOL ratingsFound;
} MoviesSdkFilesInputData;

static int movies_files_input_callback(const SXMFilesInputProps *pProps,
                                       const SXMFilesInputRecord *pRecord,
                                       void *pUserData)
{
    int rc = SXM_E_OK;
    SxmCsvParser *pPsvParser = NULL;
    MoviesSdkFilesInputData *pInputData = (MoviesSdkFilesInputData*)pUserData;

    if (pInputData->ratingsFound == FALSE) {
        const SXMFilesInputRecord *pRatingsRecord;
        rc = sxm_files_input_find(pInputData->pFilesInput, "rating",
            &pRatingsRecord);
        if (SXM_E_OK == rc) {
            pInputData->ratingsFound = TRUE;
            /* Create PSV parser */
            rc = sdkfiles_create_buffer_psv_parser(pRatingsRecord, '|',
                MOVIES_PSV_LINE_SIZE_MAX,
                &pPsvParser);
            if (rc == SXM_E_OK) {
                rc = build_ratings(pInputData->pDbFile, pPsvParser);
                sxm_csv_delete(pPsvParser);
            }
        }
        else {
            PLOG_SDK("Failed to find ratings data (%s)", sxm_sdk_format_result(rc));
        }

        if (rc != SXM_E_OK) {
            return rc;
        }
    }

    /* Create PSV parser */
    rc = sdkfiles_create_buffer_psv_parser(pRecord, '|',
                                  MOVIES_PSV_LINE_SIZE_MAX,
                                  &pPsvParser);
    if (SXM_E_OK == rc) {

        if (NULL != strstr(pProps->pFileName, "theater"))
        {
            rc = build_theaters(pInputData->pDbFile, pPsvParser,
                                &pInputData->maxVersion);
        }
        else if (NULL != strstr(pProps->pFileName, "rating"))
        {
            /* return OK since ratings already processed */;
            rc = SXM_E_OK; 
        }
        else
        {
            WARN_SDK("Unsupported Movies baseline: %s", pProps->pFileName);
            rc = SXM_E_INVAL;
        }

        /* in case if input data is too large to be saved into DB, we return SXM_E_OK here
           to generate DB anyway */
        if (rc == SXM_E_NOMEM) {
            rc = SXM_E_OK;
        }

        sxm_csv_delete(pPsvParser);
    }

    return rc;
}

int movies_build(const SXMFilesInput *pFilesInput, SXMMakePathCallback_t makePath,
    int version)
{
    int rc = SXM_E_OK;
    MoviesSdkFilesInputData filesInputData;

    memset(&filesInputData, 0, sizeof(MoviesSdkFilesInputData));

    switch (0) { default: {

        SXMTFileStat st;

        filesInputData.pFilesInput = pFilesInput;

        filesInputData.pDbFile =
            sxm_tfile_create(MOVIES_SERVICE_DB_FILE_TYPE,
                             MOVIES_SERVICE_NAME,
                             MOVIES_SERVICE_DATABASE_NAME,
                             MOVIES_SERVICE_NAME,
                             STATEGRID_PACK_VERSION(MOVIES_TFILE_SCHEMA_VERSION),
                             SXM_TFILE_VERSION,
                             MOVIES_ROOT_SIZE,
                             MOVIES_BLOCKS_COUNT,
                             MOVIES_BLOCK_SIZE, makePath, &rc);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to create DB tfile (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_start(filesInputData.pDbFile);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to start transaction (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* Enumarate psv files */
        rc = sxm_files_input_enumerate(pFilesInput, "psv",
                                       movies_files_input_callback,
                                       &filesInputData);
        if (SXM_E_OK != rc) {
            WARN_SDK("Input files enumeration failed (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* Set specified DB version if required */
        if ((version != -1) && ((uint)version > filesInputData.maxVersion)){
            filesInputData.maxVersion = (uint)version;
        }

        rc = sxm_tfile_update_version(filesInputData.pDbFile,
                                      filesInputData.maxVersion);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to update DB version (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_commit(filesInputData.pDbFile);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to commit DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_stat(filesInputData.pDbFile, &st);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        DEBUG_SDK("\n%s tfile statistics\n"
                  "-------------------------------------------------------------------\n"
                  "  Version: %u\n"
                  "   Schema: %u/%u\n"
                  " Capacity: %u block(s) by %u byte(s), used %u block(s) [%u%%]\n"
                  "-------------------------------------------------------------------\n",
                  MOVIES_SERVICE_NAME, st.dversion, STATEGRID_EXTRACT_SERVICE_SCHEMA(st.dschema),
                  STATEGRID_EXTRACT_OWN_SCHEMA(st.dschema), st.fsize, st.ubsize,
                  st.usize, (st.usize * 100) / st.fsize);
    }}

    if (NULL != filesInputData.pDbFile)
    {
        sxm_tfile_close(filesInputData.pDbFile);
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  movies_ver
*
* Description :  Parses input file names to get version
*
* Parameters  :
*          1  :  pSource = pointer to file name with path
*          2  :  isArchive = TRUE if passed file name is archive
*          3  :  pUserData = pointer to version variable
*
* Returns     :  Nothing
*
********************************************************************************/
void movies_ver(const char *pSource, BOOL isArchive, void *pUserData) {
    const char *start;
    int *pVersion = (int *)pUserData;
    const char *pFileName = sdkfiles_get_file_name_pointer(pSource);

    UNUSED_VAR(isArchive);

    start = strpbrk(pFileName, "0123456789");
    if (NULL != start) {
        int ver = atoi(start);
        if (*pVersion < ver) {
            *pVersion = ver;
        }
    }

    return;
}

#ifdef SDKFILES_STANDALONE_BUILD
/*******************************************************************************
 *
 * Function    :  movies_check_tfile
 *
 * Description :  Processes a movies service T-file and displays its contents.
 *
 * Parameters  :
 *          1  :  in = filename to check (-t parameter).
 *          2  :  query = tql query
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
void movies_check_tfile(const char *query, SXMMakePathCallback_t makePath)
{
    SXMTqlStatement tql = NULL;
    SXMTFile *dbfile = NULL;
    SXMTFileStat st;
    const char *amen_field = "UABN";

    switch (0) { default: {
        uint dbschema;
        uint i, j, *dbr;
        char *rec;
        char strValue[32];
        Theater theater;
        ushort *pRootIndexBlock;
        byte *dp, *pRating;
        int rc = SXM_E_OK;

        if (NULL != query)
        {
            if (SXM_E_OK != sxm_tql_statement(&tql, SXMTQL_DEFAULT_INTERFACE,
                                              query, SXMTQL_SERVICE_TABLES))
            {
                WARN_SDK("Failed to create statement for TQL query %s", query);
                break;
            }
            else if (NULL == tql)
            {
                break;
            }
        }

        dbfile = sxm_tfile_open_cust(MOVIES_SERVICE_DB_FILE_TYPE,
                                     MOVIES_SERVICE_NAME,
                                     MOVIES_SERVICE_DATABASE_NAME, "rb",
                                     MOVIES_SERVICE_NAME, &dbschema,
                                     makePath, &rc);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to open DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_stat(dbfile, &st);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        DEBUG_SDK("\n%s tfile statistics\n"
                  "-------------------------------------------------------------------\n"
                  "  Version: %u\n"
                  "   Schema: %u/%u\n"
                  " Capacity: %u block(s) by %u byte(s), used %u block(s) [%u%%]\n"
                  "-------------------------------------------------------------------\n",
                  MOVIES_SERVICE_NAME, st.dversion, STATEGRID_EXTRACT_SERVICE_SCHEMA(st.dschema),
                  STATEGRID_EXTRACT_OWN_SCHEMA(st.dschema), st.fsize, st.ubsize,
                  st.usize, (st.usize * 100) / st.fsize);

        if (dbschema != STATEGRID_PACK_VERSION(MOVIES_TFILE_SCHEMA_VERSION)) {
            WARN_SDK("Unsupported schema version %u, Grid %u",
                STATEGRID_EXTRACT_SERVICE_SCHEMA(dbschema),
                STATEGRID_EXTRACT_OWN_SCHEMA(dbschema));
            break;
        }

        pRootIndexBlock = (ushort *)sxm_tfile_root(dbfile);
        if (NULL == pRootIndexBlock) {
            WARN_SDK("Failed to access memory for root!");
            break;
        }

        setlocale (LC_ALL,"English_United States.1252");

        /* Read the Ratings blocks */
        DEBUG_SDK("Ratings System data:  ");
        dp = (byte*)sxm_tfile_alloc_and_read(dbfile, pRootIndexBlock[0], pRootIndexBlock[1], NULL, &rc);
        if (NULL == dp) {
            WARN_SDK("Failed to load %u block(s) from %u (%s)",
                pRootIndexBlock[1], pRootIndexBlock[0], sxm_sdk_format_result(rc));
            break;
        }
        else
        {
            DEBUG_SDK("(Version: %d, Offset: %u, Count: %u)\n",
                   (int)dp[0], pRootIndexBlock[0], pRootIndexBlock[1]);

            for (i = 0; i <= MOVIES_MAX_SCODE; i++)
            {
                pRating = dp + 1 + (i * MOVIES_RATINGS_ROW_SZ);
                if (*pRating != 0)
                {
                    memset(strValue, 0, sizeof(strValue));
                    strncpy(strValue, (char *)pRating, MOVIES_MAX_SCODE_TEXT - 1);
                    DEBUG_SDK("    Scode[%d]: %s", i, strValue);
                    pRating += MOVIES_MAX_SCODE_TEXT;
                    for (j = 0; j <= MOVIES_MAX_RCODE; j++)
                    {
                        if (*pRating != 0)
                        {
                            memset(strValue, 0, sizeof(strValue));
                            strncpy(strValue, (char *)pRating, MOVIES_MAX_RCODE_TEXT - 1);
                            DEBUG_SDK("      Rcode[%d]: %s", j, strValue);
                        }
                        pRating += MOVIES_MAX_RCODE_TEXT;
                    }
                }
            }

            sxe_free((void*)dp);
            dp = NULL;
        }

        /* Read the state data */
        if (NULL == tql) {
            DEBUG_SDK("\nTheater data:");
        }
        for (theater.state = 1; theater.state <= STATEGRID_MAX_STATE; theater.state++)
        {
            ushort bs = pRootIndexBlock[2*theater.state];
            ushort bc = pRootIndexBlock[(2*theater.state)+1];

            if  (bc > 0)
            {
                if (NULL == tql) {
                    DEBUG_SDK("      State %6d:     Offset %6u     Count %6u", theater.state, bs, bc);
                }

                /* Load region's data */
                dbr = (uint*)sxm_tfile_alloc_and_read(dbfile, bs, bc, NULL, &rc);
                if (NULL == dbr) {
                    rc = SXM_E_PIPE;
                    WARN_SDK("Failed to load %u block(s) from %u (%s)",
                             bc, bs, sxm_sdk_format_result(rc));
                    break;
                }
                else
                {
                    for  (j = 1; j <= dbr[0]; j++)
                    {
                        if  (dbr[j] != SXM_DB_INVALID_ENTRY) 
                        {
                            rec = (char *)dbr + (dbr[0]+1)*4 + dbr[j];

                            theater.id = j;
                            theater.lon = fix2float(*(int *)(void*)rec);
                            theater.lat = fix2float(*(int *)(void*)(rec+4));
                            theater.ver = *(short *)(void*)(rec+8);
                            theater.amen1 = *(unsigned char *)(rec+10);
                            theater.amen2 = *(unsigned char *)(rec+11);
                            rec += 12;
                            theater.name = (const char*)rec;
                            rec += strlen(rec)+1;
                            theater.address = (const char*)rec;
                            rec += strlen(rec)+1;
                            theater.city = (const char*)rec;
                            rec += strlen(rec)+1;
                            theater.zip = (const char*)rec;
                            rec += strlen(rec)+1;
                            theater.phone = (const char*)rec;

                            if (NULL != tql)
                            {
                                rc = sxm_tql_evaluate(tql, &theater);
                                if (rc != SXM_E_OK)
                                {
                                    if (rc == SXM_E_NOENT)
                                    {
                                        rc = SXM_E_OK;
                                    }
                                    else
                                    {
                                        WARN_SDK("Failed to evaluate TQL statement (%d)", rc);
                                        break;
                                    }
                                }
                            }
                            else
                            {
                                char amen_str[9];
                                int px = 0, ix;
                                for (ix = 6; ix >= 0; ix -= 2)
                                    amen_str[px++] = amen_field[(theater.amen1 >> ix) & 3];
                                for (ix = 6; ix >= 0; ix -= 2)
                                    amen_str[px++] = amen_field[(theater.amen2 >> ix) & 3];
                                amen_str[px] = 0;

                                DEBUG_SDK("            [%d]: %f %f v%d a=0x%02x%02x[%s]\n '%s' '%s' '%s' '%s' '%s'",
                                    theater.id,  theater.lon, theater.lat, theater.ver, theater.amen1, theater.amen2,
                                    amen_str, theater.name, theater.address, theater.city, theater.zip, theater.phone);
                            }
                        }
                    }

                    sxe_free((void*)dbr);
                    dbr = NULL;
                }

                if (SXM_E_OK != rc)
                {
                    break;
                }
            }

            if (SXM_E_OK != rc)
            {
                break;
            }
        }
    }}

    if (NULL != dbfile)
    {
        sxm_tfile_close(dbfile);
    }

    if (NULL != tql)
    {
        sxm_tql_statement_destroy(tql);
    }
}

/*******************************************************************************
 *
 * Function    :  movies_check_cfile
 *
 * Description :  Processes a movies service C-file and displays its contents.
 *
 * Parameters  :
 *          1  :  makePath = function to generate path to CFile
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
void movies_check_cfile(SXMMakePathCallback_t makePath)
{
    pMovieDescriptions pDesc = NULL;
    char *pName = NULL;
    char *pActor = NULL;
    char *pSyn = NULL;
    pMoviesFavPersData pPPOI = NULL;
    int runtime;
    byte xref[256];
    int rc;
    SXMCFile *cfile;
    char *buffer = NULL;

    switch (0) { default:
    {
        SXMCFileRootBlock root;
        size_t sizep;
        SXMStateGridBaseLine *gridbase = NULL;
        uint ix, jx, idx, user, schema, length, count;
        SXMSXeTime_t ts;
        SXMTime t;

        cfile = sxm_cfile_open_ro(MOVIES_SERVICE_NAME, MOVIES_CFILE_NAME,
            makePath);
        if (cfile == NULL)
        {
            PLOG_SDK("Failed to open Movies CFile");
            break;
        }

        rc = sxm_cfile_load_root(cfile, &root);
        if (rc != SXM_E_OK)
        {
            PLOG_SDK("Failed to load Movies CFile root (%s)", sxm_sdk_format_result(rc));
        }

        rc = sxm_cfile_check_format(&root, MOVIES_SERVICE_NAME, &schema);
        if (rc != SXM_E_OK)
        {
            PLOG_SDK("Failed to verify CFile format (%s)", sxm_sdk_format_result(rc));
        }

        if (schema != MOVIES_CFILE_SCHEMA_VERSION)
        {
            PLOG_SDK("Unsupported schema version (expected %u but file has %u)",
                MOVIES_CFILE_SCHEMA_VERSION, schema);
            break;
        }
        else
        {
            DEBUG_SDK("Schema version is correct: %u", schema);
        }

        buffer = (char *)sxe_malloc(MOVIES_BUFFER_SIZE);
        if (buffer == NULL)
        {
            PLOG_SDK("Cannot get buffer for CFile description");
            break;
        }

        sizep = sxm_cfile_describe(&root, MOVIES_BUFFER_SIZE, buffer);
        if (sizep <= 0)
        {
            PLOG_SDK("Cannot get CFile description");
            break;
        }

        DEBUG_SDK("%s", buffer);

        rc = sxm_cfile_uget(&root, 0, &user);
        if (rc != SXM_E_OK)
        {
            PLOG_SDK("Cannot get CFile user data");
            break;
        }

        DEBUG_SDK("\nUser Fields:");
        DEBUG_SDK("     State: %u", user);

        rc = sxm_cfile_uget(&root, 1, &user);
        if (rc != SXM_E_OK)
        {
            PLOG_SDK("Cannot get CFile user data");
            break;
        }

        DEBUG_SDK("   Version: %u", user);

        /* Sections 0..1 (Baseline) */
        rc = sxm_cfile_alloc_and_load_section(cfile, &root, 
            MOVIES_CFILE_SECT_BASE, (void**)&gridbase);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to load section %u (%s)", 
                MOVIES_CFILE_SECT_BASE, sxm_sdk_format_result(rc));
            break;
        }
        DEBUG_SDK("\nSections 0..1 (Baseline)");
        for (ix = 0; ix < STATEGRID_MAX_STATE_COUNT; ix++)
        {
            DEBUG_SDK("    [%u]:  region %d", ix, gridbase[ix].region);
            for (jx = 0; jx < STATEGRID_MAX_AU_PER_STATE; jx++)
                DEBUG_SDK("        [%2u]:  pktix %u crc %08x pl %u", jx,
                    gridbase[ix].safe[jx].pktix, gridbase[ix].safe[jx].crc,
                    gridbase[ix].safe[jx].pl);
        }
        sxe_free(gridbase);
        gridbase = NULL;

        /* Sections 2..5 (Movie Descriptions CARID 0) */
        DEBUG_SDK("\nSections 2..5 (Movie Descriptions CARID 0)");
        rc = sxm_cfile_alloc_and_load_section(cfile, &root,
            MOVIES_CFILE_SECT_DESC, (void**)&pDesc);
        if (rc != SXM_E_OK)
        {
            PLOG_SDK("Failed to load section %u (%s)",
                MOVIES_CFILE_SECT_DESC, sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_cfile_alloc_and_load_section(cfile, &root,
            MOVIES_CFILE_SECT_NAMETEXT, (void**)&pName);
        if (rc != SXM_E_OK)
        {
            PLOG_SDK("Failed to load section %u (%s)",
                MOVIES_CFILE_SECT_NAMETEXT, sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_cfile_alloc_and_load_section(cfile, &root,
            MOVIES_CFILE_SECT_ACTORTEXT, (void**)&pActor);
        if (rc != SXM_E_OK)
        {
            PLOG_SDK("Failed to load section %u (%s)",
                MOVIES_CFILE_SECT_ACTORTEXT, sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_cfile_alloc_and_load_section(cfile, &root,
            MOVIES_CFILE_SECT_SYNTEXT, (void**)&pSyn);
        if (rc != SXM_E_OK)
        {
            PLOG_SDK("Failed to load section %u (%s)",
                MOVIES_CFILE_SECT_SYNTEXT, sxm_sdk_format_result(rc));
            break;
        }

        DEBUG_SDK("\nMovie Description header:");
        rc = sxm_cfile_version(&root, MOVIES_CFILE_SECT_DESC);
        if (rc < 0)
        {
            WARN_SDK("Failed to get version for section %u (rc=%d)",
                     MOVIES_CFILE_SECT_DESC, rc);
        }
        else
        {
            DEBUG_SDK("   Movie Desc Ver: %d", rc);
        }

        DEBUG_SDK("   Rating Sys Ver: %d", pDesc->rsys_ver);

        ts = sxm_cfile_timestamp(&root, MOVIES_CFILE_SECT_DESC);
        if (ts == 0)
        {
            WARN_SDK("Failed to get timestamp for section %u",
                     MOVIES_CFILE_SECT_DESC);
        }
        else
        {
            sxm_sxe_time_decode(ts, &t);
            DEBUG_SDK("         Timetamp: %04u-%02u-%02u %02u:%02u", t.year,
                t.mon, t.day, t.hour, t.min);
        }

        DEBUG_SDK("         Language: %d", pDesc->lang);
        DEBUG_SDK("      Rating Maps: %d", pDesc->num_rmaps);

        DEBUG_SDK("\nText Area Utilization:");

        length = sxm_cfile_length(&root, MOVIES_CFILE_SECT_NAMETEXT);
        if (length == 0)
        {
            WARN_SDK("Failed to get length for section %u",
                     MOVIES_CFILE_SECT_NAMETEXT);
        }
        else
        {
            count = sxm_cfile_count(&root, MOVIES_CFILE_SECT_NAMETEXT);
            DEBUG_SDK("    Movie Name[2]: %d %%", 100 - (((length *
                (uint)SXM_ARCH_FILE_SECTOR_SIZE) - count) * 100U / 
                (length * (uint)SXM_ARCH_FILE_SECTOR_SIZE)));
        }

        length = sxm_cfile_length(&root, MOVIES_CFILE_SECT_ACTORTEXT);
        if (length == 0)
        {
            WARN_SDK("Failed to get length for section %u",
                     MOVIES_CFILE_SECT_ACTORTEXT);
        }
        else
        {
            count = sxm_cfile_count(&root, MOVIES_CFILE_SECT_ACTORTEXT);
            DEBUG_SDK("    Actor List[3]: %d %%", 100 - (((length *
                (uint)SXM_ARCH_FILE_SECTOR_SIZE) - count) * 100U /
                (length * (uint)SXM_ARCH_FILE_SECTOR_SIZE)));
        }

        length = sxm_cfile_length(&root, MOVIES_CFILE_SECT_SYNTEXT);
        if (length == 0)
        {
            WARN_SDK("Failed to get length for section %u",
                     MOVIES_CFILE_SECT_SYNTEXT);
        }
        else
        {
            count = sxm_cfile_count(&root, MOVIES_CFILE_SECT_SYNTEXT);
            DEBUG_SDK("      Synopsis[4]: %d %%", 100 - (((length *
                (uint)SXM_ARCH_FILE_SECTOR_SIZE) - count) * 100U /
                (length * (uint)SXM_ARCH_FILE_SECTOR_SIZE)));
        }

        /* Print header */
        DEBUG_SDK("\nRatings Maps:");
        DEBUG_SDK("------------------------------");
        DEBUG_SDK("|%*s|%*s|%*s|", 8, "INDEX", 9, "RMAP ID", 9, "SCODE");
        DEBUG_SDK("------------------------------");
        for (ix = 0; ix < pDesc->num_rmaps; ix++)
        {
            /* Print values */
            DEBUG_SDK("|[%*u]|%*u|%*u|", 6, ix, 9, pDesc->rmap[ix].rmapid, 9,
                pDesc->rmap[ix].scode);
            /* Print footer */
            DEBUG_SDK("------------------------------");
        }

        /* Print Crossref table */
        memset(xref, MOVIES_MAX_MVID, sizeof(xref));
        for (ix = 0; ix < pDesc->mv_cnt; ix++)
        {
            xref[pDesc->Movie[ix].mvid] = (byte)ix;
        }

        DEBUG_SDK("\nMovie ID xref:");
        DEBUG_SDK("--------------------------------------"
            "-----------------------------------------------");
        DEBUG_SDK("|    |%5X|%5X|%5X|%5X|%5X|%5X|%5X|%5X|%5X|%5X|"
            "%5X|%5X|%5X|%5X|%5X|%5X|",
            0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15);
        DEBUG_SDK("---------------------------------------"
            "----------------------------------------------");
        /* Print values */
        for (ix = 0; ix < 16; ix++)
        {
            char columns[16][6];
            for (jx = 0; jx < 16; jx++)
            {
                if (xref[(ix * 16) + jx] == MOVIES_MAX_MVID)
                    columns[jx][0] = '\0';
                else
                    (void)sxm_snprintf(columns[jx], 6, "%5u", 
                        xref[(ix * 16) + jx]);
            }


            DEBUG_SDK("|%3X0|%5s|%5s|%5s|%5s|%5s|%5s|%5s|%5s|%5s|%5s|%5s|%5s|"
                "%5s|%5s|%5s|%5s|", ix, columns[0], columns[1], columns[2],
                columns[3], columns[4], columns[5], columns[6], columns[7],
                columns[8], columns[9], columns[10], columns[11], columns[12],
                columns[13], columns[14], columns[15]);
            /* Print footer */
            DEBUG_SDK("---------------------------------------"
                "----------------------------------------------");
        }

        DEBUG_SDK("\nMovies:");
        for (ix = 0; ix < 255; ix++)
        {
            char *buftemp = buffer;
            idx = xref[ix];

            if (idx < MOVIES_MAX_MVID)
            {
                DEBUG_SDK("   MVID[%d]: %d", idx, pDesc->Movie[idx].mvid);
                if (pDesc->Movie[idx].mvrun == 0)
                {
                    DEBUG_SDK("   MVRUN: %d (60 minutes or less)", pDesc->Movie[idx].mvrun);
                }
                else if (pDesc->Movie[idx].mvrun >= 0x1F)
                {
                    DEBUG_SDK("   MVRUN: %d (3 hours and 35 minutes or more)", pDesc->Movie[idx].mvrun);
                }
                else
                {
                    runtime = (pDesc->Movie[idx].mvrun + 12) * 5;
                    DEBUG_SDK("   MVRUN: %d (%d hours and %d minutes)", pDesc->Movie[idx].mvrun, runtime / 60, runtime % 60);
                }

                for (jx = 0; jx < pDesc->num_rmaps; jx++)
                {
                    if (jx != 0)
                    {
                        rc = sxm_snprintf(buftemp, (size_t)((int)MOVIES_BUFFER_SIZE - 
                            (buftemp - buffer)), ",");
                        if (rc > 0)
                        {
                            buftemp += rc;
                        }
                        else
                        {
                            break;
                        }
                    }

                    rc  = sxm_snprintf(buftemp, (size_t)((int)MOVIES_BUFFER_SIZE -
                        (buftemp - buffer)), " %u",
                        pDesc->Movie[idx].rcode[jx]);
                    if (rc > 0)
                    {
                        buftemp += rc;
                    }
                    else
                    {
                        break;
                    }
                }
                *buftemp = '\0';

                if (rc >= 0)
                {
                    DEBUG_SDK("   RCODE{0..%d}:%s", pDesc->num_rmaps - 1,
                        buffer);
                }

                for (jx = 0; jx < MOVIES_MAX_NUMLANG; jx++)
                {
                    if (pDesc->Movie[idx].nameOffset[jx])
                    {
                        DEBUG_SDK("   Name{Lang:%u, Len:%u}: %s", jx, 
                            (uint)strlen(pName + 
                                pDesc->Movie[idx].nameOffset[jx]),
                            pName + pDesc->Movie[idx].nameOffset[jx]);
                    }
                }

                if (0 != pDesc->Movie[idx].actorOffset)
                {
                    DEBUG_SDK("   Actors{Len:%u}: %s", 
                        (uint)strlen(pActor + pDesc->Movie[idx].actorOffset),
                        pActor + pDesc->Movie[idx].actorOffset);
                }

                for (jx = 0; jx < MOVIES_MAX_NUMLANG; jx++)
                {
                    if (pDesc->Movie[idx].synOffset[jx])
                    {
                        DEBUG_SDK("   Synopsis{Lang:%u, Len:%u}: %s", jx,
                            (uint)strlen(pSyn + pDesc->Movie[idx].synOffset[jx]),
                            pSyn + pDesc->Movie[idx].synOffset[jx]);
                    }
                }
                DEBUG_SDK(" ");
            }
        }

        sxe_free(pDesc);
        pDesc = NULL;
        sxe_free(pName);
        pName = NULL;
        sxe_free(pActor);
        pActor = NULL;
        sxe_free(pSyn);
        pSyn = NULL;

        /* Section 6 (PPOI) */
        DEBUG_SDK("\nSection 6 (Preferred Points of Interest)");
        rc = sxm_cfile_alloc_and_load_section(cfile, &root,
            MOVIES_CFILE_SECT_PPOI, (void**)&pPPOI);
        if (rc != SXM_E_OK)
        {
            PLOG_SDK("Failed to load section %u (%s)",
                MOVIES_CFILE_SECT_PPOI, sxm_sdk_format_result(rc));
            break;
        }

        /* Print header */
        DEBUG_SDK("\nPPOIs: (Count:%u)", pPPOI->count);
        if (0 != pPPOI->count)
        {
            DEBUG_SDK("---------------------------------------");
            DEBUG_SDK("|%*s|%*s|%*s|%*s|", 11, "ID", 9, "STATE", 9, "THID",
                9, "FLAGS");
            DEBUG_SDK("---------------------------------------");
            for (ix = 0; (ix < SXM_MOVIES_PPOI_MAX) && (ix < pPPOI->count); ix++)
            {
                /* Print values */
                DEBUG_SDK("|%11u|%9u|%9u|   0x%04x|", 
                    pPPOI->locations[ix].ppoi_spec.ppoi_id, 
                    pPPOI->locations[ix].ppoi_spec.ppoi_id >> 16,
                    pPPOI->locations[ix].ppoi_spec.ppoi_id & 0xFFFF,
                    pPPOI->locations[ix].ppoi_spec.type_flags);
                /* Print footer */
                DEBUG_SDK("---------------------------------------");
            }
        }
    }}

    if (pDesc != NULL)
    {
        sxe_free(pDesc);
    }

    if (pName != NULL)
    {
        sxe_free(pName);
    }

    if (pActor != NULL)
    {
        sxe_free(pActor);
    }

    if (pSyn != NULL)
    {
        sxe_free(pSyn);
    }

    if (pPPOI != NULL)
    {
        sxe_free(pPPOI);
    }

    if (buffer != NULL)
    {
        sxe_free(buffer);
    }

    if (cfile != NULL)
    {
        sxm_cfile_close(cfile, NULL);
    }

    return;
}

#endif /* #ifdef SDKFILES_STANDALONE_BUILD */
