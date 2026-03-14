/************************************************************************
 *                                                                      *
 *            CLI LIST                                                  *
 *            ========                                                  *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Extract lists of objects from SXi                                 *
 *                                                                      *
 ************************************************************************/
#include <sxm_build.h>
#if SXM_USE_SXI
#include <sxm_sdk_cli.h>

#if (SXM_USE_GEN8)
#include <sxi8/sxm_sxi8_internal.h>
#if (SXM_USE_GMD)
#include <sxm_gmd.h>
#endif
#else
#include <sxi/sxm_sxi_internal.h>
#include "sxm_gz_defs.h"
#include "sxm_twn_defs.h"
#endif

static Value *help_command(CliParserDesc, int);

static Value *list_categories_command(CliParserDesc parserDesc, int si)
{
    int rc = SXM_E_OK;
    uint i;
    SXMAudioCategoryList * list;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_printf("Categories");

    list = (SXMAudioCategoryList*)sxe_calloc(1, sizeof(list[0]));
    if (list) {
        if (SXM_E_OK == (rc = sxm_audio_extract_category_list(list))) {
            for (i = 0; i < list->count; i++) {
                cli_printf("   %3d: %s", list->cat[i].id, list->cat[i].cats);
            }
        }
        sxe_free(list);
    } else {
        rc = SXM_E_NOMEM;
    }

    /* Is there an error ? */
    if (rc != SXM_E_OK)
        cli_sdk_error("list_categories_command", rc);

    CLI_RET_INT(rc);
}

static Value *list_channels_command(CliParserDesc parserDesc, int si) 
{
    int rc = SXM_E_OK;
    uint i;
    SXMAudioChannelIdNameList * list;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_printf("Channels");

    list = (SXMAudioChannelIdNameList*)sxe_calloc(1, sizeof(list[0]));
    if (list) {
        if (SXM_E_OK == (rc = sxm_audio_extract_channel_id_name_list(SXI_CATID_ALL_NUM, list))) {
            for  (i = 0; i < list->count; i++) {
                cli_printf("  SID %3d: Ch %4d: '%s'", list->chn[i].sid, list->chn[i].id, list->chn[i].namel);
            }
        }
        sxe_free(list);
    } else {
        rc = SXM_E_NOMEM;
    }

    /* Is there an error ? */
    if (rc != SXM_E_OK)
        cli_sdk_error("list_channels_command", rc);

    CLI_RET_INT(rc);
}

static Value *list_leagues_command(CliParserDesc parserDesc, int si) {

#if (SXM_USE_GEN8)
#if (SXM_USE_GMD)
   int rc = SXM_E_OK;
    uint count;
    int leaguever;
    uint i;
    SXMLeague list;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);
    sxm_gmd_table_begin();
    rc = sxm_gmd_league_count_extract(&count);
    if (rc == SXM_E_OK) {
        /* display the league count */
        cli_printf("Leagues     Count %d", count);
        /* If there are leagues, then get the league table version number */
        if ((count > 0) && ((rc = sxm_gmd_league_version_extract(&leaguever)) == SXM_E_OK))
        {
            /* lets display the league version number */
            cli_printf("Leagues   Version %d", leaguever);
            /* lets display the leagues */
            for (i = 0; i < count; i++) {
                rc = sxm_gmd_league_ix_extract((INT32)i, &list);
                if (rc == SXM_E_OK) {
                    cli_printf("  %2d: '%s'/'%s'", list.id, list.sn, list.ln);
                }
            }
        }
    }
    rc = sxm_gmd_table_end();
#else 
    int rc = SXM_E_STATE;
#endif
#else 
   int rc = SXM_E_OK;
    uint count;
    int leaguever;
    uint i;
    SXMLeague *list;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);
   rc = sxm_gz_begin();
    if (rc == SXM_E_OK) {
        /* get the league count */
        if ((rc = sxm_gz_extract_league_count(&count)) == SXM_E_OK)
        {
            /* display the league count */
            cli_printf("Leagues     Count %d", count);

            /* If there are leagues, then get the league table version number */
            if ((count > 0) && ((rc = sxm_sxi_global_league_version(&leaguever)) == SXM_E_OK))
            {
                /* lets display the league version number */
                cli_printf("Leagues   Version %d", leaguever);

                /* lets display the leagues */
                list = (SXMLeague *)sxe_malloc(count * sizeof(list[0]));
                if (list) {
                    if ((rc = sxm_gz_extract_league_info(list, count, &count)) == SXM_E_OK) {
                        for (i = 0; i < count; i++)
                            cli_printf("  %2d: '%s'/'%s'", list[i].id, list[i].sn, list[i].ln);
                    }
                    sxe_free(list);
                } else {
                    rc = SXM_E_NOMEM;
                }
            }
        }
        rc = sxm_gz_end();
    }

    /* Is there an error ? */
    if (rc != SXM_E_OK)
        cli_sdk_error("list_leagues_command", rc);

#endif

    CLI_RET_INT(rc);
}

static Value *list_presets_command(CliParserDesc parserDesc, int si) 
{
  
#if (SXM_USE_GEN8)
#if (SXM_USE_GMD)
   int rc = SXM_E_OK;
    int count;
    int presetver;
    int i = 0;
    SXMPreset p;
    int x;
    int min, max;
    int bank;
    ushort *pBank;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    rc = sxm_gmd_table_begin();
    if (rc == SXM_E_OK) {
        rc = sxm_gmd_preset_count_extract(&count);
        if (rc == SXM_E_OK) {
            /* display the featured favorite count */
            cli_printf("Presets      Count %d", count);
            /* If there are featured favorites, then get the featured favorite table version number */
            if ((count > 0) && ((rc = sxm_gmd_preset_version_extract(&presetver)) == SXM_E_OK)) 
            {
                /* display the featured favorite version number */
                cli_printf("Presets    Version %d", presetver);
                /* lets display the featured favorites */
                for (i = 0; i < count; i++) 
                {
                    if((rc = sxm_gmd_preset_ix_extract(i, &p)) == SXM_E_OK) {
                        cli_printf("  %2d: '%s'", p.id, p.ln);
                    }
                    else {
                        break;
                    }
                    /* display bank information */
                    for (bank = 0; bank < 4; bank++) {
                        switch (bank) {
                            case 0:
                                pBank = &p.bank1[0];
                                break;
                            case 1:
                                pBank = &p.bank2[0];
                                break;
                            case 2:
                                pBank = &p.bank3[0];
                                break;
                            case 3:
                                pBank = &p.bank4[0];
                                break;
                            default: 
                                // This never happens but removes compiler warning
                                pBank = &p.bank1[0];
                                break;
                        }
                        /* repeat for all banks */
                        if ((rc = sxm_gmd_preset_extract(bank, &p)) == SXM_E_OK) {
                            max = pBank[0];
                            min = pBank[1];
                            cli_printf("Bank 1 Max length = %d, Min Length = %d", max, min);
                            /* bank data starts at entry 2 */
                            x = 2;
                            while (pBank[x] != 0) {
                                /* display starting at '1' */
                                cli_printf("Bank 1 item %d = %d", x - 1, pBank[x]);
                                x++;
                                /* if full (32 entries) then stop */
                                if (x == 32) {
                                    break;
                                }
                            }
                        }
                        else if (rc == SXM_E_NOENT) {
                            cli_printf("No entry for bank %d", bank + 1);
                            /* after reporting empty bank reset return code to OK, it is ok to have empty banks */
                            rc = SXM_E_OK;
                        }
                        else {
                            cli_printf("Error %d while reading bank %d", rc, bank + 1);
                            break;
                        }
                    }
                }
            }
        }
    }
    rc = sxm_gmd_table_end();
    /* Is there an error ? */
    if (rc != SXM_E_OK) {
        cli_sdk_error("list_presets_command", rc);
    }
#else 
    int rc = SXM_E_OK;
#endif
#else
    int rc = SXM_E_OK;
    int count;
    int presetver;
    int i = 0;
    SXMPreset p;
    int x;
    int min, max;
    int arrangement;
    ushort *pBank;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);
    if ((rc = sxm_preset_begin()) == SXM_E_OK) {
        /* get the feature favorite count */
        if ((rc = sxm_sxi_global_preset_count(&count)) == SXM_E_OK) 
        {
            /* display the featured favorite count */
            cli_printf("Presets      Count %d", count);

            /* If there are featured favorites, then get the featured favorite table version number */
            if ((count > 0) && ((rc = sxm_sxi_global_preset_version(&presetver)) == SXM_E_OK)) 
            {
                /* display the featured favorite version number */
                cli_printf("Presets    Version %d", presetver);

                /* lets display the featured favorites */
                for (i = 0; i < count; i++) 
                {
                    if((rc = sxm_sxi_global_preset_ix(i, &p)) == SXM_E_OK) {
                        cli_printf("  %2d: '%s'", p.id, p.ln);
                    }
                    else {
                        break;
                    }
                    /* display bank information */
                    for (arrangement = 1; arrangement < 5; ++arrangement) {
                        switch (arrangement) {
                            case 1:
                                pBank = &p.bank1[0];
                                break;
                            case 2:
                                pBank = &p.bank2[0];
                                break;
                            case 3:
                                pBank = &p.bank3[0];
                                break;
                            case 4:
                                pBank = &p.bank4[0];
                                break;
                            default: 
                                // This never happens but removes compiler warning
                                pBank = &p.bank1[0];
                                break;
                        }
                        max = pBank[0];
                        min = pBank[1];
                        cli_printf("    Arrangement %d: Max length = %d, Min Length = %d", arrangement, max, min);
                        /* bank data starts at entry 2 */
                        x = 2;
                        while (pBank[x] != 0) {
                            /* display starting at '1' */
                            cli_printf("\t%d: SID %d", x - 1, pBank[x]);
                            /* if full (32 entries) then stop */
                            if (++x == 32) {
                                break;
                            }
                        }
                    }
                }
           }
       }
       rc = sxm_preset_end();
    }
    /* Is there an error ? */
    if (rc != SXM_E_OK)
        cli_sdk_error("list_presets_command", rc);
#endif
    CLI_RET_INT(rc);
}

static Value *list_state_command(CliParserDesc parserDesc, int si)
{
    int rc = SXM_E_OK;
    SXMMBR *mbr;
    int doc = 0;
    int i;
    uint st[4];

    mbr = (SXMMBR *)cli_parser_get_object_subtype(parserDesc, si,
                                                  VALUE_OBJECT_MBR);
    if (mbr)
    {
        cli_parser_get_int(parserDesc, si + 1, &doc);

        if ((rc = sxm_states_register()) == SXM_E_OK)
        {
            sxm_states_lookup(mbr, st, doc);
            for (i = 1; i <= 127; i++)
            {
                if (CLI_BITP(st, i))
                {
                    cli_printf("  In state %s (%s)",
                               sxm_states_name(i),
                               sxm_states_abbr(i));
                }
            }
            sxm_states_unregister();
        }
    }

    /* Is there an error ? */
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_states_register", rc);

    CLI_RET_INT(rc);
}


static Value *list_teams_command(CliParserDesc parserDesc, int si)
{
 
#if (SXM_USE_GEN8)
#if (SXM_USE_GMD)
   int rc = SXM_E_OK;
    int i = 0;
    SXMTeam t;
    int teamver;
    int count;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    rc = sxm_gmd_table_begin();
    if (rc == SXM_E_OK) {
        /* get count of teams */
        if ((rc = sxm_gmd_team_count_extract(&count)) == SXM_E_OK) 
        {
            /* display the teams count */
            cli_printf("Teams      Count %d", count);

            /* If there are teams, then get the Team Table version number */
            if ((count > 0) && ((rc = sxm_gmd_team_version_extract(&teamver)) == SXM_E_OK)) 
            {
                /* display the Team Table version number */
                cli_printf("Teams    Version %d", teamver);

                /* lets display the teams */
                for (i = 0; i < count; i++) 
                {
                    if((rc = sxm_gmd_team_ix_extract(i, &t)) == SXM_E_OK)
                        cli_printf("  %4d: '%s' '%s' '%s'\n  ----> sports: %02x %02x %02x %02x %02x %02x %02x %02x \n  ---->  tiers: %02x %02x %02x %02x %02x %02x %02x %02x", 
                        t.id, t.sn, t.mn, t.ln,
                        t.sports[0],t.sports[1],t.sports[2],t.sports[3], 
                        t.sports[4],t.sports[5],t.sports[6],t.sports[7],
                        t.tiers[0],t.tiers[1],t.tiers[2],t.tiers[3], 
                        t.tiers[4],t.tiers[5],t.tiers[6],t.tiers[7]);
                    else
                        break;
               }
           }
        }
    }
    rc = sxm_gmd_table_end();
#else 
    int rc = SXM_E_STATE;
#endif
#else 
   int rc = SXM_E_OK;
    int i = 0;
    SXMTeam t;
    int teamver;
    int count;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    rc = sxm_gz_begin();
    if (rc == SXM_E_OK) {
        /* get count of teams */
        if ((rc = sxm_sxi_global_team_count(&count)) == SXM_E_OK) 
        {
            /* display the teams count */
            cli_printf("Teams      Count %d", count);

            /* If there are teams, then get the Team Table version number */
            if ((count > 0) && ((rc = sxm_sxi_global_team_version(&teamver)) == SXM_E_OK)) 
            {
                /* display the Team Table version number */
                cli_printf("Teams    Version %d", teamver);

                /* lets display the teams */
                for (i = 0; i < count; i++) 
                {
                    if((rc = sxm_sxi_global_team_ix(i, &t)) == SXM_E_OK)
                        cli_printf("  %4d: '%s' '%s' '%s'\n  ----> sports: %02x %02x %02x %02x %02x %02x %02x %02x \n  ---->  tiers: %02x %02x %02x %02x %02x %02x %02x %02x", 
                        t.id, t.sn, t.mn, t.ln,
                        t.sports[0],t.sports[1],t.sports[2],t.sports[3], 
                        t.sports[4],t.sports[5],t.sports[6],t.sports[7],
                        t.tiers[0],t.tiers[1],t.tiers[2],t.tiers[3], 
                        t.tiers[4],t.tiers[5],t.tiers[6],t.tiers[7]);
                    else
                        break;
               }
           }
        }
        rc = sxm_gz_end();
    }

    /* Is there an error ? */
    if (rc != SXM_E_OK)
        cli_sdk_error("list_teams_command", rc);

#endif
    CLI_RET_INT(rc);
}

static Value *list_traffic_command(CliParserDesc parserDesc, int si) 
{

#if (SXM_USE_GEN8)
#if (SXM_USE_GMD)
   int rc = SXM_E_OK;
    int i = 0;
    SXMTraffic list;
    int trafficver;
    int count;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);
    if ((rc = sxm_gmd_table_begin()) == SXM_E_OK) {
        /* get the traffic count */
        if ((rc = sxm_gmd_traffic_count_extract(&count)) == SXM_E_OK)
        {
            /* display the traffic cities count */
            cli_printf("Traffic Cities     Count %d", count);

            /* If there are traffic cities, then get the traffic cities table version number */
            if ((count > 0) && ((rc = sxm_gmd_traffic_version_extract(&trafficver)) == SXM_E_OK))
            {
                /* lets display the traffic cities version number */
                cli_printf("Traffic Cities   Version %d", trafficver);
                for (i = 0; i < count; i++)
                /* lets display the traffic cities */
                if ((rc = sxm_gmd_traffic_ix_extract(i, &list)) == SXM_E_OK)
                {
                    cli_printf("  %3d: '%s'/'%s'", list.id, list.abbr, list.full);
                }
             }
         }
        rc = sxm_gmd_table_end();
    }

    /* Is there an error ? */
     if (rc != SXM_E_OK)
        cli_sdk_error("list_traffic_command", rc);
#else 
    int  rc = SXM_E_STATE;
#endif
#else
    int rc = SXM_E_OK;
    int i = 0;
    SXMTraffic * list;
    int trafficver;
    int count;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

     if ((rc = sxm_twn_begin()) == SXM_E_OK) {
        /* get the traffic count */
        if ((rc = sxm_twn_extract_market_id_count(&count)) == SXM_E_OK)
        {
            /* display the traffic cities count */
            cli_printf("Traffic Cities     Count %d", count);

            /* If there are traffic cities, then get the traffic cities table version number */
            if ((count > 0) && ((rc = sxm_sxi_global_traffic_version(&trafficver)) == SXM_E_OK))
            {
                /* lets display the traffic cities version number */
                cli_printf("Traffic Cities   Version %d", trafficver);

                /* lets display the traffic cities */
                list = (SXMTraffic*)sxe_malloc((size_t)count * sizeof(list[0]));
                if (list) {
                    if ((rc = sxm_twn_extract_market_info(list, count, &count)) == SXM_E_OK)
                    {
                        for (i = 0; i < count; i++)
                            cli_printf("  %3d: '%s'/'%s'", list[i].id, list[i].abbr, list[i].full);
                    }
                    sxe_free(list);
                }
                else
                    rc = SXM_E_NOMEM;
             }
         }
        rc = sxm_twn_end();
    }

	 /* Is there an error ? */
     if (rc != SXM_E_OK)
        cli_sdk_error("list_traffic_command", rc);
#endif

     CLI_RET_INT(rc);
}



#ifdef SXM_DEBUG_PKT_METRICS
//  not really for a production system
#define METRIC_DATA(_b)      extern SXESDK_API uint _b##_packets, _b##_bytes
#define METRIC_PRINT(_a, _b) cli_printf("%20s: %6d %10d", _a, _b##_packets, _b##_bytes)

#if SXM_USE_CANFUEL
    METRIC_DATA(canfuel);
#endif
#if SXM_USE_EPG
    METRIC_DATA(epg);
#endif
#if SXM_USE_EV
    METRIC_DATA(ev);
#endif
#if SXM_USE_FUEL
    METRIC_DATA(fuel);
#endif
#if SXM_USE_IGS
    METRIC_DATA(igs);
#endif
#if SXM_USE_IVSM
    METRIC_DATA(ivsm);
#endif
#if SXM_USE_MOVIES
    METRIC_DATA(movies);
#endif
#if SXM_USE_PARKING
    METRIC_DATA(parking);
#endif
#if SXM_USE_PHONETICS
    METRIC_DATA(phonetics);
#endif
#if SXM_USE_PIX
    METRIC_DATA(pix);
#endif
#if SXM_USE_SAFETY
    METRIC_DATA(safety);
#endif
#if SXM_USE_SPORTS
    METRIC_DATA(sports);
#endif
#if SXM_USE_STOCKS
    METRIC_DATA(stocks);
#endif
#if SXM_USE_V2V
    METRIC_DATA(v2v);
#endif
#if SXM_USE_WXAGW
    METRIC_DATA(wxagw);
#endif
#if SXM_USE_WXALERTS
    METRIC_DATA(wxalerts);
#endif
#if SXM_USE_WXMA
    METRIC_DATA(wxma);
#endif
#if SXM_USE_WXTAB
    METRIC_DATA(wxtab);
#endif
#if SXM_USE_WBMD
    METRIC_DATA(wbmd);
#endif

static Value *list_stats_command(CliParserDesc parserDesc, int si)
{
#if SXM_USE_CANFUEL
    METRIC_PRINT("CAN Fuel",  canfuel);
#endif
#if SXM_USE_EPG
    METRIC_PRINT("EPG",  epg);
#endif
#if SXM_USE_EV
    METRIC_PRINT("EV",  ev);
#endif
#if SXM_USE_FUEL
    METRIC_PRINT("Fuel",  fuel);
#endif
#if SXM_USE_IGS
    METRIC_PRINT("IGS",  igs);
#endif
#if SXM_USE_IVSM
    METRIC_PRINT("IVSM",  ivsm);
#endif
#if SXM_USE_MOVIES
    METRIC_PRINT("Movies",  movies);
#endif
#if SXM_USE_PARKING
    METRIC_PRINT("Parking",  parking);
#endif
#if SXM_USE_PHONETICS
    METRIC_PRINT("Phonetics",  phonetics);
#endif
#if SXM_USE_PIX
    METRIC_PRINT("SXM-Pix",  pix);
#endif
#if SXM_USE_SAFETY
    METRIC_PRINT("Safety",  safety);
#endif
#if SXM_USE_SPORTS
    METRIC_PRINT("Sports",  sports);
#endif
#if SXM_USE_STOCKS
    METRIC_PRINT("Stocks",  stocks);
#endif
#if SXM_USE_V2V
    METRIC_PRINT("V2V",  v2v);
#endif
#if SXM_USE_WXAGW
    METRIC_PRINT("WX-AGW",  wxagw);
#endif
#if SXM_USE_WXALERTS
    METRIC_PRINT("WX-Alerts",  wxalerts);
#endif
#if SXM_USE_WXMA
    METRIC_PRINT("WX-MA",  wxma);
#endif
#if SXM_USE_WXTAB
    METRIC_PRINT("WX-Tab",  wxtab);
#endif
#if SXM_USE_WBMD
    METRIC_PRINT("WBMD", wbmd);
#endif

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    return NULL;
}
#endif //#ifdef SXM_DEBUG_PKT_METRICS

static Value *list_mem_command(CliParserDesc parserDesc, int si) {
    const char *pFile = cli_parser_get_any_string(parserDesc, si);
    SXMPALCtlParam param;
    SXMPALResultCode rc;
    memset(&param, 0, sizeof(param));

    if (pFile != NULL) {
        if (strcmp(pFile, "null") == 0) {
            param.pMemFileLog = NULL;
        }
        else {
            param.pMemFileLog = pFile;
        }
        rc = sxm_pal_control(SXM_PAL_CMD_MEM_FILE_LOG, &param);
    }
    else {
        /* if no argument provided print current allocations */
        rc = sxm_pal_control(SXM_PAL_CMD_MEM_STAT, &param);
        if (rc == SXM_EPAL_OK) {
            cli_printf("Total: %u byte(s) in %u block(s)\n"
                "  Max: %u byte(s) in %u block(s)\n",
                param.memStat.totalSize, param.memStat.totalBlocks,
                param.memStat.maxSize, param.memStat.maxBlocks);
        }
    }
    CLI_RET_INT(rc);
}

static Prefix commands[] = 
{
    {"categories", list_categories_command, "list categories"},
    {"channels", list_channels_command, "list channels"},
    {"help", help_command, "print this text"},
    {"leagues", list_leagues_command, "list leagues"},
    {"mem", list_mem_command, "[file] list heap usage"},
    {"presets", list_presets_command, "list presets"},
    {"state", list_state_command, "list states in MBR"},
#ifdef SXM_DEBUG_PKT_METRICS
    {"stats", list_stats_command, "list statistics"},
#endif //#ifdef SXM_DEBUG_PKT_METRICS
    {"teams", list_teams_command, "list teams"},
    {"traffic", list_traffic_command, "list traffic cities"},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_list_command(CliParserDesc parserDesc, int si) 
{
    return cli_parser_dispatch(parserDesc, "list", si, commands);
}
#endif
