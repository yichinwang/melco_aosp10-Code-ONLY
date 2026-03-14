/************************************************************************
*                                                                      *
*            CLIGRAPHWX.C                                              *
*            ============                                              *
*                                                                      *
*                                 Copyright 2013 Sirius XM Radio, Inc. *
*                                                 All Rights Reserved. *
*               Licensed Materials - Property of Sirius XM Radio, Inc. *
*                                                                      *
*    Common code for he graphical weather                              *
*                                                                      *
************************************************************************/
#include <sxm_build.h>
#include "sxm_sdk_cli.h"
#include "CLIGraphWxInternal.h"
#if !SXM_USE_FIX

#define EXPANDED_BUF_SIZE   (8 << 22)
#define MAX_SECTIONS        (24)
#define MAX_EXTRACTION_PATH (64)
#define OPTION_LENGTH       (4)
//
//  Structure extractions
static SXMWxExtraction extraction;
static SXMWxExpandedProduct expand;
static MyWx mywx;
static byte *expanded = NULL;
static SXMWxExtractor extractor;
static SXMGraphwxSection sections[MAX_SECTIONS];


/*******************************************************************************
*
* Function    :  interpret_raster
*
* Description :  Creates and fills in a TIFF file for a raster based
*                weather product.
*
* Parameters  :
*          1  :  thisw = pointer to received and extracted weather product
*
* Returns     :  nothing
*
* Note        :
*
********************************************************************************/
static void interpret_raster(MyWx *thisw)
{
    cli_printf("Raster\n");
    if (thisw == NULL)
    {
        cli_printf("****Invalid MyWx pointer.  Terminating\n");
    }
    else
    {
        char *ext;
        char fn[128];
        strcpy(fn, thisw->outfn);
        ext = strrchr(fn, '.');
        if (ext == NULL)
        {
            cli_printf("****Failed to create Tiff File.  Invalid filename.  Terminating\n");
        }
        else
        {
            SXMWxExpandedProduct *product = thisw->ext->product;
            strcpy(ext, ".tif");

            //Create TIFF output file and write the image file header.
            thisw->tiff = sxm_graphwx_tiff_empty(fn, product->raster.ncols, product->raster.nrows);

            if (thisw->tiff == NULL)
            {
                cli_printf("****Failed to create Tiff File.  Terminating\n");
            }
            else
            {
                //These values are used in sxm_graphwx_tiff_done() to add GeoTIFF fields
                //to the image file directory.
                thisw->tiff->lon = product->header.mbr.ll.lon;
                thisw->tiff->lat = product->header.mbr.ur.lat;
                thisw->tiff->dlon = (product->header.mbr.ur.lon - product->header.mbr.ll.lon) / (SXMFLOAT)thisw->tiff->dx;
                thisw->tiff->dlat = (product->header.mbr.ur.lat - product->header.mbr.ll.lat) / (SXMFLOAT)thisw->tiff->dy;

                //Generate TIFF image from the received weather product.
                cli_printf("extractor handler returned %s", sxm_sdk_format_result(extractor.row->handler(&mywx)));

                //Write TIFF image data and the image file directory to the output file.
                if (sxm_graphwx_tiff_done(thisw->tiff) != SXM_E_OK)
                {
                    cli_printf("****Error writing data to Tiff File.\n");
                }
            }
        }
    }
    return;
}

/*******************************************************************************
*
* Function    :  sxm_graphxw_display_header
*
* Description :  Send generic header and raster header (if present) to
*                the display
*
* Parameters  :
*          1  :  clip = pointer to received (but not extracted) weather product
*
* Returns     :  nothing
*
* Note        :
*
********************************************************************************/
void sxm_graphwx_display_header(CLIGrapWxProduct *clip)
{
    SXMTime it;
    int i;
#if SXM_USE_WXMA
    SXMWxmaProduct *p = &clip->wxma;
#else
    SXMWxagwProduct *p = &clip->wxagw;
#endif

    if (p == NULL)
    {
        cli_printf("****Null Product pointer in sxm_wxma_display_header\n");
        return;
    }

    cli_printf("(%3d): (Raster %c)", p->header.id, p->header.type ? 'Y' : 'N');
    sxm_time_decode(p->header.issue, &it);
    cli_printf("%s%04d/%02d/%02d %02d:%02d:%02u", "    Issue: ",
        it.year, it.mon, it.day, it.hour, it.min, it.sec);
    sxm_time_decode(p->header.valid, &it);
    cli_printf("%s%04d/%02d/%02d %02d:%02d:%02u", "    Valid: ",
        it.year, it.mon, it.day, it.hour, it.min, it.sec);
    cli_printf("    MBR: [%f %f -- %f %f]",
        p->header.mbr.ll.lon, p->header.mbr.ll.lat,
        p->header.mbr.ur.lon, p->header.mbr.ur.lat);

    //  display raster header

    if (p->header.type)
    {
        cli_printf("        Raster: %d x %d", p->raster.ncols, p->raster.nrows);
        cli_printf("        Pixel Depth %d.  %d planes", p->raster.depth, p->raster.planes);
        for (i = 0; i < p->raster.planes; i++)
        {
            cli_printf("            [%d]: prec %u, offset %d\n", i,
                p->raster.prec[i], p->raster.off[i]);
        }
    }
    return;
}

/*******************************************************************************
*
* Function    :  sxm_graphxw_display_raw
*
* Description :  Writes header and raw data of received weather product to
*                a file
*
* Parameters  :
*          1  :  clip = pointer to received (but not extracted) weather product
*          2  :  param = weather product identifier
*          3  :  option = pointer to the display mode set by user in the cli
*          4  :  sequence = an index corresponding to the number of weather
*             :  products processed
*
* Returns     :  nothing
*
* Note        :
*
********************************************************************************/
void sxm_graphwx_display_raw(CLIGrapWxProduct *clip, uint param, char *option, int sequence)
{
#if SXM_USE_WXMA
    SXMWxmaProduct *p = &clip->wxma;
#else
    SXMWxagwProduct *p = &clip->wxagw;
#endif

    if (strlen(option + OPTION_LENGTH) >= MAX_EXTRACTION_PATH)
    {
        cli_printf("****Invalid string length in sxm_wxma_display_raw.  Terminating\n");
    }
    else
    {
        char path[MAX_EXTRACTION_PATH + 1];
        char path1[MAX_EXTRACTION_PATH + 1];
        memset(&path1[0], 0, sizeof(path1));
        strncpy(path1, option + OPTION_LENGTH, sizeof(path1) - 1);
        sxm_snprintf(path, sizeof(path), "/Graphwx_%04u_%04x_%03d.bin", p->header.id, param & 0xffff, sequence);
        if (strlen(path1) + strlen(path) >= MAX_EXTRACTION_PATH)
        {
            cli_printf("****Invalid path name in sxm_graphwx_display_raw.  Terminating\n");
        }
        else
        {
            SXM_FILE *gout;
            strcat(path1, path);
            gout = sxm_fopen(path1, "wb");
            if (gout == NULL)
            {
                cli_printf("****File open error in sxm_graphwx_display_raw.  Terminating\n");
            }
            else
            {
                sxm_fwrite(p, sizeof(SXMWxmaHeader) + sizeof(SXMWxmaRaster) + 4 + p->datalength, 1, gout);
                sxm_fclose(gout);
            }
        }
    }

    return;
}

/*******************************************************************************
*
* Function    :  sxm_graphwx_display_expanded
*
* Description :  Writes header and uncompressed data from a received
*                weather product to a file.
*
* Parameters  :
*          1  :  clip = pointer to received (but not extracted) weather product
*          2  :  param = weather product identifier
*          3  :  option = pointer to the display mode set by user in the cli
*          4  :  sequence = an index corresponding to the number of weather
*             :  products processed
*
* Returns     :  nothing
*
* Note        :
*
********************************************************************************/
void sxm_graphwx_display_expanded(CLIGrapWxProduct *clip, uint param, char *option, int sequence)
{
    ushort count;
    SXM_FILE *gout = NULL;
    int ss, i, dl, slen;
#if SXM_USE_WXMA
    SXMWxmaProduct *p = &clip->wxma;
#else
    SXMWxagwProduct *p = &clip->wxagw;
#endif
    switch (0) { default: {
        if (expanded == NULL)
        {
            expanded = (byte *)sxe_malloc(EXPANDED_BUF_SIZE);
            if (expanded == NULL)
            {
                cli_printf("****Memory allocation failed in sxm_wxma_display_expanded.  Terminating\n");
                break;
            }
        }
        cli_printf("Processing %04u %04x %d", p->header.id, param & 0xffff, sequence);
        if (sxm_graphwx_extract_sections(p, sections, MAX_SECTIONS, &ss) != SXM_E_OK)
        {
            cli_printf("****Failed to Extract sections.  Terminating\n");
            break;
        }
        if (ss > MAX_SECTIONS)
        {
            cli_printf("****Warning: Product has %d sections", ss);
            ss = MAX_SECTIONS;
        }
        slen = (int)strlen(option);
        if (slen > OPTION_LENGTH)
        {
            char path[MAX_EXTRACTION_PATH + 1];
            char path1[MAX_EXTRACTION_PATH + 1];
            slen -= OPTION_LENGTH;

            if (slen > MAX_EXTRACTION_PATH)
            {
                cli_printf("****Invalid string length in sxm_wxma_display_expanded.  Terminating\n");
                break;
            }
            memset(&path1[0], 0, sizeof(path1));
            strncpy(path1, option + OPTION_LENGTH, sizeof(path1) - 1);
            slen += sxm_snprintf(path, sizeof(path), "/Graphwx_%04u_%04x_%d.bin", p->header.id, param, sequence);
            if (slen >= MAX_EXTRACTION_PATH)
            {
                cli_printf("****Too long file name in sxm_wxma_display_expanded.  Terminating\n");
                break;
            }

            strcat(path1, path);
            if ((gout = sxm_fopen(path1, "wb")) == NULL)
            {
                cli_printf("****Failed to open output file.  Terminating\n");
                break;
            }

            sxm_fwrite(p, sizeof(SXMWxmaHeader) + sizeof(SXMWxmaRaster), 1, gout);
            //  count of sections, 2 bytes
            count = (ushort)ss;
            sxm_fwrite(&count, 2, 1, gout);
        }
        cli_printf("    Processing %d sections", ss);
        for (i = 0; i < ss; i++)
        {
            if (sections[i].length > 0)
            {
                if ((sxm_graphwx_expand_section(p, &sections[i], expanded, EXPANDED_BUF_SIZE, &dl)) != SXM_E_OK)
                {
                    cli_printf("        Failed to Expand section %d", i);
                }
                else if (gout != NULL)
                {
                    //  write length followed by bytes
                    sxm_fwrite(&dl, 4, 1, gout);
                    if (dl > 0)
                    {
                        if (dl > (EXPANDED_BUF_SIZE))
                        {
                            cli_printf("****Invalid Data Length.  Terminating");
                            exit(1);
                        }
                        sxm_fwrite(expanded, (size_t)dl, 1, gout);
                    }
                }
            }
            else if (gout)
            {
                dl = 0;
                sxm_fwrite(&dl, 4, 1, gout);
            }
        }
    }}

    if (gout != NULL)
    {
        sxm_fclose(gout);
    }
    return;
}
#endif

/*******************************************************************************
*
* Function    :  sxm_wxma_display_extracted
*
* Description :  Writes header and interpreted data from a received
*                weather product to a file.
*
* Parameters  :
*          1  :  p = pointer to received (but not extracted) weather product
*          2  :  param = weather product identifier
*          3  :  option = pointer to the display mode set by user in the cli
*          4  :  sequence = an index corresponding to the number of weather
*             :  products processed
*
* Returns     :  nothing
*
* Note        :
*
********************************************************************************/
void sxm_graphwx_display_extracted(CLIGrapWxProduct *clip, uint param, char *option, int sequence, int debugLvl)
{
#if !SXM_USE_FIX
    byte *b = expanded;
    int rc, ss, i, dl;
#if SXM_USE_WXMA
    SXMWxmaProduct *p = &clip->wxma;
#else
    SXMWxagwProduct *p = &clip->wxagw;
#endif

    switch (0) { default: {
        sxm_graphwx_set_debug(debugLvl);
        memset(&mywx, 0, sizeof(MyWx));
        memset(&expand, 0, sizeof(SXMWxExpandedProduct));

        if (expanded == NULL)
        {
            b = expanded = (byte *)sxe_malloc(EXPANDED_BUF_SIZE);
            if (expanded == NULL)
            {
                break;
            }
        }
        cli_printf("Processing %04u %04x %d", p->header.id, param & 0xffff, sequence);

        mywx.ext = &extractor;

        if (sxm_snprintf(mywx.outfn, sizeof(mywx.outfn) - 1, "%s/Graphwx_%04u_%04x_%d.lst", option + OPTION_LENGTH, p->header.id, param & 0xffff, sequence) > (int)sizeof(mywx.outfn) - 1)
        {
            cli_printf("***Invalid string length in sxm_wxma_display_extracted.  Terminating", mywx.outfn);
            break;
        }
        cli_printf("Expanding");
        //  first run the expander
        if (sxm_graphwx_extract_sections(p, sections, MAX_SECTIONS, &ss) != SXM_E_OK)
        {
            cli_printf("****Error: Failed to Extract sections.  Terminating\n");
            break;
        }
        if ((mywx.out = sxm_fopen(mywx.outfn, "wb")) == NULL)
        {
            cli_printf("***Error: unable to open %s.  Terminating", mywx.outfn);
            break;
        }

        if (ss > MAX_SECTIONS)
        {
            cli_printf("****Warning: Product has %d sections", ss);
            ss = MAX_SECTIONS;
        }
        // then build the Expanded Product;
        memcpy(&expand.header, &p->header, sizeof(SXMWxmaHeader));
        memcpy(&expand.raster, &p->raster, sizeof(SXMWxmaRaster));
        expand.section_count = ss;

        cli_printf("Expanding %d sections", ss);

        for (i = 0; i < ss; i++)
        {
            expand.sections[i].start = b;
            if (sections[i].length > 0)
            {
                if (sxm_graphwx_expand_section(p, &sections[i], b, EXPANDED_BUF_SIZE, &dl) != SXM_E_OK)
                {
                    cli_printf("****Error: Failed to expand section %d", ss);
                    break;
                }
                else
                {
                    expand.sections[i].length = (uint)dl;
                    b += dl;
                }
            }
        }

        //  and the high-level extractor

        cli_printf("Extract begin");

        rc = sxm_graphwx_begin(&extractor, &expand, &extraction);
        if (rc != 0)
        {
            cli_sdk_error("sxm_graphwx_begin", rc);
            break;
        }
        rc = display_product_header((SXMWxmaProduct *)&expand,
            extractor.row->title, mywx.out);
        if (rc != SXM_E_OK)
        {
            cli_sdk_error("display_product_header", rc);
            break;
        }
        //  interpret a raster into a GeoTiff
        if (extractor.raster)
        {
            if (extractor.row->handler)
            {
                interpret_raster(&mywx);
            }
        }
        else
        {
            while (sxm_graphwx_next_section(&extractor) == 0)
            {
                //  else decode individual product types
                sxm_fprintf(mywx.out, "    Section %d:\n", i++);

                while (sxm_graphwx_next_object((SXMWxExtractor *)&extractor) == 0)
                {
                    if (extractor.row->handler)
                    {
                        extractor.row->handler(&mywx);
                    }
                }
            }
        }
    }}
    
    if (mywx.out != NULL)
    {
        sxm_fclose(mywx.out);
    }
#else
    UNUSED_VAR(clip);
    UNUSED_VAR(param);
    UNUSED_VAR(option);
    UNUSED_VAR(sequence);
#endif
    return;
}