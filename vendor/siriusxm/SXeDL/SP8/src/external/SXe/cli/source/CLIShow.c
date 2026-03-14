/************************************************************************
 *
 *            SXM SHOW
 *            ========
 *
 *             Copyright 2013 Sirius XM Radio, Inc. 
 *             All Rights Reserved. 
 *     Licensed Materials - Property of Sirius XM Radio, Inc. 
 *
 *    Display various data structures 
 *
 ************************************************************************/
#include "sxm_sdk_cli.h"

#if SXM_USE_WBMD
    #include "sxm_wbmd.h"
#endif

#if SXM_USE_GEN8
#include "sxm_ir8_defs.h"
#endif

extern int gTunedSID;

#define b1()        sxm_bytebuff_b1(bp)
#define b2()        sxm_bytebuff_b2(bp)
#define b4()        sxm_bytebuff_b4(bp)

static Value *help_command(CliParserDesc, int);
static Value *show_version_command(CliParserDesc parserDesc, int si);


static char ctemp[512];

#if SXM_USE_SUBNOTIFICATION
#include "sxm_sn_defs.h"
#endif
/************************************************************************
 *
 *            SHOW of a Data Structure
 *            ========================
 *
 *    These routines all take a populated data structure
 *
 ************************************************************************/
#if (!SXM_USE_GEN8)
static void show_bin(byte *data, int dl) {
    int i;

    ctemp[0] = '\0';

    for  (i = 0; i < dl; i++) {
    if  ((i & 7) == 0)
        cli_prints(ctemp, "%4d: ", i);
    cli_prints(ctemp, " %02x", data[i]);
    if  ((i & 7) == 7) {
        cli_puts(ctemp);
        ctemp[0] = '\0';
    }
    }
    if  ((dl & 7) != 0)
    cli_puts(ctemp);
}
#endif

void show_mbr(SXMMBR *m) {
#if SXM_USE_FIX
    char pb[32];
    
    ctemp[0] = '\0';
    cli_prints(ctemp, "MBR: [");
    cli_prints(ctemp, "%s, ", sxm_fix_sprint(pb, m->ll.lon));
    cli_prints(ctemp, "%s] .. ", sxm_fix_sprint(pb, m->ll.lat));
    cli_prints(ctemp, "[%s, ", sxm_fix_sprint(pb, m->ur.lon));
    cli_prints(ctemp, "%s]", sxm_fix_sprint(pb, m->ur.lat));
    cli_puts(ctemp);
#else
    cli_printf("MBR: [%f, %f] .. [%f, %f]", m->ll.lon, m->ll.lat, m->ur.lon, m->ur.lat);
#endif
}

void show_point(SXMPoint *m) {
#if SXM_USE_FIX
    char pb[32];
    
    ctemp[0] = '\0';
    cli_prints(ctemp, "Point: [");
    cli_prints(ctemp, "%s, ", sxm_fix_sprint(pb, m->lon));
    cli_prints(ctemp, "%s]", sxm_fix_sprint(pb, m->lat));
    cli_puts(ctemp);
#else
    cli_printf("Point:  [%f, %f]", m->lon, m->lat);
#endif
}

void show_category(int id, SXMCategory *p) {

    UNUSED_VAR(p);

    cli_printf("Category Information for ID %d", id);
#if (!SXM_USE_GEN8)
    cli_printf("      Names: '%s'/'%s'/'%s'", p->cats, p->catm, p->catl);
#endif
}

#if (SXM_USE_GEN8)
void show_category_object(SXMAudioCategoryObject *p) {

    uint i;

    if (p->valid) {
        cli_printf("category Information for ID %d", p->cat.id);
        cli_printf("      Names: '%s'/'%s'/'%s'", p->cat.cats, p->cat.catm, p->cat.catl);;

       cli_printf("channel list count: %d", p->count);
        for (i = 0; i < p->count; i++) {
             cli_printf("chn num %4d, sid %4d", p->idsid[i].id, p->idsid[i].sid);
        }
    }
    else {
        cli_printf("invalid category Information");
    }
}
#endif

#if (SXM_USE_GEN8)
void show_user_category(SXMAudioGetCategoryObject *p) {
    char sidsString[256] = {0};
    uint n = 0, i;
    int ret;

    cli_printf("User category Information for ID %d", p->catId);
    cli_printf("      Names: '%s'", p->catl);
    for (i = 0; i < USER_CATEGORY_MAP_SIZE; i++) {
        ret = sxm_sprintf(&sidsString[n], "%d ", p->sids[i]);
        if (ret >= 0) n += (uint)ret;
    }
    sidsString[strlen(sidsString) - 1] = 0;

    cli_printf("       Sids: '%s'", sidsString);
}
#endif

void show_channel(int sid, SXMChannel *p) {

    int i;
    char sAttr[25] = { 0 };

    /* LEGACY MODE */
    cli_printf("LEGACY MODE -- Channel Information for SID %d", sid);
    if (p->id == 0xffff) {
        cli_printf("    Not a valid channel");
        return;
    }

    cli_printf("    Channel: %d", p->id);
    cli_printf("   Category: %d.  Refcat %d", p->catid, p->refcat);

    if ((p->attr & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR) == SXI_CHAN_ATTRIBUTE_FREE_TO_AIR) {
        strcat(sAttr, "FTA ");
    }
    if ((p->attr & SXI_CHAN_ATTRIBUTE_MATURE) == SXI_CHAN_ATTRIBUTE_MATURE) {
        strcat(sAttr, "MTR ");
    }
    if ((p->attr & SXI_CHAN_ATTRIBUTE_LOCKED) == SXI_CHAN_ATTRIBUTE_LOCKED) {
        strcat(sAttr, "LCK ");
    }
    if ((p->attr & SXI_CHAN_ATTRIBUTE_SKIPPED) == SXI_CHAN_ATTRIBUTE_SKIPPED) {
        strcat(sAttr, "SKP ");
    }
    if ((p->attr & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) == SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) {
        strcat(sAttr, "UNS ");
    }
    if ((p->attr & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) == SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) {
        strcat(sAttr, "N/A ");
    }

    cli_printf("       Attr: %s", sAttr);
    cli_printf("         RR: %d", p->rr);
    cli_printf("      Names: '%s'/'%s'/'%s'", p->names, p->namem, p->namel);
    cli_printf("   Category: '%s'/'%s'/'%s'", p->cats, p->catm, p->catl);
    cli_printf("    Desc(s): '%s'", p->descs);
    cli_printf("    Desc(l): '%s'", p->descl);
 
    ctemp[0] = '\0';
    cli_prints(ctemp, "       ymal:");
    for  (i = 0; i < 8 && p->ymal[i]; i++)
    cli_prints(ctemp, " %d", p->ymal[i]);
    cli_puts(ctemp);
    cli_printf(" List Order: %d", p->clo);
    cli_printf("      other: pos=%d cct=%d irnc=%d src=%d", p->pos, p->cct, p->irnc, p->src);
}

/*******************************************************************************
*
* Function     :show_display
*
* Description : 
*
*
* Parameters  : 
*
*
* Returns     : 
*
*
*******************************************************************************/
void show_display(SXMDisplay *p) {

    if  (p->code == IC_NOMINAL)
        cli_printf("Display: code %2d - No Advisory. ",p->code);
    else if (p->code == IC_CHECK_ANTENNA)
        cli_printf("Display: code %2d - Check Antenna.",p->code);
    else if (p->code == IC_NO_SIGNAL)
        cli_printf("Display: code %2d - No Signal.",p->code);
    else if (p->code == IC_SUB_UPDATE)
        cli_printf("Display: code %2d - Subscription Update.",p->code);
    else if (p->code == IC_CHAN_UNAVAIL)
        cli_printf("Display: code %2d - Channel Unavailable.",p->code);
    else if (p->code == IC_CHAN_UNSUB)
        cli_printf("Display: code %2d - Channel Usubscribed.",p->code);
    else if (p->code == IC_CHAN_LOCKED)
        cli_printf("Display: code %2d - Channel Locked.",p->code);
    else if (p->code == IC_CHAN_MATURE)
        cli_printf("Display: code %2d - Channel Mature.",p->code);

#if (SXM_USE_GEN8)
    else if (p->code == IC_L2_RECONFIG)
        cli_printf("Display: code %2d - L2 reconfig no audio", p->code);
#endif
    else
        cli_printf("Display: code %d.", p->code);
    
    if (p->valid) {
#if (!SXM_USE_GEN8)
        cli_printf("     For Channel %d. '%s'/'%s'/'%s'",
            p->id, p->names, p->namem, p->namel);
#else 
        cli_printf("     For Channel %d. '%s'",
            p->id, p->names);
#endif
    }
}

/*******************************************************************************
*
* Function     :show_dmis
*
* Description : 
*
*
* Parameters  : 
*
*
* Returns     : 
*
*
*******************************************************************************/
#if 0
static void show_dmis(int dsi, SXMDMIList *d) {
    int i;

    cli_printf("DMIs for DSI %d.  Status %d",  dsi, d->status);

    ctemp[0] = '\0';
    cli_prints(ctemp, "    ");
    for  (i = 0; i < d->dmic-1; i++)
    cli_prints(ctemp, "%d, ", d->dmis[i]);
    cli_prints(ctemp,"%d", d->dmis[i]);
    cli_puts(ctemp);
}
#endif

/*******************************************************************************
*
* Function     :show_event
*
* Description : 
*
*
* Parameters  : 
*
*
* Returns     : 
*
*
*******************************************************************************/
void show_event(SXMEvent *p) {

#if (SXM_USE_GEN8)
    cli_printf("Event:  type %d", p->eventType);
    cli_printf("Event:  time %d", p->eventTime);
    cli_printf("Event:  text %s", p->eventText);
#else
    cli_printf("Event:  code %d", p->code);
    cli_printf("       %04x %04x %04x %04x %04x",
       p->data[0], p->data[1], p->data[2], p->data[3], p->data[4]);
    cli_printf("       %04x %04x %04x %04x %04x",
       p->data[5], p->data[6], p->data[7], p->data[8], p->data[9]);
#endif
}

/*******************************************************************************
*
* Function     :show_gps
*
* Description : 
*
*
* Parameters  : 
*
*
* Returns     : 
*
*
*******************************************************************************/
#if (!SXM_USE_GEN8)
static void show_gps(SXMGPS *p) {
#if SXM_USE_FIX
    char fb[SXM_FIXED_DISPLAY_BUFFER_SIZE];

    ctemp[0] = '\0';
    cli_prints(ctemp, "    XM Position: %s", sxm_fix_sprint(fb, p->xm_lon));
    cli_prints(ctemp, " %s", sxm_fix_sprint(fb, p->xm_lat));
    cli_puts(ctemp);
    ctemp[0] = '\0';
    cli_prints(ctemp, "   Ext Position: %s", sxm_fix_sprint(fb, p->ext_lon));
    cli_prints(ctemp, " %s", sxm_fix_sprint(fb, p->ext_lat));
    cli_puts(ctemp);
#else
    cli_printf("    XM Position: %f %f", p->xm_lon, p->xm_lat);
    cli_printf("   Ext Position: %f %f", p->ext_lon, p->ext_lat);
#endif
    cli_printf("           Time: %02d:%02d:%02d", p->hours, p->mins, p->secs);
    cli_printf("       Altitude: %d", p->ext_alt);
    cli_printf("       Num Sats: %d", p->ext_sats);
    cli_printf("        Quality: %d", p->ext_quality);
}
#endif

/*******************************************************************************
*
* Function     :show_link
*
* Description : 
*
*
* Parameters  : 
*
*
* Returns     : 
*
*
*******************************************************************************/
#if (!SXM_USE_GEN8)
static void show_link(SXMLink *p) {
    cli_printf("Confirm Timeout: %d", p->ctimeout);
    cli_printf("      Data Drop: %d", p->data_drop);
    cli_printf("      Data Sent: %d", p->data_sent);
    cli_printf("     Audio Drop: %d", p->audio_drop);
    cli_printf("     Audio Sent: %d", p->audio_sent);
}
#endif

/*******************************************************************************
*
* Function     :show_package
*
* Description : 
*
*
* Parameters  : 
*
*
* Returns     : 
*
*
*******************************************************************************/
#if (SXM_USE_GEN8)
void show_package(SXM8Package *p) {
#else 
void show_package(SXMPackage *p) {
#endif

#if (SXM_USE_GEN8)

    int row; 
    int column; 
    int index;

    cli_printf("Package Configuration");

    cli_printf("\nSelection Pellet\n=========");
    cli_printf("  |00 01 02 03 04 05 06 07 08 09");
    cli_printf("--|-----------------------------");
    row = 0;
    index = 0; 
    do {
        ctemp[0] = '\0';
        cli_prints(ctemp, "%02d|", row);
        for (column = 0; column < 10; column++)  {
            cli_prints(ctemp, "%02X ", p->selectionPellet[index]);
            index++;
            if(index >= SELECTION_PELLET_LEN) {
                break;
            }
        }
        cli_puts(ctemp);
        row++;
    } while (index < SELECTION_PELLET_LEN);

    cli_printf("asid1: %04x", p->asid1);
    cli_printf("asid2: %04x", p->asid2);

#else

    int i, j;
    void *ante, *post, *disp;

    cli_printf("Package Configuration");
    cli_printf("    Status Code: %d", (UINT8)p->buffer[3]);
    cli_printf("       Radio Id: %s", (char*)&p->buffer[4]);
    cli_printf("  Report Option: %d", (UINT8)p->buffer[13]);

    ctemp[0] = '\0';
    cli_prints(ctemp, "      ArrayHash:");
    for  (i = 0; i < 12; i++)
        cli_prints(ctemp, " %02x", (UINT8)p->buffer[14+i]);
    cli_puts(ctemp);

    ctemp[0] = '\0';
    cli_prints(ctemp, "            MAC:");
    for  (i = 0; i < 12; i++)
        cli_prints(ctemp, " %02x", (UINT8)p->buffer[26+i]);
    cli_puts(ctemp);

    ante = &p->buffer[38];
    post = &p->buffer[40];
    disp = &p->buffer[42];
    cli_printf("     Base Layer: ante=%d post=%d disp=%d",
       *(UINT16*)ante, *(UINT16*)post, *(UINT16*)disp);

    ante = &p->buffer[44];
    post = &p->buffer[46];
    disp = &p->buffer[48];
    cli_printf("        Overlay: ante=%d post=%d disp=%d",
        *(UINT16*)ante, *(UINT16*)post, *(UINT16*)disp);

    cli_printf("\nRaw bytes\n=========");
    cli_printf("  |00 01 02 03 04 05 06 07 08 09");
    cli_printf("--|-----------------------------");
    for ( i = 0; i < 5; i++ ) {
        ctemp[0] = '\0';
        cli_prints(ctemp, "%02d|", i * 10);
        for ( j = 0; j < 10; j++)
            cli_prints(ctemp, "%02X ", p->buffer[i*10 + j]);
        cli_puts(ctemp);
    }
#endif

}

/*******************************************************************************
*
* Function     :show_package_retrofit
*
* Description : Shows synthesized retrofit package information 
*
*
* Parameters  :
*
*
* Returns     :
*
*
*******************************************************************************/
#if (SXM_USE_GEN8)
void show_package_retrofit(SXMPackage *p) {
    int i,j;

    cli_printf("Retrofit Package Configuration");

    ctemp[0] = '\0';  
    cli_prints(ctemp, "           WRID High:");
    for (i = 0; i <= 2; i++)
        cli_prints(ctemp, " %c", (UINT8)p->buffer[i]);
    cli_puts(ctemp);

    cli_printf("           Resp Code: %d", (UINT8)p->buffer[3]);

    ctemp[0] = '\0';
    cli_prints(ctemp, "            WRID Low:");
    for (i = 0; i <= 8; i++)
        cli_prints(ctemp, " %c", (UINT8)p->buffer[i + 4]);
    cli_puts(ctemp);

    ctemp[0] = '\0'; 
    cli_prints(ctemp, "     SelectionPellet:");
    for (i = 0; i < 25; i++)
        cli_prints(ctemp, " %02x", (UINT8)p->buffer[13 + i]);
    cli_puts(ctemp);

    ctemp[0] = '\0';
    cli_prints(ctemp, "               ASID1:");
    for (i = 0; i < 2; i++)
        cli_prints(ctemp, " %02x", (UINT8)p->buffer[38 + i]);
    cli_puts(ctemp);

    ctemp[0] = '\0';
    cli_prints(ctemp, "        PR.ErrorCode:");
    cli_prints(ctemp, " %02x", (UINT8)p->buffer[42]);
    cli_puts(ctemp);

    ctemp[0] = '\0';
    cli_prints(ctemp, "     PR.CAPErrorCode:");
    cli_prints(ctemp, " %02x", (UINT8)p->buffer[43]);
    cli_puts(ctemp);

    ctemp[0] = '\0';
    cli_prints(ctemp, "               ASID2:");
    for (i = 0; i < 2; i++)
        cli_prints(ctemp, " %02x", (UINT8)p->buffer[44 + i]);
    cli_puts(ctemp);

    ctemp[0] = '\0';
    cli_prints(ctemp, "    Select.ErrorCode:");
    cli_prints(ctemp, " %02x", (UINT8)p->buffer[48]);
    cli_puts(ctemp);

    ctemp[0] = '\0';
    cli_prints(ctemp, " Select.CAPErrorCode:");
    cli_prints(ctemp, " %02x", (UINT8)p->buffer[49]);
    cli_puts(ctemp);

    cli_printf("\nRaw bytes\n=========");
    cli_printf("  |00 01 02 03 04 05 06 07 08 09");
    cli_printf("--|-----------------------------");
    for (i = 0; i < 5; i++) {
        ctemp[0] = '\0';
        cli_prints(ctemp, "%02d|", i * 10);
        for (j = 0; j < 10; j++)
            cli_prints(ctemp, "%02X ", p->buffer[i * 10 + j]);
        cli_puts(ctemp);
    }
}
#endif
/*******************************************************************************
*
* Function     :show_pad_meta
*
* Description :
*
*
* Parameters  :
*
*
* Returns     :
*
*
*******************************************************************************/
//#if (!SXM_USE_GEN8)
static void show_pad_meta(ushort sid, const SXMPadMeta *m) {
    if (CLI_ISBITSET(m->valid, CONTENT_INFO_VALID_BIT))
        cli_printf_for_sid(sid, "        Content: '%s'", m->content);
    if (CLI_ISBITSET(m->valid, SONG_ID_VALID_BIT))
        cli_printf_for_sid(sid, "        Song Id: %u", m->songid);
    if (CLI_ISBITSET(m->valid, ARTIST_ID_VALID_BIT))
        cli_printf_for_sid(sid, "      Artist Id: %u", m->artistid);
    if (CLI_ISBITSET(m->valid, ALBUM_NAME_VALID_BIT))
        cli_printf_for_sid(sid, "          Album: %s", m->albumname);
    if (CLI_ISBITSET(m->valid, SPORTS_LEAGUE_VALID_BIT))
        cli_printf_for_sid(sid, "League BCast Id: %u", m->leaguebroadcastid);
    if (CLI_ISBITSET(m->valid, SPORTS_TEAM_VALID_BIT))
        cli_printf_for_sid(sid, " Team BCast Ids: %u, %u", m->teambroadcastid[0], m->teambroadcastid[1]);
    if (CLI_ISBITSET(m->valid, SPORTS_TEAM_BIAS_VALID_BIT))
        cli_printf_for_sid(sid, "           Bias: %u", m->teambroadcastbias);
#if (!SXM_USE_GEN8)
    if (CLI_ISBITSET(m->valid, TRAFFIC_WEATHER_VALID_BIT))
        cli_printf_for_sid(sid, "         Market: %u",m->traffic);
    if (CLI_ISBITSET(m->valid, SHOW_ID_VALID_BIT))
        cli_printf_for_sid(sid, "        Show Id: %u", m->showid);
#endif
}
//#endif

/*******************************************************************************
*
* Function     :show_pad
*
* Description : 
*
*
* Parameters  : 
*
*
* Returns     : 
*
*
*******************************************************************************/
//#if (!SXM_USE_GEN8)
void show_pad(ushort sid, SXMPad *p) {
    cli_printf_for_sid(sid, "PAD:   SID %d. PID: %08x", sid, p->pid);
    cli_printf_for_sid(sid, "    Artist: '%s'/'%s'", p->artistb, p->artiste);
    cli_printf_for_sid(sid, "      Song: '%s'/'%s'", p->songb, p->songe);
    show_pad_meta(sid, &p->m);
}
//#endif

/*******************************************************************************
*
* Function     :show_lapad
*
* Description :
*
*
* Parameters  :
*
*
* Returns     :
*
*
*******************************************************************************/
void show_lapad(ushort sid, SXMLAPad *p) {
    cli_printf_for_sid(sid, "LAPAD: SID %d. PID: %08x", sid, p->pid);
    show_pad_meta(sid, &p->m);
#if (SXM_USE_GEN8)
    cli_printf("   Offset (sec): %d", p->offset);
#endif
}

/*******************************************************************************
*
* Function     :show_content
*
* Description : 
*
*
* Parameters  : 
*
*
* Returns     : 
*
*
*******************************************************************************/

void show_content(SXMAudioContentObject *pContent) {
   
    if (pContent->valid & SXM_AUDIO_CONTENT_CHANNEL) {
        cli_printf("Channel Info Available....");
        cli_printf("    Channel: %d", pContent->channel.channel.id);
        cli_printf("   Category: %d.  Refcat %d", pContent->channel.channel.catid, pContent->channel.channel.refcat);
        cli_printf("       Attr: %d.  RR %d", pContent->channel.channel.attr, pContent->channel.channel.rr);
        cli_printf("      Names: '%s'/'%s'/'%s'", pContent->channel.channel.names, pContent->channel.channel.namem, pContent->channel.channel.namel);
        cli_printf("   Category: '%s'/'%s'/'%s'", pContent->channel.channel.cats, pContent->channel.channel.catm, pContent->channel.channel.catl);
        cli_printf("    Desc(s): '%s'", pContent->channel.channel.descs);
        cli_printf("    Desc(l): '%s'", pContent->channel.channel.descl);
    } else {
        cli_printf("channel Info Not Available...");    
    }
   
    if (pContent->valid & SXM_AUDIO_CONTENT_PAD) {
        cli_printf("Pad Info Available....");
        cli_printf("       PID: %08x", pContent->pad.pid); 
        cli_printf("    Artist: '%s'/'%s'", pContent->pad.artistb, pContent->pad.artiste);
        cli_printf("      Song: '%s'/'%s'", pContent->pad.songb, pContent->pad.songe);
        cli_printf("   Content: '%s'", pContent->pad.m.content);
        cli_printf("     Album: '%s'", pContent->pad.m.albumname);
    } else {
        cli_printf("Pad Info Not Available....");
    }
   
    if (pContent->valid & SXM_AUDIO_CONTENT_LAPAD) {
        cli_printf("Lapad Info Available....");
        cli_printf("       PID: %08x", pContent->lapad.pid); 
        cli_printf("   Content: '%s'", pContent->lapad.m.content);
        cli_printf("     Album: '%s'", pContent->lapad.m.albumname);
     } else {
        cli_printf("Lapad Info Not Available....");
    }
}

void show_track_id_status(SXMTrackIdStatus *pTrackStatus) {
    cli_printf("PlaybackId: %d Status: %d", pTrackStatus->id, pTrackStatus->status);
}

#if (SXM_USE_GEN8)

void show_radio(SXMRadio *m) {
    UINT8 *p = m->productionData;

    /* module types */
    const char *mtype[] = {
        "Reference Receiver",
        "Gen8 CE Test Product (UTP)",
        "X28B",
        "X28Bf",
        "X28A",
        "X28Af",
        "X28N",
        "X28Nf",
    };

    /* tuner types */
    const char *ttype[] = {
        "Broadcom",
        "NXP",
        "ADI",
    };

    SXMTime t;

    cli_printf("Radio Configuration");
    cli_printf("           Radio ID: \"%s\"", m->radioIdString);
    cli_printf("            IVSM ID: 0x%02x%02x%02x%02x%02x",
        m->ivsmId[0], m->ivsmId[1], m->ivsmId[2],
        m->ivsmId[3],m->ivsmId[4]);
    cli_printf("          Module ID: %d:%s", m->moduleId,
        m->moduleId >= CLI_ARRAY_SIZE(mtype) ? "undefined" : mtype[m->moduleId]);
    cli_printf("           Tuner ID: %d:%s", m->tunerId,
        m->tunerId >= CLI_ARRAY_SIZE(ttype) ? "undefined" : ttype[m->tunerId]);
    cli_printf("     Module Version: %d", m->moduleHwVersion);
    cli_printf("      Tuner Version: %d", m->tunerHwVersion);
    cli_printf("     COP FW Version: %d.%d.%d",
        m->COPFWVersionA, m->COPFWVersionB, m->COPFWVersionC);
    cli_printf("     CAP FW Version: %d.%d.%d",
        ((m->CAPFWVersion & 0x00ff0000)>> 16), ((m->CAPFWVersion & 0x0000ff00) >> 8), (m->CAPFWVersion & 0x000000ff));
    cli_printf("       SXI8 Version: %d.%d", m->SXi8VersionA, m->SXi8VersionB);
    cli_printf("        Capabilites: 0x%08x", m->capabilities);
    cli_printf("    Production Data: 0x%02x%02x%02x%02x%02x%02x%02x%02x"
        "%02x%02x%02x%02x%02x%02x%02x%02x",
        p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7],
        p[8], p[9], p[10], p[11], p[12], p[13], p[14], p[15]);
    cli_printf("  Tuner FW  Version: %d.%d.%d",
        m->tunerFWVersionA, m->tunerFWVersionB, m->tunerFWVersionC);
    sxm_time_decode((SXMTime_t)(p[13] << 16 | p[14] << 8 | p[15] << 0)
        * SECONDS_IN_DAY, &t);
    cli_printf("   CMDOM (mm/dd/yy): %02d/%02d/%02d", t.mon, t.day, t.year);
    cli_printf("                PAS: %04d", p[10] << 8 | p[11] << 0);
}

#else
void show_radio(SXMRadio *m) {
    cli_printf("Radio Configuration");
    cli_printf("     Module Type: %d.%d.%d", m->type[0], m->type[1], m->type[2]);
    cli_printf("   Module HW Rev: %d.%d.%d", m->hw_rev[0], m->hw_rev[1], m->hw_rev[2]);
    cli_printf("   Module SW Rev: %d.%d.%d", m->sw_rev[0], m->sw_rev[1], m->sw_rev[2]);
    cli_printf("         SXI Rev: %d.%d.%d", m->sxi_rev[0], m->sxi_rev[1], m->sxi_rev[2]);
    cli_printf("          BB Rev: %d.%d.%d", m->bb_rev[0], m->bb_rev[1], m->bb_rev[2]);
    cli_printf("        HDec Rev: %d.%d.%d", m->hdec_rev[0], m->hdec_rev[1], m->hdec_rev[2]);
    cli_printf("          RF Rev: %d.%d.%d", m->rf_rev[0], m->rf_rev[1], m->rf_rev[2]);
    cli_printf("         SPL Rev: %d.%d.%d", m->spl_rev[0], m->spl_rev[1], m->spl_rev[2]);

    ctemp[0] = '\0';
    cli_prints(ctemp,"   Capability: %08x, Supports: ", m->cap);
    if (m->cap & SXM_MODULE_CAP_MREF_MODE)
        cli_prints(ctemp, "MRef Mode,");
    if  (m->cap & SXM_MODULE_CAP_IP_AUTH)
        cli_prints(ctemp, "IP Authentication,");
    if  (m->cap & SXM_MODULE_CAP_EXP_SMARTFAVS)
        cli_prints(ctemp, "Expanded SmartFavs,");
    if  (m->cap & SXM_MODULE_CAP_ADVANCED_IR)
        cli_prints(ctemp, "Advanced IR Available,");
    if  (m->cap & SXM_MODULE_CAP_I2S_SLAVE)
        cli_prints(ctemp, "I2S Slave,");
    if  (m->cap & SXM_MODULE_CAP_EXT_CHANNELS)
        cli_prints(ctemp, "Extended Channels,");
    if  (m->cap & SXM_MODULE_CAP_RECORDING)
        cli_prints(ctemp, "Recording,");
    if  (m->cap & SXM_MODULE_CAP_IR)
        cli_prints(ctemp, "Instant Replay");
    cli_puts(ctemp);

    cli_printf("   Dur of buffer: %d", m->blen);

    /* Maximum Smart Favorites supported (SXI 3.0) */
    cli_printf("   Max Smart Fav: %d", m->max_smf);

    /* Maximum Tune Mix supported (SXI 3.0) */
    cli_printf("    Max Tune Mix: %d", m->max_tmix);

    /* Maximum Sport Flash supported (SXI 3.0) */
    cli_printf(" Max Sport Flash: %d", m->max_sptfl);

    /* Maximum Traffic Weather supported (SXI 3.0) */
    cli_printf(" Max Tra/Wea Now: %d", m->max_twnow);
}
#endif


#if (!SXM_USE_GEN8)
void show_recordinfo(int ch, SXMReplayInfo *r) {
    cli_printf("Record Info for channel %d.  State %d.  Buffer %d",
       ch, r->state, r->buffer);
    cli_printf("    Newest: id=%d duration=%d", r->newest_id, r->newest_dur);
    cli_printf("    Oldest: id=%d duration=%d", r->oldest_id, r->oldest_dur);
    cli_printf("    toLivePointSec=%d fromLivePoiontToEndOfBufSec=%d", r->toLivePointSec, r->fromLivePoiontToEndOfBufSec);
}
#endif

void show_replay(int ch, SXMReplay *r) {
    cli_printf("   Replay Channel %d", ch);
    cli_printf("           State: %d", r->state);
    cli_printf("        Position: %d", r->position);
    cli_printf("              Id: %d", r->id);
    cli_printf("        Duration: %d", r->duration);
    cli_printf("           Times: %d", r->times);
    cli_printf("          Tracks: %d", r->tracks);
    cli_printf("           Timer: %d", r->timer);
    cli_printf("           Timeb: %d", r->timeb);
}

#if SXM_USE_GEN8

void show_flashstatus(SXMFlashStatus *fs) {

    cli_printf("** Flash Status **");
    cli_printf("               Sid: %d", fs->sid);
    cli_printf("           cutMref: %d", fs->cutMref);
    cli_printf("            status: %d", fs->status);
    cli_printf("sportsFlashEventId: %d", fs->sportsFlashEventId);
    cli_printf("         eventData: %d", fs->eventData);
}


#else
void show_flashstatus(SXMFlashStatus *fs) {
    cli_printf("        Flash Status");
    cli_printf("         Channel: %d", fs->channel);
    cli_printf("             SID: %d", fs->sid);
    cli_printf("             Pid: %d", fs->pid);
    cli_printf("            Attr: %d", fs->chattr);
    cli_printf("            Type: %d", fs->type);
    cli_printf("          Status: %d", fs->status);
    cli_printf("         EventID: %d", fs->eventid);
    cli_printf("       EventData: %d", fs->eventdata);
    cli_printf("    Channel Name: '%s'/'%s'/'%s'", fs->names, fs->namem, fs->namel);
}
#endif


#if !SXM_USE_GEN8
void show_bulletinstatus(SXMBulletinStatus *bs) {
    cli_printf("  Bulletin Status");
    cli_printf("            Type: %d", bs->type);
    cli_printf("         EventID: %d", bs->eventid);
    cli_printf("          Paraml: %d", bs->paraml);
    cli_printf("          Status: %d", bs->status);
}
#endif


void show_seek(SXMSeek *s) {
    cli_printf_for_sid(s->sid, "        Seek Info");
    cli_printf_for_sid(s->sid, "        Channel: %u", s->channel);
    cli_printf_for_sid(s->sid, "            SID: %u", s->sid);
    cli_printf_for_sid(s->sid, "           Attr: %u", s->chattr);
    cli_printf_for_sid(s->sid, "            PID: %08x", s->pid);
    cli_printf_for_sid(s->sid, "Seek Monitor Id: %u", s->id);
    cli_printf_for_sid(s->sid, "    Matched TMI: %u = %u", s->tmi, s->matched);
    show_pad_meta(s->sid, &s->m);
    cli_printf_for_sid(s->sid, "          IsEnd: %s", (s->is_end == TRUE) ? "true" : "false");
#if (SXM_USE_GEN8)
    cli_printf_for_sid(s->sid, "           Time: %u", s->time);
    cli_printf_for_sid(s->sid, "         Offset: %u", s->offset);

#endif
}


/*******************************************************************************//**
 *
 * \brief - GEN7 AND GEN8 --- Signal valid field
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void show_signal_valid_field(byte valid) {

    ctemp[0] = '\0';
    cli_prints(ctemp,"                valid: %02x - ", valid);
    if (CLI_ISBITSET(valid,SIGNAL_STATUS_BARS_ANTENNA_VALID_BIT))
        cli_prints(ctemp, "Ant Bar,");
    if (CLI_ISBITSET(valid, ANTENNA_AIMING_VALID_BIT))
        cli_prints(ctemp, "AntAim,");
    if (CLI_ISBITSET(valid,DECODER_BITRATE_VALID_BIT))
        cli_prints(ctemp, "Decoder,");
    if (CLI_ISBITSET(valid,AUDIO_PRESENCE_VALID_BIT))
        cli_prints(ctemp, "Audio Pres,");
#if (!SXM_USE_GEN8)
    if (CLI_ISBITSET(valid,SIGNAL_QUALITY_VALID_BIT))
        cli_prints(ctemp, "SigQ,");
    if (CLI_ISBITSET(valid,OVERLAY_SIGNAL_QUALITY_VALID_BIT))
        cli_prints(ctemp, "OverlaySigQ,");
#else
    if (CLI_ISBITSET(valid,LOWBAND_SIGNAL_QUALITY_VALID_BIT))
        cli_prints(ctemp, "LowBandSigQ,");
    if (CLI_ISBITSET(valid,HIGHBAND_SIGNAL_QUALITY_VALID_BIT))
        cli_prints(ctemp, "HighBandSigQ");
#endif
    cli_puts(ctemp);

}


/*******************************************************************************//**
 *
 * \brief - GEN7 AND GEN8 --- Signal Bar Field
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void show_signal_bar_field(byte valid, byte bar) {

    ctemp[0] = '\0';

    if (CLI_ISBITSET(valid,SIGNAL_STATUS_BARS_ANTENNA_VALID_BIT)) {
        cli_prints(ctemp,"           Signal Bar: %d bars", bar);

#if (SXM_USE_GEN8)
        if (bar == NUM_BARS_VERY_WEAK_OR_NO_SIGNAL)
            cli_prints(ctemp, " - Very Weak or No Signal");
        else if (bar == NUM_BARS_WEAK_SIGNAL)
            cli_prints(ctemp, " - Weak Signal");
        else if (bar == NUM_BARS_MARGINAL_SIGNAL)
            cli_prints(ctemp, " - Marginal Signal");
        else if  (bar == NUM_BARS_GOOD_SIGNAL)
            cli_prints(ctemp, " - Good Signal");
#else 
        if (bar == SXI_SIGNAL_STATUS_0_BAR)
            cli_prints(ctemp, " - Very Weak or No Signal");
        else if (bar == SXI_SIGNAL_STATUS_1_BAR)
            cli_prints(ctemp, " - Weak Signal");
        else if (bar == SXI_SIGNAL_STATUS_2_BAR)
            cli_prints(ctemp, " - Marginal Signal");
        else if  (bar == SXI_SIGNAL_STATUS_3_BAR)
            cli_prints(ctemp, " - Good Signal");
#endif
    } else {
        cli_prints(ctemp,"          Signal Bar: N/A");
    }

    cli_puts(ctemp);
    
}

/*******************************************************************************//**
 *
 * \brief - GEN7 AND GEN8 --- Antenna State Field
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void show_signal_antenna_state_field(byte valid, byte antenna) {
    
    ctemp[0] = '\0';

    if (CLI_ISBITSET(valid,SIGNAL_STATUS_BARS_ANTENNA_VALID_BIT)) {
        cli_prints(ctemp,"        Antenna State: %d", antenna);

#if (SXM_USE_GEN8)
    if (antenna == ANTENNA_OK)
        cli_prints(ctemp, " - Ok");
    else if (antenna == ANTENNA_DICONNECTED)
        cli_prints(ctemp, " - Disconnected");
    else if (antenna == ANTENNA_SHORTED)
        cli_prints(ctemp, " - Shorted");
#else
    if (antenna == SXI_ANTENNA_OK)
        cli_prints(ctemp, " - Ok");
    else if (antenna == SXI_ANTENNA_DISCONNECTED)
        cli_prints(ctemp, " - Disconnected");
    else if (antenna == SXI_ANTENNA_SHORTED)
        cli_prints(ctemp, " - Shorted");
#endif

        
    } else {
        cli_prints(ctemp,"        Antenna State: N/A");
    }
    
    cli_puts(ctemp);
    
}

#if (SXM_USE_GEN8)
/*******************************************************************************//**
 *
 * \brief - GEN8 --- Antenna Aimming Field
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void show_signal_antenna_aim_field(byte valid, byte hb_aim, byte lb_aim) {
    
    if (CLI_ISBITSET(valid,ANTENNA_AIMING_VALID_BIT)) 
        cli_printf("          Aiming Data: %d%% (High Band). %d%% (Low Band)", hb_aim, lb_aim);
    else
        cli_printf("          Aiming Data: N/A");
}
#else
/*******************************************************************************//**
 *
 * \brief - GEN7 --- Antenna Aimming Field
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void show_signal_antenna_aim_field(byte valid, byte aim1, byte aim2) {

    if (CLI_ISBITSET(valid, ANTENNA_AIMING_VALID_BIT))
        cli_printf("          Aiming Data: %d%% (satellite). %d%% (terrestrial)", aim1, aim2);
    else
        cli_printf("          Aiming Data: N/A");
}
#endif

/*******************************************************************************//**
 *
 * \brief - GEN7 AND GEN8 --- Audio Presence Field
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void show_signal_audio_presence_field(byte valid, byte audio_presence) {

    /* AUDIO_PRESENCE_VALID_BIT */
    if(CLI_ISBITSET(valid,AUDIO_PRESENCE_VALID_BIT))
        cli_printf("       Audio Presence:  %d",audio_presence);
    else 
        cli_printf("       Audio Presence: N/A");
    
}

/*******************************************************************************//**
 *
 * \brief - GEN8 --- Decoder Type Field 
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
#if (SXM_USE_GEN8)
static void show_signal_decoder_type_field(byte decoderType) {

    ctemp[0] = '\0';
    cli_prints(ctemp,"        Decoder Type: %d", decoderType);
    if (decoderType == DECODER_NONE)
        cli_prints(ctemp, " - None");
    else if (decoderType == DECODER_HAWAII)
        cli_prints(ctemp, " - Hawaii");
    else if (decoderType == DECODER_AAC)
        cli_prints(ctemp, " - ACC");
    else if (decoderType == DECODER_PAC)
        cli_prints(ctemp, " - PAC");
    else if (decoderType == DECODER_MPEG4)
        cli_prints(ctemp, " - MPEG4");
    else if (decoderType == DECODER_INTERNAL_TONE)
        cli_prints(ctemp, " - internal tone");
    else if (decoderType == DECODER_RESERVED0)
        cli_prints(ctemp, " - Reserved");
    cli_puts(ctemp);

}
#endif

/*******************************************************************************//**
 *
 * \brief - GEN8 --- Decoder MonoStereo Field
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
#if (SXM_USE_GEN8)
static void show_signal_decoder_monostereo_field(byte decoderMonoStereo) {

    ctemp[0] = '\0';
    cli_prints(ctemp,"  Decoder MonoStereo : %d",decoderMonoStereo);
    if (decoderMonoStereo == MONO)
        cli_prints(ctemp, " - Mono");
    else if (decoderMonoStereo == STEREO)
        cli_prints(ctemp, " - Stereo");
    cli_puts(ctemp);

}
#endif

/*******************************************************************************//**
 *
 * \brief - GEN8 --- Decoder Field
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
#if (SXM_USE_GEN8)
static void show_signal_decoder_field(byte valid, byte *pDecoderType, byte *pDecoderMonoStereo, byte *pDecoderConfigBitRate, ushort *pDecoderError) {

    UINT8 decoder_stream_i; 
    
    /* Decoder Quality */
    if(CLI_ISBITSET(valid,DECODER_BITRATE_VALID_BIT)) {
        for(decoder_stream_i = 0; decoder_stream_i < MAX_STREAMS; decoder_stream_i++) {
            cli_printf("       Decoder Stream: %d", decoder_stream_i);
            show_signal_decoder_type_field(*(pDecoderType + decoder_stream_i));
            show_signal_decoder_monostereo_field(*(pDecoderMonoStereo + decoder_stream_i));
            cli_printf("      Decoder Bitrate: %d",*(pDecoderConfigBitRate + decoder_stream_i));
            cli_printf("        Decoder Error: %d", *(pDecoderError + decoder_stream_i));
        }
    } else {
        cli_printf("       Decoder Stream: N/A");
    }
}
#endif

/*******************************************************************************//**
 *
 * \brief - GEN7 AND GEN8 --- Signal Strength Field
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void show_signal_strength_field(byte signalStrength) {
    
        ctemp[0] = '\0';
        cli_prints(ctemp,"     Signal Strengths: %d ",signalStrength);

#if (SXM_USE_GEN8)
        if (signalStrength == NO_SIGNAL)
            cli_prints(ctemp, " - No Signal");
        else if (signalStrength == VERY_WEAK_SIGNAL)
            cli_prints(ctemp, " - Very Weak Signal");
        else if (signalStrength == WEAK_SIGNAL)
            cli_prints(ctemp, " - Weak Signal");
        else if  (signalStrength == MARGINAL_SIGNAL)
            cli_prints(ctemp, " - Marginal Signal");
        else if  (signalStrength == GOOD_SIGNAL)
            cli_prints(ctemp, " - Good Signal");
#else 
        if (signalStrength == SXI_SIG_STRENGTH_NO_SIGNAL)
            cli_prints(ctemp, " - No Signal");
        else if (signalStrength == SXI_SIG_STRENGTH_VERY_WEAK)
            cli_prints(ctemp, " - Very Weak Signal");
        else if (signalStrength == SXI_SIG_STRENGTH_WEAK)
            cli_prints(ctemp, " - Weak Signal");
        else if  (signalStrength == SXI_SIG_STRENGTH_MARGINAL)
            cli_prints(ctemp, " - Marginal Signal");
        else if  (signalStrength == SXI_SIG_STRENGTH_GOOD)
            cli_prints(ctemp, " - Good Signal");
#endif

        cli_puts(ctemp);
        
}

/*******************************************************************************//**
 *
 * \brief - GEN7 AND GEN8 --- Tuner Status Field 
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void show_signal_tuner_status_field(byte tunerStatus) {
    
        ctemp[0] = '\0';
        cli_prints(ctemp,"         Tuner Status: %02x - ",tunerStatus);
        
#if (SXM_USE_GEN8)
    if (tunerStatus & TUNER_STATUS_RESERVED_MASK)
        cli_prints(ctemp, "Reserved,");
    if (tunerStatus & PULSEBLOCKER_MASK)
        cli_prints(ctemp, "PulseBocker,");
    if (tunerStatus & IFAGC_MASK)
        cli_prints(ctemp, "IFAGC,");
    if (tunerStatus & RFAGC_MASK)
        cli_prints(ctemp, "RFAGC,");
    if (tunerStatus & ANTOVER_MASK)
        cli_prints(ctemp, "AntOver,");
    if (tunerStatus & ANTUNDER_MASK)
        cli_prints(ctemp, "AntUnder,");
    if (tunerStatus & ANTDETECT_MASK)
        cli_prints(ctemp, "AntDetect,");
    if (tunerStatus & PLLLOCK_MASK)
        cli_prints(ctemp, "PLLLock");
#else
    if (tunerStatus & (SXI_TUNER_STATUS_RESERVED1 | SXI_TUNER_STATUS_RESERVED0))
        cli_prints(ctemp, "Reserved,");
    if (tunerStatus & SXI_TUNER_STATUS_IF_AGC_ENG)
        cli_prints(ctemp, "IFAGC,");
    if (tunerStatus & SXI_TUNER_STATUS_RF_AGC_ENG)
        cli_prints(ctemp, "RFAGC,");
    if (tunerStatus & SXI_TUNER_STATUS_ANT_OVR)
        cli_prints(ctemp, "AntOver,");
    if (tunerStatus & SXI_TUNER_STATUS_ANT_UNDR)
        cli_prints(ctemp, "AntUnder,");
    if (tunerStatus & SXI_TUNER_STATUS_ANT_DET)
        cli_prints(ctemp, "AntDetect,");
    if (tunerStatus & SXI_TUNER_STATUS_PLL_LOCK)
        cli_prints(ctemp, "PLLLock");
#endif

    cli_puts(ctemp);

}

/*******************************************************************************//**
 *
 * \brief - GEN7 AND GEN8 --- LOCK STATUS FIELD 
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void show_signal_lock_status_field(byte lockStatus) {

#if (SXM_USE_GEN8)
    if (lockStatus & (LOCK_STATUS_RESERVED0_MASK | LOCK_STATUS_RESERVED1_MASK))
        cli_prints(ctemp, "Reserved,");
    if (lockStatus & LOCK_STATUS_S1TDM_MASK)
        cli_prints(ctemp, "S1TDM,");
    if (lockStatus & LOCK_STATUS_S1QPSK_MASK)
        cli_prints(ctemp, "S1QPSK,");
    if (lockStatus & LOCK_STATUS_S2TDM_MASK)
        cli_prints(ctemp, "S2TDM,");
    if (lockStatus & LOCK_STATUS_S2QPSK_MASK)
        cli_prints(ctemp, "S2QPSK,");
    if (lockStatus & LOCK_STATUS_TERR_TDM_MASK)
        cli_prints(ctemp, "TerrTDM,");
    if (lockStatus & LOCK_STATUS_TERR_MCM_MASK)
        cli_prints(ctemp, "TerrMCM");
#else 
    if (lockStatus & (SXI_TUNER_LOCK_RESERVED1 | SXI_TUNER_LOCK_RESERVED0))
        cli_prints(ctemp, "Reserved,");
    if (lockStatus & SXI_LOCK_STATUS_S1_TDM)
        cli_prints(ctemp, "S1TDM,");
    if (lockStatus & SXI_LOCK_STATUS_S1_QPSK)
        cli_prints(ctemp, "S1QPSK,");
    if (lockStatus & SXI_LOCK_STATUS_S2_TDM)
        cli_prints(ctemp, "S2TDM,");
    if (lockStatus & SXI_LOCK_STATUS_S2_QPSK)
        cli_prints(ctemp, "S2QPSK,");
    if (lockStatus & SXI_LOCK_STATUS_T_TDM)
        cli_prints(ctemp, "TerrTDM,");
    if (lockStatus & SXI_LOCK_STATUS_T_QPSK)
        cli_prints(ctemp, "TerrMCM");
#endif

}

/*******************************************************************************//**
 *
 * \brief - GEN7 AND GEN8 --- LOCK STATUS FOR ENSEMBLE A
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void show_signal_lock_statusA_field(byte lockStatusA) {
    
    ctemp[0] = '\0';
    cli_prints(ctemp,"        Lock Status A: %02x - ", lockStatusA);
    show_signal_lock_status_field(lockStatusA);
    cli_puts(ctemp);
    
}

/*******************************************************************************//**
 *
 * \brief - GEN7 AND GEN8 --- LOCK STATUS FOR ENSEMBLE B
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void show_signal_lock_statusB_field(byte lockStatusB) {
    
    ctemp[0] = '\0';
    cli_prints(ctemp,"        Lock Status B: %02x - ", lockStatusB);
    show_signal_lock_status_field(lockStatusB);
    cli_puts(ctemp);
    
}

/*******************************************************************************//**
 *
 * \brief - GEN7 and GEN8 ---  HIGH BAND LOCK STATUS
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
static void show_signal_olock_status_field(byte oLockStatus) {
    
    ctemp[0] = '\0';
    cli_prints(ctemp,"  Overlay Lock Status: %02x - ", oLockStatus);

#if (SXM_USE_GEN8)
    if (oLockStatus & PIPEA_MASK)
        cli_prints(ctemp, "PipeA,");
    if (oLockStatus & S1ATDM_MASK)
        cli_prints(ctemp, "S1ATDM,");
    if (oLockStatus & S2ATDM_MASK)
        cli_prints(ctemp, "S2ATDM,");
    if (oLockStatus & TATDM_MASK)
        cli_prints(ctemp, "TATDM,");
    if (oLockStatus & PIPEB_MASK)
        cli_prints(ctemp, "PipeB,");
    if (oLockStatus & S1BTDM_MASK)
        cli_prints(ctemp, "S1BTDM,");
    if (oLockStatus & S2BTDM_MASK)
        cli_prints(ctemp, "S2BTDM,");
    if (oLockStatus & TBTDM_MASK)
        cli_prints(ctemp, "TBTDM");
#else
    if (oLockStatus & SXI_RCVR_STATE_PIPE_LCKA)
        cli_prints(ctemp, "PipeA,");
    if (oLockStatus & SXI_RCVR_STATE_S1A_OTDM)
        cli_prints(ctemp, "S1ATDM,");
    if (oLockStatus & SXI_RCVR_STATE_S2A_OTDM)
        cli_prints(ctemp, "S2ATDM,");
    if (oLockStatus & SXI_RCVR_STATE_TA_OTDM)
        cli_prints(ctemp, "TATDM,");
    if (oLockStatus & SXI_RCVR_STATE_PIPE_LCKB)
        cli_prints(ctemp, "PipeB,");
    if (oLockStatus & SXI_RCVR_STATE_S1B_OTDM)
        cli_prints(ctemp, "S1BTDM,");
    if (oLockStatus & SXI_RCVR_STATE_S2B_OTDM)
        cli_prints(ctemp, "S2BTDM,");
    if (oLockStatus & SXI_RCVR_STATE_TB_OTDM)
        cli_prints(ctemp, "TBTDM");
#endif 

    cli_puts(ctemp);

}

/*******************************************************************************//**
 *
 * \brief - GEN8 --- HIGH BAND LOCK STATUS
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
#if (SXM_USE_GEN8)
static void show_signal_lock_statusLB_field(byte lockStatuslb) {
    
    ctemp[0] = '\0';
    cli_prints(ctemp,"       Lock Status LB: %02x - ", lockStatuslb);
    show_signal_lock_status_field(lockStatuslb);
    cli_puts(ctemp);

}
#endif

/*******************************************************************************//**
 *
 * \brief - GEN8 --- HIGH BAND SIGNAL QUALITY
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
#if (SXM_USE_GEN8)
static void show_signal_highband_quality(byte valid, SXMHighBandSignalQuality highband_quality) {

    /*********************************/
    /* GEN8 HIGHBAND SIGNAL QUALITY   */
    /*********************************/
    if(CLI_ISBITSET(valid,HIGHBAND_SIGNAL_QUALITY_VALID_BIT)) {
        
        cli_printf("HB Signal Quality");
        cli_printf("                  mfc: %d", highband_quality.mfc);
        show_signal_strength_field(highband_quality.signalStrength);
        show_signal_tuner_status_field(highband_quality.tunerStatus);
        cli_printf(" Tuner RF AGC backoff: %02x", highband_quality.rFAGCBackoff);
        cli_printf(" Tuner IF AGC backoff: %02x", highband_quality.iFAGCBackoff);
        show_signal_lock_statusA_field( highband_quality.lockStatusA);
        show_signal_lock_statusB_field(highband_quality.lockStatusB);
        show_signal_olock_status_field(highband_quality.oLockStatus);
        
#if SXM_USE_FIX
        cli_printf("              BER S1A: %d", highband_quality.berSat1A);
        cli_printf("              BER S2A: %d", highband_quality.berSat2A);
        cli_printf("               BER TA: %d", highband_quality.berTerrA);
        cli_printf("              BER S1B: %d", highband_quality.berSat1B);
        cli_printf("              BER S2B: %d", highband_quality.berSat2B);
        cli_printf("               BER TB: %d", highband_quality.berTerrB);
        cli_printf("      Overlay BER S1A: %d", highband_quality.oberSat1A);
        cli_printf("      Overlay BER S2A: %d", highband_quality.oberSat2A);
        cli_printf("       Overlay BER TA: %d", highband_quality.oberTerrA);
        cli_printf("      Overlay BER S1B: %d", highband_quality.oberSat1B);
        cli_printf("      Overlay BER S2B: %d", highband_quality.oberSat2B);
        cli_printf("       Overlay BER TB: %d", highband_quality.oberTerrB);
        cli_printf("              C/N S1A: %d", highband_quality.cnSat1A);
        cli_printf("              C/N S2A: %d", highband_quality.cnSat2A);
        cli_printf("              C/N  TA: %d", highband_quality.cnTerrA);
        cli_printf("              C/N S1B: %d", highband_quality.cnSat1B);
        cli_printf("              C/N S2B: %d", highband_quality.cnSat2B);
        cli_printf("              C/N  TB: %d", highband_quality.cnTerrB);
        cli_printf("  RS Errors (words)AB: %d", highband_quality.rSWordErrorRate);
        cli_printf("   RS Errors (words)A: %d", highband_quality.rSWordErrorRateA);
        cli_printf("  RS Errors (words)SA: %d", highband_quality.rSWordErrorRateSatA);
        cli_printf("  RS Errors (words)TA: %d", highband_quality.rSWordErrorRateTerrA);
        cli_printf("    RS Corr (words)SA: %d", highband_quality.rSCorrWordRateSatA);
        cli_printf("    RS Corr (words)TA: %d", highband_quality.rSCorrWordRateTerrA);
        cli_printf("   RS Errors (words)B: %d", highband_quality.rSWordErrorRateB);
        cli_printf("  RS Errors (words)SB: %d", highband_quality.rSWordErrorRateSatB);
        cli_printf("  RS Errors (words)TB: %d", highband_quality.rSWordErrorRateTerrB);
        cli_printf("    RS Corr (words)SB: %d", highband_quality.rSCorrWordRateSatB);
        cli_printf("    RS Corr (words)TB: %d", highband_quality.rSCorrWordRateTerrB);
        cli_printf("TurboWord Err Pipe 0A: %d", highband_quality.turboWordErrorRatePipe0A);
        cli_printf("TurboWord Err Pipe 1A: %d", highband_quality.turboWordErrorRatePipe1A);
        cli_printf("TurboWord Err Pipe 2A: %d", highband_quality.turboWordErrorRatePipe2A);
        cli_printf("TurboWord Err Pipe 3A: %d", highband_quality.turboWordErrorRatePipe3A);
        cli_printf("TurboWord Err Pipe 0B: %d", highband_quality.turboWordErrorRatePipe0B);
        cli_printf("TurboWord Err Pipe 1B: %d", highband_quality.turboWordErrorRatePipe1B);
        cli_printf("TurboWord Err Pipe 2B: %d", highband_quality.turboWordErrorRatePipe2B);
        cli_printf("TurboWord Err Pipe 3B: %d", highband_quality.turboWordErrorRatePipe3B);;
        cli_printf("    Tuner Freq Offset: %d", highband_quality.referenceFreqOffset);
        cli_printf("                 RSSI: %d", highband_quality.rssi);
        cli_printf("       Demod Freq S1A: %d", highband_quality.demodFreqSat1A);
        cli_printf("       Demod Freq S2A: %d", highband_quality.demodFreqSat2A);
        cli_printf("        Demod Freq TA: %d", highband_quality.demodFreqTerrA);
        cli_printf("       Demod Freq S1B: %d", highband_quality.demodFreqSat1B);
        cli_printf("       Demod Freq S2B: %d", highband_quality.demodFreqSat2B);
        cli_printf("        Demod Freq TB: %d", highband_quality.demodFreqTerrB);
#else
        cli_printf("              BER S1A: %3.1f%%", ((float) highband_quality.berSat1A)/10);
        cli_printf("              BER S2A: %3.1f%%", ((float) highband_quality.berSat2A)/10);
        cli_printf("               BER TA: %3.1f%%", ((float) highband_quality.berTerrA)/10);
        cli_printf("              BER S1B: %3.1f%%", ((float) highband_quality.berSat1B)/10);
        cli_printf("              BER S2B: %3.1f%%", ((float) highband_quality.berSat2B)/10);
        cli_printf("               BER TB: %3.1f%%", ((float) highband_quality.berTerrB)/10);
        cli_printf("      Overlay BER S1A: %3.1f%%", ((float) highband_quality.oberSat1A)/10);
        cli_printf("      Overlay BER S2A: %3.1f%%", ((float) highband_quality.oberSat2A)/10);
        cli_printf("       Overlay BER TA: %3.1f%%", ((float) highband_quality.oberTerrA)/10);
        cli_printf("      Overlay BER S1B: %3.1f%%", ((float) highband_quality.oberSat1B)/10);
        cli_printf("      Overlay BER S2B: %3.1f%%", ((float) highband_quality.oberSat2B)/10);
        cli_printf("       Overlay BER TB: %3.1f%%", ((float) highband_quality.oberTerrB)/10);
        cli_printf("              C/N S1A: %2.1f dB", ((float)highband_quality.cnSat1A)/4);
        cli_printf("              C/N S2A: %2.1f dB", ((float)highband_quality.cnSat2A)/4);
        cli_printf("              C/N  TA: %2.1f dB", ((float)highband_quality.cnTerrA)/4);
        cli_printf("              C/N S1B: %2.1f dB", ((float)highband_quality.cnSat1B)/4);
        cli_printf("              C/N S2B: %2.1f dB", ((float)highband_quality.cnSat2B)/4);
        cli_printf("              C/N  TB: %2.1f dB", ((float)highband_quality.cnTerrB)/4);
        cli_printf("  RS Errors (words)AB: %3.1f%%", ((float) highband_quality.rSWordErrorRate)/10);
        cli_printf("   RS Errors (words)A: %3.1f%%", ((float) highband_quality.rSWordErrorRateA)/10);
        cli_printf("  RS Errors (words)SA: %3.1f%%", ((float) highband_quality.rSWordErrorRateSatA)/10);
        cli_printf("  RS Errors (words)TA: %3.1f%%", ((float) highband_quality.rSWordErrorRateTerrA)/10);
        cli_printf("    RS Corr (words)SA: %3.1f%%", ((float) highband_quality.rSCorrWordRateSatA)/10);
        cli_printf("    RS Corr (words)TA: %3.1f%%", ((float) highband_quality.rSCorrWordRateTerrA)/10);
        cli_printf("   RS Errors (words)B: %3.1f%%", ((float) highband_quality.rSWordErrorRateB)/10);
        cli_printf("  RS Errors (words)SB: %3.1f%%", ((float) highband_quality.rSWordErrorRateSatB)/10);
        cli_printf("  RS Errors (words)TB: %3.1f%%", ((float) highband_quality.rSWordErrorRateTerrB)/10);
        cli_printf("    RS Corr (words)SB: %3.1f%%", ((float) highband_quality.rSCorrWordRateSatB)/10);
        cli_printf("    RS Corr (words)TB: %3.1f%%", ((float) highband_quality.rSCorrWordRateTerrB)/10);
        cli_printf("TurboWord Err Pipe 0A: %3.1f%%", ((float) highband_quality.turboWordErrorRatePipe0A)/10);
        cli_printf("TurboWord Err Pipe 1A: %3.1f%%", ((float) highband_quality.turboWordErrorRatePipe1A)/10);
        cli_printf("TurboWord Err Pipe 2A: %3.1f%%", ((float) highband_quality.turboWordErrorRatePipe2A)/10);
        cli_printf("TurboWord Err Pipe 3A: %3.1f%%", ((float) highband_quality.turboWordErrorRatePipe3A)/10);
        cli_printf("TurboWord Err Pipe 0B: %3.1f%%", ((float) highband_quality.turboWordErrorRatePipe0B)/10);
        cli_printf("TurboWord Err Pipe 1B: %3.1f%%", ((float) highband_quality.turboWordErrorRatePipe1B)/10);
        cli_printf("TurboWord Err Pipe 2B: %3.1f%%", ((float) highband_quality.turboWordErrorRatePipe2B)/10);
        cli_printf("TurboWord Err Pipe 3B: %3.1f%%", ((float) highband_quality.turboWordErrorRatePipe3B)/10);
        cli_printf("    Tuner Freq Offset: %d Hz", highband_quality.referenceFreqOffset*100);
        cli_printf("                 RSSI: %d dBm", highband_quality.rssi);
        cli_printf("       Demod Freq S1A: %d", highband_quality.demodFreqSat1A);
        cli_printf("       Demod Freq S2A: %d", highband_quality.demodFreqSat2A);
        cli_printf("        Demod Freq TA: %d", highband_quality.demodFreqTerrA);
        cli_printf("       Demod Freq S1B: %d", highband_quality.demodFreqSat1B);
        cli_printf("       Demod Freq S2B: %d", highband_quality.demodFreqSat2B);
        cli_printf("        Demod Freq TB: %d", highband_quality.demodFreqTerrB);
#endif
        
    } else {

        cli_printf("    HB Signal Quality: N/A");
    }

}
#endif 

/*******************************************************************************//**
 *
 * \brief -GEN8 --- LOW BAND SIGNAL QUALITY
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
#if (SXM_USE_GEN8)
static void show_signal_lowband_quality(byte valid, SXMLowBandSignalQuality lowband_quality) {

    UINT8 pipe_i;

    /*********************************/
    /* GEN8 LOWBAND SIGNAL QUALITY   */
    /*********************************/
    if(CLI_ISBITSET(valid,LOWBAND_SIGNAL_QUALITY_VALID_BIT)) {
        
        cli_printf("LB Signal Quality");
        cli_printf("                  mfc: %d", lowband_quality.mfc);
        show_signal_strength_field(lowband_quality.signalStrength);
        show_signal_tuner_status_field(lowband_quality.tunerStatus);
        cli_printf(" Tuner RF AGC backoff: %02x",lowband_quality.rFAGCBackoff);
        cli_printf(" Tuner IF AGC backoff: %02x", lowband_quality.iFAGCBackoff);
        show_signal_lock_statusLB_field(lowband_quality.lockStatus);
        show_signal_olock_status_field(lowband_quality.oLockStatus);
        
#if SXM_USE_FIX
        cli_printf("               BER S1: %d", lowband_quality.berSat1);
        cli_printf("               BER S2: %d", lowband_quality.berSat2);
        cli_printf("                BER T: %d", lowband_quality.berTerr);

        for(pipe_i = 0; pipe_i < sizeof(lowband_quality.oberPipe)/sizeof(lowband_quality.oberPipe[0]); pipe_i++) {
            cli_printf("  Overlay BER Pipe %1d %d", pipe_i, lowband_quality.oberPipe[pipe_i]);
        }
        
        cli_printf("               C/N S1: %d", lowband_quality.cnSat1);
        cli_printf("               C/N S2: %d", lowband_quality.cnSat2);
        cli_printf("                C/N T: %d", lowband_quality.cnTerr);
        cli_printf("    RS Errors (words): %d", lowband_quality.rSWordErrorRate);
        cli_printf("      RS Corr (words): %d", lowband_quality.rsCorrWordRate);
        cli_printf(" TurboWord Err Pipe 0: %d", lowband_quality.turboWordErrorRatePipe0);
        cli_printf(" TurboWord Err Pipe 1: %d", lowband_quality.turboWordErrorRatePipe1);
        cli_printf(" TurboWord Err Pipe 2: %d", lowband_quality.turboWordErrorRatePipe2);
        cli_printf(" TurboWord Err Pipe 3: %d", lowband_quality.turboWordErrorRatePipe3);
        cli_printf("    Tuner Freq Offset: %d", lowband_quality.referenceFreqOffset);
        cli_printf("                 RSSI: %d", lowband_quality.rssi);
        cli_printf("        Demod Freq S1: %d", lowband_quality.demodFreqSat1);
        cli_printf("        Demod Freq S2: %d", lowband_quality.demodFreqSat2);
        cli_printf("         Demod Freq T: %d", lowband_quality.demodFreqTerr);
#else
        cli_printf("               BER S1: %3.1f%%", ((float) lowband_quality.berSat1)/10);
        cli_printf("               BER S2: %3.1f%%", ((float) lowband_quality.berSat2)/10);
        cli_printf("                BER T: %3.1f%%", ((float) lowband_quality.berTerr)/10);
        
        for(pipe_i = 0; pipe_i < sizeof(lowband_quality.oberPipe) / sizeof(lowband_quality.oberPipe[0]); pipe_i++) {
            cli_printf("  Overlay BER Pipe %1d %d", pipe_i, ((float) lowband_quality.oberPipe[pipe_i])/10);
        }
        
        cli_printf("               C/N S1: %2.1f dB",((float) lowband_quality.cnSat1)/4);
        cli_printf("               C/N S2: %2.1f dB",((float) lowband_quality.cnSat2)/4);
        cli_printf("                C/N T: %2.1f dB",((float) lowband_quality.cnTerr)/4);
        cli_printf("    RS Errors (words): %3.1f%%", ((float) lowband_quality.rSWordErrorRate)/4);
        cli_printf("      RS Corr (words): %3.1f%%", ((float) lowband_quality.rsCorrWordRate)/4);
        cli_printf(" TurboWord Err Pipe 0: %3.1f%%", ((float) lowband_quality.turboWordErrorRatePipe0)/4);
        cli_printf(" TurboWord Err Pipe 1: %3.1f%%", ((float) lowband_quality.turboWordErrorRatePipe1)/4);
        cli_printf(" TurboWord Err Pipe 2: %3.1f%%", ((float) lowband_quality.turboWordErrorRatePipe2)/4);
        cli_printf(" TurboWord Err Pipe 3: %3.1f%%", ((float) lowband_quality.turboWordErrorRatePipe3)/4);
        cli_printf("    Tuner Freq Offset: %d Hz", lowband_quality.referenceFreqOffset*100);
        cli_printf("                 RSSI: %d dBm", lowband_quality.rssi);
        cli_printf("        Demod Freq S1: %d", lowband_quality.demodFreqSat1);
        cli_printf("        Demod Freq S2: %d", lowband_quality.demodFreqSat2);
        cli_printf("         Demod Freq T: %d", lowband_quality.demodFreqTerr);
#endif
        
    } else {

        cli_printf("    LB Signal Quality: N/A");
    }

}
#endif

/*******************************************************************************//**
 *
 * \brief - GEN7 --- HIGH BAND SIGNAL QUALITY
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
#if (!SXM_USE_GEN8)
static void show_signal_quality(byte valid, SXMSignalQuality quality) {

    /*********************************/
    /* GEN7 HIGHBAND SIGNAL QUALITY   */
    /*********************************/
    if(CLI_ISBITSET(valid,SIGNAL_QUALITY_VALID_BIT)) {

         cli_printf("Signal Quality");
         show_signal_strength_field(quality.signal_strength);
         show_signal_tuner_status_field(quality.tuner_status);
         show_signal_lock_statusA_field(quality.ensa_lock_status);
         show_signal_lock_statusB_field(quality.ensb_lock_status);

#if SXM_USE_FIX
         cli_printf("               BER S1: %d", quality.ber_s1);
         cli_printf("               BER S2: %d", quality.ber_s2);
         cli_printf("                BER T: %d", quality.ber_t);
         cli_printf("              C/N S1A: %d", quality.cn_s1a);
         cli_printf("              C/N S2A: %d", quality.cn_s2a);
         cli_printf("              C/N S1B: %d", quality.cn_s1b);
         cli_printf("              C/N S2B: %d", quality.cn_s2b);
         cli_printf("    RS Errors (words): %d", quality.rse_words);
         cli_printf("    RS Errors (s-sym): %d", quality.rse_sat_symb);
         cli_printf("    RS Errors (t-sym): %d", quality.rse_terr_symb);
         cli_printf("    Tuner Freq Offset: %d", quality.tuner_freq_off);
         cli_printf("                 RSSI: %d", quality.rssi);
#else
         cli_printf("               BER S1: %3.1f%%", ((float) quality.ber_s1)/10);
         cli_printf("               BER S2: %3.1f%%", ((float) quality.ber_s2)/10);
         cli_printf("                BER T: %3.1f%%", ((float) quality.ber_t)/10);
         cli_printf("              C/N S1A: %2.1f dB", ((float)quality.cn_s1a)/4);
         cli_printf("              C/N S2A: %2.1f dB", ((float)quality.cn_s2a)/4);
         cli_printf("              C/N S1B: %2.1f dB", ((float) quality.cn_s1b)/4);
         cli_printf("              C/N S2B: %2.1f dB", ((float)quality.cn_s2b)/4);
         cli_printf("    RS Errors (words): %3.1f%%", ((float)quality.rse_words)/10);
         cli_printf("    RS Errors (s-sym): %3.1f%%", ((float)quality.rse_sat_symb)/10);
         cli_printf("    RS Errors (t-sym): %3.1f%%", ((float)quality.rse_terr_symb)/10);
         cli_printf("    Tuner Freq Offset: %d Hz", quality.tuner_freq_off*100);
         cli_printf("                 RSSI: %d dBm", quality.rssi);
#endif

    } else {

        cli_printf("       Signal Quality: N/A");
    }

}
#endif

/*******************************************************************************//**
 *
 * \brief - GEN7 --- OVERLAY BAND SIGNAL QUALITY
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
#if (!SXM_USE_GEN8)
static void show_overlay_quality(byte valid, SXMOverlaySignalQuality overlay_quality) {

    /*********************************/
    /* GEN7 OVERLAY SIGNAL QUALITY   */
    /*********************************/
    if(CLI_ISBITSET(valid,OVERLAY_SIGNAL_QUALITY_VALID_BIT)) {
        cli_printf("Overlay Signal Quality");
        show_signal_olock_status_field(overlay_quality.receiver_state);

#if SXM_USE_FIX
        cli_printf("             OBER S1A: %d", overlay_quality.ober_s1a);
        cli_printf("             OBER S2A: %d", overlay_quality.ober_s2a);
        cli_printf("              OBER TA: %d", overlay_quality.ober_ta);
        cli_printf("             OBER S1B: %d", overlay_quality.ober_s1b);
        cli_printf("             OBER S2B: %d", overlay_quality.ober_s2b);
        cli_printf("              OBER TB: %d", overlay_quality.ober_tb);
        cli_printf("   TurboWord Error 0A: %d", overlay_quality.pipe_0a);
        cli_printf("   TurboWord Error 1A: %d", overlay_quality.pipe_1a);
        cli_printf("   TurboWord Error 2A: %d", overlay_quality.pipe_2a);
        cli_printf("   TurboWord Error 0B: %d", overlay_quality.pipe_0b);
        cli_printf("   TurboWord Error 1B: %d", overlay_quality.pipe_1b);
        cli_printf("   TurboWord Error 2B: %d", overlay_quality.pipe_2b);
#else
        cli_printf("             OBER S1A: %3.1f%%", ((float) overlay_quality.ober_s1a)/10);
        cli_printf("             OBER S2A: %3.1f%%", ((float) overlay_quality.ober_s2a)/10);
        cli_printf("              OBER TA: %3.1f%%", ((float) overlay_quality.ober_ta)/10);
        cli_printf("             OBER S1B: %3.1f%%", ((float) overlay_quality.ober_s1b)/10);
        cli_printf("             OBER S2B: %3.1f%%", ((float) overlay_quality.ober_s2b)/10);
        cli_printf("              OBER TB: %3.1f%%", ((float) overlay_quality.ober_tb)/10);
        cli_printf("   TurboWord Error 0A: %3.1f%%", ((float) overlay_quality.pipe_0a)/10);
        cli_printf("   TurboWord Error 1A: %3.1f%%", ((float) overlay_quality.pipe_1a)/10);
        cli_printf("   TurboWord Error 2A: %3.1f%%", ((float) overlay_quality.pipe_2a)/10);
        cli_printf("   TurboWord Error 0B: %3.1f%%", ((float) overlay_quality.pipe_0b)/10);
        cli_printf("   TurboWord Error 1B: %3.1f%%", ((float) overlay_quality.pipe_1b)/10);
        cli_printf("   TurboWord Error 2B: %3.1f%%", ((float) overlay_quality.pipe_2b)/10);

#endif

    } else {

        cli_printf("Ovrlay Signal Quality: N/A");
    }

}
#endif

/*******************************************************************************//**
 *
 * \brief - GEN7 and GEN8  --- display the signal quality parameters 
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
void show_signal(SXMSignal *m) {

    /*********************************/
    /* OVERALL  SIGNAL QUALITY              */
    /*********************************/
    cli_printf("Signal Status Monitor");
    show_signal_valid_field(m->valid);
    show_signal_bar_field(m->valid,m->bars);
    show_signal_antenna_state_field(m->valid,m->antenna); 
#if (SXM_USE_GEN8)
    show_signal_antenna_aim_field(m->valid,m->HbAim1,m->LbAim1);
#else
    show_signal_antenna_aim_field(m->valid, m->aim1, m->aim2);
#endif
    show_signal_audio_presence_field(m->valid,m->audio_presence);


#if (SXM_USE_GEN8)
    /*********************************/
    /* GEN8 SIGNAL QUALITY                    */
    /*********************************/
    /* decoder signal status */
    show_signal_decoder_field(m->valid,m->decoderType,m->decoderMonoStereo,m->decoderConfigBitRate,m->decoderError);

    /* High Band Signal Quality */
    show_signal_highband_quality(m->valid,m->highband_quality);

     /* Low Band Signal Quality  */
     show_signal_lowband_quality(m->valid,m->lowband_quality);
     
#else

    /*********************************/
    /* GEN7 SIGNAL QUALITY                    */
    /*********************************/
    /* decoder signal status */
    if(CLI_ISBITSET(m->valid,DECODER_BITRATE_VALID_BIT))
        cli_printf("      Decoder Bitrate: %d", m->bitrate);
    else
        cli_printf("      Decoder Bitrate: N/A");

    /* Signal Quality */
    show_signal_quality(m->valid,m->quality);

    /* overlay signal quality */
    show_overlay_quality(m->valid,m->overlay_quality);

#endif

}

#if (SXM_USE_GEN8)
/*******************************************************************************//**
 *
 * \brief - GEN8  --- display the authorization status
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
void show_auth_status(SXMAuthStatus *m) {
    cli_printf("Authorization Status");
    cli_printf("                     aSID1: 0x%x", m->aSID1);
    cli_printf("           aSID1SlotStatus: 0x%x", m->aSID1SlotStatus);
    cli_printf("                     aSID2: 0x%x", m->aSID2);
    cli_printf("           aSID2SlotStatus: 0x%x", m->aSID2SlotStatus);
}

/*******************************************************************************//**
 *
 * \brief - GEN8  --- display the authorization detailed status
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
void show_auth_detailed_status(SXMAuthDetailedStatus *m) {
    cli_printf("Authorization Detailed Status");
    cli_printf("              globalStatus: 0x%x", m->globalStatus);
    cli_printf("          defaultSidVector:");
    show_byte_array_data(m->defaultSidVector, sizeof(m->defaultSidVector), 16);
    cli_printf("          defaultDmiVector:");
    show_byte_array_data(m->defaultDmiVector, sizeof(m->defaultDmiVector), 16);
    cli_printf("                     aSid1: 0x%x", m->aSid1);
    cli_printf("           aSid1SlotStatus: 0x%x", m->aSid1SlotStatus);
    cli_printf("            aSid1SidVector:");
    show_byte_array_data(m->aSid1SidVector, sizeof(m->aSid1SidVector), 16);
    cli_printf("            aSid1DmiVector:");
    show_byte_array_data(m->aSid1DmiVector, sizeof(m->aSid1DmiVector), 16);
    cli_printf("                     aSid2: 0x%x", m->aSid1);
    cli_printf("           aSid2SlotStatus: 0x%x", m->aSid1SlotStatus);
    cli_printf("            aSid2SidVector:");
    show_byte_array_data(m->aSid2SidVector, sizeof(m->aSid2SidVector), 16);
    cli_printf("            aSid2DmiVector:");
    show_byte_array_data(m->aSid2DmiVector, sizeof(m->aSid2DmiVector), 16);
}

static char *show_update_apply_status_test(SXM_APPLY_STATUS_FILE_STATUS fileStatus) {
    char *stringToPrint = NULL;

    switch (fileStatus) {
    case SXM_FILESTATE_FAIL:
        stringToPrint = "Update Failed";
        break;
    case SXM_FILESTATE_SUCCESS:
        stringToPrint = "Update Succeeded";
        break;
    case SXM_FILESTATE_NOT_ATTEMPTED:
        stringToPrint = "Update Not Attempted";
        break;
    case SXM_FILESTATE_INVALID:
        stringToPrint = "File Invalid";
        break;
    default:
        stringToPrint = "Unknown Status code";
    }
    return stringToPrint;
}

static char *show_update_module_packet_error(UINT8 error) {
    char *stringToPrint = NULL;

    switch (error) {
    case FWU_NOT_IN_PROGRESS_CMD_INVALID:
        stringToPrint = "Command Invalid";
        break;
    case FWU_ABORTED_INVALID_HDR_START_BYTES:
        stringToPrint = "Invalid Header Start Bytes";
        break;
    case FWU_ABORTED_INVALID_HDR_END_BYTES:
        stringToPrint = "Invalid Header End Bytes";
        break;
    case FWU_ABORTED_UNKNOWN_BINARY_TYPE:
        stringToPrint = "Unknown Binary Type";
        break;
    case FWU_ABORTED_INVALID_HDR_NUM_OF_BYTES:
        stringToPrint = "Invalid Header Number of Bytes";
        break;
    case FWU_ABORTED_HDR_NUM_OF_BYTES_DISPATCH_MISMATCH:
        stringToPrint = "Mismatch of Header Number of Bytes";
        break;
    case FWU_ABORTED_HDR_CHECKSUM_INVALID:
        stringToPrint = "Invalid Header Checksum";
        break;
    case FWU_ABORTED_FIRMWARE_CHECKSUM_INVALID:
        stringToPrint = "Invalid FW Checksum";
        break;
    case FWU_ABORTED_MISSING_MOD_RESET:
        stringToPrint = "Missing Module Reset";
        break;
    case FWU_ABORTED_INVALID_BINARY_HEADER_VERSION:
        stringToPrint = "Invalid Header Version";
        break;
    case FWU_ABORTED_INVALID_BINARY_HEADER_VARIABLE_FIELD:
        stringToPrint = "Invalid Header Variable Field";
        break;
    case FWU_ABORTED_DIGITAL_SIG_MISSING_FROM_BINARY_HEADER:
        stringToPrint = "Missing Signature from Binary Header";
        break;
    case FWU_ABORTED_INVALID_NUMBER_OF_HEADER_BYTES:
        stringToPrint = "Invalid Number of header bytes";
        break;
    case SXM_APPLY_PKT_ERR_DEFAULT:
        stringToPrint = "No error";
        break;
    default:
        stringToPrint = "Unknown Error";
        break;
    }
    return stringToPrint;
}

/*******************************************************************************//**
 *
 * \brief - GEN8  --- display the FWU Apply status
 * *
 * \param[in]   m   Pointer to the structure containing the status
 *
 * \retval
 *
 ********************************************************************************/
void show_update_apply_status(APPLY_STATUS_TYPE *m) {
    switch (m->state) {
    case SXM_USTATE_DONE:
            cli_printf("Host Update: State = Done");
            break;
    case SXM_USTATE_IDLE:
            cli_printf("Host Update: State = Idle, No update applied");
            break;
    case SXM_USTATE_APPLYING:
            cli_printf("Host Update: State = Applying");
            break;
    case SXM_USTATE_PREEMPTED:
            cli_printf("Host Update: State = Update preempted by another successful update");
            break;
    case SXM_USTATE_WAITING:
            cli_printf("Host Update: State = Waiting for another update already in progress");
            break;
    default:
            cli_printf("Host Update: State = Unknown, Invalid value returned");
        
    }
    cli_printf("Fail Code = %d", m->fail_code);
    cli_printf("COP File = %s", m->COPFileName);
    cli_printf("COP %% complete = %d", m->COPFileComplete/10);
    cli_printf("COP Status = %s", show_update_apply_status_test(m->COPFileStatus));
    cli_printf("COP Dispatch Packet Error Code = %s", show_update_module_packet_error(m->ModFwuCopErrorCode));
    cli_printf("CAP File = %s", m->CAPFileName);
    cli_printf("CAP %% complete = %d", m->CAPFileComplete/10);
    cli_printf("CAP Status = %s", show_update_apply_status_test(m->CAPFileStatus));
    cli_printf("CAP Dispatch Packet Error Code = %s", show_update_module_packet_error(m->ModFwuCapErrorCode));

}

void show_byte_array_data(UINT8 *vData, UINT32 vSize, UINT8 bytesPerLine) {
    UINT32 i, j;
    char *pString;
    char pString1[16];

    if ((pString = (char *)sxe_malloc((size_t)bytesPerLine * 16)) != NULL) {
        for (i = 0; i < vSize / bytesPerLine; i++) {
            pString[0] = 0;
            for (j = 0; j < bytesPerLine; j++) {
                sxm_sprintf(pString1, " 0x%02x", vData[i*bytesPerLine + j]);
                strcat(pString, pString1);
            }
            cli_printf("%s", pString);
        }
    }

    if (pString != NULL) {
        sxe_free(pString);
    }
}
#endif

/*******************************************************************************//**
 *
 * \brief - GEN7 and GEN8  --- display the signal quality parameters 
 * *
 * \param[in]
 * \param[in]
 *
 * \retval
 *
 ********************************************************************************/
void show_signal_bar_antenna(SXMSignal *m) {

    /*********************************/
    /* OVERALL  SIGNAL QUALITY              */
    /*********************************/
    /* Is there any least the bar or the antenna monitor valid ? */
    if(CLI_ISBITSET(m->valid,SIGNAL_STATUS_BARS_ANTENNA_VALID_BIT)) {
        cli_printf("Signal Bar/Antenna Monitor");
        show_signal_bar_field(m->valid,m->bars);
        show_signal_antenna_state_field(m->valid,m->antenna); 
    }
}

void show_status(SXMStatus *m) {
    cli_printf("Status");

    if (m->service == SXM_SERVICE_OK) {
        cli_printf("    Service State: %d (Service is running)", m->service);
    } else if (m->service == SXM_SERVICE_STOPPED) {
        cli_printf("    Service State: %d (Service is stopped)", m->service);
    } else {
        cli_printf("    Service State: %d", m->service);
    }

    if (m->substate == SXM_SUBS_NONE) {
        cli_printf("     Subscription: %d (NOT Subscribed)", m->substate);
    } else if (m->substate == SXM_SUBS_PARTIAL) {
        cli_printf("     Subscription: %d (Partially Subscribed)", m->substate);
    } else if (m->substate == SXM_SUBS_FULL) {
        cli_printf("     Subscription: %d (Fully Subscribed)", m->substate);
    } else if (m->substate == SXM_SUBS_UNKNOWN) {
        cli_printf("     Subscription: %d (Subscription status not known)", m->substate);
    } else {
        cli_printf("     Subscription: %d", m->substate);
    }
}

#if (SXM_USE_FCADS8)
void show_fcads8_status(SXMStatus *m) {
	cli_printf("Status");

	if (m->service == SXM_SERVICE_OK) {
		cli_printf("    Service State: %d (Service is running)", m->service);
	}
	else if (m->service == SXM_SERVICE_STOPPED) {
		cli_printf("    Service State: %d (Service is stopped)", m->service);
	}
	else {
		cli_printf("    Service State: %d", m->service);
	}
}

void show_fcads8_progress(SXMModuleFCADS8ProgressObject *pFcads8Progress) {

	/* show progress */
    switch (pFcads8Progress->progress.state)
    {
    case FCADS8_STATE_IN_PROGRESS:
        cli_printf("State: FCADS8_STATE_IN_PROGRESS");
        break;
    case FCADS8_STATE_COMPLETED_SUCCESSFULLY:
        cli_printf("State: FCADS8_STATE_COMPLETED_SUCCESSFULLY");
        break;
    default:
        cli_printf("State: ?????????????");
    }

	cli_printf("Container loaded: %d of %d, length: %d bytes",
		pFcads8Progress->progress.numContainers,
		pFcads8Progress->progress.totalContainers,
		pFcads8Progress->progress.length);

	cli_printf("=======================================================");
}
#endif

#if (SXM_USE_FWU)
void show_fwu_status(SXMStatus *m) {
    cli_printf("Status");

    if (m->service == SXM_SERVICE_OK) {
        cli_printf("    Service State: %d (Service is running)", m->service);
    } else if (m->service == SXM_SERVICE_STOPPED) {
        cli_printf("    Service State: %d (Service is stopped)", m->service);
    } else {
        cli_printf("    Service State: %d", m->service);
    }
}

void show_fwu_progress(int percentCompleted) {
    cli_printf("FWU Progress");
    cli_printf("     Percentage Completed : %3.1f%%", percentCompleted / 10.0);
}
#endif

/*******************************************************************************
 *
 * Function    :  show_subscription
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
void show_subscription(SXMSubscription *m) {
    cli_printf("Subscription: code %d", m->code);
   

#if (SXM_USE_GEN8)
	cli_printf("    Radio Id: %s", m->idString);
    if(m->extended_status == 0) {
        cli_printf("      Status: %d - NOT SUBSCRIBED",  m->status);
    } else if(m->extended_status == 1){
        cli_printf("      Status: %d - SUBSCRIBED",  m->status);
    } else {
           cli_printf("      Status: %d",  m->status);
    }

    cli_printf("        IVSM: 0x%02x%02x%02x%02x%02x",
               m->ivsm_id[4], m->ivsm_id[3], m->ivsm_id[2],
               m->ivsm_id[1], m->ivsm_id[0]);
    if(m->extended_status == 0) {
            cli_printf("   ExtStatus: %u - AUDIO NOT SUBSCRIBED", m->extended_status);
    } else {
            cli_printf("   ExtStatus: %u - AUDIO SUBSCRIBED", m->extended_status);
    }
    
#else
	cli_printf("    Radio Id: %s", m->id);
    cli_printf("      Status: %d",  m->status);
    cli_printf("      Reason: %d", m->reason);
    cli_printf("     Expires: %02d/%02d/%02d", m->month, m->day, m->year);
    cli_printf("        Text: %s", m->text);
    cli_printf("       Phone: %s", m->phone);
    cli_printf("        IVSM: 0x%x", m->ivsm_id);
    cli_printf("   ExtStatus: %u", m->extended_status);
#endif

}

#if (!SXM_USE_GEN8)
static void show_sub_notification(SXMSubscriptionNotification *m) {
    cli_printf("\tShort Message: %s\n", m->shortmessage);
    cli_printf("\tShort Number:   %s\n", m->shortphone);
    cli_printf("\tLong Message: %s\n", m->longmessage);
    cli_printf("\tLong Number:   %s\n", m->longphone);
}
#endif

void show_time(SXMTime *m) {
    cli_printf("Time: %02d:%02d:%02d %02d/%02d/%4d",
        m->hour, m->min, m->sec, m->mon, m->day, m->year);
}

void show_action_object(SXM_WBMD_ACT *pAction) {
    int i;
    static UINT8 actParamValidBit[] = {
        SXM_WBMD_ACT_PARAM0_VALID,
        SXM_WBMD_ACT_PARAM1_VALID,
        SXM_WBMD_ACT_PARAM2_VALID,
        SXM_WBMD_ACT_PARAM3_VALID,
        SXM_WBMD_ACT_PARAM4_VALID,
        SXM_WBMD_ACT_PARAM5_VALID,
        SXM_WBMD_ACT_PARAM6_VALID,
        SXM_WBMD_ACT_PARAM7_VALID
    };

    cli_printf("** Action Object (sid: %d)**",  SXM_GET_MREF_WSID(pAction->mRef));
    cli_printf("          mRef: %d", pAction->mRef);
    cli_printf("        actionCode: %d", pAction->actionCode);
    
    for (i = 0; i < MAX_ACTION_PARAM_COUNT; i++) {
        if (pAction->valid & (1<<actParamValidBit[i])) {
            cli_printf("     actionParam %d: %s", i, pAction->actionParam[i]);
        } else {
            cli_printf("     actionParam %d: %s", i, "NONE");
        }
    }
}

Value *cli_show_value(Value *v)
{
    if (v->subtype == VALUE_OBJECT_POINT)
        show_point((SXMPoint*)v->v.p);
    else if  (v->subtype == VALUE_OBJECT_MBR)
        show_mbr((SXMMBR*)v->v.p);
    else if  (v->subtype == VALUE_OBJECT_STATUS)
        show_status((SXMStatus*)v->v.p);
    else if (v->subtype == VALUE_OBJECT_RADIO) {
#if (!SXM_USE_GEN8)
        show_radio((SXMRadio*)v->v.p);
#endif
    }

    return v;
}

#if(!SXM_USE_GEN8 || SXM_USE_GMD)
void show_league(SXMLeague *pLeague) {


    cli_printf("League Id: %d", pLeague->id);
    cli_printf("Sports Flash Enabled: %d", pLeague->sfe);
    cli_printf("Sports League Tears: %d", pLeague->sft);
    cli_printf("League Short Name: %s", pLeague->sn);
    cli_printf("League Long Name: %s", pLeague->ln);
    cli_printf("League Type: %s\n", pLeague->lt);

}
#endif   

#if(!SXM_USE_GEN8 || SXM_USE_GMD)
void show_team(SXMTeam *pTeam) {

    cli_printf("Team Id: %d", pTeam->id);
    cli_printf("Team Abbreviation: %s", pTeam->sn);
    cli_printf("Team Nickname: %s", pTeam->mn);
    cli_printf("Team Name: %s", pTeam->ln);
    cli_printf("League Id's: %d", pTeam->sports);
    cli_printf("Team Tiers: %d\n", pTeam->tiers);
}
#endif

void show_audio_errno(const SXMAudioErrno *err) {
    SXMSdkfilesServicesFilter filtermask = SXM_SDKFILES_SERVICES_FILTER_NONE; 

    switch (err->type) {
        case SXM_AUDIO_ERRNO_TYPE_NONE: {
            cli_puts("No audio errors");
        }
        break;
        case SXM_AUDIO_ERRNO_TYPE_START: {
            const char *comp = "(unknown)";
            
            /* Discovering SDKFiles filter mask */
            filtermask = sxm_audio_map_resources_type(err->data.audioStart.component);

            switch (err->data.audioStart.component) {
                case SXM_AUDIO_STC_NONE: {
                    comp = "NONE";
                }
                break;
                case SXM_AUDIO_STC_INIT: {
                    comp = "Initialization";
                }
                break;
                case SXM_AUDIO_STC_START: {
                    comp = "Internal Start";
                }
                break;
                case SXM_AUDIO_STC_GMD: {
                    comp = "Global Metadata";
                }
                break;
                case SXM_AUDIO_STC_WBMD: {
                    comp = "WideBand Metadata";
                }
                break;
                case SXM_AUDIO_STC_CCLOGO: {
                    comp = "Channel Logos";
                }
                break;
                case SXM_AUDIO_STC_BCATIMAGE: {
                    comp = "BCat Images";
                }
                break;
                case SXM_AUDIO_STC_SPORTSLOGOS: {
                    comp = "Sports Logos";
                }
                break;
                case SXM_AUDIO_STC_PIX: {
                    comp = "PIX";
                }
                break;
            }

            cli_printf("Audio start error (type %d): %s (%d) with %s",
                err->type, comp, err->data.audioStart.component,
                sxm_sdk_format_result(err->data.audioStart.code)
            );
            if (filtermask != SXM_SDKFILES_SERVICES_FILTER_NONE) {
                cli_printf("SDKFiles filter mask for DB recovery: 0x%08X", filtermask);
            }
        }
        break;
        default: {
            cli_printf("Unknown type %d", err->type);
        }
        break;
    }
    return;
}

#if (!SXM_USE_GEN8)
static void show_ip_device_auth(const SXMIPDeviceAuth *pIpDevAuth) {
    const byte *start = &pIpDevAuth->ChallengeResponse[0],
               *end =   &pIpDevAuth->ChallengeResponse[sizeof(pIpDevAuth->ChallengeResponse)];
    printf("ChallengeResponse:");
    while (start < end) {
        printf("%02X ", *start);
        ++start;
    }
}


static void show_auth_state(const SXMAuthState *pAuthState) {
    const byte *start = &pAuthState->AuthStatePellet[0],
        *end =   &pAuthState->AuthStatePellet[sizeof(pAuthState->AuthStatePellet)];
    printf("AuthStatePellet:");
    while (start < end) {
        printf("%02X ", *start);
        ++start;
    }
}
#endif
#if SXM_USE_WBMD

/****************************************/
/* Wide Band Metadata Display functions */
/****************************************/
static void show_wbmd_table_state(UINT8 state)
{
    switch(state) {
        case SXM_WBMD_TABLE_STATE_NOT_AVAIL:
            cli_printf("...................table state: NOT AVAILABLE"); 
            break;
       case SXM_WBMD_TABLE_STATE_COLLECTING:
           cli_printf("....................table state: COLLECTING"); 
            break;
        case SXM_WBMD_TABLE_STATE_AVAIL:
            cli_printf("...................table state: AVAILABLE"); 
             break;
       default:
            cli_printf("...................table state: %d", state);
            break;
        }
}

void show_ch_table_header(SXM_WBMD_CHANNEL_HEADER *pChTableHeader) {
    cli_printf("------------------------------------------------------"); 

    if (CLI_ISBITSET(pChTableHeader->valid, SXM_CH_HDR_MAX_BACK_SKIP_VALID)) {
        cli_printf("          max back skip:  %d", pChTableHeader->maxBackSkip);
    } else {
        cli_printf("          max back skip:  N/A");
    }
    if (CLI_ISBITSET(pChTableHeader->valid, SXM_CH_HDR_MAX_FWD_SKIP_VALID)) {
        cli_printf("       max forward skip:  %d",  pChTableHeader->maxFwdSkip);
    } else {
        cli_printf("       max forward skip:  N/A");
    }
    if (CLI_ISBITSET(pChTableHeader->valid, SXM_CH_HDR_BACK_SKIP_DUR_VALID)) {
        cli_printf("     back skip duration:  %d",  pChTableHeader->backSkipDur);
    } else {
        cli_printf("     back skip duration:  N/A");
    }
    if (CLI_ISBITSET(pChTableHeader->valid, SXM_CH_HDR_FWD_SKIP_DUR_VALID)) {
        cli_printf("  forward skip duration:  %d",  pChTableHeader->fwdSkipDur);
    } else {
        cli_printf("  forward skip duration:  N/A");
    }
    if (CLI_ISBITSET(pChTableHeader->valid, SXM_CH_HDR_MAX_LOVED_SONG_DUR_VALID)) {
        cli_printf("max loved song duration:  %d",   pChTableHeader->maxLovedSongsDur);
    } else {
        cli_printf("max loved song duration:  N/A");
    }
    if (CLI_ISBITSET(pChTableHeader->valid, SXM_CH_HDR_MAX_LOVED_SONG_CNT_VALID)) {
        cli_printf("   max loved song count:  %d",   pChTableHeader->maxLovedSongCount);
    } else {
        cli_printf("   max loved song count:  N/A");
    }
    if (CLI_ISBITSET(pChTableHeader->valid, SXM_CH_HDR_RECOMMENDATION_VALUES_VALID)) {
        UINT32 idx;
        cli_printf("  recommendation values: ");
        for (idx = 0U; idx < pChTableHeader->recommendationValuesCount; ++idx) {
            cli_printf("               %2u : %u",
                idx, (UINT32)pChTableHeader->recommendationValues[idx]);
        }
    }
    else {
        cli_printf("  recommendation values:  N/A");
    }

    cli_printf("------------------------------------------------------");  
}

void show_ch_table_entry(SXM_WBMD_CHANNEL_ENTRY *pChTableEntry)
{
    cli_printf("------------------------------------------------------");

    if (CLI_ISBITSET(pChTableEntry->valid, SXM_CH_WSID_VALID)) {
        cli_printf("                    sid:  %d", pChTableEntry->sid);    
    } else {
        cli_printf("                    sid:  N/A");
    }
    if (CLI_ISBITSET(pChTableEntry->valid, SXM_CH_NUMBER_VALID)) {
        cli_printf("         channel number:  %d", pChTableEntry->chnNum);    
    } else {
        cli_printf("         channel number:  N/A");
    }
    if (CLI_ISBITSET(pChTableEntry->valid, SXM_CH_NAME_VALID)) {
        cli_printf("           channel name:  \"%s\"", pChTableEntry->chnName);   
    } else {
        cli_printf("           channel name:  N/A");
    }
    if (CLI_ISBITSET(pChTableEntry->valid, SXM_CH_SHORT_NAME_VALID)) {
        cli_printf("     short channel name:  \"%s\"", pChTableEntry->chnShortName);   
    } else {
        cli_printf("     short channel name:  N/A");
    }
    if (CLI_ISBITSET(pChTableEntry->valid, SXM_CH_DESC_VALID)) {
        cli_printf("    channel description:  \"%s\"", pChTableEntry->chnDesc);
    } else {
        cli_printf("    channel description:  N/A");
    }
    if (CLI_ISBITSET(pChTableEntry->valid, SXM_CH_AFFINITY2_VALID)) {
      uint i;
      for(i = 0; i < (sizeof(pChTableEntry->aff2)/sizeof(pChTableEntry->aff2[0])); i=i+2) {
        if (pChTableEntry->aff2[i] != 0) {
            cli_printf("   channel affinity2(%d):  wsid = %3d aff = %3d",(i/2),pChTableEntry->aff2[i], pChTableEntry->aff2[i+1]);
        }
      }
    } else {
        cli_printf("       channel affinity:  N/A");
    }
    if (CLI_ISBITSET(pChTableEntry->valid, SXM_CH_XL_VALID)) {
        cli_printf("                     xL:  %d", pChTableEntry->xL);
    } else {
        cli_printf("                     xL:  N/A");
    }
    if (CLI_ISBITSET(pChTableEntry->valid, SXM_CH_LIST_ORDER_VALID)) {
        cli_printf("     channel list order:  %d", pChTableEntry->chnListOrder);
    } else {
        cli_printf("     channel list order:  N/A");
    }
    if (CLI_ISBITSET(pChTableEntry->valid, SXM_CH_PLAY_ON_SEL_VALID)) {
        cli_printf("         play on select:  %d", pChTableEntry->playOnSelect);
    } else {
        cli_printf("         play on select:  N/A");
    }
    if (CLI_ISBITSET(pChTableEntry->valid, SXM_CH_CONTENT_TYPE_VALID)) {
        cli_printf("   channel content type:  %d", pChTableEntry->chnConType);
    } else {
        cli_printf("   channel content type:  N/A");
    }
    if (CLI_ISBITSET(pChTableEntry->valid, SXM_CH_IR_NAV_CLASS_VALID)) {
        cli_printf("    ir navigation class:  %d", pChTableEntry->iRNavClass);
    } else {
        cli_printf("    ir navigation class:  N/A");
    }
    if (CLI_ISBITSET(pChTableEntry->valid, SXM_CH_LANGUAGE_VALID)) {
        cli_printf("               language:  %d", pChTableEntry->lang);
    } else {
        cli_printf("               language:  N/A");
    }
    if (CLI_ISBITSET(pChTableEntry->valid, SXM_CH_PRIMARY_CAT_VALID)) {
        cli_printf("       primary category:  %d", pChTableEntry->primaryCat);
    } else {
        cli_printf("       primary category:  N/A");
    }
    if (CLI_ISBITSET(pChTableEntry->valid, SXM_CH_TXT1_VALID)) {
        cli_printf("         channel text 1:  %s", pChTableEntry->chnTxt1);
    } else {
        cli_printf("         channel text 1:  N/A");
    }
    if (CLI_ISBITSET(pChTableEntry->valid, SXM_CH_SHORT_DESC_VALID)) {
        cli_printf("         channel short desc:  %s", pChTableEntry->chnShortDesc);
    } else {
        cli_printf("         channel short desc:  N/A");
    }
    if (CLI_ISBITSET(pChTableEntry->valid, SXM_CH_AFLAGS_VALID)) {
        cli_printf("                 aflags:  %d", pChTableEntry->aflags);
        if (CLI_ISBITSET(pChTableEntry->aflags, SXM_CH_AFLAGS_FREE_TO_AIR_BIT)) {
            cli_printf("           aflags(bit3):  FREE TO AIR INDICATOR");
        }
        if (CLI_ISBITSET(pChTableEntry->aflags, SXM_CH_AFLAGS_FAST_SUPPORTED_BIT)) {
            cli_printf("           aflags(bit2):  FAST FEATURE SUPPORTED (only for GEN8 module)");
        }
        if (CLI_ISBITSET(pChTableEntry->aflags, SXM_CH_AFLAGS_DISALLOW_IR_NAV_BIT)) {
            cli_printf("           aflags(bit1):  DISALLOW IR NAV (only for GEN7 module)");
        }
        if (CLI_ISBITSET(pChTableEntry->aflags, SXM_CH_AFLAGS_UNSUPPORTED_BIT)) {
            cli_printf("           aflags(bit0):  UNSUPPORTED CHANNEL (only for GEN8 module)");
        }

    } else {
        cli_printf("                 aflags:  N/A");
    }
    cli_printf("------------------------------------------------------");  
}

#if SXM_USE_WBMD_EXT_IP

void show_ext_ch_table_entry(SXM_WBMD_EXT_CHANNEL_ENTRY *pExtChTableEntry) {
    cli_printf("------------------------------------------------------");

    if (CLI_ISBITSET(pExtChTableEntry->valid, SXM_EXT_CH_ESID_VALID)) {
        cli_printf("                   esid:  %d", pExtChTableEntry->eSid);
    } else {
        cli_printf("                    sid:  N/A");
    }
    if (CLI_ISBITSET(pExtChTableEntry->valid, SXM_EXT_CH_NUMBER_VALID)) {
        cli_printf("     ext channel number:  %d", pExtChTableEntry->chnNum);
    } else {
        cli_printf("     ext channel number:  N/A");
    }
    if (CLI_ISBITSET(pExtChTableEntry->valid, SXM_EXT_CH_NAME_VALID)) {
        cli_printf("       ext channel name:  \"%s\"", pExtChTableEntry->chnName);
    } else {
        cli_printf("       ext channel name:  N/A");
    }
    if (CLI_ISBITSET(pExtChTableEntry->valid, SXM_EXT_CH_DESC_VALID)) {
        cli_printf("ext channel description:  \"%s\"", pExtChTableEntry->chnDesc);
    } else {
        cli_printf("ext channel description:  N/A");
    }
    if (CLI_ISBITSET(pExtChTableEntry->valid, SXM_EXT_CH_LIST_ORDER_VALID)) {
        cli_printf(" ext channel list order:  %d", pExtChTableEntry->chnListOrder);
    } else {
        cli_printf(" ext channel list order:  N/A");
    }    
    if (CLI_ISBITSET(pExtChTableEntry->valid, SXM_EXT_CH_LANGUAGE_VALID)) {
        cli_printf("           ext language:  %d", pExtChTableEntry->lang);
    } else {
        cli_printf("           ext language:  N/A");
    }
    if (CLI_ISBITSET(pExtChTableEntry->valid, SXM_EXT_CH_CAT_ID_VALID)) {
        cli_printf("   ext primary category:  %d", pExtChTableEntry->categoryId);
    } else {
        cli_printf("   ext primary category:  N/A");
    }
    if (CLI_ISBITSET(pExtChTableEntry->valid, SXM_EXT_CH_TXT1_VALID)) {
        cli_printf("     ext channel text 1:  %s", pExtChTableEntry->chnTxt1);
    } else {
        cli_printf("     ext channel text 1:  N/A");
    }
    if (CLI_ISBITSET(pExtChTableEntry->valid, SXM_EXT_CH_SDESC_VALID)) {
        cli_printf("     ext ch short desc:  \"%s\"", pExtChTableEntry->chnSDesc);
    } else {
        cli_printf("     ext ch short desc::  N/A");
    }
    if (CLI_ISBITSET(pExtChTableEntry->valid, SXM_EXT_CH_SHORT_NAME_VALID)) {
        cli_printf("     ext ch short name:  \"%s\"", pExtChTableEntry->chnShortName);
    } else {
        cli_printf("     ext ch short name:  N/A");
    }
    cli_printf("------------------------------------------------------");
}
#endif

void show_ch_table_ver(SXM_WBMD_VER_CH *chVer) {
    
    cli_printf("Channel Table Version --------------------------------");
    show_wbmd_table_state(chVer->chTabState);
    cli_printf(".........channel table version: %d",chVer->chTabVer);
    cli_printf("------------------------------------------------------"); 
}

void show_ch_table_all(SXM_WBMD_CHANNEL *pChTable) {
    int sid;
    int foundEntry = 0;

    /* show header only once for lineup when at least one entry available */
    show_ch_table_header(&pChTable->header);

    for (sid = 0; sid <= SXI_SP_MAX_SID; sid++) {
        if (CLI_ISBITSET(pChTable->chn[sid].valid, SXM_CH_WSID_VALID)) {

            show_ch_table_entry(&pChTable->chn[sid]);
            foundEntry++;
        }
    }

    if (foundEntry > 0) {
        cli_printf("WBMD Channel Number: %d", foundEntry);
    }
    else {
        cli_printf("WBMD Channel list is empty....");
    }
    
}

#if SXM_USE_WBMD_EXT_IP
void show_ext_ch_table_all(SXM_WBMD_EXT_CHANNEL *pExtChTable) {
    int sid_index;
    int foundEntry = 0;

    for (sid_index = 0; sid_index < SXI_SP_EXT_IP_SIDS_CNT; sid_index++) {
        if (CLI_ISBITSET(pExtChTable->chn[sid_index].valid, SXM_EXT_CH_ESID_VALID)) {
            show_ext_ch_table_entry(&pExtChTable->chn[sid_index]);
            foundEntry++;
        }
    }

    if (foundEntry > 0) {
        cli_printf("WBMD External Channel Number: %d", foundEntry);
    } else {
        cli_printf("WBMD External Channel list is empty....");
    }
}
#endif

void show_ch_attr_all(UINT16 chNum, SXM_WBMD_CHANNEL_ATTR *pChAttr) {
    
    int chIndex;

    /* show header only once for lineup when at least one entry available */
    show_ch_table_header(&pChAttr->header);

    for (chIndex = 0; chIndex < chNum; chIndex++) {

         /* display the channel line up */
         cli_printf("sid %4d, chn num %4d, cat %2d, attr %2x",
             pChAttr->id[chIndex].sid,
             pChAttr->id[chIndex].chnNum,
             pChAttr->id[chIndex].catId, 
             pChAttr->id[chIndex].wAttr);
    }

    if (chNum > 0) {
        cli_printf("WBMD Channel Number: %d", chNum);
    }
    else {
        cli_printf("WBMD Channel list is empty....");
    }

}


void show_super_cat_object(SXM_WBMD_SUPERCAT *pSuperCat) {

    UINT8 catIndex; 
    
    cli_printf("WBMD Super Category Object----------------------------");
    cli_printf("            entry valid:  %d", pSuperCat->entryValid);
    
    if (CLI_ISBITSET(pSuperCat->valid, SXM_CAT_SCAT_ID_VALID)) {
        cli_printf("      super category id:  %d", pSuperCat->superCatId);
    } else {
        cli_printf("      super category id: N/A");
    }
    if (CLI_ISBITSET(pSuperCat->valid, SXM_CAT_SCAT_NAME_VALID)) {
        cli_printf("    super category name:  \"%s\"", pSuperCat->superCatName);
    } else {
        cli_printf("    super category name: N/A", pSuperCat->superCatName);
    }
    if (CLI_ISBITSET(pSuperCat->valid, SXM_CAT_SCAT_DESC_VALID)) {
        cli_printf("    super category desc:  \"%s\"", pSuperCat->superCatDesc);
    } else {
        cli_printf("    super category desc:  N/A", pSuperCat->superCatDesc);
    }
    if (CLI_ISBITSET(pSuperCat->valid, SXM_CAT_SCAT_TXT1_VALID)) {
        cli_printf("       super cat text 1:  \"%s\"", pSuperCat->superCatTxt1);

    } else {
        cli_printf("       super cat text 1:  N/A");
    }
    if (CLI_ISBITSET(pSuperCat->valid, SXM_CAT_SCAT_SHORT_NAME_VALID)) {
        cli_printf("       super cat short name:  \"%s\"", pSuperCat->superCatShortName);
    } else {
        cli_printf("       super cat short name:  N/A");
    }   
    if (CLI_ISBITSET(pSuperCat->valid, SXM_CAT_SCAT_LIST_ORDER_VALID)) {
        cli_printf("   super cat list order:  %d", pSuperCat->listOrder);
    } else {
        cli_printf("   super cat list order:  N/A");
    }    

    cli_printf("        category number:  %d", pSuperCat->catNum);

    for(catIndex = 0; catIndex < pSuperCat->catNum; catIndex++) {
        cli_printf("                    entry/catId:........%2d - %2d",  
                catIndex,pSuperCat->catList[catIndex].catId);

        cli_printf("                  cat name long:........\"%s\"",  
                pSuperCat->catList[catIndex].catName);

        cli_printf("                     cat text 1:........\"%s\"",  
                pSuperCat->catList[catIndex].catTxt1);

        cli_printf("            cat name list order:........%d",  
                pSuperCat->catList[catIndex].listOrder);
    }

    cli_printf("------------------------------------------------------");  
}

void show_super_cat_all_object(SXM_WBMD_ALL_SUPERCAT *pSuperCatAll) {
    
    UINT8 SuperCatIndex;
    cli_printf("WBMD All Super Category Object------------------------");
    cli_printf("------------------------------------------------------");
    cli_printf("  super category number:  %d", pSuperCatAll->superCatNum);
    cli_printf("------------------------------------------------------");

    for (SuperCatIndex = 0; SuperCatIndex < pSuperCatAll->superCatNum; SuperCatIndex++) {
        cli_printf("              entry:  %d", SuperCatIndex);
        show_super_cat_object(&pSuperCatAll->cat[SuperCatIndex]);
    }
}

void show_cat_object(SXM_WBMD_CAT *pCat) {

    UINT16 sidIndex; 
    
    cli_printf("WBMD Category Object----------------------------------");
    cli_printf("            entry valid:  %d", pCat->entryValid);

    if (CLI_ISBITSET(pCat->valid, SXM_CAT_SCAT_ID_VALID)) {
        cli_printf("            category id:  %d", pCat->catId);
    } else {
        cli_printf("            category id:  N/A");
    }
    if (CLI_ISBITSET(pCat->valid, SXM_CAT_SCAT_NAME_VALID)) {
        cli_printf("          category name:  \"%s\"", pCat->catName);
    } else {
        cli_printf("          category name:  N/A");
    }
    if (CLI_ISBITSET(pCat->valid, SXM_CAT_SCAT_DESC_VALID)) {
        cli_printf("   category description:  \"%s\"", pCat->catDesc);
    } else {
        cli_printf("   category description:  N/A");
    }    
    if (CLI_ISBITSET(pCat->valid, SXM_CAT_SCAT_TXT1_VALID)) {
        cli_printf("        category text 1:  \"%s\"", pCat->catTxt1);
    } else {
        cli_printf("        category text 1:  N/A");
    }            
    if (CLI_ISBITSET(pCat->valid, SXM_CAT_SCAT_SHORT_NAME_VALID)) {
        cli_printf("        category short name:  \"%s\"", pCat->catShortName);
    } else {
        cli_printf("        category short name:  N/A");
    }    
    if (CLI_ISBITSET(pCat->valid, SXM_CAT_SCAT_LIST_ORDER_VALID)) {
        cli_printf("    category list order:  %d", pCat->listOrder);
    } else {
        cli_printf("    category list order:  N/A");
    }    

    cli_printf("             sid number:  %d", pCat->sidNum);
    for(sidIndex = 0; sidIndex < pCat->sidNum; sidIndex++) {
            cli_printf("                    sid: %2d - %2d", 
            sidIndex,pCat->sidList[sidIndex].sid);
    }

    cli_printf("------------------------------------------------------");  
}

void show_cat_all_object(SXM_WBMD_ALL_CAT *pCatAll) {
    
    UINT8 catIndex;
    cli_printf("WBMD All Category Object------------------------------");
    cli_printf("------------------------------------------------------");
    cli_printf("        category number:  %d", pCatAll->catNum);
    cli_printf("------------------------------------------------------");

    for (catIndex = 0;
         (catIndex < pCatAll->catNum) && (catIndex < CLI_ARRAY_SIZE(pCatAll->cat));
         catIndex++) {
        cli_printf("              entry:  %d", catIndex);
        show_cat_object(&pCatAll->cat[catIndex]);
    }
}

void show_supercatid_object(UINT8 catId, SXM_WBMD_SUPERCATID_LIST *pcatIdList) {

    UINT8 supercatIndex;

    cli_printf("WBMD Super Category ID Object----------=--------------");
    cli_printf("------------------------------------------------------");
    cli_printf("         category number:  %d", catId);
    cli_printf("                   count:  %d", pcatIdList->superCatNum);
    cli_printf("------------------------------------------------------");

    for (supercatIndex = 0; supercatIndex < pcatIdList->superCatNum; supercatIndex++ ) {
            cli_printf(" entry/super category id:  %d - %d",supercatIndex,pcatIdList->superCatId[supercatIndex]);
    }

}

void show_cat_table_ver(SXM_WBMD_VER_CAT *catVer) {

    cli_printf("Category Table Version -------------------------------"); 
    show_wbmd_table_state(catVer->catTabState);
    cli_printf("........category table version: %d",catVer->catTabVer);
    cli_printf("Category Member Table Version ------------------------"); 
    show_wbmd_table_state(catVer->catMemTabState);
    cli_printf(".category member table version: %d",catVer->catMemTabVer);
    cli_printf("------------------------------------------------------");
}

static void show_pg(ushort sid, SXM_WBMD_PROGRAM *pProgram) {
    if (CLI_ISBITSET(pProgram->valid, SXM_PG_MREF_VALID)) {
        cli_printf_for_sid(sid,"                      MREF: 0x%-8x", pProgram->mRef);
        cli_printf_for_sid(sid,"                          SID = %-4d",sid);
        cli_printf_for_sid(sid,"                          TransID = %-4d",SXM_GET_MREF_TRANSID(pProgram->mRef));
        cli_printf_for_sid(sid,"                          Hour = %-4d",SXM_GET_MREF_HOUR(pProgram->mRef));
        cli_printf_for_sid(sid,"                          Type = %-4d", SXM_GET_MREF_TYPE(pProgram->mRef));
    } else {
        cli_printf_for_sid(sid, "                      MREF: N/A");
    }
    if (CLI_ISBITSET(pProgram->valid, SXM_PG_IPFLAG_VALID)) {
        cli_printf_for_sid(sid, "                   IP Flag: %d", pProgram->ipFlag);
    } else {
        cli_printf_for_sid(sid, "                   IP Flag: N/A");
    }
    if (CLI_ISBITSET(pProgram->valid, SXM_PG_NAV_VALID)) {
        cli_printf_for_sid(sid, "                  Nav Hint: %d", pProgram->nav);
    } else {
        cli_printf_for_sid(sid, "                  Nav Hint: N/A");
    }
    if (CLI_ISBITSET(pProgram->valid, SXM_PG_TITLE_VALID)) {
        cli_printf_for_sid(sid, "             Program Title: %s", pProgram->progTitle);
    } else {
        cli_printf_for_sid(sid, "             Program Title: N/A");
    }
    if (CLI_ISBITSET(pProgram->valid, SXM_PG_DESC_VALID)) {
        cli_printf_for_sid(sid, "       Program Description: %s", pProgram->progDesc);
    } else {
        cli_printf_for_sid(sid, "       Program Description: N/A");
    }
    if (CLI_ISBITSET(pProgram->valid, SXM_PG_START_VALID)) {
        cli_printf_for_sid(sid, "             Program Start: %d", pProgram->start);
    } else {
        cli_printf_for_sid(sid, "             Program Start: N/A");
    }
    if (CLI_ISBITSET(pProgram->valid, SXM_PG_DURATION_VALID)) {
        cli_printf_for_sid(sid, "          Program Duration: %d", pProgram->duration);
    } else {
        cli_printf_for_sid(sid, "          Program Duration: N/A");
    }
    if (CLI_ISBITSET(pProgram->valid, SXM_PG_LANG_VALID)) {
        cli_printf_for_sid(sid, "          Program Language: %s", pProgram->lang);
    } else {
        cli_printf_for_sid(sid, "          Program Language: N/A");
    }
    if (CLI_ISBITSET(pProgram->valid, SXM_PG_LEAGUE_VALID)) {
        cli_printf_for_sid(sid, "  Program Sports League Id: %d", pProgram->league);
    } else {
        cli_printf_for_sid(sid, "  Program Sports League Id: N/A");
    }
    if (CLI_ISBITSET(pProgram->valid, SXM_PG_HTEAM_VALID)) {
        cli_printf_for_sid(sid, "      Program Home Team Id: %d", pProgram->hTeam);
    } else {
        cli_printf_for_sid(sid, "      Program Home Team Id: N/A");
    }
    if (CLI_ISBITSET(pProgram->valid, SXM_PG_VTEAM_VALID)) {
        cli_printf_for_sid(sid, "   Program Visitor Team Id: %d", pProgram->vTeam);
    } else {
        cli_printf_for_sid(sid, "   Program Visitor Team Id: N/A");
    }
    if (CLI_ISBITSET(pProgram->valid, SXM_PG_BIAS_VALID)) {
        cli_printf_for_sid(sid, "              Program Bias: %d", pProgram->bias);
    } else {
        cli_printf_for_sid(sid, "              Program Bias: N/A");
    }
    if (CLI_ISBITSET(pProgram->valid, SXM_PG_PROMO_VALID)) {
        cli_printf_for_sid(sid, "        Program Promo Code: %d", pProgram->promo);
    } else {
        cli_printf_for_sid(sid, "        Program Promo Code: N/A");
    }
    if (CLI_ISBITSET(pProgram->valid, SXM_PG_FIRST_VALID)) {
        cli_printf_for_sid(sid, "                 First Run: %d", pProgram->first);
    } else {
        cli_printf_for_sid(sid, "                 First Run: N/A");
    }
    if (CLI_ISBITSET(pProgram->valid, SXM_PG_KEY0_VALID)) {
        cli_printf_for_sid(sid, "          Program Keyword0: %s", pProgram->keyword[0]);
    } else {
        cli_printf_for_sid(sid, "          Program Keyword0: N/A");
    }
    if (CLI_ISBITSET(pProgram->valid, SXM_PG_KEY1_VALID)) {
        cli_printf_for_sid(sid, "          Program Keyword1: %s", pProgram->keyword[1]);
    } else {
        cli_printf_for_sid(sid, "          Program Keyword1: N/A");
    }
    if (CLI_ISBITSET(pProgram->valid, SXM_PG_KEY2_VALID)) {
        cli_printf_for_sid(sid, "          Program Keyword2: %s", pProgram->keyword[2]);
    } else {
        cli_printf_for_sid(sid, "          Program Keyword2: N/A");
    }
    if (CLI_ISBITSET(pProgram->valid, SXM_PG_KEY3_VALID)) {
        cli_printf_for_sid(sid, "          Program Keyword3: %s", pProgram->keyword[3]);
    } else {
        cli_printf_for_sid(sid, "          Program Keyword3: N/A");
    }
    if (CLI_ISBITSET(pProgram->valid, SXM_PG_SCORE_VALID)) {
        cli_printf_for_sid(sid, "                     score: %s", pProgram->score);
    } else {
        cli_printf_for_sid(sid, "                     score: N/A");
    }

    
    cli_printf_for_sid(sid, "------------------------------------------------------");
}

#if SXM_USE_WBMD_EXT_IP
static void show_ext_pg(SXM_WBMD_EXT_PROGRAM *pExtProgram) {

    SXMTime decodedTime;
    
    if (CLI_ISBITSET(pExtProgram->valid, SXM_EXT_PG_PLAYTIME_VALID)) {
        cli_printf("                  PlayTime: %d", pExtProgram->playTime);
        sxm_time_decode((SXMTime_t)pExtProgram->playTime, &decodedTime);
        cli_printf("          PlayTime Decoder: %02u/%02u/%04u %02u:%02u:%02u",
            decodedTime.mon, decodedTime.day, decodedTime.year,
            decodedTime.hour, decodedTime.min, decodedTime.sec);
    } else {
        cli_printf("                  PlayTime: N/A");
    }
    if (CLI_ISBITSET(pExtProgram->valid, SXM_EXT_PG_ESID_VALID)) {
        cli_printf("                      eSid: %d", pExtProgram->eSid);
    } else {
        cli_printf("                      eSid: N/A");
    }
    if (CLI_ISBITSET(pExtProgram->valid, SXM_EXT_PG_TITLE_VALID)) {
        cli_printf("             Program Title: %s", pExtProgram->progTitle);
    } else {
        cli_printf("             Program Title: N/A");
    }
    if (CLI_ISBITSET(pExtProgram->valid, SXM_EXT_PG_DESC_VALID)) {
        cli_printf("       Program Description: %s", pExtProgram->progDesc);
    } else {
        cli_printf("       Program Description: N/A");
    }
    if (CLI_ISBITSET(pExtProgram->valid, SXM_EXT_PG_LANG_VALID)) {
        cli_printf("          Program Language: %s", pExtProgram->lang);
    } else {
        cli_printf("          Program Language: N/A");
    }
    if (CLI_ISBITSET(pExtProgram->valid, SXM_EXT_PG_LEAGUE_VALID)) {
        cli_printf("  Program Sports League Id: %d", pExtProgram->league);
    } else {
        cli_printf("  Program Sports League Id: N/A");
    }
    if (CLI_ISBITSET(pExtProgram->valid, SXM_EXT_PG_HTEAM_VALID)) {
        cli_printf("      Program Home Team Id: %d", pExtProgram->hTeam);
    } else {
        cli_printf("      Program Home Team Id: N/A");
    }
    if (CLI_ISBITSET(pExtProgram->valid, SXM_EXT_PG_VTEAM_VALID)) {
        cli_printf("   Program Visitor Team Id: %d", pExtProgram->vTeam);
    } else {
        cli_printf("   Program Visitor Team Id: N/A");
    }
    if (CLI_ISBITSET(pExtProgram->valid, SXM_EXT_PG_BIAS_VALID)) {
        cli_printf("              Program Bias: %d", pExtProgram->bias);
    } else {
        cli_printf("              Program Bias: N/A");
    }
    if (CLI_ISBITSET(pExtProgram->valid, SXM_EXT_PG_KEY0_VALID)) {
        cli_printf("          Program Keyword0: %s", pExtProgram->keyword[0]);
    } else {
        cli_printf("          Program Keyword0: N/A");
    }
    if (CLI_ISBITSET(pExtProgram->valid, SXM_EXT_PG_KEY1_VALID)) {
        cli_printf("          Program Keyword1: %s", pExtProgram->keyword[1]);
    } else {
        cli_printf("          Program Keyword1: N/A");
    }
    if (CLI_ISBITSET(pExtProgram->valid, SXM_EXT_PG_KEY2_VALID)) {
        cli_printf("          Program Keyword2: %s", pExtProgram->keyword[2]);
    } else {
        cli_printf("          Program Keyword2: N/A");
    }
    if (CLI_ISBITSET(pExtProgram->valid, SXM_EXT_PG_KEY3_VALID)) {
        cli_printf("          Program Keyword3: %s", pExtProgram->keyword[3]);
    } else {
        cli_printf("          Program Keyword3: N/A");
    }
    cli_printf("------------------------------------------------------");
    
}
#endif

void show_pg_object(SXM_WBMD_PROGRAM *pProgram) {
    ushort sid = SXM_GET_MREF_WSID(pProgram->mRef);

    if (pProgram->valid == 0) {
        cli_printf_for_sid(sid, "WBMD Program Object : N/A");
        return;
    }

    cli_printf_for_sid(sid, "------------------------------------------------------");
    cli_printf_for_sid(sid, "WBMD Program Object-----------------------------------");
    cli_printf_for_sid(sid, "------------------------------------------------------");
    show_pg(sid, pProgram);
}

#if SXM_USE_WBMD_EXT_IP
void show_ext_pg_object(SXM_WBMD_EXT_PROGRAM *pExtProgram) {
 
    if (pExtProgram->valid == 0) {
        cli_printf("WBMD Extended Program Object : N/A");
        return;
    }

    cli_printf("------------------------------------------------------");
    cli_printf("WBMD Extended Program Object--------------------------");
    cli_printf("------------------------------------------------------");
    show_ext_pg(pExtProgram);
}
#endif 

void show_pgla_object(SXM_WBMD_PROGRAM *pProgram) {
    ushort sid = SXM_GET_MREF_WSID(pProgram->mRef);

    cli_printf_for_sid(sid, "------------------------------------------------------");
    cli_printf_for_sid(sid, "WBMD Program Look Ahead Object------------------------");
    cli_printf_for_sid(sid, "------------------------------------------------------");
    show_pg(sid, pProgram);
}

static void show_seg(ushort sid, SXM_WBMD_SEGMENT *pSegment) {
    if (CLI_ISBITSET(pSegment->valid, SXM_SEG_MREF_VALID)) {
        cli_printf_for_sid(sid,"                      MREF: 0x%-8x", pSegment->mRef);
        cli_printf_for_sid(sid,"                          SID = %-4d",sid);
        cli_printf_for_sid(sid,"                          TransID = %-4d",SXM_GET_MREF_TRANSID(pSegment->mRef));
        cli_printf_for_sid(sid,"                          Hour = %-4d",SXM_GET_MREF_HOUR(pSegment->mRef));
        cli_printf_for_sid(sid,"                          Type = %-4d", SXM_GET_MREF_TYPE(pSegment->mRef));
    } else {
        cli_printf_for_sid(sid, "                      MREF: N/A");
    }
    if (CLI_ISBITSET(pSegment->valid, SXM_SEG_IPFLAG_VALID)) {
        cli_printf_for_sid(sid, "                   IP Flag: %d", pSegment->ipFlag);
    } else {
        cli_printf_for_sid(sid, "                   IP Flag: N/A");
    }
    if (CLI_ISBITSET(pSegment->valid, SXM_SEG_NAV_VALID)) {
        cli_printf_for_sid(sid, "                  Nav Hint: %d", pSegment->nav);
    } else {
        cli_printf_for_sid(sid, "                  Nav Hint: N/A");
    }
    if (CLI_ISBITSET(pSegment->valid, SXM_SEG_TITLE_VALID)) {
        cli_printf_for_sid(sid, "             Segment Title: %s", pSegment->segTitle);
    } else {
        cli_printf_for_sid(sid, "             Segment Title: N/A");
    }
    if (CLI_ISBITSET(pSegment->valid, SXM_SEG_DESC_VALID)) {
        cli_printf_for_sid(sid, "       Segment Description: %s", pSegment->segDesc);
    } else {
        cli_printf_for_sid(sid, "       Segment Description: N/A");
    }
    if (CLI_ISBITSET(pSegment->valid, SXM_SEG_ARTISTID_VALID)) {
        cli_printf_for_sid(sid, "             ArtistId Flag: %d", pSegment->segArtistId);
    } else {
        cli_printf_for_sid(sid, "             ArtistId Flag: N/A");
    }
    if (CLI_ISBITSET(pSegment->valid, SXM_SEG_KEY0_VALID)) {
        cli_printf_for_sid(sid, "          Segment Keyword0: %s", pSegment->keyword[0]);
    } else {
        cli_printf_for_sid(sid, "          Segment Keyword0: N/A");
    }
    if (CLI_ISBITSET(pSegment->valid, SXM_SEG_KEY1_VALID)) {
        cli_printf_for_sid(sid, "          Segment Keyword1: %s", pSegment->keyword[1]);
    } else {
        cli_printf_for_sid(sid, "          Segment Keyword1: N/A");
    }
    if (CLI_ISBITSET(pSegment->valid, SXM_SEG_KEY2_VALID)) {
        cli_printf_for_sid(sid, "          Segment Keyword2: %s", pSegment->keyword[2]);
    } else {
        cli_printf_for_sid(sid, "          Segment Keyword2: N/A");
    }
    if (CLI_ISBITSET(pSegment->valid, SXM_SEG_KEY3_VALID)) {
        cli_printf_for_sid(sid, "          Segment Keyword3: %s", pSegment->keyword[3]);
    } else {
        cli_printf_for_sid(sid, "          Segment Keyword3: N/A");
    }
    cli_printf_for_sid(sid, "------------------------------------------------------");
}

void show_seg_object(SXM_WBMD_SEGMENT *pSegment) {
    ushort sid = SXM_GET_MREF_WSID(pSegment->mRef);

    if (pSegment->valid == 0) {
        cli_printf_for_sid(sid, "WBMD Segment Object : N/A");
        return;
    }

    cli_printf_for_sid(sid, "------------------------------------------------------");
    cli_printf_for_sid(sid, "WBMD Segment Object-----------------------------------");
    cli_printf_for_sid(sid, "------------------------------------------------------");
    show_seg(sid, pSegment);
}

void show_segla_object(SXM_WBMD_SEGMENT *pSegment) {
    ushort sid = SXM_GET_MREF_WSID(pSegment->mRef);

    cli_printf_for_sid(sid, "------------------------------------------------------"); 
    cli_printf_for_sid(sid, "WBMD Segment Look Ahead Object------------------------");
    cli_printf_for_sid(sid, "------------------------------------------------------");
    show_seg(sid, pSegment);
}

void show_nt_object(SXM_WBMD_MREF_NOTIFICATION *pNotification) {
    ushort sid = SXM_GET_MREF_WSID(pNotification->mRef);

    cli_printf_for_sid(sid, "------------------------------------------------------"); 
    cli_printf_for_sid(sid, "WBMD Notification Object------------------------------");
    cli_printf_for_sid(sid, "------------------------------------------------------"); 
    cli_printf_for_sid(sid, "         Notification mRef: %d", pNotification->mRef);
    cli_printf_for_sid(sid, "      Notification mRefAss: %d", pNotification->mRefData.mRefAssociation);
    cli_printf_for_sid(sid, "------------------------------------------------------");  
}

void show_ntla_object(SXM_WBMD_MREF_NOTIFICATION *pNotification) {
    ushort sid = SXM_GET_MREF_WSID(pNotification->mRef);

    cli_printf_for_sid(sid, "------------------------------------------------------"); 
    cli_printf_for_sid(sid, "WBMD Notification Object------------------------------");
    cli_printf_for_sid(sid, "------------------------------------------------------"); 
    cli_printf_for_sid(sid, "         Notification mRef: %d", pNotification->mRef);
    cli_printf_for_sid(sid, "      Notification Offset: %d sec", pNotification->mRefData.offset);
    cli_printf_for_sid(sid, "------------------------------------------------------");  

}

#if (SXM_USE_GEN8)
void show_track_object(IR_CUR_PLAYBACK_PROGRESS_INFO_STRUCT *pNotification) {
    cli_printf("------------------------------------------------------");
    cli_printf("-----------Playback Progress Object-------------------");
    cli_printf("------------------------------------------------------");
    cli_printf("Track State = %d", pNotification->r.state);
    cli_printf("Track Duration = %d seconds", pNotification->r.duration);
    cli_printf("Tracks Remaining = %d", pNotification->r.tracks);
    cli_printf("Track Time Time Before = %d seconds", pNotification->r.timeb);
    cli_printf("Track Time from Start = %d seconds", pNotification->r.times);
    cli_printf("Track Time Remaining = %d seconds", pNotification->r.timer);
}
#endif

void show_attributes(byte attrib) {
    int notAvail, notSub, mature, locked, skipped, fta;

    if (attrib & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) notAvail = 1; else notAvail = 0;
    if (attrib & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED)notSub = 1;  else notSub = 0;
    if (attrib & SXI_CHAN_ATTRIBUTE_MATURE)        mature = 1;  else mature = 0;
    if (attrib & SXI_CHAN_ATTRIBUTE_LOCKED)        locked = 1;  else locked = 0;
    if (attrib & SXI_CHAN_ATTRIBUTE_SKIPPED)       skipped = 1; else skipped = 0;
    if (attrib & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR)   fta = 1;     else fta = 0;


    cli_printf("------------------------------------------------------");
    cli_printf("Channel Attributes:");
    cli_printf("%-6s%-6s%-6s%-6s%-6s%-6s%","NAVL", "NSUB", "MTR", "LOCK", "SKIP", "FTA");
    cli_printf("%-6d%-6d%-6d%-6d%-6d%-6d%", notAvail, notSub, mature, locked, skipped, fta);
    cli_printf("------------------------------------------------------");
}

#if !SXM_USE_GEN8
static void show_pid(ushort sid, const SXMPid *pid) {
    cli_printf_for_sid(sid, "pid=%08X, toggle=%u, type=%u",
        pid->pid, (uint)pid->toggle, (uint)pid->type);
    switch (pid->type)
    {
        case SXM_PID_MUSIC:
            cli_printf_for_sid(sid, "MUSIC: songid=%u, subtype=%u",
                pid->data.music.songid, (uint)pid->data.music.subtype);
            break;
        case SXM_PID_SPORTS:
            cli_printf_for_sid(sid, "SPORTS: league=%u, bflag=%u, away=%u, home=%u",
                (uint)pid->data.sports.league, (uint)pid->data.sports.bflag,
                (uint)pid->data.sports.away, (uint)pid->data.sports.home);
            break; 
        case SXM_PID_TRAFFIC:
            cli_printf_for_sid(sid, "TRAFFIC: id=%u", (uint)pid->data.traffic.id);
            break;
        case SXM_PID_OTHER:
            cli_printf_for_sid(sid, "OTHER: type=%u, subtype=%u, id=%u",
                (uint)pid->data.other.type, (uint)pid->data.other.subtype,
                pid->data.other.id);
            break;
        default:
            cli_printf_for_sid(sid, "Unsupported type %d", pid->type);
            break;
    }
    return;
}
#endif

static void show_cut(ushort sid, SXM_WBMD_CUT *pCut) {
    if (CLI_ISBITSET(pCut->valid, SXM_WBMD_CUT_MREF_VALID)) {
        cli_printf_for_sid(sid,"                      MREF: 0x%-8x", pCut->mRef);
        cli_printf_for_sid(sid,"                          SID = %-4d",sid);
        cli_printf_for_sid(sid,"                          TransID = %-4d",SXM_GET_MREF_TRANSID(pCut->mRef));
        cli_printf_for_sid(sid,"                          Hour = %-4d",SXM_GET_MREF_HOUR(pCut->mRef));
        cli_printf_for_sid(sid,"                          Type = %-4d", SXM_GET_MREF_TYPE(pCut->mRef));
    } else {
        cli_printf_for_sid(sid, "                      MREF: N/A");
    }
    if (CLI_ISBITSET(pCut->valid, SXM_WBMD_CUT_IPFLAG_VALID)) {
        cli_printf_for_sid(sid, "                   IP Flag: %d", pCut->ipFlag);
    } else {
        cli_printf_for_sid(sid, "                   IP Flag: N/A");
    }
    if (CLI_ISBITSET(pCut->valid, SXM_WBMD_CUT_NAV_VALID)) {
        cli_printf_for_sid(sid, "                       Nav: %d", pCut->nav);
    } else {
        cli_printf_for_sid(sid, "                       Nav: N/A");
    }
    if (CLI_ISBITSET(pCut->valid, SXM_WBMD_CUT_PID_VALID)) {
        cli_printf_for_sid(sid, "                       PID: %u", pCut->pid);
#if !SXM_USE_GEN8
        show_pid(sid, &pCut->dpid);
#endif
    } else {
        cli_printf_for_sid(sid, "                       PID: N/A");
    }
    if (CLI_ISBITSET(pCut->valid, SXM_WBMD_CUT_SONG_VALID)) {
        cli_printf_for_sid(sid, "                      Song: %s", pCut->song);
    } else {
        cli_printf_for_sid(sid, "                      Song: N/A");
    }
    if (CLI_ISBITSET(pCut->valid, SXM_WBMD_CUT_ARTIST_VALID)) {
        cli_printf_for_sid(sid, "                    Artist: %s", pCut->artist);
    } else {
        cli_printf_for_sid(sid, "                    Artist: N/A");
    }
    if (CLI_ISBITSET(pCut->valid, SXM_WBMD_CUT_ARTISTID_VALID)) {
        cli_printf_for_sid(sid, "                 Artist ID: %d", pCut->artistID);
    } else {
        cli_printf_for_sid(sid, "                 Artist ID: N/A");
    }
    if (CLI_ISBITSET(pCut->valid, SXM_WBMD_CUT_ALBUM_VALID)) {
        cli_printf_for_sid(sid, "                     Album: %s", pCut->album);
    } else {
        cli_printf_for_sid(sid, "                     Album: N/A");
    }
    if (CLI_ISBITSET(pCut->valid, SXM_WBMD_CUT_INFO_VALID)) {
        cli_printf_for_sid(sid, "                      Info: %s", pCut->info);
    } else {
        cli_printf_for_sid(sid, "                      Info: N/A");
    }
    if (CLI_ISBITSET(pCut->valid, SXM_WBMD_CUT_SCORE_VALID)) {
        cli_printf_for_sid(sid, "                     score: %s", pCut->score);
    } else {
        cli_printf_for_sid(sid, "                     score: N/A");
    }
    if (CLI_ISBITSET(pCut->valid, SXM_WBMD_CUT_PROMOKEY_VALID)) {
        cli_printf_for_sid(sid, "                 Promo Key: %d", pCut->promoKey);
    } else {
        cli_printf_for_sid(sid, "                 Promo Key: N/A");
    }
    if (CLI_ISBITSET(pCut->valid, SXM_WBMD_CUT_EPHEMERAL_VALID)) {
        cli_printf_for_sid(sid, "                 Ephemeral: %d", pCut->ephemeral);
    } else {
        cli_printf_for_sid(sid, "                 Ephemeral: N/A");
    cli_printf_for_sid(sid, "------------------------------------------------------");  
    }
}

#if SXM_USE_WBMD_EXT_IP
static void show_ext_cut(SXM_WBMD_EXT_CUT *pExtCut) {

    SXMTime decodedTime;

    if (CLI_ISBITSET(pExtCut->valid, SXM_WBMD_EXT_CUT_PLAYTIME_VALID)) {
        cli_printf("                  PlayTime: %d", pExtCut->playTime);
        sxm_time_decode((SXMTime_t)pExtCut->playTime, &decodedTime);
        cli_printf("          PlayTime Decoder: %02u/%02u/%04u %02u:%02u:%02u",
            decodedTime.mon, decodedTime.day, decodedTime.year,
            decodedTime.hour, decodedTime.min, decodedTime.sec);
    } else {
        cli_printf("                  PlayTime: N/A");
    }
    if (CLI_ISBITSET(pExtCut->valid, SXM_WBMD_EXT_CUT_ESID_VALID)) {
        cli_printf("                      eSid: %d", pExtCut->eSid);
    } else {
        cli_printf("                      eSid: N/A");
    }
    if (CLI_ISBITSET(pExtCut->valid, SXM_WBMD_EXT_CUT_PLAYPOINT_VALID)) {
        cli_printf("                 PlayPoint: %d", pExtCut->playPoint);
        sxm_time_decode(((SXMTime_t)pExtCut->playTime - (SXMTime_t)pExtCut->playPoint), 
                        &decodedTime);
        cli_printf("      (PlayTime-PlayPoint): %02u/%02u/%04u %02u:%02u:%02u",
            decodedTime.mon, decodedTime.day, decodedTime.year,
            decodedTime.hour, decodedTime.min, decodedTime.sec);
    } else {
        cli_printf("                Play Point: N/A");
    }
    if (CLI_ISBITSET(pExtCut->valid, SXM_WBMD_EXT_CUT_PID_VALID)) {
        cli_printf("                       PID: %u", pExtCut->pid);
    } else {
        cli_printf("                       PID: N/A");
    }
    if (CLI_ISBITSET(pExtCut->valid, SXM_WBMD_EXT_CUT_SONG_VALID)) {
        cli_printf("                      Song: %s", pExtCut->song);
    } else {
        cli_printf("                      Song: N/A");
    }
    if (CLI_ISBITSET(pExtCut->valid, SXM_WBMD_EXT_CUT_ARTIST_VALID)) {
        cli_printf("                    Artist: %s", pExtCut->artist);
    } else {
        cli_printf("                    Artist: N/A");
    }
    if (CLI_ISBITSET(pExtCut->valid, SXM_WBMD_EXT_CUT_ARTISTID_VALID)) {
        cli_printf("                 Artist ID: %d", pExtCut->artistID);
    } else {
        cli_printf("                 Artist ID: N/A");
    }
    if (CLI_ISBITSET(pExtCut->valid, SXM_WBMD_EXT_CUT_ALBUM_VALID)) {
        cli_printf("                     Album: %s", pExtCut->album);
    } else {
        cli_printf("                     Album: N/A");
    }
    if (CLI_ISBITSET(pExtCut->valid, SXM_WBMD_EXT_CUT_INFO_VALID)) {
        cli_printf("                      Info: %s", pExtCut->info);
    } else {
        cli_printf("                      Info: N/A");
    }
    if (CLI_ISBITSET(pExtCut->valid, SXM_WBMD_EXT_CUT_SCORE_VALID)) {
        cli_printf("                     score: %s", pExtCut->score);
    } else {
        cli_printf("                     score: N/A");
    }
}
#endif

void show_cut_object(SXM_WBMD_CUT *pCut) {

    ushort sid = SXM_GET_MREF_WSID(pCut->mRef);

    if (pCut->valid == 0) {
        cli_printf_for_sid(sid, "WBMD Cut Object : N/A");
        return;
    }

    cli_printf_for_sid(sid, "------------------------------------------------------");
    cli_printf_for_sid(sid, "WBMD Cut Object---------------------------------------");
    cli_printf_for_sid(sid, "------------------------------------------------------");
    show_cut(sid, pCut);
}


#if SXM_USE_WBMD_EXT_IP
void show_ext_cut_object(SXM_WBMD_EXT_CUT *pExtCut) {

    if (pExtCut->valid == 0) {
        cli_printf("WBMD Cut Object : N/A");
        return;
    }

    cli_printf("------------------------------------------------------");
    cli_printf("WBMD Extended Cut Object------------------------------");
    cli_printf("------------------------------------------------------");
    show_ext_cut(pExtCut);
}
#endif


void show_cutla_object(SXM_WBMD_CUT *pCut) {
    ushort sid = SXM_GET_MREF_WSID(pCut->mRef);

    if (pCut->valid == 0) {
        cli_printf_for_sid(sid, "WBMD Cut Look Ahead Object : N/A");
        return;
    }

    cli_printf_for_sid(sid, "------------------------------------------------------");
    cli_printf_for_sid(sid, "WBMD Cut Look Ahead Object----------------------------");
    cli_printf_for_sid(sid, "------------------------------------------------------");
    show_cut(sid, pCut);
}

void show_cut_not_object(SXM_WBMD_MREF_NOTIFICATION *pCutNot) {
    int fLive;
    int fPlayPoint;
    ushort sid = SXM_GET_MREF_WSID(pCutNot->mRef);

    cli_printf_for_sid(sid, "------------------------------------------------------"); 
    cli_printf_for_sid(sid, "WBMD Cut Notification Object--------------------------");
    cli_printf_for_sid(sid, "------------------------------------------------------"); 
    /* display extracted mRef */
    /* display extracted mRef broken down to component level */
    cli_printf_for_sid(sid,"                      MREF: 0x%-8x", pCutNot->mRef);
    cli_printf_for_sid(sid,"                          SID = %-4d",sid);
    cli_printf_for_sid(sid,"                          TransID = %-4d",SXM_GET_MREF_TRANSID(pCutNot->mRef));
    cli_printf_for_sid(sid,"                          Hour = %-4d",SXM_GET_MREF_HOUR(pCutNot->mRef));
    cli_printf_for_sid(sid,"                          Type = %-4d", SXM_GET_MREF_TYPE(pCutNot->mRef));
    /* display mRef Association bits */
    /* display individual mRef Association bits */
    fLive = pCutNot->mRefData.mRefAssociation & SXM_MREF_ASSOC_LIVE_VALID_FLAG;
    fPlayPoint = pCutNot->mRefData.mRefAssociation & SXM_MREF_ASSOC_PLAYPOINT_VALID;
    cli_printf_for_sid(sid,"              Association: %d", pCutNot->mRefData.mRefAssociation);
    cli_printf_for_sid(sid,"                         Association: Live Bit = %d",fLive);
    cli_printf_for_sid(sid,"                         PlayPoint Bit = %d",fPlayPoint>>1);
    cli_printf_for_sid(sid,"------------------------------------------------------");  
}

void show_cut_notla_object(SXM_WBMD_MREF_NOTIFICATION *pCutNot) {
    ushort sid = SXM_GET_MREF_WSID(pCutNot->mRef);

    cli_printf_for_sid(sid, "------------------------------------------------------"); 
    cli_printf_for_sid(sid, "WBMD Cut Notification Look Ahead Object---------------");
    cli_printf_for_sid(sid, "------------------------------------------------------"); 
    /* display extracted mRef */
    /* display extracted mRef broken down to component level */
    cli_printf_for_sid(sid,"                      MREF: 0x%-8x", pCutNot->mRef);
    cli_printf_for_sid(sid,"                          SID = %-4d",sid);
    cli_printf_for_sid(sid,"                          TransID = %-4d",SXM_GET_MREF_TRANSID(pCutNot->mRef));
    cli_printf_for_sid(sid,"                          Hour = %-4d",SXM_GET_MREF_HOUR(pCutNot->mRef));
    cli_printf_for_sid(sid,"                          Type = %-4d", SXM_GET_MREF_TYPE(pCutNot->mRef));

    /* display mRef Offset bits */
    cli_printf_for_sid(sid, "                   Offset: %d", pCutNot->mRefData.offset);
    cli_printf_for_sid(sid, "------------------------------------------------------");  
}




void show_pg_not_object(SXM_WBMD_MREF_NOTIFICATION *pPgNot) {
    int fLive;
    int fPlayPoint;
    ushort sid = SXM_GET_MREF_WSID(pPgNot->mRef);

    cli_printf_for_sid(sid,"------------------------------------------------------"); 
    cli_printf_for_sid(sid,"WBMD Program Notification Object----------------------");
    cli_printf("------------------------------------------------------"); 
    /* display extracted mRef */
    /* display extracted mRef broken down to component level */
    cli_printf_for_sid(sid,"                      MREF: 0x%-8x", pPgNot->mRef);
    cli_printf_for_sid(sid,"                          SID = %-4d",sid);
    cli_printf_for_sid(sid,"                          TransID = %-4d",SXM_GET_MREF_TRANSID(pPgNot->mRef));
    cli_printf_for_sid(sid,"                          Hour = %-4d",SXM_GET_MREF_HOUR(pPgNot->mRef));
    cli_printf("                          Type = %-4d", SXM_GET_MREF_TYPE(pPgNot->mRef));
    /* display mRef Association bits */
    /* display individual mRef Association bits */
    fLive = pPgNot->mRefData.mRefAssociation & SXM_MREF_ASSOC_LIVE_VALID_FLAG;
    fPlayPoint = pPgNot->mRefData.mRefAssociation & SXM_MREF_ASSOC_PLAYPOINT_VALID;
    cli_printf_for_sid(sid,"               Association: %d", pPgNot->mRefData.mRefAssociation);
    cli_printf_for_sid(sid,"                         Association: Live Bit = %d",fLive);
    cli_printf_for_sid(sid,"                         PlayPoint Bit = %d",fPlayPoint>>1);
    cli_printf_for_sid(sid,"------------------------------------------------------");  
}


void show_pg_notla_object(SXM_WBMD_MREF_NOTIFICATION *pPgNot) {
    ushort sid = SXM_GET_MREF_WSID(pPgNot->mRef);

    cli_printf_for_sid(sid,"------------------------------------------------------"); 
    cli_printf_for_sid(sid,"WBMD Program Notification Look Ahead Object-----------");
    cli_printf_for_sid(sid,"------------------------------------------------------"); 
    /* display extracted mRef */
    /* display extracted mRef broken down to component level */
    cli_printf_for_sid(sid,"                      MREF: 0x%-8x", pPgNot->mRef);
    cli_printf_for_sid(sid,"                          SID = %-4d",sid);
    cli_printf_for_sid(sid,"                          TransID = %-4d",SXM_GET_MREF_TRANSID(pPgNot->mRef));
    cli_printf_for_sid(sid,"                          Hour = %-4d",SXM_GET_MREF_HOUR(pPgNot->mRef));
    cli_printf_for_sid(sid,"                          Type = %-4d", SXM_GET_MREF_TYPE(pPgNot->mRef));

    /* display mRef Offset bits */
    cli_printf_for_sid(sid,"                    Offset: %d", pPgNot->mRefData.offset);
    cli_printf_for_sid(sid,"------------------------------------------------------");  
}

void show_seg_not_object(SXM_WBMD_MREF_NOTIFICATION *pSegNot) {
    int fLive;
    int fPlayPoint;
    ushort sid = SXM_GET_MREF_WSID(pSegNot->mRef);

    cli_printf_for_sid(sid,"------------------------------------------------------"); 
    cli_printf_for_sid(sid,"WBMD Segment Notification Object----------------------");
    cli_printf_for_sid(sid,"------------------------------------------------------"); 
    /* display extracted mRef */
    /* display extracted mRef broken down to component level */
    cli_printf_for_sid(sid,"                      MREF: 0x%-8x", pSegNot->mRef);
    cli_printf_for_sid(sid,"                          SID = %-4d",sid);
    cli_printf_for_sid(sid,"                          TransID = %-4d",SXM_GET_MREF_TRANSID(pSegNot->mRef));
    cli_printf_for_sid(sid,"                          Hour = %-4d",SXM_GET_MREF_HOUR(pSegNot->mRef));
    cli_printf_for_sid(sid,"                          Type = %-4d", SXM_GET_MREF_TYPE(pSegNot->mRef));
    /* display mRef Association bits */
    /* display individual mRef Association bits */
    fLive = pSegNot->mRefData.mRefAssociation & SXM_MREF_ASSOC_LIVE_VALID_FLAG;
    fPlayPoint = pSegNot->mRefData.mRefAssociation & SXM_MREF_ASSOC_PLAYPOINT_VALID;
    cli_printf_for_sid(sid,"               Association: %d", pSegNot->mRefData.mRefAssociation);
    cli_printf_for_sid(sid,"                         Association: Live Bit = %d",fLive);
    cli_printf_for_sid(sid,"                         PlayPoint Bit = %d",fPlayPoint>>1);
    cli_printf_for_sid(sid,"------------------------------------------------------");  
}


void show_seg_notla_object(SXM_WBMD_MREF_NOTIFICATION *pSegNot) {
    ushort sid = SXM_GET_MREF_WSID(pSegNot->mRef);

    cli_printf_for_sid(sid,"------------------------------------------------------"); 
    cli_printf_for_sid(sid,"WBMD Segment Notification Look Ahead Object-----------");
    cli_printf_for_sid(sid,"------------------------------------------------------"); 
    /* display extracted mRef */
    /* display extracted mRef broken down to component level */
    cli_printf_for_sid(sid,"                      MREF: 0x%-8x", pSegNot->mRef);
    cli_printf_for_sid(sid,"                          SID = %-4d",sid);
    cli_printf_for_sid(sid,"                          TransID = %-4d",SXM_GET_MREF_TRANSID(pSegNot->mRef));
    cli_printf_for_sid(sid,"                          Hour = %-4d",SXM_GET_MREF_HOUR(pSegNot->mRef));
    cli_printf_for_sid(sid,"                          Type = %-4d", SXM_GET_MREF_TYPE(pSegNot->mRef));

    /* display mRef Offset bits */
    cli_printf_for_sid(sid,"                    Offset: %d", pSegNot->mRefData.offset);
    cli_printf_for_sid(sid,"------------------------------------------------------");  
}

void show_ver_table(SXM_WBMD_VER *pver) {
    
    cli_printf("WBMD Table Version -----------------------------------");
    
   if (CLI_ISBITSET(pver->valid, WBMD_VER_CAT_VALID)) {
        cli_printf("............category table version: %d",pver->catVer);
   } else {
        cli_printf("............category table version: N/A");
   }

   if (CLI_ISBITSET(pver->valid,WBMD_VER_CAT_MEM_VALID)) {
        cli_printf("..   category member table version: %d",pver->catMemVer);
   } else {
        cli_printf("..   category member table version: N/A");
   }

   if (CLI_ISBITSET(pver->valid,WBMD_VER_CAT_PHON_VALID)) {
        cli_printf("..category phonetics table version: %d",pver->catPhonVer);
   } else {
        cli_printf("..category phonetics table version: N/A");
   }

   if (CLI_ISBITSET(pver->valid,WBMD_VER_CHN_VALID)) {
        cli_printf(".............channel table version: %d",pver->chVer);
   } else {
        cli_printf(".............channel table version: N/A");
   }

   if (CLI_ISBITSET(pver->valid,WBMD_VER_CHN_PHON_VALID)) {
        cli_printf("...channel phonetics table version: %d",pver->chPhonVer);
   } else {
        cli_printf("...channel phonetics table version: N/A");
   }

   if (CLI_ISBITSET(pver->valid,WBMD_VER_CITY_VALID)) {
        cli_printf("........channel city table version: %d",pver->cityVer);
   } else {
        cli_printf("........channel city table version: N/A");
   }

   if (CLI_ISBITSET(pver->valid,WBMD_VER_CITY_PHON_VALID)) {
        cli_printf("......city phonetics table version: %d",pver->cityPhonVer);
   } else {
        cli_printf("......city phonetics table version: N/A");
   }

   if (CLI_ISBITSET(pver->valid,WBMD_VER_LEAGUE_VALID)) {
        cli_printf("..............league table version: %d",pver->leagueVer);
   } else {
        cli_printf("..............league table version: N/A");
   }

   if (CLI_ISBITSET(pver->valid,WBMD_VER_LEAGUE_PHON_VALID)) {
        cli_printf("....league phonetics table version: %d",pver->leaguePhonVer);
   } else {
        cli_printf("....league phonetics table version: N/A");
   }

   if (CLI_ISBITSET(pver->valid,WBMD_VER_TEAM_VALID)) {
       cli_printf("................team table version: %d",pver->teamVer);
   } else {
       cli_printf("................team table version: N/A");
   }
    
   if (CLI_ISBITSET(pver->valid,WBMD_VER_TEAM_PHON_VALID)) {
       cli_printf("......team phonetics table version: %d",pver->teamPhonVer);
   } else {
       cli_printf("......team phonetics table version: N/A");
   }

   if (CLI_ISBITSET(pver->valid,WBMD_VER_LOGO_CAT_VALID)) {
       cli_printf(".......logo category table version: %d",pver->logoCatVer);
   } else {
       cli_printf(".......logo category table version: N/A");
   }

   if (CLI_ISBITSET(pver->valid,WBMD_VER_LOGO_CH_VALID)) {
       cli_printf("........logo channel table version: %d",pver->logoChVer);
   } else {
       cli_printf("........logo channel table version: N/A");
   }

   if (CLI_ISBITSET(pver->valid,WBMD_VER_LOGO_SUPER_CAT_VALID)) {
        cli_printf(".logo super category table version: %d",pver->logoSuperCatVer);
   } else {
        cli_printf(".logo super category table version: N/A");
   }
   
   cli_printf("------------------------------------------------------"); 
}

#if SXM_USE_WBMD_EXT_IP
void show_ext_ver_table(SXM_WBMD_EXT_VER *pextver) {
  
   cli_printf("WBMD Extended Table Version -------------------------");
    
   if (CLI_ISBITSET(pextver->valid, WBMD_EXT_VER_INTEGRATED_VALID)) {
        cli_printf("...........extended integrated version: %d",pextver->IntegratedVer);
   } else {
        cli_printf("...........extended integrated version: N/A");
   }

   if (CLI_ISBITSET(pextver->valid,WBMD_EXT_VER_CAT_MEM_VALID)) {
        cli_printf("extended category member table version: %d",pextver->extCatMemVer);
   } else {
        cli_printf("extended category member table version: N/A");
   }

   if (CLI_ISBITSET(pextver->valid,WBMD_EXT_VER_CHN_VALID)) {
        cli_printf("........extended channel table version: %d",pextver->extChVer);
   } else {
        cli_printf("........extended channel table version: N/A");
   }
   cli_printf("------------------------------------------------------"); 
   
}
#endif

void show_evt_object(SXM_WBMD_EVT *pEvt) {

    UINT16 evtIndex; 

    cli_printf("WBMD Event Object------------------------------------");
    cli_printf("            valid:  %d", pEvt->valid);

    if (CLI_ISBITSET(pEvt->valid, SXM_WBMD_EVT_ID_VALID)) {
        cli_printf("               event id:  %d", pEvt->evtId);
    } else {
        cli_printf("               event id:  N/A");
    }
    if (CLI_ISBITSET(pEvt->valid, SXM_WBMD_EVT_LEAGUE_ID_VALID)) {
        cli_printf("              league ID:  %d", pEvt->evtLeagueID);
    } else {
        cli_printf("              league ID:  N/A");
    }
    if (CLI_ISBITSET(pEvt->valid, SXM_WBMD_EVT_GROUP_VALID)) {
        cli_printf("            event group:  \"%s\"", pEvt->evtGroup);
    } else {
        cli_printf("            event group:  N/A");
    }    
    if (CLI_ISBITSET(pEvt->valid, SXM_WBMD_EVT_TITLE_VALID)) {
        cli_printf("            event title:  \"%s\"", pEvt->evtTitle);
    } else {
        cli_printf("            event title:  N/A");
    }            
    if (CLI_ISBITSET(pEvt->valid, SXM_WBMD_EVT_MREF_VALID)) {
        cli_printf("            Mref number:  %d", pEvt->mRefNum);
    } else {
        cli_printf("            Mref number:  N/A");
    }    
 
    for(evtIndex = 0; evtIndex < pEvt->mRefNum; evtIndex++) {
        ushort sid = SXM_GET_MREF_WSID(pEvt->mRef[evtIndex]);

        cli_printf_for_sid(sid, "                   %u "
            "MRef = %u, TransID = %u, Hour = %u, Type = %u, SID = %u", 
            evtIndex,
            pEvt->mRef[evtIndex], 
            SXM_GET_MREF_TRANSID(pEvt->mRef[evtIndex]), 
            SXM_GET_MREF_HOUR(pEvt->mRef[evtIndex]), 
            SXM_GET_MREF_TYPE(pEvt->mRef[evtIndex]), 
            sid);
    }

    cli_printf("------------------------------------------------------");  
}

void show_evt_all_object(SXM_WBMD_ALL_EVT *pEvtAll) {
    
    UINT8 evtIndex;
    
    cli_printf("WBMD All Event Object---------------------------------");
    cli_printf("------------------------------------------------------");
    cli_printf("        event number:  %d", pEvtAll->evtNum);
    cli_printf("------------------------------------------------------");

    for (evtIndex = 0;evtIndex < pEvtAll->evtNum; evtIndex++) {
        cli_printf("              entry:  %d", evtIndex);
        show_evt_object(&pEvtAll->evt[evtIndex]);
    }
}

void show_wbmd_mref(uint mRef) {
    ushort sid = SXM_GET_MREF_WSID(mRef);

    cli_printf_for_sid(sid,"------------------------------------------------------"); 
    cli_printf_for_sid(sid,"WBMD MREF Object--------------------------------------");
    cli_printf_for_sid(sid,"------------------------------------------------------"); 

    /* display extracted mRef broken down to component level */
    cli_printf_for_sid(sid,"                      MREF: 0x%-8x", mRef);
    cli_printf_for_sid(sid,"                          SID = %-4d",SXM_GET_MREF_WSID(mRef));
    cli_printf_for_sid(sid,"                          TransID = %-4d",SXM_GET_MREF_TRANSID(mRef));
    cli_printf_for_sid(sid,"                          Hour = %-4d",SXM_GET_MREF_HOUR(mRef));
    cli_printf_for_sid(sid,"                          Type = %-4d", SXM_GET_MREF_TYPE(mRef));
        

}
#endif

#if (SXM_USE_GEN8)
void show_tm_list(IR_STORED_TRACK_INFO_STRUCT *pEntry, uint count) {
    uint x;

    cli_printf("------------------------------------------------------"); 
    cli_printf("TuneMix Track Information List------------------------");
    cli_printf("------------------------------------------------------"); 
    cli_printf(""); 
    cli_printf("# of Entries = %d", count);
    for (x = 0; x < count; x++) {
        cli_printf("Entry %d, SID = %d", x + 1, pEntry[x].chNum);
        cli_printf("Artist: %s", pEntry[x].wbmdCutInfo.artist);
        cli_printf("Song: %s", pEntry[x].wbmdCutInfo.song);
        if (pEntry[x].wbmdProgInfo.valid != 0) {
            cli_printf("Program: %s", pEntry[x].wbmdProgInfo.progTitle);
        }
        if (pEntry[x].wbmdSegInfo.valid != 0) {
            cli_printf("Segment: %s", pEntry[x].wbmdSegInfo.segTitle);
        }
        cli_printf("----------------------"); 
    }
    cli_printf(""); 
    cli_printf("------------------------------------------------------"); 
    cli_printf(" End TuneMix Track Information List-------------------");
    cli_printf("------------------------------------------------------"); 
    cli_printf(""); 
}
#endif

/************************************************************************
 *                                                                      *
 *            Data Structures from SXi                                  *
 *            ========================                                  *
 *                                                                      *
 *    These routines request a structure, then call the show function   *
 *    for that structure.                                               *
 *                                                                      *
 ************************************************************************/

#if !defined(SXM_USE_SMS)

static Value *show_audio_errno_command(CliParserDesc parserDesc, int si) {
    int rc;
    SXMAudioErrno err;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    rc = sxm_audio_extract_errno(&err);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_audio_extract_errno", rc);
    }
    else {
        show_audio_errno(&err);
    }

    return NULL;
}


#if (!SXM_USE_GEN8)
static Value *show_auth_state_command(CliParserDesc parserDesc, int si) {
    int rc;
    SXMAuthState authstate;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    if ((rc = sxm_sxi_extract_auth_state(&authstate)) != 0)
        cli_sdk_error("sxm_sxi_extract_auth_state", rc);
    else
        show_auth_state(&authstate);

    return NULL;
}

static Value *show_category_command(CliParserDesc parserDesc, int si) {
    SXMAudioCategoryObject p;
    int id = 0, rc;

    cli_parser_get_int(parserDesc, si, &id);

    if (0 <= id && id < 256) {
        if ((rc = sxm_audio_extract_category((byte)id, &p)) != 0)
            cli_sdk_error("sxm_audio_extract_category", rc);
        else
            show_category(id, &p.cat);
    }

    return NULL;
}

static Value *show_channel_command(CliParserDesc parserDesc, int si) {
    int sid = 0, rc;

    cli_parser_get_int(parserDesc, si, &sid);

    if (0 <= sid && sid < 384) {
        SXMAudioChannelObject p;
        memset(&p, 0, sizeof(p));
        if  ((rc = sxm_audio_extract_channel((ushort)sid, &p)) != 0)
            cli_sdk_error("sxm_audio_extract_channel", rc);
        else
            show_channel(sid, &p.channel);
    }

    return NULL;
}

static Value *show_event_command(CliParserDesc parserDesc, int si) {
    SXMAudioEventObject p;
    int rc;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    if ((rc = sxm_audio_extract_event(&p)) != 0)
        cli_sdk_error("sxm_audio_extract_event", rc);
    else
        show_event(&p.event);

    return NULL;
}


static Value *show_display_command(CliParserDesc parserDesc, int si) {
    SXMAudioDisplayObject p;
    int rc;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    if ((rc = sxm_audio_extract_display(&p)) != 0)
        cli_sdk_error("sxm_audio_extract_display", rc);
    else
        show_display(&p.display);

    return NULL;
}

static Value *show_eng_command(CliParserDesc parserDesc, int si)
{
    char *option;
    int rc;

    if  ((option = cli_parser_get_word(parserDesc, si)) == NULL)
    {
        cli_parser_error("show eng option [consult SXM for list]");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if (strequ(option, "audio"))
    {
        SXMEngAudioDecoder d;
        if ((rc = sxm_sxi_extract_eng_audio_decoder(&d)) != SXM_E_OK)
            cli_sdk_error("sxm_sxi_extract_eng_audio_decoder", rc);
        else
            show_bin((byte *)&d, sizeof(SXMEngAudioDecoder));
    }
    else if (strequ(option, "data"))
    {
        SXMEngDataLayer d;
        if  ((rc = sxm_sxi_extract_eng_data_layer(&d)) != SXM_E_OK)
            cli_sdk_error("sxm_sxi_extract_eng_data_layer", rc);
        else
            show_bin((byte *)&d, sizeof(SXMEngDataLayer));
    }
    else if (strequ(option, "debug"))
    {
        SXMEngDebug d;
        if ((rc = sxm_sxi_extract_eng_debug(&d)) != SXM_E_OK)
            cli_sdk_error("sxm_sxi_extract_eng_debug", rc);
        else
            show_bin((byte *)&d, sizeof(SXMEngDebug));
    }
    else if (strequ(option, "decoder"))
    {
        SXMEngDecoder d;
        if ((rc = sxm_sxi_extract_eng_decoder(&d)) != SXM_E_OK)
            cli_sdk_error("sxm_sxi_extract_eng_decoder", rc);
        else
            show_bin((byte *)&d, sizeof(SXMEngDecoder));
    }
    else if (strequ(option, "fa"))
    {
        SXMFactory f;
        if ((rc = sxm_sxi_extract_eng_fa(&f)) != SXM_E_OK)
            cli_sdk_error("sxm_sxi_extract_eng_fa", rc);
        else
            show_bin((byte *)&f, sizeof(SXMFactory));
    }
    else if (strequ(option, "memory"))
    {
        SXMEngMemory m;
        if  ((rc = sxm_sxi_extract_eng_memory(&m)) != SXM_E_OK)
            cli_sdk_error("sxm_sxi_extract_eng_memory", rc);
        else
            show_bin((byte *)&m, sizeof(SXMEngMemory));
    }
    else if (strequ(option, "mfc"))
    {
        uint m;
        if ((rc = sxm_sxi_extract_eng_mfc(&m)) != SXM_E_OK)
            cli_sdk_error("sxm_sxi_extract_eng_mfc", rc);
        else
            show_bin((byte *)&m, sizeof(uint));
    }
    else if (strequ(option, "offset"))
    {
        SXMEngOffset o;
        if  ((rc = sxm_sxi_extract_eng_offset(&o)) != SXM_E_OK)
            cli_sdk_error("sxm_sxi_extract_eng_offset", rc);
        else
            show_bin((byte *)&o, sizeof(SXMEngOffset));
    }
    else if (strequ(option, "pipe"))
    {
        SXMEngPipe p;
        if ((rc = sxm_sxi_extract_eng_pipe(&p)) != SXM_E_OK)
            cli_sdk_error("sxm_sxi_extract_eng_pipe", rc);
        else
            show_bin((byte *)&p, sizeof(SXMEngPipe));
    }
    else if (strequ(option, "quality"))
    {
        SXMEngQuality q;
        if ((rc = sxm_sxi_extract_eng_quality(&q)) != SXM_E_OK)
            cli_sdk_error("sxm_sxi_extract_eng_quality", rc);
        else
            show_bin((byte *)&q, sizeof(SXMEngQuality));
    }
    else if (strequ(option, "queue"))
    {
        SXMEngQueue q;
        if ((rc = sxm_sxi_extract_eng_queue(&q)) != SXM_E_OK)
            cli_sdk_error("sxm_sxi_extract_eng_queue", rc);
        else
            show_bin((byte *)&q, sizeof(SXMEngQueue));
    }
    else if (strequ(option, "upc"))
    {
        SXMEngUPC u;
        if ((rc = sxm_sxi_extract_eng_upc(&u)) != SXM_E_OK)
            cli_sdk_error("sxm_sxi_extract_eng_upc", rc);
        else
            show_bin((byte *)&u, sizeof(SXMEngUPC));
    }
    else
    {
        cli_parser_error("Unknown eng option '%s'", option);
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    CLI_RET_INT(rc);
}

static Value *show_gps_command(CliParserDesc parserDesc, int si) {
    SXMGPS p;
    int rc;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    if  ((rc = sxm_sxi_extract_gps(&p)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_extract_gps", rc);
    else
        show_gps(&p);

    return NULL;
}

static Value *show_ip_device_auth_command(CliParserDesc parserDesc, int si) {
    int rc;
    SXMIPDeviceAuth ipauth;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    rc = sxm_sxi_extract_ip_device_auth(&ipauth);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_sxi_extract_ip_device_auth", rc);
    }
    else {
        show_ip_device_auth(&ipauth);
    }
    return NULL;
}

static Value *show_link_command(CliParserDesc parserDesc, int si) {
    SXMLink p;
    int rc;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    if  ((rc = sxm_sxi_extract_link(&p)) != SXM_E_OK)
        cli_sdk_error("sxm_sxi_extract_link", rc);
    else
        show_link(&p);
    return NULL;
}   

static Value *show_package_command(CliParserDesc parserDesc, int si) {
    SXMAudioPackageObject p;
    int rc;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    if  ((rc = sxm_audio_extract_package(&p)) != SXM_E_OK)
        cli_sdk_error("sxm_audio_extract_package", rc);
    else
        show_package(&p.package);
    return NULL;
}   

static Value *show_la_pad_command(CliParserDesc parserDesc, int si) {
    SXMAudioContentObject p;
    int sid = 0;
    int rc;

    cli_parser_get_int(parserDesc, si, &sid);

    if (0 <= sid && sid < 384) {
        if  ((rc = sxm_audio_extract_content((ushort)sid, &p)) != SXM_E_OK)
            cli_sdk_error("sxm_audio_extract_content", rc);
        else
            show_lapad((ushort)sid, &p.lapad);
    }
    return NULL;
}   

static Value *show_pad_command(CliParserDesc parserDesc, int si) {
    SXMAudioContentObject p;
    int sid = 0;
    int rc;

    cli_parser_get_int(parserDesc, si, &sid);

    if (0 <= sid && sid < 384) {
        if ((rc = sxm_audio_extract_content((ushort)sid, &p)) != SXM_E_OK)
            cli_sdk_error("sxm_audio_extract_content", rc);
        else
            show_pad((ushort)sid, &p.pad);
    }
    return NULL;
}


static Value *show_radio_command(CliParserDesc parserDesc, int si) {
    SXMAudioRadioObject m;
    int rc;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    if  ((rc = sxm_audio_extract_radio(&m)) != 0)
        cli_sdk_error("sxm_audio_extract_radio", rc);
    else
        show_radio(&m.radio);
    return NULL;
}

static Value *show_signal_command(CliParserDesc parserDesc, int si) {
    SXMAudioSignalObject p;
    int rc;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    if ((rc = sxm_audio_extract_signal(&p)) != 0)
        cli_sdk_error("sxm_audio_extract_signal", rc);
    else
        show_signal(&p.signal);
    return NULL;
}


static Value *show_subs_command(CliParserDesc parserDesc, int si) {
    SXMAudioSubscriptionObject p;
    SXMSubscriptionNotification sn;
    SXMAudioTimeObject sxmtime;
    UINT8 sn_state;
    int rc;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    /* Note State will always be used as it initial value, until HMI can save to NVM, then they can retrieve is last known
    value and send it down to the api below */
    sn_state = 0xff;

    if ((rc = sxm_audio_extract_subscription(&p)) != 0)
        cli_sdk_error("sxm_audio_extract_subscription", rc);
    else {
        show_subscription(&p.subscription);

#if SXM_USE_SUBNOTIFICATION
        if ((rc = sxm_audio_extract_time(&sxmtime)) != 0)
            cli_sdk_error("sxm_audio_extract_time", rc);
        else {
            /* Call Subscription Notification Calculator */
            if (( rc = sxm_sxi_extract_sub_notification(&sn, &p.subscription, sxmtime.time, &sn_state)) != SXM_E_NO_SUBNOTIFICATION)
            {
                show_sub_notification(&sn);
            }
            else
            {
                /* Either Module has been suspended, or it is not in the suspend alert state */
                cli_sdk_error("Subscription Notification is not currently active.", rc);
            }
        }
#endif
    }
    return NULL;
}

static Value *show_time_command(CliParserDesc parserDesc, int si) {
    SXMAudioTimeObject p;
    int rc;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    if ((rc = sxm_audio_extract_time(&p)) != 0)
        cli_sdk_error("sxm_audio_extract_time", rc);
    else
        show_time(&p.time);
    return NULL;
}


static Value *show_tune_command(CliParserDesc parserDesc, int si) {
    SXMAudioContentObject p;
    int rc;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

   /* tune channel information */
    if((rc = sxm_audio_extract_content((ushort)gTunedSID, &p)) == SXM_E_OK) {
        show_channel(gTunedSID, &p.channel.channel);
        show_pad((ushort)gTunedSID, &p.pad);
    } else {
        cli_sdk_error("sxm_audio_extract_content", rc);
    }

    return NULL;
}
#endif

/*******************************************************************************/

static Prefix commands[] = {
    {"audio_errno", &show_audio_errno_command, "shows the last audio arrno value"},
#if (!SXM_USE_GEN8)
    {"auth_state", show_auth_state_command, "show the last Auth State data"},
    {"category", show_category_command, "N. display category data for ID N"},
    {"channel", show_channel_command, "N. display channel data for SID N"},
    {"display", show_display_command, "display the last radio advisory"},
    {"eng", show_eng_command, "display an engineering structure"},
    {"event", show_event_command, "display the last radio event"},
    {"gps", show_gps_command, "display the radio GPS data"},
    {"help", help_command, "print this text"},
    {"ip_auth", show_ip_device_auth_command, "show the last IP Device Auth data"},
    {"lapad", show_la_pad_command, "N. display the lookahead PAD for a channel"},
    {"link", show_link_command, "display the radio link statistics"},
    {"package", show_package_command, "display the authorization package"},
    {"pad", show_pad_command, "N. display the PAD for a channel"},
    {"radio", show_radio_command, "display the radio object"},
    {"signal", show_signal_command, "show the signal monitor data"},
    {"subscription", show_subs_command, "show the subscription status of the radio"},
    {"time", show_time_command, "display the radio time"},
    {"tune", show_tune_command, "display the tuned channel information"},
    {"version", show_version_command, "display the SDK version"},
    {NULL, NULL, NULL}
#else 
    {"help", help_command, "print this text"},
    {"version", show_version_command, "display the SDK version"},
    {NULL, NULL, NULL}
#endif
};
#else
static Prefix commands[] = {
    {"help", help_command, "print this text"},
    {"version", show_version_command, "display the SDK version"},
    {NULL, NULL, NULL}
};
#endif

static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

static Value *show_version_command(CliParserDesc parserDesc, int si) {

    SXMSxeVerNum sxe_ver_num;

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    //  Displaying SDK version number 
    sxm_sdk_get_version(&sxe_ver_num);
    cli_printf("SXe Version Number (Major.Minor.Inc): %d.%d.%d",
         sxe_ver_num.major_ver,sxe_ver_num.minor_ver,sxe_ver_num.inc_ver);
    cli_printf("SXe Release Date:                     %d/%d/%d\n",
         sxe_ver_num.month,sxe_ver_num.day,sxe_ver_num.year);

    return NULL;
}

Value *cli_show_command(CliParserDesc parserDesc, int si)
{
    Value *oref = cli_parser_get(parserDesc, si);

    if (oref == NULL)
    {
        cli_parser_error("cli_show:  argument expected");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if (oref->type == VALUE_ERROR)
        cli_printf("ERROR: %d", oref->v.i);
    else if (oref->type == VALUE_INT)
        cli_printf("%d ", oref->v.i);
    else if (oref->type == VALUE_TIME_T)
        cli_printf("%lld ", (long long int)oref->v.t);
    else if (oref->type == VALUE_FIX)
    {
#if SXM_USE_FIX
        char fb[SXM_FIXED_DISPLAY_BUFFER_SIZE];
        cli_printf("%s ", sxm_fix_sprint(fb, oref->v.f));
#else
        cli_printf("%f ", oref->v.f);
#endif
    }
    else if (oref->type == VALUE_WORD)
        cli_parser_dispatch(parserDesc, "show", si, commands);
    else if (oref->type == VALUE_STRING ||
             oref->type == VALUE_QSTRING)
        cli_printf("%s ", oref->v.s);
    else if (oref->type == VALUE_HANDLE)
        cli_printf("%08x ", oref->v.p);
    else if (oref->type == VALUE_ARRAY)
    {
        Array *a = (Array *)oref->v.p;
        int i;
        cli_printf("Array%08x[%d] of %d ", oref->v.p, a->count, a->size);
        if (a->size == 1)
        {
            for (i = 0; i < a->count; i++)
            cli_printf("    Byte[%3d] = %02x", i, a->array.b[i]);
        }
        else if (a->size == 2)
        {
            for  (i = 0; i < a->count; i++)
            cli_printf("    Short[%3d] = %04x", i, a->array.s[i]);
        }
        else if (a->size == 4)
        {
            for  (i = 0; i < a->count; i++)
        cli_printf("    Int[%3d] = %08x", i, a->array.i[i]);
        }
    } else
        cli_show_value(oref);

    return oref;
}

