/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 *
 *   $Workfile:      CLIPromo.c $
 *   $Author(s):     David Franklin $
 *   $Creation Date: 10/11/2016 $
 *
 *   DESCRIPTION
 *
 *
 *  Test code for Promo Pass

 ********************************************************************************/
#include <sxm_build.h>
#if SXM_USE_PROMO
#include <sxm_promo.h>
#include <sxm_sdk_cli.h>

/* internal test items */
//#define _DEBUG_SXM

#if _DEBUG_SXM
extern UINT32 sxm_promo_extract_cache_size(void);
extern INT32 sxm_promo_extract_list_item(UINT32 entryNumber, SXMPromoPack *ret);
#endif

/************************************************************************
* Name: callback_promo
* 
* Description : This function is a test callback function for a promo
*               start. It is called when there is a status update, such
*               as when the startup completes.
*
* Parameters  :
*           1 : type - int indicating the type of message, such as error or status.
*           2 : param - int containing a parameter that may be passed to the callback.
* 
************************************************************************/
static void callback_promo(int type, int param) {
    cli_print_status("Promo", type, param);
}

/************************************************************************
* Name: promo_request_complete
* 
* Description : This function is a test callback function for a PromoPass
*               request. When a request is successful this function will be called
*               and we can test or simulate possible Host actions here.
*
* Parameters  :
*           1 : reqPromoKey - ushort indicating which PromoPack has a data update.
*           2 : usercx - pointer to user-defined memory.
* 
************************************************************************/
static void promo_request_complete(ushort reqPromoKey, void *usercx) {

    UNUSED_VAR(usercx);

    cli_printf("Promo collection updated, Promo Key = %i", reqPromoKey);
}


static Value *help_command(CliParserDesc, int);

/************************************************************************
* Name: promo_debug_command
* 
* Description : This function sets the debug level for the promo service.
*
* Parameters  :
*           1 : si - int
* 
************************************************************************/
static Value *promo_debug_command(CliParserDesc parserDesc, int si) {
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_promo_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_promo_set_debug", rc);

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: promo_print_data
* 
* Description : This function displays data in a given PromoPack. If there
* is an associated image it is saved as the file name provided in the function.
*
* Parameters  :
*           1 : pPromoPack - SXMPromoPack - Item to display.
* 
************************************************************************/
static void promo_print_data(SXMPromoPack *pPromoPack) {
    SXM_FILE *fp;
    char fileName[] = "D:\\Projects\\SXM17\\test\\extract_promo_image.jpg";

    cli_printf("PromoKey:  %d", pPromoPack->promoKey);
    cli_printf("Expires:   %d", pPromoPack->expires);
    cli_printf("Text 1:    %s", pPromoPack->text1);
    cli_printf("Text 2:    %s", pPromoPack->text2);
    cli_printf("Text 3:    %s", pPromoPack->text3);
    if ((pPromoPack->valid & (1 << SXM_PROMO_LIVE_FLAG)) != 0) {
        cli_printf("Live:  %d", pPromoPack->live);
    }
    if ((pPromoPack->valid & (1 << SXM_PROMO_DISPLAY_FLAG)) != 0) {
        cli_printf("Live:  %d", pPromoPack->display);
    }
    if ((pPromoPack->valid & (1 << SXM_PROMO_START_FLAG)) != 0) {
        cli_printf("Live:  %d", pPromoPack->start);
    }
    cli_printf("Code:      %d", pPromoPack->code);
    if ((pPromoPack->valid & (1 << SXM_PROMO_PROMOCODE_FLAG)) != 0) {
        cli_printf("PromoCode: %d", pPromoPack->promoCode);
    }
    if ((pPromoPack->valid & (1 << SXM_PROMO_WSID_FLAG)) != 0) {
        cli_printf("WSID:      %d", pPromoPack->wsid);
    }
    if ((pPromoPack->valid & (1 << SXM_PROMO_IPREF_FLAG)) != 0) {
        cli_printf("IPRef:     %d", pPromoPack->ipref);
    }
    if ((pPromoPack->valid & (1 << SXM_PROMO_EVENTID_FLAG)) != 0) {
        cli_printf("EventID:   %d", pPromoPack->eventID);
    }
    if ((pPromoPack->valid & (1 << SXM_PROMO_AOD_REF_FLAG)) != 0) {
        cli_printf("AODRef:    %d", pPromoPack->aodRef);
    }
    if (pPromoPack->pImage != NULL) {
        cli_printf("Image Found, size = %d", pPromoPack->imageSize);
        fp=sxm_fopen(fileName, "wb");
        if (fp != NULL)
        {
            sxm_fwrite(pPromoPack->pImage, pPromoPack->imageSize, 1, fp);
            cli_printf("Image extracted to %s\n", fileName);
            sxm_fclose(fp);
        }
    }
}

/************************************************************************
* Name: promo_start_command
* 
* Description: This function starts the promo service and reports an
* error if the service fails.
*
* Parameters:
* si - int
* 
************************************************************************/
static Value *promo_start_command(CliParserDesc parserDesc, int si) {
    int rc;
    int level = 0;

    cli_parser_get_debug_level(parserDesc, si, &level);

    if ((rc = sxm_promo_start(callback_promo, level)) != SXM_E_OK) {
        cli_sdk_error("sxm_promo_start", rc);
    }
    else {
        cli_stoplist_push(sxm_promo_stop);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: promo_status_command
* 
* Description: This function retrieves the current status of the promo
* service and displays it on the debug interface.
*
* Parameters:
* si - int
* 
* Returns:
* Value showing the status of the service.
*
************************************************************************/
static Value *promo_status_command(CliParserDesc parserDesc, int si) {

    SXMStatus status;
    int rc = sxm_promo_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_promo_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: promo_stop_command
* 
* Description: This function stops the promo service.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the stop command.
*
************************************************************************/
static Value *promo_stop_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_promo_stop()) != SXM_E_OK)
        cli_sdk_error("sxm_promo_stop", rc);
    else
        cli_stoplist_remove(sxm_promo_stop);

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: promo_request_command
*
* Description: This function starts the promo service requests. This 
* starts the process of collecting images for the service.
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *promo_request_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    void (*callback)(ushort, void *);
    ptr usercx;
    int data = 0x55AA;

    UNUSED_VAR(si);

    /* initialize user pointer to something */
    usercx = &data;
    /* setup a callback function to be notified when a request has been completed */
    callback = &promo_request_complete;
    /* start requests */
    if ((rc = sxm_promo_request(callback, usercx)) != 0) {
        cli_sdk_error("sxm_promo_request", rc);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: promo_extract_command
* 
* Description: This function starts a promo extraction.
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the extract command.
*
************************************************************************/
static Value *promo_extract_command(CliParserDesc parserDesc, int si) {
    int rc;
    int promoKey;
    SXMPromoPack promoPack;
    UINT8 *imageMem = NULL;
    UINT16 imageSize;

    ARG_INT(0, promo, promoKey);

    /* the user must point to a sufficient memory block to hold the image */
    if  ((rc = sxm_promo_extract_image_length((UINT16)promoKey, &imageSize)) == SXM_E_OK) {
        imageMem = (UINT8 *)sxe_malloc(imageSize);
    }
    /* if there is an image then set pointer to memory to hold the image in */
    if (imageMem != NULL) {
        promoPack.pImage = imageMem;
    }
    /* extract Promo Pack, display if no errors were encountered */
    if  ((rc = sxm_promo_extract((UINT16)promoKey, &promoPack)) == SXM_E_OK) {
        promo_print_data(&promoPack);
    }
    else {
        cli_printf("PromoPack Extract Error: %d", rc);
    }
    /* when done, clean up memory that is no longer needed */
    if (imageMem != NULL) {
        sxe_free(imageMem);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: promo_extract_image_size
* 
* Description: This function extracts the size of the associated Promo 
* Pack image, if an image exists.
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the extract command.
*
************************************************************************/
static Value *promo_extract_image_length(CliParserDesc parserDesc, int si) {
    int rc;
    int promoKey;
    UINT16 imageSize;

    ARG_INT(0, promo, promoKey);

    if  ((rc = sxm_promo_extract_image_length((UINT16)promoKey, &imageSize)) == SXM_E_OK) {
        cli_printf("Image size = %d", imageSize);
    }
    else {
        cli_printf("PromoPack Extract Image Size Error: %d", rc);
    }
 /*   extract_index++;*/
    CLI_RET_INT(rc);
}
#ifdef _DEBUG_SXM
/************************************************************************
* Name: promo_test_command
* 
* Description: This function is used for running tests.
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the extract command.
*
************************************************************************/
static Value *promo_test_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    sxm_promo_test();

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: promo_traverse_cache_command
* 
* Description: Print all items in the PromoPack cache.
*
* Parameters:
* 
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *promo_traverse_cache_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    UINT32 cacheSize;
    UINT32 count;
    SXMPromoPack promoPackData;
    UINT8 image[SXM_PROMO_MAX_IMAGE_SIZE];

    UNUSED_VAR(si);

    promoPackData.pImage = &image[0];

    cacheSize = sxm_promo_extract_cache_size();
    if (cacheSize == (UINT32)0) {
        cli_printf("Promo Pack cache is empty");
    }
    else {
        cli_printf("------------ PromoPack Cache ------------");

        for (count = 0; count < cacheSize; count++) {
            cli_printf("        Entry #%d", count + 1);
            sxm_promo_extract_list_item(count, &promoPackData);

            promo_print_data(&promoPackData);
        }
    }

    CLI_RET_INT(rc);
}
#endif



static Prefix commands[] = {
    {"debug", promo_debug_command, "[debug]. change the debug level on the promo module"},
    {"help", help_command, "print this text"},
    {"start", promo_start_command, "[debug].  start the promo service"},
    {"status", promo_status_command, "show the status of the promo module"},
    {"request", promo_request_command, "start a promo request"},
    {"extract", promo_extract_command, "start a promo extraction"},
    {"extract_il", promo_extract_image_length, "start a promo image length extraction"},
    {"stop", promo_stop_command, "stop the promo service"},
#ifdef _DEBUG_SXM
    {"test", promo_test_command, "execute a test for the promo service"},
    {"list", promo_traverse_cache_command, "list all the PromoPacks saved"},
#endif
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_promo_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "promo", si, commands);
}
#endif
