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

#define DEBUG_TAG "graphwx"

#include "sdkfiles.h"

#define SDKFILES_BUILDER
#include "graphwx/sxm_graphwx_internal.h"
#include "wxagw/sxm_wxagw_internal.h"
#include "wxma/sxm_wxma_internal.h"
#undef SDKFILES_BUILDER

#define GRAPHWX_BUFFER_SIZE (4000)

typedef enum {
    WxMa = 1,
    WxAgw = 2
} WxService;

#ifdef SDKFILES_STANDALONE_BUILD
/***************************************************************************//**
 * Function to parse graphwx cfile format and print its contents
 * 
 * \param[in] pServiceName a name of the service which file belongs to
 * \param[in] makePath function generating path to file
 *
 ******************************************************************************/
static void graphwx_check_cfile(const char *pServiceName, SXMMakePathCallback_t makePath, WxService service) {
    uint i, j;
    SXMFraggedBuffer *link_buf = NULL, *data_buf = NULL;
    GraphWXProductMapIndex *product_index = NULL;
    uint product_count, schema;
    int rc;
    SXMCFile *cfile;
    SXMCFileRootBlock root;
    SXMIGraphwxProduct links[256];
    char *buffer = NULL;

    switch (0) {
    default: {
        size_t sizep;
        uint scm = 0xFFFFFFFF;

        cfile = sxm_cfile_open_ro(pServiceName, GRAPHWX_CFILE_NAME,
            makePath);
        if (cfile == NULL) {
            PLOG_SDK("Cannot open grapwx CFile.");
            break;
        }

        rc = sxm_cfile_load_root(cfile, &root);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Cannot load root (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_cfile_check_format(&root, pServiceName, &schema);
        if (rc != SXM_E_OK) {
            PLOG_SDK("CFile format check failed (%s)", sxm_sdk_format_result(rc));
            break;
        }
        switch (service) {
        case WxMa:
            scm = WXMA_SCHEMA_VERSION;
            break;
        case WxAgw:
            scm = WXAGW_SCHEMA_VERSION;
            break;
        }
        if (schema != scm) {
            PLOG_SDK("Unsupported schema version (file schema is %u, expected %u)", schema,
                scm);
            break;
        }

        buffer = (char *)sxe_malloc(GRAPHWX_BUFFER_SIZE);
        if (buffer == NULL)
        {
            PLOG_SDK("Cannot allocate space for description buffer");
            break;
        }

        sizep = sxm_cfile_describe(&root, GRAPHWX_BUFFER_SIZE, buffer);
        if (sizep <= 0) {
            PLOG_SDK("Cannot get CFile description");
            break;
        }

        product_count = sxm_cfile_count(&root, SECTION_PRODUCT_MAP);
        if (product_count == 0) {
            PLOG_SDK("Cannot get smap section count");
            break;
        }

        DEBUG_SDK("%s", buffer);

        DEBUG_SDK("\nCatalog and Product Headers");
        DEBUG_SDK("===========================");
        rc = sxm_cfile_alloc_and_load_section(cfile, &root, SECTION_PRODUCT_MAP, (void**)&product_index);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to load SECTION_PRODUCT_MAP section (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_cfile_alloc_and_load_section(cfile, &root, SECTION_LINK, (void**)&link_buf);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to load SECTION_LINK section (%s)", sxm_sdk_format_result(rc));
            break;
        }
        if (sxm_fragged_buffer_load_in(link_buf)) {
            PLOG_SDK("Failed to initiate link FraggedBuffer");
            break;
        }
        rc = sxm_cfile_alloc_and_load_section(cfile, &root, SECTION_DATA, (void**)&data_buf);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to load SECTION_DATA section (%s)", sxm_sdk_format_result(rc));
            break;
        }
        if (sxm_fragged_buffer_load_in(data_buf)) {
            PLOG_SDK("Failed to initiate data FraggedBuffer");
            break;
        }

        for (i = 0; i < product_count; i++) {
            if (product_index[i].start != SXM_GRAPHWX_LINK_INVAL) {
                BOOL header = FALSE;
                DEBUG_SDK("%4d: %8d %4d\n", i, product_index[i].maxTile, product_index[i].start);
                sxm_fragged_buffer_read(link_buf, product_index[i].start, 
                    (UINT32)(sizeof(SXMIGraphwxProduct) * product_index[i].maxTile), (byte*)&links);
                for (j = 0; j < (uint)(product_index[i].maxTile); j++) {
                    SXMIGraphwxProduct *p = &links[j];

                    if (p->start != SXM_GRAPHWX_SHIFT_INVAL) {
                        SXMTime t1, t2;

                        if (!header) {
                            DEBUG_SDK("      Flag: Off    Len  Sig       Issue"
                                "            Valid      [             MBR           ]\n");
                            header = TRUE;
                        }

                        sxm_time_decode((SXMTime_t)p->issue, &t1);
                        sxm_time_decode((SXMTime_t)p->valid, &t2);
                        DEBUG_SDK("        %02x: %4d %6d %04x %04u-%02u-%02u"
                            " %02u:%02u %04u-%02u-%02u %02u:%02u [%6d %6d %6d %6d]",
                            p->type, p->start, p->length, p->sig,
                            t1.year, t1.mon, t1.day, t1.hour, t1.min,
                            t2.year, t2.mon, t2.day, t2.hour, t2.min,
                            p->mbr.ll_lon, p->mbr.ll_lat, p->mbr.ur_lon, p->mbr.ur_lat);
                    }
                }
                DEBUG_SDK("---------------------------");

                if (rc != SXM_E_OK) {
                    break;
                }
            }
        }

        if (rc != SXM_E_OK) {
            break;
        }
    }
    }

    if (cfile != NULL) {
        sxm_cfile_close(cfile, NULL);
    }

    if (product_index != NULL) {
        sxe_free(product_index);
    }

    if (data_buf != NULL) {
        sxe_free(data_buf);
    }

    if (link_buf != NULL) {
        sxe_free(link_buf);
    }

    if (buffer != NULL) {
        sxe_free(buffer);
    }

    return;
}


void wxagw_check_cfile(SXMMakePathCallback_t makePath) {
    graphwx_check_cfile(WXAGW_SERVICE_NAME, makePath, WxAgw);

    return;
}

void wxma_check_cfile(SXMMakePathCallback_t makePath) {
    graphwx_check_cfile(WXMA_SERVICE_NAME, makePath, WxMa);

    return;
}
#endif /* #ifdef SDKFILES_STANDALONE_BUILD */
