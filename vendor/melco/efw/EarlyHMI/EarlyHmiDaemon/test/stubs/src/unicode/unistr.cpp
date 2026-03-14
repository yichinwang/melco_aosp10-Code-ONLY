/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "unistr.h"

UnicodeString::UnicodeString(const char* codepageData, const char* codepage) {}
UnicodeString& UnicodeString::toUpper(void) { return *this; }
UnicodeString::~UnicodeString() {}

std::string& UnicodeString::toUTF8String(std::string& result) const { return result; }
