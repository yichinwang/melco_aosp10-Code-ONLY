/************************************************************************
 *                                                                      *
 *            Analyse the graphical weather file                        *
 *            ==================================                        *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Analyse an AGW or M-A cycle file                                  *
 *                                                                      *
 ************************************************************************/
#include <sxm_build.h>

#if SXM_USE_FISHMAP
#define DEBUG_TAG "pts"

#include "sdkfiles.h"

#define SDKFILES_BUILDER
#include "util/sxm_fragged_buffer.h"
#include "pts/sxm_pts_internal.h"
#include "fishmap/sxm_fishmap_internal.h"
#undef SDKFILES_BUILDER

#define PTS_BUFFER_SIZE (4000)

#ifdef SDKFILES_STANDALONE_BUILD

static void pts_check_pair_of_carousel(PTSDescription *desc,
                                       SXMCFile *cfile_pu,
                                       SXMCFile *cfile_pd,
                                       SXMCFile *cfile_base) {
    SXMCFileRootBlock *root_pu = NULL;
    SXMCFileRootBlock *root_pd = NULL;
    SXMCFileRootBlock *root_base = NULL;
    PTSProductUpdateReference *references_pu;
    PTSProductDescriptionReference *references_pd;
    PTSProductIndexStruct *product_index_map;
    byte* data_pu = NULL;
    byte* data_pd = NULL;
    byte* data_base = NULL;
    int rc;
    char *buffer = NULL;
    uint i;
    uint schema;

    switch (0) { default: {

        size_t sizep;
        SXMFraggedBuffer *buffer_pu, *buffer_pd;

        root_pu = (SXMCFileRootBlock*)sxe_malloc(sizeof(SXMCFileRootBlock));
        if (root_pu == NULL) {
            PLOG_SDK("Cannot allocate space for root_pu");
            break;
        }

        root_pd = (SXMCFileRootBlock*)sxe_malloc(sizeof(SXMCFileRootBlock));
        if (root_pd == NULL) {
            PLOG_SDK("Cannot allocate space for root_pd");
            break;
        }

        root_base = (SXMCFileRootBlock*)sxe_malloc(sizeof(SXMCFileRootBlock));
        if (root_base == NULL) {
            PLOG_SDK("Cannot allocate space for root_pd");
            break;
        }

        rc = sxm_cfile_load_root(cfile_base, root_base);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Cannot load base root (%s)",
                     sxm_sdk_format_result(rc));
            break;
        }
        rc = sxm_cfile_check_format(root_base, desc->pts_service_name, &schema);
        if (rc != SXM_E_OK) {
            PLOG_SDK("CFile base format check failed (%s)",
                     sxm_sdk_format_result(rc));
            break;
        }

        if (schema != desc->pts_cfile_schema_version) {
            PLOG_SDK("Unsupported schema version of base cfile"
                     " (file schema is %u, expected %u)",
                     schema, desc->pts_cfile_schema_version);
            break;
        }

        buffer = (char *)sxe_malloc(PTS_BUFFER_SIZE);
        if (buffer == NULL)
        {
            PLOG_SDK("Cannot allocate space for base buffer");
            break;
        }

        sizep = sxm_cfile_describe(root_base, PTS_BUFFER_SIZE, buffer);
        if (sizep <= 0) {
            PLOG_SDK("Cannot get CFile base description");
            break;
        }

        DEBUG_SDK("Base: %s", buffer);

        rc = sxm_cfile_load_root(cfile_pu, root_pu);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Cannot load update root (%s)",
                     sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_cfile_check_format(root_pu, desc->pts_service_name, &schema);
        if (rc != SXM_E_OK) {
            PLOG_SDK("CFile update format check failed (%s)",
                     sxm_sdk_format_result(rc));
            break;
        }

        if (schema != desc->pts_cfile_schema_version) {
            PLOG_SDK("Unsupported schema version of update cfile"
                     " (file schema is %u, expected %u)",
                     schema, desc->pts_cfile_schema_version);
            break;
        }

        sizep = sxm_cfile_describe(root_pu, PTS_BUFFER_SIZE, buffer);
        if (sizep <= 0) {
            PLOG_SDK("Cannot get CFile update description");
            break;
        }

        DEBUG_SDK("Update: %s", buffer);

        rc = sxm_cfile_load_root(cfile_pd, root_pd);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Cannot load description root (%s)",
                     sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_cfile_check_format(root_pd, desc->pts_service_name, &schema);
        if (rc != SXM_E_OK) {
            PLOG_SDK("CFile description format check failed (%s)",
                     sxm_sdk_format_result(rc));
            break;
        }

        if (schema != desc->pts_cfile_schema_version) {
            PLOG_SDK("Unsupported schema version of description cfile"
                     " (file schema is %u, expected %u)",
                     schema, desc->pts_cfile_schema_version);
            break;
        }

        sizep = sxm_cfile_describe(root_pd, PTS_BUFFER_SIZE, buffer);
        if (sizep <= 0) {
            PLOG_SDK("Cannot get CFile description description");
            break;
        }

        DEBUG_SDK("Description: %s", buffer);

        sxe_free(root_pd);
        sxe_free(root_pu);
        sxe_free(root_base);
        root_pd = NULL;
        root_pu = NULL;
        root_base = NULL;

        rc = sxm_cfile_alloc_and_load(cfile_pu, desc->pts_pu_carousel_size, (void**)&data_pu);
        if (data_pu == NULL) {
            PLOG_SDK("No memory for load update cfile");
            break;
        }

        rc = sxm_cfile_alloc_and_load(cfile_pd, desc->pts_pd_carousel_size, (void**)&data_pd);
        if (data_pd == NULL) {
            PLOG_SDK("No memory for load update cfile");
            break;
        }

        rc = sxm_cfile_alloc_and_load(cfile_base,
                                      (size_t)(sizeof(PTSProductIndexStruct) + sizeof(SXMCFileRootBlock)),
                                      (void**)&data_base);
        if (data_base == NULL) {
            PLOG_SDK("No memory for load base cfile");
            break;
        }

        root_pu = (SXMCFileRootBlock *)(void*)data_pu;
        root_pd = (SXMCFileRootBlock *)(void*)data_pd;
        root_base = (SXMCFileRootBlock *)(void*)data_base;

        references_pd = (PTSProductDescriptionReference *)
                        sxm_cfile_base_section(root_pd, PTS_PRODUCT_REFERENCE_SECTION);
        references_pu = (PTSProductUpdateReference *)
                        sxm_cfile_base_section(root_pu, PTS_PRODUCT_REFERENCE_SECTION);
        product_index_map = (PTSProductIndexStruct *)
                            sxm_cfile_base_section(root_base, PTS_PRODUCT_INDEX_SECTION);

        buffer_pu = (SXMFraggedBuffer*)sxm_cfile_base_section(root_pu, PTS_DATA_BUFFER_START_SECTION);
        if (sxm_fragged_buffer_load_in(buffer_pu)) {
            PLOG_SDK("Cannot load update FraggedBuffer");
            root_pu = NULL;
            root_pd = NULL;
            root_base = NULL;
            break;
        }

        buffer_pd = (SXMFraggedBuffer*)sxm_cfile_base_section(root_pd, PTS_DATA_BUFFER_START_SECTION);
        if (sxm_fragged_buffer_load_in(buffer_pd)) {
            root_pu = NULL;
            root_pd = NULL;
            root_base = NULL;
            PLOG_SDK("Cannot load description FraggedBuffer");
            break;
        }

        DEBUG_SDK("\nProducts:");
        for (i = 0; i < PTS_NUM_PRODUCT_IDS; i++) {
            uint q;
            BOOL fl = FALSE;
            UINT16 product_index;

            if (!BITP(product_index_map->productIdMap.pset, i)) {
                continue;
            }

            product_index = product_index_map->productIdIndexes[i];
            if (references_pd[product_index].link_to_description != SXM_PTS_LINK_INVAL) {
                DEBUG_SDK("Description of product %u:", i);
                DEBUG_SDK("\t Signature: \t %u", references_pd[product_index].description_signature);
                DEBUG_SDK("\t Link to data: \t %u", references_pd[product_index].link_to_description);
                DEBUG_SDK("\t Size: \t\t %u", references_pd[product_index].size);
                DEBUG_SDK("\t Type: \t\t %u", (UINT32)references_pd[product_index].type);
                fl = TRUE;
            }

            if (references_pu[product_index].link_to_update != SXM_PTS_LINK_INVAL) {
                DEBUG_SDK("\nUpdate of product %u:", i);
                DEBUG_SDK("\t Total count of AU: \t\t %u",
                          references_pu[product_index].autot);
                DEBUG_SDK("\t Discription signature: \t %u",
                          references_pu[product_index].description_signature);
                DEBUG_SDK("\t Update signature: \t\t %u",
                          references_pu[product_index].update_signature);
                DEBUG_SDK("\t Link to data: \t\t\t %u",
                          references_pu[product_index].link_to_update);
                DEBUG_SDK("\t Size: \t\t\t\t %u",
                          references_pu[product_index].length);
                DEBUG_SDK("\t Type: \t\t\t\t %u",
                          (UINT32)references_pd[product_index].type);
                DEBUG_SDK("\nAUs:");

                fl = TRUE;
                for (q = 0; q < references_pu[product_index].autot; q++) {
                    PTSPUPayloadLink link;
                    if (sxm_fragged_buffer_read_shift(buffer_pu,
                        references_pu[product_index].link_to_update,
                        (UINT32)sizeof(PTSPUPayloadLink) * q,
                        (UINT32)sizeof(PTSPUPayloadLink),
                        (byte *)&link) == sizeof(PTSPUPayloadLink)) {
                        if (link.payload_shift != -1) {
                            DEBUG_SDK("\nAU %u:", q);
                            DEBUG_SDK("\t Shift to data: \t\t %d",
                                      link.payload_shift);
                            DEBUG_SDK("\t Count of line/polygons: \t %u",
                                      link.contour_count);
                            DEBUG_SDK("\t Total count of points: \t %u",
                                      link.points_count);
                            DEBUG_SDK("\t MBR: \t\t\t\t [%f %f %f %f]",
                                      link.mbr.ll.lon, link.mbr.ll.lat,
                                      link.mbr.ur.lon, link.mbr.ur.lat);
                        }
                    }
                }
            }

            if (fl) {
                DEBUG_SDK("-----------------");
            }
        }
        root_pu = NULL;
        root_pd = NULL;
        root_base = NULL;
    }} /* switch (0) { default: { */

    if (buffer != NULL) {
        sxe_free(buffer);
    }

    if (data_pd != NULL) {
        sxe_free(data_pd);
    }

    if (data_pu != NULL) {
        sxe_free(data_pu);
    }

    if (data_base != NULL) {
        sxe_free(data_base);
    }

    if (root_pd != NULL) {
        sxe_free(root_pd);
    }

    if (root_pu != NULL) {
        sxe_free(root_pu);
    }

    if (root_base != NULL) {
        sxe_free(root_base);
    }

    return;
}

/***************************************************************************//**
 * Function to parse graphwx cfile format and print its contents
 * 
 * \param[in] pServiceName a name of the service which file belongs to
 * \param[in] makePath function generating path to file
 *
 ******************************************************************************/
static void pts_check_cfile(PTSDescription *desc, SXMMakePathCallback_t makePath)
{
    SXMCFile *cfile_pu, *cfile_pd, *cfile_base;
    char name[SXE_FILE_PATH_MAX_SIZE];
    DEBUG_SDK("---------Current carousel----------");
    sxm_sprintf(name, "%s_pu", desc->pts_cfile_name);
    cfile_pu = sxm_cfile_open_ro(desc->pts_service_name, name,
        makePath);
    if (cfile_pu == NULL) {
        PLOG_SDK("Cannot open pts CFile-update.");
    }

    sxm_sprintf(name, "%s_pd", desc->pts_cfile_name);
    cfile_pd = sxm_cfile_open_ro(desc->pts_service_name, name,
        makePath);
    if (cfile_pd == NULL) {
        PLOG_SDK("Cannot open pts CFile-description.");
    }

    sxm_sprintf(name, "%s_base", desc->pts_cfile_name);
    cfile_base = sxm_cfile_open_ro(desc->pts_service_name, name,
        makePath);
    if (cfile_pd == NULL) {
        PLOG_SDK("Cannot open pts CFile-base.");
    }

    if (cfile_pu != NULL && cfile_pd != NULL) {
        pts_check_pair_of_carousel(desc, cfile_pu, cfile_pd, cfile_base);
    }

    if (cfile_pu != NULL) {
        sxm_cfile_close(cfile_pu, NULL);
    }

    if (cfile_pd != NULL) {
        sxm_cfile_close(cfile_pd, NULL);
    }

    DEBUG_SDK("---------New carousel----------");
    sxm_sprintf(name, "%s_pu_n", desc->pts_cfile_name);
    cfile_pu = sxm_cfile_open_ro(desc->pts_service_name, name,
        makePath);
    if (cfile_pu == NULL) {
        PLOG_SDK("Cannot open pts CFile-update.");
    }

    sxm_sprintf(name, "%s_pd_n", desc->pts_cfile_name);
    cfile_pd = sxm_cfile_open_ro(desc->pts_service_name, name,
        makePath);
    if (cfile_pd == NULL) {
        PLOG_SDK("Cannot open pts CFile-description.");
    }

    if (cfile_pu != NULL && cfile_pd != NULL) {
        pts_check_pair_of_carousel(desc, cfile_pu, cfile_pd, cfile_base);
    }

    if (cfile_pu != NULL) {
        sxm_cfile_close(cfile_pu, NULL);
    }

    if (cfile_pd != NULL) {
        sxm_cfile_close(cfile_pd, NULL);
    }

    if (cfile_base != NULL) {
        sxm_cfile_close(cfile_base, NULL);
    }

    return;
}

void fishmap_check_cfile(SXMMakePathCallback_t makePath) {
    pts_check_cfile(sxm_fishmap_description(), makePath);

    return;
}
#endif /* #ifdef SDKFILES_STANDALONE_BUILD */
#endif /* #if SXM_USE_FISHMAP */
