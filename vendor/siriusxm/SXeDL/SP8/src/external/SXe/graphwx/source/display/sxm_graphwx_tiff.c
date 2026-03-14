/************************************************************************
 *                                                                      *
 *            SXM_TIFF.C                                                *
 *        ==========                                                    *
 *                                                                      *
 *    Save a Raster Image as a GeoTiff                                  *
 *                                                                      *
 ************************************************************************/

#include <sxm_build.h>

#if !SXM_USE_FIX
#include <sxm_graphwx_display.h>
#include <util/sxm_memory_internal.h>

/************************************************************************
 *                                                                      *
 *            Binary File Output                                        *
 *            ==================                                        *
 *                                                                      *
 ************************************************************************/

/*******************************************************************************
 *
 * Function    :  writeDouble
 *
 * Description :  Writes a double value to the output file  
 *
 * Parameters  :
 *          1  :  thist = pointer to tiff structure.
 *          2  :  value = the double to be written to the output file
 *
 * Returns     :  Nothing
 *
 * Note        :  The output file handle is specified in thist->out
 *
 ********************************************************************************/

static void writeDouble(SXMGraphwxTiff *thist, double value)
{
    byte *x = (byte *)&value;
    int i;

    for  (i = 7; i >= 0; i--)
    {
        sxm_fputc((char)x[i], thist->out);
    }
}

/*******************************************************************************
 *
 * Function    :  writeShort
 *
 * Description :  Writes an unsigned short value to the output file  
 *
 * Parameters  :
 *          1  :  thist = pointer to tiff structure.
 *          2  :  value = the unsigned short to be written to the output file
 *
 * Returns     :  Nothing
 *
 * Note        :  The output file handle is specified in thist->out
 *
 ********************************************************************************/

static void writeShort(SXMGraphwxTiff *thist, ushort value)
{
    value = (ushort)((value << 8) | (value >> 8));
    sxm_fwrite(&value, 1, 2, thist->out);
}

/*******************************************************************************
 *
 * Function    :  writeInt
 *
 * Description :  Writes an integer value to the output file  
 *
 * Parameters  :
 *          1  :  thist = pointer to tiff structure.
 *          2  :  value = the integer to be written to the output file
 *
 * Returns     :  Nothing
 *
 * Note        :  The output file handle is specified in thist->out
 *
 ********************************************************************************/

static void writeInt(SXMGraphwxTiff *thist, uint value)
{
    value = (value << 24) | ((value << 8) & 0xff0000) | ((value >> 8) & 0xff00) | value >> 24;
    sxm_fwrite(&value, 1, 4, thist->out);
}

/*******************************************************************************
 *
 * Function    :  tiffUnshift
 *
 * Description :  unsigned shifts an input value to the left, if necessary
 *
 * Parameters  :
 *          1  :  valueoff = The value to be shifted.
 *          2  :  type = the unsigned short to be written to the output file
 *          3  :  endian The selected endian mode 
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/

static uint tiffUnshift(int valueoff, uint type, int endian)
{
    if  (endian == TIFF_LITTLE_ENDIAN)
    {
        return (uint)valueoff;
    }
    else if (type == TIFF_TYPE_SHORT)
    {
        return (uint)(valueoff << 16);
    }
    return (uint)valueoff;
}

/*******************************************************************************
 *
 * Function    :  tiffWriteDE
 *
 * Description :  Write a data dictionary entry to an output file
 *
 * Parameters  :
 *          1  :  tiff = pointer to tiff data
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/

static void tiffWriteDE(SXMGraphwxTiff *tiff)
{
    long where;
    int ix;

    where = sxm_ftell(tiff->out);

    //  write the dictionary entries
    writeShort(tiff, (ushort)tiff->ifde);
    for  (ix = 0; ix < tiff->ifde; ix++)
    {
        writeShort(tiff, (ushort)tiff->dict[ix].tag);
        writeShort(tiff, (ushort)tiff->dict[ix].type);
        writeInt(tiff, (uint)tiff->dict[ix].count);
        writeInt(tiff, (uint)tiff->dict[ix].valueoff);
    }

    //  write the dictionary pointer at the start of the file
    sxm_fseek(tiff->out, 4, SXM_FILE_SEEK_SET);
    writeInt(tiff, (uint)where);
}

/*******************************************************************************
 *
 * Function    :  tiffWriteDE
 *
 * Description :  Create a data dictionary entry
 *
 * Parameters  :
 *          1  :  tiff = pointer to tiff data
 *             :  tag = tag identifier
 *             :  type = scalar type of data item(s)
 *             :  count = number of items in the tag data
 *             :  value = data to be added to dictionary
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/

static void tiffAddDE(SXMGraphwxTiff *tiff, int tag, int type, int count, int value)
{
    int ix;

    ix = tiff->ifde++;
    tiff->dict[ix].tag = tag;
    tiff->dict[ix].type = type;
    tiff->dict[ix].count = count;
    if  (count == 1)
    {
        tiff->dict[ix].valueoff = (int)tiffUnshift(value, (uint)type, tiff->endian);
    }
    else
    {
        tiff->dict[ix].valueoff = value;
    }
}

/*******************************************************************************
 *
 * Function    :  tiffWriteImage
 *
 * Description :  Writes tiff image data to file
 *
 * Parameters  :
 *          1  :  tiff = pointer to tiff data
 *
 * Returns     :  SXM_E_OK = image written
 *             :  SXM_E_NOMEM = memory allocation failure
 *
 * Note        :  
 *
 ********************************************************************************/

static int tiffWriteImage(SXMGraphwxTiff *tiff)
{
    int j;
    int *ibase;

    ibase = (int *)tiff->image;

    if ((tiff->stripo = (int *)sxe_calloc(tiff->dy+1, 4)) == NULL)
    {
        return SXM_E_NOMEM;
    }
    
    for (j = 0; j < tiff->dy; j++)
    {
        tiff->stripo[j] = (int)sxm_ftell(tiff->out);

        if  (tiff->photomode == TIFF_RGB)
        {
            sxm_fwrite((byte *)ibase, (size_t)tiff->dx, 4, tiff->out);
            ibase += tiff->dx;
        }
    }
    tiff->stripo[j] = (int)sxm_ftell(tiff->out);
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  tiffWrite
 *
 * Description :  Writes tiff header data to file
 *
 * Parameters  :
 *          1  :  tiff = pointer to tiff data
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/

static void tiffWrite(SXMGraphwxTiff *tiff)
{
    long where;
    int i;

    //  add in the rest of the dictionary
    tiffAddDE(tiff, TIFF_TAG_IMAGE_WIDTH, TIFF_TYPE_LONG, 1, tiff->dx);
    tiffAddDE(tiff, TIFF_TAG_IMAGE_HEIGHT, TIFF_TYPE_LONG, 1, tiff->dy);
    where = sxm_ftell(tiff->out);
    writeShort(tiff, 8);
    writeShort(tiff, 8);
    writeShort(tiff, 8);
    writeShort(tiff, 8);
    tiffAddDE(tiff, TIFF_TAG_BITS_PER_SMPLE, TIFF_TYPE_SHORT, 4, (int)where);

    tiffAddDE(tiff, TIFF_TAG_COMPRESSION, TIFF_TYPE_SHORT, 1, TIFF_COMPRESSION_NONE);
    tiffAddDE(tiff, TIFF_TAG_PHOTO_INTERP, TIFF_TYPE_SHORT, 1, tiff->photomode);

    //  strip offsets

    where = sxm_ftell(tiff->out);
    for  (i = 0; i < tiff->dy; i++)
    {
        writeInt(tiff, (uint)tiff->stripo[i]);
    }
    tiffAddDE(tiff, TIFF_TAG_STRIP_OFFSETS, TIFF_TYPE_LONG, tiff->dy, (int)where);

    if  (tiff->photomode != TIFF_PALLETTE)
    {
        tiffAddDE(tiff, TIFF_TAG_SMPLS_PER_PIXL, TIFF_TYPE_SHORT, 1, 4);
    }

    tiffAddDE(tiff, TIFF_TAG_ROWS_PER_STRIP, TIFF_TYPE_SHORT, 1, 1);

    //  strip byte counts
    where = sxm_ftell(tiff->out);
    for  (i = 0; i < tiff->dy; i++)
    {
        writeInt(tiff, (uint)(tiff->stripo[i+1] - tiff->stripo[i]));
    }

    tiffAddDE(tiff, TIFF_TAG_STRIP_BYTE_CNT, TIFF_TYPE_LONG, tiff->dy, (int)where);

    tiffAddDE(tiff, TIFF_TAG_RESLUTION_UNIT, TIFF_TYPE_SHORT, 1, 2);

    tiffAddDE(tiff, TIFF_TAG_EXTRA_SAMPLES, TIFF_TYPE_SHORT, 1, 1);

    /* this is a particular implementation restriction. the image size is
     * restricted by the protocol as 13bits value and, apparently, there is no
     * sense in images which cover less than one geographical second,
     * thus, the precision is 1 sec / 4096 px, which is in terms of degree is
     *  1 / (60 * 60 * 4096) = 6.78e-8, in turn we can treat as 1e-9 better precision.
     * The second thing is that this value cannot be negative based on the meaning
     * and the way how it is calculated before passing here.
     */
    if (tiff->dlon > 1e-9)
    {
        //  GeoTiff pixel model

        where = sxm_ftell(tiff->out);
        writeDouble(tiff, tiff->dlon);
        writeDouble(tiff, tiff->dlat);
        writeDouble(tiff, 0.0);
        tiffAddDE(tiff, TIFF_TAG_MODEL_PIX_SCLE, TIFF_TYPE_DOUBLE, 3, (int)where);

        //  GeoTiff model tie point is always 0,0

        where = sxm_ftell(tiff->out);
        writeDouble(tiff, 0.0);
        writeDouble(tiff, 0.0);
        writeDouble(tiff, 0.0);
        writeDouble(tiff, tiff->lon);
        writeDouble(tiff, tiff->lat);
        writeDouble(tiff, 0.0);
        tiffAddDE(tiff, TIFF_TAG_MODEL_TIEPOINT, TIFF_TYPE_DOUBLE, 6, (int)where);
    }
    tiffWriteDE(tiff);
}

/*******************************************************************************
 *
 * Function    :  tiffDelete
 *
 * Description :  Closes tiff output file and frees memory allocated to creating
 *                the tiff output
 *
 * Parameters  :
 *          1  :  tiff = pointer to tiff data
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
static void tiffDelete(SXMGraphwxTiff *tiff)
{
    if  (tiff->out)
    {
        sxm_fclose(tiff->out);
    }
    if  (tiff->stripo)
    {
        sxe_free(tiff->stripo);
    }
    if  (tiff->image)
    {
        sxe_free(tiff->image);
    }
    sxe_free(tiff);
}

/*******************************************************************************
 *
 * Function    :  sxm_graphwx_tiff_empty
 *
 * Description :  Creates tiff object with basic information filled in
 *
 * Parameters  :
 *          1  :  file = output file name
 *          2  :  dx = number of columns of data
 *          3  :  dy = number of rows of data
 *
 * Returns     :  pointer to created tiff object
 *
 * Note        :  
 *
 ********************************************************************************/

SXMGraphwxTiff *sxm_graphwx_tiff_empty(char *file, int dx, int dy)
{
    SXMGraphwxTiff *tiff = (SXMGraphwxTiff *)sxe_calloc(1, sizeof(SXMGraphwxTiff));

    if  (tiff == NULL)
    {
        return NULL;
    }

    if  ((tiff->out = sxm_fopen(file, "w+b")) == NULL)
    {
        sxe_free(tiff);
        return NULL;
    }

    sxm_fputc('M', tiff->out);
    sxm_fputc('M', tiff->out);
    tiff->endian = TIFF_BIG_ENDIAN;           //  big-endian output
    tiff->photomode = TIFF_RGB;

    tiff->dx = dx;
    tiff->dy = dy;
    tiff->image = (uint *)sxe_calloc(4, tiff->dx*tiff->dy);

    writeShort(tiff, (ushort)42);
    writeInt(tiff, 0);
    return tiff;
}

/*******************************************************************************
 *
 * Function    :  sxm_graphwx_tiff_done
 *
 * Description :  Fill in tiff object with data and write to file
 *
 * Parameters  :
 *          1  :  thist = pointer to tiff data
 *
 * Returns     :  SXM_E_OK = tiff processed
 *             :  SXM_E_FAULT = NULL input pointer
 *             :  SXM_E_NOMEM = memory allocation failure
 *
 * Note        :  
 *
 ********************************************************************************/

int sxm_graphwx_tiff_done(SXMGraphwxTiff *thist)
{
    int rc;

    if (thist == NULL)
    {
        return SXM_E_FAULT;
    }
    
    rc = tiffWriteImage(thist);    
    if (rc == SXM_E_OK)
    {
        tiffWrite(thist);        
    }
    
    tiffDelete(thist);

    return rc; 
}

#endif
