/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/************************************************************************
 *                                                                      *
 *            STRING.C                                                  *
 *            ========                                                  *
 *                                                                      *
 ************************************************************************/

#include <ctype.h>
#include "sdkfiles.h"

//  split the string into tokens using 'sep' as the separator.
//  return the first 'max' entries into the output array
//  and return the total number of tokens as the return value
//  Note this this destroys the input string

uint strsplit(char *input,
             char sep,
             const char * output[],
             uint max) {
    uint ix = 0U;

    output[ix++] = input;
    while (*input) {
        if (*input == sep) {
            *input++ = '\0';
            if (ix < max) {
                output[ix] = input;
            }
            ++ix;
        }
        else {
            ++input;
        }
    }

    return ix;
}

int strncmp_lowercase(const char *pStr1, const char *pStr2, size_t len) {

    /* Case-independent comparison */
    while (len > 0) {
        if (('\0' == *pStr1) || ('\0' == *pStr2)) {
            break;
        }

        if (tolower(*(pStr1++)) != tolower(*(pStr2++))) {
            break;
        }

        --len;
    }

    return (int)len;
}

const char * strstr_lowercase(const char *pStr1, const char *pStr2) {

    size_t str1Len = strlen(pStr1);
    const size_t str2Len = strlen(pStr2);

    while (str1Len >= str2Len) {
        if (0 == strncmp_lowercase(pStr1, pStr2, str2Len)) {
            return pStr1;
        }
        pStr1++;
        --str1Len;
    }

    return NULL;
}

fix strtofix(const char *inp) {
    uint i = 0, f = 0;
    uint dp = 1;
    int sign = 1;
    const char *c = inp;

    /* sign */
    if (*c == '-') {
        ++c;
        sign = -1;
    }

    /* integer part */
    while (isdigit(*c)) {
        i = i * 10 + (uint)(*c++ - '0');
    }

    /* fraction */
    if (*c == '.') {
        ++c;
        while (isdigit(*c)) {
            f = f * 10U + (uint)(*c++ - '0');
            dp *= 10U;
            if (dp == 100000U) {
                break;
            }
        }
    }

    return sign * (int)((i << 15) + ((f << 15) / dp));
}
