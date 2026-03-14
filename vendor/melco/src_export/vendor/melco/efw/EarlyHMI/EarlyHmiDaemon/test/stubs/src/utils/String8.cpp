/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "String8.h"

using namespace ::android;

static const char defstr[] = "";

String8::String8()
    : mString(defstr)
{
}

String8::String8(const String8& o)
    : mString(o.mString)
{
}

String8::String8(const char* o)
    : mString(o)
{
}

String8::~String8() {}

ssize_t String8::find(const char* other, size_t start) const
{
    size_t len = size();
    if (start >= len) {
        return -1;
    }
    const char* s = mString + start;
    const char* p = strstr(s, other);
    return p ? p - mString : -1;
}

String8 String8::getPathLeaf(void) const
{
    const char* cp;
    const char* const buf = mString;
    cp = strrchr(buf, '/');
    if (cp == NULL)
        return String8(*this);
    else
        return String8(cp + 1);
}

uint8_t String8::setTo(const char* other)
{
    mString = other;
    return 0;
}
