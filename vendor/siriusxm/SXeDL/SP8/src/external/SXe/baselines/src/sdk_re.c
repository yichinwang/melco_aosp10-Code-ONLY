/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
* \file sxm_re.c
* \author Alexander Pylchagin
* \date 11/7/2017
* \brief Trivial R(egular) E(xpressions) Processor Implementation
*******************************************************************************/

#include <stdio.h>
#include <string.h>
#include <ctype.h>
#include "sdkfiles.h"
#include "sdk_re.h"

/** Helper structure for output creation */
typedef struct _sxm_regexp_output_bld_t {
    SXMRegExpOutput *pout; //!< Keeps the output under construction
    int stack[SXM_RE_MAX_SUBEXP + 1]; //!< Keep set of currently build sub-expr
    int level; //!< Current level of the stack
} SXMRegExpOutputBld;

static int mpattern(const SXMRegExp *pattern, size_t offset, const char* text, SXMRegExpOutputBld *bld);
static int mstar(const SXMRegExpItem *p, const SXMRegExp *pattern, size_t offset, const char *text, SXMRegExpOutputBld *bld);
static int mplus(const SXMRegExpItem *p, const SXMRegExp *pattern, size_t offset, const char *text, SXMRegExpOutputBld *bld);
static int mone(const SXMRegExpItem *p, const char *pc, SXMRegExpOutputBld *bld);
static int mrange(char c, const char *str);

/***************************************************************************//**
 * Function matches the pattern to the text
 * \param[in] pattern the pattern to do matching
 * \param[in] text the nil-terminated string for processing
 * \param[out] output matching result
 * \param[in] size pattern's size
 * \retval SXM_E_OK Matched
 * \retval SXM_E_INVAL Invalid symbols in the patterns
 * \retval SXM_E_FAULT NULL Argument
 ******************************************************************************/
int sxm_re_match(const char *pattern, size_t size, const char *text, SXMRegExpOutput *output) {
    int rc;
    SXMRegExp re;
    if ((pattern == NULL) || (text == NULL)) {
        rc = SXM_E_FAULT;
    }
    else {
        rc = sxm_re_compile(&re, pattern, size);
        if (rc == SXM_E_OK) {
            rc = sxm_re_matchp(&re, text, output);
        }
    }
    return rc;
}

/***************************************************************************//**
 * Function matches the pre-compiled patter to the text
 * \param[in] pRe the pre-compiled pattern to do matching (\ref sxm_re_compile)
 * \param[in] text the nil-terminated string for processing
 * \param[out] output matching result
 * \retval SXM_E_OK Matched
 * \retval SXM_E_INVAL Invalid symbols in the patterns
 * \retval SXM_E_NOENT Not found
 * \retval SXM_E_FAULT NULL Argument
 ******************************************************************************/
int sxm_re_matchp(const SXMRegExp *pRe, const char *text, SXMRegExpOutput *output) {
    int rc;
    int idx = -1;
    if ((pRe == NULL) || (text == NULL) || (output == NULL)) {
        rc = SXM_E_FAULT;
    }
    else {
        SXMRegExpOutputBld bld;

        memset(&bld, 0, sizeof(bld));
        memset(output, 0, sizeof(*output));

        bld.pout = output;
        bld.level = -1;

        if (pRe->items[0].type == SXM_RE_BEGIN) {
            if (mpattern(pRe, 1, text, &bld)) {
                rc = SXM_E_OK;
            }
            else {
                rc = SXM_E_NOENT;
            }
        }
        else {
            rc = SXM_E_NOENT;
            do {
                idx += 1;
                if (mpattern(pRe, 0, text, &bld)) {
                    rc = SXM_E_OK;
                    break;
                }
            } while (*text++ != '\0');
        }
    }
    return rc;
}

/***************************************************************************//**
 * Function compiled the expression based on the pattern
 * \param[out] pRe the compilation output
 * \param[in] pattern the pattern for compilation
 * \param[in] size the meaningful size of the \p pattern
 * \retval SXM_E_OK Matched
 * \retval SXM_E_INVAL Invalid argument
 * \retval SXM_E_FAULT NULL Argument
 ******************************************************************************/
int sxm_re_compile(SXMRegExp *pRe, const char *pattern, size_t size) {
    int rc;

    if ((pRe == NULL) || (pattern == NULL)) {
        rc = SXM_E_FAULT;
    }
    else if (size == 0) {
        rc = SXM_E_INVAL;
    }
    else {
        const char *ptr_itr;  /* index into pattern */
        SXMRegExpItem *itm_itr;  /* index into pre-compiled */

        /* make sure the reg-exp handler is ready */
        memset(pRe, 0, sizeof(*pRe));

        ptr_itr = pattern;
        itm_itr = &pRe->items[0];
        /* process each symbol from the input */
        while ((*ptr_itr != '\0') && (size > 0)) {
            switch (*ptr_itr) {
                case SXM_RE_BEGIN:
                case SXM_RE_END:
                case SXM_RE_DOT:
                case SXM_RE_STAR:
                case SXM_RE_PLUS:
                case SXM_RE_QUESTIONMARK:
                case SXM_RE_CHOICE:
                case SXM_RE_SUBEXP_BEGIN:
                case SXM_RE_SUBEXP_END: {
                    itm_itr->type = (SXMRegExpItemType)*ptr_itr;
                }
                break;

                /* process escape symbol */
                case '\\': {
                    if ((ptr_itr[1] == '\0') || (size < 1U)) {
                        rc = SXM_E_INVAL;
                        break;
                    }
                    /* skip it */
                    ++ptr_itr;
                    --size;
                    /* and check the special symbols if any */
                    switch (*ptr_itr) {
                        case SXM_RE_DIGIT:
                        case SXM_RE_NOT_DIGIT:
                        case SXM_RE_ALPHA:
                        case SXM_RE_NOT_ALPHA:
                        case SXM_RE_WHITESPACE:
                        case SXM_RE_NOT_WHITESPACE: {
                            itm_itr->type = (SXMRegExpItemType)*ptr_itr;
                        }
                        break;
                        default: {
                            itm_itr->type = SXM_RE_CHAR;
                            itm_itr->ctx.ch = *ptr_itr;
                        }
                        break;
                    }
                }
                break;

                /* Character range */
                case '[': {
                    /* Remember where the char-buffer starts. */
                    const size_t rangeStart = pRe->rangesUsed;

                    /* Look-ahead to determine if negated */
                    if (ptr_itr[1] == '^') {
                        itm_itr->type = SXM_RE_RANGE_INV;
                        --size;
                        ++ptr_itr; /* skip the symbol */
                    }  
                    else {
                        itm_itr->type = SXM_RE_RANGE;
                    }
                    ++ptr_itr; /* skip the [ or ^ depending of the type */

                    while ((*ptr_itr != ']') && (*ptr_itr != '\0') && (size > 0)) {
                        pRe->ranges[pRe->rangesUsed++] = *ptr_itr;
                        ++ptr_itr;
                    }
                    pRe->ranges[pRe->rangesUsed++] = '\0';
                    itm_itr->ctx.rng = &pRe->ranges[rangeStart];
                }
                break;
                default: {
                    itm_itr->type = SXM_RE_CHAR;
                    itm_itr->ctx.ch = *ptr_itr;
                }
                break;
            }
            ++itm_itr;
            ++ptr_itr;
            --size;
        }
        /* mark the end of the sequence */
        itm_itr->type = SXM_RE_UNUSED;
        pRe->size = (size_t)(itm_itr - &pRe->items[0]);
        rc = SXM_E_OK;
    }

    return rc;
}

/***************************************************************************//**
 * This function generates output based on the pattern substituting sub-expression
 * markers by corresponded data taken from the previously performed matching
 * procedure.
 * \param[in] pattern the output generation pattern
 * \param[in] psize patter size
 * \param[out] out the output buffer
 * \param[in] size the size of the \p out
 * \param[in] reout the substitution provider
 * \retval SXM_E_OK All done
 * \retval SXM_E_INVAL Invalid arguments
 * \retval SXM_E_NOMEM The buffer too small
 * \retval SXM_E_FAULT NULL Argument
 ******************************************************************************/
int sxm_re_subst(const char *pattern, size_t psize, char *out, size_t size, const SXMRegExpOutput *reout) {
    int rc;
    if ((pattern == NULL) || (out == NULL) || (reout == NULL)) {
        rc = SXM_E_FAULT;
    }
    else if ((size == 0U) || (psize == 0)) {
        rc = SXM_E_INVAL;
    }
    else if (size == 1U) {
        *out = '\0';
        rc = SXM_E_NOMEM;
    }
    else {
        const char *ppat = pattern;
        const char *eppat = pattern + psize;
        rc = SXM_E_OK;
        /* adjust size to let us put the trailing nil */
        --size;
        while (size > 0) {
            const char *pfmt = strchr(ppat, '\\');
            size_t ppat_raw_size;
            if (pfmt > eppat) {
                pfmt = NULL;
            }
            if (pfmt == NULL) {
                const size_t pat_rem = (size_t)(eppat - ppat);
                const size_t to_write = ((size > pat_rem) ? pat_rem : size);
                /* no more formatters, copy as-is assuming that the out has
                 * reserved space for the nil and we can give the chance to the
                 * strncpy() function to put it
                 */
                memcpy(out, ppat, to_write);
                out[to_write] = '\0';
                break;
            }
            ppat_raw_size = (size_t)(pfmt - ppat);
            /* put raw data to the output from the pattern */
            if (ppat_raw_size > 0) {
                const size_t to_write = ((size > ppat_raw_size) ? ppat_raw_size : size);
                memcpy(out, ppat, to_write);
                out += to_write;
                size -= to_write;
            }
            /* skip the slash */
            ++pfmt;
            if (*pfmt == '\\') {
                /* add slash since it was the escaped one */
                *out++ = '\\';
                --size;
            }
            else if (isdigit(*pfmt) != 0) {
                const size_t idx = (size_t)(*pfmt - '0');
                const SXMRegExpSub *psub = &reout->subs[idx];
                if (idx >= reout->count) {
                    /* index outside the array */
                    rc = SXM_E_INVAL;
                    break;
                }
                if (psub->pstart != NULL) {
                    const size_t to_write = ((size > psub->size) ? psub->size : size);
                    /* put the section to the output */
                    memcpy(out, psub->pstart, to_write);
                    out += to_write;
                    size -= to_write;
                }
            }
            else {
                /* unexpected format detected */
                rc = SXM_E_INVAL;
                break;
            }
            /* move searching point to the next after the formatter */
            ppat = pfmt + 1;
        }
    }
    return rc;
}

/***************************************************************************//**
 * Checks that the passed value is alphabetical symbol, digit or underscore
 ******************************************************************************/
static int isalphanum(char c) {
    return ((c == '_') || isalnum(c));
}

/***************************************************************************//**
 * Checks that the passed value represents one of the pre-defined symbol classes
 ******************************************************************************/
static int isclass(char c) {
    int rc;
    switch (c) {
        case SXM_RE_DIGIT:
        case SXM_RE_NOT_DIGIT:
        case SXM_RE_ALPHA:
        case SXM_RE_NOT_ALPHA:
        case SXM_RE_WHITESPACE:
        case SXM_RE_NOT_WHITESPACE: {
            rc = !0;
        }
        break;
        default: {
            rc = 0;
        }
        break;
    }
    return rc;
}

/***************************************************************************//**
 * Matches value by the range
 ******************************************************************************/
static int mrange(char c, const char *str) {
    return (c != '-') && (str[0] != '-') && (str[1] == '-') &&
           (str[2] != '\0') && (c >= str[0]) && (c <= str[2]);
}

/***************************************************************************//**
 * Matches value by the class
 ******************************************************************************/
static int mclass(char c, const char *str) {
    int rc;
    switch (str[0]) {
        case SXM_RE_DIGIT: {
            rc = (isdigit(c) != 0);
        }
        break;
        case SXM_RE_NOT_DIGIT: {
            rc = (isdigit(c) == 0);
        }
        break;
        case SXM_RE_ALPHA: {
            rc = (isalphanum(c) != 0);
        }
        break;
        case SXM_RE_NOT_ALPHA: {
            rc = (isalphanum(c) == 0);
        }
        break;
        case SXM_RE_WHITESPACE: {
            rc = (isspace(c) != 0);
        }
        break;
        case SXM_RE_NOT_WHITESPACE: {
            rc = (isspace(c) == 0);
        }
        break;
        default: {
            rc = (c == *str);
        }
        break;
    }
    return rc;
}

/***************************************************************************//**
 * Matches value by the range
 ******************************************************************************/
static int mrange2(char c, const char *str) {
    int rc = 0;
    do {
        if (mrange(c, str)) {
            rc = !0;
            break;
        }
        if (*str == '\\') {
            str += 1;
            if (mclass(c, str) || ((c == *str) && !isclass(c))) {
                rc = !0;
                break;
            }
        }
        else if (c == *str) {
            if (c == '-') {
                rc = ((str[-1] == '\0') || (str[1] == '\0'));
            }
            else {
                rc = !0;
            }
            break;
        }
    } while (*str++ != '\0');

    return rc;
}

/***************************************************************************//**
 * Matches one by the single statement
 ******************************************************************************/
static int mone(const SXMRegExpItem *itm, const char *pc, SXMRegExpOutputBld *bld) {
    int rc;
    const char c = *pc;
    switch (itm->type) {
        case SXM_RE_DOT: { 
            rc = !0;
        }
        break;
        case SXM_RE_RANGE: {
            rc = mrange2(c, itm->ctx.rng);
        }
        break;
        case SXM_RE_RANGE_INV: {
            return !mrange2(c, itm->ctx.rng);
        }
        break;
        case SXM_RE_DIGIT: {
            rc = (isdigit(c) != 0);
        }
        break;
        case SXM_RE_NOT_DIGIT: {
            rc = (isdigit(c) == 0);
        }
        break;
        case SXM_RE_ALPHA: {
            rc = (isalphanum(c) != 0);
        }
        break;
        case SXM_RE_NOT_ALPHA: {
            rc = (isalphanum(c) == 0);
        }
        break;
        case SXM_RE_WHITESPACE: {
            rc = (isspace(c) != 0);
        }
        break;
        case SXM_RE_NOT_WHITESPACE: {
            rc = (isspace(c) == 0);
        }
        break;
        case SXM_RE_SUBEXP_BEGIN: {
            SXMRegExpSub *psub;
            bld->level++;
            bld->stack[bld->level] = (int)bld->pout->count;
            psub = &bld->pout->subs[bld->pout->count++];
            psub->pstart = pc;
            psub->size = 0U;
            rc = !0;
        }
        break;
        case SXM_RE_SUBEXP_END: {
            if (bld->level >= 0) {
                SXMRegExpSub *psub = &bld->pout->subs[bld->stack[bld->level--]];
                psub->size = (size_t)(pc - psub->pstart + 1);
            }
            rc = !0;
        }
        break;
        default: {
            rc = (itm->ctx.ch == c);
        }
        break;
    }
    return rc;
}

/***************************************************************************//**
 * Matches by the star [0..*]
 ******************************************************************************/
static int mstar(const SXMRegExpItem *p, const SXMRegExp *pRe, size_t offset,
                 const char *text, SXMRegExpOutputBld *bld)
{
    int rc;
    do {
        rc = mpattern(pRe, offset, text, bld);
    } while ((rc == 0) && (*text != '\0') && mone(p, text++, bld));
    return rc;
}

/***************************************************************************//**
 * Matches by the star [1..*]
 ******************************************************************************/
static int mplus(const SXMRegExpItem *p, const SXMRegExp *pRe, size_t offset,
                 const char *text, SXMRegExpOutputBld *bld)
{
    int rc = 0;
    while ((rc == 0) && (text[0] != '\0') && mone(p, text++, bld)) {
        rc = mpattern(pRe, offset, text, bld);
    }
    return rc;
}

/***************************************************************************//**
 * Matches by pattern
 ******************************************************************************/
static int mpattern(const SXMRegExp *pRe, size_t offset, const char *text, SXMRegExpOutputBld *bld) {
    int rc = 0;
    do {
        if ((pRe->items[offset].type == SXM_RE_UNUSED) ||
            (pRe->items[offset + 1].type == SXM_RE_QUESTIONMARK)) {
            rc = !0;
            break;
        }
        if (pRe->items[offset + 1].type == SXM_RE_STAR) {
            rc = mstar(&pRe->items[offset], pRe, offset + 2, text, bld);
            break;
        }
        if (pRe->items[offset + 1].type == SXM_RE_PLUS) {
            rc = mplus(&pRe->items[offset], pRe, offset + 2, text, bld);
            break;
        }
        if ((pRe->items[offset].type == SXM_RE_END) &&
            (pRe->items[offset + 1].type == SXM_RE_UNUSED)) {
            rc = (*text == '\0');
            break;
        }
        if (pRe->items[offset + 1].type == SXM_RE_CHOICE) {
            rc = (mpattern(pRe, offset, text, bld) || mpattern(pRe, offset + 2, text, bld));
            break;
        }
    } while ((*text != '\0') && mone(&pRe->items[offset++], text++, bld));
    return rc;
}
