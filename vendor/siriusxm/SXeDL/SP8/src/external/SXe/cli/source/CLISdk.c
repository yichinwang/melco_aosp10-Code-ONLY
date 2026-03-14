/************************************************************************
 *                                                                      *
 *            CLISdk.C                                                  *
 *            ========                                                  *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 ************************************************************************/

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>

#include "sxm_build.h"
#include "sxm_common.h"
#include "sxm_iomanager.h"
#include "sxm_typ.h"
#include "sxm_sdk_cli.h"

static Value *help_command(CliParserDesc, int);

static Value *sdk_config_command(CliParserDesc parserDesc, int si)
{
    int rc = SXM_E_OK;
    SXMSdkConfig config;
    const char *s;
    memset(&config, 0, sizeof(config));

    // If the commands has been run w/ no argument show current
    // configuration.
    s = cli_parser_get_any_string(parserDesc, si++);
    if (s == NULL) {
        // Show current config
        rc = sxm_sdk_get_config(&config);
        if (rc == SXM_E_OK) {
            const char *val = "";
            cli_puts("Current SDK Configuration:");
            if (config.flags & SXM_SDK_CONFIG_I2S) {
                switch (config.I2SControl){
                    case SXM_SDK_I2S_MASTER: val = "master"; break;
                    case SXM_SDK_I2S_SLAVE: val = "slave"; break;
                    default: val = "N/A"; break;
                }
                cli_printf("%*s: %*s (%2d)",
                    16, "I2S Mode", 16, val, (int)config.I2SControl);
            }
#if (SXM_USE_GEN8)
            if (config.flags & SXM_SDK_CONFIG_SL_DECODE_MODE) {
                switch (config.LBTODControl) {
                    case SXM_SDK_USE_LOW_BAND_LBTOD_WHEN_PRESENT: val = "low band lbtod when present"; break;
                    case SXM_SDK_ALWAYS_ESTIMATE_LBTOD: val = "always estimate lbtod"; break;
                    default: val = "N/A"; break;
                }
                cli_printf("%*s: %*s (%2d)",
                           16, "LBTOD Control", 16, val, (int)config.LBTODControl);
            }

            if (config.flags & SXM_SDK_CONFIG_WBMD_IP_TABLE_MODE) {
                switch (config.SatIpWbmdTableControl) {
                    case SXM_SDK_DECODE_SAT_TABLES_ONLY: val = "ip tables only"; break;
                    case SXM_SDK_DECODE_SAT_AND_IP_TABLES: val = "sat and ip tables"; break;
                    default: val = "N/A"; break;
                }
                cli_printf("%*s: %*s (%2d)",
                           16, "SAT/IP ctrl", 16, val, (int)config.SatIpWbmdTableControl);
            }

            if (config.flags & SXM_SDK_CONFIG_PLAY_SECONDS) {
                cli_printf("%*s: %*s (%2d)",
                    16, "playSeconds", 16, "", (int)config.playSeconds);
            }
            
            if (config.flags & SXM_SDK_CONFIG_SXI8_ENG_MSG_MODE) {
                switch (config.ENGControl) {
                    case SXM_SDK_ENG_DISABLED: val = "ENG disabled"; break;
                    case SXM_SDK_ENG_ENABLED: val = "ENG enabled"; break;
                    default: val = "N/A"; break;
                }
                cli_printf("%*s: %*s (%2d)",
                           16, "ENG Control", 16, val, (int)config.ENGControl);
            }


            if (config.flags & SXM_SDK_CONFIG_COLD_START_CB_MODE) {
                switch (config.cbControl) {
                    case SXM_SDK_CALLBACK_DISABLED: val = "Cold start channel added CB disabled"; break;
                    case SXM_SDK_CALLBACK_ENABLED:  val = "Cold start channel added CB enabled"; break;
                    default: val = "N/A"; break;
                }
                cli_printf("%*s: %*s (%2d)",
                           16, "Cold start channel addedCB Control", 16, val, (int)config.cbControl);
            }
            
#else 
            if (config.flags & SXM_SDK_CONFIG_CFM_WAIT) {
                cli_printf("%*s: %*s (%2d)",
                    16, "cfmWaitTime", 16, "", (int)config.ConfirmationWaitTime);
            }
#endif
            if (config.flags & SXM_SDK_CONFIG_UNIT) {
                switch (config.unit)
                {
                    case SXM_SDK_UNIT_METRIC: val = "metric"; break;
                    case SXM_SDK_UNIT_IMPERIAL: val = "imperial"; break;
                    default: val = "N/A"; break;
                }
                cli_printf("%*s: %*s (%2d)",
                    16, "unit", 16, val, (int)config.unit);
            }
            if (config.flags & SXM_SDK_CONFIG_LANGUAGE) {
                switch (config.lang)
                {
                    case SXM_SDK_LANG_ENGLISH: val = "English"; break;
                    case SXM_SDK_LANG_FRENCH: val = "French"; break;
                    case SXM_SDK_LANG_SPANISH: val = "Spanish"; break;
                    default: val = "N/A"; break;
                }
                cli_printf("%*s: %*s (%2d)",
                    16, "lang", 16, val, (int)config.lang);
            }
            if (config.flags & SXM_SDK_CONFIG_IOMAN_PROFILE) {
                cli_printf("%*s: profile %p cadence %u quota %u cycle %u",
                    16, "ioman", config.ioman_profile.profile, (uint)config.ioman_profile.cadence,
                    config.ioman_profile.quota, config.ioman_profile.cycle_quota);
            }
            if (config.flags & SXM_SDK_CONFIG_DEBUG_FILTER) {
                cli_printf("%*s: 0x%08X", 16, "dbg_fltr", config.audioStartDebugFilter);
            }
#if (!SXM_USE_GEN8)
            if (config.flags & SXM_SDK_CONFIG_UART_SPEED) {
                cli_printf("%*s: %d (%d)", 16, "uart",
                    config.UARTBaudRate, 57600U * (1U << config.UARTBaudRate));
            }
#endif

#if (SXM_USE_WBMD)
            if (config.flags & SXM_SDK_CONFIG_WBMD_STARTUP_DELAY) {
                cli_printf("%*s: %u ms", 16, "WBMD start delay",
                    config.wbmdDelayTime);
            }

            if (config.flags & SXM_SDK_CONFIG_RECEIVER_CLASS) {
                switch (config.ReceiverClassControl) {
                    case SXM_SDK_RECEIVER_CLASS_A: val = "receiver class A"; break;
                    case SXM_SDK_RECEIVER_CLASS_B: val = "receiver class B"; break;
                    default: val = "N/A"; break;
                }
                cli_printf("%*s: %*s (%2d)",
                           16, "Rcvr Class", 16, val, (int)config.ReceiverClassControl);
            }

#endif

#if (SXM_USE_GEN8)
        if (config.flags & SXM_SDK_CONFIG_FAKE_SPLICE) {
            switch (config.fakeSpliceControl) {
                case SXM_SDK_USE_OTA_SPLICE_MSG: val = "OTA BIC Splice Messages to control Ad insertion and replacement"; break;
                case SXM_SDK_USE_NAV_CUT_MREF:  val = " navigable cut MRef's to generate fake Splice Messages"; break;
                default: val = "N/A"; break;
            }
            cli_printf("%*s: %*s (%2d)",
                       16, "Fake Splice configuration", 16, val, (int)config.fakeSpliceControl);
        }
#endif

        }
        else {
            cli_sdk_error("sxm_sdk_get_config", rc);
        }

        CLI_RET_INT(rc);
    }

    // Read out all parameters and check them based on expectations
    do {
        char param[16] = "";
        char value[16] = "";

        if (strcmp("default", s) == 0) {
            memset(&config, 0, sizeof(config));
            cli_printf("set default settings");
            break;
        }
        if (sscanf(s, "%15[^=]%*[=]%15s", &param[0], &value[0]) == 2) {
            if (strcmp("i2s", &param[0]) == 0) {
                if (strcmp("master", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_I2S;
                    config.I2SControl = SXM_SDK_I2S_MASTER;
                }
                else if (strcmp("slave", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_I2S;
                    config.I2SControl = SXM_SDK_I2S_SLAVE;
                }
                else { 
                    cli_parser_error("Invalid argument for 'i2s': %s", &value[0]);
                    CLI_RET_ERROR(PARSE_E_ARG);
                }
            }
#if (SXM_USE_GEN8)

            else if (strcmp("sldm", &param[0]) == 0) {
                if (strcmp("uselb", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_SL_DECODE_MODE;
                    config.LBTODControl = SXM_SDK_USE_LOW_BAND_LBTOD_WHEN_PRESENT;
                } else if (strcmp("est", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_SL_DECODE_MODE;
                    config.LBTODControl = SXM_SDK_ALWAYS_ESTIMATE_LBTOD;
                } else {
                    cli_parser_error("Invalid argument for 'LBTODContorl': %s", &value[0]);
                    CLI_RET_ERROR(PARSE_E_ARG);
                }
            }
            else if (strcmp("satip", &param[0]) == 0) {
                if (strcmp("satonly", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_WBMD_IP_TABLE_MODE;
                    config.SatIpWbmdTableControl = SXM_SDK_DECODE_SAT_TABLES_ONLY;
                } else if (strcmp("satip", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_WBMD_IP_TABLE_MODE;
                    config.SatIpWbmdTableControl = SXM_SDK_DECODE_SAT_AND_IP_TABLES;
                } else {
                    cli_parser_error("Invalid argument for 'SatIPDecodeMode': %s", &value[0]);
                    CLI_RET_ERROR(PARSE_E_ARG);
                }
            }
            else if (strcmp("eng", &param[0]) == 0) {
                if (strcmp("disable", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_SXI8_ENG_MSG_MODE;
                    config.ENGControl = SXM_SDK_ENG_DISABLED;
                } else if (strcmp("enable", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_SXI8_ENG_MSG_MODE;
                    config.ENGControl = SXM_SDK_ENG_ENABLED;
                } else {
                    cli_parser_error("Invalid argument for 'ENGMode': %s", &value[0]);
                    CLI_RET_ERROR(PARSE_E_ARG);
                }
            }
            else if (strcmp("cstartcb", &param[0]) == 0) {
                if (strcmp("disable", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_COLD_START_CB_MODE;
                    config.cbControl = SXM_SDK_CALLBACK_DISABLED;
                } else if (strcmp("enable", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_COLD_START_CB_MODE;
                    config.cbControl = SXM_SDK_CALLBACK_ENABLED;
                } else {
                    cli_parser_error("Invalid argument for 'CBMode': %s", &value[0]);
                    CLI_RET_ERROR(PARSE_E_ARG);
                }
            }
            else if (strcmp("psec", &param[0]) == 0) {

                byte playSeconds = (byte)atoi(&value[0]);
                if (playSeconds >= SCAN_ITEM_PLAY_SEC_MIN && playSeconds <= SCAN_ITEM_PLAY_SEC_MAX) {
                    config.flags |= SXM_SDK_CONFIG_PLAY_SECONDS;
                    config.playSeconds = playSeconds;
                } else {
                    cli_parser_error("Invalid argument for 'playSeconds' (out of range): %s", &value[0]);
                    CLI_RET_ERROR(PARSE_E_ARG);
                }
            }
#else
            else if (strcmp("cwait", &param[0]) == 0) {
                const int cfmWaitTime = atoi(&value[0]);
                config.flags |= SXM_SDK_CONFIG_CFM_WAIT;
                config.ConfirmationWaitTime = (byte)(cfmWaitTime & 0xFF);
            }
#endif
            else if (strcmp("lang", &param[0]) == 0) {
                if (strcmp("en", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_LANGUAGE;
                    config.lang = SXM_SDK_LANG_ENGLISH;
                }
                else if (strcmp("fr", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_LANGUAGE;
                    config.lang = SXM_SDK_LANG_FRENCH;
                }
                else if (strcmp("sp", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_LANGUAGE;
                    config.lang = SXM_SDK_LANG_SPANISH;
                }
                else {
                    cli_parser_error("Invalid argument for 'lang': %s", &value[0]);
                    CLI_RET_ERROR(PARSE_E_ARG);
                }
            }
            else if (strcmp("unit", &param[0]) == 0) {
                if (strcmp("m", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_UNIT;
                    config.unit = SXM_SDK_UNIT_METRIC;
                }
                else if (strcmp("i", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_UNIT;
                    config.unit = SXM_SDK_UNIT_IMPERIAL;
                }
                else {
                    cli_parser_error("Invalid argument for 'unit': %s", &value[0]);
                    CLI_RET_ERROR(PARSE_E_ARG);
                }
            }
            else if (strcmp("ioman", &param[0]) == 0) {
                if (strequ("imm", &value[0])) {
                    config.flags |= SXM_SDK_CONFIG_IOMAN_PROFILE;
                    config.ioman_profile.profile = SXM_IOMANAGER_IMMEDIATE_PROFILE;
                }
                else if (strcmp("small", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_IOMAN_PROFILE;
                    config.ioman_profile.profile = SXM_IOMANAGER_SMALL_PROFILE;
                }
                else if (strcmp("med", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_IOMAN_PROFILE;
                    config.ioman_profile.profile = SXM_IOMANAGER_MEDIUM_PROFILE;
                }
                else if (strcmp("large", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_IOMAN_PROFILE;
                    config.ioman_profile.profile = SXM_IOMANAGER_LARGE_PROFILE;
                }
                else if (strcmp("power", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_IOMAN_PROFILE;
                    config.ioman_profile.profile = SXM_IOMANAGER_POWER_DOWN_PROFILE;
                }
                else {
                    unsigned int cadence, quota, cycle_quota;
                    if (sscanf(&value[0], "%u,%u,%u", &cadence, &quota, &cycle_quota) == 3) {
                        config.flags |= SXM_SDK_CONFIG_IOMAN_PROFILE;
                        config.ioman_profile.profile = SXM_IOMANAGER_CUSTOM;
                        config.ioman_profile.cadence = (SXMTime_t)cadence;
                        config.ioman_profile.quota = quota;
                        config.ioman_profile.cycle_quota = cycle_quota;
                    }
                    else {
                        cli_parser_error("Invalid argument for 'ioman': %s", &value[0]);
                        CLI_RET_ERROR(PARSE_E_ARG);
                    }
                }
            }
            else if (strcmp("dbg_fltr", &param[0]) == 0) {
                if (value[0] != '\0') {
                    config.flags |= SXM_SDK_CONFIG_DEBUG_FILTER;
                    config.audioStartDebugFilter = (uint)atoi(&value[0]);
                }
            }
#if (!SXM_USE_GEN8)
            else if (strcmp("uart", &param[0]) == 0) {
                if (value[0] != '\0') {
                    config.flags |= SXM_SDK_CONFIG_UART_SPEED;
                    config.UARTBaudRate = (uint)atoi(&value[0]);
                }
            }
#endif

#if (SXM_USE_WBMD)
            else if (strcmp("wbmd_delay", &param[0]) == 0) {
                config.flags |= SXM_SDK_CONFIG_WBMD_STARTUP_DELAY;
                config.wbmdDelayTime = (uint)atoi(&value[0]);
            }                       
            else if (strcmp("rcvrclass", &param[0]) == 0) {
                if (strcmp("classa", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_RECEIVER_CLASS;
                    config.ReceiverClassControl = SXM_SDK_RECEIVER_CLASS_A;
                } else if (strcmp("classb", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_RECEIVER_CLASS;
                    config.ReceiverClassControl = SXM_SDK_RECEIVER_CLASS_B;
                } else {
                    cli_parser_error("Invalid argument for 'ReceiverClassControl': %s", &value[0]);
                    CLI_RET_ERROR(PARSE_E_ARG);
                }
            }
#endif
#if (SXM_USE_GEN8)
            else if (strcmp("fakesplice", &param[0]) == 0) {
                if (strcmp("real", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_FAKE_SPLICE;
                    config.fakeSpliceControl = SXM_SDK_USE_OTA_SPLICE_MSG;
                } else if (strcmp("fake", &value[0]) == 0) {
                    config.flags |= SXM_SDK_CONFIG_FAKE_SPLICE;
                    config.fakeSpliceControl = SXM_SDK_USE_NAV_CUT_MREF;
                } else {
                    cli_parser_error("Invalid argument for 'fakeSpliceControl': %s", &value[0]);
                    CLI_RET_ERROR(PARSE_E_ARG);
                }
            }
#endif
            else {
                cli_parser_error("Unknown parameter: %s", &param[0]);
                CLI_RET_ERROR(PARSE_E_ARG);
            }
        }
        else {
            cli_parser_error("Invalid argument: %s", s);
            CLI_RET_ERROR(PARSE_E_ARG);
        }

        s = cli_parser_get_any_string(parserDesc, si++);
    }
    while (s);
    
    rc = sxm_sdk_set_config(&config);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_sdk_set_config", rc);
    }
    CLI_RET_INT(rc);
}

static Value *sdk_ioman_command(CliParserDesc parserDesc, int si) 
{
    int rc;
    char *s;
    ARG_WORD(0, sub action, s);
    if (s == NULL) {
        cli_parser_error("Argument expected");
        rc = PARSE_E_ARG;
    }
    else if (strequ("debug", s)) {
        int level = 0;
        ARG_DEBUG_LEVEL(1, int, level);
        rc = sxm_iomanager_set_debug(level);
        if (rc != SXM_E_OK) {
            cli_sdk_error("sxm_iomanager_set_debug", rc);
        }
    }
    else if (strequ("cmd", s)) {
        SXMIOManagerCommand cmd = SXM_IOMANAGER_FORCE_SAVE;
    	ARG_WORD(1, command, s);
        rc = SXM_E_OK;
        if (strequ("save", s)) {
            cmd = SXM_IOMANAGER_FORCE_SAVE;
        }
        else if (strequ("pause", s)) {
            cmd = SXM_IOMANAGER_PAUSE;
        }
        else if (strequ("resume", s)) {
            cmd = SXM_IOMANAGER_RESUME;
        }
        else {
            cli_parser_error("Unknown command '%s'", s);
            rc = PARSE_E_ARG;
        }
        if (rc == SXM_E_OK) {
            rc = sxm_iomanager_command(cmd);
            if (rc != SXM_E_OK) {
                cli_sdk_error("sxm_iomanager_command", rc);
            }
        }
    }
    else {
        cli_parser_error("Unknown command '%s'", s);
        rc = PARSE_E_ARG;
    }
    CLI_RET_INT(rc);
}

static Value *sdk_start_command(CliParserDesc parserDesc, int si)
{
    int rc = sxm_sdk_start(port_path, cli_makepath, cli_sxe_log, NULL);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_sdk_start", rc);
    }
    else
    {
        cli_printf("sdk started");
    }

    CLI_RET_INT(rc);
}

static Value *sdk_status_command(CliParserDesc parserDesc, int si) {
    int rc;
    SXMStatus s;

    UNUSED_VAR(si);

    rc = sxm_sdk_status(&s);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_sdk_status", rc);
    }
    else
    {
        show_status(&s);
    }

    CLI_RET_INT(rc);
}

static Value *sdk_stop_command(CliParserDesc parserDesc, int si)
{
    int rc = sxm_sdk_stop();

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_sdk_stop", rc);
    }
    else
    {
        cli_printf("sdk stopped");
    }

    CLI_RET_INT(rc);
}

static Value *sdk_cfile_clean_command(CliParserDesc parserDesc, int si)
{
    int rc = sxm_sdk_cfiles_clean(cli_makepath, cli_sxe_log, NULL);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_sdk_cfiles_clean", rc);
    }
    else
    {
        cli_printf("cfiles are removed (%s)", sxm_sdk_format_result(rc));
    }

    CLI_RET_INT(rc);
}

static Prefix commands[] = {
    {"help", help_command, "print this text"},
    {"clean", sdk_cfile_clean_command, "Remove all CFiles"},
#if (SXM_USE_GEN8)
    {"config", sdk_config_command, "[default | [i2s=master|slave][sldm=uselb|est][satip=satonly|satip][eng=enable|disable][cstartcb =enable|disable][psec=6-15] [lang=en|fr|sp] [unit=m|i] [uart=<idx>] [wbmd_delay=0-4294967][rcvrclass=classa|classb][fakesplice=real|fake]] Configure SDK"},
#else
    {"config", sdk_config_command, "[default | [i2s=master|slave] [cwait=0-76] [lang=en|fr|sp] [unit=m|i]] [wbmd_delay=0-4294967][rcvrclass=classa|classb]] Configure SDK"},
#endif
    {"ioman", sdk_ioman_command, "[cmd [save|pause|resume]] | [debug [debug level]] | [ioman=imm|small|med|large|<cadence,quota,cquota>] I/O Manager"},
    {"start", sdk_start_command, "start the sdk"},
    {"status", sdk_status_command, "provides sdk status"},
    {"stop", sdk_stop_command, "stop the sdk"},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_sdk_command(CliParserDesc parserDesc, int si)
{
    return cli_parser_dispatch(parserDesc, "sdk", si, commands);
}

SXMSdkLanguage cli_get_lang(void)
{
    SXMSdkConfig config;
    memset(&config, 0, sizeof(config));
    sxm_sdk_get_config(&config);
    return config.lang;
}

SXMSdkUnit cli_get_unit(void)
{
    SXMSdkConfig config;
    memset(&config, 0, sizeof(config));
    sxm_sdk_get_config(&config);
    return config.unit;
}
