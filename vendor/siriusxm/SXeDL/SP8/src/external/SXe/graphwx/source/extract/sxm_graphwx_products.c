/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_graphwx_products.c
 * \author Leslie French
 * \date 8/20/2013
 *
 * Convert bitpacked data to useful objects.
 *
 ******************************************************************************/

#include <sxm_graphwx_extract.h>
#if !SXM_USE_FIX
#include <sxm_graphwx_display.h>

 /**
 * The sxm_graphwx_begin routine uses a Product Map lookup table to determine
 * the correct processing routines for each Product.
 * The general format of the product map lookup table is {
 *     uint pid;
 *     char *title;
 *     int (*reader)(SXMWxExtractor *);
 *     void (*handler)(ptr);
 *  } ProductMap;
 *    pid         the product identifier code (1 .. 511)
 *    title      a descriptive title for the product
 *    reader      a pointer to an extraction routine, or NULL
 *    handler      a pointer to a handler routine, or NULL
 *
 *  For applications, which would not require the display function, the handler can
 *  be used to implement a dispatch table for processing Tiles, as follows:
 *    1.   Set all the handler entries in the Product Map Table to NULL
 *    2.   Determine which Products are to be implemented within the application
 *    3.   Define a structure, or set of structures, used to pass information into
 *          the Product Handlers
 *    4.   Write a set of handlers for the required product, each taking a single
 *         pointer to a user-defined structure
 *    5.   Declare those handlers external, in a header file, and include that file
 *         in sxm_graphwx_products.c
 *    6.   Insert the routine names into the handler entries in the Product Map Table
 *    7.   Call sxm_graphwx_begin to locate the Product Map entry
 *    8.   Call the handler routine for each Tile as it is being processed
 *
 */
static SXMWxProductMap pmap[] =
{
    {1,   "NARM - core tiles",
        NULL, display_raster_radar},
    {2,   "Lightning",
        sxm_graphwx_extract_lonlat, display_point},
    {3,   "Aviation CONUS METAR",
        sxm_graphwx_extract_metar, display_metar},
    {4,   "CONUS TAF",
        sxm_graphwx_extract_taf, display_taf},
    {5,   "Sea Surface Temps",
        NULL, display_raster_seatemp},
    {6,   "Cloud Top Image",
        NULL, display_raster_cloudtop},
    {7,   "NEXRAD Storm Cells",
        sxm_graphwx_extract_echotop, display_echotop},
    {8,   "AIRMET/SIGMET",
        sxm_graphwx_extract_airmet, display_airmet},
    {10,  "NARM - rest of tiles",
        NULL, display_raster_radar},
    {11,  "Graphical Turbulence Guidance",
        NULL, display_raster_gtg},
    {12,  "TFR",
        sxm_graphwx_extract_tfr, display_tfr},
    {13,  "SXM Product Statistics",
        sxm_graphwx_extract_stat, display_stat },
    {14,  "City Fcsts",
        sxm_graphwx_extract_city, display_city},
    {15,  "Hi-Res TFR",
        sxm_graphwx_extract_tfr, display_tfr},
    {16,  "Marine METAR",
        sxm_graphwx_extract_bufr, display_bufr},
    {17,  "Marine Observations",
        sxm_graphwx_extract_bufr,display_bufr},
    {18,  "Marine Zone Fcsts",
        sxm_graphwx_extract_message, display_text},
    {19,  "Marine Warnings",
        sxm_graphwx_extract_message, display_text},
    {20,  "Tropical Weather Statements",
        sxm_graphwx_extract_message, display_text},
    {21,  "Radar coverage",
        sxm_graphwx_extract_radar_coverage, display_radar_coverage },
    {22,  "Marine WatchBox",
        sxm_graphwx_extract_airmet, display_airmet},
    {23,  "Legacy Product Statistics",
        sxm_graphwx_extract_legacy_stat, display_stat },
    {24,  "Mesoscale Discussions",
        sxm_graphwx_extract_nws, display_text},
    {25,  "Canadian weather warnings",
        sxm_graphwx_extract_can_msg, display_canmsg},
    {26,  "Day one convective outlook",
        sxm_graphwx_extract_nws, display_text},
    {27,  "echo top raster",
        NULL, display_raster_echotop},
    {28,  "Canadian Marine Text",
        sxm_graphwx_extract_can_msg, display_canmsg},
    {29,  "Non-CONUS METAR",
        sxm_graphwx_extract_metar, display_metar},
    {30,  "Non-CONUS TAF",
        sxm_graphwx_extract_taf, display_taf},
    {31,  "Hi Res Sea Surface Temps - Atlantic",
        NULL, display_raster_seatemp},
    {32,  "Hi Res Sea Surface Temps - Pacific",
        NULL, display_raster_seatemp},
    {33,  "PIREPs",
        sxm_graphwx_extract_pirep, display_pirep},
    {34,  "Station List",
        sxm_graphwx_extract_station, display_station},
    {36,  "Icing Nowcast",
        NULL, display_raster_icing},
    {38,  "Freezing Level 0 hr",
        sxm_graphwx_extract_shape, display_shape},
    {39,  "Freezing Level 1 hr",
        sxm_graphwx_extract_shape, display_shape},
    {40,  "Freezing Level 2 hr",
        sxm_graphwx_extract_shape, display_shape},
    {41,  "Freezing Level 3 hr",
        sxm_graphwx_extract_shape, display_shape},
    {43,  "Surface Visibility 0 hr",
        sxm_graphwx_extract_shape, display_shape},
    {44,  "Surface Visibility 1 hr",
        sxm_graphwx_extract_shape, display_shape},
    {45,  "Surface Visibility 2 hr",
        sxm_graphwx_extract_shape, display_shape},
    {46,  "Surface Visibility 3 hr",
        sxm_graphwx_extract_shape, display_shape},
    {48,  "Surface Features/Press 0 hr",
        sxm_graphwx_extract_shape, display_shape},
    {49,  "Surface Features/Press 12 hr",
        sxm_graphwx_extract_shape, display_shape},
    {50,  "Surface Features/Press 24 hr",
        sxm_graphwx_extract_shape, display_shape},
    {51,  "Surface Features/Press 36 hr",
        sxm_graphwx_extract_shape, display_shape},
    {52,  "Surface Features/Press 48 hr",
        sxm_graphwx_extract_shape, display_shape},
    {53,  "Surface Features/Press 72 hr",
        sxm_graphwx_extract_shape, display_shape},
    {54,  "Surface Features/Press 96 hr",
        sxm_graphwx_extract_shape, display_shape},
    {56,  "Hi Res Fcst Winds - 0 hr",
        NULL, display_raster_wind},
    {57,  "Hi Res Fcst Winds - 3 hr",
        NULL, display_raster_wind},
    {58,  "Hi Res Fcst Winds - 6 hr",
        NULL, display_raster_wind},
    {59,  "Hi Res Fcst Winds - 9 hr",
        NULL, display_raster_wind},
    {60,  "Hi Res Fcst Winds - 12 hr",
        NULL, display_raster_wind},
    {61,  "Hi Res Fcst Winds - 18 hr",
        NULL, display_raster_wind},
    {62,  "Hi Res Fcst Winds - 24 hr",
        NULL, display_raster_wind},
    {64,  "Tropical Storm Tracks",
        sxm_graphwx_extract_shape, display_shape},
    {66,  "Great Lake Fcst Wave Height - 0 hr",
        NULL, display_raster_wave_height},
    {67,  "Great Lake Fcst Wave Height - 3 hr",
        NULL, display_raster_wave_height},
    {68,  "Great Lake Fcst Wave Height - 6 hr",
        NULL, display_raster_wave_height},
    {69,  "Great Lake Fcst Wave Height - 9 hr",
        NULL, display_raster_wave_height},
    {70,  "Great Lake Fcst Wave Height - 12 hr",
        NULL, display_raster_wave_height},
    {71,  "Great Lake Fcst Wave Height - 18 hr",
        NULL, display_raster_wave_height},
    {72,  "Great Lake Fcst Wave Height - 24 hr",
        NULL, display_raster_wave_height},
    {73,  "Great Lake Fcst Wave Period - 0 hr",
        NULL, display_raster_wave_period},
    {74,  "Great Lake Fcst Wave Period - 3 hr",
        NULL, display_raster_wave_period},
    {75,  "Great Lake Fcst Wave Period - 6 hr",
        NULL, display_raster_wave_period},
    {76,  "Great Lake Fcst Wave Period - 9 hr",
        NULL, display_raster_wave_period},
    {77,  "Great Lake Fcst Wave Period - 12 hr",
        NULL, display_raster_wave_period},
    {78,  "Great Lake Fcst Wave Period - 18 hr",
        NULL, display_raster_wave_period},
    {79,  "Great Lake Fcst Wave Period - 24 hr", 
        NULL, display_raster_wave_period},
    {80,  "Great Lake Fcst Wave Direction - 0 hr",
        NULL, display_raster_wave_direction},
    {81,  "Great Lake Fcst Wave Direction - 3 hr",
        NULL, display_raster_wave_direction},
    {82,  "Great Lake Fcst Wave Direction - 6 hr",
        NULL, display_raster_wave_direction},
    {83,  "Great Lake Fcst Wave Direction - 9 hr",
        NULL, display_raster_wave_direction},
    {84,  "Great Lake Fcst Wave Direction - 12 hr",
        NULL, display_raster_wave_direction},
    {85,  "Great Lake Fcst Wave Direction - 18 hr",
        NULL, display_raster_wave_direction},
    {86,  "Great Lake Fcst Wave Direction - 24 hr",
        NULL, display_raster_wave_direction},
    {88,  "Near Shore Wave Height - 0 hr",
        NULL, display_raster_wave_height},
    {89,  "Near Shore Wave Height - 3 hr",
        NULL, display_raster_wave_height},
    {90,  "Near Shore Wave Height - 6 hr",
        NULL, display_raster_wave_height},
    {91,  "Near Shore Wave Height - 9 hr",
        NULL, display_raster_wave_height},
    {92,  "Near Shore Wave Height - 12 hr",
        NULL, display_raster_wave_height},
    {93,  "Near Shore Wave Height - 18 hr",
        NULL, display_raster_wave_height},
    {94,  "Near Shore Wave Height - 24 hr",
        NULL, display_raster_wave_height},
    {95,  "Enhanced Storm Attributes",
        sxm_graphwx_extract_storm, display_storm},
    {96,  "Winds Aloft",
        sxm_graphwx_extract_grid, display_grid},
    {97,  "Temps Aloft",
        sxm_graphwx_extract_grid, display_grid},
    {99,  "Off shore Fcst Wave Height - 0 hr",
        NULL, display_raster_wave_height},
    {100, "Off shore Fcst Wave Height - 3 hr",
        NULL, display_raster_wave_height},
    {101, "Off shore Fcst Wave Height - 6 hr",
        NULL, display_raster_wave_height},
    {102, "Off shore Fcst Wave Height - 9 hr",
        NULL, display_raster_wave_height},
    {103, "Off shore Fcst Wave Height - 12 hr",
        NULL, display_raster_wave_height},
    {104, "Off shore Fcst Wave Height - 18 hr",
        NULL, display_raster_wave_height},
    {105, "Off shore Fcst Wave Height - 24 hr",
        NULL, display_raster_wave_height},
    {106, "Off shore Fcst Wave Height - 36 hr",
        NULL, display_raster_wave_height},
    {107, "Off shore Fcst Wave Height - 48 hr",
        NULL, display_raster_wave_height},
    {108, "Off shore Fcst Wave Period - 0 hr",
        NULL, display_raster_wave_period},
    {109, "Off shore Fcst Wave Period - 3 hr",
        NULL, display_raster_wave_period},
    {110, "Off shore Fcst Wave Period - 6 hr",
        NULL, display_raster_wave_period},
    {111, "Off shore Fcst Wave Period - 9 hr",
        NULL, display_raster_wave_period},
    {112, "Off shore Fcst Wave Period - 12 hr",
        NULL, display_raster_wave_period},
    {113, "Off shore Fcst Wave Period - 18 hr",
        NULL, display_raster_wave_period},
    {114, "Off shore Fcst Wave Period - 24 hr",
        NULL, display_raster_wave_period},
    {115, "Off shore Fcst Wave Period - 36 hr",
        NULL, display_raster_wave_period},
    {116, "Off shore Fcst Wave Period - 48 hr",
        NULL, display_raster_wave_period},
    {117, "Off shore Fcst Wave Direction - 0 hr",
        NULL, display_raster_wave_direction},
    {118, "Off shore Fcst Wave Direction - 3 hr",
        NULL, display_raster_wave_direction},
    {119, "Off shore Fcst Wave Direction - 6 hr",
        NULL, display_raster_wave_direction},
    {120, "Off shore Fcst Wave Direction - 9 hr",
        NULL, display_raster_wave_direction},
    {121, "Off shore Fcst Wave Direction - 12 hr",
        NULL, display_raster_wave_direction},
    {122, "Off shore Fcst Wave Direction - 18 hr",
        NULL, display_raster_wave_direction},
    {123, "Off shore Fcst Wave Direction - 24 hr",
        NULL, display_raster_wave_direction},
    {124, "Off shore Fcst Wave Direction - 36 hr",
        NULL, display_raster_wave_direction},
    {125, "Off shore Fcst Wave Direction - 48 hr",
        NULL, display_raster_wave_direction},
    {130, "Fcst Winds - 0 hr low res",
        NULL, display_raster_wind},
    {131, "Fcst Winds - 0 hr low res",
        NULL, display_raster_wind},
    {132, "Fcst Winds - 3 hr low res",
        NULL, display_raster_wind},
    {133, "Fcst Winds - 6 hr low res",
        NULL, display_raster_wind},
    {134, "Fcst Winds - 9 hr low res",
        NULL, display_raster_wind},
    {135, "Fcst Winds - 12 hr low res",
        NULL, display_raster_wind},
    {136, "Fcst Winds - 18 hr low res",
        NULL, display_raster_wind},
    {137, "Fcst Winds - 24 hr low res",
        NULL, display_raster_wind},
    {138, "Fcst Winds - 36 hr low res",
        NULL, display_raster_wind},
    {139, "Fcst Winds - 48 hr low res",
        NULL, display_raster_wind},
    {140, "Graphical Weather Turbulence with additional altitudes",
        NULL, display_raster_gtg},
    {141, "Graphical Turbulence (EDR)",
        NULL, display_raster_gtg},
    {142, "High-Frequency Radar (BREF CONUS)",
        NULL, display_raster_radar},
    {143, "High Frequency Radar (BREF Non-CONUS)",
        NULL, display_raster_radar},
    {144, "Composite Reflectivity core",
        NULL, display_raster_radar},
    {145,   "Canada AIRMET/SIGMET",
        sxm_graphwx_extract_airmet, display_airmet },
    {146,   "Mexico AIRMET/SIGMET",
        sxm_graphwx_extract_airmet, display_airmet },
    {147,   "Center Weather Advisories",
        sxm_graphwx_extract_weather_advisory, display_weather_advisory },
    {148,   "Forecast Radar (CREF) t + 30",
        NULL, display_raster_radar},
    {149,   "Forecast Radar (BREF) t + 120 NARM Core",
        NULL, display_raster_radar},
    {150,   "Forecast Radar (BREF) t + 120 NARM Extended",
        NULL, display_raster_radar},
    {151,   "Digital ATIS (D-ATIS)",
        sxm_graphwx_extract_datis, display_datis},
    {155,   "Enhanced Cloud Tops (2,000 ft resolution)",
        NULL, display_raster_cloudtop },
    {0, NULL, NULL, NULL}
};

/***************************************************************************//**
 *
 * Start an extraction of a received and expanded weather product.
 *
 * \param[out] thise A pointer to a user-supplied SXMWxExtractor structure.
 * \param[in] p      A pointer to a previously-built object SXMWxExpandedProduct.
 * \param[in] m      A pointer to a user-supplied SXMWxExtraction structure.
 *
 * \retval SXM_E_OK     Extractor structure initialized.
 * \retval SXM_E_NOENT  Unable to locate Product ID.
 * \retval SXM_E_FAULT  Input parameter is NULL.
 *
 ******************************************************************************/
int sxm_graphwx_begin(SXMWxExtractor *thise, SXMWxExpandedProduct *p, SXMWxExtraction *m)
{
    int i;

    if (thise == NULL || p == NULL || m == NULL)
    {
        return SXM_E_FAULT;
    }

    memset(thise, 0, sizeof(SXMWxExtractor));
    thise->product = p;
    thise->m = m;
    thise->raster = p->header.type;
    for  (i = 0; pmap[i].pid; i++)
    {
        if  (pmap[i].pid == p->header.id)
        {
            break;
        }
    }

    if  (pmap[i].pid == 0)
    {
        return SXM_E_NOENT;
    }

    thise->row = &pmap[i];
    thise->section = -1;
    return SXM_E_OK;
}


/*******************************************************************************
 *
 * Function    :  sxm_graphwx_set_count
 *
 * Description :  Initializes a count of the number of sets of items within 
 *                a received weather product section.  For example, if there 
 *                are 5 sets of echotop data within a received echotop product
 *                section then the count is set to 5.
 *
 * Parameters  :
 *          1  :  thise = pointer to extractor structure that holds the count
 *          2  :  count = number of sets of information within a received 
 *                weather product section
 *
 * Returns     :  nothing
 *
 * Note        :  The count is used later by sxm_graphwx_next_object
 *
 ********************************************************************************/
void sxm_graphwx_set_count(SXMWxExtractor *thise, int count)
{
    thise->count = count;
    thise->usecount = 1;
}

/***************************************************************************//**
 *
 * Iterates over all of the Sections in the expanded Product.
 *
 * \param[out] thise A pointer to a user-supplied SXMWxExtractor structure.
 *
 * \retval SXM_E_OK     Next section retrieved.
 * \retval SXM_E_NOENT  No more sections.
 * \retval SXM_E_FAULT  NULL pointer parameter
 * \retval SXM_E_INVAL  Invalid parameter (NULL these->product)
 *
 * \note The thise object must have been previously initialized by a call
 *       to sxm_graphwx_begin.
 *
 ******************************************************************************/
int sxm_graphwx_next_section(SXMWxExtractor *thise)
{
    if (thise == NULL)
    {
        return SXM_E_FAULT;
    }

    if (thise->product == NULL)
    {
        return SXM_E_INVAL;
    }

    if  (++thise->section >= thise->product->section_count)
    {
        return SXM_E_NOENT;
    }

    thise->b = thise->product->sections[thise->section].start;
    thise->e = thise->b + thise->product->sections[thise->section].length;

    // set to 0 on the first call to next_object
    thise->state = 0;

    return SXM_E_OK;
}

/***************************************************************************//**
 *
 * Within each section, structured objects are decoded into the Extraction structure.
 * The sxm_graphwx_next_object routine populates the Extraction object according
 * to the format of the particular Tile being decoded.
 *
 * \param[out] thise A pointer to extractor structure that holds information
 *                   about the received weather product.
 *
 * \retval SXM_E_OK     Object processed successfully.
 * \retval SXM_E_NOENT  No more objects.
 * \retval SXM_E_FAULT  Null object.
 *
 * \note The thise object must have been previously set to a valid section
 *       using the sxm_graphwx_next_section call.
 *
 ******************************************************************************/
int sxm_graphwx_next_object(SXMWxExtractor *thise)
{
    if (thise == NULL)
    {
        return SXM_E_FAULT;
    }

    if  (thise->usecount)
    {
        if  (thise->count-- <= 0)
        {
            return SXM_E_NOENT;
        }
    }
    else if  (thise->b >= thise->e)
    {
        return SXM_E_NOENT;
    }

    if  (!thise->row->reader)
    {
        return SXM_E_NOENT;
    }

    //Clear out the "m" member which will contain the interpretation
    //of the received weather product.
    memset(thise->m,0,sizeof(SXMWxExtraction));

    return thise->row->reader(thise);
}

#endif
