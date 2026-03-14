/************************************************************************
 *                                                                      *
 *            Build and Analise the fuel database and cycle file        *
 *            ==================================================        *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG spDebugTag

#include "sdkfiles.h"

/** NB: TO BE SURE THAT ALL DATA STRUCTURES AND MACROSES ARE THE SAME **/
#define SDKFILES_BUILDER
#include <fuel/sxm_gfuel_internal.h>
#undef SDKFILES_BUILDER

enum {
    /** \name Common for Fuel(s)
     * @{
     */
    /** Block size applies to both FUEL and CANFUEL */
    FUEL_BLOCK_SIZE = 5120U,
    /** Defines Fuel t-file use data size in single block */
    FUEL_BLOCK_USER_SIZE = sxm_tfile_bsize_static(FUEL_BLOCK_SIZE),
    /** Defines Fuel root size in blocks */
    FUEL_ROOT_BLOCK_COUNT =
        (((FUEL_MAX_REGIONS * (2 * sizeof(ushort))) + FUEL_BLOCK_SIZE - 1) / FUEL_BLOCK_SIZE),
    /** Defines size of the root in bytes aligned by block size */
    FUEL_ROOT_SIZE = FUEL_ROOT_BLOCK_COUNT * FUEL_BLOCK_SIZE,
    /** Maximum size of the line in psv files */
    FUEL_PSV_LINE_SIZE_MAX = 512,
    /** @} */

    /** \name US Fuel
     * @{
     */
    /** Number of bytes for Fuel Station storage by Region */
    FUEL_TFILE_DATA_SIZE = 2997U * 8192U,
    /** Defines overall T-File size on blocks */
    FUEL_TFILE_BLOCK_COUNT =
        (((sizeof(SXMTFileHeader) + FUEL_BLOCK_SIZE - 1) / FUEL_BLOCK_SIZE) +
        (FUEL_ROOT_BLOCK_COUNT * SXM_TFILE_TRANSACTION_MAX) +
        ((FUEL_TFILE_DATA_SIZE + FUEL_BLOCK_USER_SIZE - 1) / FUEL_BLOCK_USER_SIZE)),
    /** Final T-File size on bytes, just FYI */
    FUEL_TFILE_FILE_SIZE = FUEL_TFILE_BLOCK_COUNT * FUEL_BLOCK_SIZE,
    /** Per-region data size limit, in bytes, including index data */
    FUEL_REGION_DATA_SIZE_MAX = 400000,
    /** @} */

    /** \name Canadian Fuel
     * @{
     */
    /** Number of bytes for CanFuel Station storage by Region */
    CANFUEL_TFILE_DATA_SIZE = 283U * 8192U,
    /** Defines overall T-File size on blocks */
    CANFUEL_TFILE_BLOCK_COUNT =
        (((sizeof(SXMTFileHeader) + FUEL_BLOCK_SIZE - 1) / FUEL_BLOCK_SIZE) +
        (FUEL_ROOT_BLOCK_COUNT * SXM_TFILE_TRANSACTION_MAX) +
        ((CANFUEL_TFILE_DATA_SIZE + FUEL_BLOCK_USER_SIZE - 1) / FUEL_BLOCK_USER_SIZE)),
    /** Final T-File size on bytes, just FYI */
    CANFUEL_TFILE_FILE_SIZE = CANFUEL_TFILE_BLOCK_COUNT * FUEL_BLOCK_SIZE,
    /** Per-region data size limit, in bytes, including index data */
    CANFUEL_REGION_DATA_SIZE_MAX = 524288
    /** @} */
};

typedef enum sxm_gfuel_type_enum {
    SXM_GFUEL_US = 0, //!< US Fuel Prices Service
    SXM_GFUEL_CAN //!< Canadian Fuel Prices Service
} SXMGFuelType; //!< Fuel service type

typedef struct fuel_sdk_files_input_data_struct {
    SXMTFile *pDbFile; //!< T-File
    uint maxVersion; //!< Max version
    SXMGFuelType type; //!< Fuel service type
    const char* spDebugTag; //!< Debug tag
    size_t sRegionDataSizeMax; //!< Region's max data size
} FuelSdkFilesInputData;

typedef struct fuel_station_struct {
    uint region, id;
    ushort ver;
    const char *brand, *name, *address,
               *city, *state, *zip, *phone;
    double lat, lon;
    ushort amen1, amen2;
} FuelStation;

static int fuel_build_stations(FuelSdkFilesInputData *pInputData,
                               SxmCsvParser *pCsv)
{
    int rc = SXM_E_OK;
    SXMTFileStream *pStream = NULL;
    uint *pFuelIndex = NULL;
    const char *spDebugTag = pInputData->spDebugTag;
    UNUSED_VAR(spDebugTag);

    switch (0) { default: {

        int iver, iregion, iid, ibrand, iname, iaddress, icity,
            istate, izip, iphone, ilat, ilon, iamen1, iamen2;
        int prevRegion = -1;
        uint rmask[(FUEL_MAX_REGIONS + SXM_ARCH_INT_BITS - 1) / SXM_ARCH_INT_BITS];
        ushort *pRootBlock = NULL;

        /* Read fields indexes */

        iregion = sxm_csv_index(pCsv, "REGION");
        if (iregion < 0) {
            WARN_SDK("Column 'REGION' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iid = sxm_csv_index(pCsv, "ID");
        if (iid < 0) {
            WARN_SDK("Column 'ID' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iver = sxm_csv_index(pCsv, "VER");
        if (iver < 0) {
            WARN_SDK("Column 'VER' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ibrand = sxm_csv_index(pCsv, "BRAND");
        if (ibrand < 0) {
            WARN_SDK("Column 'BRAND' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iname = sxm_csv_index(pCsv, "NAME");
        if (iname < 0) {
            WARN_SDK("Column 'NAME' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iaddress = sxm_csv_index(pCsv, "ADDRESS");
        if (iaddress < 0) {
            WARN_SDK("Column 'ADDRESS' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        icity = sxm_csv_index(pCsv, "CITY");
        if (icity < 0) {
            WARN_SDK("Column 'CITY' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        istate = sxm_csv_index(pCsv, "STATE");
        if (istate < 0) {
            WARN_SDK("Column 'STATE' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        izip = sxm_csv_index(pCsv, "ZIP");
        if (izip < 0) {
            WARN_SDK("Column 'ZIP' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iphone = sxm_csv_index(pCsv, "PHONE");
        if (iphone < 0) {
            WARN_SDK("Column 'PHONE' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ilat = sxm_csv_index(pCsv, "LAT");
        if (ilat < 0) {
            WARN_SDK("Column 'LAT' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ilon = sxm_csv_index(pCsv, "LON");
        if (ilon < 0) {
            WARN_SDK("Column 'LON' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iamen1 = sxm_csv_index(pCsv, "AMEN1");
        if (iamen1 < 0) {
            WARN_SDK("Column 'AMEN1' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iamen2 = sxm_csv_index(pCsv, "AMEN2");
        if (iamen2 < 0) {
            WARN_SDK("Column 'AMEN2' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        /* Initialize regions mask */
        memset(rmask, 0, sizeof(rmask));

        /* Get root block data pointer.
           2048 regions. 2 byte offset, 2 byte count. */
        pRootBlock = (ushort *)sxm_tfile_root(pInputData->pDbFile);
        if (NULL == pRootBlock) {
            WARN_SDK("Failed to get root");
            rc = SXM_E_ERROR;
            break;
        }

        /* Allocate space for fuel index table */
        pFuelIndex = (uint*)sxe_malloc(FUEL_MAX_STATIONS * sizeof(*pFuelIndex));
        if (NULL == pFuelIndex) {
            WARN_SDK("Failed to allocate space for fuel index");
            rc = SXM_E_NOMEM;
            break;
        }

        /* Create the stream for update */
        rc = sxm_tstream_create(pInputData->pDbFile, &pStream);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to create stream (%s)", sxm_sdk_format_result(rc));
            break;
        }

        while (SXM_E_OK == rc) {
            int region, id, ver;
            fix lat, lon;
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

            /* Read and verify REGION */
            rc = sxm_csv_get_int_val(pCsv, (uint)iregion, &region);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get REGION. Line: %u",
                    sxm_csv_current_line(pCsv));
                break;
            }

            if (!SXM_GRID_REGION_IS_VALID(region)) {
                WARN_SDK("Unsupported Region ID: %d, "
                          "ignoring this record. Line: %u",
                          region, sxm_csv_current_line(pCsv));
                continue;
            }

            /* Skip this record if region has already been committed */
            if (BITP(rmask, region)) {
                WARN_SDK("Repeat Region %d, "
                          "ignoring this record. Line: %u",
                          region, sxm_csv_current_line(pCsv));
                continue;
            }

            /* Read and verify ID */
            rc = sxm_csv_get_int_val(pCsv, (uint)iid, &id);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get ID. Line: %u",
                    sxm_csv_current_line(pCsv));
                break;
            }

            if (!IS_IN_RANGE(id, FUEL_MIN_STATION_ID, FUEL_MAX_STATION_ID)) {
                WARN_SDK("Unsupported Station ID: %d region %d,"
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

            if (!IS_IN_RANGE(ver, 0, FUEL_MAX_VER)) {
                WARN_SDK("Unsupported VER: %d, "
                          "ignoring this record. Line: %u",
                          ver, sxm_csv_current_line(pCsv));
                continue;
            }

            if ((uint)ver > pInputData->maxVersion) {
                pInputData->maxVersion = (uint)ver;
            }

            if (region != prevRegion) {
                if (prevRegion >= 0) {

                    /* Check the whole Region's data size */
                    if (pInputData->sRegionDataSizeMax <=
                        (sxm_tstream_tell(pStream) + ((pFuelIndex[0] + 1) * sizeof(uint)))) {

                        region_size_warning(prevRegion,
                                            (pFuelIndex[0] + 1) * sizeof(uint),
                                            sxm_tstream_tell(pStream),
                                            pInputData->sRegionDataSizeMax);
                    }

                    /* Save the region and set the saved region mask */
                    rc = grid_saveregion(pInputData->pDbFile, pStream, prevRegion,
                                         pRootBlock, pFuelIndex);
                    if (rc != SXM_E_OK) {
                        WARN_SDK("Failed to save region %d (%s)", prevRegion, sxm_sdk_format_result(rc));
                        if (rc == SXM_E_NOMEM) {
                            /* stop processing but complete DB even if number of blocks
                               is not enough */
                            rc = SXM_E_OK;
                        }
                        break;
                    }
                    BITS(rmask, prevRegion);
                }

                memset(pFuelIndex, 0xFF, FUEL_MAX_STATIONS * sizeof(*pFuelIndex));
                pFuelIndex[0] = 0;
                prevRegion = region;
            }

            pFuelIndex[id] = (uint)sxm_tstream_tell(pStream);

            /* Read LON */
            rc = sxm_csv_get_fix_val(pCsv, (uint)ilon, &lon);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get LON. Line: %u",
                          sxm_csv_current_line(pCsv));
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

            sput4(pStream, lon);
            sput4(pStream, lat);
            sput2(pStream, (short)ver);
            pText = sxm_csv_str_val(pCsv, (uint)iamen1, NULL);
            sput2(pStream, (short)grid_encode_amen(pText));
            pText = sxm_csv_str_val(pCsv, (uint)iamen2, NULL);
            sput2(pStream, (short)grid_encode_amen(pText));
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
            sputb(pStream, phone, sizeof(phone));

            pText = sxm_csv_str_val(pCsv, (uint)ibrand, NULL);
            if (strlen(pText) < FUEL_MAX_BRAND_LEN)
            {
                /* "UNBRANDED" is a pre-defined text for Brand Code 0 (SXE-6921)
                   so replacing it with empty string */
                if (0 == strcmp(pText, "UNBRANDED")) {
                    sputs(pStream, "");
                }
                else {
                    sputs(pStream, pText);
                }
            }
            else
            {
                char truncatedBrand[FUEL_MAX_BRAND_LEN];
                memcpy(truncatedBrand, pText, FUEL_MAX_BRAND_LEN - 1);
                truncatedBrand[FUEL_MAX_BRAND_LEN - 1] = '\0';
                sputs(pStream, truncatedBrand);

                string_limit_warning("BRAND", pText,
                                     FUEL_MAX_BRAND_LEN,
                                     truncatedBrand,
                                     sxm_csv_current_line(pCsv));
            }

            pText = sxm_csv_str_val(pCsv, (uint)iname, NULL);
            if (strlen(pText) < FUEL_NAME_SIZE_MAX)
            {
                sputs(pStream, pText);
            }
            else
            {
                char truncatedName[FUEL_NAME_SIZE_MAX];
                memcpy(truncatedName, pText, FUEL_NAME_SIZE_MAX - 1);
                truncatedName[FUEL_NAME_SIZE_MAX - 1] = '\0';
                sputs(pStream, truncatedName);

                string_limit_warning("NAME", pText,
                                     FUEL_NAME_SIZE_MAX,
                                     truncatedName,
                                     sxm_csv_current_line(pCsv));
            }

            pText = sxm_csv_str_val(pCsv, (uint)iaddress, NULL);
            if (strlen(pText) < FUEL_ADDRESS_SIZE_MAX)
            {
                sputs(pStream, pText);
            }
            else
            {
                char truncatedAddress[FUEL_ADDRESS_SIZE_MAX];
                memcpy(truncatedAddress, pText, FUEL_ADDRESS_SIZE_MAX - 1);
                truncatedAddress[FUEL_ADDRESS_SIZE_MAX - 1] = '\0';
                sputs(pStream, truncatedAddress);

                string_limit_warning("ADDRESS", pText,
                                     FUEL_ADDRESS_SIZE_MAX,
                                     truncatedAddress,
                                     sxm_csv_current_line(pCsv));
            }

            pText = sxm_csv_str_val(pCsv, (uint)icity, NULL);
            if (strlen(pText) < FUEL_CITY_SIZE_MAX)
            {
                sputs(pStream, pText);
            }
            else
            {
                char truncatedCity[FUEL_CITY_SIZE_MAX];
                memcpy(truncatedCity, pText, FUEL_CITY_SIZE_MAX - 1);
                truncatedCity[FUEL_CITY_SIZE_MAX - 1] = '\0';
                sputs(pStream, truncatedCity);

                string_limit_warning("CITY", pText,
                                     FUEL_CITY_SIZE_MAX,
                                     truncatedCity,
                                     sxm_csv_current_line(pCsv));
            }

            /*== STATE ==*/
            pText = sxm_csv_str_val(pCsv, (uint)istate, NULL);
            if (strlen(pText) < FUEL_STATE_SIZE_MAX)
            {
                sputs(pStream, pText);
            }
            else
            {
                char truncatedState[FUEL_STATE_SIZE_MAX];
                memcpy(truncatedState, pText, FUEL_STATE_SIZE_MAX - 1);
                truncatedState[FUEL_STATE_SIZE_MAX - 1] = '\0';
                sputs(pStream, truncatedState);

                string_limit_warning("STATE", pText,
                                     FUEL_STATE_SIZE_MAX,
                                     truncatedState,
                                     sxm_csv_current_line(pCsv));
            }

            /*== ZIP ==*/
            rc = SXM_E_OK;
            if (pInputData->type == SXM_GFUEL_US)
            {
                /* it has to be numerical */
                const int numZip = sxm_csv_int_val(pCsv, (uint)izip, &rc);
                if ((rc == SXM_E_OK) && (numZip > FUEL_MAX_ZIP_NUMERICAL))
                {
                    rc = SXM_E_CORRUPT;
                }
            }
            pText = sxm_csv_str_val(pCsv, (uint)izip, NULL);
            if ((rc == SXM_E_OK) && (strlen(pText) < FUEL_ZIP_SIZE_MAX))
            {
                sputs(pStream, pText);
            }
            else
            {
                rc = SXM_E_CORRUPT;
            }
            if (rc != SXM_E_OK)
            {
                if (pInputData->type == SXM_GFUEL_US)
                {
                    sputs(pStream, "");

                    WARN_SDK("Invalid US ZIP Code: %s. Line: %u",
                             pText, sxm_csv_current_line(pCsv));
                }
                else
                {
                    char truncatedZip[FUEL_ZIP_SIZE_MAX];
                    memcpy(truncatedZip, pText, FUEL_ZIP_SIZE_MAX - 1);
                    truncatedZip[FUEL_ZIP_SIZE_MAX - 1] = '\0';
                    sputs(pStream, truncatedZip);

                    string_limit_warning("ZIP", pText,
                                        FUEL_ZIP_SIZE_MAX,
                                        truncatedZip,
                                        sxm_csv_current_line(pCsv));
                }
                rc = SXM_E_OK;
            }

            salign(pStream, sizeof(uint));

            /* Check that the station coordinates do belong to the region */
            if (0 == grid_check_location((ushort)region, lat, lon)) {
                WARN_SDK("Station %d outside the region %d "
                          "(lat: %s [%d], lon: %s [%d]). Line: %u",
                          id, region,
                          sxm_csv_str_val(pCsv, (uint)ilat, NULL), (int)lat,
                          sxm_csv_str_val(pCsv, (uint)ilon, NULL), (int)lon,
                          sxm_csv_current_line(pCsv));
            }

            /* Index[0] is our "max index"/"max # of records" */
            if ((uint)id > pFuelIndex[0]) {
                pFuelIndex[0] = (uint)id;
            }
        }

        /* Save the last region */
        if ((rc == SXM_E_OK) && (prevRegion >= 0)) {

            /* Check the whole Region's data size */
            if (pInputData->sRegionDataSizeMax <=
                (sxm_tstream_tell(pStream) + ((pFuelIndex[0] + 1) * sizeof(uint)))) {

                region_size_warning(prevRegion,
                                    (pFuelIndex[0] + 1) * sizeof(uint),
                                    sxm_tstream_tell(pStream),
                                    pInputData->sRegionDataSizeMax);
            }

            rc = grid_saveregion(pInputData->pDbFile, pStream, prevRegion,
                                 pRootBlock, pFuelIndex);
            if (rc != SXM_E_OK) {
                WARN_SDK("Failed to save region %d (%s)", prevRegion, sxm_sdk_format_result(rc));
                if (rc == SXM_E_NOMEM) {
                    /* stop processing but complete DB even if number of blocks
                    is not enough */
                    rc = SXM_E_OK;
                }
                break;
            }
        }
    }} /* switch (0) { default: { */

    if (NULL != pStream) {
        sxm_tstream_destroy(pStream);
    }

    if (NULL != pFuelIndex) {
        sxe_free(pFuelIndex);
    }

    return rc;
}

static int fuel_files_input_callback(const SXMFilesInputProps *pProps,
                                     const SXMFilesInputRecord *pRecord,
                                     void *pUserData)
{
    int rc = SXM_E_OK;
    SxmCsvParser *pPsvParser = NULL;
    FuelSdkFilesInputData *pInputData = (FuelSdkFilesInputData*)pUserData;

    UNUSED_VAR(pProps);

    rc = sdkfiles_create_buffer_psv_parser(pRecord, '|',
                                  FUEL_PSV_LINE_SIZE_MAX,
                                  &pPsvParser);
    if (SXM_E_OK == rc) {

        rc = fuel_build_stations(pInputData, pPsvParser);

        sxm_csv_delete(pPsvParser);
    }

    return rc;
}

static int fuel_build_internal(const SXMFilesInput *pFilesInput,
                               int version, uint bcount,
                               const char *pFormat, uint schema,
                               SXMGFuelType type,
                               SXMMakePathCallback_t makePath,
                               const char *spDebugTag,
                               size_t sRegionDataSizeMax)
{
    int rc = SXM_E_OK;
    FuelSdkFilesInputData filesInputData;
    memset(&filesInputData, 0, sizeof(filesInputData));
    filesInputData.type = type;
    filesInputData.spDebugTag = spDebugTag;
    filesInputData.sRegionDataSizeMax = sRegionDataSizeMax;

    switch (0) { default: {

        SXMTFileStat st;
        char dbname[SXM_TFILE_NAME_LENGTH_MAX];

        (void)sxm_tfile_make_name(pFormat, dbname);

        filesInputData.pDbFile =
                 sxm_tfile_create(FUEL_SERVICE_DB_FILE_TYPE,
                                  pFormat, dbname, pFormat,
                                  SXM_GRID_PACK_VERSION(schema),
                                  SXM_TFILE_VERSION,
                                  FUEL_ROOT_SIZE,
                                  bcount, FUEL_BLOCK_SIZE, makePath, &rc);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to create DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_start(filesInputData.pDbFile);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to start transaction (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* Enumerate psv files */
        rc = sxm_files_input_enumerate(pFilesInput, "psv",
                                       &fuel_files_input_callback,
                                       &filesInputData);
        if (SXM_E_OK != rc) {
            WARN_SDK("Input files enumeration failed (%s)", sxm_sdk_format_result(rc));
            break;
        }

        if ((version != -1) && ((uint)version > filesInputData.maxVersion)) {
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
                  spDebugTag, st.dversion, SXM_GRID_EXTRACT_SERVICE_SCHEMA(st.dschema),
                  SXM_GRID_EXTRACT_OWN_SCHEMA(st.dschema), st.fsize, st.ubsize,
                  st.usize, (st.usize * 100) / st.fsize);

    }} /* switch (0) { default: { */

    if (NULL != filesInputData.pDbFile) {
        sxm_tfile_close(filesInputData.pDbFile);
    }

    return rc;
}

#if SXM_USE_FUEL
int fuel_build(const SXMFilesInput *pFilesInput,
               SXMMakePathCallback_t makePath, 
               int version)
{

    return fuel_build_internal(pFilesInput,
                               version, FUEL_TFILE_BLOCK_COUNT,
                               FUEL_SERVICE_NAME,
                               FUEL_TFILE_SCHEMA_VERSION,
                               SXM_GFUEL_US,
                               makePath,
                               FUEL_SERVICE_NAME,
                               FUEL_REGION_DATA_SIZE_MAX);
}
#endif

#if SXM_USE_CANFUEL
int canfuel_build(const SXMFilesInput *pFilesInput,
                  SXMMakePathCallback_t makePath,
                  int version)
{

    return fuel_build_internal(pFilesInput, version,
                               CANFUEL_TFILE_BLOCK_COUNT,
                               CANFUEL_SERVICE_NAME,
                               FUEL_TFILE_SCHEMA_VERSION,
                               SXM_GFUEL_CAN,
                               makePath,
                               CANFUEL_SERVICE_NAME,
                               CANFUEL_REGION_DATA_SIZE_MAX);
}
#endif

/*******************************************************************************
*
* Function    :  fuel_ver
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
void fuel_ver(const char *pSource, BOOL isArchive, void *pUserData) {
    const char *start;
    int *pVersion = (int *)pUserData;
    const char *pFileName = sdkfiles_get_file_name_pointer(pSource);

    UNUSED_VAR(isArchive);

    start = strpbrk(pFileName, "0123456789");
    if (NULL != start) {
        *pVersion = atoi(start);
    }

    return;
}

#ifdef SDKFILES_STANDALONE_BUILD

SXMTQL_TABLES()
    SXMTQL_TABLE(stations)
        SXMTQL_COLUMN(region, INT, FuelStation, region)
        SXMTQL_COLUMN(id, INT, FuelStation, id)
        SXMTQL_COLUMN(ver, INT, FuelStation, ver)
        SXMTQL_COLUMN(brand, STR, FuelStation, brand)
        SXMTQL_COLUMN(name, STR, FuelStation, name)
        SXMTQL_COLUMN(address, STR, FuelStation, address)
        SXMTQL_COLUMN(city, STR, FuelStation, city)
        SXMTQL_COLUMN(state, STR, FuelStation, state)
        SXMTQL_COLUMN(zip, STR, FuelStation, zip)
        SXMTQL_COLUMN(phone, STR, FuelStation, phone)
        SXMTQL_COLUMN(lat, REAL, FuelStation, lat)
        SXMTQL_COLUMN(lon, REAL, FuelStation, lon)
        SXMTQL_COLUMN(amen1, INT, FuelStation, amen1)
        SXMTQL_COLUMN(amen2, INT, FuelStation, amen2)
    SXMTQL_TABLE_END()
SXMTQL_TABLES_END()

static void fuel_check_tfile_internal(const char *in, const char *format,
                                      uint schema, const char *query,
                                      SXMMakePathCallback_t makePath,
                                      const char *spDebugTag)
{
    SXMTFile *dbfile = NULL;
    int rc = SXM_E_ERROR;
    const uint *dbr = NULL;
    SXMTFileStat st;
    SXMTqlStatement tql = NULL;
    UNUSED_VAR(spDebugTag);

    switch (0) { default: {
        const ushort *pRootBlock;
        FuelStation station;
        uint dbschema;
        if (query) {
            if (SXM_E_OK != sxm_tql_statement(&tql, SXMTQL_DEFAULT_INTERFACE,
                                              query, SXMTQL_SERVICE_TABLES)) {
                WARN_SDK("failed to create statement for TQL query %s", query);
                break;
            }
            else if (!tql) {
                break;
            }
        }

        dbfile = sxm_tfile_open_cust(FUEL_SERVICE_DB_FILE_TYPE, format, in, "rb",
                                     format, &dbschema, makePath, &rc);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to open file %s", in);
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
                  spDebugTag, st.dversion, SXM_GRID_EXTRACT_SERVICE_SCHEMA(st.dschema),
                  SXM_GRID_EXTRACT_OWN_SCHEMA(st.dschema), st.fsize, st.ubsize,
                  st.usize, (st.usize * 100) / st.fsize);

        if (dbschema != SXM_GRID_PACK_VERSION(schema)) {
            WARN_SDK("Unsupported schema version %u, Grid %u",
                SXM_GRID_EXTRACT_SERVICE_SCHEMA(dbschema),
                SXM_GRID_EXTRACT_OWN_SCHEMA(dbschema));
            break;
        }

        pRootBlock = (ushort *)sxm_tfile_root(dbfile);
        if (NULL == pRootBlock) {
            WARN_SDK("Failed to access memory for root!");
            break;
        }

        memset(&station, 0, sizeof(station));
        for (station.region = 0; station.region <= SXM_GRID_REGION_ID_MAX; station.region++, pRootBlock += 2) {
            if (pRootBlock[1] > 0) {
                if (!tql) {
                    DEBUG_SDK("      Region %6d:     Offset %6d     Count %6d",
                        station.region, pRootBlock[0], pRootBlock[1]);
                }
                // Load region's data
                dbr = (uint*)sxm_tfile_alloc_and_read(dbfile, pRootBlock[0], pRootBlock[1], NULL, &rc);
                if (!dbr) {
                    WARN_SDK("Failed to load %d block(s) from %d (%s)",
                        (int)pRootBlock[1], (int)pRootBlock[0], sxm_sdk_format_result(rc));
                    break;
                }

                for (station.id = FUEL_MIN_STATION_ID; station.id <= dbr[0]; ++station.id) {
                    if (dbr[station.id] != SXM_DB_INVALID_ENTRY) {
                        const char *rec;
                        char sphone[SXM_GRID_PHONE_LENGTH];
                        rec = (const char *)dbr + (dbr[0] + 1) * 2 * sizeof(ushort) + dbr[station.id];
                        if (!tql) {
                            DEBUG_SDK("   %4d: ", station.id);
                        }

                        station.lon = fix2float(*(int *)(void*)rec);
                        station.lat = fix2float(*(int *)(void*)(rec + 4));
                        station.ver = *(ushort *)(void*)(rec + 8);
                        station.amen1 = *(ushort *)(void*)(rec + 10);
                        station.amen2 = *(ushort *)(void*)(rec + 12);
                        rec += 14;
                        station.phone = grid_decode_phone(&sphone[0], sizeof(sphone), rec);
                        rec += SXM_GRID_PHONE_BYTELEN;
                        station.brand = (const char*)rec;
                        rec += strlen(rec) + 1;
                        station.name = (const char*)rec;
                        rec += strlen(rec) + 1;
                        station.address = (const char*)rec;
                        rec += strlen(rec) + 1;
                        station.city = (const char*)rec;
                        rec += strlen(rec) + 1;
                        station.state = (const char*)rec;
                        rec += strlen(rec) + 1;
                        station.zip = (const char*)rec;

                        if (tql) {
                            rc = sxm_tql_evaluate(tql, &station);
                            if ((rc != SXM_E_OK) && (rc != SXM_E_NOENT)) {
                                WARN_SDK("Failed to evaluate TQL statement (%d)", rc);
                                break;
                            }
                        }
                        else {
                            DEBUG_SDK("%f,%f ver %2d. amen1 %04x amen2 %04x %s\n"
                                "            '%s' '%s' '%s' '%s' '%s' '%s'\n",
                                station.lon, station.lat, station.ver, station.amen1, station.amen2,
                                station.brand, station.name, station.address, station.city,
                                station.state, station.zip, station.phone);
                        }
                    }
                }
                sxe_free((void*)dbr);
                dbr = NULL;
            }
        }
    }}

    if (dbr) {
        sxe_free((void*)dbr);
    }

    if (dbfile) {
        sxm_tfile_close(dbfile);
    }

    if (tql) {
        sxm_tql_statement_destroy(tql);
    }
}

static void fuel_check_cfile_internal(const char *in, const char *format, 
                                      uint schema, SXMMakePathCallback_t makePath,
                                      const char *spDebugTag)
{
    FuelSave *cfiledata = NULL;
    SXMCFile *cfile;
    UNUSED_VAR(spDebugTag);

    switch (0) { default: {
        int rc;
        uint fileschema;
        SXMCFileValidationResult val;
        uint idx, jdx;
        uint sec;
        // Try to load the file
        cfile = sxm_cfile_open_ro(format, in, makePath);
        if (!cfile) {
            WARN_SDK("Failed to open file %s", in);
            break;
        }
        // load the cycle file
        rc = sxm_cfile_alloc_and_load(cfile, sizeof(*cfiledata), (ptr*)&cfiledata);
        if (((size_t)rc * sizeof(SXMSector)) != sizeof(*cfiledata)) {
            WARN_SDK("Failed read %d bytes (rc=%d)", sizeof(*cfiledata), rc);
            break;
        }
        // Check version and format
        rc = sxm_cfile_check_format(&cfiledata->g, format, &fileschema);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to check format/schema (%s)", sxm_sdk_format_result(rc));
            break;
        }
        DEBUG_SDK("Schema version %u", fileschema);
        if (schema != fileschema) {
            WARN_SDK("Unsupported schema version %u", fileschema);
            break;
        }
        // Validate the file and print data for valid section(s) only
        val = sxm_cfile_validate(&cfiledata->g);
        DEBUG_SDK("Overall validation result is %d", val);
        // Do section by sections validation and output
        for (sec = FUEL_SECTION_FIRST; sec < FUEL_SECTIONS_COUNT; ++sec) {
            // Do section check
            if (!sxm_cfile_check(&cfiledata->g, sec, FALSE)) {
                DEBUG_SDK("sec #%u is corrupted via light check", sec);
            }
            else if (!sxm_cfile_check(&cfiledata->g, sec, TRUE)) {
                DEBUG_SDK("sec #%u is corrupted via deep check", sec);
            }
            else {
                const SXMCFileSection *psec = &cfiledata->g.sections[sec];
                grid_cfile_sec_stat(&cfiledata->g, (int)sec);
                switch (sec) {
                    case FUEL_BASE: {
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
                    case FUEL_TEXT: {
                        const FuelTexts *text = &cfiledata->texts.texts[0];
                        DEBUG_SDK("TEXTS\nVersion: %u", (uint)text->version);
                        for (idx = 0; idx < ARRAY_SIZE(text->ix); ++idx) {
                            for (jdx = 0; jdx < ARRAY_SIZE(text->ix[idx]); ++jdx) {
                                const ushort offset = text->ix[idx][jdx];
                                DEBUG_SDK(" [%2d|%3d] '%s'",
                                    idx, jdx, (((offset != FUEL_TYPE_INVAL_OFFSET) && (offset < sizeof(text->text)))?
                                              (&text->text[0] + offset) : "(nil)"));
                            }
                        }
                    }
                    break;
                    case FUEL_HEAP: {
                        DEBUG_SDK("HEAP");
                        for (idx = 0; idx < psec->count; ++idx) {
                            if (idx) {
                                if (!(idx % (sizeof(uint) * 8))) {
                                    DEBUG_SDK ("");
                                }
                                else if (!(idx % 4)) {
                                    DEBUG_SDK(" ");
                                }
                            }
                            // - means not used, * - used one
                            DEBUG_SDK("%c", BITP(cfiledata->g.map, idx + psec->heap_map_off) ? '-' : '*');
                        }
                        DEBUG_SDK("");
                    }
                    break;
                    case FUEL_PPOI: {
                        const FuelFavPersData *ppoi = &cfiledata->fav_loc.fav_loc[0];
                        const FuelFavLocation *ppoi_loc; 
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

    if (cfiledata) {
        sxe_free(cfiledata);
    }
    if (cfile) {
        sxm_cfile_close(cfile, NULL);
    }
}

#if SXM_USE_FUEL
void fuel_check_tfile(const char *query, SXMMakePathCallback_t makePath) {

    char dbname[SXM_TFILE_NAME_LENGTH_MAX];

    (void)sxm_tfile_make_name(FUEL_SERVICE_NAME, &dbname[0]);

    fuel_check_tfile_internal(&dbname[0],
                              FUEL_SERVICE_NAME,
                              FUEL_TFILE_SCHEMA_VERSION,
                              query,
                              makePath,
                              FUEL_SERVICE_NAME);
    return;
}

void fuel_check_cfile(SXMMakePathCallback_t makePath) {

    fuel_check_cfile_internal(FUEL_CFILE_NAME,
                              FUEL_SERVICE_NAME,
                              FUEL_CFILE_SCHEMA_VERSION,
                              makePath,
                              FUEL_SERVICE_NAME);
    return;
}
#endif /* SXM_USE_FUEL */

#if SXM_USE_CANFUEL
void canfuel_check_tfile(const char *query, SXMMakePathCallback_t makePath) {
    char dbname[SXM_TFILE_NAME_LENGTH_MAX];

    (void)sxm_tfile_make_name(CANFUEL_SERVICE_NAME, &dbname[0]);

    fuel_check_tfile_internal(&dbname[0],
                              CANFUEL_SERVICE_NAME,
                              FUEL_TFILE_SCHEMA_VERSION,
                              query,
                              makePath,
                              CANFUEL_SERVICE_NAME);
    return;
}

void canfuel_check_cfile(SXMMakePathCallback_t makePath) {

    fuel_check_cfile_internal(FUEL_CFILE_NAME,
                              CANFUEL_SERVICE_NAME,
                              FUEL_CFILE_SCHEMA_VERSION,
                              makePath,
                              CANFUEL_SERVICE_NAME);
    return;
}
#endif /* SXM_USE_CANFUEL */

#endif /* #ifdef SDKFILES_STANDALONE_BUILD */
