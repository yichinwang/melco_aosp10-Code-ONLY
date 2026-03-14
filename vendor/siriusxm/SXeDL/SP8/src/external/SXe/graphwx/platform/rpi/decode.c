/************************************************************************
 *									*
 *            DECODE.C							*
 *            ========							*
 *									*
 ************************************************************************/

#include <sxm_graphwx_expand.h>

char *prefix = ".";
SXMWxmaProduct product;
byte expanded[8 << 20];

/************************************************************************
 *									*
 *            Test the expand and extract libraries			*
 *            =====================================			*
 *									*
 *    The saved file product has the SXMWxmaHeader at the start		*
 *    Followed by the SXMWxmaRaster, if present				*
 *    Followed by one or more sections					*
 *									*
 ************************************************************************/

void decode(SXMWxmaProduct *this, int bl, char *path) {
    byte icf, ocf;
    byte b1, b2;
    ushort count;
    FILE *bin;
    SXMGraphwxSection sections[24];
    int ss, i;
    uint section, sno = 0, dl, rl;

    //  display product header

    printf("    Product %3d: (Raster %c)\n", this->header.id, this->header.type ? 'Y' : 'N');
    printf("    Issue: %d.  Valid: %d\n", this->header.issue, this->header.valid);
    printf("    MBR: [%f %f -- %f %f]\n", this->header.mbr.ll.lon, this->header.mbr.ll.lat, 
	   this->header.mbr.ur.lon, this->header.mbr.ur.lat);
 
    //  display raster header

    if  (this->header.type) {
	printf("        Raster: %d x %d\n", this->raster.ncols, this->raster.nrows);
	printf("        Pixel Depth %d.  %d planes\n", this->raster.depth, this->raster.planes);
	for (i = 0; i < this->raster.planes; i++)
	    printf("            [%d]: prec %u, offset %d\n", i, this->raster.prec[i], this->raster.off[i]); 
    }

    //  extract list of sections

    if(sxm_graphwx_extract_sections(this, sections, 24, &ss) != SXM_E_OK)
    {
        fprintf(stderr"**** Failed to extract sections\n");
        exit(1);
    }

    if  (ss > 24) {
	printf("****Warning: Product has %d sections\n", ss);
	ss = 24;
    }

    if ((bin = fopen(path, "wb")) == NULL) {
	fprintf(stderr, "%s\n", path);
	exit(1);
    }
    
    fwrite(&this->header, 1, sizeof(SXMWxmaHeader), bin);
    fwrite(&this->raster, 1, sizeof(SXMWxmaRaster), bin);

    count = ss;
    fwrite(&count, 1, 2, bin);

    for  (i = 0; i < ss; i++) {
	printf("    Section %d:  length %d, icf %d ocf %d\n", i, sections[i].length, sections[i].icf, sections[i].ocf);

	if  (sections[i].length > 0) {
	    if (sxm_graphwx_expand_section(this, &sections[i], expanded, &dl) != SXM_E_OK)
	    {
	        fprintf(stderr"**** Failed to expand section %d\n", i);
	    }
	    else
	    {
	        printf("        Expanded to %d bytes\n", dl);

	        //  write length followed by bytes
	        fwrite(&dl, 1, 4, bin);
	        if  (dl > 0)
	        fwrite(expanded, 1, dl, bin);
	    }
	} else {
	    dl = 0;
	    fwrite(&dl, 1, 4, bin);
	}
    }
    fclose(bin);
}

void load(char *fn) {
    FILE *in;
    char path[128];
    int bl;

    sxm_sprintf(path, "%s/%s", prefix, fn);
    if  ((in = fopen(path, "rb")) == NULL)
	return;
    bl = fread((byte *)&product, 1, sizeof(SXMWxmaProduct), in);
    fclose(in);

    printf("Decode %s\n", fn);
    sxm_sprintf(path, "%s/wxout/%s", prefix, fn);
    decode(&product, bl, path);
    printf("\n");
}

int main(int argc, char *argv[]) {
    ptr pdir;
    char *fn;

    sxm_sdk_start(NULL, NULL, puts);
    setbuf(stdout, NULL);
    load(argv[1]);
    return 0;
}
