/************************************************************************
 *									*
 *            CLI_EV.C							*
 *            =========							*
 *									*
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *									*
 *    Test Program for the SXM Ev SDK					*
 *									*
 ************************************************************************/
#include <sxm_build.h> 
#if SXM_USE_EV
#include <sxm_ev.h>
#include <sxm_sdk_cli.h>
#include <CLIImageInternal.h>

static int update = 0;
static SXMEVLocation stored[16];
static int extract_index = 0;

#define CLI_EV_MAX_SUPPORTED_PPOI (512)
#define CLI_EV_STORAGE_SIZE \
    ((SXM_PPOI_MAX > CLI_EV_MAX_SUPPORTED_PPOI) ? \
CLI_EV_MAX_SUPPORTED_PPOI : SXM_PPOI_MAX)

extern int ev_main(int, char *[]);

static PPOISpec ppois[CLI_EV_STORAGE_SIZE];
static uint ppois_count = 0;

static char *amenity_strings[] = { 
    "Open 24 Hours",
    "Service Cards",
    "Credit/Debit",
    "Public Access",
    "Cash",
    "Reservations" 
};


static char *availability_strings[] = { 
    "Unknown", "Yes", "No", "Reserved" 
};

static Value *help_command(CliParserDesc, int);

/*******************************************************************************
 *
 * Function    :  callback_ev
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static void callback_ev(int type, int param) {
    cli_print_status("Ev", type, param);
}


/*******************************************************************************
 *
 * Function    :  ev_updated
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/

static void ev_updated(ptr req, ptr user) {

    UNUSED_VAR(req);
    UNUSED_VAR(user);

    cli_printf("EV collection updated");
    update = 1;
}

/*******************************************************************************
 *
 * Function    :  ev_ppoi_updated
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static void ev_ppoi_updated(ptr user, byte flags) {

    cli_printf("Ev PPOI collection updated [user: %p, flags: %0x]", user, (int)flags);
}


/*******************************************************************************
 *
 * Function    :  show_location
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static void show_location(SXMEVLocation *st) {
    char ctemp[128];
#if SXM_USE_FIX
    char fb[SXM_FIXED_DISPLAY_BUFFER_SIZE];
#endif
    int i,j;
    int num_amenities = sizeof(amenity_strings) / sizeof(amenity_strings[0]);

    ctemp[0] = '\0';
    cli_prints(ctemp, "EV Location Number %d in Region %d", st->id & 0xFFFF, st->id >> 16);
#if SXM_USE_FIX
    cli_prints(ctemp, "    [%s, ", sxm_fix_sprint(fb, st->lon));
    cli_prints(ctemp,"%s] ", sxm_fix_sprint(fb, st->lat));
    cli_prints(ctemp, " (%s miles)", sxm_fix_sprint(fb, st->distance));
#else
    cli_prints(ctemp, "    [%f, %f] (%f miles)", st->lon, st->lat, st->distance);
#endif
    cli_puts(ctemp);
    cli_printf("    Brand: %s", st->brand);
    cli_printf("        %s", st->name);
    if  (strlen(st->ldesc))
    cli_printf("        %s", st->ldesc);
    cli_printf("        %s", st->addr);
    cli_printf("        %s, %s %s", st->city, st->state, st->zip);
    cli_printf("        %s", st->phone);
    
    // There are three "typical" scenarios: 
    //     total only (when we haven't received OTA availability data), 
    //     OTA data including everything but offline info,
    //     OTA data including everything
    
    for  (i = 0; i < st->chargec; i++) {
        SXMEVCharger *charger_ptr = &st->charger[i];

        if  (st->charger[i].total > 0) {
            if (charger_ptr->valid == 0x8) // Only total data
                cli_printf("    Type %d.  Total %d", 
               charger_ptr->type, charger_ptr->total);
            else if (charger_ptr->valid == 0x6) // Offline info not valid
                cli_printf("    Type %d.  Age %d   Available %d   In Use %d  Total %d", 
               charger_ptr->type, st->time, charger_ptr->available,
               charger_ptr->inuse, charger_ptr->total);
            else // Offline info IS valid
                cli_printf("    Type %d.  Age %d   Available %d   In Use %d  Offline %d  Total %d", 
               charger_ptr->type, st->time, charger_ptr->available,
               charger_ptr->inuse, charger_ptr->offline, 
               charger_ptr->total);
        }
    }

    cli_printf("    Amen: %08x", st->amenity);
    for (i = 0, j = 30; i < num_amenities; i++, j-=2) {
        // Mask our the current amenity out; note that during the baseline construction process, these are flipped from
        // their string representation for easier access, so the left-most char in the amenity array becomes st->amenity[0].
        uint amen = (st->amenity >> j) & 0x03;
        cli_printf("        %14s: %s", 
           amenity_strings[i], availability_strings[amen]);
    }

    cli_printf("    Version: %d", st->version);
    cli_printf("    Text AU Ver: %d", st->ctauver);
    cli_printf("    Logo Idx: %d", st->logo);
}
/*******************************************************************************
 *
 * Function    :  show_charger
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static void show_charger(SXMEVChargerDesc *desc_ptr) {
    cli_printf("Long Description: %s", desc_ptr->ldesc);
    cli_printf("Short Description: %s", desc_ptr->sdesc);
    cli_puts("");
}
/*******************************************************************************
 *
 * Function    :  show_logo
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static void show_logo(const SXMEVLogo *logo_ptr) {

    if (logo_ptr->size == 0) {
        cli_puts("Logo not available.");
    }
    else {
        int rc;
        cli_printf("Packet Length: %d", logo_ptr->size);
        // Write into the local directory
        cli_image_show(logo_ptr);
        rc = cli_image_write("new.png", logo_ptr);
        if (rc == SXM_E_OK)
        {
            cli_puts("File written to new.png");
            cli_puts("");
        }
        else
        {
            cli_puts("Failed to write data to the file new.png");
        }
    }
    return;
}

/************************************************************************
 *
 *            Commands
 *            ========
 *
 ************************************************************************/
/*******************************************************************************
 *
 * Function    :  ev_begin_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_begin_command(CliParserDesc parserDesc, int si) {
    ptr handle;
    int rc;
    SXMPoint *point = NULL;

    ARG_HANDLE(0, ev_begin, VALUE_HANDLE_EV_REQ, handle);

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                      VALUE_OBJECT_POINT);

    extract_index = 0;

    if ((rc = sxm_ev_begin(handle, point)) != SXM_E_OK)
        cli_sdk_error("sxm_ev_begin", rc);

    CLI_RET_INT(rc);
}
/*******************************************************************************
 *
 * Function    :  ev_chargedesc_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_chargedesc_command(CliParserDesc parserDesc, int si) {
    SXMEVChargerDesc charger;
    int rc;
    uint desc_type, version;

    cli_parser_get_int(parserDesc, si, (int*)&desc_type);
    cli_parser_get_int(parserDesc, si + 1, (int*)&version);

    if  ((rc = sxm_ev_get_chargerdesc((byte)desc_type, version, &charger)) == SXM_E_OK) 
        show_charger(&charger);
    else
        cli_sdk_error("sxm_ev_get_chargerdesc", rc);

    CLI_RET_INT(rc);
}
/*******************************************************************************
 *
 * Function    :  ev_chargedesc_list_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_chargedesc_list_command(CliParserDesc parserDesc, int si) {
    SXMEVChargerDescFull *chargers = NULL;
    size_t chargers_count;
    int rc;
    UNUSED_VAR(si);

    rc = sxm_ev_get_chargerdesc_list(NULL, 0, &chargers_count);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_ev_get_chargerdesc_list", rc);
    }
    else {
        // Allocate space for the entries
        chargers = (SXMEVChargerDescFull*)sxe_calloc(chargers_count, sizeof(*chargers));
        if (!chargers) {
            rc = SXM_E_NOMEM;
            cli_sdk_error("sxm_ev_get_chargerdesc_list", rc);
        }
        else {
            // Make another request to fill up the list
            rc = sxm_ev_get_chargerdesc_list(chargers, chargers_count, &chargers_count);
            if (rc != SXM_E_OK) {
                cli_sdk_error("sxm_ev_get_chargerdesc_list", rc);
            }
            else {
                const SXMEVChargerDescFull *pcharger = chargers;
                cli_printf("Found %d description(s)\n"
                    "TYPE|VER|%-*s|%s",
                    chargers_count,
                    EV_CHTYPE_SDESC_SIZE_MAX, "SHORT",
                    "LONG");
                // Print out the records
                while (chargers_count --> 0) {
                    cli_printf("%4d|%3d|%-*s|%s",
                        pcharger->type, pcharger->version,
                        EV_CHTYPE_SDESC_SIZE_MAX,
                        &pcharger->desc.sdesc[0],
                        &pcharger->desc.ldesc[0]);
                    ++pcharger;
                }
            }
            sxe_free(chargers);
        }
    }

    CLI_RET_INT(rc);
}
/*******************************************************************************
 *
 * Function    :  ev_closest_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_closest_command(CliParserDesc parserDesc, int si) {
    int rc;
    SXMPoint *point;
    SXMFLOAT dist;

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si,
                                                      VALUE_OBJECT_POINT);

    if ((rc = sxm_ev_point_closest(point, &dist)) != SXM_E_OK)
    {
        cli_sdk_error("sxm_ev_point_closest", rc);
    }
    else
    {
#if SXM_USE_FIX == 1
        char buffer[SXM_FIXED_DISPLAY_BUFFER_SIZE];
        cli_printf("Distance: %s\n", sxm_fix_sprint(buffer, (fix)dist));
#else
        cli_printf("Distance: %f\n", dist);
#endif
    }

    CLI_RET_INT(rc);
}
/*******************************************************************************
 *
 * Function    :  ev_debug_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_debug_command(CliParserDesc parserDesc, int si) {
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_ev_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_ev_set_debug", rc);

    CLI_RET_INT(rc);
}
/*******************************************************************************
 *
 * Function    :  ev_demo_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_demo_command(CliParserDesc parserDesc, int si) {
    UNUSED_VAR(si);

    CLI_RET_INT(ev_main(0, NULL));
}
/*******************************************************************************
 *
 * Function    :  ev_end_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_end_command(CliParserDesc parserDesc, int si) {
    ptr handle;
    int rc;

    ARG_HANDLE(0, ev_end, VALUE_HANDLE_EV_REQ, handle);

    if ((rc = sxm_ev_end(handle)) != SXM_E_OK)
        cli_sdk_error("sxm_ev_end", rc);

    CLI_RET_INT(rc);
}
/*******************************************************************************
 *
 * Function    :  ev_extract_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_extract_command(CliParserDesc parserDesc, int si) {
    SXMEVLocation loc;
    ptr handle;
    int rc;

    ARG_HANDLE(0, ev_extract, VALUE_HANDLE_EV_REQ, handle);

    if  ((rc = sxm_ev_extract_location(handle, &loc)) == SXM_E_OK) {
        show_location(&loc);
        if (extract_index < 16)
            memcpy(&stored[extract_index], &loc, sizeof(SXMEVLocation));
    }
    else
        cli_printf("No more stations in the list");

    extract_index++;
    CLI_RET_INT(rc);
}
/*******************************************************************************
 *
 * Function    :  ev_furthest_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_furthest_command(CliParserDesc parserDesc, int si) {
    int rc;
    SXMPoint *point;
    SXMFLOAT dist;

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si,
        VALUE_OBJECT_POINT);

    if ((rc = sxm_ev_point_furthest(point, &dist)) != SXM_E_OK)
    {
        cli_sdk_error("sxm_ev_point_furthest", rc);
    }
    else
    {
#if SXM_USE_FIX == 1
        char buffer[SXM_FIXED_DISPLAY_BUFFER_SIZE];
        cli_printf("Distance: %s\n", sxm_fix_sprint(buffer, (fix)dist));
#else
        cli_printf("Distance: %f\n", dist);
#endif
    }

    CLI_RET_INT(rc);
}
/*******************************************************************************
 *
 * Function    :  ev_logo_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_logo_command(CliParserDesc parserDesc, int si) {
    SXMEVLogo logo;
    int rc;
    int logo_id, logo_type;
    
    cli_parser_get_int(parserDesc, si, &logo_id);
    cli_parser_get_int(parserDesc, si+1, &logo_type);

    if  ((rc = sxm_ev_get_logo((ushort)logo_id, (byte)logo_type, &logo)) == SXM_E_OK) 
        show_logo(&logo);
    else
        cli_sdk_error("sxm_ev_get_logo", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  ev_mbr_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_mbr_command(CliParserDesc parserDesc, int si) {
    int rc;
    ptr handle;
    SXMMBR mbr;

    ARG_HANDLE(0, ev_get_mbr, VALUE_HANDLE_EV_REQ, handle);

    rc = sxm_ev_get_mbr(handle, &mbr);
    if (rc == SXM_E_OK) {
        SXMMBR *p = HEAPNEW(SXMMBR);
        *p = mbr;
        CLI_RET_OBJECT(VALUE_OBJECT_MBR, p);
    }
    else {
        cli_sdk_error("sxm_ev_get_mbr", rc);
        CLI_RET_ERROR(rc);
    }
}

/*******************************************************************************
 *
 * Function    :  ev_modify_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_modify_command(CliParserDesc parserDesc, int si) {
    SXMMBR *mbr = NULL;
    SXMPoint *point = NULL;
    ptr handle;
    int rc;

    ARG_HANDLE(0, ev_modify, VALUE_HANDLE_EV_REQ, handle);

    mbr = (SXMMBR *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                  VALUE_OBJECT_MBR);

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si + 2,
                                                      VALUE_OBJECT_POINT);

    if ((rc = sxm_ev_modify(handle, mbr, point)) != 0)
        cli_sdk_error("sxm_ev_modify", rc);

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  ev_poi_begin_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_poi_begin_command(CliParserDesc parserDesc, int si) {
    int rc, idx;
    ushort filter = 0;
    const SXMMBR *mbr;

    mbr = (const SXMMBR *)cli_parser_get_object_subtype(parserDesc, si, VALUE_OBJECT_MBR);
    idx = mbr ? 1 : 0; // Init the start idx of command line options

    do  {
        ushort val;
        int param = 0;
        const char *opt = cli_parser_get_string(parserDesc, si + idx);
        if (!opt) {
            rc = cli_parser_get_int(parserDesc, si + idx, &param);
            val = (ushort)param;
        }
        else {
            rc = !0;
            if (strequ("/ppoi", opt))
                val = SXM_LOCATION_IS_IN_PPOIS;
            else if (strequ("/col", opt))
                val = SXM_LOCATION_IS_IN_COLLECTION;
            else if (strequ("/ext", opt))
                val = SXM_LOCATION_IS_IN_EXTRACTION;
            else {
                cli_printf("Unknown option %s", opt);
                val = 0;
                rc = 0;
            }
        }
        if (rc) {
            filter |= val;
            ++idx;
        }
    } while (rc != 0);
    
    if  ((rc = sxm_ev_poi_begin(mbr, filter)) != SXM_E_OK) {
        cli_sdk_error("sxm_ev_poi_begin", rc);
    }

    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  ev_poi_end_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_poi_end_command(CliParserDesc parserDesc, int si) {
    int rc;
    UNUSED_VAR(si);

    if ((rc = sxm_ev_poi_end()) != SXM_E_OK)
        cli_sdk_error("sxm_ev_end", rc);
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  ev_poi_extract_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_poi_extract_command(CliParserDesc parserDesc, int si) {
    SXMEVLocation st;
    int rc;
    UNUSED_VAR(si);

    if  ((rc = sxm_ev_poi_extract_location(&st)) == SXM_E_OK) {
        show_location(&st);
    } else 
        cli_printf("No more locations in the list");
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  ev_ppoi_remove_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_ppoi_remove_command(CliParserDesc parserDesc, int si) {
    int rc;
    UNUSED_VAR(si);

    if ((rc = sxm_ev_set_ppoi_list(0, NULL, NULL, NULL)) == SXM_E_OK)
    {
        cli_printf("PPOI list has been removed");
    }
    else
    {
        cli_sdk_error("sxm_ev_set_ppoi_list", rc);
    }
    CLI_RET_INT(rc);
}

/*******************************************************************************
 *
 * Function    :  ev_ppoi_set_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_ppoi_set_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK, ret;

    ppois_count = 0;

    while ((ppois_count < CLI_ARRAY_SIZE(ppois)) &&
           cli_parser_get_int(parserDesc, si + (int)ppois_count * 2, &ret) != 0)
    {
        ppois[ppois_count].ppoi_id = (uint)ret;
        if (cli_parser_get_int(parserDesc, si + (int)ppois_count * 2 + 1, &ret) == 0)
        {
            rc = PARSE_E_ARG;
            break;
        }
        ppois[ppois_count].type_flags = (byte)ret;
        ++ppois_count;
    }

    if (rc == SXM_E_OK)
    {
        rc =  sxm_ev_set_ppoi_list(ppois_count, &ppois[0], ev_ppoi_updated, NULL);
        if (rc == SXM_E_OK)
        {
            cli_printf("PPOI list of %u items has been set", ppois_count);
        }
    }
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_ev_set_ppoi_list", rc);
    }
    CLI_RET_INT(rc);
}
/*******************************************************************************
 *
 * Function    :  ev_remove_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_remove_command(CliParserDesc parserDesc, int si) {
    ptr handle;
    int rc;

    ARG_HANDLE(0, ev_modify, VALUE_HANDLE_EV_REQ, handle);

    if ((rc = sxm_ev_remove(handle)) != SXM_E_OK) {
        cli_sdk_error("sxm_ev_remove", rc);
    }

    CLI_RET_INT(rc);
}
/*******************************************************************************
 *
 * Function    :  ev_request_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_request_command(CliParserDesc parserDesc, int si) {
    SXMMBR *mbr = NULL;
    SXMPoint *point = NULL;
    ptr rv;
    int rc;

    mbr = (SXMMBR *)cli_parser_get_object_subtype(parserDesc, si,
                                                  VALUE_OBJECT_MBR);
    if (!mbr)
    {
        cli_parser_error("First argument to request must be MBR");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    point = (SXMPoint *)cli_parser_get_object_subtype(parserDesc, si + 1,
                                                      VALUE_OBJECT_POINT);

    if ((rc = sxm_ev_request(mbr, point, ev_updated, NULL, &rv)) != 0) {
        cli_sdk_error("sxm_ev_request", rc);
        rv = NULL;
    }

    CLI_RET_HANDLE(VALUE_HANDLE_EV_REQ, rv);
}
/*******************************************************************************
 *
 * Function    :  ev_show_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_show_command(CliParserDesc parserDesc, int si) {
    int index = 0;
    
    cli_parser_get_int(parserDesc, si, &index);

    if (index < 0 || index > 16)
    {
        cli_parser_error("ev_show: invalid index");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    show_location(&stored[index]);
    CLI_RET_INT(0);
}
/*******************************************************************************
 *
 * Function    :  ev_start_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_start_command(CliParserDesc parserDesc, int si) {
    int rc;
    int level = 0;

    cli_parser_get_debug_level(parserDesc, si, &level);

    if ((rc = sxm_ev_start(callback_ev, level)) != SXM_E_OK)
        cli_sdk_error("sxm_ev_start", rc);
    else
        cli_stoplist_push(sxm_ev_stop);

    CLI_RET_INT(rc);
}
/*******************************************************************************
 *
 * Function    :  ev_status_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_status_command(CliParserDesc parserDesc, int si) {

    SXMStatus status;
    int rc = sxm_ev_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_ev_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}
/*******************************************************************************
 *
 * Function    :  ev_stop_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_stop_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_ev_stop()) != SXM_E_OK)
        cli_sdk_error("sxm_ev_stop", rc);
    else 
        cli_stoplist_remove(sxm_ev_stop);
    CLI_RET_INT(rc);
}
/*******************************************************************************
 *
 * Function    :  ev_version_command
 *
 * Description :  
 *
 * Parameters  :

 *
 * Returns     :  
 *
 * Note        :
 *
 ********************************************************************************/
static Value *ev_version_command(CliParserDesc parserDesc, int si) {
    int ret;
    uint ver;

    UNUSED_VAR(si);

    ret = sxm_ev_get_version(&ver);
    if (ret == SXM_E_OK)
        cli_printf("Version is %d", ver);
    else
        cli_sdk_error("sxm_ev_get_version", ret);

    CLI_RET_INT(ret);
}

static Prefix commands[] = {
    {"begin", ev_begin_command, "[req] [point].  start an extraction"},
    {"chargedesc", ev_chargedesc_command, "[type] [ver].  retrieve a charger description by type / version"},
    {"chargedesclist", ev_chargedesc_list_command, "returns a full list of charger descriptions"},
    {"closest", ev_closest_command, "[point]. Distance from the sort point to the closest MBR edge"}, 
    {"debug", ev_debug_command, "[debug].  change the debug level on the ev module"},
    {"demo", ev_demo_command, ". run a demonstration program"},
    {"end", ev_end_command, "[req].  end an extraction"},
    {"extract", ev_extract_command, "[req].  extract and display an ev location"},
    {"furthest", ev_furthest_command, "[point]. Distance from the sort point to the furthest MBR edge"}, 
    {"help", help_command, "print this text"},
    {"logo", ev_logo_command, "[id] [type].  retrieve a logo by id and type"},
    {"mbr", ev_mbr_command, "[req]. the actual collection MBR"},
    {"modify", ev_modify_command, "[req] [mbr] [point].  modify an ev request"},
    {"poi_begin", ev_poi_begin_command, "[mbr] [<number>,/ppoi,/col,/ext]. start poi extraction"}, 
    {"poi_end", ev_poi_end_command, ". end poi extraction"},
    {"poi_extract", ev_poi_extract_command, ". extract and display a poi ev location"},
    {"ppoi_remove", ev_ppoi_remove_command, ". remove list of PPOI"},
    {"ppoi_set", ev_ppoi_set_command, "<id1> <id1_flags> <id2> <id2_flags> ... set list of PPOI"},
    {"remove", ev_remove_command, "[req].  remove a request"},
    {"request", ev_request_command, "[mbr] [point].  start an ev request"},
    {"show", ev_show_command, "[N].  show Nth ev location"},
    {"start", ev_start_command, "[debug].  start the ev service"},
    {"status", ev_status_command, "show the status of the ev module"},
    {"stop", ev_stop_command, "stop the ev service"},
    {"version", ev_version_command, "show baseline version"},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_ev_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "ev", si, commands);
}
#endif
