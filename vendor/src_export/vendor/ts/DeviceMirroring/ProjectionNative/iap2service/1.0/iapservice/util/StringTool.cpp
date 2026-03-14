/////////////////////////////////////////////////////////////////
/// Copyright (C) 2018-2018 ThunderSoft Co., Ltd.
/// All rights reserved.
/////////////////////////////////////////////////////////////////
/// @file     StringTool.cpp
/// @brief    string convert other type
/// @details  string convert other type
/// @version 1.0
/// @author  wangbaoli
/// @date    2018-06-20
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-20               wangbaoli         Create.
/////////////////////////////////////////////////////////////////
#include "StringTool.h"
#include <stdio.h>
#include <stdlib.h>
#include <time.h>
#include <list>
#include <string>

std::string StringTool::trim(const std::string &str) {
    std::string::size_type start = str.find_first_not_of(' ');

    if (start == std::string::npos) {
        return str;
    }

    std::string::size_type end = str.find_last_not_of(' ');

    if (end != std::string::npos) {
        return str.substr(start, end - start + 1);
    }

    return str.substr(start);
}

int StringTool::split(const std::string &str, std::list<std::string> *ret, std::string sep) {
    if (str.empty()) {
        return 0;
    }

    std::string tmp;
    std::string::size_type pos_begin = str.find_first_not_of(sep);
    std::string::size_type sep_pos = 0;

    while (pos_begin != std::string::npos) {
        sep_pos = str.find(sep, pos_begin);

        if (sep_pos != std::string::npos) {
            tmp = str.substr(pos_begin, sep_pos - pos_begin);
            pos_begin = sep_pos + sep.length();
        } else {
            tmp = str.substr(pos_begin);
            pos_begin = sep_pos;
        }

        if (!tmp.empty()) {
            ret->push_back(trim(tmp));
            tmp.clear();
        }
    }

    return 0;
}

/*
std::string StringTool::replace(const std::string &str, const std::string &src,
                                const std::string &dest) {
    std::string ret;
    std::string::size_type pos_begin = 0;
    std::string::size_type pos = str.find(src);

    while (pos != std::string::npos) {
        ret.append(str.data() + pos_begin, pos - pos_begin);
        ret += dest;
        pos_begin = pos + 1;
        pos = str.find(src, pos_begin);
    }

    if (pos_begin < str.length()) {
        ret.append(str.begin() + pos_begin, str.end());
    }

    return ret;
}
*/

/*
std::string StringTool::value(std::string src, std::string sep) {
    int start = src.find_first_of(sep);
   int end = src.find_last_of(sep);
    return src.substr(start + 1, end - start - 1);
}
*/

u_int64_t StringTool::char2uint64(const char *p) {
    u_int64_t item_id = 0;
    const char *temp = p;

    while (*temp != '\0') {
        item_id = item_id * 10 + (*temp - 48);
        temp++;
    }

    return item_id;
}

void StringTool::int2charpoint(int n, u_int8_t *p) {
    if (!p) {
        return;
    }

    p[0] = static_cast<char>((n >> 24) & 0xff);
    p[1] = static_cast<char>((n >> 16) & 0xff);
    p[2] = static_cast<char>((n >> 8) & 0xff);
    p[3] = static_cast<char>((n >> 0) & 0xff);
}

/*
int64_t StringTool::charpoint2longlong(char *p) {
    int64_t temp = 0;
    temp = ((int64_t)p[0] << 56) + ((int64_t)p[1] << 48) + ((int64_t)p[2] << 40) +
           ((int64_t)p[3] << 32) + (p[4] << 24) + (p[5] << 16) + (p[6] << 8) + p[7];
    return temp;
}
*/

void StringTool::short2charpoint(int16_t n, u_int8_t *p) {
    if (!p) {
        return;
    }

    p[0] = static_cast<char>((n >> 8) & 0xff);
    p[1] = static_cast<char>((n >> 0) & 0xff);
}

/*
u_int32_t StringTool::charpoint2int(char *p) {
    u_int32_t temp = 0;
    temp = static_cast<int>(p[0] << 24) + static_cast<int>(p[1] << 16) +
           static_cast<int>(p[2] << 8) + p[3];
    return temp;
}
*/
u_int16_t StringTool::charpoint2short(char *p) {
    u_int16_t temp = 0;
    temp = (int16_t)(p[0] << 8) + p[1];
    return temp;
}

char *StringTool::uint64convert2char(u_int64_t data, char *buffer, int len) {
    memset(buffer, 0, len);
    snprintf(buffer, len, "%llu", data);
    return buffer;
}
