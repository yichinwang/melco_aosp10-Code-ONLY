/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_graphwx_extract.c
 * \author Leslie French
 * \date 8/20/2013
 *
 * Convert bitpacked data to useful objects.
 *
 ******************************************************************************/

#include <sxm_build.h>
#if !SXM_USE_FIX
#include <sxm_graphwx_extract.h>
#include <sxm_graphwx_expand_internal.h>
#include <util/sxm_bytebuff.h>
#include <util/sxm_noname_internal.h>
#include <sxm_pal.h>
#include <ctype.h>

#ifdef DEBUG_VAR
#undef DEBUG_VAR
#endif
#define DEBUG_VAR   debugLevel

#ifdef DEBUG_TAG
#undef DEBUG_TAG
#endif
#define DEBUG_TAG   "WXGEXT"

static int count;
static int debugLevel = 0;

/*****************************************************************************//**
 *
 * The function sxm_graphwx_set_debug set debug Lvl for extract method logging
 *
 * \param[in] debugLevel    Level of debugging desired.
 *
 ********************************************************************************/
void sxm_graphwx_set_debug(int debug_lvl) {
    debugLevel = debug_lvl;
    sxm_graphwx_expand_set_debug(debug_lvl);
}

/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_weather_advisory extracts an decompressed
 * Center Weather Advisories product into an understandable structure.
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
 ********************************************************************************/
int sxm_graphwx_extract_weather_advisory(SXMWxExtractor *ext)
{
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 0)) {
        rc = SXM_E_NOMEM;
    }
    else {
        SXMWxAdvisories *m = &ext->m->advisories;
        int i;

        memset(m, 0, sizeof(*m));

        m->start.year = sxm_bytebuff_g2(&b);
        m->start.mon = sxm_bytebuff_b1(&b);
        m->start.day = sxm_bytebuff_b1(&b);
        m->start.hour = sxm_bytebuff_b1(&b);
        m->start.min = sxm_bytebuff_b1(&b);

        m->end.year = sxm_bytebuff_g2(&b);
        m->end.mon = sxm_bytebuff_b1(&b);
        m->end.day = sxm_bytebuff_b1(&b);
        m->end.hour = sxm_bytebuff_b1(&b);
        m->end.min = sxm_bytebuff_b1(&b);

        m->type = sxm_bytebuff_b1(&b);
        m->num_vertices = sxm_bytebuff_b1(&b);

        m->num_text_chars = sxm_bytebuff_g2(&b);

        for (i = 0; i < m->num_vertices; i++) {

            m->p[i].lat = (short)sxm_bytebuff_g2(&b) / 100.0f;
            m->p[i].lon = (short)sxm_bytebuff_g2(&b) / 100.0f;
        }

        sxm_bytebuff_blob(&b, m->text, m->num_text_chars);

        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
        else {
            byte *c, *end;
            c = (byte*)m->text;
            end = c + m->num_text_chars;
            for (; c < end && rc != SXM_E_NOENT; c++) {
                if (!(isprint((int)*c) || isspace((int)*c))) {
                    rc = SXM_E_NOENT;
                }
            }
        }
        ext->b = b.b;
    }

    return rc;
}
/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_airmet extracts an decompressed
 * Airmet product into an understandable structure.
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
 ********************************************************************************/
int sxm_graphwx_extract_airmet(SXMWxExtractor *ext)
{
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 0)) {
        rc = SXM_E_NOMEM;
    }
    else {
        SXMWxAirmet *m = &ext->m->a;
        int i;

        memset(m, 0, sizeof(*m));

        m->issue.year = sxm_bytebuff_g2(&b);
        m->issue.mon = sxm_bytebuff_b1(&b);
        m->issue.day = sxm_bytebuff_b1(&b);
        m->issue.hour = sxm_bytebuff_b1(&b);
        m->issue.min = sxm_bytebuff_b1(&b);

        m->start.year = sxm_bytebuff_g2(&b);
        m->start.mon = sxm_bytebuff_b1(&b);
        m->start.day = sxm_bytebuff_b1(&b);
        m->start.hour = sxm_bytebuff_b1(&b);
        m->start.min = sxm_bytebuff_b1(&b);

        m->end.year = sxm_bytebuff_g2(&b);
        m->end.mon = sxm_bytebuff_b1(&b);
        m->end.day = sxm_bytebuff_b1(&b);
        m->end.hour = sxm_bytebuff_b1(&b);
        m->end.min = sxm_bytebuff_b1(&b);

        m->type = sxm_bytebuff_b1(&b);
        sxm_bytebuff_skip(&b, 3);     //4-byte Little-endian
        m->sub_type = sxm_bytebuff_b1(&b);
        sxm_bytebuff_skip(&b, 3);     //4-byte Little-endian
        m->gtype = sxm_bytebuff_b1(&b);
        sxm_bytebuff_blob(&b, m->id, 17);
        m->vcount = sxm_bytebuff_b1(&b);
        m->tcount = sxm_bytebuff_g2(&b);

        for (i = 0; i < m->vcount; i++)
        {
            m->p[i].lat = (short)sxm_bytebuff_g2(&b) / 100.0f;
            m->p[i].lon = (short)sxm_bytebuff_g2(&b) / 100.0f;
        }

        sxm_bytebuff_blob(&b, m->text, m->tcount);

        ext->b = b.b;

        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
    }
    return rc;
}

/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_bufr extract a bufr weather product into an
 * understandable structure
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
 ********************************************************************************/
int sxm_graphwx_extract_bufr(SXMWxExtractor *ext)
{
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 0)) {
        rc = SXM_E_NOMEM;
    }
    else {
        SXMWxBufr *m = &ext->m->b;

        memset(m, 0, sizeof(*m));

        //  section 0 - Indicator Section
        m->sections[0].section = b.b;
        m->sections[0].length = 8;
        sxm_bytebuff_skip(&b, 4);
        // simulate sxm_bytebuff_b3() - big endian 3-byte number
        m->length = (uint)sxm_bytebuff_b2(&b) << 8;
        m->length |= (uint)sxm_bytebuff_b1(&b);
        m->edition = sxm_bytebuff_b1(&b);

        //  section 1 - Identification Section
        m->sections[1].section = b.b;
        // simulate sxm_bytebuff_b3() - big endian 3-byte number
        m->sections[1].length = (uint)sxm_bytebuff_b2(&b) << 8;
        m->sections[1].length |= (uint)sxm_bytebuff_b1(&b);
        m->table = sxm_bytebuff_b1(&b);
        m->sub_center = sxm_bytebuff_b1(&b);
        m->center = sxm_bytebuff_b1(&b);
        m->sequence = sxm_bytebuff_b1(&b);
        m->s2 = sxm_bytebuff_b1(&b);
        m->category = sxm_bytebuff_b1(&b);
        m->sub_category = sxm_bytebuff_b1(&b);
        m->master_version = sxm_bytebuff_b1(&b);
        m->local_version = sxm_bytebuff_b1(&b);
        m->date.year = (ushort)(2000 + sxm_bytebuff_b1(&b));
        m->date.mon = sxm_bytebuff_b1(&b);
        m->date.day = sxm_bytebuff_b1(&b);
        m->date.hour = sxm_bytebuff_b1(&b);
        m->date.min = sxm_bytebuff_b1(&b);
        sxm_bytebuff_skip(&b, 1);

        //  section 2 - Optional Section
        if (m->s2 & 1)
        {
            m->sections[2].section = b.b;
            m->sections[2].length = (uint)sxm_bytebuff_b2(&b) << 8;
            m->sections[2].length |= (uint)sxm_bytebuff_b1(&b);
            sxm_bytebuff_skip(&b, m->sections[2].length - 3);
        }

        //  section 3 - Data description Section
        m->sections[3].section = b.b;
        m->sections[3].length = (uint)sxm_bytebuff_b2(&b) << 8;
        m->sections[3].length |= (uint)sxm_bytebuff_b1(&b);
        sxm_bytebuff_skip(&b, 1);
        m->nds = sxm_bytebuff_b2(&b);
        m->fmt = sxm_bytebuff_b1(&b);
        sxm_bytebuff_skip(&b, m->sections[3].length - 7);

        //  section 4 - Data Section
        m->sections[4].section = b.b + 4;
        m->sections[4].length = (uint)sxm_bytebuff_b2(&b) << 8;
        m->sections[4].length |= (uint)sxm_bytebuff_b1(&b);
        sxm_bytebuff_skip(&b, m->sections[4].length - 3);

        //  section 5 - End Section
        m->sections[5].section = b.b;
        m->sections[5].length = 4;
        sxm_bytebuff_skip(&b, 4);

        ext->b = b.b;

        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
    }
    return rc;
}

/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_can_msg extract a text weather product
 * into an understandable structure. e.g. Canadian weather warnings.
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
 ********************************************************************************/
int sxm_graphwx_extract_can_msg(SXMWxExtractor *ext)
{
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 0)) {
        rc = SXM_E_NOMEM;
    }
    else {
        SXMWxCanMessage *m = &ext->m->can;
        uint t = 0;
        unsigned int i, j;
        char c;

        memset(m, 0, sizeof(*m));

        m->start.year = sxm_bytebuff_g2(&b);
        m->start.mon = sxm_bytebuff_b1(&b);
        m->start.day = sxm_bytebuff_b1(&b);
        m->start.hour = sxm_bytebuff_b1(&b);
        m->start.min = sxm_bytebuff_b1(&b);

        m->end.year = sxm_bytebuff_g2(&b);
        m->end.mon = sxm_bytebuff_b1(&b);
        m->end.day = sxm_bytebuff_b1(&b);
        m->end.hour = sxm_bytebuff_b1(&b);
        m->end.min = sxm_bytebuff_b1(&b);

        m->zc = sxm_bytebuff_b1(&b);
        i = 0;
        j = 0;

        // Zone IDs are null terminated.
        while ((c = (char)sxm_bytebuff_b1(&b)) != 0)
        {
            // Zone IDs are comma separated
            if (c == ',')
            {
                //Start a new zone.
                i++;
                if ((i < m->zc) && (i < 256)) {
                    j = 0;
                }
                else {
                    /* Error: more items in Zone List string than allowed / defined
                       Skipping extra items */
                    while ((c = (char)sxm_bytebuff_b1(&b)) != 0);
                    // exiting to the next field
                    break;
                }
            }
            else
            {
                //Append zone text
                if (j < sizeof(m->zones[0].zone) - 1) {
                    m->zones[i].zone[j++] = c;
                }
                else {
                    m->zones[i].zone[j] = '\0';
                }
            }
        }

        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            ext->b = b.b;
            return SXM_E_NOENT;
        }

        //Point at bulletin type.
        m->type = (char)sxm_bytebuff_b1(&b);
        sxm_bytebuff_blob(&b, m->code, 4);

        while ((c = (char)sxm_bytebuff_b1(&b)) != 0)
        {
            if (t < sizeof(m->text) - 1) {
                if (c != 13) {
                    m->text[t++] = c;
                }
            }
        }
        m->text[t] = '\0';

        ext->b = b.b;

        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
    }

    return rc;
}

/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_city extracts a city forecast text weather
 * product into an understandable structure.
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
 ********************************************************************************/
int sxm_graphwx_extract_city(SXMWxExtractor *ext)
{
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 0)) {
        rc = SXM_E_NOMEM;
    }
    else {
        SXMWxCity *m = &ext->m->c;

        memset(m, 0, sizeof(*m));

        if (ext->state == 0)
        {
            ushort scount = sxm_bytebuff_g2(&b);
            sxm_graphwx_set_count(ext, scount - 1);
            ext->state = 1;
        }

        sxm_bytebuff_string(&b, m->name, sizeof(m->name) - 1);

        m->point.lat = (short)sxm_bytebuff_g2(&b) / 100.0f;
        m->point.lon = (short)sxm_bytebuff_g2(&b) / 100.0f;

        sxm_bytebuff_string(&b, m->time1, sizeof(m->time1) - 1);
        sxm_bytebuff_string(&b, m->phrase1, sizeof(m->phrase1) - 1);
        sxm_bytebuff_string(&b, m->time2, sizeof(m->time2) - 1);
        sxm_bytebuff_string(&b, m->phrase2, sizeof(m->phrase2) - 1);
        sxm_bytebuff_string(&b, m->time3, sizeof(m->time3) - 1);
        sxm_bytebuff_string(&b, m->phrase3, sizeof(m->phrase3) - 1);

        ext->b = b.b;
        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
    }
    return rc;
}

/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_datis extracts an decompressed
 * Digital ATIS (D-ATIS) product into an understandable structure.
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
 ********************************************************************************/
int sxm_graphwx_extract_datis(SXMWxExtractor *ext)
{
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 0)) {
        rc = SXM_E_NOMEM;
    }
    else {
        SXMWxDAtis *m = &ext->m->da;
        memset(m, 0, sizeof(*m));

        sxm_bytebuff_blob(&b, m->icao, 4);
        m->date.year = sxm_bytebuff_g2(&b);
        m->date.mon = sxm_bytebuff_b1(&b);
        m->date.day = sxm_bytebuff_b1(&b);
        m->date.hour = sxm_bytebuff_b1(&b);
        m->date.min = sxm_bytebuff_b1(&b);
        m->type = sxm_bytebuff_b1(&b);
        m->version = sxm_bytebuff_b1(&b);
        m->tcount = sxm_bytebuff_g2(&b);
        sxm_bytebuff_blob(&b, m->text, m->tcount);

        ext->b = b.b;
        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
    }
    return rc;
}


/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_stat extracts a statistics product for WxMa
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
 ********************************************************************************/
int sxm_graphwx_extract_stat(SXMWxExtractor *ext) {
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 0)) {
        rc = SXM_E_NOMEM;
    }
    else {
        int i;
        SXMWxStat *m = &ext->m->stat;
        
        memset(m, 0, sizeof(*m));

        sxm_bytebuff_skip(&b, 22);

        for (i = 0; i < 512; i++) {
            if (i == 34) { //Fix stat for Station list product
                m->stat[i].curr = 13;
                m->stat[i].max = 13;
                sxm_bytebuff_skip(&b, 2);
            }
            else {
                m->stat[i].curr = sxm_bytebuff_b1(&b);
                m->stat[i].max = sxm_bytebuff_b1(&b);
            }
        }

        ext->b = b.b;
        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
    }
    return rc;
}

/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_legacy_stat extracts a statistics product for WxAgw
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
 ********************************************************************************/
int sxm_graphwx_extract_legacy_stat(SXMWxExtractor *ext) {
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 0)) {
        rc = SXM_E_NOMEM;
    }
    else {
        int i;
        SXMWxStat *m = &ext->m->stat;
        int b1, b2;
        int lim;

        memset(m, 0, sizeof(*m));

        sxm_bytebuff_skip(&b, 2);
        b1 = sxm_bytebuff_b1(&b);
        b2 = sxm_bytebuff_b1(&b);
        lim = ((int)b2 << 8) |b1;

        for (i = 0; i < lim; i++) {
            if (i == 23) { //Fix stat for Legacy Stat product
                m->stat[i].curr = 1;
                m->stat[i].max = 1;
                sxm_bytebuff_skip(&b, 2);
            }
            else {
                m->stat[i].curr = sxm_bytebuff_b1(&b);
                m->stat[i].max = sxm_bytebuff_b1(&b);
            }
        }

        ext->b = b.b;
        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
    }
    return rc;
}

/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_echotop extract a NEXRAD Storm Cells weather
 *  product into an understandable SXMWxExtractor structure.
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
 ********************************************************************************/
int sxm_graphwx_extract_echotop(SXMWxExtractor *ext)
{
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 0)) {
        rc = SXM_E_NOMEM;
    }
    else {
        SXMWxEchotop *m = &ext->m->e;

        if (ext->state == 0)
        {
            ushort scount = sxm_bytebuff_g2(&b);
            sxm_graphwx_set_count(ext, scount - 1);
            ext->state = 1;
        }

        memset(m, 0, sizeof(*m));

        m->hour = sxm_bytebuff_b1(&b);
        m->minute = sxm_bytebuff_b1(&b);
        m->point.lon = (float)(int)sxm_bytebuff_g4(&b) / 1000.0f;
        m->point.lat = (float)(int)sxm_bytebuff_g4(&b) / 1000.0f;
        m->echotop = (uint)(sxm_bytebuff_g2(&b) * 100);
        m->heading = sxm_bytebuff_g2(&b);
        m->speed = sxm_bytebuff_g2(&b);
        m->storm_type = sxm_bytebuff_b1(&b);
        sxm_bytebuff_blob(&b, m->id, 8);

        ext->b = b.b;
        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
    }
    return rc;
}

/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_grid extracts a grid based weather product
 * into an understandable structure.  e.g. Winds Aloft.
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
 ********************************************************************************/
int sxm_graphwx_extract_grid(SXMWxExtractor *ext)
{
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 0)) {
        rc = SXM_E_NOMEM;
    }
    else {
        int pcount;
        byte high = 0;
        byte t, h, value;
        int rl;
        byte *out;
        SXMWxGrid *m = &ext->m->g;
        memset(m, 0, sizeof(*m));
        m->obj_cnt = -1;

        if (ext->product->section_count == 1 && ext->usecount == 0)
            {
                //We got only first section. Extract and send object counter to the client
                //To extract objects client should pass second section and set count
                //using  sxm_graphwx_set_count before calling to sxm_graphwx_next_section
                //but after sxm_graphwx_begin
                m->obj_cnt = sxm_bytebuff_b1(&b);
                ext->b = b.b;
                return SXM_E_OK;
            }

        if (ext->product->section_count > 1 && ext->section == 0 )
        {
            //We cot all sections at a time. Handle the first one.
            count = sxm_bytebuff_b1(&b);
            ext->b = b.b;
            return SXM_E_NOENT;
        }

        if (count)
        {
            //Prepare to extract second section in case of all sections at a time
            sxm_graphwx_set_count(ext, count - 1);
            count = 0;
        }

        //Extract next object for any scenario(one or all sections at a time)
        m->parameter = sxm_bytebuff_b1(&b);
        m->level_type = sxm_bytebuff_b1(&b);
        m->level = (short)sxm_bytebuff_g2(&b);
        m->model.year = (ushort)(2000 + sxm_bytebuff_b1(&b));
        m->model.mon = sxm_bytebuff_b1(&b);
        m->model.day = sxm_bytebuff_b1(&b);
        m->model.hour = sxm_bytebuff_b1(&b);
        m->model.min = sxm_bytebuff_b1(&b);
        m->valid.year = (ushort)(2000 + sxm_bytebuff_b1(&b));
        m->valid.mon = sxm_bytebuff_b1(&b);
        m->valid.day = sxm_bytebuff_b1(&b);
        m->valid.hour = sxm_bytebuff_b1(&b);
        m->valid.min = sxm_bytebuff_b1(&b);
        m->nx = (short)sxm_bytebuff_g2(&b);
        m->ny = (short)sxm_bytebuff_g2(&b);
        m->start.lat = (float)(int)sxm_bytebuff_g4(&b) / 1000.0f;
        m->start.lon = (float)(int)sxm_bytebuff_g4(&b) / 1000.0f;
        m->end.lat = (float)(int)sxm_bytebuff_g4(&b) / 1000.0f;
        m->end.lon = (float)(int)sxm_bytebuff_g4(&b) / 1000.0f;
        m->dlat = (short)sxm_bytebuff_g2(&b) / 1000.0f;
        m->dlon = (short)sxm_bytebuff_g2(&b) / 1000.0f;

        pcount = m->nx*m->ny;
        out = m->grid;

        while (pcount > 0)
        {
            t = sxm_bytebuff_b1(&b);

            h = t >> 4;
            rl = 0;
            value = (byte)(high | (t & 15));

            if (h <= 12) {
                rl = h + 1;
            }
            else if (h == 13) {
                rl = sxm_bytebuff_g2(&b) + 1;
            }
            else if (h == 14) {
                rl = sxm_bytebuff_b1(&b) + 1;
            }
            else if (h == 15) {
                high = (byte)(t << 4);
            }

            while (rl-- > 0) {
                *out++ = value;
                pcount--;
            }
        }

        ext->b = b.b;

        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
    }
    return rc;
}

/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_lonlat extracts a lightning weather product
 * into an understandable structure.
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
********************************************************************************/
int sxm_graphwx_extract_lonlat(SXMWxExtractor *ext)
{
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 0)) {
        rc = SXM_E_NOMEM;
    }
    else {
        SXMPoint *m = &ext->m->p;

        memset(m, 0, sizeof(*m));

        if (ext->state == 0)
        {
            ushort scount = sxm_bytebuff_g2(&b);
            sxm_graphwx_set_count(ext, scount - 1);
            ext->state = 1;
        }

        m->lat = (short)sxm_bytebuff_g2(&b) / 100.0f;
        m->lon = (short)sxm_bytebuff_g2(&b) / 100.0f;

        ext->b = b.b;

        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
    }

    return rc;
}

/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_message extracts a message based weather
 * product into an understandable structure. e.g. Marine Warnings.
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
 ********************************************************************************/
int sxm_graphwx_extract_message(SXMWxExtractor *ext)
{
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 0)) {
        rc = SXM_E_NOMEM;
    }
    else {
        char c;
        BOOL found = FALSE;
        uint i = 0;
        SXMWxMessage *m = &ext->m->txt;

        memset(m, 0, sizeof(*m));

        while (((c = (char)sxm_bytebuff_b1(&b)) != 0) && (i < sizeof(m->text) - 3)) {
            if (c == '$') {
                if (found) {
                    break;
                }
                else {
                    found = TRUE;
                }
            }
            else {
                m->text[i++] = c;
                if (found) {
                    found = FALSE;
                }
            }
        }
        m->text[i++] = '$';
        m->text[i++] = '$';
        m->text[i] = '\0';

        ext->b = b.b;

        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
    }
    return rc;
}

/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_metar extracts a metar based weather product
 * into an understandable structure. e.g. Aviation CONUS METAR.
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
 ********************************************************************************/
int sxm_graphwx_extract_metar(SXMWxExtractor *ext)
{
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 0)) {
        rc = SXM_E_NOMEM;
    }
    else {
        byte c;
        uint ix = 0;
        SXMWxMetar *m = &ext->m->m;

        memset(m, 0, sizeof(*m));

        sxm_bytebuff_blob(&b, m->icao, 4);
        m->is_min = sxm_bytebuff_b1(&b) & 0x3F;
        m->is_hr = sxm_bytebuff_b1(&b) & 0x1F;
        m->is_day = sxm_bytebuff_b1(&b) & 0x1F;

        c = sxm_bytebuff_b1(&b);
        m->graphics = (c >> 7) & 0x01;
        m->flight_rules = (c >> 4) & 0x07;
        m->weather = (c >> 3) & 0x01;
        m->obscurations = (c >> 2) & 0x01;
        m->worst_weather = c & 0x03;

        m->wind_speed = sxm_bytebuff_b1(&b);
        m->wind_dir = sxm_bytebuff_b1(&b);

        while ((c = sxm_bytebuff_b1(&b)) != 0x1E)
        {
            if (b.state != SXM_BYTEBUFF_STATE_OK) {
                break;
            }
            if (ix < sizeof(m->metar) - 1) {
                if (c != 13)
                {
                    m->metar[ix++] = (char)c;
                }
            }
        }
        ext->b = b.b;

        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
    }
    return rc;
}

/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_nws extracts an national weather service
 * based weather product into an understandable structure.
 * e.g. Mesoscale Discussions.
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
 ********************************************************************************/
int sxm_graphwx_extract_nws(SXMWxExtractor *ext)
{
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    /* Skipping unknown 2 bytes  (possibly NOAAPORT index)
       then the CCB Header <01> <0d> <0d> <0a> */
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 6)) {
        rc = SXM_E_NOMEM;
    }
    else {
        char c;
        uint i = 0;
        SXMWxMessage *m = &ext->m->txt;

        memset(m, 0, sizeof(*m));

        while ((c = (char)sxm_bytebuff_b1(&b)) != 3)
        {
            if (i < sizeof(m->text) - 1) {
                if (c != 13)
                {
                    m->text[i++] = c;
                }
            }
        }

        m->text[i] = '\0';

        ext->b = b.b + 1;

        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
    }
    return rc;
}

/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_pirep extracts a pilot report based weather
 * product into an understandable structure.
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
 ********************************************************************************/
int sxm_graphwx_extract_pirep(SXMWxExtractor *ext)
{
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 0)) {
        rc = SXM_E_NOMEM;
    }
    else {
        int i;
        SXMWxPirep *m = &ext->m->pirep;

        memset(m, 0, sizeof(*m));

        m->type = sxm_bytebuff_b1(&b);
        sxm_bytebuff_blob(&b, m->nav_fix, 4);
        m->range = sxm_bytebuff_g2(&b);
        m->direction = sxm_bytebuff_g2(&b);
        m->location.lat = (short)sxm_bytebuff_g2(&b) / 100.0f;
        m->location.lon = (short)sxm_bytebuff_g2(&b) / 100.0f;
        m->date.year = (ushort)(2000 + sxm_bytebuff_b1(&b));
        m->date.mon = (byte)(sxm_bytebuff_b1(&b) + 1);
        m->date.day = sxm_bytebuff_b1(&b);
        m->date.hour = sxm_bytebuff_b1(&b);
        m->date.min = sxm_bytebuff_b1(&b);

        m->at_len = sxm_bytebuff_b1(&b);
        m->rt_len = sxm_bytebuff_g2(&b);
        m->ft_len = sxm_bytebuff_g2(&b);
        m->icing_count = sxm_bytebuff_b1(&b);
        m->turb_count = sxm_bytebuff_b1(&b);
        m->other_count = sxm_bytebuff_b1(&b);
        m->sky_count = sxm_bytebuff_b1(&b);

        m->altitude = sxm_bytebuff_g2(&b);
        m->mode = sxm_bytebuff_b1(&b);
        m->air_temp = (INT8)sxm_bytebuff_b1(&b);
        m->wind_speed = sxm_bytebuff_g2(&b);
        m->wind_dir = sxm_bytebuff_g2(&b);
        m->visibility = sxm_bytebuff_b1(&b);

        for (i = 0; i < m->icing_count; i++)
        {
            m->icing[i].urgent = sxm_bytebuff_b1(&b);
            m->icing[i].location.lat = (short)sxm_bytebuff_g2(&b) / 100.0f;
            m->icing[i].location.lon = (short)sxm_bytebuff_g2(&b) / 100.0f;
            m->icing[i].upper = sxm_bytebuff_g2(&b);
            m->icing[i].lower = sxm_bytebuff_g2(&b);
            m->icing[i].intensity = sxm_bytebuff_b1(&b);
            m->icing[i].type = sxm_bytebuff_b1(&b);
            m->icing[i].frequency = sxm_bytebuff_b1(&b);
        }

        for (i = 0; i < m->turb_count; i++)
        {
            m->turbulence[i].urgent = sxm_bytebuff_b1(&b);
            m->turbulence[i].location.lat = (short)sxm_bytebuff_g2(&b) / 100.0f;
            m->turbulence[i].location.lon = (short)sxm_bytebuff_g2(&b) / 100.0f;
            m->turbulence[i].upper = sxm_bytebuff_g2(&b);
            m->turbulence[i].lower = sxm_bytebuff_g2(&b);
            m->turbulence[i].intensity = sxm_bytebuff_b1(&b);
            m->turbulence[i].type = sxm_bytebuff_b1(&b);
            m->turbulence[i].frequency = sxm_bytebuff_b1(&b);
        }

        for (i = 0; i < m->other_count; i++)
        {
            m->other[i].type = sxm_bytebuff_b1(&b);
            m->other[i].start = sxm_bytebuff_g2(&b);
            m->other[i].length = sxm_bytebuff_g2(&b);
        }

        for (i = 0; i < m->sky_count; i++)
        {
            m->sky_cond[i].cloud_cover = sxm_bytebuff_b1(&b);
            m->sky_cond[i].cloud_base = sxm_bytebuff_g2(&b);
            m->sky_cond[i].cloud_height = sxm_bytebuff_g2(&b);
            m->sky_cond[i].comment = sxm_bytebuff_b1(&b);
        }
        sxm_bytebuff_blob(&b, m->ac_type, m->at_len);
        sxm_bytebuff_blob(&b, m->raw, m->rt_len);
        sxm_bytebuff_blob(&b, m->formatted, m->ft_len);

        ext->b = b.b;
        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
    }
    return rc;
}

/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_radar_coverage Radar Coverage Product
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
 ********************************************************************************/
int sxm_graphwx_extract_radar_coverage(SXMWxExtractor *ext)
{
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 0)) {
        rc = SXM_E_NOMEM;
    }
    else {
        ushort p = 0;
        SXMWxRadarCoverage *m = &ext->m->radar_coverage;

        memset(m, 0, sizeof(*m));

        while (b.be - b.b > 5) {
            sxm_bytebuff_blob(&b, m->radar_site_status[p].site_id, 4);
            m->radar_site_status[p].status = sxm_bytebuff_b1(&b);

            if (++p >= COUNT_RADAR_COVERAGE_SITES) {
                PLOG_PKT("More than 1024 site IDs for PID 21.")
                    break;
            }

        }
        m->sites_count = p;
        sxm_bytebuff_skip(&b, (uint)(b.be - b.b));

        ext->b = b.b;
        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
    }
    return rc;
}

/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_shape extracts a shape based weather product
 * into an understandable structure. e.g. Freezing Level 0 hr.
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
 ********************************************************************************/
int sxm_graphwx_extract_shape(SXMWxExtractor *ext)
{
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 0)) {
        rc = SXM_E_NOMEM;
    }
    else {
        ushort scount;
        uint len;
        int i, j;
        SXMWxShape *m = &ext->m->s;

        memset(m, 0, sizeof(*m));

        if (ext->state == 0) {
            scount = sxm_bytebuff_g2(&b);

            if (scount > 1) {
                sxm_graphwx_set_count(ext, scount - 1);
            }
            ext->state = 1;
        }

        m->count = sxm_bytebuff_g2(&b);
        m->type = sxm_bytebuff_b1(&b);
        sxm_bytebuff_skip(&b, 3);
        m->id = sxm_bytebuff_g2(&b);
        len = sxm_bytebuff_g4(&b);

        if (m->count > 2) {
            WARN_PKT("%d shapes, truncated to 2", m->count);
            m->count = 2;
        }

        if (len > 4096) {
            WARN_PKT("Shape length %d is more than allowed (4096)", len);
            return SXM_E_NOENT;
        }

        for (j = 0; j < m->count; j++) {
            uint remainder;

            switch (m->type)
            {
                case 0:
                {
                    m->shape[j].front.type = sxm_bytebuff_b1(&b);
                    m->shape[j].front.count = sxm_bytebuff_g2(&b);

                    remainder = 0;
                    if (m->shape[j].front.count > SXM_WX_SHAPE_POINTS) {
                        remainder = (uint)m->shape[j].front.count - SXM_WX_SHAPE_POINTS;
                        WARN_PKT("Front points %d, truncated to %d", m->shape[j].front.count, SXM_WX_SHAPE_POINTS);
                        m->shape[j].front.count = SXM_WX_SHAPE_POINTS;
                    }

                    for (i = 0; i < m->shape[j].front.count; i++) {
                        m->shape[j].front.points[i].lat = (short)sxm_bytebuff_g2(&b) / 100.0f;
                        m->shape[j].front.points[i].lon = (short)sxm_bytebuff_g2(&b) / 100.0f;
                    }

                    if (remainder > 0) {
                        sxm_bytebuff_skip(&b, remainder * 4);
                    }
                }
                break;

                case 1:
                {
                    m->shape[j].pressure_center.type = sxm_bytebuff_b1(&b);
                    m->shape[j].pressure_center.millibar = sxm_bytebuff_g2(&b);
                    m->shape[j].pressure_center.point.lat = (short)sxm_bytebuff_g2(&b) / 100.0f;
                    m->shape[j].pressure_center.point.lon = (short)sxm_bytebuff_g2(&b) / 100.0f;
                    break;
                }
                break;

                case 2:
                {
                    m->shape[j].isobar.millibar = sxm_bytebuff_g2(&b);
                    m->shape[j].isobar.count = sxm_bytebuff_g2(&b);

                    remainder = 0;
                    if (m->shape[j].isobar.count > SXM_WX_SHAPE_POINTS)
                    {
                        remainder = (uint)m->shape[j].isobar.count - SXM_WX_SHAPE_POINTS;
                        WARN_PKT("Isobar points %d, truncated to %d", m->shape[j].isobar.count, SXM_WX_SHAPE_POINTS);
                        m->shape[j].isobar.count = SXM_WX_SHAPE_POINTS;
                    }

                    for (i = 0; i < m->shape[j].isobar.count; i++)
                    {
                        m->shape[j].isobar.points[i].lat = (short)sxm_bytebuff_g2(&b) / 100.0f;
                        m->shape[j].isobar.points[i].lon = (short)sxm_bytebuff_g2(&b) / 100.0f;
                    }

                    if (remainder > 0) {
                        sxm_bytebuff_skip(&b, remainder * 4);
                    }
                }
                break;

                case 3:
                {
                    len = sxm_bytebuff_b1(&b);
                    if (len < sizeof(m->shape[j].storm_description.name)) {
                        sxm_bytebuff_blob(&b, m->shape[j].storm_description.name, len);
                    }
                    else {
                        sxm_bytebuff_blob(&b, m->shape[j].storm_description.name, sizeof(m->shape[j].storm_description.name) - 1);
                        sxm_bytebuff_skip(&b, (uint)(len - sizeof(m->shape[j].storm_description.name) - 1));
                    }
                    m->shape[j].storm_description.name[sizeof(m->shape[j].storm_description.name) - 1] = '\0';
                    sxm_bytebuff_blob(&b, m->shape[j].storm_description.id, 8);
                    m->shape[j].storm_description.reports = sxm_bytebuff_g2(&b);
                }
                break;

                case 4:
                {
                    sxm_bytebuff_blob(&b, m->shape[j].storm_position.id, 8);
                    m->shape[j].storm_position.sequence = sxm_bytebuff_g2(&b);
                    m->shape[j].storm_position.position_type = sxm_bytebuff_b1(&b);
                    m->shape[j].storm_position.direction = sxm_bytebuff_g2(&b);
                    m->shape[j].storm_position.speed = sxm_bytebuff_g2(&b);
                    m->shape[j].storm_position.max_winds = sxm_bytebuff_g2(&b);
                    m->shape[j].storm_position.gusts = sxm_bytebuff_g2(&b);
                    m->shape[j].storm_position.pressure = sxm_bytebuff_g2(&b);
                    m->shape[j].storm_position.date.year = (ushort)(2000 + sxm_bytebuff_b1(&b));
                    m->shape[j].storm_position.date.mon = sxm_bytebuff_b1(&b);
                    m->shape[j].storm_position.date.day = sxm_bytebuff_b1(&b);
                    m->shape[j].storm_position.date.hour = sxm_bytebuff_b1(&b);
                    m->shape[j].storm_position.date.min = sxm_bytebuff_b1(&b);
                    m->shape[j].storm_position.date.sec = 0;
                    m->shape[j].storm_position.storm_type = sxm_bytebuff_b1(&b);
                    m->shape[j].storm_position.point.lat = (short)sxm_bytebuff_g2(&b) / 100.0f;
                    m->shape[j].storm_position.point.lon = (short)sxm_bytebuff_g2(&b) / 100.0f;
                }
                break;

                case 5:
                {
                    sxm_bytebuff_blob(&b, m->shape[j].wind_radii.id, 8);
                    m->shape[j].wind_radii.sequence = sxm_bytebuff_g2(&b);
                    m->shape[j].wind_radii.wind_speed = sxm_bytebuff_g2(&b);
                    m->shape[j].wind_radii.count = sxm_bytebuff_b1(&b);

                    for (i = 0; i < m->shape[j].wind_radii.count; i++)
                    {
                        m->shape[j].wind_radii.points[i].lat = (short)sxm_bytebuff_g2(&b) / 100.0f;
                        m->shape[j].wind_radii.points[i].lon = (short)sxm_bytebuff_g2(&b) / 100.0f;
                    }
                }
                break;

                case 6:
                {
                    m->shape[j].visibility.visibility = sxm_bytebuff_g2(&b);
                    m->shape[j].visibility.count = sxm_bytebuff_g2(&b);

                    remainder = 0;
                    if (m->shape[j].visibility.count > SXM_WX_SHAPE_POINTS)
                    {
                        remainder = (uint)m->shape[j].visibility.count - SXM_WX_SHAPE_POINTS;
                        WARN_PKT("Visibility points %d, truncated to %d", m->shape[j].visibility.count, SXM_WX_SHAPE_POINTS);
                        m->shape[j].visibility.count = SXM_WX_SHAPE_POINTS;
                    }
                    for (i = 0; i < m->shape[j].visibility.count; i++)
                    {
                        m->shape[j].visibility.points[i].lat = (short)sxm_bytebuff_g2(&b) / 100.0f;
                        m->shape[j].visibility.points[i].lon = (short)sxm_bytebuff_g2(&b) / 100.0f;
                    }
                    if (remainder > 0) {
                        sxm_bytebuff_skip(&b, remainder * 4);
                    }
                }
                break;

                case 7:
                {
                    m->shape[j].freezing.height = sxm_bytebuff_g2(&b);
                    m->shape[j].freezing.count = sxm_bytebuff_g2(&b);

                    remainder = 0;
                    if (m->shape[j].freezing.count > SXM_WX_SHAPE_POINTS)
                    {
                        remainder = (uint)m->shape[j].freezing.count - SXM_WX_SHAPE_POINTS;
                        WARN_PKT("Freezing points %d, truncated to %d", m->shape[j].freezing.count, SXM_WX_SHAPE_POINTS);
                        m->shape[j].freezing.count = SXM_WX_SHAPE_POINTS;
                    }
                    for (i = 0; i < m->shape[j].freezing.count; i++)
                    {
                        m->shape[j].freezing.points[i].lat = (short)sxm_bytebuff_g2(&b) / 100.0f;
                        m->shape[j].freezing.points[i].lon = (short)sxm_bytebuff_g2(&b) / 100.0f;
                    }
                    if (remainder > 0) {
                        sxm_bytebuff_skip(&b, remainder * 4);
                    }
                }
                break;
            }
        }

        ext->b = b.b;
        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
    }
    return rc;
}

/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_station extracts a station list weather product into an
 * understandable structure.
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
 ********************************************************************************/
int sxm_graphwx_extract_station(SXMWxExtractor *ext)
{
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 0)) {
        rc = SXM_E_NOMEM;
    }
    else {
        SXMWxStation *m = &ext->m->station;

        memset(m, 0, sizeof(*m));

        if (ext->state == 0)
        {
            uint scount;
            m->id = (int)sxm_bytebuff_g4(&b);
            m->version = (int)sxm_bytebuff_g4(&b);
            scount = sxm_bytebuff_g4(&b);
            sxm_graphwx_set_count(ext, (int)(scount - 1));
            ext->state = 1;
        }

        sxm_bytebuff_blob(&b, m->icao, 4);
        m->point.lat = (float)(int)sxm_bytebuff_g4(&b) / 1000.0f;
        m->point.lon = (float)(int)sxm_bytebuff_g4(&b) / 1000.0f;
        m->declutter = sxm_bytebuff_b1(&b);
        sxm_bytebuff_blob(&b, m->name, 33);
        sxm_bytebuff_blob(&b, m->state, 2);

        ext->b = b.b;
        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
    }
    return rc;
}

/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_storm extracts an enhanced storm attributes
 * weather product into an understandable structure.
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
 ********************************************************************************/
int sxm_graphwx_extract_storm(SXMWxExtractor *ext)
{
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 0)) {
        rc = SXM_E_NOMEM;
    }
    else {
        SXMWxStorm *m = &ext->m->storm;

        memset(m, 0, sizeof(*m));

        m->hour = sxm_bytebuff_b1(&b);
        m->min = sxm_bytebuff_b1(&b);
        m->point.lon = (float)(int)sxm_bytebuff_g4(&b) / 1000.0f;
        m->point.lat = (float)(int)sxm_bytebuff_g4(&b) / 1000.0f;
        m->echotop = sxm_bytebuff_g2(&b);
        m->heading = sxm_bytebuff_g2(&b);
        m->speed = sxm_bytebuff_g2(&b);
        m->storm_type = sxm_bytebuff_b1(&b);
        sxm_bytebuff_blob(&b, m->icao, 4);
        sxm_bytebuff_blob(&b, m->id, 2);
        m->start_hour = sxm_bytebuff_b1(&b);
        m->start_min = sxm_bytebuff_b1(&b);
        m->vil = sxm_bytebuff_b1(&b);
        m->vil_density = sxm_bytebuff_b1(&b);
        m->max_dbz = sxm_bytebuff_b1(&b);
        m->max_hail_size = sxm_bytebuff_b1(&b);
        m->g2g_shear = sxm_bytebuff_b1(&b);

        /* Skipping reserved bytes (4 * 4) */
        sxm_bytebuff_skip(&b, 16);

        ext->b = b.b;
        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
    }
    return rc;
}

/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_taf extracts an terminal aerodrome forecast
 * (taf) weather product into an understandable structure.  e.g. CONUS TAF.
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
 ********************************************************************************/
int sxm_graphwx_extract_taf(SXMWxExtractor *ext)
{
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 0)) {
        rc = SXM_E_NOMEM;
    }
    else {
        uint ix = 0;
        char c;
        SXMWxTaf *m = &ext->m->taf;

        memset(m, 0, sizeof(*m));

        sxm_bytebuff_blob(&b, m->icao, 4);

        m->is_min = sxm_bytebuff_b1(&b) & 0x3F;
        m->is_hr = sxm_bytebuff_b1(&b) & 0x1F;
        m->is_day = sxm_bytebuff_b1(&b) & 0x1F;

        m->prev_count = sxm_bytebuff_b1(&b);
        m->temp_count = sxm_bytebuff_b1(&b);
        m->prob_count = sxm_bytebuff_b1(&b);

        for (ix = 0; ix < (uint)(m->prev_count + m->temp_count + m->prob_count); ix++)
        {
            if (ix < 128) {
                byte flags;

                m->report[ix].start = sxm_bytebuff_b1(&b);
                m->report[ix].end = sxm_bytebuff_b1(&b);
                flags = sxm_bytebuff_b1(&b);
                m->report[ix].flight_rules = (flags >> 4) & 0x07;
                m->report[ix].weather = (flags >> 3) & 0x01;
                m->report[ix].obscurations = (flags >> 2) & 0x01;
                m->report[ix].worst_weather = flags & 0x03;
                m->report[ix].wind_speed = sxm_bytebuff_b1(&b);
                m->report[ix].wind_dir = sxm_bytebuff_b1(&b);
            }
            else {
                sxm_bytebuff_skip(&b, 5);
            }
        }

        for (ix = 0; (c = (char)sxm_bytebuff_b1(&b)) != 0x1e; )
        {
            if (ix < sizeof(m->taf) - 1)
            {
                if (c != 13)
                {
                    m->taf[ix++] = c;
                }
            }
            if (b.state != SXM_BYTEBUFF_STATE_OK)
            {
                break;
            }
        }
        m->taf[ix] = '\0';

        ext->b = b.b;
        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
    }
    return rc;
}

/*****************************************************************************//**
 *
 * The function sxm_graphwx_extract_tfr extracts a temporary flight restrictions
 * (tfr)weather product into an understandable structure.  e.g. Hi-Res TFR.
 *
 * \param[in] ext A pointer to extraction object SXMWxExtractor which contains both
 *                the packed input data and the output location for the
 *                interpretation of the data.
 *
 * \retval SXM_E_OK      Extraction succeeded
 * \retval SXM_E_FAULT   Null extractor pointer
 * \retval SXM_E_NOMEM   No RAM for extraction
 * \retval SXM_E_NOENT   No data could be extracted
 *
 ********************************************************************************/
int sxm_graphwx_extract_tfr(SXMWxExtractor *ext)
{
    int rc = SXM_E_OK;
    SXMByteBuff b;

    if (!ext) {
        rc = SXM_E_FAULT;
    }
    else if (NULL == sxm_bytebuff_init(&b, ext->b, (int)(ext->e - ext->b) + 1, 0)) {
        rc = SXM_E_NOMEM;
    }
    else {
        uint i, j;
        SXMWxTfrRegion reg;
        SXMWxTfrTime efftime;
        SXMPoint geopoint;
        int pid = ext->product->header.id;
        SXMWxTfr *m = &ext->m->tfr;

        memset(m, 0, sizeof(*m));

        sxm_bytebuff_blob(&b, m->id, 7);
        m->type = sxm_bytebuff_b1(&b);
        m->numr = sxm_bytebuff_b1(&b);
        m->numtxt = (int)sxm_bytebuff_g4(&b);
        m->total = (int)sxm_bytebuff_g4(&b);

        if (m->numr > ARRAY_SIZE(m->region))
        {
            WARN_PKT("Number of regions is %d, truncated to %d", m->numr, ARRAY_SIZE(m->region));
        }

        for (i = 0; i < m->numr; i++)
        {
            memset(&reg, 0, sizeof(reg));

            reg.shape = sxm_bytebuff_b1(&b);
            reg.neff = sxm_bytebuff_b1(&b);
            reg.upper = sxm_bytebuff_g2(&b);
            reg.datum = sxm_bytebuff_b1(&b);
            reg.radius = sxm_bytebuff_g2(&b);
            reg.numgeo = sxm_bytebuff_g2(&b);

            if (reg.neff > ARRAY_SIZE(reg.times))
            {
                WARN_PKT("Number of effective times is %d, truncated to %d", reg.neff, ARRAY_SIZE(reg.times));
            }

            for (j = 0; j < reg.neff; j++)
            {
                memset(&efftime, 0, sizeof(efftime));

                efftime.start.year = (ushort)(2000U + sxm_bytebuff_g2(&b));
                efftime.start.mon = sxm_bytebuff_b1(&b);
                efftime.start.day = sxm_bytebuff_b1(&b);
                efftime.start.hour = sxm_bytebuff_b1(&b);
                efftime.start.min = sxm_bytebuff_b1(&b);
                efftime.end.year = (ushort)(2000U + sxm_bytebuff_g2(&b));
                efftime.end.mon = sxm_bytebuff_b1(&b);
                efftime.end.day = sxm_bytebuff_b1(&b);
                efftime.end.hour = sxm_bytebuff_b1(&b);
                efftime.end.min = sxm_bytebuff_b1(&b);

                if (j < ARRAY_SIZE(reg.times))
                {
                    reg.times[j] = efftime;
                }
            }

            if (pid == 12)
            {
                if (reg.numgeo > ARRAY_SIZE(reg.point))
                {
                    WARN_PKT("Number of points is %d, truncated to %d", reg.numgeo, ARRAY_SIZE(reg.point));
                }

                for (j = 0; j < reg.numgeo; j++)
                {
                    geopoint.lat = (short)sxm_bytebuff_g2(&b) / 100.0f;
                    geopoint.lon = (short)sxm_bytebuff_g2(&b) / 100.0f;

                    if (j < ARRAY_SIZE(reg.point))
                    {
                        reg.point[j] = geopoint;
                    }
                }
            }
            else if (pid == 15)
            {
                if (reg.numgeo > ARRAY_SIZE(reg.point))
                {
                    WARN_PKT("Number of points is %d, truncated to %d", reg.numgeo, ARRAY_SIZE(reg.point));
                }

                for (j = 0; j < reg.numgeo; j++)
                {
                    geopoint.lat = (float)(int)sxm_bytebuff_g4(&b) / 10000.0f;
                    geopoint.lon = (float)(int)sxm_bytebuff_g4(&b) / 10000.0f;

                    if (j < ARRAY_SIZE(reg.point))
                    {
                        reg.point[j] = geopoint;
                    }
                }
            }
            if (i < ARRAY_SIZE(m->region))
            {
                m->region[i] = reg;
            }
        }

        if ((size_t)m->numtxt < sizeof(m->text)) {
            sxm_bytebuff_blob(&b, m->text, (uint)m->numtxt);
        }
        else {
            sxm_bytebuff_blob(&b, m->text, sizeof(m->text) - 1);
            sxm_bytebuff_skip(&b, (uint)m->numtxt - (uint)sizeof(m->text) - 1);
        }
        m->text[sizeof(m->text) - 1] = '\0';

        ext->b = b.b;
        if (b.state != SXM_BYTEBUFF_STATE_OK) {
            rc = SXM_E_NOENT;
        }
    }
    return rc;
}

/***************************************************************************//**
 *
 * Extract a byte from a raster array indexed by a desired section, row,
 * and column.
 *
 * \param[in] thise    A pointer to uncompressed weather product data and
 *                     information about it (metadata).
 * \param[in] section  The section number from which the byte is to be extracted.
 * \param[in] x        The column number in the raster (0 indexed).
 * \param[in] y        The row number in the raster (0 indexed).
 * \param[out] out     Placeholder for uninterpreted byte at [x, y] in section.
 *
 * \retval SXM_E_OK     Byte retrieved.
 * \retval SXM_E_NOENT  Invalid row/column specified.
 * \retval SXM_E_FAULT  NULL extractor pointer or NULL output pointer.
 *
 * \note The section number is needed to extract the values from the raster
 *       pairs of Wind Speed and Direction. Section 0 gives the Speed value
 *       at [x, y] and Section 1 gives the corresponding direction.
 *       The sections are accessed directly, it is not necessary to adjust
 *       the section value in the Extractor.
 *
 ******************************************************************************/
int sxm_graphwx_extract_raster_byte(SXMWxExtractor *thise, int section,
    int x, int y, byte *out)
{
    byte *b;

    if (thise == NULL || out == NULL)
    {
        return SXM_E_FAULT;
    }

    if (thise->product == NULL)
    {
        return SXM_E_FAULT;
    }

    if (y < 0 || x < 0)
    {
        return SXM_E_NOENT;
    }

    b = thise->product->sections[section].start;

    *out = b[y*thise->product->raster.ncols + x];

    return SXM_E_OK;
}

/***************************************************************************//**
 *
 * Extract a float value from a raster array indexed by a desired section,
 * row, and column.
 *
 * The Raster Header for a raster product contains a base_precision and a
 * base_offset for each Section in the Tile. These values are modified on
 * a per-Product basis with fixed values prec and off for that Product.
 * The resulting floating-point value is given by:
 * b * base_precision * prec + base_offset * off.
 *
 * \param[in] thise    A pointer to uncompressed weather product data and
 *                     information about it (metadata).
 * \param[in] section  The section number from which the byte is to be extracted.
 * \param[in] b        Retrieved data from the raster (previously, from
 *                     sxm_graphwx_extract_raster_byte).
 * \param[in] prec     The precision factor.
 * \param[in] off      Scaling factor for offset value.
 * \param[out] out     Placeholder for byte b in section as a floating-point
 *                     value.
 *
 * \retval SXM_E_OK     Byte retrieved.
 * \retval SXM_E_NOENT  Invalid row/column specified.
 * \retval SXM_E_FAULT  NULL extractor pointer or NULL output pointer.
 *
 * \note Note that the routine takes as input the byte value returned by
 *       sxm_graphwx_raster_byte, not the [x, y] index in the raster.
 *       The reason is that most rasters reserve one (or more) byte values
 *       to indicate 'no coverage' at that location. These values must be
 *       handled separately, and not passed into the float conversion routine.
 *
 ******************************************************************************/
int sxm_graphwx_extract_raster_float(SXMWxExtractor *thise, int section, byte b,
    float prec, float off, float *out)
{
    if (thise == NULL || out == NULL)
    {
        return SXM_E_FAULT;
    }

    if (thise->product == NULL)
    {
        return SXM_E_FAULT;
    }

    if (section < 0 || section > 7)
    {
        return SXM_E_NOENT;
    }

    if (prec < 0)
    {
        return SXM_E_ERROR;
    }

    *out = (float)(b * thise->product->raster.prec[section]) * prec +
        (float)thise->product->raster.off[section] * off;

    return SXM_E_OK;
}
#endif