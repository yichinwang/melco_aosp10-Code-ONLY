/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "stdio_mock.h"

#include <cstdarg>

static stdio_mock_fopen_t stdio_mock_fopen = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void stdio_mock_fopen_set(stdio_mock_fopen_t stdio_mock_fopen_)
{
    stdio_mock_fopen = stdio_mock_fopen_;
}

static stdio_mock_fseek_t stdio_mock_fseek = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void stdio_mock_fseek_set(stdio_mock_fseek_t stdio_mock_fseek_)
{
    stdio_mock_fseek = stdio_mock_fseek_;
}

static stdio_mock_fwrite_t stdio_mock_fwrite = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void stdio_mock_fwrite_set(stdio_mock_fwrite_t stdio_mock_fwrite_)
{
    stdio_mock_fwrite = stdio_mock_fwrite_;
}

static stdio_mock_fclose_t stdio_mock_fclose = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void stdio_mock_fclose_set(stdio_mock_fclose_t stdio_mock_fclose_)
{
    stdio_mock_fclose = stdio_mock_fclose_;
}

static stdio_mock_fread_t stdio_mock_fread = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void stdio_mock_fread_set(stdio_mock_fread_t stdio_mock_fread_)
{
    stdio_mock_fread = stdio_mock_fread_;
}

static stdio_mock_fprintf_t stdio_mock_fprintf = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void stdio_mock_fprintf_set(stdio_mock_fprintf_t stdio_mock_fprintf_)
{
    stdio_mock_fprintf = stdio_mock_fprintf_;
}

static stdio_mock_feof_t stdio_mock_feof = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void stdio_mock_feof_set(stdio_mock_feof_t stdio_mock_feof_)
{
    stdio_mock_feof = stdio_mock_feof_;
}

static stdio_mock_ferror_t stdio_mock_ferror = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void stdio_mock_ferror_set(stdio_mock_ferror_t stdio_mock_ferror_)
{
    stdio_mock_ferror = stdio_mock_ferror_;
}

static stdio_mock_fdopen_t stdio_mock_fdopen = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void stdio_mock_fdopen_set(stdio_mock_fdopen_t stdio_mock_fdopen_)
{
    stdio_mock_fdopen = stdio_mock_fdopen_;
}

static stdio_mock_popen_t stdio_mock_popen = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
stdio_mock_popen_t stdio_mock_popen_set(stdio_mock_popen_t stdio_mock_popen_)
{
  stdio_mock_popen_t prev = stdio_mock_popen;
  stdio_mock_popen = stdio_mock_popen_;
  return prev;
}

static stdio_mock_pclose_t stdio_mock_pclose = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
stdio_mock_pclose_t stdio_mock_pclose_set(stdio_mock_pclose_t stdio_mock_pclose_)
{
  stdio_mock_pclose_t prev = stdio_mock_pclose;
  stdio_mock_pclose = stdio_mock_pclose_;
  return prev;
}

static stdio_mock_fgets_t stdio_mock_fgets = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void stdio_mock_fgets_set(stdio_mock_fgets_t stdio_mock_fgets_)
{
  stdio_mock_fgets = stdio_mock_fgets_;
}

static stdio_mock_ftello_t stdio_mock_ftello = nullptr;
/* Provide custom behaviour for function (pass nullptr to revert to default) */
void stdio_mock_ftello_set(stdio_mock_ftello_t stdio_mock_ftello_)
{
  stdio_mock_ftello = stdio_mock_ftello_;
}

extern "C" off_t __real_ftello(FILE *stream);
extern "C" off_t __wrap_ftello(FILE *stream)
{
    if (stdio_mock_ftello != nullptr)
    {
        return stdio_mock_ftello(stream);
    }
    else
    {
        return __real_ftello(stream);
    }
}

extern "C" char* __real_fgets(char *str, int num, FILE *stream);
extern "C" char* __wrap_fgets(char *str, int num, FILE *stream)
{
    if (stdio_mock_fgets != nullptr)
    {
        return stdio_mock_fgets(str, num, stream);
    }
    else
    {
        return __real_fgets(str, num, stream);
    }
}

extern "C" FILE* __real_popen(const char *command, const char *type);
extern "C" FILE* __wrap_popen(const char *command, const char *type)
{
    if (stdio_mock_popen != nullptr)
    {
        return stdio_mock_popen(command, type);
    }
    else
    {
        return __real_popen(command, type);
    }
}

extern "C" int __real_pclose(FILE *stream);
extern "C" int __wrap_pclose(FILE *stream)
{
    if (stdio_mock_pclose != nullptr)
    {
        return stdio_mock_pclose(stream);
    }
    else
    {
        return __real_pclose(stream);
    }
}

extern "C" FILE* __real_fdopen(int fd, const char* mode);
extern "C" FILE* __wrap_fdopen(int fd, const char* mode)
{
    if (stdio_mock_fdopen != nullptr)
    {
        return stdio_mock_fdopen(fd, mode);
    }
    else
    {
        return __real_fdopen(fd, mode);
    }
}

extern "C" int __real_ferror(FILE* stream);
extern "C" int __wrap_ferror(FILE* stream)
{
    if (stdio_mock_ferror != nullptr)
    {
        return stdio_mock_ferror(stream);
    }
    else
    {
        return __real_ferror(stream);
    }
}

extern "C" int __real_feof(FILE* stream);
extern "C" int __wrap_feof(FILE* stream)
{
    if (stdio_mock_feof != nullptr)
    {
        return stdio_mock_feof(stream);
    }
    else
    {
        return __real_feof(stream);
    }
}

extern "C" int __real_fprintf(FILE* stream, const char* format, ...);
extern "C" int __wrap_fprintf(FILE* stream, const char* format, ...)
{
    int ret;
    va_list args;
    va_start(args, format);

    if (stdio_mock_fprintf != nullptr)
    {
        ret = stdio_mock_fprintf(stream, format, args);
    }
    else
    {
        ret = __real_fprintf(stream, format, args);
    }

    va_end(args);
    return ret;
}

extern "C" FILE* __real_fopen(const char* filename, const char* mode);
extern "C" FILE* __wrap_fopen(const char* filename, const char* mode)
{
    if (stdio_mock_fopen != nullptr)
    {
        return stdio_mock_fopen(filename, mode);
    }
    else
    {
        return __real_fopen(filename, mode);
    }
}

extern "C" int __real_fseek(FILE* stream, long int offset, int origin);
extern "C" int __wrap_fseek(FILE* stream, long int offset, int origin)
{
    if (stdio_mock_fseek != nullptr)
    {
        return stdio_mock_fseek(stream, offset, origin);
    }
    else
    {
        return __real_fseek(stream, offset, origin);
    }
}

extern "C" size_t __real_fwrite(const void* ptr, size_t size, size_t count,
    FILE* stream);
extern "C" size_t __wrap_fwrite(const void* ptr, size_t size, size_t count,
  FILE* stream)
{
    if (stdio_mock_fwrite != nullptr)
    {
        return stdio_mock_fwrite(ptr, size, count, stream);
    }
    else
    {
        return __real_fwrite(ptr, size, count, stream);
    }
}

extern "C" int __real_fclose(FILE* stream);
extern "C" int __wrap_fclose(FILE* stream)
{
    if (stdio_mock_fclose != nullptr)
    {
        return stdio_mock_fclose(stream);
    }
    else
    {
        return __real_fclose(stream);
    }
}

extern "C" size_t __real_fread(void* ptr, size_t size, size_t count,
    FILE* stream);
extern "C" size_t __wrap_fread(void* ptr, size_t size, size_t count,
  FILE* stream)
{
    if (stdio_mock_fread != nullptr)
    {
        return stdio_mock_fread(ptr, size, count, stream);
    }
    else
    {
        return __real_fread(ptr, size, count, stream);
    }
}
