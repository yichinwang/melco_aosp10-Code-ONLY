/************************************************************************
 *									*
 *            CLI SXI							*
 *            =======							*
 *									*
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *									*
 *    Low-level debugging interface to SXi commands			*
 *									*
 ************************************************************************/
#include <sxm_build.h>

#if (!SXM_USE_GEN8)

#if SXM_USE_SXI
#include <sxm_sdk_cli.h>
#include <sxm_sxi.h>
#include <sxi/sxm_sxi_internal.h>
#include <util/sxm_time_internal.h>

static Value *help_command(CliParserDesc, int);


static Value *sxi_browse_command(CliParserDesc parserDesc, int si) {
    int type, id, cat, over, rc;

    ARG_INT(0, browse, type);
    ARG_INT(1, browse, id);
    ARG_INT(2, browse, cat);
    ARG_INT(3, browse, over);

    if ((rc = sxm_sxi_chan_browse(type, id, cat, over)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_chan_browse", rc);
    CLI_RET_INT(rc);
}

static Value *sxi_chattr_cfg_command(CliParserDesc parserDesc, int si) {
    int type;
    Array *sids;
    int rc;

    ARG_INT(0, chattr_cfg, type);
    ARG_ARRAY(1, chattr_cfg, sids);

    if  (sids->size != 4 || sids->count != 12) {
        cli_parser_error("chattr_cfg: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((rc = sxm_sxi_chan_attrib_cfg(type, sids->array.i)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_chan_attrib_cfg", rc);

    CLI_RET_INT(rc);
}

static Value *sxi_chattr_list_command(CliParserDesc parserDesc, int si) {
    int type, count;
    Array *sids;
    int rc;

    ARG_INT(0, chattr_list, type);
    ARG_INT(1, chattr_list, count);
    ARG_ARRAY(2, chattr_list, sids);

    if  (sids->size != 2 || sids->count < count) {
        cli_parser_error("chattr_list: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((rc = sxm_sxi_chan_attrib_list(type, count, sids->array.s)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_chan_attrib_list", rc);

    CLI_RET_INT(rc);
}

static Value *sxi_debug_command(CliParserDesc parserDesc, int si) {
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_sxi_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_sxi_set_debug", rc);

    CLI_RET_INT(rc);
}

static Value *sxi_emon_command(CliParserDesc parserDesc, int si) {
    int selector, type, count, rc;
    Array *monitors;

    ARG_INT(0, emon, selector);
    ARG_INT(1, emon, type);
    ARG_INT(2, emon, count);
    ARG_ARRAY(3, emon, monitors);

    if  (monitors->size != 1 || monitors->count < count) {
        cli_parser_error("emon: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((rc = sxm_sxi_extmon(selector, type, count, monitors->array.s)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_extmon", rc);

    CLI_RET_INT(rc);
}

static Value *sxi_equal_command(CliParserDesc parserDesc, int si) {
    int rc;
    Array *levels;

    ARG_ARRAY(0, equal, levels);

    if  (levels->size != 1 || levels->count != 10) {
        cli_parser_error("equal: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((rc = sxm_sxi_equalizer((INT8 *)levels->array.b)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_equalizer", rc);
    CLI_RET_INT(rc);
}

static Value *sxi_fmon_command(CliParserDesc parserDesc, int si) {
    int type, count, rc;
    Array *features;

    ARG_INT(0, fmon, type);
    ARG_INT(1, fmon, count);
    ARG_ARRAY(2, fmon, features);

    if  (features->size != 1 || features->count < count) {
        cli_parser_error("fmon: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((rc = sxm_sxi_feature_mon(type, count, features->array.b)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_feature_mon", rc);
    CLI_RET_INT(rc);
}

static Value *sxi_ir_command(CliParserDesc parserDesc, int si) {
    int control, offset, id, rc;

    ARG_INT(0, ir, control);
    ARG_INT(1, ir, offset);
    ARG_INT(2, ir, id);

    if ((rc = sxm_sxi_ir_playback_control(control, offset, id)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_ir_playback_control", rc);
    CLI_RET_INT(rc);
}

static Value *sxi_bulletin_mon_command(CliParserDesc parserDesc, int si) {
    
    int type, count;
    Array *list;
    int rc;

    ARG_INT(0, bulmon, type);
    ARG_INT(1, bulmon, count);
    ARG_ARRAY(2, bulmon, list);

    if  ((count != 0) && (list->size != 2 || list->count < count)) {
        cli_parser_error("bulmon: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((rc = sxm_sxi_bulletin_mon(type, count, list->array.s)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_bulletin_mon", rc);

    CLI_RET_INT(rc);
}

static Value *sxm_i2s_frame_len_command(CliParserDesc parserDesc, int si) {
    int rate_val, rc = SXM_E_OK;

    ARG_INT(0, rate, rate_val);

    switch (rate_val)
    {
        case 16 /* bits */: rate_val = SXM_SXI_I2S_FRAME_16BIT; break;
        case 24 /* bits */: rate_val = SXM_SXI_I2S_FRAME_24BIT; break;
        case 32 /* bits */: rate_val = SXM_SXI_I2S_FRAME_32BIT; break;
        default: rc = SXM_E_INVAL;
    }
    if (rc == SXM_E_OK)
        rc = sxm_sxi_i2s_set_frame_len(rate_val);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_sxi_i2s_set_frame_len", rc);
    CLI_RET_INT(rc);
}

static Value *sxi_mute_command(CliParserDesc parserDesc, int si) {
    int level, rc;

    ARG_INT(0, mute, level);

    if ((rc = sxm_sxi_mute(level)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_mute", rc);
    CLI_RET_INT(rc);
}

static Value *sxi_package_command(CliParserDesc parserDesc, int si) {
    int option, index, rc;

    ARG_INT(0, package, option);
    ARG_INT(1, package, index);
    
    if ((rc = sxm_sxi_package(option, index)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_package", rc);
    CLI_RET_INT(rc);
}

static Value *sxi_ping_command(CliParserDesc parserDesc, int si) {
    int rc;
    SXMTimeSpec ts1, ts2;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);
    /* clean up the time keepers */
    memset(&ts1, 0, sizeof(ts1));
    ts2 = ts1;
    /* track the execution time */
    sxm_clock_gettime(SXM_PAL_CLOCK_MONO, &ts1);
    rc = sxm_sxi_ping();
    sxm_clock_gettime(SXM_PAL_CLOCK_MONO, &ts2);
    if (rc == SXM_E_OK) {
        const SXMTime_t ts_diff = sxm_time_get_absolute_time_diff(&ts2, &ts1);
        cli_printf("Command issued correctly, response received in %u ms", (uint)ts_diff);
    }
    else if (rc == SXM_E_TIMEOUT) {
        const SXMTime_t ts_diff = sxm_time_get_absolute_time_diff(&ts2, &ts1);
        cli_printf("Timeout occurred, spent %u ms waiting for it", (uint)ts_diff);
    }
    else {
        cli_sdk_error("Failed to send the ping", rc);
    }
    CLI_RET_INT(rc);
}

static Value *sxi_power_command(CliParserDesc parserDesc, int si) {
    int op = 0, rc;

    cli_parser_get_int(parserDesc, si, &op);
    if ((rc = sxm_sxi_power(op)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_power", rc);
    CLI_RET_INT(rc);
}

static Value *sxi_clean_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_sxi_cfile_clean()) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_cfile_clean", rc);
    CLI_RET_INT(rc);
}

//    {"seek", sxi_seek_command, "id type tmi cnt len val rcnt rtmi. set seek"},

static Value *sxi_seek_command(CliParserDesc parserDesc, int si) {
    int id, type, tmi, monvaluecnt, monvaluelen, reporttmicount;
    int rc;
    Array *monvalue;
    Array *reporttmi;
    int seekcontrol;

    ARG_INT(0, seek, id);
    ARG_INT(1, seek, type);
    ARG_INT(2, seek, tmi);
    ARG_INT(3, seek, monvaluecnt);
    ARG_INT(4, seek, monvaluelen);
    ARG_ARRAY(5, seek, monvalue);
    ARG_INT(6, seek, reporttmicount);
    ARG_ARRAY( 7, seek, reporttmi);
    ARG_INT(0, seek, seekcontrol);

    rc = sxm_sxi_seekmon(id, type, tmi, monvaluecnt,
                         monvaluelen, monvalue->array.b,
                         reporttmicount,
                         reporttmi->array.s,seekcontrol);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_sxi_seekmon", rc);
    }

    CLI_RET_INT(rc);
}

static Value *sxi_select_command(CliParserDesc parserDesc, int si) {
    int feature, playpoint, playseconds, csinclude, csexclude, rc;

    ARG_INT(0, select, feature);
    ARG_INT(1, select, playpoint);
    ARG_INT(2, select, playseconds);
    ARG_INT(3, select, csinclude);
    ARG_INT(4, select, csexclude);

    if ((rc = sxm_sxi_chan_select_cfg(feature, playpoint, playseconds, csinclude, csexclude)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_chan_select_cfg", rc);
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  sxi_tune_start_enable_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *sxi_tune_start_enable_command(CliParserDesc parserDesc, int si) {

    int rc;

    UNUSED_VAR(si);

    /* enable tune start (PlayPoint set to  SXI_ADV_IR_AUTO_SELECT) */
    rc = sxm_sxi_chan_select_cfg(0, SXI_ADV_IR_AUTO_SELECT, PLAY_SEC_DEFAULT,
                                 (SXI_SMT_FAV_INCLUDE | SXI_INC_LIST_INCLUDE),
                                 SXI_EXC_LIST_EXCLUDE);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_sxi_chan_select_cfg", rc);
    else
        cli_printf("tune start is now enabled");

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  sxi_tune_start_disable_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *sxi_tune_start_disable_command(CliParserDesc parserDesc, int si) {

    int rc;

    UNUSED_VAR(si);

    /* disable tune start (PlayPoint set to  SXI_ADV_IR_PLAY_AT_LIVE) */
    rc = sxm_sxi_chan_select_cfg(0, SXI_ADV_IR_PLAY_AT_LIVE, PLAY_SEC_DEFAULT,
                                 (SXI_SMT_FAV_INCLUDE | SXI_INC_LIST_INCLUDE),
                                 SXI_EXC_LIST_EXCLUDE);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_sxi_chan_select_cfg", rc);
    else
        cli_printf("tune start is now disabled");

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  sxi_get_smart_favorite_list_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *sxi_get_smart_favorite_list_command(CliParserDesc parserDesc, int si) {

    int rc, i; 
    SmartFavList smart_fav_list;

    UNUSED_VAR(si);

    /* get the current smart favorite list  */
    if ((rc = sxm_sxi_get_smart_favorite_list(&smart_fav_list)) != SXM_E_OK)
            cli_sdk_error("sxm_sxi_get_smart_favorite_list", rc);
    else {
        cli_printf("smart favorite list count %i ", smart_fav_list.SidCount);

        for(i = 0; i < smart_fav_list.SidCount; i++)
            cli_printf("%i ", smart_fav_list.SidList[i]);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  sxi_smon_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *sxi_smon_command(CliParserDesc parserDesc, int si) {
    int type, count;
    Array *status;
    int rc;

    ARG_INT(0, smon, type);
    ARG_INT(1, smon, count);
    ARG_ARRAY(2, smon, status);

    if  (status->size != 1 || status->count < count) {
        cli_parser_error("smon: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((rc = sxm_sxi_status_mon(type, count, status->array.b)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_status_mon", rc);
    CLI_RET_INT(rc);
}


/*******************************************************************************
 *
 * Function    :  sxi_status_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *sxi_status_command(CliParserDesc parserDesc, int si) {

    SXMStatus status;
    int rc = sxm_sxi_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_sxi_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  sxi_time_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/
 
static Value *sxi_time_command(CliParserDesc parserDesc, int si) {
    int zone, dst, rc;

    ARG_INT(0, time, zone);
    ARG_INT(1, time, dst);

    if ((rc = sxm_sxi_time(zone, dst)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_time", rc);
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  sxi_tone_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *sxi_tone_command(CliParserDesc parserDesc, int si) {
    int bass, treble, rc;

    ARG_INT(0, tone, bass);
    ARG_INT(1, tone, treble);

    if ((rc = sxm_sxi_tone((INT8) bass, (INT8) treble)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_tone", rc);
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  sxi_tonegen_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *sxi_tonegen_command(CliParserDesc parserDesc, int si) {
    int freq, option, volume, rc;

    ARG_INT(0, tonegen, freq);
    ARG_INT(1, tonegen, option);
    ARG_INT(2, tonegen, volume);

    if ((rc = sxm_sxi_tonegen(freq, option, volume)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_tonegen", rc);
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  sxi_tune_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *sxi_tune_command(CliParserDesc parserDesc, int si) {
    int type, id, category, override, route, rc;

    ARG_INT(0, tune, type);
    ARG_INT(1, tune, id);
    ARG_INT(2, tune, category);
    ARG_INT(3, tune, override);
    ARG_INT(4, tune, route);

    if ((rc = sxm_sxi_tune(type, id, category, override, route)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_tune", rc);
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  sxi_usercat_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/
static Value *sxi_usercat_command(CliParserDesc parserDesc, int si) {
    int id, rc;
    char *name;
    Array *sids;

    ARG_INT(0, usercat, id);
    ARG_QSTRING(1, usercat, name);
    ARG_ARRAY(2, usercat, sids);

    if  (sids->size != 4 || sids->count != 12) {
        cli_parser_error("usercat: invalid array");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if ((rc = sxm_sxi_usercat_cfg(id, name, sids->array.i)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_usercat_cfg", rc);
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  sxi_volume_command
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static Value *sxi_volume_command(CliParserDesc parserDesc, int si) {
    int level, rc;

    ARG_INT(0, volume, level);

    if ((rc = sxm_sxi_volume((INT8) level)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_volume", rc);
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  SxiCallback
 *
 * Description :  
 *
 *
 * Parameters  :
 *
 * Returns     :  
 *
 *
 *******************************************************************************/

static void SxiCallback(int type, int param) {
    cli_printf("  SxiCallback -   Type = %d,Param = %d", type,param);
}

static Value *sxi_start_stop_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_ERROR, count;
    UNUSED_VAR(si);

    for (count = 0; count < 10; count++) {
        rc = sxm_sxi_start(&SxiCallback, NULL, 0);
        if(rc != SXM_E_OK) {
            cli_sdk_error("sxm_sxi_start", rc);
            CLI_RET_INT(rc);
        }
        else
            cli_printf("%d - sxi started", count);

        if((rc = sxm_sxi_ping()) != SXM_E_OK) {
            cli_sdk_error("sxm_sxi_ping", rc);
            CLI_RET_INT(rc); 
        }
        else
             cli_printf("%d - ping sent",count);

        if((rc = sxm_sxi_stop()) != SXM_E_OK) {
            cli_sdk_error("sxm_sxi_stop", rc);
            CLI_RET_INT(rc); 
        }
        else
             cli_printf("%d - sxi stopped", count);

        sxm_sleep(3);
    }

    CLI_RET_INT(rc);
}

static Value *sxi_remove_start_stop_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_ERROR, count;
    UNUSED_VAR(si);

    for (count = 0; count < 10; count++) {

        sxm_sxi_cfile_clean();
        rc = sxm_sxi_start(&SxiCallback, NULL, 0);

        if(rc != SXM_E_OK) {
               cli_sdk_error("sxm_sxi_start", rc);
               CLI_RET_INT(rc); 
        }
        else
            cli_printf("%d - sxi started", count);

        if((rc = sxm_sxi_ping()) != SXM_E_OK) {
            cli_sdk_error("sxm_sxi_ping", rc);
            CLI_RET_INT(rc); 
         }
           cli_printf("%d - ping sent",count);


        if((rc = sxm_sxi_stop()) != SXM_E_OK) {
            cli_sdk_error("sxm_sxi_stop", rc);
            CLI_RET_INT(rc); 
        }
        else
             cli_printf("%d - sxi stopped", count);

        sxm_sleep(3);

    }

    sxm_sxi_cfile_clean();

    CLI_RET_INT(rc);
}

static Value *sxi_test0_command(CliParserDesc parserDesc, int si) {
    int rc;
    INT8 band[10] = {-12,-12,-12,-12,-12,-12,-12,-12,-12,-12};

    UNUSED_VAR(si);

    if ((rc = sxm_sxi_equalizer((INT8 *)band)) != SXM_E_OK)
        cli_sdk_error("test0 - sxm_sxi_equalizer", rc);
    CLI_RET_INT(rc);
}


static Value *sxi_test1_command(CliParserDesc parserDesc, int si) {
    int rc;
    const char data[] = "THIS IS A TEST AUDIO PACKET";

    UNUSED_VAR(si);

    rc = sxm_sxi_playback_audio_packet((uint)4, SXI_AUDIO_ENCODER_USAC, SXI_AUDIO_BITRATE_8,
                                       SXI_AUDIO_PLAYBACK_STATUS_LAST_MASK,sizeof(data), (const byte*)data);
    if (rc != SXM_E_OK)
        cli_sdk_error("test1 - sxm_sxi_playback_audio_packet", rc);
    CLI_RET_INT(rc);
}

static Value *sxi_powerdown_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_sxi_power(0)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_power(down)", rc);
    CLI_RET_INT(rc);
}

static Value *sxi_factorydefault_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_sxi_power(1)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_power (factory default)", rc);
    CLI_RET_INT(rc);
}

static Value *sxi_enter_lowpower_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_sxi_power(2)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_power (enter low power)", rc);
    CLI_RET_INT(rc);
}

static Value *sxi_exit_lowpower_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_sxi_power(3)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_power (exit low power)", rc);
    CLI_RET_INT(rc);
}

static Value *sxi_start_command(CliParserDesc parserDesc, int si) {
    int rc, level = 0;
    BOOL hasParam = FALSE;
    SXiStartParam startParam;
    memset(&startParam, 0, sizeof(startParam));

    ARG_INT_OPT(0, int, level, 0);
    if (cli_parser_get_int(parserDesc, si + 1, &startParam.sid) != 0) {
        hasParam = TRUE;
        ARG_INT_OPT(2, int, startParam.overrides, SXI_OVERRIDE_MATURE_ENABLED);
        ARG_INT_OPT(3, INT8, startParam.volume, 0);
        ARG_INT_OPT(4, byte, startParam.mute, SXI_MUTE_AUDIO);
    }

    if (hasParam == TRUE) {
        rc = sxm_sxi_start(&SxiCallback, &startParam, level);
        if (rc != SXM_E_OK) {
            cli_sdk_error("sxm_sxi_start", rc);
        }
    }
    else {
        rc = sxm_sxi_start(&SxiCallback, NULL, level);
        if (rc != SXM_E_OK) {
            cli_sdk_error("sxm_sxi_start", rc);
        }
    }

    CLI_RET_INT(rc);
}

static Value *sxi_stop_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_sxi_stop()) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_stop", rc);
    CLI_RET_INT(rc);
}

static Value *sxi_start_audio_presence_command(CliParserDesc parserDesc, int si) {

    int rc;
    byte item = SXI_MONITOR_AUDIO_PRESENCE;

    UNUSED_VAR(si);

    if ((rc = sxm_sxi_status_mon(SXI_MONITOR_ENABLED, 1, &item)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_status_mon", rc);
    CLI_RET_INT(rc);
}

static Value *sxi_auth_state_command(CliParserDesc parserDesc, int si) {
    int rc;
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    if ((rc = sxm_sxi_auth_state()) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_auth_state", rc);
    CLI_RET_INT(rc);
}


static Value *sxi_ip_device_auth_command(CliParserDesc parserDesc, int si) {
    int rc;
    byte ChallengeRequest[SXI_IP_AUTH_DEVICE_CHALLENGE_REQUEST_LEN];
    byte *start = &ChallengeRequest[0],
         *end = &ChallengeRequest[sizeof(ChallengeRequest)];

    memset(ChallengeRequest, 0, sizeof(ChallengeRequest));

    while (start < end) {
        int val;
        if (cli_parser_get_int(parserDesc, si++, &val)) {
            *start++ = (byte)val;
        }
        else {
            break;
        }
    }
    
    if ((rc = sxm_sxi_ip_device_auth(ChallengeRequest)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_auth_state", rc);
    CLI_RET_INT(rc);
}

static Value *sxi_stat_command(CliParserDesc parserDesc, int si) {
    int rc;
    SXMSXiStats st;
    UNUSED_VAR(si);
    rc = sxm_sxi_extract_stat(&st);
    if (rc == SXM_E_OK) {
        cli_printf("SXi Connection Statistics");
        cli_printf("             Cmd Sent: %u", st.cmd_count);
        cli_printf("    Cmds Retries Sent: %u", st.cmd_retries_count);
        cli_printf("  Cmd Send (failures): %u", st.cmd_error_count);
        cli_printf("         Cmd Timeouts: %u", st.cmd_timeouts);
        cli_printf("        Resp Received: %u", st.resp_count);
        cli_printf("        Inds Received: %u where %u unknown", st.ind_count, st.ind_unknown_count);
        cli_printf("             Cmf Sent: %u", st.cfm_count);
        cli_printf("  Cfm Sent (failures): %u", st.cfm_error_count);
        cli_printf("      Queue Overflows: %u", st.queue_overflow);
    }
    else {
        cli_sdk_error("sxm_sxi_extract_stat", rc);
    }
    CLI_RET_INT(rc);
}

static Prefix commands[] = {
    {"audpres", sxi_start_audio_presence_command, "Get Audio Presence Status"},
    {"auth_state", sxi_auth_state_command, "request a signed Authorization State IP connectivity"},
    {"browse", sxi_browse_command, "type id cat ovr.  browse a channel"},
    {"bulmon",sxi_bulletin_mon_command,"type count list. set bulletin monitor"},
    {"chattr_cfg", sxi_chattr_cfg_command, "type $vec;.  set channel attributes"},
    {"chattr_list", sxi_chattr_list_command, "type $vec;.  set channel list attributes"},
    {"debug", sxi_debug_command, "[debug].  change the debug level on the sxi module"},
    {"emon", sxi_emon_command, "sel type count list. set extended monitor"},
    {"enterlowpwr", sxi_enter_lowpower_command, "SXM Module enters Low Power Mode"},
    {"equal", sxi_equal_command, "equal $vec;. set equalizer"},
    {"exitlowpwr", sxi_exit_lowpower_command, "SXM Module exits Low Power Mode"},
    {"facdef", sxi_factorydefault_command, "SXM Module Powered Down in Factory Default Conditions"},
    {"fmon", sxi_fmon_command, "type count list. set feature monitor"},
    {"help", help_command, "print this text"},
    {"i2s_frame_len", sxm_i2s_frame_len_command, "[16/24/32] frame len"},
    {"ip_auth", sxi_ip_device_auth_command, "<array of 8 bytes> requests a cryptographic signature"},
    {"ir", sxi_ir_command, "ctl off id. instant replay control"},
    {"mute", sxi_mute_command, "level. set mute"},
    {"package", sxi_package_command, "[report|0 index|0]. show the package state"},
    {"ping", sxi_ping_command, "Send ping command to the module"},
    {"power", sxi_power_command, "[mode|0]. powerdown the SXi in a particular mode"},
    {"clean", sxi_clean_command, "clear the SXi cycle file"},
    {"pwrdwn", sxi_powerdown_command, "SXM Module Powered Down"},
    {"removestartstop", sxi_remove_start_stop_command, "Remove SXI cycle file, starting and stopping SXI layers"},
    {"seek", sxi_seek_command, "id type tmi cnt len val rcnt rtmi. set seek"},
    {"select", sxi_select_command, "fc pp ps csi cse. configure channel select"},
    {"smon", sxi_smon_command, "type count list. set status monitor"},
    {"smtfavlist", sxi_get_smart_favorite_list_command, "Get Smart Favorite List"},
    {"startstop", sxi_start_stop_command, "testing the starting and stopping of SXI layers"},
    {"startsxi", sxi_start_command, "SXI Layer Start"},
    {"stopsxi", sxi_stop_command, "SXI Layer Stop" },
    {"stat", sxi_stat_command, "SXI Layer Communication Statistics"},
    {"status", sxi_status_command, "show the status of the sxi module"},
    {"test0", sxi_test0_command, "General test0 command"},
    {"test1", sxi_test1_command, "General test1 command"},
    {"time", sxi_time_command, "zone dst. set time options"},
    {"tone", sxi_tone_command, "tone bass treble. set tone"},
    {"tonegen", sxi_tonegen_command, "tonegen freq opt volume. set tone generation"},
    {"tune", sxi_tune_command, "type id cat over route. tune to a channel"},
    {"tunestds", sxi_tune_start_disable_command, "Tune Start Disable"},
    {"tunesten", sxi_tune_start_enable_command, "Tune Start Enable"},
    {"usercat", sxi_usercat_command, "id \"name\" $vec;. set user category"},
    {"volume", sxi_volume_command, "level. set volume"},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_sxi_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "sxi", si, commands);
}

#endif  /* SXM_USE_SXI */

#endif /* !SXM_USE_GEN8 */

