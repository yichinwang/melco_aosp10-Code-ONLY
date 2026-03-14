/************************************************************************
 *									*
 *            CLIRFD.C							*
 *            ========							*
 *									*
 *    Debugging RFD Data						*
 *									*
 ************************************************************************/
#include <sxm_build.h>
#if SXM_USE_RFD
#include <util/sxm_file_internal.h>
#include <util/sxm_cfile.h>
#include <sxm_sdk_cli.h>

 /****************************************************** 
  * THESE TYPEDEFS AND DEFINITIONS ARE COPY-PASTED FROM 
  *                     sxm_rfd.c 
  *    NEED TO BE KEPT IN SYNC FOR PROPER PARSING
  ******************************************************/
 /* Defines possible RFD Slot states */
typedef enum {
    RFD_SLOT_INITIAL = 0,
    RFD_SLOT_COLLECTED,
    RFD_SLOT_ASSEMBLED,
    RFD_SLOT_MAX_STATES
} RFD_SLOT_STATE;

/** A 'slot' is stored on disk in the slot file */
typedef struct
{
    uint crc;               //!< CRC of the slot
    char module[16];        //!< module that owns the slot
    SXMRfdMetadata meta;    //!< metadata for that file or fragment
    RFD_SLOT_STATE state;   //!< state of the reassembly
    int frag;               //!< index into the SXMRfdMetadata fragment array
    int nblks;              //!< number of blocks in file
} RfdSlot;

/** Number of slots in the slot store */
#define RFD_SLOTS            24
/** Number of supported RFD algorithms */
#define RFD_ALGORITHMS_MAX   3
/** Number of compression types */
#define RFD_COMPRESSIONS_MAX 2

extern int sxm_rfd_extract_permil_complete(uint);

/****************************************************************************/

static union {
    SXMSector sect;
    RfdSlot slot;
} s;

static Value *help_command(CliParserDesc, int);

static Value *rfd_list_command(CliParserDesc parserDesc, int si) {
    const char rfd_states[RFD_SLOT_MAX_STATES][11] = {
        "COLLECTING",
        "ASSEMBLING",
        "PROCESSING"
    };
    const char rfd_alg[RFD_ALGORITHMS_MAX][7] = {
        "Simple",
        "ECC1",
        "ECC2"
    };
    const char rfd_comp[RFD_COMPRESSIONS_MAX][6] = {
        "Plain",
        "GZIP"
    };

    SXM_FILE *slotfile = NULL;
    uint i;
    int progress, verbose = 0;
    SXMTime lifetime;

    const char *opt = cli_parser_get_string(parserDesc, si);

    if (opt && strequ(opt, "/v")) {
        verbose = 1;
    }

    if ((slotfile = sxm_file_open('T', "rfd", "slots", "rb")) == NULL) {
        cli_sdk_error("sxm_cfile_open(rfd, slots)", SXM_E_ERROR);
        CLI_RET_ERROR(SXM_E_ERROR);
    }

    for (i = 0; i < RFD_SLOTS; i++) {

        if (1 != sxm_fread(&s, sizeof(s), 1, slotfile)) {
            cli_sdk_error("Error reading RFD slots file", SXM_E_CORRUPT);
            sxm_fclose(slotfile);
            CLI_RET_ERROR(SXM_E_CORRUPT);
        }

        /* extract the progress info (might not be available) */
        progress = sxm_rfd_extract_permil_complete(i);

        if (verbose) {
            if (s.slot.module[0] == '\0') {
                cli_printf("================ SLOT %2d of %2d ( free       ) =========================",
                    i + 1, RFD_SLOTS);
            }
            else {
                sxm_time_decode((SXMTime_t)((s.slot.meta.lifetime * 86400U) + 1230768000U), &lifetime);
                cli_printf("================ SLOT %2d of %2d ( %-10s ) =========================",
                    i + 1, RFD_SLOTS, s.slot.module);
                cli_printf("File:             %s",
                    s.slot.meta.name);
                if (progress >= 0)
                {
                    cli_printf("Collection state: %s (%0.2f %%)",
                        rfd_states[s.slot.state % CLI_ARRAY_SIZE(rfd_states)],
                        progress / 10.0);
                }
                else
                {
                    cli_printf("Collection state: %s (? ? ?)",
                        rfd_states[s.slot.state % CLI_ARRAY_SIZE(rfd_states)]);
                }
                cli_printf("File ID:          %d (frag %d out of %d)",
                    s.slot.meta.fragment[s.slot.frag % (int)CLI_ARRAY_SIZE(s.slot.meta.fragment)].id,
                    s.slot.frag + 1, s.slot.meta.nfrags);
                cli_printf("Block size:       %d",
                    s.slot.meta.fragment[s.slot.frag % (int)CLI_ARRAY_SIZE(s.slot.meta.fragment)].blksize);
                cli_printf("Blocks count:     %d",
                    s.slot.nblks);
                cli_printf("Fragment size:    %d",
                    s.slot.meta.fragment[s.slot.frag % (int)CLI_ARRAY_SIZE(s.slot.meta.fragment)].fragsize);
                cli_printf("Total size:       %d",
                    s.slot.meta.size);
                cli_printf("Encoding:         %s",
                    rfd_alg[s.slot.meta.alg % CLI_ARRAY_SIZE(rfd_alg)]);
                cli_printf("Compression:      %s",
                    rfd_comp[s.slot.meta.comp % CLI_ARRAY_SIZE(rfd_comp)]);
                cli_printf("Lifetime:         %02d/%02d/%04d",
                    lifetime.mon, lifetime.day, lifetime.year);
                cli_printf("Carousel ID:      %d",
                    s.slot.meta.carid);
                if (s.slot.meta.dmi != 0) {
                    cli_printf("DMI:              %d",
                        s.slot.meta.dmi);
                }
            }
        }
        else {
            if (s.slot.module[0]) {
                sxm_time_decode((SXMTime_t)((s.slot.meta.lifetime * 86400U) + 1230768000U), &lifetime);

                cli_printf("-----------------------------------");
                if (progress >= 0)
                {
                    cli_printf("[%02d] (%s) File: %s, Collection state: %s (%0.2f %%), Blocks count:%d", i,
                        s.slot.module, s.slot.meta.name,
                        rfd_states[s.slot.state % CLI_ARRAY_SIZE(rfd_states)],
                        progress / 10.0,  s.slot.nblks);
                }
                else
                {
                    cli_printf("[%02d] (%s) File: %s, Collection state: %s (? ? ?), Blocks count:%d", i,
                        s.slot.module, s.slot.meta.name,
                        rfd_states[s.slot.state % CLI_ARRAY_SIZE(rfd_states)],
                        s.slot.nblks);
                }

                cli_printf("    File ID: %d, Lifetime: %02d/%02d/%04d, Fragment size: %d, Total size: %d",
                    s.slot.meta.fragment[s.slot.frag % (int)CLI_ARRAY_SIZE(s.slot.meta.fragment)].id,
                    lifetime.mon, lifetime.day, lifetime.year,
                    s.slot.meta.fragment[s.slot.frag % (int)CLI_ARRAY_SIZE(s.slot.meta.fragment)].fragsize,
                    s.slot.meta.size);
            }
        }
    }
    sxm_fclose(slotfile);

    CLI_RET_INT(0);
}

static Prefix commands[] = {
    {"list", rfd_list_command, "[/v]   List RFD slots in short (no parameters) of verbose (/v) form"},
    {"help", help_command,     "       Print this text"},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    CLI_RET_INT(0);
}

Value *cli_rfd_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "rfd", si, commands);
}

#endif
