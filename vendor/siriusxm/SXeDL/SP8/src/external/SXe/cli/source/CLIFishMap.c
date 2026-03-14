/************************************************************************
 *                                                                      *
 *            CLI_FISHMAP.C                                             *
 *            =============                                             *
 *                                                                      *
 *                                 Copyright 2018 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Test Program for the SXM FishMap SDK                              *
 *                                                                      *
 ************************************************************************/
#include <sxm_build.h>
#include <sxm_sdk_cli.h>
#include <sxm_pal.h>

#if SXM_USE_FISHMAP
#include <sxm_fishmap.h>

static Value *help_command(CliParserDesc, int);
static char *display_mode = "cli";
static char display_save[64];
static ptr request = NULL;

/*******************************************************************************
 *
 * Function    :  callback_fishmap
 *
 * Description :  Receive notifications of module-level event indications, such as 
 *                subscription status of weather service
 *
 * Parameters  :
 *          1  :  type = category of information
 *          2  :  param = detail
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/

static void retransmit_callback(int product_id, SXMTime time, void* data) {
    UNUSED_VAR(data);
    
    cli_printf("Product ID: %d Year: %d Month: %d Day: %d Hour: %d Minutes: %d Seconds: %d\n", product_id, time.year, time.mon, time.day, time.hour, time.min, time.sec);
}

static void callback_fishmap(int type, int param)
{
    cli_print_status("Fishmap", type, param);

    if (type == SXM_CALLBACK_PTS_PRODUCTS_UPDATE) {
        SXMPTSPset products;
        sxm_fishmap_get_products((SXMPTSProductType)param, &products);
        if (param == SXM_PTS_CONTOUR_LINE) {
            SXMPTSProductContourDescription *descs = sxe_calloc(50, sizeof(SXMPTSProductContourDescription));
            uint count;

            if (descs != NULL) {
                sxm_fishmap_get_contour_products_descriptions(&products, descs, &count);
                sxe_free(descs);
            }
        }
        else if (param == SXM_PTS_RECOMMENDATION_AREAS) {
            SXMPTSProductRecommendationDescription *descs = sxe_calloc(20, sizeof(SXMPTSProductRecommendationDescription));
            uint count;
            uint i = 0;
            BOOL fail = FALSE;

            if (descs != NULL) {
                sxm_fishmap_get_recommendation_products_descriptions(&products, descs, &count);
                for (i = 0; i < count; i++) {
                    descs[i].recommendations = sxe_calloc(descs[i].numRecommendations, sizeof(SXMPTSRecommendation));
                    if (descs[i].recommendations == NULL) {
                        fail = TRUE;
                        break;
                    }
                }
                if (!fail) {
                    sxm_fishmap_get_recommendation_products_descriptions_content(descs, count);
                }

                for (i = 0; i < count; i++) {
                    if (descs[i].recommendations) {
                        sxe_free(descs[i].recommendations);
                    }
                }
                sxe_free(descs);
            }
        }
    }
}

/*******************************************************************************
 *
 * Function    :  fishmap_debug_command
 *
 * Description :  Set the marine graphical weather module debug level.
 *                Called from CLI.
 *
 * Parameters  :
 *          1  :  si = index into parameter for "debug" command
 *
 * Returns     :  0 = success
 *
 * Note        :  
 *
 ********************************************************************************/

static Value *fishmap_debug_command(CliParserDesc parserDesc, int si)
{
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_fishmap_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_fishmap_set_debug", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
*
* Function    :  callback_product
*
* Description :  Receive fishmap product notifications for requested
*                fishmap products.
*
* Parameters  :
*          1  :  cx = user supplied context (supplied when request was made)
*          2  :  param = callback cookie
*
* Returns     :  Nothing
*
* Note        :
*
********************************************************************************/

static void callback_product(ptr req, UINT16 product_id, ptr cx)
{
    int i;
    SXMPTSInformationOfExtract info;
    SXMPTSExtractHeader *headers;
    UNUSED_VAR(cx);
    sxm_fishmap_extract_information(product_id, req, &info);
    headers = sxe_calloc(info.extractCount, sizeof(SXMPTSExtractHeader));
    sxm_fishmap_extract_header(product_id, req, headers, info.extractCount);
    if (headers != NULL) {
        for (i = 0; i < info.extractCount; i++) {
                headers[i].dBuf.dataB = sxe_calloc(headers[i].size, sizeof(byte));
            }
            sxm_fishmap_extract_data(headers, info.extractCount);
            for (i = 0; i < info.extractCount; i++) {
                sxe_free(headers[i].dBuf.dataB);
            }
            sxe_free(headers);
    }
}


/*******************************************************************************
*
* Function    :  fishmap_request_command
*
* Description :  Request a fishmap product.  Called from CLI.
*
* Parameters  :
*          1  :  si = index into parameters for "request" command
*
* Returns     :  a weather request object or
*                NULL = request failed
*
* Note        :
*
********************************************************************************/

static Value *fishmap_request_command(CliParserDesc parserDesc, int si)
{
    int rc;
    ptr res;
    SXMMBR ambr;
    SXMPTSPset bits;

    UNUSED_VAR(si);

    // default options

    memset(&bits, 0xff, sizeof(bits));
    ambr.ll.lon = -180.0;
    ambr.ll.lat = 0.0;
    ambr.ur.lon = 0.0;
    ambr.ur.lat = 90.0;
    if (request != NULL) {
        sxm_fishmap_remove(request);
        request = NULL;
    }
    rc = sxm_fishmap_request(&ambr, &bits, callback_product, NULL, &res);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_fishmap_request", rc);
        res = NULL;
    }
    request = res;
    sxm_fishmap_request_retransmission_time(&retransmit_callback, NULL);
    CLI_RET_HANDLE(VALUE_HANDLE_FISHMAP_REQ, res);
}

/*******************************************************************************
*
* Function    :  fishmap_display_command
*
* Description :  Set display mode.  Called from CLI.
*
* Parameters  :
*          1  :  si = index into parameter for "display" command
*
* Returns     :  0 = success
*
* Note        :
*
********************************************************************************/

static Value *fishmap_display_command(CliParserDesc parserDesc, int si)
{
    char *v;

    if ((v = cli_parser_get_qstring(parserDesc, si)) == NULL)
    {
        strcpy(display_save, "cli");
    }
    else
    {
        if (strlen(v) >= sizeof(display_save))
        {
            cli_parser_error("Invalid display mode.\n");
            CLI_RET_ERROR(PARSE_E_ARG);
        }
        strcpy(display_save, v);

    }
    display_mode = display_save;
    CLI_RET_INT(0);
}


/*******************************************************************************
*
* Function    :  fishmap_display_area_product
*
* Description :  Extract Recommendation Area product to cli or file.
*
* Parameters  :
*          1  :  desc       -   product description
*          2  :  headers    -   link to all AU
*          3  :  count      -   count of headers
*
* Returns     :  none
*
* Note        :
*
********************************************************************************/
static void fishmap_display_area_product(SXMPTSProductRecommendationDescription *desc, SXMPTSExtractHeader *headers, int count)
{
    int i, j;
    UINT32 k;
    if (cli_strstarts(display_mode, "cli")) {
        sxm_printf("Product %d:\n", desc->productId);
        sxm_printf("-------------------------------\n");
        sxm_printf("Description:\n");
        sxm_printf("\tName: \t%s\n", desc->productName);
        sxm_printf("\tText: \t%s\n", desc->productText);
        sxm_printf("\tType: \tRecommendation areas\n");
        sxm_printf("\tSignature: \t%u\n", desc->signature);
        sxm_printf("\tRecommendations:\n", desc->signature);
        for (i = 0; i < desc->numRecommendations; i++) {
            sxm_printf("\t\tRecommendation %d: \t%s - %s\n", i, desc->recommendations[i].recommendationName, desc->recommendations[i].recommendationText);
        }
        if (headers != NULL && count > 0) {
            sxm_printf("Data:\n");
            for (i = 0; i < count; i++) {
                if (headers[i].error == SXM_E_OK) {
                    SXMPTSRecommendationData *contoursData = headers[i].dBuf.dataR;
                    sxm_printf("+++++++++++++++++++++++++++++++++++++\n");
                    sxm_printf("\tAU Header:\n");
                    sxm_printf("\tSignature: \t%u\n", headers[i].signature);
                    if (headers[i].providerDates) {
                        sxm_printf("\tStart Time:\t %u-%u-%u %u:%u:%u\n",
                            headers[i].startTime.year,
                            headers[i].startTime.mon,
                            headers[i].startTime.day,
                            headers[i].startTime.hour,
                            headers[i].startTime.min,
                            headers[i].startTime.sec);
                        sxm_printf("\tIssue Time: \t %u-%u-%u %u:%u:%u\n",
                            headers[i].issueTime.year,
                            headers[i].issueTime.mon,
                            headers[i].issueTime.day,
                            headers[i].issueTime.hour,
                            headers[i].issueTime.min,
                            headers[i].issueTime.sec);
                        sxm_printf("\tEnd Time: \t %u-%u-%u %u:%u:%u\n",
                            headers[i].endTime.year,
                            headers[i].endTime.mon,
                            headers[i].endTime.day,
                            headers[i].endTime.hour,
                            headers[i].endTime.min,
                            headers[i].endTime.sec);
                    }
#if SXM_USE_FIX
                    sxm_printf("\tMBR: \t [%d, %d, %d, %d]\n", headers[i].mbr.ll.lat, headers[i].mbr.ll.lon, headers[i].mbr.ur.lat, headers[i].mbr.ur.lon);
#else
                    sxm_printf("\tMBR: \t [%f, %f, %f, %f]\n", headers[i].mbr.ll.lat, headers[i].mbr.ll.lon, headers[i].mbr.ur.lat, headers[i].mbr.ur.lon);
#endif
                    sxm_printf("\tAU Areas:\n");
                    for (j = 0; j < contoursData->recommendationsCount; j++) {
                        sxm_printf("\tArea %u:\n", j);
                        sxm_printf("\tRecommendation: \t %s\n", desc->recommendations[contoursData->recommendations[j].recommendation].recommendationName);
                        sxm_printf("\t\tPoints:\n");
                        for (k = 0; k < contoursData->recommendations[j].numPoints; k++) {
#if SXM_USE_FIX
                            sxm_printf("\t\tPoint(%u): \t [%d %d]\n", contoursData->recommendations[j].points[k].lat, contoursData->recommendations[j].points[k].lon);
#else
                            sxm_printf("\t\tPoint(%u): \t [%f %f]\n", k, contoursData->recommendations[j].points[k].lat, contoursData->recommendations[j].points[k].lon);
#endif
                        }
                        sxm_printf("\n");
                    }
                }
            }
        }
        sxm_printf("-------------------------------\n");
    }
    else if (cli_strstarts(display_mode, "file")) {
        char* file_path = display_mode + strlen("file ");
        char filename[256];
        SXM_FILE *fh;
        sxm_snprintf(filename, sizeof(filename) - 1, "%s/Product_%d", file_path, desc->productId);
        if ((fh = sxm_fopen(filename, "w")) == NULL)
        {
            cli_printf("***Error: unable to open %s.  Terminating", filename);
            return;
        }
        sxm_fprintf(fh, "Description:\n");
        sxm_fprintf(fh, "\tName: \t%s\n", desc->productName);
        sxm_fprintf(fh, "\tText: \t%s\n", desc->productText);
        sxm_fprintf(fh, "\tType: \tRecommendation areas\n");
        sxm_fprintf(fh, "\tSignature: \t%u\n", desc->signature);
        sxm_fprintf(fh, "\tRecommendations:\n", desc->signature);
        for (i = 0; i < desc->numRecommendations; i++) {
            sxm_fprintf(fh, "\t\tRecommendation %d: \t%s - %s\n", i, desc->recommendations[i].recommendationName, desc->recommendations[i].recommendationText);
        }
        if (headers != NULL && count > 0) {
            sxm_fprintf(fh, "Data:\n");
            for (i = 0; i < count; i++) {
                if (headers[i].error == SXM_E_OK) {
                    SXMPTSRecommendationData *contoursData = headers[i].dBuf.dataR;
                    sxm_fprintf(fh, "+++++++++++++++++++++++++++++++++++++\n");
                    sxm_fprintf(fh, "\tAU Header:\n");
                    sxm_fprintf(fh, "\tSignature: \t%u\n", headers[i].signature);
                    if (headers[i].providerDates) {
                        sxm_fprintf(fh, "\tStart Time:\t %u-%u-%u %u:%u:%u\n",
                            headers[i].startTime.year,
                            headers[i].startTime.mon,
                            headers[i].startTime.day,
                            headers[i].startTime.hour,
                            headers[i].startTime.min,
                            headers[i].startTime.sec);
                        sxm_fprintf(fh, "\tIssue Time: \t %u-%u-%u %u:%u:%u\n",
                            headers[i].issueTime.year,
                            headers[i].issueTime.mon,
                            headers[i].issueTime.day,
                            headers[i].issueTime.hour,
                            headers[i].issueTime.min,
                            headers[i].issueTime.sec);
                        sxm_fprintf(fh, "\tEnd Time: \t %u-%u-%u %u:%u:%u\n",
                            headers[i].endTime.year,
                            headers[i].endTime.mon,
                            headers[i].endTime.day,
                            headers[i].endTime.hour,
                            headers[i].endTime.min,
                            headers[i].endTime.sec);
                    }
#if SXM_USE_FIX
                    sxm_fprintf(fh, "\tMBR: \t [%d, %d, %d, %d]\n", headers[i].mbr.ll.lat, headers[i].mbr.ll.lon, headers[i].mbr.ur.lat, headers[i].mbr.ur.lon);
#else
                    sxm_fprintf(fh, "\tMBR: \t [%f, %f, %f, %f]\n", headers[i].mbr.ll.lat, headers[i].mbr.ll.lon, headers[i].mbr.ur.lat, headers[i].mbr.ur.lon);
#endif
                    sxm_fprintf(fh, "\tAU Areas:\n");
                    for (j = 0; j < contoursData->recommendationsCount; j++) {
                        sxm_fprintf(fh, "\t\tArea %u:\n", j);
                        sxm_fprintf(fh, "\t\tRecommendation: \t %s\n", desc->recommendations[contoursData->recommendations[j].recommendation].recommendationName);
                        sxm_fprintf(fh, "\t\tPoints:\n");
                        for (k = 0; k < contoursData->recommendations[j].numPoints; k++) {
#if SXM_USE_FIX
                            sxm_fprintf(fh, "\t\tPoint(%u): \t [%d %d]\n", contoursData->recommendations[j].points[k].lat, contoursData->recommendations[j].points[k].lon);
#else
                            sxm_fprintf(fh, "\t\tPoint(%u): \t [%f %f]\n", k, contoursData->recommendations[j].points[k].lat, contoursData->recommendations[j].points[k].lon);
#endif
                        }
                        sxm_fprintf(fh, "\n");
                    }
                }
            }
        }
        sxm_fflush(fh);
        sxm_fclose(fh);
    }

}

/*******************************************************************************
*
* Function    :  fishmap_display_contour_product
*
* Description :  Extract Contour product to cli or file.
*
* Parameters  :
*          1  :  desc       -   product description
*          2  :  headers    -   link to all AU
*          3  :  count      -   count of headers
*
* Returns     :  none
*
* Note        :
*
********************************************************************************/
static void fishmap_display_contour_product(SXMPTSProductContourDescription *desc, SXMPTSExtractHeader *headers, int count)
{
    int i, j;
    UINT32 k;
    if (cli_strstarts(display_mode, "cli")) {
        sxm_printf("Product %d:\n", desc->productId);
        sxm_printf("-------------------------------\n");
        sxm_printf("Description:\n");
        sxm_printf("\tName: \t%s\n", desc->productName);
        sxm_printf("\tText: \t%s\n", desc->productText);
        sxm_printf("\tType: \tContour\n");
        sxm_printf("\tSignature: \t%u\n", desc->signature);
        sxm_printf("\tValue Min: \t%d\n", desc->valueMin);
        sxm_printf("\tValue Max: \t%d\n", desc->valueMax);
        sxm_printf("\tValue Unit Name: \t%s\n", desc->valueUnitName);
        if (headers != NULL && count > 0) {
            sxm_printf("Data:\n");
            for (i = 0; i < count; i++) {
                if (headers[i].error == SXM_E_OK) {
                    SXMPTSContourData *contoursData = headers[i].dBuf.dataC;
                    sxm_printf("+++++++++++++++++++++++++++++++++++++\n");
                    sxm_printf("\tAU Header:\n");
                    sxm_printf("\tSignature: \t%u\n", headers[i].signature);
                    if (headers[i].providerDates) {
                        sxm_printf("\tStart Time:\t %u-%u-%u %u:%u:%u\n",
                            headers[i].startTime.year,
                            headers[i].startTime.mon,
                            headers[i].startTime.day,
                            headers[i].startTime.hour,
                            headers[i].startTime.min,
                            headers[i].startTime.sec);
                        sxm_printf("\tIssue Time: \t %u-%u-%u %u:%u:%u\n",
                            headers[i].issueTime.year,
                            headers[i].issueTime.mon,
                            headers[i].issueTime.day,
                            headers[i].issueTime.hour,
                            headers[i].issueTime.min,
                            headers[i].issueTime.sec);
                        sxm_printf("\tEnd Time: \t %u-%u-%u %u:%u:%u\n",
                            headers[i].endTime.year,
                            headers[i].endTime.mon,
                            headers[i].endTime.day,
                            headers[i].endTime.hour,
                            headers[i].endTime.min,
                            headers[i].endTime.sec);
                    }
#if SXM_USE_FIX
                    sxm_printf("\tMBR: \t [%d, %d, %d, %d]\n", headers[i].mbr.ll.lat, headers[i].mbr.ll.lon, headers[i].mbr.ur.lat, headers[i].mbr.ur.lon);
#else
                    sxm_printf("\tMBR: \t [%f, %f, %f, %f]\n", headers[i].mbr.ll.lat, headers[i].mbr.ll.lon, headers[i].mbr.ur.lat, headers[i].mbr.ur.lon);
#endif
                    sxm_printf("\tAU Contours:\n");
                    for (j = 0; j < contoursData->contoursCount; j++) {
                        sxm_printf("\t\tContour %u:\n", j);
#if SXM_USE_FIX
                        sxm_printf("\t\tValue: \t %d\n", contoursData->contours[j].value);
#else
                        sxm_printf("\t\tValue: \t %f\n", contoursData->contours[j].value);
#endif
                        sxm_printf("\t\tPoints:\n");
                        for (k = 0; k < contoursData->contours[j].numPoints; k++) {
#if SXM_USE_FIX
                            sxm_printf("\t\tPoint(%u): \t [%d %d]\n", contoursData->contours[j].points[k].lat, contoursData->contours[j].points[k].lon);
#else
                            sxm_printf("\t\tPoint(%u): \t [%f %f]\n", k, contoursData->contours[j].points[k].lat, contoursData->contours[j].points[k].lon);
#endif
                        }
                        sxm_printf("\n");
                    }
                }
            }
        }
        sxm_printf("-------------------------------\n");
    }
    else if (cli_strstarts(display_mode, "file")) {
        char* file_path = display_mode + strlen("file ");
        char filename[256];
        SXM_FILE *fh;
        sxm_snprintf(filename, sizeof(filename) - 1, "%s/Product_%d", file_path, desc->productId);
        if ((fh = sxm_fopen(filename, "w")) == NULL)
        {
            cli_printf("***Error: unable to open %s.  Terminating", filename);
            return;
        }
        sxm_fprintf(fh, "Description:\n");
        sxm_fprintf(fh, "\tName: \t%s\n", desc->productName);
        sxm_fprintf(fh, "\tText: \t%s\n", desc->productText);
        sxm_fprintf(fh, "\tType: \tContour\n");
        sxm_fprintf(fh, "\tSignature: \t%u\n", desc->signature);
        sxm_fprintf(fh, "\tValue Min: \t%d\n", desc->valueMin);
        sxm_fprintf(fh, "\tValue Max: \t%d\n", desc->valueMax);
        sxm_fprintf(fh, "\tValue Unit Name: \t%s\n", desc->valueUnitName);
        if (headers != NULL && count > 0) {
            sxm_fprintf(fh, "Data:\n");
            for (i = 0; i < count; i++) {
                if (headers[i].error == SXM_E_OK) {
                    SXMPTSContourData *contoursData = headers[i].dBuf.dataC;
                    sxm_fprintf(fh, "+++++++++++++++++++++++++++++++++++++\n");
                    sxm_fprintf(fh, "\tAU Header:\n");
                    sxm_fprintf(fh, "\tSignature: \t%u\n", headers[i].signature);
                    if (headers[i].providerDates) {
                        sxm_fprintf(fh, "\tStart Time:\t %u-%u-%u %u:%u:%u\n",
                            headers[i].startTime.year,
                            headers[i].startTime.mon,
                            headers[i].startTime.day,
                            headers[i].startTime.hour,
                            headers[i].startTime.min,
                            headers[i].startTime.sec);
                        sxm_fprintf(fh, "\tIssue Time: \t %u-%u-%u %u:%u:%u\n",
                            headers[i].issueTime.year,
                            headers[i].issueTime.mon,
                            headers[i].issueTime.day,
                            headers[i].issueTime.hour,
                            headers[i].issueTime.min,
                            headers[i].issueTime.sec);
                        sxm_fprintf(fh, "\tEnd Time: \t %u-%u-%u %u:%u:%u\n",
                            headers[i].endTime.year,
                            headers[i].endTime.mon,
                            headers[i].endTime.day,
                            headers[i].endTime.hour,
                            headers[i].endTime.min,
                            headers[i].endTime.sec);
                    }
#if SXM_USE_FIX
                    sxm_fprintf(fh, "\tMBR: \t [%d, %d, %d, %d]\n", headers[i].mbr.ll.lat, headers[i].mbr.ll.lon, headers[i].mbr.ur.lat, headers[i].mbr.ur.lon);
#else
                    sxm_fprintf(fh, "\tMBR: \t [%f, %f, %f, %f]\n", headers[i].mbr.ll.lat, headers[i].mbr.ll.lon, headers[i].mbr.ur.lat, headers[i].mbr.ur.lon);
#endif
                    sxm_fprintf(fh, "\tAU Contours:\n");
                    for (j = 0; j < contoursData->contoursCount; j++) {
                        sxm_fprintf(fh, "\t\tContour %u:\n", j);
#if SXM_USE_FIX
                        sxm_fprintf(fh, "\t\tValue: \t %d\n", contoursData->contours[j].value);
#else
                        sxm_fprintf(fh, "\t\tValue: \t %f\n", contoursData->contours[j].value);
#endif
                        sxm_fprintf(fh, "\t\tPoints:\n");
                        for (k = 0; k < contoursData->contours[j].numPoints; k++) {
#if SXM_USE_FIX
                            sxm_fprintf(fh, "\t\tPoint(%u): \t [%d %d]\n", contoursData->contours[j].points[k].lat, contoursData->contours[j].points[k].lon);
#else
                            sxm_fprintf(fh, "\t\tPoint(%u): \t [%f %f]\n", k, contoursData->contours[j].points[k].lat, contoursData->contours[j].points[k].lon);
#endif
                        }
                        sxm_fprintf(fh, "\n");
                    }
                }
            }
        }
        sxm_fflush(fh);
        sxm_fclose(fh);
    }

}

/*******************************************************************************
*
* Function    :  fishmap_extract_command
*
* Description :  Start the graphical marine weather module.  Called from CLI.
*
* Parameters  :
*          1  :  si = index into parameters for "start" command
*
* Returns     :  SXM_E_OK = service started
*
* Note        :
*
********************************************************************************/

static Value *fishmap_extract_command(CliParserDesc parserDesc, int si)
{
    int product_id = -1;
    int i;
    UINT32 q;
    if (request != NULL) {
        ptr req = request;
        cli_parser_get_int(parserDesc, si, &product_id);
        if (product_id != -1) {
            SXMPTSInformationOfExtract info;
            sxm_fishmap_extract_information((UINT16)product_id, req, &info);
            switch (info.productType) {
                case SXM_PTS_CONTOUR_LINE: {
                    SXMPTSProductContourDescription desc;
                    SXMPTSExtractHeader *headers;
                    SXMPTSPset ext_product;
                    uint count;
                    memset(&ext_product.pset, 0, sizeof(ext_product.pset));
                    CLI_BITS(ext_product.pset, product_id);
                    sxm_fishmap_get_contour_products_descriptions(&ext_product, &desc, &count);
                    if (count == 1) {
                        if (info.extractCount > 0) {
                            headers = sxe_calloc(info.extractCount, sizeof(SXMPTSExtractHeader));
                            if (headers != NULL) {
                                sxm_fishmap_extract_header((UINT16)product_id, req, headers, info.extractCount);
                                for (i = 0; i < info.extractCount; i++) {
                                    headers[i].dBuf.dataB = sxe_calloc(headers[i].size, sizeof(byte));
                                }
                                sxm_fishmap_extract_data(headers, info.extractCount);
                                fishmap_display_contour_product(&desc, headers, info.extractCount);
                                for (i = 0; i < info.extractCount; i++) {
                                    sxe_free(headers[i].dBuf.dataB);
                                }
                                sxe_free(headers);
                            }
                        }
                        else {
                            fishmap_display_contour_product(&desc, NULL, 0);
                        }
                    }
                    break;
                }
                case SXM_PTS_RECOMMENDATION_AREAS: {
                    SXMPTSProductRecommendationDescription desc;
                    SXMPTSExtractHeader *headers;
                    SXMPTSPset ext_product;
                    uint count;
                    memset(&ext_product.pset, 0, sizeof(ext_product.pset));
                    CLI_BITS(ext_product.pset, product_id);
                    sxm_fishmap_extract_information((UINT16)product_id, req, &info);
                    sxm_fishmap_get_recommendation_products_descriptions(&ext_product, &desc, &count);
                    desc.recommendations = sxe_calloc(desc.numRecommendations, sizeof(SXMPTSRecommendation));
                    if (desc.recommendations != NULL) {
                        sxm_fishmap_get_recommendation_products_descriptions_content(&desc, 1);
                        if (count == 1) {
                            if (info.extractCount > 0) {
                                headers = sxe_calloc(info.extractCount, sizeof(SXMPTSExtractHeader));
                                if (headers != NULL) {
                                    sxm_fishmap_extract_header((UINT16)product_id, req, headers, info.extractCount);
                                    for (i = 0; i < info.extractCount; i++) {
                                        headers[i].dBuf.dataB = sxe_calloc(headers[i].size, sizeof(byte));
                                    }
                                    sxm_fishmap_extract_data(headers, info.extractCount);
                                    fishmap_display_area_product(&desc, headers, info.extractCount);
                                    for (i = 0; i < info.extractCount; i++) {
                                        sxe_free(headers[i].dBuf.dataB);
                                    }
                                    sxe_free(headers);
                                }
                            }
                            else {
                                fishmap_display_area_product(&desc, NULL, 0);
                            }
                        }
                        sxe_free(desc.recommendations);
                    }
                    break;
                }
                default: {
                    break;
                }
            }

        }
        else {
            SXMPTSInformationOfExtract info;
            SXMPTSPset products;
            memset(&products.pset, 0, sizeof(products.pset));
            sxm_fishmap_get_products(SXM_PTS_CONTOUR_LINE, &products);
            for (q = 0; q < 65536; q++) {
                if (CLI_BITP(products.pset, q)) {
                    SXMPTSProductContourDescription desc;
                    SXMPTSExtractHeader *headers;
                    SXMPTSPset ext_product;
                    uint count;
                    memset(&ext_product.pset, 0, sizeof(ext_product.pset));
                    CLI_BITS(ext_product.pset, q);
                    sxm_fishmap_extract_information((UINT16)q, req, &info);
                    sxm_fishmap_get_contour_products_descriptions(&ext_product, &desc, &count);
                    if (count == 1) {
                        if (info.extractCount > 0) {
                            headers = sxe_calloc(info.extractCount, sizeof(SXMPTSExtractHeader));
                            if (headers != NULL) {
                                sxm_fishmap_extract_header((UINT16)q, req, headers, info.extractCount);
                                for (i = 0; i < info.extractCount; i++) {
                                    headers[i].dBuf.dataB = sxe_calloc(headers[i].size, sizeof(byte));
                                }
                                sxm_fishmap_extract_data(headers, info.extractCount);
                                fishmap_display_contour_product(&desc, headers, info.extractCount);
                                for (i = 0; i < info.extractCount; i++) {
                                    sxe_free(headers[i].dBuf.dataB);
                                }
                                sxe_free(headers);
                            }
                        }
                        else {
                            fishmap_display_contour_product(&desc, NULL, 0);
                        }
                    }
                }
            }
            memset(&products.pset, 0, sizeof(products.pset));
            sxm_fishmap_get_products(SXM_PTS_RECOMMENDATION_AREAS, &products);
            for (q = 0; q < SXM_FISHMAP_MAX_PRODUCT_COUNT; q++) {
                if (CLI_BITP(products.pset, q)) {
                    SXMPTSProductRecommendationDescription desc;
                    SXMPTSExtractHeader *headers;
                    SXMPTSPset ext_product;
                    uint count;
                    BOOL fail = FALSE;
                    memset(&ext_product.pset, 0, sizeof(ext_product.pset));
                    CLI_BITS(ext_product.pset, q);
                    sxm_fishmap_extract_information((UINT16)q, req, &info);
                    sxm_fishmap_get_recommendation_products_descriptions(&ext_product, &desc, &count);
                    desc.recommendations = sxe_calloc(desc.numRecommendations, sizeof(SXMPTSRecommendation));
                    if (desc.recommendations == NULL) {
                        fail = TRUE;
                        break;
                    }
                    if (!fail) {
                        sxm_fishmap_get_recommendation_products_descriptions_content(&desc, 1);


                        if (count == 1) {
                            if (info.extractCount > 0) {
                                headers = sxe_calloc(info.extractCount, sizeof(SXMPTSExtractHeader));
                                if (headers != NULL) {
                                    sxm_fishmap_extract_header((UINT16)q, req, headers, info.extractCount);
                                    for (i = 0; i < info.extractCount; i++) {
                                        headers[i].dBuf.dataB = sxe_calloc(headers[i].size, sizeof(byte));
                                    }
                                    sxm_fishmap_extract_data(headers, info.extractCount);
                                    fishmap_display_area_product(&desc, headers, info.extractCount);
                                    for (i = 0; i < info.extractCount; i++) {
                                        sxe_free(headers[i].dBuf.dataB);
                                    }
                                    sxe_free(headers);
                                }
                            }
                            else {
                                fishmap_display_area_product(&desc, NULL, 0);
                            }
                        }
                    }
                    if (desc.recommendations) {
                        sxe_free(desc.recommendations);
                    }
                }
            }
        }
    }
    CLI_RET_INT(0);
}

/*******************************************************************************
 *
 * Function    :  fishmap_start_command
 *
 * Description :  Start the graphical marine weather module.  Called from CLI.
 *
 * Parameters  :
 *          1  :  si = index into parameters for "start" command
 *
 * Returns     :  SXM_E_STATE = service already started
 *             :  SXM_E_FAULT = invalid callback
 *             :  SXM_E_NOMEM = memory allocation for service, or file system failed
 *             :  SXM_E_PIPE = file system or radio access error
 *             :  SXM_E_THREAD = os thread creation failure
 *             :  SXM_E_OK = service started
 *
 * Note        :  
 *
 ********************************************************************************/

static Value *fishmap_start_command(CliParserDesc parserDesc, int si)
{
    int rc;
    int level = 0;
    cli_parser_get_debug_level(parserDesc, si, &level);
    if ((rc = sxm_fishmap_start(TRUE, callback_fishmap, level)) != 0)
    {
        cli_sdk_error("sxm_fishmap_start", rc);
    }
    else
    {
        cli_stoplist_push(sxm_fishmap_stop);
    }
    CLI_RET_INT(rc);
}

/*******************************************************************************
*
* Function    :  fishmap_retransmit_command
*
* Description :  Print retransmit time for product
*
* Parameters  :
*          1  :  si = index into parameters for "retransmit" command
*
* Returns     :  SXM_E_OK = service started
*
********************************************************************************/

static Value *fishmap_retransmit_command(CliParserDesc parserDesc, int si)
{
    int rc = SXM_E_OK;
    int productId = -1;
    if (!cli_parser_get_int(parserDesc, si, &productId)) {
        cli_printf("Please specify the product Id\n");
    }
    else if ((productId < 0) || (productId > 65535)){
        cli_printf("Product id may be from 0 to 65535\n");
    }
    else {
        SXMTime time;
        sxm_fishmap_extract_retransmission_time((UINT16)productId, &time);
        cli_printf("Product ID: %d Year: %d Month: %d Day: %d Hour: %d Minutes: %d Seconds: %d\n", productId, time.year, time.mon, time.day, time.hour, time.min, time.sec);
    }
    CLI_RET_INT(rc);
}


/*******************************************************************************
 *
 * Function    :  fishmap_status_command
 *
 * Description :  Retrieves the status of the marine graphical weather module.  
 *                Called from CLI.
 *
 * Parameters  :
 *          1  :  si = not used
 *
 * Returns     :  The service and subscription level status.
 *
 * Note        :  
 *
 ********************************************************************************/

static Value *fishmap_status_command(CliParserDesc parserDesc, int si)
{
    SXMStatus status;
    int rc = sxm_fishmap_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_fishmap_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  fishmap_stop_command
 *
 * Description :  Stop the graphical marine weather module.  Called from CLI.
 *
 * Parameters  :
 *          1  :  si = not used
 *
 * Returns     :  SXM_E_OK = service stopped
 *             :  SXM_E_FAULT = invalid internal handle 
 *             :  SXM_E_BUSY = valid, but incorrect internal handle
 *             :  SXM_E_NOENT = handle not found
 *
 * Note        :  
 *
 ********************************************************************************/

static Value *fishmap_stop_command(CliParserDesc parserDesc, int si)
{
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_fishmap_stop()) != SXM_E_OK)
    {
        cli_sdk_error("sxm_fishmap_stop", rc);
    }
    else
    {
        cli_stoplist_remove(sxm_fishmap_stop);
    }

    CLI_RET_INT(rc);
}

static Prefix commands[] =
{
    {"debug", fishmap_debug_command, "[debug].  change the debug level on the fishmap module"},
    {"help", help_command, "print this text"},
    {"request", fishmap_request_command, "request the fishmap product" },
    {"start", fishmap_start_command, "[debug].  start the fishmap service"},
    {"status", fishmap_status_command, "show the status of the fishmap module"},
    {"stop", fishmap_stop_command, "stop the fishmap service"},
    { "display", fishmap_display_command, "set extract output mode. Could be \"cli\" for on-screen printout or \"file <filepath>\" for file output" },
    { "extract", fishmap_extract_command, "extract" },
    {"retransmit", fishmap_retransmit_command, "Print retransmit time for product"},
    {NULL, NULL, NULL}
};

#else

static Value *help_command(CliParserDesc, int);

/*******************************************************************************
 *
 * Function    :  fishmap_unavailable_command
 *
 * Description :  Alert the user that this Service is not available.
 *
 * Parameters  :
 *          1  :  si = not used
 *
 * Returns     :  SXM_E_ERROR = service cannot be run
 *
 * Note        :  A setting in sxm_build.h (SXM_USE_FISHMAO) is set 
 *             :  such that the Graphical Weather example code cannot run.
 *
 ********************************************************************************/
static Value *fishmap_unavailable_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_ERROR;

    cli_sdk_error("fishmap not available in this build configuration", rc);
    CLI_RET_INT(rc);
}

static Prefix commands[] =
{
    {"debug", fishmap_unavailable_command, "[debug].  change the debug level on the fishmap module"},
    {"help", help_command, "print this text"},
    {"start", fishmap_unavailable_command, "[debug].  start the fishmap service"},
    {"status", fishmap_unavailable_command, "show the status of the fishmap module"},
    {"stop", fishmap_unavailable_command, "stop the fishmap service"},
    { "display", fishmap_unavailable_command, "set extract output mode" },
    { "extract", fishmap_unavailable_command, "extract" },
    { "retransmit", fishmap_unavailable_command, "Print retransmit time for product" },
    {NULL, NULL, NULL}
};
#endif

/*******************************************************************************
 *
 * Function    :  help_command
 *
 * Description :  Displays available cli commands that pertain to the
 *                marine graphical weather service.  Called from CLI.
 *
 * Parameters  :
 *          1  :  i = not used
 *
 * Returns     :  NULL
 *
 * Note        :  
 *
 ********************************************************************************/

static Value *help_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

/*******************************************************************************
 *
 * Function    :  cli_fishmap_command
 *
 * Description :  Routes a CLI command to the appropriate function.  
 *                Called from CLI.
 *
 * Parameters  :
 *          1  :  index into parameters for the selected command
 *
 * Returns     :  NULL
 *
 * Note        :  
 *
 ********************************************************************************/

Value *cli_fishmap_command(CliParserDesc parserDesc, int si)
{
    return cli_parser_dispatch(parserDesc, "fishmap", si, commands);
}
