/////////////////////////////////////////////////////////////////
/// Copyright (C) 2020-2020 Thunder Software Technology Co., Ltd.
/// All rights reserved.
/////////////////////////////////////////////////////////////////
/// @file    korean.cpp
/// @brief   Korean sorting algorithm.
/// @details Korean sorting algorithm.
/// @version 1.0
/// @author  wangbaoli
/// @date    2020-03-02
/////////////////////////////////////////////////////////////////
/// Edit History                                               \n
/// -----------------------------------------------------------\n
/// DATE        NAME          DESCRIPTION                      \n
/// 2020-03-02  wangbaoli    Create.                          \n
/////////////////////////////////////////////////////////////////

#include <ctype.h>
#include <stdint.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/stat.h>
#include <unistd.h>
#include <codecvt>
#include <fstream>
#include <iostream>
#include <locale>
#include <string>
#include <vector>
#include "Korean.h"

using std::string;
using std::wstring;

#define KOREAN_START 0xAC00

#define KOREAN_END 0xD7FF

#define KOREAN_INITIAL_OFFSET (588)
#define KOREAN_MEDIAL_OFFSET (28)

#define ARR_SIZE(A) (sizeof(A) / sizeof(A[0]))

/**
 * @brief  Korean initial consonants dictionary table.
 * @note
 * @retval None
 */
const char *korean_initial_consonants[] = {
    "ㄱ", "ㄲ", "ㄴ", "ㄷ", "ㄸ", "ㄹ", "ㅁ", "ㅂ", "ㅃ", "ㅅ",
    "ㅆ", "ㅇ", "ㅈ", "ㅉ", "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ",
};

/**
 * @brief  korean medial vowels dictionart table.
 * @note
 * @retval None
 */
const char *korean_medial_vowels[] = {
    "ㅏ", "ㅐ", "ㅑ", "ㅒ", "ㅓ", "ㅔ", "ㅕ", "ㅖ", "ㅗ", "ㅘ", "ㅙ",
    "ㅚ", "ㅛ", "ㅜ", "ㅝ", "ㅞ", "ㅟ", "ㅠ", "ㅡ", "ㅢ", "ㅣ",
};

/**
 * @brief  korean final consonants dictionart table.
 * @note
 * @retval None
 */
const char *korean_final_consonants[] = {
    "none", "ㄱ", "ㄲ", "ㄳ", "ㄴ", "ㄵ", "ㄶ", "ㄷ", "ㄹ", "ㄺ", "ㄻ", "ㄼ", "ㄽ", "ㄾ",
    "ㄿ",   "ㅀ", "ㅁ", "ㅂ", "ㅄ", "ㅅ", "ㅆ", "ㅇ", "ㅈ", "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ",
};

static int KOREAN_INITIAL_COUNT = ARR_SIZE(korean_initial_consonants);
static int KOREAN_MEDIAL_COUNT = ARR_SIZE(korean_medial_vowels);
static int KOREAM_FINAL_COUNT = ARR_SIZE(korean_final_consonants);

Korean::Korean(/* args */) {}

Korean::~Korean() {}

bool Korean::isKorean(int code) {
    if (code >= KOREAN_START && code <= KOREAN_END) {
        return true;
    }
    return false;
}

std::string Korean::UnicodeToUTF8(const std::wstring &wstr) {
    std::string ret;
    try {
        std::wstring_convert<std::codecvt_utf8<wchar_t> > wcv;
        ret = wcv.to_bytes(wstr);
    } catch (const std::exception &e) {
        std::cerr << e.what() << std::endl;
    }
    return ret;
}

std::wstring Korean::UTF8ToUnicode(const std::string &str) {
    std::wstring ret;
    try {
        std::wstring_convert<std::codecvt_utf8<wchar_t> > wcv;
        ret = wcv.from_bytes(str);
    } catch (const std::exception &e) {
        std::cerr << e.what() << std::endl;
    }
    return ret;
}

/*
const char *Korean::getKoreanMedialSortString(int code) {
    int index = ((code - KOREAN_START) % KOREAN_INITIAL_OFFSET) / KOREAN_MEDIAL_OFFSET;
    if (index >= 0 && index < KOREAM_FINAL_COUNT) {
        return korean_final_consonants[index];
    }
    return nullptr;
}
*/

/*
const char *Korean::getKoreanFinalSortString(int code) {
    int index = ((code - KOREAN_START) % KOREAN_INITIAL_OFFSET) % KOREAN_MEDIAL_OFFSET;
    if (index >= 0 && index < KOREAN_MEDIAL_COUNT) {
        return korean_medial_vowels[index];
    }
    return nullptr;
}
*/

const char *Korean::getKoreanInitialSortString(int code) {
    int index = (code - KOREAN_START) / KOREAN_INITIAL_OFFSET;
    if (index >= 0 && index < KOREAN_INITIAL_COUNT) {
        return korean_initial_consonants[index];
    }
    return nullptr;
}

/*
bool Korean::Korean2CompleteSortString(const std::string &inStr, std::string &outStr) {
    std::wstring ws = UTF8ToUnicode(inStr);
    int count = ws.size();
    outStr.clear();
    for (int i = 0; i < count; i++) {
        if (isKorean(ws.at(i))) {
            // get initial
            const char *initial = getKoreanInitialSortString(ws.at(i));
            if (initial != nullptr) {
                outStr += initial;
            }
            // get medial
            const char *medial = getKoreanMedialSortString(ws.at(i));
            if (medial != nullptr) {
                outStr += medial;
            }
            // get final
            const char *finalstring = getKoreanFinalSortString(ws.at(i));
            if (finalstring != nullptr) {
                outStr += finalstring;
            }
        } else {
            std::wstring tmpWs = ws.substr(i, 1);
            outStr += UnicodeToUTF8(tmpWs).c_str();
        }
    }
    bool ret = outStr.size() > 0 ? true : false;
    return ret;
}
*/

bool Korean::Korean2InitialSortString(const std::string &inStr, std::string &outStr) {
    std::wstring ws = UTF8ToUnicode(inStr);
    int count = ws.size();
    outStr.clear();
    for (int i = 0; i < count; i++) {
        if (isKorean(ws.at(i))) {
            const char *ptr = getKoreanInitialSortString(ws.at(i));
            if (ptr != nullptr) {
                outStr += ptr;
            }
        } else {
            std::wstring tmpWs = ws.substr(i, 1);
            outStr += UnicodeToUTF8(tmpWs).c_str();
        }
    }
    bool ret = outStr.size() > 0 ? true : false;
    return ret;
}
