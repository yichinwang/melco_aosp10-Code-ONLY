/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
*
* \file sxm_version.c
* \author Leslie French
* \date 8/20/2013
*
* Implementation version provider
*******************************************************************************/

#include <sxm_version.h>
#include <sxm_common.h>

/** Keeps current SXe version data */
static const SXMSxeVerNum gSxeVersion =
{
    SXE_SW_VER_MAJOR,
    SXE_SW_VER_MINOR,
    SXE_SW_VER_INC,
    SXE_SW_VER_MONTH,
    SXE_SW_VER_DAY,
    SXE_SW_VER_YEAR
};

/** \name Special macro to wrap up flags values for the fingerprint
 * @{ */
#define PRIMITIVE_CAT(a, ...) a ## __VA_ARGS__
#define IIF(c) PRIMITIVE_CAT(IIF_, c)
#define IIF_0(t, ...) __VA_ARGS__
#define IIF_1(t, ...) t
/** @} */

/** This is a auto generated fingerprint
 * # Unique definitions:
 * \code
cat sxm_build.h | dos2unix | grep -e "\#[ \t]*define" | \
sed -e 's;^[ ]*#[ ]*define[ ]*;;' \
    -e 's;//.*$;;' \
    -e 's;[ \t]*$;;g' \
    -e 's;^[A-Z0-9_]\+[ \t]\+[^01]\+$;;' \
    -e 's;[()];;g' -e 's;[ \t]\+; ;g' | \
grep -e " [01]"'$' | sed -e 's; [01];;' | \
awk '!x[$0]++' > /tmp/sxm_build.h.1
 * \endcode
 * # Create the script to generate what we need
 * \code
 * cat /tmp/sxm_build.h.1  | grep SXM_USE_ | sort > /tmp/sxm_build.h.2
 * cat /tmp/sxm_build.h.1  | grep -v SXM_USE_ | sort >> /tmp/sxm_build.h.2
 * for line in $(cat /tmp/sxm_build.h.2|grep -v 'SXM_STACK_SIZE_DEFAULT'); do echo "IIF($line)(\"$(echo $line|sed -e 's;SXM_USE_;;' -e 's;SXM_;;' -e 's;_;;g'):\")"; done > /tmp/sxm_build.h.3
 * \endcode
 * # Pass thru some known patterns to shrink the overall size.
 *   Pay attention, that all underscores are removed on the previous step
 * \code
cat /tmp/sxm_build.h.3 | \
sed \
    -e 's;"WXALERTS:";"ALR:";' \
    -e 's;"APOGEE:";"APG:";' \
    -e 's;"APOGEEFULL:";"APG+:";' \
    -e 's;"CANFUEL:";"CFL:";' \
    -e 's;"FILEPATHHEAPALLOCATION:";"FPHP:";' \
    -e 's;"FIX:";"MX:","MF:";' \
    -e 's;"FLASHPAD:";"FPD:";' \
    -e 's;"FUEL:";"FL:";' \
    -e 's;"GEN8:";"G8:","G7:";' \
    -e 's;"HQCCLOGO:";"HQCC:";' \
    -e 's;"HQCCLOGOSATONLYCHANNELSNOIP:";"HQCCNIP:";' \
    -e 's;"HQGRAPHICSENABLED:";"HQEN:";' \
    -e 's;"HQLOGOCONFIG;"HQLC;' \
    -e 's;"HQPIX:";"HQP:";' \
    -e 's;"HQSPORTSLOGO:";"HQSL:";' \
    -e 's;"MOVIES:";"MOV:";' \
    -e 's;"NVMEXTCHTABLE:";"EXNVM:";' \
    -e 's;"PARKING:";"PRK:";' \
    -e 's;"PHONETICS:";"PHO:";' \
    -e 's;"PIX;"PX;' \
    -e 's;"PXBUFFCNTENABLED:";"PXBCNTE:";' \
    -e 's;"SDKFILES:";"SDF:";' \
    -e 's;"SPORTS:";"SP:";' \
    -e 's;"STOCKS:";"ST:";' \
    -e 's;"SUBNOTIFICATION:";"SBN:";' \
    -e 's;"WBMDEXTIP:";"WBIP:";' \
    -e 's;"WIDEBAND:";"WBND:";' \
    -e 's;"WX;";' \
 * \endcode
 * # Copy and paste result as the value of gSxeFingerPrint and fix compilation issue
 *   by removing () around values and wrapping by ifndef-endif secion where
 *   its needed.
 * # Add whatever needs to be in that list
 */
static const char gSxeFingerPrint[] =
/* This is a manual section */

/* This is a generated section [START] */
IIF(SXM_USE_APOGEE)("APG:")
IIF(SXM_USE_APOGEE_FULL)("APG+:")
IIF(SXM_USE_CANFUEL)("CFL:")
IIF(SXM_USE_EPG)("EPG:")
IIF(SXM_USE_EV)("EV:")
IIF(SXM_USE_FCADS8)("FCADS8:")
IIF(SXM_USE_FISHMAP)("FISHMAP:")
IIF(SXM_USE_FIX)("MX:", "MF:")
IIF(SXM_USE_FLASHPAD)("FPD:")
IIF(SXM_USE_FUEL)("FL:")
IIF(SXM_USE_FWU)("FWU:")
IIF(SXM_USE_FWU8)("FWU8:")
IIF(SXM_USE_GD)("GD:")
IIF(SXM_USE_GEN8)("G8:", "G7:")
IIF(SXM_USE_HQCCLOGO)("HQCC:")
#ifdef SXM_USE_HQCCLOGO_SAT_ONLY_CHANNELS_NO_IP
IIF(SXM_USE_HQCCLOGO_SAT_ONLY_CHANNELS_NO_IP)("HQCCNIP:")
#endif
IIF(SXM_USE_HQPIX)("HQP:")
IIF(SXM_USE_HQ_SPORTSLOGO)("HQSL:")
IIF(SXM_USE_IGS)("IGS:")
IIF(SXM_USE_IVSM)("IVSM:")
IIF(SXM_USE_MOVIES)("MOV:")
IIF(SXM_USE_NVM_EXT_CH_TABLE)("EXNVM:")
IIF(SXM_USE_PARKING)("PRK:")
IIF(SXM_USE_PHONETICS)("PHO:")
IIF(SXM_USE_PIX)("PX:")
IIF(SXM_USE_PROMO)("PROMO:")
IIF(SXM_USE_RFD)("RFD:")
IIF(SXM_USE_SAFETY)("SAFETY:")
IIF(SXM_USE_SDKFILES)("SDF:")
IIF(SXM_USE_SMCU8)("SMCU8:")
IIF(SXM_USE_SPORTS)("SP:")
IIF(SXM_USE_STOCKS)("ST:")
IIF(SXM_USE_SUBNOTIFICATION)("SBN:")
IIF(SXM_USE_SXI)("SXI:")
IIF(SXM_USE_TRAFFIC)("TRAFFIC:")
IIF(SXM_USE_V2V)("V2V:")
IIF(SXM_USE_WBMD)("WBMD:")
IIF(SXM_USE_WBMD_EXT_IP)("WBIP:")
IIF(SXM_USE_WIDEBAND)("WBND:")
IIF(SXM_USE_WXAGW)("AGW:")
IIF(SXM_USE_WXALERTS)("ALR:")
IIF(SXM_USE_WXMA)("MA:")
IIF(SXM_USE_WXTAB)("TAB:")
IIF(HQLOGO_CONFIG_1)("HQLC1:")
IIF(HQLOGO_CONFIG_2)("HQLC2:")
IIF(HQLOGO_CONFIG_3)("HQLC3:")
IIF(HQLOGO_CONFIG_4)("HQLC4:")
IIF(SXM_FILE_PATH_HEAP_ALLOCATION)("FPHP:")
IIF(SXM_HQ_GRAPHICS_ENABLED)("HQEN:")
IIF(SXM_PIX_BF)("PXBF:")
IIF(SXM_PIX_BUFF_CNT_ENABLED)("PXBCNTE:")
IIF(SXM_PIX_CD_A)("PXCDA:")
IIF(SXM_PIX_CD_B)("PXCDB:")
IIF(SXM_PIX_RT_A)("PXRTA:")
IIF(SXM_PIX_RT_B)("PXRTB:")
IIF(SXM_PIX_RT_C)("PXRTC:")
IIF(SXM_PIX_SD_A)("PXSDA:")
IIF(SXM_PIX_SD_B)("PXSDB:")
/* This is a generated section [END] */
;

/*****************************************************************************//**
 * Queries the version of the SXe SDK.
 *
 * The SXe SDK maintains an internal version number which can be retrieved and
 * presented to the user or developer (possibly through a hidden engineering or
 * debug screen).
 *
 * \param[out] sxe_ver_num_ptr a pointer to the structure into which the current
 *                             version info should be copied.
 *
 * \retval SXM_E_OK    the version query completed successfully.
 * \retval SXM_E_FAULT \p sxe_ver_num_ptr was NULL
 *
 * \see SXMSxeVerNum
 *
 ********************************************************************************/
int sxm_sdk_get_version(SXMSxeVerNum *sxe_ver_num_ptr) {

    SXMResultCode rc;

    /* Is the input pointer valid ? */
    if (sxe_ver_num_ptr == NULL) {
        /* not a valid pointer */
        rc = SXM_E_FAULT;
    } else {
        /* return the version number */
        *sxe_ver_num_ptr = gSxeVersion;
        rc = SXM_E_OK;
    }

    return rc;
}

/*****************************************************************************//**
 * Queries the fingerprint of the SXe SDK.
 *
 * The SXe SDK maintains an internal fingerprint which can be retrieved and
 * presented to the user or developer (possibly through a hidden engineering or
 * debug screen).
 * \return the nil-terminated string
 ********************************************************************************/
const char * sxm_sdk_get_fingerprint(void) {
    return &gSxeFingerPrint[0];
}
