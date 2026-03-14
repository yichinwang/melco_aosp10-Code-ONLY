/************************************************************************
 *                                                                      *
 *            CLIPARSER.C                                               *
 *            ===========                                               *
 *                                                                      *
 *  Copyright 2013 Sirius XM Radio, Inc.                                *
 *  All Rights Reserved.                                                *
 *  Licensed Materials - Property of Sirius XM Radio, Inc.              *
 *                                                                      *
 *  Simple parser for the SXM SDK CLI                                   *
 *                                                                      *
 ************************************************************************/

#include <time.h>
#include "sxm_sdk_cli.h"
#include <sxm_stdtrace.h>

// Maximum number of script arguments
#define CLI_PARSER_NUM_SCRIPT_ARGUMENTS_MAX (10)
// Number of lexemes in one command line
#define CLI_PARSER_NUM_LINE_ARGUMENTS_MAX   (32)
// Variable name maximum length
#define CLI_PARSER_SYMBOL_NAME_LEN_MAX      (20)
// Number of alphabetic symbols
#define CLI_PARSER_NUM_SYMBOLS_MAX          (26)
// Maximum number of lines
// that can be saved in the command lines collection
#define CLI_PARSER_NUM_COLLECTED_LINES_MAX  (1024)

// Special lexemes qualifiers
#define CLI_PARSER_COMMENT_QUALIFIER                '#'
#define CLI_PARSER_BLOCK_BEGIN_QUALIFIER            "{"
#define CLI_PARSER_BLOCK_END_QUALIFIER              "}"
#define CLI_PARSER_EXIT_QUALIFIER                   "exit"
// Comparison qualifiers
#define CLI_PARSER_IF_EQUAL_QUALIFIER               "=="
#define CLI_PARSER_IF_NOT_EQUAL_QUALIFIER           "!="
#define CLI_PARSER_IF_GREATER_QUALIFIER             ">"
#define CLI_PARSER_IF_LESS_QUALIFIER                "<"
#define CLI_PARSER_IF_GREATER_OR_EQUAL_QUALIFIER    ">="
#define CLI_PARSER_IF_LESS_OR_EQUAL_QUALIFIER       "<="

// Symbolic link to an instantiated variable
typedef struct _symbol
{
    struct _symbol *link;
    char name[CLI_PARSER_SYMBOL_NAME_LEN_MAX + 1];
    Value v;
} Symbol;

// Command lines collection
// Used to execute command lines blocks

typedef enum
{
    CMD_COLLECT_STATUS_EMPTY,
    CMD_COLLECT_STATUS_COLLECTING,
    CMD_COLLECT_STATUS_COLLECTED

} CmdCollectionStatus;

typedef struct
{
    CmdCollectionStatus status;
    char lines[CLI_PARSER_NUM_COLLECTED_LINES_MAX][CLI_COMMAND_LINE_LEN_MAX + 1];
    int collectingLevel;
    int numCollectedLines;

} CmdCollection;

// Descriptor for a script
// (one instance per each script)
struct cli_parser_descriptor
{
    // Externally provided data
    // ------------------------
    Value scriptArgs[CLI_PARSER_NUM_SCRIPT_ARGUMENTS_MAX];
    int echoCommand;

    // Internal parser data
    // --------------------

    // Command lines collection
    CmdCollection cmdCollection;

    // Current line processing
    char currentLine[CLI_COMMAND_LINE_LEN_MAX + 1];
    Value commandLine[CLI_PARSER_NUM_LINE_ARGUMENTS_MAX];
    Value *pline[CLI_PARSER_NUM_LINE_ARGUMENTS_MAX];
    int numLineArguments;

    // Array of linked lists storing instantiated variables
    Symbol *symbols[CLI_PARSER_NUM_SYMBOLS_MAX];

    // Variable used to return command execution result
    Value returnValue;

};

typedef struct
{
    char *statement;
    int statementIdx;
    int numArgs;

    int (*dispatch)(CliParserDesc parserDesc,
                    int si,
                    Prefix *commands);

    int (*exec)(CliParserDesc parserDesc,
                int lineNumber,
                Prefix *commands);

    char *helpLine;

} CliParserSpecialStatement;

// Special statements handling
static int cli_parser_dispatch_assignment(CliParserDesc parserDesc,
                                          int si,
                                          Prefix *commands);
static int cli_parser_exec_assignment(CliParserDesc parserDesc,
                                      int lineNumber,
                                      Prefix *commands);

static int cli_parser_dispatch_do_statement(CliParserDesc parserDesc,
                                            int si,
                                            Prefix *commands);
static int cli_parser_exec_do_statement(CliParserDesc parserDesc,
                                        int lineNumber,
                                        Prefix *commands);

static int cli_parser_dispatch_if_statement(CliParserDesc parserDesc,
                                            int si,
                                            Prefix *commands);
static int cli_parser_exec_if_statement(CliParserDesc parserDesc,
                                        int lineNumber,
                                        Prefix *commands);

static int cli_parser_dispatch_while_statement(CliParserDesc parserDesc,
                                               int si,
                                               Prefix *commands);
static int cli_parser_exec_while_statement(CliParserDesc parserDesc,
                                           int lineNumber,
                                           Prefix *commands);

static int cli_parser_dispatch_return_statement(CliParserDesc parserDesc,
                                                int si,
                                                Prefix *commands);
static int cli_parser_exec_return_statement(CliParserDesc parserDesc,
                                            int lineNumber,
                                            Prefix *commands);

static CliParserSpecialStatement specialStatements[] =
{
    {
        "=",
        1,
        0,
        cli_parser_dispatch_assignment,
        cli_parser_exec_assignment,
        "[name] = [command]  Assign command's result to a named variable"
    },
    {
        "do",
        0,
        2,
        cli_parser_dispatch_do_statement,
        cli_parser_exec_do_statement,
        "[N] [command]  Repeat a command N times (-1 for infinite loop)"
    },
    {
        "if",
        0,
        4,
        cli_parser_dispatch_if_statement,
        cli_parser_exec_if_statement,
        "[val1] [test] [val2] [command]  Conditional execution"
    },
    {
        "return",
        0,
        0,
        cli_parser_dispatch_return_statement,
        cli_parser_exec_return_statement,
        "<R>  Leave current script with result R (or 0 by default)"
    },
    {
        "while",
        0,
        4,
        cli_parser_dispatch_while_statement,
        cli_parser_exec_while_statement,
        "[val1] [test] [val2] [command]  Conditional execution in loop"
    },
    {NULL, 0, 0, NULL, NULL, NULL}

};

// Default parser descriptor used by the console-input script
static CliParserDesc pDefaultParserDesc;

/************************************************************************
 *                                                                      *
 *            Internal functions                                        *
 *            ==================                                        *
 *                                                                      *
 ************************************************************************/

static int cli_parser_dispatch_all(CliParserDesc parserDesc,
                                   int si,
                                   Prefix *commands);

static int cli_parser_exec_next_block(CliParserDesc parserDesc,
                                      int lineNumber,
                                      Prefix *commands);

static int cli_parser_skip_next_block(CliParserDesc parserDesc,
                                      int lineNumber);

static void value_release_array(Value *pVal)
{
    if (NULL != pVal->v.p)
    {
        Array *pArray = (Array *)pVal->v.p;
        if (NULL != pArray->array.b)
        {
            sxe_free(pArray->array.b);
            pArray->array.b = NULL;
        }

        sxe_free(pVal->v.p);
        pVal->v.p = NULL;
    }
}

static void value_release_object(Value *pVal)
{
    if (NULL != pVal->v.p)
    {
        sxe_free(pVal->v.p);
        pVal->v.p = NULL;
    }
}

static void value_release_string(Value *pVal)
{
    if (NULL != pVal->v.s)
    {
        sxe_free(pVal->v.s);
        pVal->v.s = NULL;
    }
}

static Value* value_copy_array(Value *pDstVal, Value *pSrcVal)
{
    Array *pSrcArray = (Array *)pSrcVal->v.p;
    Array *pDstArray = HEAPNEW(Array);

    pDstArray->array.b =
        (byte*)cli_heap_alloc((size_t)pSrcArray->size * (size_t)pSrcArray->count);

    pDstArray->size = pSrcArray->size;
    pDstArray->count = pSrcArray->count;

    pDstVal->v.p = (ptr)pDstArray;
    pDstVal->type = pSrcVal->type;

    return pDstVal;
}

static Value* value_copy_object(Value *pDstVal, Value *pSrcVal)
{
    size_t objectSize = 0;

    switch (pSrcVal->subtype)
    {
    case VALUE_OBJECT_POINT:
        objectSize = sizeof(SXMPoint);
        break;

    case VALUE_OBJECT_MBR:
        objectSize = sizeof(SXMMBR);
        break;

    case VALUE_OBJECT_STATUS:
        objectSize = sizeof(SXMStatus);
        break;

    case VALUE_OBJECT_RADIO:
        objectSize = sizeof(SXMRadio);
        break;

    default:
        cli_parser_error("Unexpected object subtype for copy");
        return NULL;
        break;
    }

    pDstVal->v.p = cli_heap_alloc(objectSize);
    memcpy(pDstVal->v.p, pSrcVal->v.p, objectSize);

    pDstVal->type = pSrcVal->type;
    pDstVal->subtype = pSrcVal->subtype;

    return pDstVal;
}

static Value* value_copy_string(Value *pDstVal, Value *pSrcVal)
{
    pDstVal->v.s =
        (char*)cli_heap_alloc(strlen(pSrcVal->v.s) + 1);

    strcpy(pDstVal->v.s, pSrcVal->v.s);

    pDstVal->type = pSrcVal->type;

    return pDstVal;
}

static Value* value_copy(Value *pDstVal, Value *pSrcVal)
{
    Value *pRetVal = NULL;

    switch (pSrcVal->type)
    {
    case VALUE_ARRAY:
        pRetVal = value_copy_array(pDstVal, pSrcVal);
        break;

    case VALUE_OBJECT:
        pRetVal = value_copy_object(pDstVal, pSrcVal);
        break;

    case VALUE_WORD:
    // Fall through
    case VALUE_STRING:
    // Fall through
    case VALUE_QSTRING:
        pRetVal = value_copy_string(pDstVal, pSrcVal);
        break;

    default:
        *pDstVal = *pSrcVal;
        pRetVal = pDstVal;
        break;
    }

    return pRetVal;
}

static void value_release(Value *pVal)
{
    if (NULL == pVal)
    {
        return;
    }

    switch (pVal->type)
    {
    case VALUE_ARRAY:
        value_release_array(pVal);
        break;

    case VALUE_OBJECT:
        value_release_object(pVal);
        break;

    case VALUE_WORD:
    // Fall through
    case VALUE_STRING:
    // Fall through
    case VALUE_QSTRING:
        value_release_string(pVal);
        break;

    default:
        // Simple type.
        // No release required.
        break;
    }
}

static Value *cli_parser_assign(CliParserDesc parserDesc, int si, Value *pVal, int copy)
{
    Symbol *root, *next;
    char *name = parserDesc->pline[si]->v.s;
    int symbolIdx;
    Value *pDstVal = NULL;

    if (parserDesc->pline[si]->type != VALUE_WORD)
    {
        cli_parser_error("assign: Expected variable name");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    // Get index of required linked list with variables
    // which names begin from the same character.
    symbolIdx = name[0] - 'a';
    if (symbolIdx < 0 || symbolIdx >= CLI_PARSER_NUM_SYMBOLS_MAX)
    {
        cli_parser_error("assign: bad symbol '%s' "
            "(first character must be a--z)", name);
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    // Try to search existing variable in a linked list
    for (root = parserDesc->symbols[symbolIdx]; root; root = root->link)
    {
        if (strequ(root->name, name))
        {
            // Check object type
            if (root->v.type != pVal->type ||
                root->v.subtype != pVal->subtype)
            {
                cli_parser_error("assign: try to assign variable '%s'"
                                 " type %d:%d to type %d:%d",
                                 name, root->v.type, root->v.subtype,
                                 pVal->type, pVal->subtype);
                CLI_RET_ERROR(PARSE_E_ARG);
            }

            pDstVal = &root->v;
            // Release previously assigned object
            value_release(pDstVal);
            break;
        }
    }

    if (NULL == pDstVal)
    {
        // Add new variable
        next = HEAPNEW(Symbol);
        strncpy(next->name, name, sizeof(next->name) - 1);
        next->name[sizeof(next->name) - 1] = '\0';
        pDstVal = &next->v;
        next->link = parserDesc->symbols[symbolIdx];
        parserDesc->symbols[symbolIdx] = next;
    }

    // Assign/copy new object
    if (copy)
    {
        pDstVal = value_copy(pDstVal, pVal);
    }
    else
    {
        *pDstVal = *pVal;
    }

    return pDstVal;
}

static char *cli_parser_substitute(CliParserDesc pDesc, char *in)
{
    Symbol *root;
    char name[CLI_PARSER_SYMBOL_NAME_LEN_MAX + 1];
    char *pName = name;

    // Get variable name
    while (*in && *in != ';')
    {
        *pName++ = *in++;
        if ((pName - name) >= CLI_PARSER_SYMBOL_NAME_LEN_MAX)
        {
            cli_parser_error("substitute: Variable name too long");
            return NULL;
        }
    }
    *pName = '\0';

    if (*in != ';')
    {
        cli_parser_error("substitute: ""Missing ';' in substitition");
        return NULL;
    }
    in++;

    // Check if this is one of script arguments
    if (name[0] >= '0' && name[0] <= '9')
    {
        if (name[1] != '\0')
        {
            cli_parser_error("substitute: "
                "Bad argument name: '%s'", name);
            return NULL;
        }

        if (VALUE_UNDEFINED ==
            pDesc->scriptArgs[name[0] - '0'].type)
        {
            cli_parser_error("substitute: Argument '%s'"
                             " is not specified", name);
            return NULL;
        }

        pDesc->pline[pDesc->numLineArguments++] =
            &pDesc->scriptArgs[name[0] - '0'];
        return in;
    }

    // Check if this is one of instantiated variables
    if (name[0] < 'a' || name[0] > 'z')
    {
        cli_parser_error("substitute: Bad variable name %s", in);
        return NULL;
    }

    for (root = pDesc->symbols[name[0] - 'a']; root; root = root->link)
    {
        if (strequ(root->name, name))
        {
            pDesc->pline[pDesc->numLineArguments++] = &root->v;
            return in;
        }
    }

    cli_parser_error("substitute: No such symbol as '%s'", name);
    return NULL;
}

static int cli_parser_parse_line(CliParserDesc pDesc, char *in)
{
    // Skip empty line or comment
    if (in[0] == '\0' || in[0] == CLI_PARSER_COMMENT_QUALIFIER)
    {
        return 0;
    }

    // Reset number of command line arguments
    pDesc->numLineArguments = 0;

    while (*in)
    {
        // Assume it's not a reference
        pDesc->pline[pDesc->numLineArguments] =
            &pDesc->commandLine[pDesc->numLineArguments];

        if (*in >= 'a' && *in <= 'z')
        {
            pDesc->commandLine[pDesc->numLineArguments].type = VALUE_WORD;
            pDesc->commandLine[pDesc->numLineArguments++].v.s = in;
            while (*in && *in > ' ')
            {
                in++;
            }
            if (*in)
            {
                *in++ = '\0';
            }
        }
        else if (*in == '"')
        {
            pDesc->commandLine[pDesc->numLineArguments].type = VALUE_QSTRING;
            pDesc->commandLine[pDesc->numLineArguments++].v.s = ++in;
            while (*in && *in != '"')
            {
                in++;
            }
            if (*in)
            {
                *in++ = '\0';
            }
        }
        else if (*in == '$')
        {
            in = cli_parser_substitute(pDesc, in + 1);
            if (in == NULL)
            {
                return -1;
            }
        }
        else if (*in == '-' || (*in >= '0' && *in <= '9'))
        {
            int sign = 1;
            int ipart = 0, fpart = 0, fd = 0;
            if (*in == '-')
            {
                sign = -1;
                in++;
            }
            if (in[0] == '0' && in[1] == 'x')
            {
                pDesc->commandLine[pDesc->numLineArguments].type = VALUE_INT;
                sscanf(in, "0x%8x", (uint*)&pDesc->commandLine[pDesc->numLineArguments++].v.i);
                while (*in && *in > ' ')
                {
                    in++;
                }
            }
            else
            {
                while (*in >= '0' && *in <= '9')
                {
                    ipart = ipart*10 + *in-'0';
                    in++;
                }
                if (*in == '.')
                {
                    in++;
                    fd = 1;
                    while (*in >= '0' && *in <= '9')
                    {
                        fpart = fpart*10 + *in-'0';
                        fd *= 10;
                        in++;
                    }

                    pDesc->commandLine[pDesc->numLineArguments].type = VALUE_FIX;
#if SXM_USE_FIX
                    pDesc->commandLine[pDesc->numLineArguments++].v.f =
                        sign * (int)((((uint)ipart << 15u) + (uint)((fpart * 32768) / fd)));
#else
                    pDesc->commandLine[pDesc->numLineArguments++].v.f =
                        (float)sign * ((float)ipart + (float)fpart / (float)fd);
#endif
                }
                else
                {
                    pDesc->commandLine[pDesc->numLineArguments].type = VALUE_INT;
                    pDesc->commandLine[pDesc->numLineArguments++].v.i = sign * ipart;
                }
            }
        }
        else
        {
            pDesc->commandLine[pDesc->numLineArguments].type = VALUE_STRING;
            pDesc->commandLine[pDesc->numLineArguments++].v.s = in;
            while (*in && *in > ' ')
            {
                in++;
            }
            if (*in)
            {
                *in++ = '\0';
            }
        }

        if (pDesc->numLineArguments >= CLI_PARSER_NUM_LINE_ARGUMENTS_MAX)
        {
            cli_parser_error("Input line too complex, "
                             "number of arguments (%u) >= max (%u)",
                             pDesc->numLineArguments,
                             CLI_PARSER_NUM_LINE_ARGUMENTS_MAX);
            return -1;
        }

        while (*in && *in <= ' ')
        {
            in++;
        }
    }

    return pDesc->numLineArguments;
}

static int cli_parser_collect_line(CliParserDesc pDesc,
                                   char *in)
{
    if (pDesc->cmdCollection.numCollectedLines
        >= CLI_PARSER_NUM_COLLECTED_LINES_MAX)
    {
        cli_parser_error("Command lines collection size exceeded (%d >= %d)",
                         pDesc->cmdCollection.numCollectedLines,
                         CLI_PARSER_NUM_COLLECTED_LINES_MAX);
        return -1;
    }

    strcpy(pDesc->cmdCollection.lines[pDesc->cmdCollection.numCollectedLines++], in);

    return 1;
}

static int cli_parser_preprocess_line(CliParserDesc pDesc,
                                      char *in)
{
    int rc = 1;

    if (CMD_COLLECT_STATUS_EMPTY == pDesc->cmdCollection.status)
    {
        // Check for special statements
        int idx = 0;
        int collectingRequired = 0;

        // Check if this is special statement
        // and we need to collect further lines
        for (idx = 0; specialStatements[idx].statement; idx++)
        {
            if (0 == specialStatements[idx].statementIdx &&
                cli_strstarts(in, specialStatements[idx].statement))
            {
                // Copy line and parse copied line
                strncpy(pDesc->currentLine, in, sizeof(pDesc->currentLine) - 1);
                pDesc->currentLine[sizeof(pDesc->currentLine) - 1] = '\0';
                rc = cli_parser_parse_line(pDesc, pDesc->currentLine);
                if (rc == specialStatements[idx].numArgs)
                {
                    collectingRequired = 1;
                }

                break;
            }
        }

        if (collectingRequired)
        {
            pDesc->cmdCollection.status = CMD_COLLECT_STATUS_COLLECTING;

            // Save first line into the command line collection
            pDesc->cmdCollection.collectingLevel = 0;
            pDesc->cmdCollection.numCollectedLines = 0;
            rc = cli_parser_collect_line(pDesc, in);
        }
    }
    else if (CMD_COLLECT_STATUS_COLLECTING == pDesc->cmdCollection.status)
    {
        // Collect block of lines

        if (strequ(in, CLI_PARSER_BLOCK_BEGIN_QUALIFIER))
        {
            pDesc->cmdCollection.collectingLevel++;
        }

        if (strequ(in, CLI_PARSER_BLOCK_END_QUALIFIER))
        {
            pDesc->cmdCollection.collectingLevel--;
        }

        rc = cli_parser_collect_line(pDesc, in);
        if (rc > 0)
        {
            if (0 == pDesc->cmdCollection.collectingLevel)
            {
                pDesc->cmdCollection.status = CMD_COLLECT_STATUS_COLLECTED;
            }
        }
    }

    return rc;
}

static int cli_parser_dispatch_do_statement(CliParserDesc parserDesc,
                                            int si,
                                            Prefix *commands)
{
    int loopCounter = 0;
    int ret = 1;

    if (!cli_parser_get_int(parserDesc, si + 1, &loopCounter))
    {
        cli_parser_error("Loop counter expected");
        return -1;
    }

    if (-1 == loopCounter)
    {
        while (ret > 0)
        {
            ret = cli_parser_dispatch_all(parserDesc, si + 2, commands);
        }
    }
    else
    {
        while ((loopCounter-- > 0) && ret > 0)
        {
            ret = cli_parser_dispatch_all(parserDesc, si + 2, commands);
        }
    }

    return ret;
}

static int cli_parser_exec_do_statement(CliParserDesc pDesc,
                                        int lineNumber,
                                        Prefix *commands)
{
    int ret = 1;

    if (2 == pDesc->numLineArguments)
    {
        int loopCounter = 0;

        // Get loop counter
        if (!cli_parser_get_int(pDesc, 1, &loopCounter))
        {
            cli_parser_error("do: First argument must be a loop counter");
            return -1;
        }

        // Process futher line(s) in loop
        if (-1 == loopCounter)
        {
            while (ret > 0)
            {
                ret = cli_parser_exec_next_block(pDesc,
                                                 lineNumber + 1,
                                                 commands);
            }
        }
        else
        {
            while ((loopCounter-- > 0) && ret > 0)
            {
                ret = cli_parser_exec_next_block(pDesc,
                                                 lineNumber + 1,
                                                 commands);
            }
        }
    }
    else
    {
        // Dispatch one line
        ret = cli_parser_dispatch_do_statement(pDesc, 0, commands);
    }

    return ret;
}

static int cli_parser_comparison_result(CliParserDesc parserDesc, int si)
{
    Value *v1;
    Value *v2;
    char *test;

    v1 = cli_parser_get(parserDesc, si);
    test = cli_parser_get_string(parserDesc, si + 1);
    v2 = cli_parser_get(parserDesc, si + 2);

    if (v1 == NULL || test == NULL || v2 == NULL)
    {
        cli_parser_error("compare: malformed condition");
        return -1;
    }

    // 1. Check if this is strings comparison
    if (VALUE_QSTRING == v1->type && VALUE_QSTRING == v2->type)
    {
        if (strequ(test, CLI_PARSER_IF_EQUAL_QUALIFIER))
        {
            if (strequ(v1->v.s, v2->v.s))
            {
                return 1;
            }
            else
            {
                return 0;
            }
        }
        else if (strequ(test, CLI_PARSER_IF_NOT_EQUAL_QUALIFIER))
        {
            if (!strequ(v1->v.s, v2->v.s))
            {
                return 1;
            }
            else
            {
                return 0;
            }
        }
        else
        {
            cli_parser_error("compare: wrong strings comparison");
            return -1;
        }
    }
    // 2. Check if this is integers comparison
    else if (VALUE_INT != v1->type || VALUE_INT != v2->type)
    {
        cli_parser_error("compare: comparison must be "
                         "for integers or strings only");
        return -1;
    }
    else if (strequ(test, CLI_PARSER_IF_EQUAL_QUALIFIER))
    {
        if (v1->v.i == v2->v.i)
        {
            return 1;
        }
        else
        {
            return 0;
        }
    }
    else if (strequ(test, CLI_PARSER_IF_NOT_EQUAL_QUALIFIER))
    {
        if  (v1->v.i != v2->v.i)
        {
            return 1;
        }
        else
        {
            return 0;
        }
    }
    else if (strequ(test, CLI_PARSER_IF_LESS_QUALIFIER))
    {
        if (v1->v.i < v2->v.i)
        {
            return 1;
        }
        else
        {
            return 0;
        }
    }
    else if (strequ(test, CLI_PARSER_IF_LESS_OR_EQUAL_QUALIFIER))
    {
        if (v1->v.i <= v2->v.i)
        {
            return 1;
        }
        else
        {
            return 0;
        }
    }
    else if (strequ(test, CLI_PARSER_IF_GREATER_OR_EQUAL_QUALIFIER))
    {
        if (v1->v.i >= v2->v.i)
        {
            return 1;
        }
        else
        {
            return 0;
        }
    }
    else if (strequ(test, CLI_PARSER_IF_GREATER_QUALIFIER))
    {
        if (v1->v.i > v2->v.i)
        {
            return 1;
        }
        else
        {
            return 0;
        }
    }

    cli_parser_error("compare: Unknown test: %s", test);
    return -1;
}

static int cli_parser_dispatch_if_statement(CliParserDesc parserDesc,
                                            int si,
                                            Prefix *commands)
{
    int result = cli_parser_comparison_result(parserDesc, si + 1);
    if (result < 0)
    {
        return result;
    }
    else if (result)
    {
        return cli_parser_dispatch_all(parserDesc, si + 4, commands);
    }

    return 1;
}

static int cli_parser_exec_if_statement(CliParserDesc pDesc,
                                        int lineNumber,
                                        Prefix *commands)
{
    int ret;

    if (4 == pDesc->numLineArguments)
    {
        ret = cli_parser_comparison_result(pDesc, 1);
        if (ret < 0)
        {
            return ret;
        }

        // Futher line(s) processing required
        if (ret)
        {
            ret = cli_parser_exec_next_block(pDesc, lineNumber + 1, commands);
        }
        else
        {
            ret = cli_parser_skip_next_block(pDesc, lineNumber + 1);
        }
    }
    else
    {
        // Dispatch one line
        ret = cli_parser_dispatch_if_statement(pDesc, 0, commands);
        if (ret > 0)
        {
            ret = lineNumber + 1;
        }
    }

    return ret;
}

static int cli_parser_dispatch_while_statement(CliParserDesc parserDesc,
                                               int si,
                                               Prefix *commands)
{
    int ret;

    do
    {
        ret = cli_parser_comparison_result(parserDesc, si + 1);
        if (ret < 0)
        {
            return ret;
        }
        else if (ret)
        {
            ret = cli_parser_dispatch_all(parserDesc,
                                          si + 4,
                                          commands);
            if (ret <= 0)
            {
                return ret;
            }
        }

    } while (ret > 0);

    return 1;
}

static int cli_parser_exec_while_statement(CliParserDesc pDesc,
                                           int lineNumber,
                                           Prefix *commands)
{
    int result;
    int nextLine = lineNumber;

    if (4 == pDesc->numLineArguments)
    {
        do
        {
            result = cli_parser_comparison_result(pDesc, 1);
            if (result < 0)
            {
                return result;
            }
            else if (result)
            {
                nextLine = cli_parser_exec_next_block(pDesc,
                                                      lineNumber + 1,
                                                      commands);

                // Re-parse condition line to refresh condition variables
                strncpy(pDesc->currentLine,
                        pDesc->cmdCollection.lines[lineNumber],
                        sizeof(pDesc->currentLine) - 1);
                pDesc->currentLine[sizeof(pDesc->currentLine) - 1] = '\0';
                cli_parser_parse_line(pDesc, pDesc->currentLine);
            }
            else if (nextLine == lineNumber)
            {
                nextLine = cli_parser_skip_next_block(pDesc,
                                                      lineNumber + 1);
            }

        } while (result > 0 && nextLine > 0);
    }
    else
    {
        // Dispatch one line
        result = cli_parser_dispatch_while_statement(pDesc, 0, commands);

        nextLine = result <= 0 ? result : (lineNumber + 1);
    }

    return nextLine;
}

static int cli_parser_dispatch_assignment(CliParserDesc parserDesc,
                                          int si,
                                          Prefix *commands)
{
    Value *pRetVal = cli_parser_get(parserDesc, si + 2);

    if (!pRetVal)
    {
        cli_parser_error("assignment: Value expected");
        return -1;
    }

    // Check for simple types assignment
    if (pRetVal->type == VALUE_INT ||
        pRetVal->type == VALUE_FIX ||
        pRetVal->type == VALUE_QSTRING)
    {
        pRetVal = cli_parser_assign(parserDesc, si, pRetVal, 1);
        return (CLI_VAL_IS_ERROR(pRetVal) ? -1 : 1);
    }

    // Get command's execution result
    pRetVal = cli_parser_dispatch(parserDesc, NULL, si + 2, commands);

    // Valid value is expected
    if (!pRetVal || CLI_VAL_IS_ERROR(pRetVal))
    {
        cli_parser_error("assignment: Valid value is expected");
        return -1;
    }

    pRetVal = cli_parser_assign(parserDesc, si, pRetVal, 0);
    return (CLI_VAL_IS_ERROR(pRetVal) ? -1 : 1);
}

static int cli_parser_exec_assignment(CliParserDesc pDesc,
                                      int lineNumber,
                                      Prefix *commands)
{
    int ret = cli_parser_dispatch_assignment(pDesc, 0, commands);

    return (ret <= 0 ? ret : (lineNumber + 1));
}

static int cli_parser_dispatch_return_statement(CliParserDesc parserDesc,
                                                int si,
                                                Prefix *commands)
{
    Value *pArgVal = cli_parser_get(parserDesc, si + 1);

    UNUSED_VAR(commands);

    if (pArgVal)
    {
        if (VALUE_INT == pArgVal->type)
        {
            return pArgVal->v.i;
        }
        else
        {
            cli_parser_error("return: INT argument expected");
        }
    }

    return 0;
}

static int cli_parser_exec_return_statement(CliParserDesc pDesc,
                                            int lineNumber,
                                            Prefix *commands)
{
    UNUSED_VAR(lineNumber);

    return cli_parser_dispatch_return_statement(pDesc,
                                                0,
                                                commands);
}

static int cli_parser_exec_collected_line(CliParserDesc pDesc,
                                          int lineNumber,
                                          Prefix *commands)
{
    int ret;
    int specialIdx;

    // Copy requested line to the separate buffer
    strcpy(pDesc->currentLine, pDesc->cmdCollection.lines[lineNumber]);

    // Process copied line
    ret = cli_parser_parse_line(pDesc, pDesc->currentLine);
    if (ret < 0)
    {
        return ret;
    }
    else if (ret == 0)
    {
        // Empty or commented line
        return (lineNumber + 1);
    }

    if (pDesc->echoCommand)
    {
        cli_log(CLI_LOG_OUTPUT_FILE, "> %s",
                pDesc->cmdCollection.lines[lineNumber]);
    }

    // Check for special statements like "if", "do", "=", etc.
    for (specialIdx = 0;
         specialStatements[specialIdx].statement;
         specialIdx++)
    {
        if (cli_parser_any_string(pDesc,
                                  specialStatements[specialIdx].statementIdx,
                                  specialStatements[specialIdx].statement))
        {
            return specialStatements[specialIdx].exec(pDesc,
                                                      lineNumber,
                                                      commands);
        }
    }

    // Dispatch one line

    ret = cli_parser_dispatch_all(pDesc, 0, commands);

    return (ret <= 0 ? ret : lineNumber + 1);
}

static int cli_parser_exec_next_block(CliParserDesc pDesc,
                                      int lineNumber,
                                      Prefix *commands)
{
    char *cmdLine;
    uint nestingLevel = 0;
    int nextLineNumber = lineNumber;

    do
    {
        // Get collected line by lineNumber
        cmdLine = pDesc->cmdCollection.lines[nextLineNumber];

        if (strequ(cmdLine, CLI_PARSER_BLOCK_BEGIN_QUALIFIER))
        {
            nestingLevel++;
            nextLineNumber++;

            if (pDesc->echoCommand)
            {
                cli_log(CLI_LOG_OUTPUT_FILE, "> %s", cmdLine);
            }
        }
        else if (0 == nestingLevel)
        {
            cli_parser_error("'%s' only expected",
                CLI_PARSER_BLOCK_BEGIN_QUALIFIER);
            nextLineNumber = -1;
        }
        else if (strequ(cmdLine, CLI_PARSER_BLOCK_END_QUALIFIER))
        {
            nestingLevel--;
            nextLineNumber++;

            if (pDesc->echoCommand)
            {
                cli_log(CLI_LOG_OUTPUT_FILE, "> %s", cmdLine);
            }
        }
        else
        {
            nextLineNumber = cli_parser_exec_collected_line(pDesc,
                                                            nextLineNumber,
                                                            commands);
        }

    } while (0 != nestingLevel && nextLineNumber > 0);

    return nextLineNumber;
}

static int cli_parser_skip_next_block(CliParserDesc pDesc,
                                      int lineNumber)
{
    char *cmdLine;
    uint nestingLevel = 0;
    int nextLineNumber = lineNumber;

    do
    {
        // Get collected line by line number
        cmdLine = pDesc->cmdCollection.lines[nextLineNumber];

        if (strequ(cmdLine, CLI_PARSER_BLOCK_BEGIN_QUALIFIER))
        {
            nestingLevel++;
        }
        else if (strequ(cmdLine, CLI_PARSER_BLOCK_END_QUALIFIER))
        {
            nestingLevel--;
        }

        nextLineNumber++;

    } while (0 != nestingLevel);

    return nextLineNumber;
}

static int cli_parser_dispatch_all(CliParserDesc parserDesc,
                                   int si,
                                   Prefix *commands)
{
    int specialIdx;
    Value *pVal;

    // Check for special statements like "if", "do", "=", etc.
    for (specialIdx = 0;
         specialStatements[specialIdx].statement;
         specialIdx++)
    {
        if (cli_parser_any_string(parserDesc,
                                  si + specialStatements[specialIdx].statementIdx,
                                  specialStatements[specialIdx].statement))
        {
            return specialStatements[specialIdx].dispatch(parserDesc,
                                                          si, commands);
        }
    }

    // Dispatch simple commands
    pVal = cli_parser_dispatch(parserDesc, NULL, si, commands);

    return CLI_VAL_IS_ERROR(pVal) ? -1 : 1;
}

static int cli_parser_process_single_line(CliParserDesc pDesc,
                                          char *in,
                                          Prefix *commands)
{
    int rc;

    if (pDesc->echoCommand)
    {
        cli_log(CLI_LOG_OUTPUT_FILE,"> %s", in);
    }

    rc = cli_parser_parse_line(pDesc, in);
    if (rc < 0)
    {
        return rc;
    }
    else if (rc == 0)
    {
        // Empty or commented line. Just skip.
        return 1;
    }

    rc = cli_parser_dispatch_all(pDesc, 0, commands);

    return rc;
}

/************************************************************************
 *                                                                      *
 *            Heap Management                                           *
 *            ===============                                           *
 *                                                                      *
 ************************************************************************/

static void cli_fatal(char *why)
{
    cli_parser_error("The CLI has encountered a fatal error and cannot continue");
    cli_parser_error("    The reason is '%s'", why);

    cli_parser_term();
    cli_log_close();
    exit(1);
}

void *cli_heap_alloc(size_t size)
{
    void *ret = sxe_calloc(1, size);

    if (NULL == ret)
    {
        cli_fatal("Heap allocation failed");
    }

    return ret;
}

/************************************************************************
 *                                                                      *
 *            Parser API functions                                      *
 *            ====================                                      *
 *                                                                      *
 ************************************************************************/

void cli_parser_print_help(void)
{
    int idx;
    size_t cmdLen, cmdLenMax = 0;

    // Calculate max len
    for (idx = 0; specialStatements[idx].statement; idx++)
    {
        cmdLen = strlen(specialStatements[idx].statement);
        if (cmdLen > cmdLenMax)
        {
            cmdLenMax = cmdLen;
        }
    }

    // Print help
    for (idx = 0; specialStatements[idx].statement; idx++)
    {
        cli_print_help_line("%*s %s", cmdLenMax + 1,
                            specialStatements[idx].statement,
                            specialStatements[idx].helpLine);
    }
}

// Main processing entry point
// Returns:
// positive - success (continue)
// zero - normal exit (on "exit" command)
// negative - error
int cli_parser_process_line(CliParserDesc pDesc,
                            char *in,
                            Prefix *commands)
{
    int rc;

    if (NULL == pDesc)
    {
        if (NULL == pDefaultParserDesc)
        {
            cli_parser_error("Parser is not initialized");
            return -1;
        }
        else
        {
            pDesc = pDefaultParserDesc;
        }
    }

    in = cli_strtrim(in);

    rc = cli_parser_preprocess_line(pDesc, in);
    if (rc <= 0)
    {
        return rc;
    }

    // Check command lines collection status
    if (CMD_COLLECT_STATUS_EMPTY == pDesc->cmdCollection.status)
    {
        // Input represents one-line commands chain.
        rc = cli_parser_process_single_line(pDesc, in, commands);
    }
    else if (CMD_COLLECT_STATUS_COLLECTING == pDesc->cmdCollection.status)
    {
        // Command lines block is being collected.
        // Waiting for next line.
        rc = 1;
    }
    else if (CMD_COLLECT_STATUS_COLLECTED == pDesc->cmdCollection.status)
    {
        // Start collected lines processing from the beginning
        rc = cli_parser_exec_collected_line(pDesc, 0, commands);

        pDesc->cmdCollection.status = CMD_COLLECT_STATUS_EMPTY;

        // Check if the whole lines block is successfully executed
        if (rc > 0 && rc != pDesc->cmdCollection.numCollectedLines)
        {
            rc = -1;
        }
    }

    // Special case exit for SMS menu exit control.
    // Not the best... but as of (01/25/2013)
    // the sdk cli has no concept of a modal menu.

    if (rc > 0 && cli_parser_word(pDesc, 0, CLI_PARSER_EXIT_QUALIFIER))
    {
        rc = 0;
    }

    return rc;
}

int cli_parser_word(CliParserDesc pDesc, int ix, char *word)
{
    if (ix >= pDesc->numLineArguments)
    {
        return 0;
    }

    if (pDesc->pline[ix]->type != VALUE_WORD)
    {
        return 0;
    }

    return strequ(pDesc->pline[ix]->v.s, word);
}

char *cli_parser_get_word(CliParserDesc pDesc, int ix)
{
    if (ix >= pDesc->numLineArguments ||
        pDesc->pline[ix]->type != VALUE_WORD)
    {
        return NULL;
    }

    return pDesc->pline[ix]->v.s;
}

char *cli_parser_get_string(CliParserDesc pDesc, int ix)
{
    if (ix >= pDesc->numLineArguments ||
        pDesc->pline[ix]->type != VALUE_STRING)
    {
        return NULL;
    }

    return pDesc->pline[ix]->v.s;
}

char *cli_parser_get_qstring(CliParserDesc pDesc, int ix)
{
    if (ix >= pDesc->numLineArguments ||
        pDesc->pline[ix]->type != VALUE_QSTRING)
    {
        return NULL;
    }

    return pDesc->pline[ix]->v.s;
}

char *cli_parser_get_any_string(CliParserDesc pDesc, int ix)
{
    if (ix >= pDesc->numLineArguments)
        return NULL;

    if (pDesc->pline[ix]->type != VALUE_WORD    &&
        pDesc->pline[ix]->type != VALUE_QSTRING &&
        pDesc->pline[ix]->type != VALUE_STRING)
    {
        return NULL;
    }

    return pDesc->pline[ix]->v.s;
}

int cli_parser_get_fix(CliParserDesc pDesc, int ix, SXMFLOAT *pRet)
{
    if (ix >= pDesc->numLineArguments)
        return 0;

    if (pDesc->pline[ix]->type == VALUE_FIX)
    {
        *pRet = pDesc->pline[ix]->v.f;
    }
    else if (pDesc->pline[ix]->type == VALUE_INT)
    {
        *pRet = (SXMFLOAT)pDesc->pline[ix]->v.i;
    }
    else
    {
        return 0;
    }

    return 1;
}

int cli_parser_any_string(CliParserDesc pDesc, int ix, char *string)
{
    if (ix >= pDesc->numLineArguments)
        return 0;

    if (pDesc->pline[ix]->type != VALUE_WORD    &&
        pDesc->pline[ix]->type != VALUE_QSTRING &&
        pDesc->pline[ix]->type != VALUE_STRING)
    {
        return 0;
    }

    return strequ(pDesc->pline[ix]->v.s, string);
}

int cli_parser_get_int(CliParserDesc pDesc, int ix, int *pRet)
{
    if (ix >= pDesc->numLineArguments)
        return 0;

    if (pDesc->pline[ix]->type != VALUE_INT)
        return 0;

    *pRet = pDesc->pline[ix]->v.i;
    return 1;
}

int cli_parser_get_time_t(CliParserDesc pDesc, int ix, SXMTime_t *pRet)
{
    if (ix >= pDesc->numLineArguments)
        return 0;

    if (pDesc->pline[ix]->type != VALUE_TIME_T)
        return 0;

    *pRet = pDesc->pline[ix]->v.t;
    return 1;
}

typedef struct {
    const char *name;
    SxmDebugArea area;
} CLIParserDebugArea;

typedef struct {
    const char *name;
    SxmDebugType type;
} CLIParserDebugType;

static const CLIParserDebugArea debug_level_areas[] = {
    { "API", SXM_DBG_AREA_API },
    { "USR", SXM_DBG_AREA_USR },
    { "REQ", SXM_DBG_AREA_REQ },
    { "EXT", SXM_DBG_AREA_EXT },
    { "PKT", SXM_DBG_AREA_PKT },
    { "UPD", SXM_DBG_AREA_UPD },
    { "DBF", SXM_DBG_AREA_DBF },
    { "LLI", SXM_DBG_AREA_LLI },
    { "UTL", SXM_DBG_AREA_UTL },
};

static const CLIParserDebugType debug_level_types[] = {
    { "CALL" , SXM_DBG_TYPE_CALL  },
    { "EVENT", SXM_DBG_TYPE_EVENT },
    { "DEBUG", SXM_DBG_TYPE_DEBUG },
    { "ERROR", SXM_DBG_TYPE_ERROR },
    { "WARN" , SXM_DBG_TYPE_WARN  },
    { "DUMP" , SXM_DBG_TYPE_DUMP  },
    { "PLOG" , SXM_DBG_TYPE_PLOG  }
};

int cli_parser_get_debug_level(CliParserDesc pDesc, int ix, int *pRet) {
    int rc;
    /* Here the value can be either int or any string with several
    * words to reflect debug groups and levels
    */
    rc = cli_parser_get_int(pDesc, ix, pRet);
    if (rc == 0) {
        /* try to read this arg as a string */
        char *val = cli_parser_get_any_string(pDesc, ix);
        if ((val != NULL) && (val[0] != '\0')) {
            uint debugLevel = 0;
            SxmDebugArea tArea = SXM_DBG_NUM_AREAS;
            SxmDebugType tType = SXM_DBG_NUM_TYPES;
            char *piter = val, *pstart = val, *pend = val + strlen(val);
            rc = 1;
            /* let's try to parse it as set of debug levels separated by comma */
            for (; (piter <= pend) && (rc != 0); ++piter) {
                if ((*piter == ',') || (*piter == '\0')) {
                    if (piter != pstart) {
                        size_t idx;
                        BOOL bFound = FALSE;
                        *piter = '\0';
                        for (idx = 0U; idx < CLI_ARRAY_SIZE(debug_level_areas); ++idx) {
                            if (strequ(pstart, debug_level_areas[idx].name)) {
                                SXM_DEBUG_ADD_AREA(debugLevel, debug_level_areas[idx].area);
                                tArea = debug_level_areas[idx].area;
                                bFound = TRUE;
                                break;
                            }
                        }
                        if (bFound == FALSE) {
                            for (idx = 0U; idx < CLI_ARRAY_SIZE(debug_level_types); ++idx) {
                                if (strequ(pstart, debug_level_types[idx].name)) {
                                    SXM_DEBUG_ADD_TYPE(debugLevel, debug_level_types[idx].type);
                                    tType = debug_level_types[idx].type;
                                    bFound = TRUE;
                                    break;
                                }
                            }
                        }
                        if (bFound == FALSE) {
                            /* unknown word has been found */
                            rc = 0;
                        }
                    }
                    pstart = piter + 1;
                }
            }
            if (rc == 1) {
                if ((tArea == SXM_DBG_NUM_AREAS) && (tType == SXM_DBG_NUM_TYPES)) {
                    /* both not set - error */
                    rc = 0;
                }
                else {
                    /* if the only areas were requested put all types */
                    if (tArea != SXM_DBG_NUM_AREAS) {
                        SXM_DEBUG_SET_AREA_FOR_ALL_TYPES(debugLevel, tArea);
                    }
                    /* else, the only types were requested put all areas */
                    else {
                        SXM_DEBUG_SET_TYPE_FOR_ALL_AREAS(debugLevel, tType);
                    }

                    *pRet = (int)debugLevel;
                }
            }
        }
    }
    return rc;
}

Value *cli_parser_get_handle(CliParserDesc pDesc, int si)
{
    if (si >= pDesc->numLineArguments)
        return NULL;

    if (pDesc->pline[si]->type != VALUE_HANDLE)
        return NULL;

    return pDesc->pline[si];
}

int cli_parser_get_handle_subtype(CliParserDesc parserDesc, int si,
                                  ValueSubtype subtype, ptr *pHandle)
{
    Value *pVal = cli_parser_get_handle(parserDesc, si);

    if (pVal != NULL)
    {
        if (pVal->subtype == subtype)
        {
            *pHandle = pVal->v.p;
            return 1;
        }
    }

    return 0;
}

Value *cli_parser_get_object(CliParserDesc pDesc, int si)
{
    if (si >= pDesc->numLineArguments)
    {
        return NULL;
    }

    if (pDesc->pline[si]->type != VALUE_OBJECT)
    {
        return NULL;
    }

    return pDesc->pline[si];
}

ptr cli_parser_get_object_subtype(CliParserDesc parserDesc, int si,
                                  ValueSubtype subtype)
{
    Value *pVal = cli_parser_get_object(parserDesc, si);

    if (pVal != NULL)
    {
        if (pVal->subtype == subtype)
        {
            return pVal->v.p;
        }
    }

    return NULL;
}

Value *cli_parser_get(CliParserDesc pDesc, int ix)
{
    if (ix >= pDesc->numLineArguments)
    {
        return NULL;
    }

    if (VALUE_UNDEFINED == pDesc->pline[ix]->type)
    {
        return NULL;
    }

    return pDesc->pline[ix];
}

Value *cli_parser_dispatch(CliParserDesc parserDesc,
                           char *module,
                           int si,
                           Prefix *commands)
{
    int commandIdx;
    Value *pVal = cli_parser_get(parserDesc, si);

    if (!pVal || VALUE_WORD != pVal->type)
    {
        cli_parser_error("Command expected");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    for (commandIdx = 0; commands[commandIdx].prefix; commandIdx++)
    {
        if (cli_parser_word(parserDesc, si, commands[commandIdx].prefix))
        {
            return (*commands[commandIdx].handler)(parserDesc, si + 1);
        }
    }

    if (module != NULL)
    {
        cli_parser_error("'%s' is an unknown '%s' command."
            " Type '%s help' for help",
            cli_parser_get_word(parserDesc, si), module, module);
    }
    else
    {
        cli_parser_error("'%s' is an unknown top-level command."
            " Type 'help' for help",
            cli_parser_get_word(parserDesc, si));
    }

    CLI_RET_ERROR(PARSE_E_ARG);
}

void cli_parser_init(void)
{
    if (NULL == pDefaultParserDesc)
    {
        // Create default descriptor
        pDefaultParserDesc =
            (CliParserDesc)HEAPNEW(struct cli_parser_descriptor);

        // Init random seed
        srand((uint)clock());
    }
}

void cli_parser_term(void)
{
    if (NULL != pDefaultParserDesc)
    {
        // Clean defualt descriptor
        cli_parser_destroy_desc(pDefaultParserDesc);
    }
}

CliParserDesc cli_parser_create_desc(void)
{
    return (CliParserDesc)HEAPNEW(struct cli_parser_descriptor);
}

CliParserDesc cli_parser_new_script_desc(CliParserDesc parserDesc, int si)
{
    CliParserDesc pNewDesc = NULL;
    char *fileName = cli_parser_get_any_string(parserDesc, si);
    Value *pVal = NULL;
    int argIdx = 0;

    if (NULL == fileName)
    {
        cli_parser_error("Script file name expected");
        return NULL;
    }

    // Allocate new descriptor
    pNewDesc = (CliParserDesc)HEAPNEW(struct cli_parser_descriptor);
    pNewDesc->echoCommand = 1;

    // Copy script arguments (arg[0] holds script file name)
    while ((pVal = cli_parser_get(parserDesc, si + argIdx)) != NULL)
    {
        if (argIdx >= CLI_PARSER_NUM_SCRIPT_ARGUMENTS_MAX)
        {
            cli_parser_error("Exceeded number of script arguments (%d >= %d)",
                             argIdx, CLI_PARSER_NUM_SCRIPT_ARGUMENTS_MAX);
            cli_parser_destroy_desc(pNewDesc);
            return NULL;
        }

        // Copy value
        pVal = value_copy(&pNewDesc->scriptArgs[argIdx++], pVal);
        if (NULL == pVal)
        {
            cli_parser_destroy_desc(pNewDesc);
            return NULL;
        }
    }

    return pNewDesc;
}

void cli_parser_destroy_desc(CliParserDesc pDesc)
{
    int idx;
    Symbol *pRoot;
    Symbol *pNext;

    if (NULL == pDesc)
    {
        cli_parser_error("Try to destroy NULL CliParserDesc object");
        return;
    }

    // Check if commands collection is in progress
    if (CMD_COLLECT_STATUS_COLLECTING == pDesc->cmdCollection.status)
    {
        cli_parser_error("Script is incomplete (more lines expected)");
    }

    // Release script arguments
    for (idx = 0; idx < CLI_PARSER_NUM_SCRIPT_ARGUMENTS_MAX; idx++)
    {
        value_release(&pDesc->scriptArgs[idx]);
    }

    // Release instantiated variables
    for (idx = 0; idx < CLI_PARSER_NUM_SYMBOLS_MAX; idx++)
    {
        pRoot = pDesc->symbols[idx];
        while (pRoot)
        {
            pNext = pRoot->link;

            value_release(&pRoot->v);
            sxe_free(pRoot);

            pRoot = pNext;
        }
    }

    sxe_free(pDesc);
}

char *cli_parser_get_filename(CliParserDesc pDesc)
{
    // Argument 0 holds script's filename
    Value *arg0 = &pDesc->scriptArgs[0];

    if (arg0->type != VALUE_WORD   &&
        arg0->type != VALUE_STRING &&
        arg0->type != VALUE_QSTRING)
    {
        return NULL;
    }

    return arg0->v.s;
}

/************************************************************************
 *                                                                      *
 *            Helper Routines                                           *
 *            ===============                                           *
 *                                                                      *
 *    These are wrapped by the macros that make the command parsers     *
 *    easier to read                                                    *
 *                                                                      *
 ************************************************************************/

static char *arg_index[] = {
    "first", "second", "third", "fourth", "fifth", "sixth", "seventh", "eighth", "ninth"
};

Value *cli_parser_int_return(CliParserDesc pDesc, int rc)
{
    pDesc->returnValue.type = VALUE_INT;
    pDesc->returnValue.subtype = VALUE_OBJECT_UNDEFINED;
    pDesc->returnValue.v.i = rc;

    return &pDesc->returnValue;
}

Value *cli_parser_time_t_return(CliParserDesc pDesc, SXMTime_t rc)
{
    pDesc->returnValue.type = VALUE_TIME_T;
    pDesc->returnValue.subtype = VALUE_OBJECT_UNDEFINED;
    pDesc->returnValue.v.t = rc;

    return &pDesc->returnValue;
}

Value *cli_parser_handle_return(CliParserDesc pDesc,
                                ValueSubtype subtype,
                                ptr handle)
{
    pDesc->returnValue.type = VALUE_HANDLE;
    pDesc->returnValue.subtype = subtype;
    pDesc->returnValue.v.p = handle;

    return &pDesc->returnValue;
}

Value *cli_parser_object_return(CliParserDesc pDesc,
                                ValueSubtype subtype,
                                ptr pObject)
{
    pDesc->returnValue.type = VALUE_OBJECT;
    pDesc->returnValue.subtype = subtype;
    pDesc->returnValue.v.p = pObject;

    return &pDesc->returnValue;
}

Value *cli_parser_array_return(CliParserDesc pDesc,
                               Array *pArray)
{
    pDesc->returnValue.type = VALUE_ARRAY;
    pDesc->returnValue.subtype = VALUE_OBJECT_UNDEFINED;
    pDesc->returnValue.v.p = (ptr)pArray;

    return &pDesc->returnValue;
}

Value *cli_parser_err_return(CliParserDesc pDesc, int rc)
{
    pDesc->returnValue.type = VALUE_ERROR;
    pDesc->returnValue.subtype = VALUE_OBJECT_UNDEFINED;
    pDesc->returnValue.v.i = rc;

    return &pDesc->returnValue;
}

int cli_parser_arg_handle(CliParserDesc parserDesc,
                          int si,
                          int ix,
                          char *cmdName,
                          char *valueName,
                          ValueSubtype subtype,
                          ptr *ret)
{
    if (0 == cli_parser_get_handle_subtype(parserDesc,
                                           si + ix,
                                           subtype, ret))
    {
        cli_parser_error("%s: %s argument must be %s",
                         cmdName, arg_index[ix], valueName);
        return 0;
    }

    return 1;
}

int cli_parser_arg_int(CliParserDesc parserDesc,
                       int si,
                       int ix,
                       char *cmdName,
                       char *valueName,
                       int *ret)
{
    if (cli_parser_get_int(parserDesc, si + ix, ret) == 0)
    {
        cli_parser_error("%s: %s argument must be int %s",
                         cmdName, arg_index[ix], valueName);
        return 0;
    }

    return 1;
}

int cli_parser_arg_word(CliParserDesc parserDesc,
                        int si,
                        int ix,
                        char *cmdName,
                        char *valueName,
                        char **ret)
{
    if ((*ret = cli_parser_get_word(parserDesc, si + ix)) == NULL)
    {
        cli_parser_error("%s: %s argument must be a single word %s",
                         cmdName, arg_index[ix], valueName);
        return 0;
    }

    return 1;
}

int cli_parser_arg_qstring(CliParserDesc parserDesc,
                           int si,
                           int ix,
                           char *cmdName,
                           char *valueName,
                           char **ret)
{
    if ((*ret = cli_parser_get_qstring(parserDesc, si + ix)) == NULL)
    {
        cli_parser_error("%s: %s argument must be a quoted string %s",
                         cmdName, arg_index[ix], valueName);
        return 0;
    }

    return 1;
}

int cli_parser_arg_array(CliParserDesc parserDesc,
                         int si,
                         int ix,
                         char *cmdName,
                         char *valueName,
                         Array **ret)
{
    Value *obj = cli_parser_get(parserDesc, si + ix);

    if (obj == NULL || obj->type != VALUE_ARRAY)
    {
        cli_parser_error("%s: %s argument must be array %s",
                         cmdName, arg_index[ix], valueName);
        return 0;
    }

    *ret = (Array*)obj->v.p;

    return 1;
}

int cli_parser_arg_debug_level(CliParserDesc parserDesc,
                       int si,
                       int ix,
                       char *cmdName,
                       char *valueName,
                       int *ret)
{
    if (cli_parser_get_debug_level(parserDesc, si + ix, ret) == 0)
    {
        cli_parser_error("%s: %s argument must be int or any string %s",
                         cmdName, arg_index[ix], valueName);
        return 0;
    }

    return 1;
}
