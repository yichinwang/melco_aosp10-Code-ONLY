/************************************************************************
 *                                                                      *
 *            SXM_GRAPHWX_DISPLAY_RASTER.C                              *
 *            ============================                              *
 *                                                                      *
 ************************************************************************/

#include <sxm_build.h>

#if !SXM_USE_FIX

#include <sxm_graphwx_display.h>

/** Number of precipitation types defined in radar colors array */
#define GRAPHWX_RADAR_TABLE_TYPE_COUNT       (3U)

/** Number of precipitation intencity values defined in radar color array */
#define GRAPHWX_RADAR_TABLE_INTENSITY_COUNT  (16U)

/** This array defines color of TIFF pixel for each type & intencity values combination of radar
    There are 4 bytes in each definition. 1st byte defines opacity value, other three bytes define
    color in BGR mode
*/
static const uint RadarColorTable[GRAPHWX_RADAR_TABLE_TYPE_COUNT][GRAPHWX_RADAR_TABLE_INTENSITY_COUNT] =
{
    /** Snow precipitation type */
    { 0x00000000, 0xFFFFB400, 0xFFFFB400, 0xFFFFB400, 0xFFFFB400, 0xFFFFB400, 0xFFFFB400, 0xFFFFB400,
    0xFFFFB400, 0xFFBB5400, 0xFFBB5400, 0xFFBB5400, 0xFFBB5400, 0xFFBB5400, 0xFFBB5400, 0xFFBB5400 },

    /** Mix precipitation type */
    { 0x00000000, 0xFF9D98F5, 0xFF9D98F5, 0xFF9D98F5, 0xFF9D98F5, 0xFF9D98F5, 0xFF9D98F5, 0xFF9D98F5,
    0xFF9D98F5, 0xFF6442E4, 0xFF6442E4, 0xFF6442E4, 0xFF6442E4, 0xFF6442E4, 0xFF6442E4, 0xFF6442E4 },

    /** Rain precipitation type */
    { 0x00000000, 0xFF75F572, 0xFF75F572, 0xFF2CBC0F, 0xFF2CBC0F, 0xFF127C00, 0xFF127C00, 0xFF00FFFF,
    0xFF00FFFF, 0xFF00FFFF, 0xFF008AFF, 0xFF008AFF, 0xFF0048FF, 0xFF0048FF, 0xFF0000FF, 0xFF0000FF }
};

#define GRAPHWX_CLOUD_TOP_COLOR_COUNT       (15U)

static const uint CloudTopColorTable[GRAPHWX_CLOUD_TOP_COLOR_COUNT] =
{
    0xFF6AB07B, 0xFF5B9F6B, 0xFF4B8E5A, 0xFF3C7D4A, 0xFF2D6D3A,
    0xFF1D5C29, 0xFF0E4B19, 0xFF00D7D7, 0xFF0FA6F5, 0xFF5F9DE1,
    0xFF004DB2, 0xFF1920CE, 0xFF1218B0, 0xFF1C1092, 0xFFDF20FF
};


/*******************************************************************************
 *
 * Function    :  display_raster_cloudtop
 *
 * Description :  Create human viewable representation of a cloudtop weather
 *                products.  e.g. the Cloud Top Image product.
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product.    
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_NOENT = Invalid row/column specified
 *
 * Note        :  The tiff portion of "thisp" is filled out by this function.
 *
 ********************************************************************************/
int display_raster_cloudtop(ptr thisp)
{
    MyWx *this_wp;
    int i, j, k, rc;
    byte v = 0;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }    

    this_wp = (MyWx *)thisp;

    if (this_wp->ext == NULL || this_wp->tiff == NULL)
    {
        return SXM_E_FAULT;
    }

    k = 0;
    for  (i = 0; i < this_wp->tiff->dy; i++)
    {
        for  (j = 0; j < this_wp->tiff->dx; j++, k++)
        {
            rc = sxm_graphwx_extract_raster_byte(this_wp->ext, 0, j, i, &v);
            if (rc != SXM_E_OK) 
            { 
                return rc; 
            }

            if (v != 0) 
            {
                if (v >= GRAPHWX_CLOUD_TOP_COLOR_COUNT) {
                    return SXM_E_INVAL;
                }
                this_wp->tiff->image[k] = CloudTopColorTable[v];
            }
        }
    }
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  display_raster_echotop
 *
 * Description :  Create human viewable representation of an echotop weather
 *                product.  
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product.    
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_NOENT = Invalid row/column specified
 *
 * Note        :  The tiff portion of "thisp" is filled out by this function.
 *
 ********************************************************************************/

int display_raster_echotop(ptr thisp)
{
    MyWx *this_wp;
    int i, j, k, rc;
    byte v = 0;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }    

    this_wp = (MyWx *)thisp;

    if (this_wp->ext == NULL || this_wp->tiff == NULL)
    {
        return SXM_E_FAULT;
    }

    k = 0;
    for  (i = 0; i < this_wp->tiff->dy; i++)
    {
        for  (j = 0; j < this_wp->tiff->dx; j++, k++)
        {
            rc = sxm_graphwx_extract_raster_byte(this_wp->ext, 0, j, i, &v);
            if (rc != SXM_E_OK)
            {
                return rc;
            }

            if  (v)
            {
                this_wp->tiff->image[k] = 0xff000000  | (uint)((256-v) << 8);
            }
        }
    }
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  display_raster_gtg
 *
 * Description :  Create human viewable representation of a graphical turbulence
 *                guidance weather product.  
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product.    
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_NOENT = Invalid row/column specified
 *
 * Note        :  The tiff portion of "thisp" is filled out by this function.
 *
 ********************************************************************************/

int display_raster_gtg(ptr thisp)
{
    MyWx *this_wp;
    int i, j, k, rc;
    byte v = 0;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }  

    this_wp = (MyWx *)thisp;

    if (this_wp->ext == NULL || this_wp->tiff == NULL)
    {
        return SXM_E_FAULT;
    }

    //  only decode the first raster (section 1)

    k = 0;
    for  (i = 0; i < this_wp->tiff->dy; i++)
    {
        for  (j = 0; j < this_wp->tiff->dx; j++, k++)
        {
            rc = sxm_graphwx_extract_raster_byte(this_wp->ext, 1, j, i, &v);
            if (rc != SXM_E_OK)
            {
                return rc;
            }

            if  (v == 1)
            {
                this_wp->tiff->image[k] = 0xffffff00;
            }
            else if  (v == 2)
            {
                this_wp->tiff->image[k] = 0xff00ff00;
            }
            else if  (v == 3)
            {
                this_wp->tiff->image[k] = 0xff00ffff;
            }
            else if  (v == 4)
            {
                this_wp->tiff->image[k] = 0xff0000ff;
            }
        }
    }
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  display_raster_icing
 *
 * Description :  Create human viewable representation of an icing nowcast 
 *                weather product.  
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product.    
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_NOENT = Invalid row/column specified
 *
 * Note        :  The tiff portion of "thisp" is filled out by this function.
 *
 ********************************************************************************/

int display_raster_icing(ptr thisp)
{
    MyWx *this_wp;
    int i, j, k, rc;
    byte v = 0;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }    

    this_wp = (MyWx *)thisp;

    if (this_wp->ext == NULL || this_wp->tiff == NULL)
    {
        return SXM_E_FAULT;
    }

    //  only decode the first raster (section 1)

    k = 0;
    for  (i = 0; i < this_wp->tiff->dy; i++)
    {
        for  (j = 0; j < this_wp->tiff->dx; j++, k++)
        {
            rc = sxm_graphwx_extract_raster_byte(this_wp->ext, 1, j, i, &v);
            if (rc != SXM_E_OK)
            {
                return rc;
            }

            if  (v == 2)
            {
                this_wp->tiff->image[k] = 0xffffff00;
            }
            else if  (v == 3)
            {
                this_wp->tiff->image[k] = 0xff00ff00;
            }
            if  (v == 4)
            {
                this_wp->tiff->image[k] = 0xff0000ff;
            }
        }
    }
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  display_raster_radar
 *
 * Description :  Create human viewable representation of a NARM
 *                weather product.  
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product.    
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_NOENT = Invalid row/column specified
 *
 * Note        :  The tiff portion of "thisp" is filled out by this function.
 *
 ********************************************************************************/

int display_raster_radar(ptr thisp)
{
    MyWx *this_wp;
    int i, j, k, rc;
    byte v = 0, t = 0;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }    

    this_wp = (MyWx *)thisp;

    if (this_wp->ext == NULL || this_wp->tiff == NULL)
    {
        return SXM_E_FAULT;
    }

    k = 0;
    for  (i = 0; i < this_wp->tiff->dy; i++)
    {
        for  (j = 0; j < this_wp->tiff->dx; j++, k++)
        {
            rc = sxm_graphwx_extract_raster_byte(this_wp->ext, 0, j, i, &v);
            if (rc != SXM_E_OK)
            {
                return rc;
            }
            else if (v >= GRAPHWX_RADAR_TABLE_INTENSITY_COUNT)
            {
                return SXM_E_INVAL;
            }

            rc = sxm_graphwx_extract_raster_byte(this_wp->ext, 1, j, i, &t);
            if (rc != SXM_E_OK)
            {
                return rc;
            }
            else if (t >= GRAPHWX_RADAR_TABLE_TYPE_COUNT)
            {
                return SXM_E_INVAL;
            }

            this_wp->tiff->image[k] = RadarColorTable[t][v];
        }
    }
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  display_raster_seatemp
 *
 * Description :  Create human viewable representation of a surface temperature
 *                weather product.  
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product.    
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_NOENT = Invalid row/column specified
 *
 * Note        :  The tiff portion of "thisp" is filled out by this function.
 *
 ********************************************************************************/

int display_raster_seatemp(ptr thisp)
{
    MyWx *this_wp;
    int i, j, k, v, rc;
    float d = 0.0;
    byte b = 0;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }    

    this_wp = (MyWx *)thisp;

    if (this_wp->ext == NULL || this_wp->tiff == NULL)
    {
        return SXM_E_FAULT;
    }

    k = 0;
    for  (i = 0; i < this_wp->tiff->dy; i++)
    {
        for  (j = 0; j < this_wp->tiff->dx; j++, k++)
        {
            rc = sxm_graphwx_extract_raster_byte(this_wp->ext, 0, j, i, &b);
            if (rc != SXM_E_OK)
            {
                return rc;
            }

            if  (b < 254)
            {
                rc = sxm_graphwx_extract_raster_float(this_wp->ext, 0, b, 0.1f, 1.0f, &d);
                if (rc != SXM_E_OK)
                {
                    return rc;
                }

                v = (int)(d+0.5);
                if  (v >= 32 && v < 64)
                {
                    this_wp->tiff->image[k] = 0xff000000 | (uint)(((v-32)*8) << 8);
                }
                else if (v >= 64 && v < 96)
                {
                    this_wp->tiff->image[k] = 0xff000000 | (uint)((v-64)*8);
                }
                else
                {
                    this_wp->tiff->image[k] = 0xffffffff;
                }
            }
        }
    }
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  display_raster_wave_direction
 *
 * Description :  Create human viewable representation of a wave direction
 *                weather product.  
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product.    
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_NOENT = Invalid row/column specified
 *
 * Note        :  The tiff portion of "thisp" is filled out by this function.
 *
 ********************************************************************************/

int display_raster_wave_direction(ptr thisp)
{
    MyWx *this_wp;
    int i, j, k, rc;
    byte v = 0;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }    

    this_wp = (MyWx *)thisp;

    if (this_wp->ext == NULL || this_wp->tiff == NULL)
    {
        return SXM_E_FAULT;
    }

    k = 0;
    for  (i = 0; i < this_wp->tiff->dy; i++)
    {
        for  (j = 0; j < this_wp->tiff->dx; j++, k++)
        {
            rc = sxm_graphwx_extract_raster_byte(this_wp->ext, 0, j, i, &v);
            if (rc != SXM_E_OK)
            {
                return rc;
            }

            if  (v != 255)
            {
                this_wp->tiff->image[k] = 0xff000000  | (uint)((256-v) << 8);
            }
        }
    }
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  display_raster_wave_height
 *
 * Description :  Create human viewable representation of a wave height
 *                weather product.  
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product.    
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_NOENT = Invalid row/column specified
 *
 * Note        :  The tiff portion of "thisp" is filled out by this function.
 *
 ********************************************************************************/

int display_raster_wave_height(ptr thisp)
{
    MyWx *this_wp;
    int i, j, k, rc;
    byte v = 0;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }    

    this_wp = (MyWx *)thisp;

    if (this_wp->ext == NULL || this_wp->tiff == NULL)
    {
        return SXM_E_FAULT;
    }

    k = 0;
    for  (i = 0; i < this_wp->tiff->dy; i++)
    {
        for  (j = 0; j < this_wp->tiff->dx; j++, k++)
        {
            rc = sxm_graphwx_extract_raster_byte(this_wp->ext, 0, j, i, &v);
            if (rc != SXM_E_OK)
            {
                return rc;
            }

            if  (v != 255)
            {
                this_wp->tiff->image[k] = 0xff000000  | (uint)((256-v) << 8);
            }
        }
    }
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  display_raster_wave_period
 *
 * Description :  Create human viewable representation of a wave period
 *                weather product.  
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product.    
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_NOENT = Invalid row/column specified
 *
 * Note        :  The tiff portion of "thisp" is filled out by this function.
 *
 ********************************************************************************/

int display_raster_wave_period(ptr thisp)
{
    MyWx *this_wp;
    int i, j, k, rc;
    byte v = 0;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }    

    this_wp = (MyWx *)thisp;

    if (this_wp->ext == NULL || this_wp->tiff == NULL)
    {
        return SXM_E_FAULT;
    }

    k = 0;
    for  (i = 0; i < this_wp->tiff->dy; i++)
    {
        for  (j = 0; j < this_wp->tiff->dx; j++, k++)
        {
            rc = sxm_graphwx_extract_raster_byte(this_wp->ext, 0, j, i, &v);
            if (rc != SXM_E_OK)
            {
                return rc;
            }

            if  (v != 255)
            {
                this_wp->tiff->image[k] = 0xff000000  | (uint)((256-v) << 8);
            }
        }
    }
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  display_raster_wind
 *
 * Description :  Create human viewable representation of a wind
 *                weather product.  
 *
 * Parameters  :
 *          1  :  thisp = pointer to weather product.    
 *
 * Returns     :  SXM_E_OK = weather product extracted
 *             :  SXM_E_FAULT = NULL MyWX pointer
 *             :  SXM_E_NOENT = Invalid row/column specified
 *
 * Note        :  The tiff portion of "thisp" is filled out by this function.
 *
 ********************************************************************************/

int display_raster_wind(ptr thisp)
{
    MyWx *this_wp;
    int i, j, k, rc;
    byte v = 0;

    if (thisp == NULL)
    {
        return SXM_E_FAULT;
    }    

    this_wp = (MyWx *)thisp;

    if (this_wp->ext == NULL || this_wp->tiff == NULL)
    {
        return SXM_E_FAULT;
    }

    k = 0;
    for  (i = 0; i < this_wp->tiff->dy; i++)
    {
        for  (j = 0; j < this_wp->tiff->dx; j++, k++)
        {
            rc = sxm_graphwx_extract_raster_byte(this_wp->ext, 0, j, i, &v);
            if (rc != SXM_E_OK)
            {
                return rc;
            }

            if  (v != 255)
            {
                this_wp->tiff->image[k] = 0xff000000  | (uint)((256-v) << 8);
            }
        }
    }
    return SXM_E_OK;
}


#endif
