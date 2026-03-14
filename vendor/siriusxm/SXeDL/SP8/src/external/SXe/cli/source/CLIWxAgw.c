/************************************************************************
 *                                                                      *
 *            CLI_WXAGW.C                                               *
 *            ===========                                               *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Test Program for the SXM Wxagw SDK                                *
 *                                                                      *
 ************************************************************************/
#include <sxm_build.h>

#if SXM_USE_WXAGW
#include <sxm_wxagw.h>
#include <sxm_sdk_cli.h>
#endif

#if SXM_USE_WXAGW & !SXM_USE_FIX

#include "CLIGraphWxInternal.h"

extern int wxagw_main(int, char *[]);
static Value *help_command(CliParserDesc, int);

static CLIGrapWxProduct product;

static char *display_mode = "remote";
static char display_save[64];
static int file_seq = 0;

static uint product_list[1024];
static int w_index = 0, r_index = 0;


/*******************************************************************************
 *
 * Function    :  callback_wxagw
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

static void callback_wxagw(int type, int param)
{
    cli_print_status("Wxagw", type, param);
}

/*******************************************************************************
 *
 * Function    :  callback_product
 *
 * Description :  Receive weather product notifications for requested
 *                weather products.
 *
 * Parameters  :
 *          1  :  cx = user supplied context (supplied when request was made)
 *          2  :  param = product identification
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/

static void callback_product(ptr cx, uint param)
{
    int rc;

    UNUSED_VAR(cx);

    if  (strequ(display_mode, "param"))
    {
        cli_printf("WXAGW callback for %08x", param);
    }
    else if (strequ(display_mode, "remote"))
    {
        rc = sxm_wxagw_extract_product(param, &product.wxagw);
        if (rc != SXM_E_OK)
        {
            cli_sdk_error("callback: sxm_wxagw_extract_product", rc);
        }
    }

    // add to the circular buffer
    product_list[w_index] = param;
    w_index = (w_index + 1) & 1023;
}

/*******************************************************************************
 *
 * Function    :  wxagw_check_command
 *
 * Description :  Checks for received weather products and processes tiles,
 *                if received.  Called from CLI.
 *
 * Parameters  :
 *          1  :  si = index into parameters for "check" command
 *
 * Returns     :  0 = success
 *
 * Note        :  
 *
 ********************************************************************************/

static Value *wxagw_check_command(CliParserDesc parserDesc, int si)
{
    int rc;
    int loop = 0;
    int slp = 30;

    cli_parser_get_int(parserDesc, si, &loop);
    cli_parser_get_int(parserDesc, si+1, &slp);

    while (loop-- >= 0)
    {
        while (r_index != w_index)
        {
            if ((rc = sxm_wxagw_extract_product(product_list[r_index], &product.wxagw)) != 0)
            {
                cli_sdk_error("check: sxm_wxagw_extract_product", rc);
            }
            else if  (strequ(display_mode, "header"))
            {
                cli_printf("[%4d]: %08x", r_index+1, product_list[r_index]);
                sxm_graphwx_display_header(&product);
            }
            else if (cli_strstarts(display_mode, "raw"))
            {
                cli_printf("[%4d]: %08x", r_index+1, product_list[r_index]);
                file_seq++;
                sxm_graphwx_display_raw(&product, product_list[r_index], display_mode, file_seq);
            }
            else if (cli_strstarts(display_mode, "exp"))
            {
                cli_printf("Entry %d of %d", r_index+1, w_index);
                cli_printf("[%4d]: %08x", r_index+1, product_list[r_index]);
                file_seq++;
                sxm_graphwx_display_expanded(&product, product_list[r_index], display_mode, file_seq);
            }
            else if (cli_strstarts(display_mode, "ext"))
            {
                int debugLvl;
                cli_printf("Entry %d of %d", r_index+1, w_index);
                cli_printf("[%4d]: %08x", r_index+1, product_list[r_index]);
                file_seq++;
                rc = sxm_wxagw_get_debug(&debugLvl);
                if (rc != SXM_E_OK)
                    debugLvl = 0;
                sxm_graphwx_display_extracted(&product, product_list[r_index], display_mode, file_seq, debugLvl);
            }
            r_index = (r_index+1) & 1023;
        }
        if  (slp)
        {
            sxm_sleep((uint)slp);
        }
    }
    CLI_RET_INT(0);
}

/*******************************************************************************
 *
 * Function    :  wxagw_debug_command
 *
 * Description :  Set the automotive graphical weather module debug level.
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

static Value *wxagw_debug_command(CliParserDesc parserDesc, int si)
{
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_wxagw_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_wxagw_set_debug", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  wxagw_demo_command
 *
 * Description :  Starts an automotive graphical weather example program.
 *                Called from CLI.
 *
 * Parameters  :
 *          1  :  si = not used
 *
 * Returns     :  0 = success or
 *                non-zero = error occurred in example program
 *
 * Note        :  
 *
 ********************************************************************************/

static Value *wxagw_demo_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(si);

    CLI_RET_INT(wxagw_main(0, NULL));
}

/*******************************************************************************
 *
 * Function    :  wxagw_display_command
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

static Value *wxagw_display_command(CliParserDesc parserDesc, int si)
{
    char *v;

    if ((v = cli_parser_get_qstring(parserDesc, si)) == NULL)
    {
        strcpy(display_save, "remote");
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
 * Function    :  wxagw_modify_command
 *
 * Description :  Modify the collection area and/or types of a weather 
 *                product request.  Called from CLI.
 *
 * Parameters  :
 *          1  :  si = index into parameters for "modify" command
 *
 * Returns     :  0 = success or
 *                NULL = error in command
 *
 * Note        :  
 *
 ********************************************************************************/

static Value *wxagw_modify_command(CliParserDesc parserDesc, int si)
{
    SXMMBR *mbr = NULL;
    SXMWxagwPset *pset = NULL;
    ptr handle;
    Value *v = NULL;
    int rc;

    ARG_HANDLE(0, wxagw_modify, VALUE_HANDLE_WX_REQ, handle);

    mbr = (SXMMBR *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                  VALUE_OBJECT_MBR);

    if ((v = cli_parser_get(parserDesc, si + 2)) != NULL &&
	    v->type == VALUE_ARRAY)
    {
        pset = (SXMWxagwPset *)v->v.p;
    }

    if ((rc = sxm_wxagw_modify(handle, mbr, pset)) != SXM_E_OK)
    {
        cli_sdk_error("sxm_wxagw_modify", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  wxagw_remove_command
 *
 * Description :  Removes a weather product request.  Called from CLI.
 *
 * Parameters  :
 *          1  :  si = index into parameter for "remove" command
 *
 * Returns     :  SXM_E_OK = success
 *             :  PARSE_E_ARG = invalid request object specified
 *             :  SXM_E_INVAL = request object not found
 *
 * Note        :  
 *
 ********************************************************************************/

static Value *wxagw_remove_command(CliParserDesc parserDesc, int si)
{
    ptr handle;
    int rc;

    ARG_HANDLE(0, wxagw_remove, VALUE_HANDLE_WX_REQ, handle);

    if ((rc = sxm_wxagw_remove(handle)) != SXM_E_OK)
    {
        cli_sdk_error("sxm_wxagw_remove", rc);
    }
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  wxagw_request_command
 *
 * Description :  Request a weather product.  Called from CLI.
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

static Value *wxagw_request_command(CliParserDesc parserDesc, int si)
{
    Value *v;
    int rc;
    ptr res;
    SXMMBR *mbr, ambr;
    SXMWxagwPset bits;

    // default options

    memset(&bits, 0xff, sizeof(bits));
    ambr.ll.lon = -180.0;
    ambr.ll.lat = 0.0;
    ambr.ur.lon = 0.0;
    ambr.ur.lat = 90.0;

    mbr = (SXMMBR *)cli_parser_get_object_subtype(parserDesc, si,
                                                  VALUE_OBJECT_MBR);
    if (mbr)
    {
        if  ((v = cli_parser_get(parserDesc, si + 1)) != NULL &&
             v->type == VALUE_ARRAY)
        {
            memcpy(&bits, v->v.p, sizeof(bits));
        }
    }
    else
    {
        mbr = &ambr;
    }

    rc = sxm_wxagw_request(mbr, &bits, callback_product, NULL, &res);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_wxagw_request", rc);
        res = NULL;
    }

    CLI_RET_HANDLE(VALUE_HANDLE_WX_REQ, res);
}

/*******************************************************************************
 *
 * Function    :  wxagw_start_command
 *
 * Description :  Start the automotive graphical weather module.  Called from CLI.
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

static Value *wxagw_start_command(CliParserDesc parserDesc, int si)
{
    int rc;
    int level = 0;

    cli_parser_get_debug_level(parserDesc, si, &level);

    r_index = 0;
    w_index = 0;

    if ((rc = sxm_wxagw_start(callback_wxagw, level)) != 0)
    {
        cli_sdk_error("sxm_wxagw_start", rc);
    }
    else
    {
        cli_stoplist_push(sxm_wxagw_stop);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  wxagw_status_command
 *
 * Description :  Retrieves the status of the automotive graphical weather module.  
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

static Value *wxagw_status_command(CliParserDesc parserDesc, int si)
{
    SXMStatus status;
    int rc = sxm_wxagw_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_wxagw_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  wxagw_stop_command
 *
 * Description :  Stop the automotive graphical weather module.  Called from CLI.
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

static Value *wxagw_stop_command(CliParserDesc parserDesc, int si)
{
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_wxagw_stop()) != SXM_E_OK)
    {
        cli_sdk_error("sxm_wxagw_stop", rc);
    }
    else
    {
        cli_stoplist_remove(sxm_wxagw_stop);
    }
    CLI_RET_INT(rc);
}

static Prefix commands[] =
{
    {"check", wxagw_check_command, "  check for changes"},
    {"debug", wxagw_debug_command, "[debug].  change the debug level on the wxagw module"},
    {"demo", wxagw_demo_command, "run the demonstration application"},
    {"display", wxagw_display_command, "[mode].  change the display mode on the wxagw module"},
    {"help", help_command, "print this text"},
    {"modify", wxagw_modify_command, "[req] [mbr] [pmap].  modify a request"},
    {"remove", wxagw_remove_command, "[req].  remove a request"},
    {"request", wxagw_request_command, "[mbr] [pmap].  request products"},
    {"start", wxagw_start_command, "[debug].  start the wxagw service"},
    {"status", wxagw_status_command, "show the status of the wxagw module"},
    {"stop", wxagw_stop_command, "stop the wxagw service"},
    {NULL, NULL, NULL}
};

#else

static Value *help_command(CliParserDesc, int);

/*******************************************************************************
 *
 * Function    :  wxagw_unavailable_command
 *
 * Description :  Alert the user that this Service is not available.
 *
 * Parameters  :
 *          1  :  si = not used
 *
 * Returns     :  SXM_E_ERROR = service cannot be run
 *
 * Note        :  A setting in sxm_build.h (SXM_USE_WXMA or SXM_USE_FIX) is set 
 *             :  such that the Graphical Weather example code cannot run.
 *
 ********************************************************************************/
static Value *wxagw_unavailable_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_ERROR;

    cli_sdk_error("wxma not available in this build configuration", rc);
    CLI_RET_INT(rc);
}

static Prefix commands[] =
{
    {"check", wxagw_unavailable_command, "  check for changes"},
    {"debug", wxagw_unavailable_command, "[debug].  change the debug level on the wxagw module"},
    {"demo", wxagw_unavailable_command, "run the demonstration application"},
    {"display", wxagw_unavailable_command, "[mode].  change the display mode on the wxagw module"},
    {"help", help_command, "print this text"},
    {"modify", wxagw_unavailable_command, "[req] [mbr] [pmap].  modify a request"},
    {"remove", wxagw_unavailable_command, "[req].  remove a request"},
    {"request", wxagw_unavailable_command, "[mbr] [pmap].  request products"},
    {"start", wxagw_unavailable_command, "[debug].  start the wxagw service"},
    {"status", wxagw_unavailable_command, "show the status of the wxagw module"},
    {"stop", wxagw_unavailable_command, "stop the wxagw service"},
    {NULL, NULL, NULL}
};
#endif
/*******************************************************************************
 *
 * Function    :  help_command
 *
 * Description :  Displays available cli commands that pertain to the
 *                automotive graphical weather service.  Called from CLI.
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
 * Function    :  cli_wxagw_command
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

Value *cli_wxagw_command(CliParserDesc parserDesc, int si)
{
    return cli_parser_dispatch(parserDesc, "wxagw", si, commands);
}
