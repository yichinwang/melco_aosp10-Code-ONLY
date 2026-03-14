/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * \file sxm_pal_io.c
 * \author Alexander Pylchagin
 * \date 11/17/2018
 * 
 * PAL I/O Related Implementation
 * 
 ******************************************************************************/

#include <errno.h>
#include <stdarg.h>
#include <stdio.h>
#include <string.h>
#include <sys/stat.h>

#ifdef WIN32
#   include <sys/types.h>
#   include <direct.h>
#else
#   include <unistd.h>
#   include <sys/select.h>
#endif

#include "sxm_pal_posix.h"

#ifndef SXM_PAL_IO_FDSIZE_NAIVE
/** Enables the naive file-size request implementation via seek(end)/tell() 
 * functions over the provided file handler
 */
#   define SXM_PAL_IO_FDSIZE_NAIVE 0
#endif

/* Defines help macros */
#ifdef WIN32
#   define os_unlink(_path) (_unlink((_path)))
#   define os_fileno(_file) (_fileno((_file)))
#else
#   define os_unlink(_path) (unlink((_path)))
#   define os_fileno(_file) (fileno((_file)))
#endif

#if SXM_PAL_IO_STATS
#   define os_pal2file(_pal_file) ((_pal_file)->pFile)
#   define os_std_stream(_name) { \
    static struct _sxm_file_struct sxe_pal_##_name = { NULL, #_name, "n/a", {0U, 0U}, {0U, 0U}, 0U, 0U }; \
    sxe_pal_##_name.pFile = (_name); \
    return &sxe_pal_##_name; \
}
struct _sxm_file_struct {
    FILE *pFile; //!< Platform file
    const char *pName; //!< File name as it was passed to fopen()
    const char *pMode; //!< The fopen() mode
    struct {
        size_t bytes; //!< Processed bytes
        size_t failures; //!< I/O failures
    } rx, tx;
    size_t seeks; //!< Amount of seek calls
    size_t flushes; //!< Amount of flush calls
};
#else
#   define os_pal2file(_pal_file) ((FILE*)(_pal_file))
#   define os_std_stream(_name) return (SXM_FILE*)(_name)
#endif

/***************************************************************************//**
 * Own \p fopen replica
 *******************************************************************************/
SXM_FILE* sxm_fopen(const char *path, const char *mode) {
    SXM_FILE* file;
#if SXM_PAL_IO_STATS
    file = (struct _sxm_file_struct*)sxm_calloc(1U, sizeof(struct _sxm_file_struct));
    if (file != NULL) {
        file->pFile = fopen(path, mode);
        if (file->pFile == NULL) {
            sxm_free(file);
            file = NULL;
        }
        else {
            file->pName = sxm_strdup(path);
            file->pMode = sxm_strdup(mode);
            file->rx.bytes = file->tx.bytes = 0U;
            file->rx.failures = file->tx.failures = 0U;
            file->seeks = 0;
        }
    }
#else
    file = (SXM_FILE*)fopen(path, mode);
#endif
    return file;
}

/***************************************************************************//**
 * Own \p fclose replica
 *******************************************************************************/
int sxm_fclose(SXM_FILE *pFile) {
    int rc;
#if SXM_PAL_IO_STATS
    if (pFile != NULL) {
        rc = fclose(os_pal2file(pFile));
        sxm_free((void*)pFile->pName);
        sxm_free((void*)pFile->pMode);
        sxm_free(pFile);
    }
    else {
        rc = -1;
    }
#else
    rc = fclose(os_pal2file(pFile));
#endif
    return rc;
}

/***************************************************************************//**
 * Own \p fflush replica
 *******************************************************************************/
int sxm_fflush(SXM_FILE *pFile) {
    const int rc = fflush(os_pal2file(pFile));
#if SXM_PAL_IO_STATS
    if (rc != -1) {
        pFile->flushes++;
    }
#endif
    return rc;
}

/***************************************************************************//**
 * Own \p fwrite replica
 *******************************************************************************/
size_t sxm_fwrite(const void *p, size_t size, size_t nmemb, SXM_FILE *pFile) {
    const size_t txed = fwrite(p, size, nmemb, os_pal2file(pFile));
#if SXM_PAL_IO_STATS
    if (txed != (size_t)-1) {
        pFile->tx.bytes += (size * txed);
    }
    else {
        pFile->tx.failures++;
    }
#endif
    return txed;
}

/***************************************************************************//**
 * Own \p fread replica
 *******************************************************************************/
size_t sxm_fread(void *p, size_t size, size_t nmemb, SXM_FILE *pFile) {
    const size_t rxed = fread(p, size, nmemb, os_pal2file(pFile));
#if SXM_PAL_IO_STATS
    if (rxed != (size_t)-1) {
        pFile->rx.bytes += (size * rxed);
    }
    else {
        pFile->rx.failures++;
    }
#endif
    return rxed;
}

/***************************************************************************//**
 * Own \p fseek replica
 *******************************************************************************/
int sxm_fseek(SXM_FILE *pFile, long offset, SXMFileWhence whence) {
    int int_whence = -1;
    switch (whence) {
        case SXM_FILE_SEEK_CUR:
            int_whence = SEEK_CUR;
            break;
        case SXM_FILE_SEEK_SET:
            int_whence = SEEK_SET;
            break;
        case SXM_FILE_SEEK_END:
            int_whence = SEEK_END;
            break;
        default:
            int_whence = -1;
            break;
    }
    if (int_whence != -1) {
        const int rc = fseek(os_pal2file(pFile), offset, int_whence);
#if SXM_PAL_IO_STATS
        if (rc == 0) {
            pFile->seeks++;
        }
#endif
        return rc;
    }
    return -1;
}

/***************************************************************************//**
 * Own \p ftell replica
 *******************************************************************************/
long sxm_ftell(SXM_FILE *pFile) {
    return ftell(os_pal2file(pFile));
}

/***************************************************************************//**
 * Own \p fgets replica
 *******************************************************************************/
char* sxm_fgets(char *s, int size, SXM_FILE *pFile) {
    return fgets(s, size, os_pal2file(pFile));
}

/***************************************************************************//**
 * Own \p ferror replica
 *******************************************************************************/
int sxm_ferror(SXM_FILE *pFile) {
    return ferror(os_pal2file(pFile));
}

/***************************************************************************//**
 * Own \p feof replica
 *******************************************************************************/
int sxm_feof(SXM_FILE *pFile) {
    return feof(os_pal2file(pFile));
}

/***************************************************************************//**
 * Own \p fprintf replica
 *******************************************************************************/
int sxm_fprintf(SXM_FILE *pFile, const char *format, ...) {
    int rc;
    va_list vl;
    va_start(vl, format);
    rc = vfprintf(os_pal2file(pFile), format, vl);
#if SXM_PAL_IO_STATS
    if (rc != -1) {
        pFile->tx.bytes += rc;
    }
    else {
        pFile->tx.failures++;
    }
#endif 
    va_end(vl);
    return rc;
}

/***************************************************************************//**
 * Own \p snprintf replica
 *******************************************************************************/
int sxm_snprintf(char *str, size_t size, const char *format, ...) {
    int rc;
    va_list vl;
    va_start(vl, format);
    rc = vsnprintf(str, size, format, vl);
    va_end(vl);
    return rc;
}

/***************************************************************************//**
 * Own \p sprintf replica
 *******************************************************************************/
int sxm_sprintf(char *str, const char *format, ...) {
    int rc;
    va_list vl;
    va_start(vl, format);
    rc = vsprintf(str, format, vl);
    va_end(vl);
    return rc;
}

/***************************************************************************//**
 * Own \p vsnprintf replica
 *******************************************************************************/
int sxm_vsnprintf(char *str, size_t size, const char *format, va_list vl) {
    return vsnprintf(str, size, format, vl);
}

/***************************************************************************//**
 * Own \p fputs replica
 *******************************************************************************/
int sxm_fputs(const char *s, SXM_FILE *pFile) {
    const int rc = fputs(s, os_pal2file(pFile));
    if ((pFile == sxm_stdout()) || (pFile == sxm_stderr())) {
        fputs("\n", os_pal2file(pFile));
    }
    return rc;
}

/***************************************************************************//**
 * Own \p fputc replica
 *******************************************************************************/
int sxm_fputc(char c, SXM_FILE *pFile) {
    const int rc = fputc(c, os_pal2file(pFile));
#if SXM_PAL_IO_STATS
    if (rc != -1) {
        pFile->tx.bytes += sizeof(char);
    }
    else {
        pFile->tx.failures++;
    }
#endif
    return rc;
}

/***************************************************************************//**
 * Own \p stderr replica
 *******************************************************************************/
SXM_FILE* sxm_stderr(void) {
    os_std_stream(stderr);
}

/***************************************************************************//**
 * Own \p stdout replica
 *******************************************************************************/
SXM_FILE* sxm_stdout(void) {
    os_std_stream(stdout);
}

/***************************************************************************//**
 * Own \p stdin replica
 *******************************************************************************/
SXM_FILE* sxm_stdin(void) {
    os_std_stream(stdin);
}

/***************************************************************************//**
 * Own \p rename replica
 *******************************************************************************/
int sxm_rename(const char *from, const char *to) {
    return rename(from, to);
}

/***************************************************************************//**
 * Own \p remove replica
 *******************************************************************************/
int sxm_remove(const char *path) {
    return os_unlink(path);
}

/***************************************************************************//**
 * Own \p filesize replica
 *******************************************************************************/
int sxm_fsize(const char *path, size_t *size) {
    struct stat ss;
    const int result = stat(path, &ss);
    if (result == 0) {
        *size = (size_t)ss.st_size;
    }
    else if (errno != ENOENT) {
        PAL_PLOG_UTL("Failed to get stat for file '%s', errno: %d", path, errno);
    }
    return result;
}

/***************************************************************************//**
 * Own \p filesize replica via file handler
 *******************************************************************************/
int sxm_fdsize(SXM_FILE *pFile, size_t *size) {
    int result = -1;
    if ((pFile != NULL) && (size != NULL)) {
#if SXM_PAL_IO_FDSIZE_NAIVE
        /* Stash the current position */
        const long pos = sxm_ftell(pFile);
        if (pos != -1L) {
            if (sxm_fseek(pFile, 0, SXM_FILE_SEEK_END) == 0) {
                const long lsize = sxm_ftell(pFile);
                if (lsize != -1L) {
                    *size = (size_t)lsize;
                    result = 0;
                }
                /* Restore the position */
                (void)sxm_fseek(pFile, pos, SXM_FILE_SEEK_SET);
            }
        }
#else
        const int fid = os_fileno(os_pal2file(pFile));
        if (fid != -1) {
            struct stat ss;
            /* Regardless of the result code we may move forward.
             * At this point it can fail only if the file is
             * read-only and we don't care about the return code.
             */
            (void)sxm_fflush(pFile);
            result = fstat(fid, &ss);
            if (result == 0) {
                *size = (size_t)ss.st_size;
            }
        }
#endif
    }
    return result;
}

