/************************************************************************
 *                                                                      *
 *            Build and Analyse the EV database and cycle file          *
 *            ==================================================        *
 *                                                                      *
 *                                 Copyright 2014 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "ev"

#include <limits.h>
#include "sdkfiles.h"

/** NB: TO BE SURE THAT ALL DATA STRUCTURES AND MACROSES ARE THE SAME **/
#define SDKFILES_BUILDER
#include <ev/sxm_ev_internal.h>
#undef SDKFILES_BUILDER

enum {
    /** Defines Ev block size */
    EV_BLOCK_SIZE = (5120U),
    /** Defines Ev t-file use data size in single block */
    EV_BLOCK_USER_SIZE = sxm_tfile_bsize_static(EV_BLOCK_SIZE),
    /** Define size of the t-file which is available for the service and enough 
     * to support 200,000 stations. These numbers are taken from legacy code.
     */
    EV_TFILE_SIZE = (9645U * 8192U),
    /** Number of blocks for t-file root */
    EV_TFILE_ROOT_BLOCK_COUNT =
        ((EV_MAX_REGIONS * sizeof(uint) + EV_BLOCK_SIZE - 1) / EV_BLOCK_SIZE),
    /** Defines size of the root in bytes aligned by block size */
    EV_TFILE_ROOT_SIZE =
        EV_TFILE_ROOT_BLOCK_COUNT * EV_BLOCK_SIZE,
    /** Number of blocks for logos */
    EV_TFILE_LOGOS_BLOCK_COUNT =
        ((EV_MAX_LOGOS * sizeof(EvLogo) + EV_BLOCK_USER_SIZE - 1) / EV_BLOCK_USER_SIZE),
    /** Defines required number of bytes to keep theoretically whole ch-type collection */
    EV_TFILE_TEXT_SIZE =
        (sizeof(uint) /* offset */ + 1 /* 3.4.2.2 CVER */ +
         25U /*3.4.2.3 STDESC*/ + 129U /* 3.4.2.4 LTDESC */) * 64U /*6.2.1 File Header*/,
    /** Number of blocks for text */
    EV_TFILE_TEXT_BLOCK_COUNT =
        (EV_TFILE_TEXT_SIZE + EV_BLOCK_USER_SIZE - 1) / EV_BLOCK_USER_SIZE,
    /** T-File size in blocks */
    EV_TFILE_BLOCK_COUNT =
        (((SXM_TFILE_HEADER_BYTELEN + EV_BLOCK_SIZE - 1) / EV_BLOCK_SIZE) + /* HEADER */
         (EV_TFILE_ROOT_BLOCK_COUNT * SXM_TFILE_TRANSACTION_MAX) /* ROOT x 2 */ +
         EV_TFILE_LOGOS_BLOCK_COUNT + /* LOGOS */
         EV_TFILE_TEXT_BLOCK_COUNT + /* TEXT */
        ((EV_TFILE_SIZE + EV_BLOCK_USER_SIZE - 1) / EV_BLOCK_USER_SIZE)), /* STATIONS */
    /** Final T-File size on bytes, just FYI */
    EV_TFILE_FILE_SIZE = EV_TFILE_BLOCK_COUNT * EV_BLOCK_SIZE,
    /** Maximum size of the line in psv files */
    EV_PSV_LINE_SIZE_MAX = 1024,
    /** Maximum size of CHTYPE field (up to 8 comma-separated values, each in range 0-63) */
    EV_CHTYPE_STR_SIZE_MAX = 24, /* including '\0' */
    /** Maximum size of CHNUM field (up to 8 comma-separated values, each in range 0-100) */
    EV_CHNUM_STR_SIZE_MAX = 32, /* including '\0' */
    /** Per-region data size limit, in bytes, including index data */
    EV_REGION_DATA_SIZE_MAX = 524288
};

/* To make sure the file size in block is supported by the t-file engine before
 * we start file generation. Please note, the t-file creator doesn't allow to
 * create unsupported files, but it's good to see this in compile time rather than
 * checking t-file creation logs.
 */
STATIC_ASSERT((uint)EV_TFILE_BLOCK_COUNT <= (uint)SXM_TFILE_ALLOC_MAP_BITLEN, unsupported_tfile_size);

typedef struct {
    int region;
    ushort id;
    ushort amen1, amen2;
    double lon, lat;
    short ver, logo;
    const char *brand, *name, *desc, *address,
               *city, *state, *zip, *phone;
    byte chtype_count;
    byte chtype[SXM_EV_MAX_TYPE];
    byte chnum_count;
    byte chnum[EV_LOC_NUM_CHTYPES_MAX];
} EvStation;

typedef struct {
    ushort id;
    byte sver, mver, lver, mask;
} EvLogoRow;

typedef struct {
    EvChargerTypes type;
    const char *shortName;
    const char *longName;
} EvTextRow;

/************************************************************************
 *                                                                      *
 *            Build the main locations database                         *
 *            =================================                         *
 *                                                                      *
 ************************************************************************/
static int ev_build_stations(SXMTFile *dbfile,
                             SxmCsvParser *pCsv,
                             ushort *index_block,
                             uint *pMaxVer) {
    int rc = SXM_E_OK;
    SXMTFileStream *stream = NULL;
    uint maxver = 0;
    uint *ev_index = NULL;

    switch (0) { default: {

        int iver, iregion, iid, ibrand, ilogo, iname, ildesc, iaddress, icity,
            istate, izip, iphone, ilat, ilon, ichtype, ichnum, iamen1, iamen2;
        int prevRegion = -1;
        uint rmask[(EV_MAX_REGIONS + SXM_ARCH_INT_BITS - 1) / SXM_ARCH_INT_BITS];

        /* Read fields indexes */

        iregion = sxm_csv_index(pCsv, "CSREGION");
        if (iregion < 0)
        {
            WARN_SDK("Column 'CSREGION' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iid = sxm_csv_index(pCsv, "CSUID");
        if (iid < 0)
        {
            WARN_SDK("Column 'CSUID' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iver = sxm_csv_index(pCsv, "VER");
        if (iver < 0)
        {
            WARN_SDK("Column 'VER' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ibrand = sxm_csv_index(pCsv, "BRAND");
        if (ibrand < 0)
        {
            WARN_SDK("Column 'BRAND' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ilogo = sxm_csv_index(pCsv, "CSLOGO");
        if (ilogo < 0)
        {
            WARN_SDK("Column 'CSLOGO' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iname = sxm_csv_index(pCsv, "NAME");
        if (iname < 0)
        {
            WARN_SDK("Column 'NAME' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ildesc = sxm_csv_index(pCsv, "LDESC");
        if (ildesc < 0)
        {
            WARN_SDK("Column 'LDESC' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iaddress = sxm_csv_index(pCsv, "ADDRESS");
        if (iaddress < 0)
        {
            WARN_SDK("Column 'ADDRESS' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        icity = sxm_csv_index(pCsv, "CITY");
        if (icity < 0)
        {
            WARN_SDK("Column 'CITY' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        istate = sxm_csv_index(pCsv, "STATE");
        if (istate < 0)
        {
            WARN_SDK("Column 'STATE' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        izip = sxm_csv_index(pCsv, "ZIP");
        if (izip < 0)
        {
            WARN_SDK("Column 'ZIP' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iphone = sxm_csv_index(pCsv, "PHONE");
        if (iphone < 0)
        {
            WARN_SDK("Column 'PHONE' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ilat = sxm_csv_index(pCsv, "LAT");
        if (ilat < 0)
        {
            WARN_SDK("Column 'LAT' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ilon = sxm_csv_index(pCsv, "LON");
        if (ilon < 0)
        {
            WARN_SDK("Column 'LON' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ichtype = sxm_csv_index(pCsv, "CHTYPE");
        if (ichtype < 0)
        {
            WARN_SDK("Column 'CHTYPE' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ichnum = sxm_csv_index(pCsv, "CHNUM");
        if (ichnum < 0)
        {
            WARN_SDK("Column 'CHNUM' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iamen1 = sxm_csv_index(pCsv, "AMEN1");
        if (iamen1 < 0)
        {
            WARN_SDK("Column 'AMEN1' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iamen2 = sxm_csv_index(pCsv, "AMEN2");
        if (iamen2 < 0)
        {
            WARN_SDK("Column 'AMEN2' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        /* Initialize regions mask */
        memset(rmask, 0, sizeof(rmask));

        ev_index = (uint *)sxe_malloc(EV_MAX_STATIONS * sizeof(*ev_index));
        if (NULL == ev_index) {
            WARN_SDK("Failed to allocate memory for index area");
            rc = SXM_E_NOMEM;
            break;
        }

        /* Create the stream */
        rc = sxm_tstream_create(dbfile, &stream);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to create stream (%s)", sxm_sdk_format_result(rc));
            break;
        }

        while (SXM_E_OK == rc) {

            int region, id, ver, logo;
            char chTypeStr[EV_CHTYPE_STR_SIZE_MAX];
            char chNumStr[EV_CHNUM_STR_SIZE_MAX];
            fix lat, lon;
            byte chtypes[EV_LOC_NUM_CHTYPES_MAX] = {0};
            byte chnums[EV_LOC_NUM_CHTYPES_MAX] = {0};
            byte ctpairs = 0, cnpairs = 0;
            char *token;
            char phone[SXM_GRID_PHONE_BYTELEN];
            const char *pText;

            rc = sxm_csv_next_line(pCsv);
            if (SXM_E_OK != rc)
            {
                if (SXM_E_NOENT == rc)
                {
                    rc = SXM_E_OK;
                }

                break;
            }

            /* Read LAT */
            rc = sxm_csv_get_fix_val(pCsv, (uint)ilat, &lat);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get LAT. Line: %u",
                          sxm_csv_current_line(pCsv));
                break;
            }

            /* Read LON */
            rc = sxm_csv_get_fix_val(pCsv, (uint)ilon, &lon);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get LON. Line: %u",
                          sxm_csv_current_line(pCsv));
                break;
            }

            /* Read and verify CSREGION */
            rc = sxm_csv_get_int_val(pCsv, (uint)iregion, &region);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get CSREGION. Line: %u",
                          sxm_csv_current_line(pCsv));
                break;
            }

            if (!SXM_GRID_REGION_IS_VALID(region)) {
                WARN_SDK("Unsupported CSREGION: %d, "
                          "ignoring this record. Line: %u",
                          region, sxm_csv_current_line(pCsv));
                continue;
            }

            /* Skip this record if region has already been committed */
            if (0 != BITP(rmask, region)) {
                WARN_SDK("Repeat Region %d, "
                    "ignoring this record. Line: %u",
                    region, sxm_csv_current_line(pCsv));
                continue;
            }

            /* Read and verify CSUID */
            rc = sxm_csv_get_int_val(pCsv, (uint)iid, &id);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get CSUID. Line: %u",
                          sxm_csv_current_line(pCsv));
                break;
            }

            if (!IS_IN_RANGE(id, (int)EV_MIN_STATION_ID, (int)EV_MAX_STATION_ID)) {
                WARN_SDK("Unsupported CSUID: %d region %d,"
                          " ignoring this record. Line: %u",
                          id, region, sxm_csv_current_line(pCsv));
                continue;
            }

            /* Read and verify VER */
            rc = sxm_csv_get_int_val(pCsv, (uint)iver, &ver);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get VER. Line: %u",
                          sxm_csv_current_line(pCsv));
                break;
            }

            if (!IS_IN_RANGE(ver, 0, (int)EV_MAX_VER)) {
                WARN_SDK("Unsupported VER: %d, "
                          "ignoring this record. Line: %u",
                          ver, sxm_csv_current_line(pCsv));
                continue;
            }

            rc = sxm_csv_get_str_val(pCsv, (uint)ichtype,
                                     chTypeStr, EV_CHTYPE_STR_SIZE_MAX);
            if (SXM_E_OK == rc) {
                token = strtok(chTypeStr, ",");
                while (token != NULL) {
                    if (EV_LOC_NUM_CHTYPES_MAX == ctpairs) {
                        WARN_SDK("Number of CHTYPE elements (%u)"
                                  " exceeds maximum (%u)",
                                  ctpairs, EV_LOC_NUM_CHTYPES_MAX);
                        break;
                    }
                    chtypes[ctpairs] = (byte)atoi(token);
                    ++ctpairs;
                    token = strtok (NULL, ",");
                }
            } else {
                WARN_SDK("Failed to read CHTYPE, "
                          "ignoring this record. Line: %u",
                          sxm_csv_current_line(pCsv));
                continue;
            }

            rc = sxm_csv_get_str_val(pCsv, (uint)ichnum,
                                     chNumStr, EV_CHNUM_STR_SIZE_MAX);
            if (SXM_E_OK == rc) {
                /* Chop up the chnum field
                   note that some chnum / availability fields will be empty if we have no data;
                   in this case, cnpairs and ctpairs will be different */
                token = strtok(chNumStr, ",");
                while (token != NULL) {
                    if (EV_LOC_NUM_CHTYPES_MAX == cnpairs) {
                        WARN_SDK("Number of CHNUM elements (%u)"
                                  " exceeds maximum (%u)",
                                  cnpairs, EV_LOC_NUM_CHTYPES_MAX);
                        break;
                    }
                    chnums[cnpairs] = (byte)atoi(token);
                    ++cnpairs;
                    token = strtok (NULL, ",");
                }
            } else if (SXM_E_NOENT != rc) {
                WARN_SDK("Failed to read CHNUM, "
                          "ignoring this record. Line: %u",
                          sxm_csv_current_line(pCsv));
                continue;
            }

            /* Used to determine the overall DB version */
            if ((uint)ver > maxver) {
                maxver = (uint)ver;
            }

            /* Regions in the files are grouped, so if we see the region change,
               it's time to save the region data. */
            if (region != prevRegion) {
                if (prevRegion >= 0) {

                    /* Check the whole Region's data size */
                    if (EV_REGION_DATA_SIZE_MAX <=
                        (sxm_tstream_tell(stream) + ((ev_index[0] + 1) * sizeof(uint)))) {

                        region_size_warning(prevRegion,
                                            (ev_index[0] + 1) * sizeof(uint),
                                            sxm_tstream_tell(stream),
                                            EV_REGION_DATA_SIZE_MAX);
                    }

                    /* Save the region and set the saved region mask */
                    rc = grid_saveregion(dbfile, stream, prevRegion, index_block, ev_index);
                    if (rc != SXM_E_OK) {
                        WARN_SDK("Failed to save region %d (%s)",
                                 prevRegion, sxm_sdk_format_result(rc));
                        if (rc == SXM_E_NOMEM) {
                            /* stop processing but complete DB even if number of blocks
                               is not enough */
                            rc = SXM_E_OK;
                        }
                        break;
                    }
                    BITS(rmask, prevRegion);
                }

                /* Reset all the indices to 0xFF and set [0] (the tally) to zero as well. */
                memset(ev_index, 0xFF, EV_MAX_STATIONS * sizeof(*ev_index));
                ev_index[0] = 0;
                prevRegion = region;
            }

            /* Read and verify CSLOGO */
            rc = sxm_csv_get_int_val(pCsv, (uint)ilogo, &logo);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get CSLOGO. Line: %u",
                          sxm_csv_current_line(pCsv));
                break;
            }

            if (!IS_IN_RANGE(logo, 0, (EV_MAX_LOGOS - 1))) {
                WARN_SDK("Unsupported CSLOGO: %d for "
                          "station ID: %d in region %d. Line: %u",
                          logo, id, region, sxm_csv_current_line(pCsv));
                continue;
            }

            ev_index[id] = (uint)sxm_tstream_tell(stream);
            sput4(stream, lon);
            sput4(stream, lat);
            sput2(stream, (short)ver);
            pText = sxm_csv_str_val(pCsv, (uint)iamen1, NULL);
            sput2(stream, (short)grid_encode_amen(pText));
            pText = sxm_csv_str_val(pCsv, (uint)iamen2, NULL);
            sput2(stream, (short)grid_encode_amen(pText));
            sput2(stream, (short)logo);
            sput1(stream, ctpairs);
            sxm_tstream_putb(stream, &chtypes[0], ctpairs);
            sput1(stream, cnpairs);
            sxm_tstream_putb(stream, &chnums[0], cnpairs);
            /* In order to save space in t-file the phone number is converted
               into binary form where each digit is represented by 4 bits.
               Based on the protocol spec the format shall be (XXX)YYY-ZZZZ,
               thus, the whole phone is 40-bits or 5-bytes length */
            pText = sxm_csv_str_val(pCsv, (uint)iphone, NULL);
            if (SXM_E_OK != grid_encode_phone(&phone[0], sizeof(phone), pText)) {
                WARN_SDK("Unable to parse string '%s' "
                    "as phone number in format: %s. Line: %u",
                    pText, SXM_GRID_PHONE_FORMAT, sxm_csv_current_line(pCsv));
            }
            sputb(stream, phone, sizeof(phone));

            pText = sxm_csv_str_val(pCsv, (uint)ibrand, NULL);
            if (strlen(pText) < EV_BRAND_SIZE_MAX)
            {
                sputs(stream, pText);
            }
            else
            {
                char truncatedBrand[EV_BRAND_SIZE_MAX];
                memcpy(truncatedBrand, pText, EV_BRAND_SIZE_MAX - 1);
                truncatedBrand[EV_BRAND_SIZE_MAX - 1] = '\0';
                sputs(stream, truncatedBrand);

                string_limit_warning("BRAND", pText,
                                     EV_BRAND_SIZE_MAX,
                                     truncatedBrand,
                                     sxm_csv_current_line(pCsv));
            }

            pText = sxm_csv_str_val(pCsv, (uint)iname, NULL);
            if (strlen(pText) < EV_LOC_NAME_SIZE_MAX)
            {
                sputs(stream, pText);
            }
            else
            {
                char truncatedName[EV_LOC_NAME_SIZE_MAX];
                memcpy(truncatedName, pText, EV_LOC_NAME_SIZE_MAX - 1);
                truncatedName[EV_LOC_NAME_SIZE_MAX - 1] = '\0';
                sputs(stream, truncatedName);

                string_limit_warning("NAME", pText,
                                     EV_LOC_NAME_SIZE_MAX,
                                     truncatedName,
                                     sxm_csv_current_line(pCsv));
            }

            pText = sxm_csv_str_val(pCsv, (uint)ildesc, NULL);
            if (strlen(pText) < EV_LOC_DESC_SIZE_MAX)
            {
                sputs(stream, pText);
            }
            else
            {
                char truncatedLdesc[EV_LOC_DESC_SIZE_MAX];
                memcpy(truncatedLdesc, pText, EV_LOC_DESC_SIZE_MAX - 1);
                truncatedLdesc[EV_LOC_DESC_SIZE_MAX - 1] = '\0';
                sputs(stream, truncatedLdesc);

                string_limit_warning("LDESC", pText,
                                     EV_LOC_DESC_SIZE_MAX,
                                     truncatedLdesc,
                                     sxm_csv_current_line(pCsv));
            }

            pText = sxm_csv_str_val(pCsv, (uint)iaddress, NULL);
            if (strlen(pText) < EV_LOC_ADDR_SIZE_MAX)
            {
                sputs(stream, pText);
            }
            else
            {
                char truncatedAddress[EV_LOC_ADDR_SIZE_MAX];
                memcpy(truncatedAddress, pText, EV_LOC_ADDR_SIZE_MAX - 1);
                truncatedAddress[EV_LOC_ADDR_SIZE_MAX - 1] = '\0';
                sputs(stream, truncatedAddress);

                string_limit_warning("ADDRESS", pText,
                                     EV_LOC_ADDR_SIZE_MAX,
                                     truncatedAddress,
                                     sxm_csv_current_line(pCsv));
            }

            pText = sxm_csv_str_val(pCsv, (uint)icity, NULL);
            if (strlen(pText) < EV_LOC_CITY_SIZE_MAX)
            {
                sputs(stream, pText);
            }
            else
            {
                char truncatedCity[EV_LOC_CITY_SIZE_MAX];
                memcpy(truncatedCity, pText, EV_LOC_CITY_SIZE_MAX - 1);
                truncatedCity[EV_LOC_CITY_SIZE_MAX - 1] = '\0';
                sputs(stream, truncatedCity);

                string_limit_warning("CITY", pText,
                                     EV_LOC_CITY_SIZE_MAX,
                                     truncatedCity,
                                     sxm_csv_current_line(pCsv));
            }

            pText = sxm_csv_str_val(pCsv, (uint)istate, NULL);
            if (strlen(pText) < EV_LOC_STATE_SIZE_MAX)
            {
                sputs(stream, pText);
            }
            else
            {
                char truncatedState[EV_LOC_STATE_SIZE_MAX];
                memcpy(truncatedState, pText, EV_LOC_STATE_SIZE_MAX - 1);
                truncatedState[EV_LOC_STATE_SIZE_MAX - 1] = '\0';
                sputs(stream, truncatedState);

                string_limit_warning("STATE", pText,
                                     EV_LOC_STATE_SIZE_MAX,
                                     truncatedState,
                                     sxm_csv_current_line(pCsv));
            }

            pText = sxm_csv_str_val(pCsv, (uint)izip, NULL);
            if (strlen(pText) < EV_LOC_ZIP_SIZE_MAX)
            {
                sputs(stream, pText);
            }
            else
            {
                char truncatedZip[EV_LOC_ZIP_SIZE_MAX];
                memcpy(truncatedZip, pText, EV_LOC_ZIP_SIZE_MAX - 1);
                truncatedZip[EV_LOC_ZIP_SIZE_MAX - 1] = '\0';
                sputs(stream, truncatedZip);

                string_limit_warning("ZIP", pText,
                                     EV_LOC_ZIP_SIZE_MAX,
                                     truncatedZip,
                                     sxm_csv_current_line(pCsv));
            }

            /* Align to the next unit */
            salign(stream, sizeof(uint));

            /* Check that the station coordinates do belong to the region */
            if (!grid_check_location((ushort)region, lat, lon)) {
                WARN_SDK("Station %d outside the region %d "
                          "(lat: %s [%d], lon: %s [%d]). Line: %u",
                          id, region,
                          sxm_csv_str_val(pCsv, (uint)ilat, NULL), (int)lat,
                          sxm_csv_str_val(pCsv, (uint)ilon, NULL), (int)lon,
                          sxm_csv_current_line(pCsv));
            }

            /* Index[0] is our "max index"/"max # of records" */
            if ((uint)id > ev_index[0]) {
                ev_index[0] = (uint)id;
            }
        }

        /* Save the last region */
        if ((SXM_E_OK == rc) && (prevRegion >= 0)) {

            /* Check the whole Region's data size */
            if (EV_REGION_DATA_SIZE_MAX <=
                (sxm_tstream_tell(stream) + ((ev_index[0] + 1) * sizeof(uint)))) {

                region_size_warning(prevRegion,
                                    (ev_index[0] + 1) * sizeof(uint),
                                    sxm_tstream_tell(stream),
                                    EV_REGION_DATA_SIZE_MAX);
            }

            rc = grid_saveregion(dbfile, stream, prevRegion, index_block, ev_index);
            if (rc != SXM_E_OK) {
                WARN_SDK("Failed to save region %d (%s)",
                         prevRegion, sxm_sdk_format_result(rc));
                if (rc == SXM_E_NOMEM) {
                    /* stop processing but complete DB even if number of blocks
                       is not enough */
                    rc = SXM_E_OK;
                }
                break;
            }
        }
    }}

    if (NULL != stream) {
        sxm_tstream_destroy(stream);
    }

    if (NULL != ev_index) {
        sxe_free(ev_index);
    }

    *pMaxVer = maxver;

    return rc;
}

/************************************************************************
 *                                                                      *
 *            Build the Index of Image Logos                            *
 *            ==============================                            *
 *                                                                      *
 ************************************************************************/
static int ev_build_logos(const SXMFilesInput *pFilesInput, SXMMakePathCallback_t makePath,
                          SXMTFile *dbfile, SxmCsvParser *pCsv) {
    int rc = SXM_E_OK;
    EvLogo *logos = NULL;
    SXMTFileChain *chain = NULL;

    switch (0) { default: {

        int ilogoid, itype, ilogofn, ilver;
        uint *user;
        char savedImageFilename[EV_LOGO_FILENAME_LEN];
        EvLogo *logo;
        SXM_FILE *pLogoFile = NULL;

        /* Read fields indexes */

        ilogoid = sxm_csv_index(pCsv, "LOGOID");
        if (ilogoid < 0)
        {
            WARN_SDK("Column 'LOGOID' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        itype = sxm_csv_index(pCsv, "TYPE");
        if (itype < 0)
        {
            WARN_SDK("Column 'TYPE' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ilogofn = sxm_csv_index(pCsv, "LOGOFN");
        if (ilogofn < 0)
        {
            WARN_SDK("Column 'LOGOFN' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ilver = sxm_csv_index(pCsv, "LVER");
        if (ilver < 0)
        {
            WARN_SDK("Column 'LVER' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        /* Allocate temporary data */
        logos = (EvLogo *)sxe_calloc(EV_TFILE_LOGOS_BLOCK_COUNT,
                                     EV_BLOCK_USER_SIZE);
        if (NULL == logos) {
            WARN_SDK("Failed to allocate intermediate logos storage");
            rc = SXM_E_NOMEM;
            break;
        }

        while (SXM_E_OK == rc) {

            int logoid, type, lver;
            const char *fname;

            rc = sxm_csv_next_line(pCsv);
            if (SXM_E_OK != rc)
            {
                if (SXM_E_NOENT == rc)
                {
                    rc = SXM_E_OK;
                }

                break;
            }

            /* Read and verify Logo Id */
            rc = sxm_csv_get_int_val(pCsv, (uint)ilogoid, &logoid);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get LOGOID. Line: %u",
                          sxm_csv_current_line(pCsv));
                break;
            }

            if (!IS_IN_RANGE(logoid, 0, (EV_MAX_LOGOS - 1))) {
                /* Ignore unsupported value */
                WARN_SDK("Unsupported LOGOID: %d. Line: %u",
                          logoid, sxm_csv_current_line(pCsv));
                continue;
            }

            /* Read and verify Logo Type */
            rc = sxm_csv_get_int_val(pCsv, (uint)itype, &type);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get TYPE. Line: %u",
                          sxm_csv_current_line(pCsv));
                break;
            }

            if (!IS_IN_RANGE(type, 0, (EV_LOGO_COUNT - 1))) {
                /* Ignore unsupported value */
                WARN_SDK("Unsupported TYPE: %d. Line: %u",
                          type, sxm_csv_current_line(pCsv));
                continue;
            }

            /* Read and verify Logo Version */
            rc = sxm_csv_get_int_val(pCsv, (uint)ilver, &lver);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get LVER. Line: %u",
                    sxm_csv_current_line(pCsv));
                break;
            }

            if (!IS_IN_RANGE(lver, 0, (int)EV_MAX_VER)) {
                /* Ignore unsupported value */
                WARN_SDK("Unsupported LVER: %d. Line: %u",
                          type, sxm_csv_current_line(pCsv));
                continue;
            }

            /* Read Logo File Name */
            fname = sxm_csv_str_val(pCsv, (uint)ilogofn, &rc);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get LOGOFN. Line: %u",
                          sxm_csv_current_line(pCsv));
                break;
            }

            /* Generate name of the file to save */
            sxm_snprintf(savedImageFilename, sizeof(savedImageFilename),
                     EV_LOGO_FILENAME_FMT, logoid, type, lver);

            /* Copy file to the appropriate resource location */
            pLogoFile = sxm_file_open_cust(EV_LOGOS_FILE_TYPE,
                                           EV_SERVICE_NAME,
                                           savedImageFilename, "w+b", makePath);
            if (NULL == pLogoFile) {
                WARN_SDK("File creation failed: type %c, module %s, file %s",
                          EV_LOGOS_FILE_TYPE, EV_SERVICE_NAME, fname);
                rc = SXM_E_PIPE;
                break;
            }

            rc = sxm_files_input_find_and_copy(pFilesInput, fname, pLogoFile);

            sxm_fclose(pLogoFile);

            if (SXM_E_NOENT == rc) {
                WARN_SDK("Missing file '%s'", fname);
                rc = SXM_E_OK;
            }
            else if (SXM_E_OK != rc) {
                WARN_SDK("File copy failed (%s): '%s'->type %c, module %s, file %s",
                         sxm_sdk_format_result(rc), fname, EV_LOGOS_FILE_TYPE,
                         EV_SERVICE_NAME, savedImageFilename);
                break;
            }

            DEBUG_SDK("Setting logo %d type %d to ver %d (file: %s)",
                   logoid, type, lver, savedImageFilename);

            logo = &logos[logoid];
            logo->version[type] = (byte)lver;
            logo->mask = (byte)(logo->mask | BIT(type));
        }

        if (SXM_E_OK != rc) {
            break;
        }

        /* The default logo must always provide small, medium, and large types */
        if (logos[EV_LOGO_DEFAULT_ID].mask !=
            (BIT(EV_LOGO_SMALL) | BIT(EV_LOGO_MEDIUM) | BIT(EV_LOGO_LARGE))) {
            WARN_SDK("Default Logo does not provide all image types");
            rc = SXM_E_INVAL;
            break;
        }

        /* Allocate blocks and write logos data to the t-file */
        rc = sxm_tfile_alloc(dbfile, EV_TFILE_LOGOS_BLOCK_COUNT, &chain);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to allocate %d blocks for logos (%s)",
                EV_TFILE_LOGOS_BLOCK_COUNT, sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_write(dbfile, chain, (uint)-1, logos);
        if (rc != EV_TFILE_LOGOS_BLOCK_COUNT) {
            WARN_SDK("Failed to write logos data (rc=%d)", rc);
            rc = SXM_E_PIPE;
            break;
        }
        else {
            rc = SXM_E_OK;
        }

        /* Put data to guide service where to find the logos data */
        user = sxm_tfile_other_user(dbfile);
        if (NULL == user) {
            WARN_SDK("Failed to update user data section");
            rc = SXM_E_ERROR;
            break;
        }
        user[EV_LOGO_BLOCK_INDEX] = sxm_tfile_chain_start(chain);
        user[EV_LOGO_COUNT_INDEX] = sxm_tfile_chain_count(chain);

        DEBUG_SDK("Logos being saved in block %u (%d block(s))",
               user[EV_LOGO_BLOCK_INDEX], user[EV_LOGO_COUNT_INDEX]);
    }} /* switch (0) { default: { */

    sxm_tfile_chain_free(chain);

    if (NULL != logos) {
        sxe_free(logos);
    }

    return rc;
}

/************************************************************************
 *                                                                      *
 *            Build the Charger-Type Description Database               *
 *            ===========================================               *
 *                                                                      * 
 ************************************************************************/
static int ev_build_descriptions(SXMTFile *dbfile, SxmCsvParser *pCsv) {

    int rc = SXM_E_OK;
    SXMTFileStream *stream = NULL;
    uint *ev_chtype = NULL;

    switch (0) { default: {

        uint *user;
        int itype, iver, ishort, ilong;
        uint start, count, index_bytes;

        /* Read fields indexes */
        itype = sxm_csv_index(pCsv, "CHARGERTYPEID");
        if (itype < 0)
        {
            WARN_SDK("Column 'CHARGERTYPEID' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iver = sxm_csv_index(pCsv, "CVER");
        if (iver < 0)
        {
            WARN_SDK("Column 'CVER' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ishort = sxm_csv_index(pCsv, "STDESC");
        if (ishort < 0)
        {
            WARN_SDK("Column 'STDESC' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ilong = sxm_csv_index(pCsv, "LTDESC");
        if (ilong < 0)
        {
            WARN_SDK("Column 'LTDESC' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        /* Create the stream */
        rc = sxm_tstream_create(dbfile, &stream);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to create stream (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* Prepare internal index area */
        ev_chtype = (uint *)sxe_malloc(sizeof(*ev_chtype) * (1 /* count */ + SXM_EV_MAX_TYPE));
        if (NULL == ev_chtype) {
            WARN_SDK("Failed to allocate index area");
            rc = SXM_E_NOMEM;
            break;
        }

        /* Reset all the indices to 0xFF and set [0] (the tally) to zero as well. */
        memset(ev_chtype + 1, 0xFF, sizeof(*ev_chtype) * SXM_EV_MAX_TYPE);
        ev_chtype[0] = 0;

        while (SXM_E_OK == rc) {

            int itypeval, ver;
            const char *sshort;
            const char *slong;

            rc = sxm_csv_next_line(pCsv);
            if (SXM_E_OK != rc)
            {
                if (SXM_E_NOENT == rc)
                {
                    rc = SXM_E_OK;
                }

                break;
            }

            /* Read and verify charger type ID */
            rc = sxm_csv_get_int_val(pCsv, (uint)itype, &itypeval);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get CHARGERTYPEID. Line: %u",
                          sxm_csv_current_line(pCsv));
                break;
            }

            if (!IS_IN_RANGE(itypeval, 0, (SXM_EV_MAX_TYPE - 1))) {
                WARN_SDK("Unsupported CHARGERTYPEID: %d,"
                          " skipping this record. Line: %u",
                          itypeval, sxm_csv_current_line(pCsv));
                continue;
            }

            /* Read and verify CVER */
            rc = sxm_csv_get_int_val(pCsv, (uint)iver, &ver);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get CVER. Line: %u",
                          sxm_csv_current_line(pCsv));
                break;
            }

            if (!IS_IN_RANGE(ver, 0, (int)EV_MAX_VER)) {
                WARN_SDK("Unsupported CVER: %d,"
                          " skipping this record. Line: %u",
                          ver, sxm_csv_current_line(pCsv));
                continue;
            }

            ev_chtype[itypeval + 1] = (uint)sxm_tstream_tell(stream);

            DEBUG_SDK("CSVin: %s, Cur itype: %d, index: %u",
                   sxm_csv_str_val(pCsv, (uint)itype, NULL),
                   itypeval, ev_chtype[itypeval + 1]);

            sput1(stream, (unsigned char)ver);

            /* Read and verify STDESC */
            sshort = sxm_csv_str_val(pCsv, (uint)ishort, NULL);
            if (strlen(sshort) < EV_CHTYPE_SDESC_SIZE_MAX)
            {
                sputs(stream, sshort);
            }
            else
            {
                char truncatedSdesc[EV_CHTYPE_SDESC_SIZE_MAX];
                memcpy(truncatedSdesc, sshort, EV_CHTYPE_SDESC_SIZE_MAX - 1);
                truncatedSdesc[EV_CHTYPE_SDESC_SIZE_MAX - 1] = '\0';
                sputs(stream, truncatedSdesc);

                string_limit_warning("STDESC", sshort,
                                     EV_CHTYPE_SDESC_SIZE_MAX,
                                     truncatedSdesc,
                                     sxm_csv_current_line(pCsv));
            }

            /* Read and verify LTDESC */
            slong = sxm_csv_str_val(pCsv, (uint)ilong, NULL);
            if (strlen(slong) < EV_CHTYPE_LDESC_SIZE_MAX)
            {
                sputs(stream, slong);
            }
            else
            {
                char truncatedLdesc[EV_CHTYPE_LDESC_SIZE_MAX];
                memcpy(truncatedLdesc, slong, EV_CHTYPE_LDESC_SIZE_MAX - 1);
                truncatedLdesc[EV_CHTYPE_LDESC_SIZE_MAX - 1] = '\0';
                sputs(stream, truncatedLdesc);

                string_limit_warning("LTDESC", slong,
                                     EV_CHTYPE_LDESC_SIZE_MAX,
                                     truncatedLdesc,
                                     sxm_csv_current_line(pCsv));
            }

            salign(stream, sizeof(uint));

            /* ev_chtype[0] is used as a "max index" or "max # of records" value */
            if ((uint)(itypeval + 1) > ev_chtype[0]) {
                ev_chtype[0] = (uint)(itypeval + 1);
            }
        }

        /* Save descriptions
           ev_chtype[0] is the number of records, so the # of byte values is
           just that # the size of an int. We add one for the count itself */
        index_bytes = (uint)((ev_chtype[0] + 1) * sizeof(ev_chtype[0]));
        sxm_tstream_write(stream, ev_chtype, index_bytes, TRUE);

        rc = sxm_tstream_commit(stream, &start, &count);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to commit EV Descriptions (%s)", sxm_sdk_format_result(rc));
            break;
        }

        DEBUG_SDK("Index0: %u, index_bytes: %u, blocks_req: %u, start: %u",
               ev_chtype[0], index_bytes, count, start);

        /* Store the text block index and count in the user area */
        user = sxm_tfile_other_user(dbfile);
        if (NULL == user) {
            WARN_SDK("Failed to update user data section");
            rc = SXM_E_ERROR;
            break;
        }

        user[EV_TEXT_BLOCK_INDEX] = start;
        user[EV_TEXT_COUNT_INDEX] = count;
    }}

    if (NULL != ev_chtype) {
        sxe_free(ev_chtype);
    }

    if (NULL != stream) {
        sxm_tstream_destroy(stream);
    }

    return rc;
}

typedef struct
{
    const SXMFilesInput *pFilesInput;
    const SXMFilesInputRecord *pLogosFile;
    const SXMFilesInputRecord *pStationsFile;
    const SXMFilesInputRecord *pDescriptionsFile;
} EvSdkFilesInputData;

static int ev_files_input_callback(const SXMFilesInputProps *pProps,
                                   const SXMFilesInputRecord *pRecord,
                                   void *pUserData)
{
    EvSdkFilesInputData *pInputData = (EvSdkFilesInputData*)pUserData;
    const char *pFileName = sdkfiles_get_file_name_pointer(pProps->pFileName);

    /* Determine input type */

    if (NULL != strstr_lowercase(pFileName, "logo"))
    {
        /* Save logos file record */
        pInputData->pLogosFile = pRecord;
    }
    else if (NULL != strstr_lowercase(pFileName, "stations"))
    {
        /* Save stations file record */
        pInputData->pStationsFile = pRecord;
    }
    else if (NULL != strstr_lowercase(pFileName, "desc"))
    {
        /* Save descriptions file record */
        pInputData->pDescriptionsFile = pRecord;
    }
    else
    {
        WARN_SDK("Unsupported EV baseline: %s", pProps->pFileName);
        return SXM_E_UNSUPPORTED;
    }

    return SXM_E_OK;
}

/*******************************************************************************
*
* Function    :  ev_ver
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
void ev_ver(const char *pSource, BOOL isArchive, void *pUserData) {
    const char *start;
    int *pVersion = (int *)pUserData;
    const char *pFileName = sdkfiles_get_file_name_pointer(pSource);

    /* checking if this is zip file */
    if (TRUE != isArchive) {
        return;
    }

    start = strpbrk(pFileName, "0123456789");
    if (NULL != start) {
        int ver = atoi(start);
        if (*pVersion < ver) {
            *pVersion = ver;
        }
    }

    return;
}

/************************************************************************
 *                                                                      *
 *            EV Transaction File Builder                               *
 *            ===========================                               *
 *                                                                      *
 ************************************************************************/
int ev_build(const SXMFilesInput *pFilesInput, 
    SXMMakePathCallback_t makePath, int version) {

    int rc = SXM_E_OK;
    SXMTFile *dbfile = NULL;

    switch (0) { default: {

        SXMTFileStat st;
        uint maxver = 0;
        ushort *index_block;
        SxmCsvParser *pCsvParser = NULL;
        EvSdkFilesInputData filesInputData;
        char dbname[SXM_TFILE_NAME_LENGTH_MAX];

        memset(&filesInputData, 0, sizeof(EvSdkFilesInputData));

        /* Save files input obect pointer */
        filesInputData.pFilesInput = pFilesInput;

        (void)sxm_tfile_make_name(EV_SERVICE_NAME, dbname);

        /* Create the database file (TFILE) */
        dbfile = sxm_tfile_create(EV_DB_FILE_TYPE,
                        EV_SERVICE_NAME,
                        dbname,
                        EV_SERVICE_NAME,
                        SXM_GRID_PACK_VERSION(EV_TFILE_SCHEMA_VERSION),
                        SXM_TFILE_VERSION,
                        EV_TFILE_ROOT_SIZE,
                        EV_TFILE_BLOCK_COUNT,
                        EV_BLOCK_SIZE, makePath, &rc);
        if (NULL == dbfile) {
            WARN_SDK("Failed to create DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* 2048 regions.  2 byte offset, 2 byte count */
        index_block = (ushort*)sxm_tfile_root(dbfile);
        if (0 == index_block) {
            WARN_SDK("Failed to get root");
            rc = SXM_E_ERROR;
            break;
        }

        /* Start transaction */
        rc = sxm_tfile_start(dbfile);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to start transaction (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* Enumarate psv files */
        rc = sxm_files_input_enumerate(filesInputData.pFilesInput,
                                       "psv", ev_files_input_callback,
                                       &filesInputData);
        if (SXM_E_OK != rc) {
            WARN_SDK("Input files enumeration failed (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* 1. Build logos */
        if (NULL != filesInputData.pLogosFile) {
            rc = sdkfiles_create_buffer_psv_parser(filesInputData.pLogosFile, '|',
                                          EV_PSV_LINE_SIZE_MAX, &pCsvParser);
            if (SXM_E_OK != rc) {
                break;
            }
            else {
                rc = ev_build_logos(filesInputData.pFilesInput, makePath,
                                    dbfile, pCsvParser);

                sxm_csv_delete(pCsvParser);

                if (SXM_E_OK != rc) {
                    break;
                }
            }
        }
        else {
            WARN_SDK("Problems with getting Logo type from the input file");
            break;
        }

        /* 2. Build descriptions */
        if (NULL != filesInputData.pDescriptionsFile) {
            rc = sdkfiles_create_buffer_psv_parser(filesInputData.pDescriptionsFile,
                                          '|', EV_PSV_LINE_SIZE_MAX, &pCsvParser);
            if (SXM_E_OK != rc) {
                break;
            }
            else {
                rc = ev_build_descriptions(dbfile, pCsvParser);

                sxm_csv_delete(pCsvParser);

                if (SXM_E_OK != rc) {
                    break;
                }
            }
        }
        else {
            WARN_SDK("Problems with getting Description type from the input");
            break;
        }

        /* 3. Build stations */
        if (NULL != filesInputData.pStationsFile) {
            rc = sdkfiles_create_buffer_psv_parser(filesInputData.pStationsFile, '|',
                                          EV_PSV_LINE_SIZE_MAX, &pCsvParser);
            if (SXM_E_OK != rc) {
                break;
            }
            else {
                rc = ev_build_stations(dbfile, pCsvParser,
                                       index_block, &maxver);

                sxm_csv_delete(pCsvParser);

                if (SXM_E_OK != rc) {
                    break;
                }
            }
        }
        else {
            WARN_SDK("Problems with getting Station type from the input file");
            break;
        }

        /* Set the DB version to the Max # from the records */
        if ((version != -1) && ((uint)version > maxver)) {
            maxver = (uint)version;
        }

        /* Set the DB version to initial/never updated value */
        rc = sxm_tfile_update_version(dbfile, maxver);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to update version");
            break;
        }

        rc = sxm_tfile_commit(dbfile);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to commit file");
            break;
        }

        rc = sxm_tfile_stat(dbfile, &st);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(EV_SERVICE_NAME, st);

    }} /* switch (0) { default: { */

    if (NULL != dbfile) {
        sxm_tfile_close(dbfile);
    }

    return rc;
}

#ifdef SDKFILES_STANDALONE_BUILD

enum {
    EV_TQL_COLUMN_CHTYPE_RAW,
    EV_TQL_COLUMN_CHNUM_RAW,
    EV_TQL_COLUMN_CHTYPE = SXMTQL_MAKEID(EV_TQL_COLUMN_CHTYPE_RAW),
    EV_TQL_COLUMN_CHNUM = SXMTQL_MAKEID(EV_TQL_COLUMN_CHNUM_RAW),
};

SXMTQL_TABLES()
    SXMTQL_TABLE(stations)
        SXMTQL_COLUMN(region, INT, EvStation, region)
        SXMTQL_COLUMN(id, INT, EvStation, id)
        SXMTQL_COLUMN(ver, INT, EvStation, ver)
        SXMTQL_COLUMN(brand, STR, EvStation, brand)
        SXMTQL_COLUMN(logo, INT, EvStation, logo)
        SXMTQL_COLUMN(name, STR, EvStation, name)
        SXMTQL_COLUMN(ldesc, STR, EvStation, desc)
        SXMTQL_COLUMN(address, STR, EvStation, address)
        SXMTQL_COLUMN(city, STR, EvStation, city)
        SXMTQL_COLUMN(state, STR, EvStation, state)
        SXMTQL_COLUMN(zip, STR, EvStation, zip)
        SXMTQL_COLUMN(phone, STR, EvStation, phone)
        SXMTQL_COLUMN(lat, REAL, EvStation, lat)
        SXMTQL_COLUMN(lon, REAL, EvStation, lon)
        SXMTQL_COLUMN_ID(EV_TQL_COLUMN_CHTYPE, chtype, BLOB, EvStation, chtype)
        SXMTQL_COLUMN_ID(EV_TQL_COLUMN_CHNUM, chnum, BLOB, EvStation, chnum)
        SXMTQL_COLUMN(amen1, INT, EvStation, amen1)
        SXMTQL_COLUMN(amen2, INT, EvStation, amen2)
    SXMTQL_TABLE_END()
    SXMTQL_TABLE(logos)
        SXMTQL_COLUMN(id, INT, EvLogoRow, id)
        SXMTQL_COLUMN(sver, INT, EvLogoRow, sver)
        SXMTQL_COLUMN(mver, INT, EvLogoRow, mver)
        SXMTQL_COLUMN(lver, INT, EvLogoRow, lver)
        SXMTQL_COLUMN(mask, INT, EvLogoRow, mask)
    SXMTQL_TABLE_END()
    SXMTQL_TABLE(texts)
        SXMTQL_COLUMN(id, INT, EvTextRow, type.atype)
        SXMTQL_COLUMN(ver, INT, EvTextRow, type.ver)
        SXMTQL_COLUMN(stdesc, STR, EvTextRow, shortName)
        SXMTQL_COLUMN(ltdesc, STR, EvTextRow, longName)
    SXMTQL_TABLE_END()
SXMTQL_TABLES_END()

static int ev_row_lookup(int table, int id, SXMTqlValue *value,
                         const void *row_data, const void *arg)
{
    int rc = SXMTQL_DEFAULT_INTERFACE->row_lookup(table, id, value, row_data, arg);
    if ((rc == SXM_E_OK) && (value->type == SXM_TQL_TYPE_BLOB))
    {
        const EvStation *station = (const EvStation*)row_data;
        switch (id) {
            case EV_TQL_COLUMN_CHTYPE: {
                value->value.blob.data = (void*)&station->chtype[0];
                value->value.blob.count = station->chtype_count;
                value->value.blob.size = sizeof(station->chtype[0]);
            }
            break;
            case EV_TQL_COLUMN_CHNUM: {
                value->value.blob.data = (void*)&station->chnum[0];
                value->value.blob.count = station->chnum_count;
                value->value.blob.size = sizeof(station->chnum[0]);
            }
            break;
            default: {
                rc = SXM_E_INVAL;
            }
            break;
        }
    }
    return rc;
}

static int ev_value_output(int table, int column,
                           const SXMTqlValue *value, const void *arg)
{
    int rc;
    if (value->type == SXM_TQL_TYPE_BLOB)
    {
        if ((column == EV_TQL_COLUMN_CHTYPE) ||
            (column == EV_TQL_COLUMN_CHNUM))
        {
            byte count = (byte)value->value.blob.count;
            const byte *items = (const byte *)value->value.blob.data;
            sxm_printf("|");
            while (count --> 0) {
                sxm_printf("%d%s", (int)*items, (count ? "," : ""));
                ++items;
            }
            rc = SXM_E_OK;
        }
        else {
            rc = SXM_E_INVAL;
        }
    }
    else {
        rc = SXMTQL_DEFAULT_INTERFACE->value_output(table, column, value, arg);
    }
    return rc;
}
/************************************************************************
 *                                                                      *
 *            Transaction File Checker                                  *
 *            ========================                                  *
 *                                                                      *
 ************************************************************************/
void ev_check_tfile(const char *query, SXMMakePathCallback_t makePath) {
    SXMTFile *dbfile = NULL;
    void *data = NULL;
    SXMTFileStat st;
    SXMTqlStatement tql = NULL;
    SXMTqlCallback ev_tql_interface;
    char dbname[SXM_TFILE_NAME_LENGTH_MAX];

    switch (0) { default: {
        int rc;
        uint schema;
        const ushort *index_block;
        const uint *user;

        if (NULL != query) {
            ev_tql_interface = *SXMTQL_DEFAULT_INTERFACE;
            ev_tql_interface.row_lookup = ev_row_lookup;
            ev_tql_interface.value_output = ev_value_output; 
            if (SXM_E_OK != sxm_tql_statement(&tql, &ev_tql_interface,
                                              query, SXMTQL_SERVICE_TABLES)) {
                    WARN_SDK("Failed to create statement for TQL query '%s'", query);
                    break;
            }
            else if (NULL == tql) {
                break;
            }
        }

        (void)sxm_tfile_make_name(EV_SERVICE_NAME, dbname);

        dbfile = sxm_tfile_open_cust(EV_DB_FILE_TYPE, EV_SERVICE_NAME, dbname,
                                     "rb", EV_SERVICE_NAME, &schema, makePath, &rc);
        if (NULL == dbfile) {
            WARN_SDK("Failed to open file (%s)", sxm_sdk_format_result(rc));
            break;
        }
        if (schema != SXM_GRID_PACK_VERSION(EV_TFILE_SCHEMA_VERSION)) {
            WARN_SDK("Unsupported schema version %u, Grid %u",
                SXM_GRID_EXTRACT_SERVICE_SCHEMA(schema),
                SXM_GRID_EXTRACT_OWN_SCHEMA(schema));
            break;
        }

        rc = sxm_tfile_stat(dbfile, &st);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(EV_SERVICE_NAME, st);

        index_block = (const ushort*)sxm_tfile_root(dbfile);
        if (NULL == index_block) {
            WARN_SDK("Root is NULL");
            break;
        }

        user = sxm_tfile_user(dbfile);
        if (NULL == user) {
            WARN_SDK("Address of the user area is NULL");
            break;
        }

        /* LOGOS */
        if (((NULL != tql) && (SXM_E_OK == sxm_tql_query_table(tql, "logos")))
            || (NULL == tql)) {
            EvLogoRow row;
            const EvLogo *logos;

            if (NULL == tql) {
                DEBUG_SDK(" ");
            }
            data = sxm_tfile_alloc_and_read(dbfile, user[EV_LOGO_BLOCK_INDEX],
                                            user[EV_LOGO_COUNT_INDEX], NULL, &rc);
            if (NULL == data) {
                WARN_SDK("Read error for Logo data (%s)", sxm_sdk_format_result(rc));
                break;
            }

            for (row.id = 0, logos = (const EvLogo *)data;
                 row.id < EV_MAX_LOGOS;
                 ++row.id, ++logos)
            {
                row.sver = logos->version[EV_LOGO_SMALL];
                row.mver = logos->version[EV_LOGO_MEDIUM];
                row.lver = logos->version[EV_LOGO_LARGE];
                row.mask = logos->mask;
                if (NULL == tql) {
                    if (0 != row.mask) {
                        DEBUG_SDK("Logo: %d; ", row.id);

                        if (0 != (row.mask & BIT(EV_LOGO_SMALL)))
                            DEBUG_SDK("Small Ver: %d: ", row.sver);

                        if (0 != (row.mask & BIT(EV_LOGO_MEDIUM)))
                            DEBUG_SDK("Medium Ver: %d: ", row.mver);

                        if (0 != (row.mask & BIT(EV_LOGO_LARGE)))
                            DEBUG_SDK("Large Ver: %d: ", row.lver);
                        DEBUG_SDK(" ");
                    }
                }
                else {
                    rc = SXM_E_NOENT;
                    if (0 != row.mask) {
                        rc = sxm_tql_evaluate(tql, &row);
                    }
                    if ((rc != SXM_E_OK) && (rc != SXM_E_NOENT)) {
                        WARN_SDK("Failed to evaluate TQL statement (%s)", sxm_sdk_format_result(rc));
                    }
                }
            }
            sxe_free(data);
            data = NULL;
        }

        /* TEXTS */
        if (((NULL != tql) && (SXM_E_OK == sxm_tql_query_table(tql, "texts")))
            || (NULL == tql))
        {
            uint numtexts;
            EvTextRow row;
            const byte *text_data_start;

            data = sxm_tfile_alloc_and_read(dbfile, user[EV_TEXT_BLOCK_INDEX],
                                            user[EV_TEXT_COUNT_INDEX], NULL, &rc);
            if (NULL == data) {
                WARN_SDK("Read error for Text data (%s)", sxm_sdk_format_result(rc));
                break;
            }

            numtexts = *(const uint *)data;
            text_data_start = (const byte*)((const uint*)data + (numtexts + 1));

            if (NULL == tql) {
                DEBUG_SDK(" ");
            }

            for (row.type.atype = 0; row.type.atype < numtexts; ++row.type.atype) {
                const uint offset =  *((uint*)data + row.type.atype + 1);
                size_t short_len;

                if (UINT_MAX == offset) {
                    /* Ignore empty records */
                    continue;
                }

                row.type.ver = *(text_data_start + offset);
                row.shortName = (const char*)(text_data_start + offset + 1);
                short_len = strlen(row.shortName) + 1; /* Strlen doesn't account for the null terminator */
                row.longName = row.shortName + short_len;

                if (NULL == tql) {
                    DEBUG_SDK("Text %d: %u, %s, %s", row.type.atype, row.type.ver, row.shortName, row.longName);
                }
                else {
                    rc = sxm_tql_evaluate(tql, &row);
                    if ((rc != SXM_E_OK) && (rc != SXM_E_NOENT)) {
                        WARN_SDK("Failed to evaluate TQL statement (%s)", sxm_sdk_format_result(rc));
                    }
                }
            }
            sxe_free(data);
            data = NULL;
        }

        if (NULL == tql) {
            DEBUG_SDK(" ");
        }

        /* STATIONS */
        if (((NULL != tql) && (SXM_E_OK == sxm_tql_query_table(tql, "stations")))
            || (NULL == tql)) {
            EvStation station;
            for (station.region = 0; station.region <= (int)SXM_GRID_REGION_ID_MAX; ++station.region, index_block += 2) {
                if (index_block[1] > 0 ) {
                    const uint *dbr;
                    data = sxm_tfile_alloc_and_read(dbfile, index_block[0], index_block[1], NULL, &rc);
                    if (NULL == data) {
                        WARN_SDK("Read error for Region data (%s)", sxm_sdk_format_result(rc));
                        break;
                    }
                    dbr = (const uint *)data;

                    if (NULL == tql) {
                        DEBUG_SDK("\nRegion %6d:   Offset %u   Count %u   Loc ID max %u",
                               station.region, index_block[0], index_block[1], dbr[0]);
                    }

                    for (station.id = EV_MIN_STATION_ID; station.id <= dbr[0]; ++station.id) {
                        if (dbr[station.id] != SXM_DB_INVALID_ENTRY) {
                            int k;
                            const byte *rec = (const byte*)(dbr + (dbr[0] + 1)) + dbr[station.id];
                            char sphone[SXM_GRID_PHONE_LENGTH];
                            
                            station.lon = fix2float(*(int *)(void*)rec);
                            station.lat = fix2float(*(int *)(void*)(rec + 4));
                            station.ver = *(short *)(void*)(rec + 8);
                            station.amen1 = *(ushort *)(void*)(rec + 10);
                            station.amen2 = *(ushort *)(void*)(rec + 12);
                            station.logo = *(short *)(void*)(rec + 14);
                            station.chtype_count = *(byte *)(rec + 16);

                            rec += 17;

                            for (k = 0; k < station.chtype_count; ++k) {
                                station.chtype[k] = rec[k];
                            }

                            station.chnum_count = *(byte *)(rec + station.chtype_count);
                            rec += (station.chtype_count + 1);

                            for (k = 0; k < station.chnum_count; ++k) {
                                station.chnum[k] = rec[k];
                            }

                            rec += station.chnum_count;
                            station.phone = grid_decode_phone(&sphone[0], sizeof(sphone), rec);
                            rec += SXM_GRID_PHONE_BYTELEN;
                            station.brand = (const char*)rec;
                            rec += strlen((const char*)rec) + 1;
                            station.name = (const char*)rec;
                            rec += strlen((const char*)rec) + 1;
                            station.desc = (const char*)rec;
                            rec += strlen((const char*)rec) + 1;
                            station.address = (const char*)rec;
                            rec += strlen((const char*)rec) + 1;
                            station.city = (const char*)rec;
                            rec += strlen((const char*)rec) + 1;
                            station.state = (const char*)rec;
                            rec += strlen((const char*)rec) + 1;
                            station.zip = (const char*)rec;

                            if (NULL != tql) {
                                rc = sxm_tql_evaluate(tql, &station);
                                if ((rc != SXM_E_OK) && (rc != SXM_E_NOENT)) {
                                    WARN_SDK("Failed to evaluate TQL statement (%s)",
                                             sxm_sdk_format_result(rc));
                                }
                            }
                            else {
                                DEBUG_SDK("\nLocation %d-%d\n"
                                    "-------------------------------------------\n"
                                    "          Lat & Lon: %f %f\n"
                                    "            Version: %02u\n"
                                    "               Logo: %02u\n"
                                    "           Amenity1: 0x%04X\n"
                                    "           Amenity2: 0x%04X",
                                    station.region, station.id,
                                    station.lat, station.lon,
                                    station.ver, station.logo,
                                    (uint)station.amen1, (uint)station.amen2);
                                DEBUG_SDK("         Types (%02d):", station.chtype_count);
                                for (k = 0; k < station.chtype_count; ++k) {
                                    DEBUG_SDK("                     %02d", station.chtype[k]);
                                }
                                DEBUG_SDK("         Plugs (%02d):", station.chnum_count);
                                for (k = 0; k < station.chnum_count; ++k) {
                                    DEBUG_SDK("                     %02d", station.chnum[k]);
                                }
                                DEBUG_SDK("              Brand: %s\n"
                                    "               Name: %s\n"
                                    "        Description: %s\n"
                                    "            Address: %s, %s, %s, %s\n"
                                    "              Phone: %s\n",
                                    station.brand, station.name,  station.desc,
                                    station.address, station.city, station.state,
                                    station.zip, station.phone);
                            }
                        }
                    }
                    sxe_free(data);
                    data = NULL;
                }
            }
        }
    }}

    if (NULL != data) {
        sxe_free(data);
    }
    if (NULL != dbfile) {
        sxm_tfile_close(dbfile);
    }
    if (NULL != tql) {
        sxm_tql_statement_destroy(tql);
        tql = NULL;
    }
}

/************************************************************************
 *                                                                      *
 *            Cycle File Checker                                        *
 *            ==================                                        *
 *                                                                      *
 ************************************************************************/

void ev_check_cfile(SXMMakePathCallback_t makePath) {

    EvSave *cfiledata = NULL;
    SXMCFile *cfile;

    switch (0) { default: {
        int rc;
        uint fileschema;
        SXMCFileValidationResult val;
        uint idx, jdx;
        int sec;
        /* Try to load the file */
        cfile = sxm_cfile_open_ro(EV_SERVICE_NAME, EV_SERVICE_CFILE_NAME, makePath);
        if (NULL == cfile) {
            WARN_SDK("Failed to open CFile");
            break;
        }
        /* Load the cycle file */
        rc = sxm_cfile_alloc_and_load(cfile, sizeof(*cfiledata), (ptr*)&cfiledata);
        if (((size_t)rc * sizeof(SXMSector)) != sizeof(*cfiledata)) {
            WARN_SDK("Failed read %d bytes (rc=%d)", sizeof(*cfiledata), rc);
            break;
        }
        /* Check version and format */
        rc = sxm_cfile_check_format(&cfiledata->root, EV_SERVICE_NAME, &fileschema);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to check format/schema (%s)", sxm_sdk_format_result(rc));
            break;
        }
        DEBUG_SDK("Schema version %u", fileschema);
        if (EV_CFILE_SCHEMA_VERSION != fileschema) {
            WARN_SDK("Unsupported schema version %u", fileschema);
            break;
        }
        /* Validate the file and print data for valid section(s) only */
        val = sxm_cfile_validate(&cfiledata->root);
        DEBUG_SDK("Overall validation result is %d", val);
        /* Do section by sections validation and output */
        for (sec = EV_SECTION_FIRST; sec < EV_SECTIONS_COUNT; ++sec) {
            /* Do section check */
            if (!sxm_cfile_check(&cfiledata->root, (uint)sec, FALSE)) {
                DEBUG_SDK("sec #% is corrupted via light check", sec);
            }
            else if (!sxm_cfile_check(&cfiledata->root, (uint)sec, TRUE)) {
                DEBUG_SDK("sec #% is corrupted via deep check", sec);
            }
            else {
                const SXMCFileSection *psec = &cfiledata->root.sections[sec];
                grid_cfile_sec_stat(&cfiledata->root, sec);
                switch (sec) {
                    case EV_TEXT1:
                    case EV_TEXT2: {
                        const EvChargerTypes * texts =
                            (sec == EV_TEXT1) ? &cfiledata->texts1.texts1[0] :
                                                &cfiledata->texts2.texts2[0];
                        for (idx = 0; idx < cfiledata->root.sections[sec].count; ++idx) {
                            DEBUG_SDK("Atype: %d, Ctype: %d, Ver: %d, Charge Type: %s, %s",
                                texts[idx].atype, texts[idx].chtype, texts[idx].ver,
                                texts[idx].shortName, texts[idx].longName);
                        }
                    }
                    break;
                    case EV_BASE: {
                        const SXMGridBaseLine *b = &cfiledata->baseb.baseb[0];
                        DEBUG_SDK("BASEB");
                        for (idx = 0; idx < ARRAY_SIZE(cfiledata->baseb.baseb); ++idx, ++b) {
                            DEBUG_SDK("    [%1d]:  region %d", idx, b->region);
                            for (jdx = 0; jdx < ARRAY_SIZE(b->safe); ++jdx) {
                                DEBUG_SDK("        [%2d]:  pktix %d crc %08x pl %d", jdx,
                                    b->safe[jdx].pktix, b->safe[jdx].crc, b->safe[jdx].pl);
                            }
                        }
                    }
                    break;
                    case EV_HEAP: {
                        DEBUG_SDK("HEAP");
                        for (idx = 0; idx < psec->count; ++idx) {
                            if (0 != idx) {
                                if (0 == (idx % (sizeof(uint) * 8))) {
                                    DEBUG_SDK(" ");
                                }
                                else if (0 == (idx % 4)) {
                                    DEBUG_SDK(" ");
                                }
                            }
                            /* - means not used, * - used one */
                            DEBUG_SDK("%c", BITP(cfiledata->root.map, idx + psec->heap_map_off) ? '-' : '*');
                        }
                        DEBUG_SDK(" ");
                    }
                    break;
                    case EV_PPOI: {
                        const EvFavPersData *ppoi = &cfiledata->fav_loc.fav_loc[0];
                        const EvFavLocation *ppoi_loc; 
                        DEBUG_SDK("PPOI storage has %u item(s)", ppoi->count);
                        for (ppoi_loc = &ppoi->locations[0], idx = 0; idx < ppoi->count; ++idx, ++ppoi_loc) {
                            DEBUG_SDK("    [%4d]: ID:%08x, flags:%08x",
                                idx, ppoi_loc->ppoi_spec.ppoi_id, ppoi_loc->ppoi_spec.type_flags);
                        }
                    }
                    break;
                }
            }
        }
    }}

    if (NULL != cfiledata) {
        sxe_free(cfiledata);
    }
    if (NULL != cfile) {
        sxm_cfile_close(cfile, NULL);
    }
}

#endif /* #ifdef SDKFILES_STANDALONE_BUILD */
