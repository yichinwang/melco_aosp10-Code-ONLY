#include "zlib.h"

int gINFLATE_RESULT_MOCK = 0;
int gInflateEndResultMock = 0;
int gInflateInitResultMock = 0;
int gInflateReset2ResultMock = 0;
int gInflateResultMock = 0;
int gNumInflateEndResultMock = 0;
int gNumInflateInitResultMock = 0;
int gNumInflateReset2ResultMock = 0;
int gNumInflateResultMock = 0;

void inflateClearAll()
{
    gINFLATE_RESULT_MOCK = 0;
    gInflateEndResultMock = 0;
    gInflateInitResultMock = 0;
    gInflateReset2ResultMock = 0;
    gInflateResultMock = 0;
    gNumInflateEndResultMock = 0;
    gNumInflateInitResultMock = 0;
    gNumInflateReset2ResultMock = 0;
    gNumInflateResultMock = 0;
}

void setInflateEndResult(int v) { gInflateEndResultMock = v; }
void setInflateInitResult(int v) { gInflateInitResultMock = v; }
void setInflateReset2Result(int v) { gInflateReset2ResultMock = v; }
void setInflateResult(int v) { gInflateResultMock = v; }

int inflateEnd(z_stream*)
{
    ++gNumInflateEndResultMock;
    return gInflateEndResultMock;
}
int inflateInit(z_stream*)
{
    ++gNumInflateInitResultMock;
    return gInflateInitResultMock;
}
int inflateReset2(z_stream*, int)
{
    ++gNumInflateReset2ResultMock;
    return gInflateReset2ResultMock;
}
int inflate(z_stream*, int)
{
    ++gNumInflateResultMock;
    return gInflateResultMock;
}

int getNumInflateEndResult() { return gNumInflateEndResultMock; }
int getNumInflateInitResult() { return gNumInflateInitResultMock; }
int getNumInflateReset2Result() { return gNumInflateReset2ResultMock; }
int getNumInflateResult() { return gNumInflateResultMock; }
