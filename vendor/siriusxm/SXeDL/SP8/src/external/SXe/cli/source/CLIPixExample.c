/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 *
 *   $Workfile:      CLIPixExample.c $
 *   $Author(s):     David Franklin $
 *   $Creation Date: 8/20/2013 $
 *
 *   DESCRIPTION
 *
 *	Test code for Album Art (SXM Pix)	
 ********************************************************************************/
#include <sxm_build.h>

#if SXM_USE_PIX

#include "sxm_pix.h"
#include "sxm_sdk_cli.h"
#include "CLIPixInternal.h"
#include "CLIImageInternal.h"

/* this is the directory images will be extracted to, this may be modified by the user to suit your needs */
#define dirString "D:\\Projects\\SXe\\pix_test\\"

static int audioServiceHasTime;

static ushort currentSID;
static uint currentPID;
static int flagNewSongFound = FALSE;

#if !defined(SXM_USE_SMS)
static SXMAudioCallbacks acbs;

// hla async tune monitoring variables
static SXMSem_t tune_sem = SXM_PAL_SEM_INVALID;
static BOOL tune_in_progress = FALSE;
static ATU_CALLBACK_TYPE tune_op_status = ATU_OPERATION_SUCCESS;
#endif


#if !defined(SXM_USE_SMS)
/*******************************************************************************
 *
 * Function    :  pix_callback_time
 *
 * Description :  This routine is called when there is a time state change.
 *
 * Parameters  :
 *          1  :  type = Item passed to the callback function.	
 *			2  :  param = Item passed to the callback function.
 *
 * Returns     :  Nothing
 *
 * Note		   :  The flag audioServiceHasTime is set to 1 to signal the main function
 *				  that system time has been acquired. This function is just part of the
 *				  example code and is not needed to run the Pix service.
 *
 ********************************************************************************/
static void pix_callback_time(int type, int param) {

    UNUSED_VAR(type);

    if (param & SXM_AUDIO_RADIO_TIME) {
        audioServiceHasTime = 1;
    }
}

/*******************************************************************************
 *
 * Function    :  pix_callback_audio
 *
 * Description :  This routine is called whenever there is a audio state change, or module error.
 *
 * Parameters  :
 *          1  :  type = Item passed to the callback function.	
 *			2  :  param = Item passed to the callback function.
 *
 * Returns     :  Nothing
 *
 * Note		   :  This function is just part of the example code and is not needed to run the Pix service.
 *
 ********************************************************************************/
static void pix_callback_audio(int type, int param) {
    cli_printf("Audio service callback. Type %d. Parameter %d", type, param);
}

/*******************************************************************************
 *
 * Function    :  pix_callback_content
 *
 * Description :  This routine is called whenever a new HLA event appears.
 *
 * Parameters  :
 *          1  :  type = Item passed to the callback function.
 *          2  :  param = Item passed to the callback function.
 *
 * Returns     :  Nothing
 *
 ********************************************************************************/
static void pix_callback_content(int type, int param) {
#if (!SXM_USE_GEN8)
    hla_content(type, param);
    if (type == SXM_AUDIO_CALLBACK_AUDIO_TUNE)
    {
        if (tune_in_progress)
        {
            if (ATU_OPERATION_SUCCESS == GET_ATU_CALLBACK_TYPE(param))
            {
                tune_in_progress = FALSE;
                tune_op_status = ATU_OPERATION_SUCCESS;
                sxm_sem_post(&tune_sem);
            }
            else if (ATU_OPERATION_FAIL == GET_ATU_CALLBACK_TYPE(param))
            {
                tune_in_progress = FALSE;
                tune_op_status = ATU_OPERATION_FAIL;
                sxm_sem_post(&tune_sem);
            }
        }
    }
    else if (type == SXM_AUDIO_CALLBACK_CURRENT)
    {
        SXMAudioContentObject content;
        memset(&content, 0, sizeof(content));
        sxm_audio_extract_content(currentSID, &content);
        currentPID = content.pad.pid;
        cli_printf("PAD Data. SID = %d. PID = %d\n Artist = %s \n Song = %s", currentSID, currentPID, content.pad.artistb, content.pad.songb);
        /* this is a very simple example of notifying another function that labels have changed and a new image should
           be extracted */
        flagNewSongFound = TRUE;
    }
#else
    UNUSED_VAR(type);
    UNUSED_VAR(param);
#endif
}

#endif

/*******************************************************************************
 *
 * Function    :  callback_pix
 *
 * Description :  This routine is called whenever the status of the Pix service changes.
 *
 * Parameters  :
 *          1  :  type = Item passed to the callback function.	
 *			2  :  param = Item passed to the callback function.
 *
 * Returns     :  Nothing
 *
 * Note		   :  This function is an example of the callback function required as
 *				  part of the Pix start procedure. In this case is simply prints
 *				  the new status information. It can also be used to signal an 
 *				  error handler, user warning, etc.
 *
 ********************************************************************************/
static void callback_pix(int type, int param) {
    cli_printf("Pix service callback. Type %d. Parameter %d", type, param);
}

/*******************************************************************************
 *
 * Function	   :  pix_request_complete											
 * 																		
 * Description :  This function is a test callback function for a pix		
 *				  request. When a request is successful this function will be called	
 *				  and we can test or simulate possible Host actions here.				
 *																		
 * Parameters  :															
 *			 1 :  sid = ushort indicating which SID has been acted upon.							
 *			 2 :  pid = uint indicating which PID has been acted upon.				
 * 	
 * Returns     :  Nothing
 *
 * Note		   :  This function is an example of the callback function required as
 *				  part of the Pix request procedure. In this case is simply prints
 *				  the new status information. It can also be used to signal an 
 *				  error handler, user warning, etc.
 *
 ********************************************************************************/
static void pix_request_complete(ushort sid, uint pid) {
 
    cli_printf("Pix collection updated, SID = %i, PID = %i", sid, pid);
}

/*******************************************************************************
 *
 * Function	   :  cli_pix_tune_sid											
 * 																		
 * Description :  This function attempts to tune the radio to the given SID.				
 *																		
 * Parameters  :															
 *			 1 :  sid = SID (channel) to tune.							
 * 	
 * Returns     :  Result of tuning. 
 *				  SXM_E_OK = channel tuned successfully.
 *				  Other codes will indicate an error indicating the reason for failure.
 *
 * Note		   :  This is a simple demonstration of how to notify the pix module when the 
 *				  channel changes. This function tunes an audio channel. If the channel fails 
 *				  to tune then an error is returned. If the channel tuned successfully, then 
 *				  the pix module is updated with the new SID. 
 *
 ********************************************************************************/
static int cli_pix_tune_sid(ushort sid) {
    int rc = SXM_E_OK;
    SXMStatus status;

    switch(rc) {
    default:
#if (!SXM_USE_GEN8)
        /* first try to tune the new channel */
        rc = sxm_audio_tune_sid(sid, SXI_OVERRIDE_MATURE_ENABLED) == ATU_REQ_SUCCESS ? SXM_E_OK : SXM_E_ERROR;
#endif
        if  (rc == SXM_E_OK) {
            tune_in_progress = TRUE;
        }
        else {
            cli_sdk_error("sxm_audio_tune_sid", rc);
            break;
        }

        /* wait for the channel is tuned well then update the pix module with the new SID */
        sxm_sem_wait(&tune_sem);

        if (SXM_E_OK == sxm_pix_status(&status) && SXM_SERVICE_OK == status.service) {
            if (ATU_OPERATION_SUCCESS == tune_op_status) {
                if ((rc = sxm_pix_set_current_sid(sid)) != SXM_E_OK) {
                    cli_sdk_error("sxm_pix_set_current_sid", rc);
                }
            } else {
                rc = SXM_E_ERROR;
                cli_printf("tune operation failure");
            }
        }
    }

    return rc;
}

/*******************************************************************************
 *
 * Function	   :  cli_pix_extract_image											
 * 																		
 * Description :  This function attempts to extract a Pix image.				
 *																		
 * Parameters  :															
 *			 1 :  sid = SID (channel) for the image.	
 *			 2 :  pid = PID (program ID) for the image.
 * 	
 * Returns     :  Nothing.
 *
 * Note		   :  This function shows how to extract an image. In this example, the
 *				  extracted image is written to a file for viewing. Actual devices 
 *				  would send the image to the display.
 *
 ********************************************************************************/
static void cli_pix_extract_image(ushort sid, uint pid) {
    SXMPixImage pic;
    int rc;

    /* an image was received so we want to extract that image */
    if ((rc = sxm_pix_extract_image(sid, pid, &pic)) == SXM_E_OK) {
        char fName[50];
        /* once extracted, we may want to display the image, in this example we are saving the 
           extracted image as a JPEG file for easy viewing */
        sxm_snprintf(&fName[0], sizeof(fName), "%simage.jpg", &dirString[0]);
        cli_image_show(&pic.img);
        rc = cli_image_write(fName, &pic.img);
        if (rc != SXM_E_OK) {
            cli_sdk_error("Failed to write image", rc);
        }
        else {
            cli_printf("Image has been saved to %s", &fName[0]);
        }
    }
}

/*******************************************************************************
 *
 * Function	   :  cli_pix_update_smart_favorite_list											
 * 																		
 * Description :  This function attempts to update the list of Smart Favorite SIDs.				
 *																		
 * Parameters  :															
 *			 1 :  favList = Pointer to an array of Smart Favorite SIDs.							
 * 	
 * Returns     :  Nothing.
 *
 * Note		   :  This is a simple demonstration of how to notify the pix module when the 
 *				  Smart Favorites list changes. This assumes Smart Favorites are stored
 *				  as an array. This function notifies the SXe Audio module of the new list
 *				  (assuming a size of 20 Smart Favorites, the current maximum that is
 *				  supported). If that was successful then the pix module is notified.
 *
 ********************************************************************************/
static void cli_pix_update_smart_favorite_list(ushort *favList) {
    int rc;

    /* first try to update the list with the audio module */
    if ((rc = sxm_audio_set_smart_favorite(20, favList)) != SXM_E_OK) {
        cli_sdk_error("sxm_sxi_chan_attrib_list", rc);
    }
    else {
        /* if the audio module updated, then update the pix list as well */
        if ((rc = sxm_pix_update_smart_fav_list(favList)) != SXM_E_OK) {
            cli_sdk_error("sxm_pix_update_smart_fav_list", rc);
        }
    }
}

/*******************************************************************************
 *
 * Function	   :  cli_pix_demo_main											
 * 																		
 * Description :  This function is the main demonstration function				
 *																		
 * Parameters  :															
 *			 1 :  argc = Number of arguements being passed to the function.			
 *			 2 :  argv = List of command options to control what SIDs will generate a callback request.
 * 	
 * Returns     :  Indication of the demonstration completing, either successfully or due to an error.
 *
 * Note		   :  This function is the main demonstration function. It serves as a simple example
 *				  of how to start and use the Pix module. First it checks for any options that
 *				  may be requested for the demonstration. Then some basic startup routines 
 *				  are executed. Once this is complete and the basic radio is running then 
 *				  the Pix module is started. A channel is tuned and monitored. When a new
 *				  song starts (i.e. a label change is detected) then an image is extracted.
 *
 ********************************************************************************/
int cli_pix_demo_main(int argc, char *argv[]) {
    int rc;
    int tryCount;
    int argNum;
    int durationSec;
    int debugLevel;
    int demoTimer;
    int demoCount;
    int debugNumCh = 20;
    /* this serves as a list of channels to test and as a sample Smart Favorite list */
    ushort sampleFavList[20] = {40, 45, 41, 49, 70, 74, 4, 5, 6, 7, 8, 9, 20, 25, 63, 73, 54, 17, 92, 34};
    SXMStatus status;
    SXMAudioContentObject content;
    byte requestFilter;
    char sDemoTime[32];
    char sDebugLevel[32];
    char sDebugNumCh[32];

    /* initialize following to defaults in case they are not specified in the command */
    requestFilter = SXM_PIX_REQUEST_FILTER_ALL;
    durationSec = 60;
    debugLevel = 0;

    /* get any command line arguments the user may have added when starting the demonstration */
    for (argNum = 0; argNum < argc; argNum++) {
        /* if the "r_all" option is chosen then set request filter to all */
        if (strcmp(argv[argNum], "r_all") == 0) {
            requestFilter = SXM_PIX_REQUEST_FILTER_ALL;
        }
        /* if the "r_curr" option is chosen then set request filter to Current SID only */
        else if (strcmp(argv[argNum], "r_curr") == 0) {
            requestFilter = SXM_PIX_REQUEST_FILTER_CURRENT;
        }
        /* if the "r_sf" option is chosen then set request filter to Current SID and Smart Favorites only */
        else if (strcmp(argv[argNum], "r_sf") == 0) {
            requestFilter = SXM_PIX_REQUEST_FILTER_CURRENT_AND_SMART_FAV;
        }
        /* length of the demo in minutes/channel can be altered with the "l" option, time is in minutes, here we convert to seconds */
        else if (argv[argNum][0] == 'l') {
            strncpy(sDemoTime, argv[argNum] + 1, sizeof(sDemoTime)-1);
            sDemoTime[sizeof(sDemoTime)-1] = '\0';
            durationSec = atoi(sDemoTime);
            if (durationSec >= 1) {
                durationSec = durationSec * 60;
            }
        }
        /* number of channels to run through can be altered with the "c" option */
        else if (argv[argNum][0] == 'c') {
            strncpy(sDebugNumCh, argv[argNum] + 1, sizeof(sDebugNumCh)-1);
            sDebugNumCh[sizeof(sDebugNumCh)-1] = '\0';
            debugNumCh = atoi(sDebugNumCh);
            if ((debugNumCh < 1) || (debugNumCh > 20)) {
                rc = SXM_E_ERROR;
                cli_sdk_error("Invalid Number of Channels (range is 1 - 20)", rc);
                return rc;
            }
        }
        /* debug level option can be altered with the "d" option */
        else if (argv[argNum][0] == 'd') {
            strncpy(sDebugLevel, argv[argNum] + 1, sizeof(sDebugLevel)-1);
            sDebugLevel[sizeof(sDebugLevel)-1] = '\0';
            debugLevel = atoi(sDebugLevel);
        }
    }

   cli_printf("Demo begin.");

    /*  start the SDK */
    sxm_sdk_start(port_path, cli_makepath, cli_sxe_log, NULL);

 #if !defined(SXM_USE_SMS)
    // is audio service already running?
    rc = sxm_audio_status(&status);
    if (status.service != SXM_SERVICE_STOPPED)
    {
        rc = SXM_E_ERROR;
        cli_sdk_error("Error - audio service is already started.  Please restart cli and module.", rc);
        return rc;
    }

    /* start the SXi and Audio paths */
    memset(&acbs, 0, sizeof(acbs));
    // We will synchronize our start up with broadcast time.  Set interest in time updates.
    acbs.radio = pix_callback_time;
    acbs.content = pix_callback_content;

    if((rc = sxm_audio_start(pix_callback_audio, &acbs, 0)) == SXM_E_OK) {
        rc = cli_pix_tune_sid(1);
        if (rc == SXM_E_OK) {
            rc = sxm_time_set_utc_offset(-5 * MINUTES_IN_HOUR);
        }
    }
        
    if(rc != SXM_E_OK) {
        cli_sdk_error("audio-start", rc);
        return rc;
    }

    currentSID = 1;
#endif

    /* start the Pix service, this is mandatory to run the service */
    if ((rc = sxm_pix_start(callback_pix, debugLevel)) != 0) {
        cli_sdk_error("sxm_pix_start", rc);
    }
    /* Wait for the ok state. In this case we are polling the pix service status until the service has started, callback_pix
       could also inform us that the service has started */
    tryCount = 60;
    while(tryCount) {
        rc = sxm_pix_status(&status);
        if(rc == SXM_SERVICE_OK)
            break;

        cli_printf("Waiting for pix service... status.service=%d status.substate=%d", status.service, status.substate);
        sxm_sleep(1);
        tryCount--;
    }

    /* setup a callback function to be notified when a request has been completed */
    if ((rc = sxm_pix_request(pix_request_complete,  requestFilter)) != 0) {
        cli_sdk_error("sxm_pix_request", rc);
    }

    /* this loop is represents the main program loop, it is not needed to run pix, just part of the example code */
    for (demoCount = 0; demoCount < debugNumCh; demoCount++) {
        /* now that the service is up and running successfully, let's tune a channel for demo purposes */
        cli_pix_tune_sid(sampleFavList[demoCount]);
        /* get the channel information */
        memset(&content, 0, sizeof(content));
        sxm_audio_extract_content(sampleFavList[demoCount], &content);
        currentSID = sampleFavList[demoCount];
#if (!SXM_USE_GEN8)        
        currentPID = content.pad.pid;
        cli_printf("Channel Name: %s", content.channel.channel.namel);
        cli_printf("PAD Data. SID = %d. PID = %d\n Artist = %s \n Song = %s", currentSID, currentPID, content.pad.artistb, content.pad.songb);
#endif
        /* since we just tuned a new channel, this would be a good time to extract an image */
        cli_printf("Extracting Image");
        cli_pix_extract_image(currentSID, currentPID);
        flagNewSongFound = FALSE;

        /* for this example lets assume the Smart Favorite list was updated, the pix Smart Favorite list must also be updated */
        cli_pix_update_smart_favorite_list(sampleFavList);

        /* lets wait for a new song on this channel, when a new label is received we will extract the new image */
        demoTimer = durationSec;
        while (demoTimer != 0) {
            sxm_sleep(1);
            if (flagNewSongFound == TRUE) {
                cli_printf("Extracting Image");
                cli_pix_extract_image(currentSID, currentPID);
                flagNewSongFound = FALSE;
            }
            demoTimer--;
        }
    }
    cli_printf("Stopping Pix");
    /* finish up the demo */
    rc = sxm_pix_stop();
    if(rc != SXM_E_OK) {
        cli_sdk_error("sxm_pix_stop", rc);
        return rc;
    }

#if !defined(SXM_USE_SMS)
    cli_printf("Stopping Audio");
#if (!SXM_USE_GEN8) 
    rc = sxm_audio_stop(SXI_PWR_MODE_DOWN);
#endif
    if(rc != SXM_E_OK) {
        cli_sdk_error("sxm_audio_stop", rc);
        return rc;
    }
#endif
    
    cli_printf("Demo complete.");
    return 0;

}

/******************************************************************************************
 Pix Restore Defaults Example Code
******************************************************************************************/

/*********************************************************************************
 * This function deletes all files in the given directory. Pix uses files in 
 * multiple directories. To restore defaults, the current files in each of these
 * directories must be deleted.
 *
 * \param[in]   dir      'F' - Delete all files in the folder containing 
 *                             channel default images.
 *                       'W' - Delete the default image database.
 *
 * \retval      SXM_E_OK    All files deleted.
 * \retval      SXM_E_ERROR An error occurred while trying to delete files. The 
 *                          operation did not complete successfully.
 *
 * \note        Files to be deleted cannot be Read-Only or this operation will fail.
 *
 **********************************************************************************/
static int pix_delete(char *dir) {
    int rc = SXM_E_OK;
    char directory[MAX_FILENAME_SIZE];

    /* pix has two areas to delete, determine which to use */
    if (*dir == 'F') {
        cli_makepath(directory, MAX_FILENAME_SIZE, 'F', "pix", "");
    }
    else if (*dir == 'W') {
        cli_makepath(directory, MAX_FILENAME_SIZE, 'W', "pix", "");
    }
    /* if an invalid input is received then set the directory to NULL */
    else {
        strncpy(directory, "\0", MAX_FILENAME_SIZE);
    }

    rc = (sxm_rmdir(directory, SXM_PAL_RMDIR_F_RECURSIVE) == 0) ? SXM_E_OK : SXM_E_ERROR;
    return rc;
}

/*********************************************************************************
 * This function copies all files from the given default directory to the given 
 * target directory. Pix uses files in multiple directories. To restore defaults, 
 * the files in each of these default directories must be copied to the target.
 *
 * \param[in]   dir      'F' - Copy all files in the folder containing 
 *                             channel default images.
 *                       'W' - Copy the default image database.
 *
 * \retval      SXM_E_OK    All files copied.
 * \retval      SXM_E_ERROR An error occurred while trying to copy files. The 
 *                          operation did not complete successfully.
 *
 * \note        Old files must be deleted from the target directory before this
 *              operation can be performed.
 *
 **********************************************************************************/
static int pix_copy_default(char *dir) {
    int rc = SXM_E_OK;
    char fromDirectory[MAX_FILENAME_SIZE];
    char toDirectory[MAX_FILENAME_SIZE];

    /* pix has two areas to copy, determine which to use */
    if (*dir == 'F') {
        cli_makepath(toDirectory, MAX_FILENAME_SIZE, 'F', "pix", "");
        cli_baseline_makepath(fromDirectory, MAX_FILENAME_SIZE, 'F', "pix", "");
    }
    else if (*dir == 'W') {
        cli_makepath(toDirectory, MAX_FILENAME_SIZE, 'W', "pix", "");
        cli_baseline_makepath(fromDirectory, MAX_FILENAME_SIZE, 'W', "pix", "");
    }
    /* if an invalid input is received then set the directory to NULL */
    else {
        strncpy(fromDirectory, "\0", MAX_FILENAME_SIZE);
        strncpy(toDirectory, "\0", MAX_FILENAME_SIZE);
    }

    rc = copydir(toDirectory, fromDirectory);
    return rc;
}

/*********************************************************************************
 * This function performs the needed steps to restore defaults settings for the 
 * Pix service. First, all existing files are deleted, then the files with
 * original default settings are copied in place of the deleted items.
 *
 * \retval      SXM_E_OK    Default settings restored.
 * \retval      SXM_E_ERROR An error occurred while trying to restore. The 
 *                          operation did not complete successfully.
 *
 **********************************************************************************/
int sxm_pix_restore_default_example(void) {
    int rc = SXM_E_OK;

    switch(rc) {
    default:
        cli_printf("Step 1: Remove current images.");
        rc = pix_delete("F");
        if (rc != SXM_E_OK) {
            break;
        }

        cli_printf("Step 2: Restore default images.");
        rc = pix_copy_default("F");
        if (rc != SXM_E_OK) {
            break;
        }

        cli_printf("Step 3: Remove current DB.");
        rc = pix_delete("W");
        if (rc != SXM_E_OK) {
            break;
        }

        cli_printf("Step 4: Restore default DB.");
        rc = pix_copy_default("W");
        if (rc != SXM_E_OK) {
            break;
        }

    }
    return rc;
}


#endif /* SXM_USE_PIX */

