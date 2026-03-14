/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * \file sxm_hal_parser.c
 * \author Alexander Pylchagin
 * \date 7/1/2018
 *
 * Simple port parser for the HAL implementation.
 *
 * This parser support the sequence of pairs <key>=<value> divided by comma. In the
 * case where the value is not provided the only key can be returned.
 *
 ******************************************************************************/

#include <stdlib.h>
#include <string.h>
#include <stdio.h>
#include "sxm_hal_parser.h"

enum {
    PARSER_EOL = '\0', //!< End-Of-Line
    PARSER_PAIR_DELIMITER = ',', //!< Key-Value separator
    PARSER_VALUE_DELIMITER = '=', //!< Key from value separator
};

/** Helper macro to store the string into the buffer */
#define parser_store(_dst, _src, _len) \
    memcpy((_dst), (_src), (_len)); \
    (_dst)[(_len)] = PARSER_EOL;

/** Skips a single char */
#define parser_skip(_inst) \
    (++(_inst)->current)

/** Returns value of the curr char */
#define parser_curr(_inst) \
    (*((_inst)->current))

/** Initializes the parser
 * \param[in] inst the parser's instance
 * \param[in] str the nil-terminated string to parse
 */
void parser_init(SXeHALArgParser *inst, const char *str) {
    memset(inst, 0, sizeof(*inst));
    inst->origin = str;
    inst->current = str;
    return;
}

/** Reads the next key-value pair
 * \param[in] inst the parser's instance
 * \retval PRC_OK Yet another key-value pair has been read
 * \retval PRC_EINVAL Invalid input data
 * \retval PRC_ENOENT No key provided, e.g. '=value'
 */
ParserResultCode parser_read(SXeHALArgParser *inst) {
    int cont = 1;
    ParserResultCode rc = PRC_OK;
    const char *key_s = inst->current;
    const char *value_s = NULL;
    memset(&inst->key[0], 0, sizeof(inst->key));
    memset(&inst->value[0], 0, sizeof(inst->value));
    while (cont != 0) {
        switch (parser_curr(inst)) {
            case PARSER_EOL:
            case PARSER_PAIR_DELIMITER: {
                if (value_s == NULL) {
                    /* there is no value, just store the key */
                    const size_t len = (size_t)(inst->current - key_s);
                    if (len >= sizeof(inst->key)) {
                        rc = PRC_EINVAL;
                    }
                    else if (inst->current == key_s) {
                        rc = PRC_ENOENT;
                    }
                    else {
                        parser_store(&inst->key[0], key_s, len);
                        if (len < sizeof(inst->value)) {
                            /* make a copy into the value field
                             * to let us to use the same function
                             * for the value in the case if the
                             * only one element is found, i.e. no pairs
                             */
                            parser_store(&inst->value[0], key_s, len);
                        }
                    }
                }
                else {
                    /* value exists */
                    const size_t len = (size_t)(inst->current - value_s);
                    if (len >= sizeof(inst->value)) {
                        rc = PRC_EINVAL;
                    }
                    else if (len != 0) {
                        parser_store(&inst->value[0], value_s, len);
                    }
                }
                if (parser_curr(inst) != PARSER_EOL) {
                    parser_skip(inst); /* skip it */
                }
                cont = 0; /* done */
            }
            break;
            case PARSER_VALUE_DELIMITER: {
                const size_t len = (size_t)(inst->current - key_s);
                if (len >= sizeof(inst->key)) {
                    rc = PRC_EINVAL;
                    cont = 0;
                }
                else {
                    parser_store(&inst->key[0], key_s, len);
                    parser_skip(inst); /* skip it */
                    value_s = inst->current; /* keep as value */
                }
            }
            break;
            default: {
                parser_skip(inst); /* skip it */
            }
            break;
        }
    }
    return rc;
}

/** Return the key of the last read pair
 * \param[in] inst the parser's instance
 * \return valid nil-terminated string, or \p NULL in the case if some errors
 *         happened.
 */
const char* parser_get_key(const SXeHALArgParser *inst) {
    if (inst->key[0] != PARSER_EOL) {
        return &inst->key[0];
    }
    return NULL;
}

/** Gets current value converted to integer
 * \param[in] inst the parser's instance
 * \param[in] def the default value to be returned in the case of any error
 * \param[in] base numeric conversion base
 * \return real value or \p def in the case of error
 */
int parser_get_int(const SXeHALArgParser *inst, int def, int base) {
    if (inst->value[0] != PARSER_EOL) {
        char *endptr = NULL;
        const long int val = strtol(&inst->value[0], &endptr, 10);
        if (!((val == 0L) && (&inst->value[0] == endptr))) {
            return (int)val;
        }
    }
    return def;
}

/** Gets current value as a row string.
 * \param[in] inst the parser's instance
 * \param[in] def the default value to be returned in the case of any error
 * \return real value or \p def in the case of error
 */
const char * parser_get_str(const SXeHALArgParser *inst, const char *def) {
    if (inst->value[0] != PARSER_EOL) {
        return &inst->value[0];
    }
    return def;
}
