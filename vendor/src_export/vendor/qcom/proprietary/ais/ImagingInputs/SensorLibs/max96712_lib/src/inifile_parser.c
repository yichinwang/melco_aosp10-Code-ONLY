/**
 * @file inifile_parser.c
 *
 * Copyright (c) 2019 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 */
#include <stdio.h>
#include <ctype.h>
#include <string.h>

/* INI file parser header file                                                */
#include "inifile_parser.h"

/**
*******************************************************************************
*  @fn                  rem_whitespaces_right
*
*  @brief               removes whitespaces on the right side of the string
*******************************************************************************
*/
static char* rem_whitespaces_right(char* str)
{
    char* tmp;

    tmp = str + strlen(str);
    while (tmp > str && isspace((unsigned char)(*--tmp)))
    {
        *tmp = '\0';
    }
    return str;
}

/**
*******************************************************************************
*  @fn                  rem_whitespaces_left
*
*  @brief               removes whilespaces on the left side of the string
*******************************************************************************
*/
static char* rem_whitespaces_left(const char* str)
{
    while (*str && isspace((unsigned char)(*str)))
    {
        str++;
    }
    return (char*)str;
}

/**
*******************************************************************************
*  @fn                  rem_whitespaces_left_then_right
*
*  @brief               remove whitespaces on the left side of the string then remove
*                       whitespaces on the right side of the string
*
*******************************************************************************
*/
static char* rem_whitespaces_left_then_right(char* str)
{
    char* tmp;

    while (*str && isspace((unsigned char)(*str)))
    {
        str++;
    }

    tmp = str + strlen(str);
    while (tmp > str && isspace((unsigned char)(*--tmp)))
    {
        *tmp = '\0';
    }
    return str;
}

/**
*******************************************************************************
*  @fn                  rem_whitespaces_right_then_left
*
*  @brief               remove whitespaces on the right side of the string then remove
*                           whitespaces on the left side of the string
*******************************************************************************
*/
static char* rem_whitespaces_right_then_left(char* str)
{
    char* tmp;
    tmp = str + strlen(str);
    while (tmp > str && isspace((unsigned char)(*--tmp)))
    {
        *tmp = '\0';
    }

    while (*str && isspace((unsigned char)(*str)))
    {
        str++;
    }
    return (char*)str;
}

/**
*******************************************************************************
*  @fn                 search_for_chars_or_comment
*
*  @brief              search for chars or comment in the given string
*
*******************************************************************************
*/
static char* search_for_chars_or_comment(const char* str, const char* chs)
{
    int was_space = 0;

    while (
        *str &&
        (!chs || !strchr(chs, *str)) &&
        !(was_space && strchr(INI_INLINE_COMMENT_PREFIXES, *str))
    )
    {
        was_space = isspace((unsigned char)(*str));
        str++;
    }
    return (char*)str;
}

/**
*******************************************************************************
*  @fn                  strncpy0
*
*  @brief               copies the string from one to other and terminated with null
*                       after copy
*
*******************************************************************************
*/
static char* strncpy0(char* dst, const char* src, size_t sz)
{
    strlcpy(dst, src, sz - 1);
    dst[sz - 1] = '\0';
    return dst;
}

/**
*******************************************************************************
*  @fn                  inifile_parser
*
*  @brief               Does the functionality of INI file parsing
*
*******************************************************************************
*/
int inifile_parser(void* str, CB cb, void* pconfig, int id)
{
    char  ch_line[MAX_LINE_LENGTH];
    char  section_name[MAX_SECTION_LENGTH] = "";
    char  prev_name[MAX_SECTION_LENGTH] = "";
    char* ch_start;
    char* ch_end;
    char* prm_name;
    char* prm_value;
    int   line_num = 0;
    int   result = 0;
    int   max_line_length = MAX_LINE_LENGTH;
    while (fgets(ch_line, max_line_length, str) != NULL)
    {
        line_num++;
        ch_start = ch_line;

        ch_start = rem_whitespaces_right_then_left(ch_start);

        if (strchr(INI_START_COMMENT_PREFIXES, *ch_start))
        {
        }
        else if (*ch_start == '[')
        {
            ch_end = search_for_chars_or_comment(ch_start + 1, "]");
            if (*ch_end == ']')
            {
                *ch_end = '\0';
                strncpy0(section_name, ch_start + 1, sizeof(section_name));
                *prev_name = '\0';
            }
            else if (!result)
            {
                result = line_num; // tell the line where exactly error
            }
        }
        else if (*ch_start)
        {
            ch_end = search_for_chars_or_comment(ch_start, "=:");
            if (*ch_end == '=' || *ch_end == ':')
            {
                 *ch_end = '\0';
                 prm_name = rem_whitespaces_right(ch_start);
                 prm_value = ch_end + 1;

                 ch_end = search_for_chars_or_comment(prm_value, NULL);
                 if (*ch_end)
                 *ch_end = '\0';

                 prm_value = rem_whitespaces_left_then_right(prm_value);

                 strncpy0(prev_name, prm_name, sizeof(prev_name));
                 if (!cb(pconfig, section_name, prm_name, prm_value, id) && !result)
                 {
                     result = line_num;
                 }
             }
             else if (!result)
             {
                 result = line_num;
             }
         }
    }
    return result;
}
