/************************************************************************
 *
 *            CLI APOGEE.C
 *            ============
 *
 *                                 Copyright 2013 Sirius XM Radio, Inc. 
 *                                                 All Rights Reserved. 
 *               Licensed Materials - Property of Sirius XM Radio, Inc. 
 *
 *    Test Program for the SXM Apogee SDK
 *
 ************************************************************************/

#include "sxm_build.h"

#if SXM_USE_APOGEE
#include "CLIApogeeInternal.h"
#include "sxm_sdk_cli.h"

extern void show_apogee_ci_message(SXMApogeeCIMessage*);

typedef struct {
    int lane[8];
}LaneTypes;

typedef struct {
    int offset[4];
}PredTypes;

/*******************************************************************************
 *
 * Function    :  callback_apogee
 *
 * Description :  This function demonstrates how the status callback function works.
 *             :  This function is written by the developer. It is called when the
 *             :  Apogee status changes (i.e. when the service starts/stops).
 *
 * Parameters  :
 *          1  :  type - This indicates the nature of the callback (error, status, etc).
 *          2  :  param - This provides additional detail about the nature of the callback.
 *
 * Returns     :  Nothing.

 *
 * Note        :  In this case, the function prints a message to the screen so 
 *             :  execution may be noted.
 *
 ********************************************************************************/
static void callback_apogee(int type, int param) {
    cli_print_status("Apogee", type, param);
}

static Value *help_command(CliParserDesc, int);

/*******************************************************************************
 *
 * Function    :  apogee_debug_command
 *
 * Description :  This function sets the debug level.
 *
 * Parameters  :
 *          1  :  si - Debug level to set.
 *
 * Returns     :  SXe error code
 *
 * Note        :  Changing the debug level will cause different level error and 
 *             :  informational messages to be displayed/hidden. 
 *
 ********************************************************************************/
static Value *apogee_debug_command(CliParserDesc parserDesc, int si) {
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_apogee_set_debug(rc);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_apogee_set_debug", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  apogee_start_command
 *
 * Description :  This function starts the Apogee service.
 *
 * Parameters  :
 *          1  :  si - If present, indicates debug level.
 *
 * Returns     :  SXe error code
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *apogee_start_command(CliParserDesc parserDesc, int si) {
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    if ((rc = sxm_apogee_start(callback_apogee, rc)) != SXM_E_OK)
        cli_sdk_error("sxm_apogee_start", rc);
    else
        cli_stoplist_push(sxm_apogee_stop);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  apogee_status_command
 *
 * Description :  This function calls the Apogee status function and displays
 *             :  the result.
 *
 * Parameters  :
 *          1  :  i - Not used.
 *
 * Returns     :  SXe error code
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *apogee_status_command(CliParserDesc parserDesc, int si) {

    SXMStatus status;
    int rc = sxm_apogee_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_apogee_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  apogee_stop_command
 *
 * Description :  This function stops the Apogee service.
 *
 * Parameters  :
 *          1  :  i - Not used.
 *
 * Returns     :  SXe error code
 *
 * Note        :  After stopping the service the status is displayed to show if
 *             :  the command succeeded.
 *
 ********************************************************************************/
static Value *apogee_stop_command(CliParserDesc parserDesc, int si) {
    int rc = sxm_apogee_stop();

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_apogee_stop", rc);
    }
    else
    {
        cli_stoplist_remove(sxm_apogee_stop);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  apogee_filter_command
 *
 * Description :  This function enables/disables DSI/DMI's for the service.
 *
 * Parameters  :
 *          1  :  ci - Input data to parse, indicates whether to enable/disable a DSI/DMI.
 *
 * Returns     :  SXe error code
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *apogee_filter_command(CliParserDesc parserDesc, int ci) {
    int rc;
    int in[3];
    ushort i;

    for (i=0; i < (sizeof(in)/sizeof(in[0])); i++)
        if (!cli_parser_get_int(parserDesc, ci+(int)i, &in[i])) {
            cli_parser_error("failed to parse input param:  ci=%d", ci+(int)i);
            CLI_RET_ERROR(PARSE_E_ARG);
        }

    cli_printf("filter: dsi=%d dmi=%d enable=%d", in[0], in[1], in[2]);

    rc = sxm_apogee_set_filter_debug(in[0], in[1], in[2]);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_apogee_set_filter_debug", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  callback_request
 *
 * Description :  This function is a sample callback request. This is a user-defined function.
 *
 * Parameters  :
 *          1  :  handle - Identifies the internal request (the same handle returned by the request).
 *          2  :  types - One or more of the SXM_APOGEE_REQ types.
 *          3  :  bsaref - The BSA references of the changed item.
 *          4  :  changed - 0 if the data are the same as last time, 1 if the data have changed.
 *          5  :  userData - The user context value supplied in the original request.
 *
 * Returns     :  Nothing
 *
 * Note        :  This is a very simple demonstration that just prints information as
 *             :  a visual cue of when this function is called.
 *
 ********************************************************************************/
static void callback_request(ptr handle, int types, int bsaref, int changed, ptr userData) {
    cli_printf("Request Callback: handle=%p types=%08x "
               "bsaref=%d(%d,%d), changed=%d, userData=%p",
               handle, types, bsaref, BSAREF_TABLE(bsaref),
               BSAREF_INDEX(bsaref), changed, userData);
}

/*******************************************************************************
 *
 * Function    :  apogee_show_variable_command
 *
 * Description :  This function displays the value of the selected item.
 *
 * Parameters  :
 *          1  :  ci - Indicates the item to display.
 *
 * Returns     :  NULL
 *
 * Note        :  
 *
 ********************************************************************************/
static Value* apogee_show_variable_command(CliParserDesc parserDesc, int ci) {
    Value *v = cli_parser_get(parserDesc, ci);

    if (!v)
    {
        cli_parser_error("Failed to get object");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if (v->type == VALUE_OBJECT)
    {
        switch (v->subtype)
        {
        case VALUE_OBJECT_APOGEE_REQ_AREA:
            show_apogee_request((SXMApogeeRequest *)v->v.p);
            break;

        case VALUE_OBJECT_APOGEE_BSAFILTER:
            show_apogee_bsa_filter((SXMApogeeBSAFilter *)v->v.p);
            break;

        case VALUE_OBJECT_APOGEE_FILTER:
            show_apogee_filter((SXMApogeeFilter *)v->v.p);
            break;

        case VALUE_OBJECT_APOGEE_LANETYPE:
        {
            LaneTypes* lanes = (LaneTypes *)v->v.p;
            int *l = lanes->lane;

            cli_printf("Apogee LaneType {%d %d %d %d %d %d %d %d}",
                       l[0], l[1], l[2], l[3], l[4], l[5], l[6], l[7]);
            break;
        }

        case VALUE_OBJECT_APOGEE_PREDTYPE:
        {
            PredTypes* pred = (PredTypes *)v->v.p;
            int *off = pred->offset;

            cli_printf("Apogee PredType {%d %d %d %d}",
                       off[0], off[1], off[2], off[3]);
            break;
        }

        case VALUE_OBJECT_APOGEE_FLOW_VECTOR: 
            show_apogee_flow_vector((SXMApogeeFlowVector *)v->v.p);
            break;

        case VALUE_OBJECT_APOGEE_RAMP_VECTOR:
            show_apogee_ramp_vector((SXMApogeeRampVector *)v->v.p);
            break;

        case VALUE_OBJECT_APOGEE_CI_MESSAGE:
            show_apogee_ci_message((SXMApogeeCIMessage *)v->v.p);
            break;

        default:
            cli_show_command(parserDesc, ci);
            break;
        }
    }
    else
    {
        cli_show_command(parserDesc, ci);
    }

    return NULL;
}

/*******************************************************************************
 *
 * Function    :  apogee_add_bsas_command
 *
 * Description :  This function adds a BSA to the collection table.
 *
 * Parameters  :
 *          1  :  ci - Contains BSA objects.
 *
 * Returns     :  SXe error code
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *apogee_add_bsas_command(CliParserDesc parserDesc, int si) {
    SXMMBR *mbr = NULL;
    SXMApogeeRequest *req = NULL;
    int rc;

    req = (SXMApogeeRequest *)cli_parser_get_object_subtype(parserDesc, si,
                                                            VALUE_OBJECT_APOGEE_REQ_AREA);

    mbr = (SXMMBR *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                  VALUE_OBJECT_MBR);

    if ((rc = sxm_apogee_add_bsas(req, mbr)) != SXM_E_OK)
        cli_sdk_error("sxm_apogee_add_bsas", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  apogee_add_linears_command
 *
 * Description :  This function adds a Linear to the collection table.
 *
 * Parameters  :
 *          1  :  ci - Contains Linear objects.
 *
 * Returns     :  SXe error code
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *apogee_add_linears_command(CliParserDesc parserDesc, int si) {
    SXMMBR *mbr = NULL;
    SXMApogeeBSAFilter *bsaFilter = NULL;
    int rc, bsaRef;

    bsaFilter =
        (SXMApogeeBSAFilter *)cli_parser_get_object_subtype(parserDesc, si,
                                                            VALUE_OBJECT_APOGEE_BSAFILTER);

    mbr = (SXMMBR *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                  VALUE_OBJECT_MBR);

    ARG_INT(2, apogee_add_linears, bsaRef);

    if ((rc = sxm_apogee_add_linears(bsaFilter, mbr, (ushort)bsaRef)) != SXM_E_OK)
        cli_sdk_error("sxm_apogee_add_linears", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  apogee_add_ramps_command
 *
 * Description :  This function adds a Ramp to the collection table.
 *
 * Parameters  :
 *          1  :  ci - Contains Ramp objects.
 *
 * Returns     :  SXe error code
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *apogee_add_ramps_command(CliParserDesc parserDesc, int si) {
    SXMMBR *mbr = NULL;
    SXMApogeeBSAFilter *bsaFilter = NULL;
    int rc, bsaRef, type;

    bsaFilter =
        (SXMApogeeBSAFilter *)cli_parser_get_object_subtype(parserDesc, si,
                                                            VALUE_OBJECT_APOGEE_BSAFILTER);

    mbr = (SXMMBR *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                  VALUE_OBJECT_MBR);

    ARG_INT(2, apogee_add_ramps, bsaRef);
    ARG_INT(3, apogee_add_ramps, type);

    if ((rc = sxm_apogee_add_ramps(bsaFilter, mbr, (ushort)bsaRef, type)) != SXM_E_OK)
        cli_sdk_error("sxm_apogee_add_linears", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  apogee_add_all_linears_command
 *
 * Description :  Builds linear filters for all the BSAs in the collection
 *                request.
 *
 * Parameters  :
 *          1  :  ci - Contains Linear objects.
 *
 * Returns     :  SXe error code
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *apogee_add_all_linears_command(CliParserDesc parserDesc, int ci) {
    SXMMBR *mbr = NULL;
    SXMApogeeFilter *filter = NULL;
    SXMApogeeRequest *req = NULL;
    int rc;

    filter =
        (SXMApogeeFilter *)cli_parser_get_object_subtype(parserDesc, ci,
                                                         VALUE_OBJECT_APOGEE_FILTER);

    mbr = (SXMMBR *)cli_parser_get_object_subtype(parserDesc, ci + 1,
                                                  VALUE_OBJECT_MBR);

    req = (SXMApogeeRequest *)cli_parser_get_object_subtype(parserDesc, ci + 2,
                                                            VALUE_OBJECT_APOGEE_REQ_AREA);

    if ((rc = sxm_apogee_add_all_linears(filter, mbr, req)) != SXM_E_OK)
        cli_sdk_error("sxm_apogee_add_all_linears", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  apogee_add_all_ramps_command
 *
 * Description :  Builds Ramp filters for all the BSAs in the collection
 *                request.
 *
 * Parameters  :
 *          1  :  ci - Contains Ramp objects.
 *
 * Returns     :  SXe error code
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *apogee_add_all_ramps_command(CliParserDesc parserDesc, int si) {
    SXMMBR *mbr = NULL;
    SXMApogeeFilter *filter = NULL;
    SXMApogeeRequest *req = NULL;
    int rc, type;

    filter =
        (SXMApogeeFilter *)cli_parser_get_object_subtype(parserDesc, si,
                                                         VALUE_OBJECT_APOGEE_FILTER);

    mbr = (SXMMBR *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                  VALUE_OBJECT_MBR);

    req = (SXMApogeeRequest *)cli_parser_get_object_subtype(parserDesc, si + 2,
                                                            VALUE_OBJECT_APOGEE_REQ_AREA);

    ARG_INT(3, apogee_add_all_ramps, type);

    if ((rc = sxm_apogee_add_all_ramps(filter, mbr, req, type)) != SXM_E_OK)
        cli_sdk_error("sxm_apogee_add_all_ramps", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  apogee_request_command
 *
 * Description :  This function performs an Apogee request.
 *
 * Parameters  :
 *          1  :  ci - Request data.
 *
 * Returns     :  SXe error code
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *apogee_request_command(CliParserDesc parserDesc, int si) {
    SXMApogeeRequest *req = NULL;
    Value *pRetHandle = NULL;
    int rc, types;

    req = (SXMApogeeRequest *)cli_parser_get_object_subtype(parserDesc, si,
                                                            VALUE_OBJECT_APOGEE_REQ_AREA);

    // validate arguments
    ARG_INT(1, apogee_request, types);

    // Get the handle variable
    pRetHandle = cli_parser_get_handle(parserDesc, si + 2);
    if (pRetHandle == NULL)
    {
        cli_parser_error("Third argument must be Apogee handle variable");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    // execute the request
    rc = sxm_apogee_request(req, types, callback_request, NULL, &pRetHandle->v.p);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_apogee_request", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  apogee_modify_command
 *
 * Description :  This function performs an Apogee Modify Request.
 *
 * Parameters  :
 *          1  :  ci - Request data.
 *
 * Returns     :  SXe error code
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *apogee_modify_command(CliParserDesc parserDesc, int si) {
    ptr handle = NULL;
    SXMApogeeRequest *req = NULL;
    int rc, types;

    // Read and validate arguments
    ARG_HANDLE(0, apogee_modify, VALUE_OBJECT_UNDEFINED, handle);

    req = (SXMApogeeRequest *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                            VALUE_OBJECT_APOGEE_REQ_AREA);

    ARG_INT(2, apogee_modify, types);

    // execute the request modify
    rc = sxm_apogee_modify(handle, req, types);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_apogee_modify", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  apogee_remove_command
 *
 * Description :  This function performs an Apogee Remove Request.
 *
 * Parameters  :
 *          1  :  ci - Request data.
 *
 * Returns     :  SXe error code
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *apogee_remove_command(CliParserDesc parserDesc, int si) {
    ptr handle = NULL;
    int rc;

    ARG_HANDLE(0, apogee_remove, VALUE_OBJECT_UNDEFINED, handle);

    if ((rc = sxm_apogee_remove(handle)) != SXM_E_OK)
        cli_sdk_error("sxm_apogee_remove", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  apogee_ext_begin_command
 *
 * Description :  This function performs an Apogee Begin command to start extractions.
 *
 * Parameters  :
 *          1  :  ci - Extraction data.
 *
 * Returns     :  SXe error code
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *apogee_ext_begin_command(CliParserDesc parserDesc, int si) {
    ptr handle = NULL;
    Value *vc1, *vc2;
    int rc;
    int type, subtype, bsaix;

    // Get handle
    ARG_HANDLE(0, apogee_ext_begin, VALUE_OBJECT_UNDEFINED, handle);
    // Get type
    ARG_INT(1, apogee_ext_begin, type);
    // Get sub type
    ARG_INT(2, apogee_ext_begin, subtype);
    // Get bsa index
    ARG_INT(3, apogee_ext_begin, bsaix);
    // C1
    if ((vc1 = cli_parser_get(parserDesc, si + 4)) == NULL
        || vc1->type != VALUE_INT)
    {
        cli_parser_error("Fifth argument must be Apogee int object");
        CLI_RET_ERROR(PARSE_E_ARG);
    }
    // C2
    if ((vc2 = cli_parser_get(parserDesc, si + 5)) == NULL
        || vc2->type != VALUE_INT)
    {
        cli_parser_error("Sixth argument must be Apogee int object");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    rc = sxm_apogee_begin(handle, type, subtype, bsaix, &vc1->v.i, &vc2->v.i);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_apogee_begin", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  apogee_ext_flow_command
 *
 * Description :  This function performs an Apogee Flow Extraction.
 *
 * Parameters  :
 *          1  :  ci - Extraction data.
 *
 * Returns     :  SXe error code
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *apogee_ext_flow_command(CliParserDesc parserDesc, int si) {
    ptr handle = NULL;
    SXMApogeeFlowVector* fv;
    Value *v;
    int rc;
    int lane, linearIndex;

    ARG_HANDLE(0, apogee_ext_flow, VALUE_OBJECT_UNDEFINED, handle);
    ARG_INT(1, apogee_ext_flow, lane);
    ARG_INT(2, apogee_ext_flow, linearIndex);

    fv = (SXMApogeeFlowVector *)cli_parser_get_object_subtype(parserDesc, si + 3,
                                                              VALUE_OBJECT_APOGEE_FLOW_VECTOR);

    if ((v = cli_parser_get(parserDesc, si+4)) == NULL
        || v->type != VALUE_INT)
    {
        cli_parser_error("Fifth argument must be integer variable");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    rc = sxm_apogee_extract_flow(handle, lane, linearIndex, fv, &v->v.i);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_apogee_extract_flow", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  apogee_ext_end_command
 *
 * Description :  This function performs an Apogee End Extraction to stop extractions.
 *
 * Parameters  :
 *          1  :  ci - Extraction data.
 *
 * Returns     :  SXe error code
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *apogee_ext_end_command(CliParserDesc parserDesc, int si) {
    ptr handle = NULL;
    int rc;

    ARG_HANDLE(0, apogee_ext_end, VALUE_OBJECT_UNDEFINED, handle);

    if ((rc = sxm_apogee_end(handle)) != SXM_E_OK)
        cli_sdk_error("sxm_apogee_end", rc);

    CLI_RET_INT(rc);
}

#if (SXM_USE_APOGEE_FULL == 1)
/*******************************************************************************
 *
 * Function    :  apogee_ext_get_forecast_command
 *
 * Description :  This function extracts Apogee Forecast parameters.
 *
 * Parameters  :
 *          1  :  ci - Extraction data.
 *
 * Returns     :  SXe error code
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *apogee_ext_get_forecast_command(CliParserDesc parserDesc, int si) {
    ptr handle = NULL;
    Value *timeref;
    Value *delta;
    Value *count;
    int rc;
    SXMTime_t rtime;
    uint deltatime, cnt;
    SXMTime decodedTime;

    ARG_HANDLE(0, apogee_ext_get_forecast, VALUE_OBJECT_UNDEFINED, handle);

    if ((timeref = cli_parser_get(parserDesc, si + 1)) == NULL
        || timeref->type != VALUE_TIME_T)
    {
        cli_parser_error("Second argument must be timestamptype object");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((delta = cli_parser_get(parserDesc, si + 2)) == NULL
        || delta->type != VALUE_INT)
    {
        cli_parser_error("Third argument must be int object");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((count = cli_parser_get(parserDesc, si + 3)) == NULL
        || count->type != VALUE_INT)
    {
        cli_parser_error("Fourth argument must be int object");
        CLI_RET_ERROR(PARSE_E_ARG);
    }


    rc = sxm_apogee_get_forecast(handle, &rtime, &deltatime, &cnt);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_apogee_get_forecast", rc);
    else
    {
        timeref->v.t = rtime;
        delta->v.i = (int)deltatime;
        count->v.i = (int)cnt;

        sxm_time_decode(rtime, &decodedTime);
        cli_printf("Number of forecast groups: %d", cnt);
        cli_printf("Forecast time for first offset: %02d:%02d:%02d %02d/%02d/%4d",
            decodedTime.hour, decodedTime.min, decodedTime.sec, 
            decodedTime.mon, decodedTime.day, decodedTime.year);
        cli_printf("Increment between offsets: %d min", deltatime/60);
    }
    CLI_RET_INT(rc);
}
#endif

/*******************************************************************************
 *
 * Function    :  apogee_ext_get_lanes_command
 *
 * Description :  This function performs an Apogee Lanes Extraction.
 *
 * Parameters  :
 *          1  :  ci - Extraction data.
 *
 * Returns     :  SXe error code
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *apogee_ext_get_lanes_command(CliParserDesc parserDesc, int si) {
    ptr handle = NULL;
    LaneTypes* lanes;
    int rc;

    ARG_HANDLE(0, apogee_ext_get_lanes, VALUE_OBJECT_UNDEFINED, handle);

    lanes = (LaneTypes *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                       VALUE_OBJECT_APOGEE_LANETYPE);

    if ((rc = sxm_apogee_get_lanes(handle, lanes->lane)) != SXM_E_OK)
        cli_sdk_error("sxm_apogee_get_lanes", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  apogee_ext_get_pred_command
 *
 * Description :  This function performs an Apogee Predictive Extraction.
 *
 * Parameters  :
 *          1  :  ci - Extraction data.
 *
 * Returns     :  SXe error code
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *apogee_ext_get_pred_command(CliParserDesc parserDesc, int si) {
    ptr handle = NULL;
    Value *timeref;
    PredTypes* pred;
    int rc, cnt;
    SXMTime_t rtime;
    SXMTime decodedTime;

    ARG_HANDLE(0, apogee_ext_get_pred, VALUE_OBJECT_UNDEFINED, handle);

    if ((timeref = cli_parser_get(parserDesc, si + 1)) == NULL
        || timeref->type != VALUE_TIME_T)
    {
        cli_parser_error("Second argument must be timestamptype object");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    pred = (PredTypes *)cli_parser_get_object_subtype(parserDesc, si + 2, VALUE_OBJECT_APOGEE_PREDTYPE);
    if (pred == NULL)
    {
        cli_parser_error("Third argument must be vpredtype object");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    rc = sxm_apogee_get_predictive(handle, &rtime, pred->offset);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_apogee_get_predictive", rc);
    else
    {
        timeref->v.t = rtime;

        for (cnt = 0; cnt < SXM_APOGEE_PRED_DATASET_COUNT; cnt++)
        {
            if (pred->offset[cnt] != 0)
            {
                sxm_time_decode(rtime + (SXMTime_t)pred->offset[cnt], &decodedTime);
                cli_printf("Start time for predictive dataset %d: %02d:%02d:%02d %02d/%02d/%4d",
                    cnt,
                    decodedTime.hour, decodedTime.min, decodedTime.sec,
                    decodedTime.mon, decodedTime.day, decodedTime.year);
            }
            else
                break;
        }
        cli_printf("Number of predictive datasets: %d", cnt);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  apogee_ext_ramp_command
 *
 * Description :  This function performs an Apogee Ramp Extraction.
 *
 * Parameters  :
 *          1  :  ci - Extraction data.
 *
 * Returns     :  SXe error code
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *apogee_ext_ramp_command(CliParserDesc parserDesc, int si) {
    ptr handle = NULL;
    SXMApogeeRampVector* rv;
    int rc;

    ARG_HANDLE(0, apogee_ext_ramp, VALUE_OBJECT_UNDEFINED, handle);

    rv = (SXMApogeeRampVector *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                              VALUE_OBJECT_APOGEE_RAMP_VECTOR);

    if ((rc = sxm_apogee_extract_ramp(handle, rv)) != SXM_E_OK)
        cli_sdk_error("sxm_apogee_extract_ramp", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  apogee_ext_ci_command
 *
 * Description :  This function performs an Apogee Construction and Incident Extraction.
 *
 * Parameters  :
 *          1  :  ci - Extraction data.
 *
 * Returns     :  SXe error code
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *apogee_ext_ci_command(CliParserDesc parserDesc, int si) {
    ptr handle = NULL;
    SXMApogeeCIMessage* msg;
    int rc;

    ARG_HANDLE(0, apogee_ext_ci, VALUE_OBJECT_UNDEFINED, handle);

    msg = (SXMApogeeCIMessage *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                              VALUE_OBJECT_APOGEE_CI_MESSAGE);
    
    if ((rc = sxm_apogee_extract_ci(handle, msg)) != SXM_E_OK)
        cli_sdk_error("sxm_apogee_extract_ci", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 * A series of helper commands for building input data for various CLI commands.
 ********************************************************************************/

/*******************************************************************************
 *
 * Function    :  vbsafilter_command
 *
 * Description :  This function creates a BSA Filter.
 *
 * Parameters  :
 *          1  :  si - Not used.
 *
 * Returns     :  Pointer to the filter object.
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *vbsafilter_command(CliParserDesc parserDesc, int si) {
    SXMApogeeBSAFilter *p = HEAPNEW(SXMApogeeBSAFilter);

    UNUSED_VAR(si);

    CLI_RET_OBJECT(VALUE_OBJECT_APOGEE_BSAFILTER, p);
}

/*******************************************************************************
 *
 * Function    :  vrequest_command
 *
 * Description :  This function creates a Request object.
 *
 * Parameters  :
 *          1  :  si - Not used.
 *
 * Returns     :  Pointer to the Request object.
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *vrequest_command(CliParserDesc parserDesc, int si) {
    SXMApogeeRequest *p = HEAPNEW(SXMApogeeRequest);

    UNUSED_VAR(si);

    CLI_RET_OBJECT(VALUE_OBJECT_APOGEE_REQ_AREA, p);
}

/*******************************************************************************
 *
 * Function    :  vfilter_command
 *
 * Description :  This function creates a Filter object.
 *
 * Parameters  :
 *          1  :  si - Not used.
 *
 * Returns     :  Pointer to the Filter object.
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *vfilter_command(CliParserDesc parserDesc, int si) {
    SXMApogeeFilter *p = HEAPNEW(SXMApogeeFilter);

    UNUSED_VAR(si);

    CLI_RET_OBJECT(VALUE_OBJECT_APOGEE_FILTER, p);
}

/*******************************************************************************
 *
 * Function    :  vlanetype_command
 *
 * Description :  This function creates a Lane object.
 *
 * Parameters  :
 *          1  :  si - Not used.
 *
 * Returns     :  Pointer to the Lane object.
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *vlanetype_command(CliParserDesc parserDesc, int si) {
    LaneTypes* p = HEAPNEW(LaneTypes);

    UNUSED_VAR(si);

    CLI_RET_OBJECT(VALUE_OBJECT_APOGEE_LANETYPE, p);
}

/*******************************************************************************
 *
 * Function    :  vpredtype_command
 *
 * Description :  This function creates a Predictive object.
 *
 * Parameters  :
 *          1  :  si - Not used.
 *
 * Returns     :  Pointer to the Predictive object.
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *vpredtype_command(CliParserDesc parserDesc, int si) {
    PredTypes* p = HEAPNEW(PredTypes);

    UNUSED_VAR(si);

    CLI_RET_OBJECT(VALUE_OBJECT_APOGEE_PREDTYPE, p);
}

/*******************************************************************************
 *
 * Function    :  vflowvec_command
 *
 * Description :  This function creates a Flow object.
 *
 * Parameters  :
 *          1  :  si - Not used.
 *
 * Returns     :  Pointer to the Flow object.
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *vflowvec_command(CliParserDesc parserDesc, int si) {
    SXMApogeeFlowVector* p = HEAPNEW(SXMApogeeFlowVector);

    UNUSED_VAR(si);

    CLI_RET_OBJECT(VALUE_OBJECT_APOGEE_FLOW_VECTOR, p);
}

/*******************************************************************************
 *
 * Function    :  vrampvec_command
 *
 * Description :  This function creates a Ramp object.
 *
 * Parameters  :
 *          1  :  si - Not used.
 *
 * Returns     :  Pointer to the Ramp object.
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *vrampvec_command(CliParserDesc parserDesc, int si) {
    SXMApogeeRampVector* p = HEAPNEW(SXMApogeeRampVector);

    UNUSED_VAR(si);

    CLI_RET_OBJECT(VALUE_OBJECT_APOGEE_RAMP_VECTOR, p);
}

/*******************************************************************************
 *
 * Function    :  vcimsg_command
 *
 * Description :  This function creates a Construction & Incident object.
 *
 * Parameters  :
 *          1  :  si - Not used.
 *
 * Returns     :  Pointer to the Construction & Incident object.
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *vcimsg_command(CliParserDesc parserDesc, int si) {
    SXMApogeeCIMessage* p = HEAPNEW(SXMApogeeCIMessage);

    UNUSED_VAR(si);

    CLI_RET_OBJECT(VALUE_OBJECT_APOGEE_CI_MESSAGE, p);
}


/*******************************************************************************
 *
 * Function    :  vhstype_command
 *
 * Description :  This function creates an historical subtype value.
 *
 * Parameters  :
 *          1  :  si = index for the command parameters
 *
 * Returns     :  subtype formatted for historical extraction call
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *vhstype_command(CliParserDesc parserDesc, int si) {
    int season, dayofweek, isholiday, interval, stype;

    // season
    ARG_INT(0, vhsubtype, season);
    if (season < 0 || season > 1)
    {
        cli_parser_error("vhstype: invalid season");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    // dayofweek
    ARG_INT(1, vhsubtype, dayofweek);
    if (dayofweek < 0 || dayofweek > 6)
    {
        cli_parser_error("vhstype: invalid dayofweek");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    // isholiday
    ARG_INT(2, vhsubtype, isholiday);
    if (isholiday < 0 || isholiday > 1)
    {
        cli_parser_error("vhstype: invalid isholiday");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    // interval
    ARG_INT(3, vhsubtype, interval);
    if (interval < 0 || interval > 95)
    {
        cli_parser_error("vhstype: invalid interval");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    stype = APOGEE_FORMAT_HIST_SUBTYPE(season, dayofweek, isholiday, interval);

    CLI_RET_INT(stype);
}

/*******************************************************************************
*
* Function    :  timestamptype_command
*
* Description :  This function returns a Timestamp Value (type SXMTime_t aka time_t).
*
* Parameters  :
*          1  :  si - Not used.
*
* Returns     :  Pointer to the Timestamp Value.
*
* Note        :
*
********************************************************************************/
static Value *timestamptype_command(CliParserDesc parserDesc, int si) {
    UNUSED_VAR(si);

    CLI_RET_TIME_T(0);
}


/*******************************************************************************
 * Demo and Drive Test CLI commands.
 ********************************************************************************/

/*******************************************************************************
 *
 * Function    :  apogee_demo_command
 *
 * Description :  This function starts the Apogee Demonstration.
 *
 * Parameters  :
 *          1  :  si - String indicating location for the demo (r_la, r_phl, etc).
 *
 * Returns     :  NULL
 *
 * Note        :  The demonstration will collect and display traffic information
 *             :  for the selected region defined by the input. For example, 
 *             :  demo r_la will perform collections around the Los Angeles area.
 *
 ********************************************************************************/
static Value *apogee_demo_command(CliParserDesc parserDesc, int si) {
    ushort i;
    char *word[32];

    for (i = 0; i < CLI_ARRAY_SIZE(word); i++)
    {
        word[i] = cli_parser_get_word(parserDesc, si+(int)i);
        if (!word[i])
            break;
    }

    apogee_main((int)i, word);
    return NULL;
}

/*******************************************************************************
 *
 * Function    :  drive_test_command
 *
 * Description :  This function starts the Apogee Drive Test.
 *
 * Parameters  :
 *          1  :  ci - Speed and Time inputs for the test. If left blank then
 *             :  default values will be used (60mph, 30 minutes).
 *
 * Returns     :  NULL
 *
 * Note        :  Unlike the Demo, this requires the Audio and Apogee services
 *             :  to be started before it will execute.
 *
 ********************************************************************************/
static Value *drive_test_command(CliParserDesc parserDesc, int ci) {
    drive_test_start(parserDesc, ci);
    return NULL;
}

/*******************************************************************************
 *
 * Function    :  apogee_version_command
 *
 * Description :  This function displays the version of the Apogee service.
 *
 * Parameters  :
 *          1  :  si - Not used.
 *
 * Returns     :  SXe error code
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *apogee_version_command(CliParserDesc parserDesc, int si) {
    int ret;
    uint ver_loc, ver_ramp, ver_ptrn;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    ret = sxm_apogee_get_version(&ver_loc, &ver_ramp, &ver_ptrn);
    if (ret == SXM_E_OK)
    {
        cli_printf("Locations version is %d", ver_loc);
        cli_printf("SXM Ramps version is %d", ver_ramp);
#if (SXM_USE_APOGEE_FULL == 1)
        cli_printf("Patterns version is %d", ver_ptrn);
#endif
    }
    else
        cli_sdk_error("sxm_apogee_get_version", ret);

    CLI_RET_INT(ret);
}


#if 0
static Value *apogee_test_command(CliParserDesc parserDesc, int si) {
    uint i;
    char *word[32];

    for (i = 0; i < CLI_ARRAY_SIZE(word); i++){
    word[i] = cli_parser_get_word(parserDesc, si+i);
    if(!word[i])
        break;
    }

    apogee_test(i, word);
    return NULL;
}
#endif


static Prefix commands[] = {
    {"add_bsas", apogee_add_bsas_command, "add_bsas $req $mbr"},
    {"add_linears", apogee_add_linears_command, "add_linears $bsafilter $mbr bsaref"},
    {"add_ramps", apogee_add_ramps_command, "add_ramps $bsafilter $mbr bsaref type"},
    {"add_all_linears", apogee_add_all_linears_command, "add_all_linears $filter $mbr $req"},
    {"add_all_ramps", apogee_add_all_ramps_command, "add_all_ramps $bfilter $mbr $req type"},

    {"req_request", apogee_request_command, "req_request $req types $handle"},
    {"req_modify", apogee_modify_command, "req_modify $handle $req types"},
    {"req_remove", apogee_remove_command, "req_remove $handle"},

    {"ext_begin", apogee_ext_begin_command, "ext_begin $req type subtype bsaix $c1 $c2"},
    {"ext_flow", apogee_ext_flow_command, "ext_flow $req lane linearIndex $out $changed"},
    {"ext_ramp", apogee_ext_ramp_command, "ext_ramp $req $out"},
    {"ext_ci", apogee_ext_ci_command, "ext_ci $req $out"},
#if (SXM_USE_APOGEE_FULL == 1)
    {"ext_get_fc", apogee_ext_get_forecast_command, "ext_get_fc $req $timeref $delta $count"},
#endif
    {"ext_get_lanes", apogee_ext_get_lanes_command, "ext_get_lanes $req $laneTypes"},
    {"ext_get_pred", apogee_ext_get_pred_command, "ext_get_pred $req $timeref $predTypes"},
    {"ext_end", apogee_ext_end_command, "ext_end $req"},

    {"vbsafilter", vbsafilter_command, "$f = vbsafilter"},
    {"vfilter", vfilter_command, "$f = vfilter"},
    {"vrequest", vrequest_command, "$r = vrequest"},
    {"vlanetype", vlanetype_command, "$lt = vlanetype"},
    {"vpredtype", vpredtype_command, "$pt = vpredtype"},
    {"vflowvec", vflowvec_command, "$v = vflowvec"},
    {"vrampvec", vrampvec_command, "$v = vrampvec"},
    {"vcimsg", vcimsg_command, "$v = vcimsg"},
    {"vhstype", vhstype_command, "$v = vhstype season[0..1] dayofweek[0..6] ishistory[0..1] interval[0..95]"},
    {"timestamptype", timestamptype_command, "$ts = timestamptype"},

    {"show", apogee_show_variable_command, "show $var"},
    {"debug", apogee_debug_command,  "[debug].  change the debug level on the apogee module"},
    {"drive", drive_test_command,  "[speed] [time] [debug]  run the Apogee drive test\n"},
    {"demo", apogee_demo_command,  "run the Apogee demo\n"
     "                 options:\n"
     "                     r_phl  -        use Philadelphia MBR               (default)\n"
     "                     r_la   -        use Los Angeles MBR                (has multiple lanes)\n"
     "                     r_det  -        use Detroit MBR                    (has multiple lanes)\n"
     "                     r_move -        moving point demo                  (in Los Angeles)\n"
     "                     i[sec] -        set the check for change interval  (default 20)\n"
     "                     l[min] -        set the duration of the demo       (default 1440)\n"
     "                     d[hex] -        set the debug level for the demo   (default 0x0)\n"
     "                     m[sec] -        set the move interval for the demo (default 300)\n"
     "                     no-p_flow_vec - turn off printing of flow vector values\n"
     "                     p_flow_all -    print all vector events: change, refresh, filtered, not present\n"
#if (SXM_USE_APOGEE_FULL == 1)
     "                     r_fc   -        forecast demo                      (in Detroit)\n"
     "                     f[index] -      set the index for forecast data 0::7(default 0)\n"
#endif
     "\n"
     "                 example:\n"
     "         	          apogee demo r_la i31 l60 d0x0ff2f007\n"
     "                 result:\n"
     "         	          Process data in the Los Angeles MBR for 60 minutes processing change every 31 seconds with the debug level 0x0ff2f007.\n" },

    {"filter", apogee_filter_command, "[dsi] [dmi] [0-disable, 1-enable] enable/disable dmi filter"},
    {"help", help_command, "print this text"},
    //{"locations", cli_apogee_locations_db_command, "open/close location db"},
    {"start", apogee_start_command, "[debug].  start the apogee service"},
    {"status", apogee_status_command, "show the status of the apogee module"},
    {"stop", apogee_stop_command, "stop the apogee service"},
    {"version", apogee_version_command, "show baseline version"},
    //    {"test", apogee_test_command, ""},
    {NULL, NULL, NULL}
};


/*******************************************************************************
 *
 * Function    :  help_command
 *
 * Description :  This function displays the list of commands and brief explanations
 *             :  from the command array above.
 *
 * Parameters  :
 *          1  :  i - Not used.
 *
 * Returns     :  NULL
 *
 * Note        :  
 *
 ********************************************************************************/
static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

/*******************************************************************************
 *
 * Function    :  cli_apogee_command
 *
 * Description :  This function executes CLI commands for Apogee.
 *
 * Parameters  :
 *          1  :  si - Command string from the array above.
 *
 * Returns     :  NULL
 *
 * Note        :  
 *
 ********************************************************************************/
Value *cli_apogee_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "apogee", si, commands);
}
#endif
