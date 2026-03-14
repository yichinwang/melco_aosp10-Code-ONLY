/************************************************************************
 *                                                                      *
 *            CLI WXAGW EXAMPLE                                         *
 *            =================                                         *
 *                                                                      *
 *                                 Copyright 2014 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    This is a complete example of Automotive Graphical Weather as a   *
 *    stand-alone CLI function                                          *
 *                                                                      *
 ************************************************************************/
#include <sxm_build.h>
#if SXM_USE_WXAGW 
#include <sxm_wxagw.h>
#include "sxm_sdk_cli.h"

static SXMWxagwProduct agw;
//  circular buffer of up to 64 received products
static uint product_list[64];
static int w_index = 0, r_index = 0;
static ptr response;
static SXMAudioCallbacks a_cbs;

// forward declaration of a global function
int wxagw_main(int argc, char *argv[]);

/*******************************************************************************
 *
 * Function    :  agw_callback_audio
 *
 * Description :  Audio service module callback.
 *
 * Parameters  :
 *          1  :  type = category of information
 *          2  :  param = detail
 *
 * Returns     :  nothing
 *
 * Note        :  This routine is called whenever there is a audio state 
 *                change, or module error
 *
 ********************************************************************************/

static void agw_callback_audio(int type, int param)
{
    cli_print_status("Audio", type, param);
}

/*******************************************************************************
 *
 * Function    :  agw_callback_audio
 *
 * Description :  Automotive graphical weather module callback.
 *
 * Parameters  :
 *          1  :  type = category of information
 *          2  :  param = detail
 *
 * Returns     :  nothing
 *
 * Note        :  This routine is called whenever the service status of 
 *                agw changes.
 *
 ********************************************************************************/

static void callback_agw(int type, int param)
{
    cli_print_status("AGW", type, param);
}

/*******************************************************************************
 *
 * Function    :  indication_agw
 *
 * Description :  Receive weather product notifications for requested
 *                weather products.
 *
 * Parameters  :
 *          1  :  cx = user supplied context (supplied when request was made)
 *          2  :  param = product identification
 *
 * Returns     :  nothing
 *
 * Note        :  This routine is called whenever a new Tile is available
 *
 ********************************************************************************/

static void indication_agw(ptr cx, uint product)
{
    UNUSED_VAR(cx);

    cli_printf("Updated Product %d.  Tile %d of %d",
               SXM_WXAGW_PRODUCT(product),
               SXM_WXAGW_TILE(product),
               SXM_WXAGW_COUNT(product));
    product_list[w_index] = product;
    w_index = (w_index + 1) & 63;
}

/*******************************************************************************
 *
 * Function    :  setup_agw_collection_request
 *
 * Description :  Request a few weather products for demonstration purposes.
 *
 * Parameters  :  none
 *
 * Returns     :  0 = request processed successfully or 
 *                non-zero = error processing request
 *
 * Note        :  
 *
 ********************************************************************************/

static int setup_agw_collection_request(void)
{
    SXMMBR coll_mbr;
    SXMWxagwPset pset;
    int rc;

    //  create the collection area around the Gulf of Mexico
#if SXM_USE_FIX
    coll_mbr.ll.lon = sxm_fix_real(-90, 0);
    coll_mbr.ll.lat = sxm_fix_real(20, 0);
    coll_mbr.ur.lon = sxm_fix_real(-75, 0);
    coll_mbr.ur.lat = sxm_fix_real(30, 0);
#else
    coll_mbr.ll.lon = -90.0;
    coll_mbr.ll.lat = 20.0;
    coll_mbr.ur.lon = -75.0;
    coll_mbr.ur.lat = 30.0;
#endif

    //  Request 2 products
    memset(&pset, 0, sizeof(SXMWxagwPset));
    pset.pset[SXM_WX_NARM_CORE >> 5] |= (1 << (SXM_WX_NARM_CORE & 31));
    pset.pset[SXM_WX_TST >> 5] |= (1 << (SXM_WX_TST & 31));

    if ((rc = sxm_wxagw_request(&coll_mbr, &pset,
                                indication_agw, 0, &response)) != 0)
    {
        cli_sdk_error("sxm_wxagw_request", rc);
        return rc;
    }

    return 0;
}

/*******************************************************************************
 *
 * Function    :  do_extraction
 *
 * Description :  Retrieve a received weather product.
 *
 * Parameters  :  none
 *
 * Returns     :  nothing
 *
 * Note        :  
 *
 ********************************************************************************/

static void do_extraction(void)
{
    int rc = 0;
#if SXM_USE_FIX
    char sPrint1[SXM_FIXED_DISPLAY_BUFFER_SIZE];
    char sPrint2[SXM_FIXED_DISPLAY_BUFFER_SIZE];
    char sPrint3[SXM_FIXED_DISPLAY_BUFFER_SIZE];
    char sPrint4[SXM_FIXED_DISPLAY_BUFFER_SIZE];
#endif

    //  loop over any unprocessed entries

    while (r_index != w_index)
    {
        if ((rc = sxm_wxagw_extract_product(product_list[r_index], &agw)) != 0)
        {
            break;
        }
        else
        {
            cli_printf("Extracted Product %d", agw.header.id);
#if SXM_USE_FIX
            cli_printf("    for [%s,%s .. %s,%s]",
                       sxm_fix_sprint(sPrint1, agw.header.mbr.ll.lon), sxm_fix_sprint(sPrint2, agw.header.mbr.ll.lat),
                       sxm_fix_sprint(sPrint3, agw.header.mbr.ur.lon), sxm_fix_sprint(sPrint4, agw.header.mbr.ur.lat));
#else
            cli_printf("    for [%f,%f .. %f,%f]",
                       agw.header.mbr.ll.lon, agw.header.mbr.ll.lat,
                       agw.header.mbr.ur.lon, agw.header.mbr.ur.lat);
#endif
            //  process the Product here
            r_index = (r_index+1) & 63;
        }
    }

    if  (rc != 0)
    {
        cli_sdk_error("agw extraction failed", rc);
        r_index = w_index;
    }
}

/*******************************************************************************
 *
 * Function    :  wxagw_main
 *
 * Description :  Main entry point for automotive graphical weather demo.
 *                Starts the weather service, sets up collection of a couple
 *                weather products.  Then waits and checks for received products.
 *
 * Parameters  :  
 *          1  :  argc = count of arguments
 *          2  :  argv = array of arguments
 *
 * Returns     :  0 = success
 *                non-zero value = error during execution of demo
 *
 * Note        :  
 *
 ********************************************************************************/
int wxagw_main(int argc, char *argv[])
{
    int rc;
    int loop = 20;
    int level = 0x0;
    int tot = loop;
    SXMStatus status;

    UNUSED_VAR(argc);
    UNUSED_VAR(argv);

    //  start the SDK
    sxm_sdk_start(port_path, cli_makepath, cli_sxe_log, NULL);

    //  start the SXi and Audio paths
    memset(&a_cbs, 0, sizeof(a_cbs));
    a_cbs.content = hla_content;

    // is audio service already running?
    rc = sxm_audio_status(&status);
    if (status.service != SXM_SERVICE_STOPPED)
    {
        rc = SXM_E_ERROR;
        cli_sdk_error("Error - audio service is already started.  Please restart cli and module.", rc);
        return rc;
    }

    // is the high level audio service already running?
    if ((rc = sxm_audio_start(agw_callback_audio, &a_cbs, 0)) == SXM_E_OK)
    {
#if (!SXM_USE_GEN8)
        rc = (ATU_REQ_SUCCESS == sxm_audio_tune_sid(1,SXI_OVERRIDE_MATURE_ENABLED)) ? SXM_E_OK : SXM_E_ERROR;
#endif
        if (rc == SXM_E_OK)
        {
            rc = sxm_time_set_utc_offset(-5 * MINUTES_IN_HOUR);
        }
    }

    if(rc != SXM_E_OK) {
        cli_sdk_error("audio-start: error", rc);
        return rc;
    }

    //  start the automotive graphical weather service
    if ((rc = sxm_wxagw_start(callback_agw, level)) != 0)
    {
        cli_sdk_error("sxm_wxagw_start", rc);
        return rc;
    }

    setup_agw_collection_request();

    while (loop--)
    {
        //  wait for a minute to get some data
        cli_printf("(%d of %d): Waiting 60 seconds for data...",
                   (tot - loop), tot);
        sxm_sleep(60);
        do_extraction();
    }
    return 0;
}
#endif

