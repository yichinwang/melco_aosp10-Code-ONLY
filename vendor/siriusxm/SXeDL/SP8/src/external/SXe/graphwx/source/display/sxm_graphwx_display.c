/************************************************************************
 *                                                                      *
 *            DISPLAY.C                                                 *
 *            =========                                                 *
 *                                                                      *
 *    Pretty-Print various weather objects                              *
 *                                                                      *
 ************************************************************************/

#include <sxm_build.h>

#if !SXM_USE_FIX

#include <sxm_graphwx_display.h>

#define strequ(_a, _b) (strcmp(_a, _b) == 0)

/************************************************************************
 *                                                                      *
 *            CodeBook                                                  *
 *            ========                                                  *
 *                                                                      *
 *    Convert an integer into s string according to a codebook          *
 *                                                                      *
 ************************************************************************/

static struct
{
    char *key;
    int code;
    char *value;
} book[] =
{
    {"Sigmet.Type", 0, "Convective"},
    {"Sigmet.Type", 1, "Surface Turbulence"},
    {"Sigmet.Type", 2, "Icing"},
    {"Sigmet.Type", 3, "Visibility"},
    {"Sigmet.Type", 4, "Volcanic Eruption"},
    {"Sigmet.Type", 5, "Aloft Turbulence"},
    {"Airmet.Type", 0, "Surface Turbulence"},
    {"Airmet.Type", 1, "Aloft Turbulence"},
    {"Airmet.Type", 2, "Icing"},
    {"Airmet.Type", 3, "Mountain Obscuration"},
    {"Airmet.Type", 4, "IFR"},
    {"Airmet.Type", 5, "High Surface Winds"},
    {"Watchbox.Type", 0, "Thunderstorm"},
    {"Watchbox.Type", 1, "Tornado"},
    {"Geometry.Type", 2, "Polygon"},
    {"Geometry.Type", 3, "Point"},
    {"Metar.Rules", 0, "Unknown"},
    {"Metar.Rules", 1, "VFR"},
    {"Metar.Rules", 2, "MVFR"},
    {"Metar.Rules", 3, "IFR"},
    {"Metar.Rules", 4, "LIFR"},
    {"Metar.Rules", 5, "<CAT1"},
    {"Metar.Weather", 0, "No Weather"},
    {"Metar.Weather", 1, "Liquid Precip"},
    {"Metar.Weather", 2, "Solid Precip"},
    {"Metar.Weather", 3, "Hazardous"},
    {"Pirep.Mode", 0, "unknown"},
    {"Pirep.Mode", 1, "climbing"},
    {"Pirep.Mode", 2, "descending"},
    {"Pirep.Mode", 3, "enroute"},
    {"Pirep.Frequency", 0, "Not Reported"},
    {"Pirep.Frequency", 1, "Intermittent"},
    {"Pirep.Frequency", 2, "Occasional"},
    {"Pirep.Frequency", 3, "Continuous"},
    {"Pirep.Intensity", 0, "unknown"},
    {"Pirep.Intensity", 1, "none"},
    {"Pirep.Intensity", 2, "light"},
    {"Pirep.Intensity", 3, "moderate"},
    {"Pirep.Intensity", 4, "severe"},
    {"Pirep.Intensity", 5, "extreme"},
    {"Pirep.Itype", 0, "unknown"},
    {"Pirep.Itype", 1, "rime"},
    {"Pirep.Itype", 2, "mixed"},
    {"Pirep.Itype", 3, "clear"},
    {"Pirep.Ttype", 0, "unknown turbulence"},
    {"Pirep.Ttype", 1, "turbulence"},
    {"Pirep.Ttype", 2, "chop"},
    {"Pirep.Otype", 0, "Unknown"},
    {"Pirep.Otype", 1, "LLWS"},
    {"Pirep.Otype", 2, "Tornado etc."},
    {"Pirep.Otype", 3, "Hail"},
    {"Pirep.Otype", 4, "Volcanic Ash"},
    {"Pirep.Cover", 0, "N/A"},
    {"Pirep.Cover", 1, "clear"},
    {"Pirep.Cover", 2, "scattered"},
    {"Pirep.Cover", 3, "broken"},
    {"Pirep.Cover", 4, "overcast"},
    {"Pirep.Cover", 5, "obscured"},
    {"Pirep.Comment", 0, "N/A"},
    {"Pirep.Comment", 1, "IMC"},
    {"Pirep.Comment", 2, "VMC"},
    {"Pirep.Comment", 3, "BTW"},
    {"Pirep.Comment", 4, "OTP"},
    {"Shape.Type", 0, "Front"},
    {"Shape.Type", 1, "Pressure Center"},
    {"Shape.Type", 2, "Isobar"},
    {"Shape.Type", 3, "Storm Description"},
    {"Shape.Type", 4, "Storm Position"},
    {"Shape.Type", 5, "Wind Radii Field"},
    {"Shape.Type", 6, "Surface Visibility Contour"},
    {"Shape.Type", 7, "Freezing Level Contour"},
    {"Shape.Front", 1, "Cold Front"},
    {"Shape.Front", 2, "Warm Front"},
    {"Shape.Front", 3, "Stationary Front"},
    {"Shape.Front", 4, "Occluded Front"},
    {"Shape.Front", 5, "Trough"},
    {"Shape.Front", 6, "Squall Line"},
    {"Shape.Front", 7, "Dry Line"},
    {"Shape.Front", 8, "Dissipating Cold Front"},
    {"Shape.Front", 9, "Dissipating Warm Front"},
    {"Shape.Front", 10, "Dissipating Stationary Front"},
    {"Shape.Front", 11, "Dissipating Occluded Front"},
    {"Shape.Front", 12, "Forming Cold Front"},
    {"Shape.Front", 13, "Forming Warm Front"},
    {"Shape.Front", 14, "Forming Stationary Front"},
    {"Shape.Front", 15, "Forming Occluded Front"},
    {"Shape.Pressure", 0, "Unknown"},
    {"Shape.Pressure", 1, "High"},
    {"Shape.Pressure", 2, "Low"},
    {"Shape.Position", 0, "Unknown"},
    {"Shape.Position", 1, "Historic"},
    {"Shape.Position", 2, "Current"},
    {"Shape.Position", 3, "Forecast"},
    {"Shape.Storm", 0, "Tropical Disturbance"}, 
    {"Shape.Storm", 1, "Hurricane Cat 1"},
    {"Shape.Storm", 2, "Hurricane Cat 2"},
    {"Shape.Storm", 3, "Hurricane Cat 3"},
    {"Shape.Storm", 4, "Hurricane Cat 4"},
    {"Shape.Storm", 5, "Hurricane Cat 5"},
    {"Shape.Storm", 6, "Tropical Storm"},
    {"Shape.Storm", 7, "Tropical Depression"},
    {"Shape.Storm", 8, "Typhoon"},
    {"Shape.Storm", 9, "Super Typhoon"},
    {"Shape.Storm", 10, "Tropical Cyclone"},
    {"Shape.Storm", 11, "Unknown"},
    {NULL, 0, NULL}
};

/*******************************************************************************
 *
 * Function    :  code
 *
 * Description :  Retrieve displayable text from code table based on key and 
 *                code number.  The constructed string is written directly
 *                to a file.
 *
 * Parameters  :
 *          1  :  out = file output handle
 *          2  :  before = pointer to string that will prefix the 
 *             :  output string
 *          3  :  key = index into table corresponding to a weather product type
 *          4  :  code = index into table corresponding to an item within
 *             :  the weather product
 *          5  :  after = pointer to string that will postfix the output string
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/

 static void code(SXM_FILE *out, char *before, char *key, int code, char *after)
{
    int i;

    //retrieve code and, if text is found, write to file.
    for  (i = 0; book[i].key; i++)
    {
        if  (strequ(book[i].key, key) && book[i].code == code)
        {
            sxm_fprintf(out, "%s%s%s", before, book[i].value, after);
            return;
        }
    }

    //code was not found, print error message
    sxm_printf("(Invalid %s - %d)\n", key, code);
    sxm_fprintf(out, "%s(Invalid %s - %d)%s", before, key, code, after);
    sxm_fprintf(sxm_stderr(), "(Invalid %s - %d)\n", key, code);
}

/************************************************************************
 *                                                                      *
 *            Time                                                      *
 *            ====                                                      *
 *                                                                      *
 *    This is am extract of the SXe time utility, since the same format *
 *    is used for the internal headers in the exported products         *
 *                                                                      *
 ************************************************************************/

/*******************************************************************************
 *
 * Function    :  display_date
 *
 * Description :  Writes a geographic point value to an output file with 
 *                prefixed and postfixed text.  The constructed string is
 *                written directly to a file.
 *
 * Parameters  :
 *          1  :  out = file output handle
 *          2  :  before = pointer to string that will prefix the 
 *             :  output string
 *          3  :  m = The date/time to be written to file
 *          4  :  after = pointer to string that will postfix the output string
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/

static void display_date(SXM_FILE *out, char *before, SXMTime *m, char *after)
{
    sxm_fprintf(out, "%s%04d/%02d/%02d %02d:%02d%s", before,
            m->year, m->mon, m->day, m->hour, m->min,
            after);
}

/*******************************************************************************
 *
 * Function    :  point
 *
 * Description :  Writes a date/time value to an output file with prefixed and 
 *                postfixed text.  The constructed string is written directly
 *                to a file.
 *
 * Parameters  :
 *          1  :  out = file output handle
 *          2  :  before = pointer to string that will prefix the 
 *             :  output string
 *          3  :  p = the geographical point to be written to file
 *          4  :  after = pointer to string that will postfix the output string
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/

static void point(SXM_FILE *out, char *before, SXMPoint *p, char *after)
{
    sxm_fprintf(out, "%s%f, %f%s", before, p->lon, p->lat, after);
}

/*******************************************************************************
 *
 * Function    :  display_product_header
 *
 * Description :  Writes a generic weather product header, including raster 
 *                header information, if present, to an output file.
 *
 * Parameters  :
 *          1  :  thisp = pointer to product header
 *          2  :  before = pointer to string that will prefix the 
 *             :  output string
 *          3  :  out = file output handle
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL input pointer
 *             :  SXM_E_PIPE = NULL file output pointer
 *
 * Note        :  
 *
 ********************************************************************************/

int display_product_header(SXMWxmaProduct *thisp, char *title, SXM_FILE *out)
{
    SXMTime issue_t, valid_t;
    int i;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }

    if (out == NULL)
    {
        return SXM_E_PIPE;
    }   

    if (title == NULL)
    {
        return SXM_E_FAULT;
    }

    sxm_fprintf(out, "%s (%3d): (Raster %c)\n", title, thisp->header.id,
            thisp->header.type ? 'Y' : 'N');
    sxm_time_decode((SXMTime_t)thisp->header.issue, &issue_t);
    sxm_time_decode((SXMTime_t)thisp->header.valid, &valid_t);
    display_date(out, "    Issue: ", &issue_t, "\n");
    display_date(out, "    Valid: ", &valid_t, "\n");

    sxm_fprintf(out, "    MBR: [%f %f -- %f %f]\n", thisp->header.mbr.ll.lon,
        thisp->header.mbr.ll.lat, thisp->header.mbr.ur.lon, 
        thisp->header.mbr.ur.lat);

    //  display raster header
    if  (thisp->header.type)
    {
        sxm_fprintf(out, "        Raster: %d x %d\n", thisp->raster.ncols,
            thisp->raster.nrows);
        sxm_fprintf(out, "        Pixel Depth %d.  %d planes\n", thisp->raster.depth,
            thisp->raster.planes);
        for (i = 0; i < thisp->raster.planes; i++)
        {
            sxm_fprintf(out, "            [%d]: prec %u, offset %d\n", i,
                thisp->raster.prec[i], thisp->raster.off[i]);
        }
    }
    return SXM_E_OK;
}

/************************************************************************
 *                                                                      *
 *            Individual Products                                       *
 *            ===================                                       *
 *                                                                      *
 ************************************************************************/

 /*******************************************************************************
 *
 * Function    :  display_weather_advisory
 *
 * Description :  Writes a received Center Weather Advisories
 *                product to an output file.
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather advisor product
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_PIPE = NULL file output pointer
 *
 * Note        :
 *
 ********************************************************************************/

int display_weather_advisory(ptr thisp)
{
    MyWx *this_wp;
    SXMWxAdvisories *m;
    SXM_FILE *out;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }

    this_wp = (MyWx *)thisp;

    if (this_wp->out == NULL)
    {
        return SXM_E_PIPE;
    }

    out = this_wp->out;

    if (this_wp->ext->m == NULL)
    {
        return SXM_E_FAULT;
    }

    m = &this_wp->ext->m->advisories;

    display_date(out, " Start: ", &m->start, "\n");
    display_date(out, " End: ", &m->end, "\n");

    sxm_fprintf(out, " Geometry type %d\n", m->type);
    sxm_fprintf(out, " Num Vertices  %d\n", m->num_vertices);
    sxm_fprintf(out, " Num Text Chars  %d\n", m->num_text_chars);

    sxm_fprintf(out, " Vector List  %d\n");
    if (m->num_vertices)
    {
        int v;

        sxm_fputs("\tLon   Lat", out);
        for (v = 0; v < m->num_vertices; v++)
        {
            point(out, "\t", &m->p[v], "\n");
        }
    }
    sxm_fprintf(out, "%s\n", m->text);
    return SXM_E_OK;
}


/*******************************************************************************
 *
 * Function    :  display_airmet
 *
 * Description :  Writes a received airmet (Airmen's Meteorological Information)
 *                product to an output file.
 *
 * Parameters  :
 *          1  :  thisp = pointer to airmet product 
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_PIPE = NULL file output pointer
 *
 * Note        :  
 *
 ********************************************************************************/

int display_airmet(ptr thisp)
{
    MyWx *this_wp;
    SXMWxAirmet *m;    
    SXM_FILE *out;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }

    this_wp = (MyWx *)thisp;

    if (this_wp->out == NULL)
    {
        return SXM_E_PIPE;
    }

    out = this_wp->out;

    if (this_wp->ext->m == NULL)
    {
        return SXM_E_FAULT;
    }

    m = &this_wp->ext->m->a;
    
    if  (m->type == 1)
    {
        code(out, "", "Sigmet.Type", m->sub_type, "");
        sxm_fprintf(out, " Sigmet '%s'\n",  m->id);
    }
    else if  (m->type == 6)
    {
        code(out, "", "Watchbox.Type", m->sub_type, "");
        sxm_fprintf(out, " Marine Watchbox '%s'\n", m->id);
    }
    else
    {
        code(out, "", "Airmet.Type", m->sub_type, "");
        sxm_fprintf(out, " Airmet '%s'\n", m->id);
    }

    display_date(out, "    Issued: ", &m->issue, "\n");
    display_date(out, "    Start: ", &m->start, "");
    display_date(out, " End: ", &m->end, "\n");

    if  (m->vcount)
    {
        int v;

        code(out, "    Vertices (", "Geometry.Type", m->gtype, "):\n");
        sxm_fputs("       Lon   Lat", out);
        for (v = 0; v < m->vcount; v++)
        {
            point(out,"        ", &m->p[v], "\n");
        }
    }
    sxm_fprintf(out, "%s\n", m->text);
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  display_canmsg
 *
 * Description :  Writes a received text-based weather product (e.g. Canadian 
 *                Marine Text) to an output file.
 *
 * Parameters  :
 *          1  :  thisp = pointer to text weather product 
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_PIPE = NULL file output pointer
 *
 * Note        :  
 *
 ********************************************************************************/

int display_canmsg(ptr thisp)
{
    MyWx *this_wp;
    SXMWxCanMessage *m;    
    SXM_FILE *out;
    int i;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }

    this_wp = (MyWx *)thisp;

    if (this_wp->out == NULL)
    {
        return SXM_E_PIPE;
    }

    out = this_wp->out;

    if (this_wp->ext->m == NULL)
    {
        return SXM_E_FAULT;
    }

    m = &this_wp->ext->m->can;

    display_date(out, "    Start: ", &m->start, "\n");
    display_date(out, "    End: ", &m->end, "\n");
    sxm_fprintf(out, "    Zones:");

    for  (i = 0; i < m->zc; i++)
    {
        sxm_fprintf(out, " %s", m->zones[i].zone);
    }
    sxm_fputs("", out);
    sxm_fprintf(out, "     Type: %c, Phenomenon %s\n", m->type, m->code);
    sxm_fprintf(out, "%s\n========================================\n", m->text);
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  display_city
 *
 * Description :  Writes a received city forecast weather product to an 
 *                output file.
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product 
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_PIPE = NULL file output pointer
 *
 * Note        :  
 *
 ********************************************************************************/

int display_city(ptr thisp)
{
    MyWx *this_wp;
    SXMWxCity *m;    
    SXM_FILE *out;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }

    this_wp = (MyWx *)thisp;

    if (this_wp->out == NULL)
    {
        return SXM_E_PIPE;
    }

    out = this_wp->out;

    if (this_wp->ext->m == NULL)
    {
        return SXM_E_FAULT;
    }

    m = &this_wp->ext->m->c;

    sxm_fprintf(out, "    %s: at %f, %f\n", m->name,
            m->point.lon, m->point.lat);
    sxm_fprintf(out, "    %s: %s\n", m->time1, m->phrase1);
    sxm_fprintf(out, "    %s: %s\n", m->time2, m->phrase2);
    sxm_fprintf(out, "    %s: %s\n", m->time3, m->phrase3);
    sxm_fputs("", out);
    return SXM_E_OK;
}

/*******************************************************************************
*
* Function    :  display_datis
*
* Description :  Writes a received D-ATIS (Digital ATIS)
*                product to an output file.
*
* Parameters  :
*          1  :  thisp = pointer to datis product
*
* Returns     :  SXM_E_OK = D-ATIS product extracted
*             :  SXM_E_FAULT = NULL MyWX pointer
*             :  SXM_E_PIPE = NULL file output pointer
*
* Note        :
*
********************************************************************************/

int display_datis(ptr thisp)
{
    MyWx *this_wp;
    SXMWxDAtis *m;
    SXM_FILE *out;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }

    this_wp = (MyWx *)thisp;

    if (this_wp->out == NULL)
    {
        return SXM_E_PIPE;
    }

    out = this_wp->out;

    if (this_wp->ext->m == NULL)
    {
        return SXM_E_FAULT;
    }

    m = &this_wp->ext->m->da;

    sxm_fprintf(out, "    D-ATIS: icao %s, ", m->icao);
    display_date(out, "    Issued: ", &m->date, "\n");
    sxm_fprintf(out, " D-ATIS Type %d\n", m->type);
    sxm_fprintf(out, " D-ATIS Version %d\n", m->version);
    sxm_fprintf(out, " Text Length  %d\n", m->tcount);
    sxm_fprintf(out, "%s\n", m->text);
    return SXM_E_OK;
}

/*******************************************************************************
*
* Function    :  display_stat
*
* Description :  Writes a received statistics product to an
*                output file.
*
* Parameters  :
*          1  :  thisp = pointer to weather product
*
* Returns     :  SXM_E_OK = weather product extracted
*             :  SXM_E_FAULT = NULL MyWX pointer
*             :  SXM_E_PIPE = NULL file output pointer
*
* Note        :
*
********************************************************************************/
int display_stat(ptr thisp) {
    MyWx *this_wp;
    SXMWxStat *m;
    SXM_FILE *out;
    int i;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }

    this_wp = (MyWx *)thisp;

    if (this_wp->out == NULL)
    {
        return SXM_E_PIPE;
    }

    out = this_wp->out;

    if (this_wp->ext->m == NULL)
    {
        return SXM_E_FAULT;
    }

    m = &this_wp->ext->m->stat;

    sxm_fprintf(out, "    Id: current \t max\n");
    for (i = 0; i < 512; i++) {
        sxm_fprintf(out, "    %d: %d \t %d\n", i, m->stat[i].curr, m->stat[i].max);
    }
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  display_echotop
 *
 * Description :  Writes a received nexrad weather product to an 
 *                output file.
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product 
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_PIPE = NULL file output pointer
 *
 * Note        :  
 *
 ********************************************************************************/

int display_echotop(ptr thisp)
{
    MyWx *this_wp;
    SXMWxEchotop *m;
    SXM_FILE *out;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }

    this_wp = (MyWx *)thisp;

    if (this_wp->out == NULL)
    {
        return SXM_E_PIPE;
    }

    out = this_wp->out;

    if (this_wp->ext->m == NULL)
    {
        return SXM_E_FAULT;
    }

    m = &this_wp->ext->m->e;

    sxm_fprintf(out, "    Echotop: %02d:%02d id=%s\n", m->hour, m->minute, m->id);
    sxm_fprintf(out, "        Top %dft at %f %f\n", m->echotop, m->point.lon, m->point.lat);
    sxm_fprintf(out, "        %d kts going %d\n", m->speed, m->heading);
    sxm_fprintf(out, "        storm flags %02x\n\n", m->storm_type);
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  display_grid
 *
 * Description :  Writes a received grid based weather product to an 
 *                output file.
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product 
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_PIPE = NULL file output pointer
 *
 * Note        :  
 *
 ********************************************************************************/
int display_grid(ptr thisp)
{
    MyWx *this_wp;
    SXMWxGrid *m;
    SXM_FILE *out;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }

    this_wp = (MyWx *)thisp;

    if (this_wp->out == NULL)
    {
        return SXM_E_PIPE;
    }

    out = this_wp->out;

    if (this_wp->ext->m == NULL)
    {
        return SXM_E_FAULT;
    }

    m = &this_wp->ext->m->g;

    sxm_fprintf(out, "    type %d, level-type %d, level %d, ", m->parameter, m->level_type, m->level);
    display_date(out, "model ", &m->model, "");
    display_date(out, "valid ", &m->valid, "\n");
    sxm_fprintf(out, "     nx %d ny %d from %f, %f to %f, %f delta %f, %f\n",
            m->nx, m->ny, m->start.lon, m->start.lat, m->end.lon, m->end.lat,
            m->dlon, m->dlat);
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  display_metar
 *
 * Description :  Writes a received metar weather product to an 
 *                output file.
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product 
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_PIPE = NULL file output pointer
 *
 * Note        :  
 *
 ********************************************************************************/

int display_metar(ptr thisp)
{
    MyWx *this_wp;
    SXMWxMetar *m;
    SXM_FILE *out;
    char *t, *u;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }

    this_wp = (MyWx *)thisp;

    if (this_wp->out == NULL)
    {
        return SXM_E_PIPE;
    }

    out = this_wp->out;

    if (this_wp->ext->m == NULL)
    {
        return SXM_E_FAULT;
    }

    m = &this_wp->ext->m->m;

    sxm_fprintf(out, "    Metar: icao %s, Issue %02dT%02d:%02d\n", m->icao, m->is_day, m->is_hr, m->is_min);
    if  (m->graphics)
    {
        code(out, "        Graphical: ", "Metar.Rules", m->flight_rules, "");
        if  (m->weather)
        {
            sxm_fprintf(out, " %s ", m->obscurations ? "Obsc" : "No Obsc");
            code(out, "", "Metar.Weather", m->worst_weather, "");
            sxm_fprintf(out, ", wind %d kts", m->wind_speed);
            if  (m->wind_dir == 37)
            {
                sxm_fputs(" VAR", out);
            }
            else
            {
                sxm_fprintf(out, " %d deg\n", m->wind_dir*10);
            }
        }
    }

    if ((t = strchr(m->metar, '\n')) != NULL)
    {
        *t++ = '\0';
        sxm_fprintf(out, "        Text: %s\n", m->metar);
        while ((u = strchr(t, '\n')) != NULL)
        {
            *u++ = '\0';
            sxm_fprintf(out, "          %s\n", t);
            t = u;
        }
        sxm_fprintf(out, "          %s\n", t);
    }
    else
    {
        sxm_fprintf(out, "        Text: %s\n\n", m->metar);
    }
    return SXM_E_OK;
}
/*******************************************************************************
*
* Function    :  display_radar_coverage
*
* Description :  Writes a received Radar Coverage Product to an
*                output file.
*
* Parameters  :
*          1  :  thisp = pointer to weather product
*
* Returns     :  SXM_E_OK = weather product extracted
*             :  SXM_E_FAULT = NULL MyWX pointer
*             :  SXM_E_PIPE = NULL file output pointer
*
* Note        :
*
********************************************************************************/

int display_radar_coverage(ptr thisp)
{
    MyWx *this_wp;
    SXMWxRadarCoverage *m;
    SXM_FILE *out;
    int i;
    char site_id[5];

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }

    this_wp = (MyWx *)thisp;

    if (this_wp->out == NULL)
    {
        return SXM_E_PIPE;
    }

    out = this_wp->out;

    if (this_wp->ext->m == NULL)
    {
        return SXM_E_FAULT;
    }

    m = &this_wp->ext->m->radar_coverage;
    sxm_fprintf(out, "Radar Site Id \t | \t status\n");
    for (i = 0; i < m->sites_count; i++) {
        memcpy(site_id, m->radar_site_status[i].site_id, sizeof(m->radar_site_status[i].site_id) / sizeof(m->radar_site_status[i].site_id[0]));
        site_id[4] = 0;
        sxm_fprintf(out, "%s \t\t | \t %d\n", site_id, m->radar_site_status[i].status);
    }
    
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  display_pirep
 *
 * Description :  Writes a received pilot report weather product to an 
 *                output file.
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product 
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_PIPE = NULL file output pointer
 *
 * Note        :  
 *
 ********************************************************************************/

int display_pirep(ptr thisp)
{
    MyWx *this_wp;
    SXMWxPirep *m;
    SXM_FILE *out;
    int i;
    
    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }
    
    this_wp = (MyWx *)thisp;

    if (this_wp->out == NULL)
    {
        return SXM_E_PIPE;
    }

    out = this_wp->out;
    
    if (this_wp->ext->m == NULL)
    {
        return SXM_E_FAULT;
    }

    m = &this_wp->ext->m->pirep;

    sxm_fprintf(out, "%s at %s\n", m->type == 0 ? "PIREP" : "AIREP", m->nav_fix);
    sxm_fprintf(out, "    Range %d direction %d -> %f, %f\n", m->range, m->direction, m->location.lon, m->location.lat);
    display_date(out, "    Date: ", &m->date, "\n");
    sxm_fprintf(out, "    Aircraft %s ", m->ac_type);
    code(out, "", "Pirep.Mode", m->mode, "");
    sxm_fprintf(out, " at %dft\n", m->altitude*100);
    sxm_fprintf(out, "    Air Temp %d, wind %dkts at %d, visibility %dsm\n", m->air_temp, m->wind_speed, m->wind_dir, m->visibility);

    if  (m->icing_count)
    {
        for  (i = 0; i < m->icing_count; i++)
        {
            sxm_fprintf(out, "      %c ", m->icing[i].urgent == 0 ? '.' : '!');
            code(out, "", "Pirep.Frequency", m->icing[i].frequency, " ");
            code(out, "", "Pirep.Intensity", m->icing[i].intensity, " ");
            code(out, "", "Pirep.Itype", m->icing[i].type, " ");
            sxm_fprintf(out, "icing at %f, %f: from %d to %d\n",
                    m->icing[i].location.lon, m->icing[i].location.lat,
                    m->icing[i].lower, m->icing[i].upper);
        }
    }

    if  (m->turb_count)
    {
        for  (i = 0; i < m->turb_count; i++)
        {
            sxm_fprintf(out, "      %c ", m->turbulence[i].urgent == 0 ? '.' : '!');
            code(out, "", "Pirep.Frequency", m->turbulence[i].frequency, " ");
            code(out, "", "Pirep.Intensity", m->turbulence[i].intensity, " ");
            code(out, "", "Pirep.Ttype", m->turbulence[i].type, " ");
            sxm_fprintf(out, "at %f, %f: from %d to %d\n",
                    m->turbulence[i].location.lon, m->turbulence[i].location.lat,
                    m->turbulence[i].lower, m->turbulence[i].upper);
        }
    }

    if  (m->other_count)
    {
        for  (i = 0; i < m->other_count; i++)
        {
            code(out, "      Urgent ", "Pirep.Otype", m->other[i].type, " Report.");
            sxm_fprintf(out, " start=%d length=%d\n", m->other[i].start, m->other[i].length);
        }
    }

    if  (m->sky_count)
    {
        for  (i = 0; i < m->sky_count; i++)
        {
            sxm_fprintf(out, "      ");
            code(out, "      ", "Pirep.Comment", m->sky_cond[i].comment, " Report of ");
            code(out, "", "Pirep.Cover", m->sky_cond[i].cloud_cover, " clouds.");
            sxm_fprintf(out, " base=%d top=%d\n", m->sky_cond[i].cloud_base, m->sky_cond[i].cloud_height);
        }
    }

    sxm_fprintf(out, "%s\n", m->raw);
    sxm_fprintf(out, "%s\n=============================================\n", m->formatted);
    return SXM_E_OK;
}
/*******************************************************************************
 *
 * Function    :  display_point
 *
 * Description :  Writes a received point based weather product (e.g. Lightning)
 *                to an output file.
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product 
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_PIPE = NULL file output pointer
 *
 * Note        :  
 *
 ********************************************************************************/

int display_point(ptr thisp)
{
    MyWx *this_wp;
    SXMPoint *m;
    SXM_FILE *out;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }

    this_wp = (MyWx *)thisp;

    if (this_wp->out == NULL)
    {
        return SXM_E_PIPE;
    }

    out = this_wp->out;    

    if (this_wp->ext->m == NULL)
    {
        return SXM_E_FAULT;
    }

    m = &this_wp->ext->m->p;

    point(out, "        ", m, "\n");
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  display_shape
 *
 * Description :  Writes a received shape based weather product (e.g. Surface 
 *                Visibility) to an output file.
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product 
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_PIPE = NULL file output pointer
 *
 * Note        :  
 *
 ********************************************************************************/

int display_shape(ptr thisp)
{
    MyWx *this_wp;
    SXMWxShape *m;
    SXM_FILE *out;
    int j;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }

    this_wp = (MyWx *)thisp;

    if (this_wp->out == NULL)
    {
        return SXM_E_PIPE;
    }

    out = this_wp->out;

    if (this_wp->ext->m == NULL)
    {
        return SXM_E_FAULT;
    }

    m = &this_wp->ext->m->s;

    code(out, "", "Shape.Type", m->type, "");
    sxm_fprintf(out, ": id %d\n", m->id);

    for  (j = 0; j < m->count; j++)
    {
        switch (m->type)
        {
        case 0:
            code(out, "    ", "Shape.Front", m->shape[j].front.type, ":");
            sxm_fprintf(out, " %d points\n", m->shape[j].front.count);
            break;

        case 1:
            code(out, "    ", "Shape.Pressure", m->shape[j].front.type, " Pressure:");
            sxm_fprintf(out, " %dmb at %f %f\n",
                    m->shape[j].pressure_center.millibar,
                    m->shape[j].pressure_center.point.lon,
                    m->shape[j].pressure_center.point.lat);
            break;

        case 2:
            sxm_fprintf(out, "    %d mb %d points\n",
                    m->shape[j].isobar.millibar,
                    m->shape[j].isobar.count);
            break;

        case 3:
            sxm_fprintf(out, "    name '%s', id '%s' %d reports\n",
                    m->shape[j].storm_description.name,
                    m->shape[j].storm_description.id,
                    m->shape[j].storm_description.reports);
            break;

        case 4:
            sxm_fprintf(out, "    id '%s', seq %d\n", m->shape[j].storm_position.id,
                    m->shape[j].storm_position.sequence);
            code(out, "    ", "Shape.Position", m->shape[j].storm_position.position_type, " position");
            sxm_fprintf(out, ", direction %d speed %d\n",
                    m->shape[j].storm_position.direction,
                    m->shape[j].storm_position.speed);
            sxm_fprintf(out, "    winds %d gusts %d pressure %d\n",
                    m->shape[j].storm_position.max_winds,
                    m->shape[j].storm_position.gusts,
                    m->shape[j].storm_position.pressure);
            display_date(out, "    date ", &m->shape[j].storm_position.date, "\n");
            code(out, "    ", "Shape.Storm", m->shape[j].storm_position.storm_type, "");
            sxm_fprintf(out, " at %f, %f\n",
                    m->shape[j].storm_position.point.lon,
                    m->shape[j].storm_position.point.lat);
            break;

        case 5:
            sxm_fprintf(out, "    id '%s' seq %d speed %d count %d\n",
                    m->shape[j].wind_radii.id,
                    m->shape[j].wind_radii.sequence,
                    m->shape[j].wind_radii.wind_speed,
                    m->shape[j].wind_radii.count);
            break;

        case 6:
            sxm_fprintf(out, "    viability %d quarter-miles, count %d\n",
                    m->shape[j].visibility.visibility,
                    m->shape[j].visibility.count);
            break;

        case 7:
            sxm_fprintf(out, "    height %d count %d\n",
                    m->shape[j].freezing.height,
                    m->shape[j].freezing.count);
            break;
        }
    }
    return SXM_E_OK;
}
/*******************************************************************************
 *
 * Function    :  display_station
 *
 * Description :  Writes a received station list weather product to an output 
 *                file.
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product 
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_PIPE = NULL file output pointer
 *
 * Note        :  
 *
 ********************************************************************************/

int display_station(ptr thisp)
{
    MyWx *this_wp;
    SXMWxStation *m;
    SXM_FILE *out;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }

    this_wp = (MyWx *)thisp;

    if (this_wp->out == NULL)
    {
        return SXM_E_PIPE;
    }

    out = this_wp->out;

    if (this_wp->ext->m == NULL)
    {
        return SXM_E_FAULT;
    }

    m = &this_wp->ext->m->station;

    sxm_fprintf(out, "    %s at %f,%f in %s. Level %d ICAO %s\n",
            m->name, m->point.lon, m->point.lat, m->state, m->declutter, m->icao);
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  display_storm
 *
 * Description :  Writes a received enhanced storm attributes weather product 
 *                to an output file.
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product 
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_PIPE = NULL file output pointer
 *
 * Note        :  
 *
 ********************************************************************************/

int display_storm(ptr thisp)
{
    MyWx *this_wp;
    SXMWxStorm *m;
    SXM_FILE *out;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }

    this_wp = (MyWx *)thisp;

    if (this_wp->out == NULL)
    {
        return SXM_E_PIPE;
    }

    out = this_wp->out;

    if (this_wp->ext->m == NULL)
    {
        return SXM_E_FAULT;
    }

    m = &this_wp->ext->m->storm;

    sxm_fprintf(out, "    observed at %02d:%02d  at  %f, %f\n", m->hour, m->min, m->point.lon, m->point.lat);
    sxm_fprintf(out, "    top %d, heading %d, speed %d\n", m->echotop, m->heading, m->speed);
    sxm_fprintf(out, "    ");
    if  (m->storm_type & 1)
    {
        sxm_fprintf(out, "Hail Positive ");
    }
    if  (m->storm_type & 2)
    {
        sxm_fprintf(out, "Severe Hail ");
    }
    if  (m->storm_type & 4)
    {
        sxm_fprintf(out, "Mesocyclonic ");
    }
    if  (m->storm_type & 8)
    {
        sxm_fprintf(out, "TVS ");
    }
    if  (m->storm_type & 16)
    {
        sxm_fprintf(out, "TDS ");
    }
    sxm_fprintf(out, "cell %s.%s\n", m->icao, m->id);
    sxm_fprintf(out, "    start %02d:%02d vil %d vil density %d\n", m->start_hour, m->start_min, m->vil, m->vil_density);
    sxm_fprintf(out, "    %d dbZ, max hail %d, shear %d\n", m->max_dbz, m->max_hail_size, m->g2g_shear);
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  display_taf
 *
 * Description :  Writes a received taf based weather product to an output file.
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product 
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_PIPE = NULL file output pointer
 *
 * Note        :  
 *
 ********************************************************************************/

int display_taf(ptr thisp)
{
    MyWx *this_wp;
    SXMWxTaf *m;
    SXM_FILE *out;
    char *t, *u;
    int i, ix;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }

    this_wp = (MyWx *)thisp;

    if (this_wp->out == NULL)
    {
        return SXM_E_PIPE;
    }

    out = this_wp->out;

    if (this_wp->ext->m == NULL)
    {
        return SXM_E_FAULT;
    }

    m = &this_wp->ext->m->taf;

    sxm_fprintf(out, "    Taf: icao %s, Issue %02dT%02d:%02d\n", m->icao, m->is_day, m->is_hr, m->is_min);
    for  (i = 0, ix = 0; i < m->prev_count; i++, ix++)
    {
        sxm_fprintf(out, "        Prevailing: %02d-%02d",
                m->report[ix].start, m->report[ix].end);
        code(out, " ", "Metar.Rules", m->report[ix].flight_rules, "");
        if (m->report[ix].weather)
        {
            sxm_fprintf(out, " %s", m->report[ix].obscurations ? "Obsc" : "No Obsc");
            code(out, " ", "Metar.Weather", m->report[ix].worst_weather, "");
            sxm_fprintf(out, ", wind %d kts", m->report[ix].wind_speed);
            if  (m->report[ix].wind_dir == 37)
            {
                sxm_fputs(" VAR", out);
            }
            else
            {
                sxm_fprintf(out, " %d deg\n", m->report[ix].wind_dir*10);
            }
        }
    }

    for  (i = 0; i < m->temp_count; i++, ix++)
    {
        sxm_fprintf(out, "        Temporary: %02d-%02d",
                m->report[ix].start, m->report[ix].end);
        code(out, " ", "Metar.Rules", m->report[ix].flight_rules, "");
        if (m->report[ix].weather)
        {
            sxm_fprintf(out, " %s", m->report[ix].obscurations ? "Obsc" : "No Obsc");
            code(out, " ", "Metar.Weather", m->report[ix].worst_weather, "");
            sxm_fprintf(out, ", wind %d kts", m->report[ix].wind_speed);
            if  (m->report[ix].wind_dir == 37)
            {
                sxm_fputs(" VAR", out);
            }
            else
            {
                sxm_fprintf(out, " %d deg\n", m->report[ix].wind_dir*10);
            }
        }
    }

    for  (i = 0; i < m->prob_count; i++, ix++)
    {
        sxm_fprintf(out, "        Probable: %02d-%02d",
                m->report[ix].start, m->report[ix].end);
        code(out, " ", "Metar.Rules", m->report[ix].flight_rules, "");
        if (m->report[ix].weather)
        {
            sxm_fprintf(out, " %s", m->report[ix].obscurations ? "Obsc" : "No Obsc");
            code(out, " ", "Metar.Weather", m->report[ix].worst_weather, "");
            sxm_fprintf(out, ", wind %d kts", m->report[ix].wind_speed);
            if  (m->report[ix].wind_dir == 37)
            {
                sxm_fputs(" VAR", out);
            }
            else
            {
                sxm_fprintf(out, " %d deg\n", m->report[ix].wind_dir*10);
            }
        }
    }

    if ((t = strchr(m->taf, '\n')) != NULL)
    {
        *t++ = '\0';
        sxm_fprintf(out, "        Text: %s\n", m->taf);
        while ((u = strchr(t, '\n')) != NULL)
        {
            *u++ = '\0';
            sxm_fprintf(out, "          %s\n", t);
            t = u;
        }
        sxm_fprintf(out, "          %s\n", t);
    }
    else
    {
        sxm_fprintf(out, "        Text: %s\n", m->taf);
    }
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  display_text
 *
 * Description :  Writes a received text based weather product (e.g. marine 
 *                warnings) to an output file.
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product 
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_PIPE = NULL file output pointer
 *
 * Note        :  
 *
 ********************************************************************************/

int display_text(ptr thisp)
{
    MyWx *this_wp;
    SXMWxMessage *m;
    SXM_FILE *out;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }

    this_wp = (MyWx *)thisp;

    if (this_wp->out == NULL)
    {
        return SXM_E_PIPE;
    }

    out = this_wp->out;

    if (this_wp->ext->m == NULL)
    {
        return SXM_E_FAULT;
    }

    m = &this_wp->ext->m->txt;

    sxm_fprintf(out, "%s\n=============================================\n\n", m->text);
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  display_tfr
 *
 * Description :  Writes a received tfr based weather product to an output file.
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product 
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_PIPE = NULL file output pointer
 *
 * Note        :  
 *
 ********************************************************************************/
int display_tfr(ptr thisp)
{
    MyWx *this_wp;
    SXMWxTfr *m;
    SXM_FILE *out;
    int i, j;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }

    this_wp = (MyWx *)thisp;

    if (this_wp->out == NULL)
    {
        return SXM_E_PIPE;
    }

    out = this_wp->out;

    if (this_wp->ext->m == NULL)
    {
        return SXM_E_FAULT;
    }

    m = &this_wp->ext->m->tfr;

    sxm_fprintf(out, "    Id %s.  type %d\n", m->id, m->type);
    for  (i = 0; i < m->numr; i++)
    {
        sxm_fprintf(out, "    Region #%d: shape %d upper %d datum %d radius %d  (%d geo)\n", i,
                m->region[i].shape, m->region[i].upper, m->region[i].datum, m->region[i].radius, m->region[i].numgeo);
        for  (j = 0; j < m->region[i].neff; j++)
        {
            display_date(out, "        From ", &m->region[i].times[j].start, "");
            display_date(out, " to  ", &m->region[i].times[j].start, "\n");
        }
    }
    sxm_fprintf(out, "\n%s\n======================================================\n", m->text);
    return SXM_E_OK;
}

#endif
