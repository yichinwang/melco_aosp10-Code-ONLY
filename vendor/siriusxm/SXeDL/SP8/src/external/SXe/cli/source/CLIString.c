/************************************************************************
 *									*
 *            STRING							*
 *            ======							*
  *									*
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
*									*
 *    Just some useful string functions					*
 *									*
 ************************************************************************/

#include <stdio.h>
#include "sxm_sdk_cli.h"

char *cli_strskipover(char *in, char *chars) {
    while (*in && (strchr(chars, *in) != NULL))
        in++;
    return in;
}

int cli_strstarts(const char *in, const char *what) {
    size_t l1 = strlen(in);
    size_t l2 = strlen(what);
    return ((l1 >= l2) && strncmp(in, what, l2) == 0);
}

char *cli_strtrim(char *buffer) {
    size_t len;
    char *start = buffer;

    len = strlen(buffer);
    while (len > 0 && (buffer[len-1] <= ' '))
        buffer[--len] = '\0';
    // according to java " ", "\t", "\n", "\f", "\r" are whitespace
    return cli_strskipover(start, " \t\n\f\r");
}

