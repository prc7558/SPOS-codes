
#include <iostream>
#include <string>
#include <vector>
#include <map>
#include <sstream>
#include <algorithm>

using namespace std;


// MACHINE OPCODE TABLE
map<string, string> MOT;

// REGISTER AND CONDITION CODES
map<string, string> REG;

// SYMBOL TABLE
vector<string> symtab;
vector<int> symaddr;

// LITERAL TABLE
vector<string> littab;
vector<int> litaddr;

// POOL TABLE AND INTERMEDIATE CODE
vector<int> pooltab;
vector<string> IC;

// LOCATION COUNTER AND CURRENT POOL
int lc = 0;
int pool = 0;


// INITIALIZE OPCODE AND REGISTER TABLES
void initialize()
{
    // IMPERATIVE STATEMENTS
    MOT["STOP"]  = "(IS,00)";
    MOT["ADD"]   = "(IS,01)";
    MOT["SUB"]   = "(IS,02)";
    MOT["MULT"]  = "(IS,03)";
    MOT["MOVER"] = "(IS,04)";
    MOT["MOVEM"] = "(IS,05)";
    MOT["COMP"]  = "(IS,06)";
    MOT["BC"]    = "(IS,07)";
    MOT["DIV"]   = "(IS,08)";
    MOT["READ"]  = "(IS,09)";
    MOT["PRINT"] = "(IS,10)";

    // ASSEMBLER DIRECTIVES
    MOT["START"]  = "(AD,01)";
    MOT["END"]    = "(AD,02)";
    MOT["ORIGIN"] = "(AD,03)";
    MOT["EQU"]    = "(AD,04)";
    MOT["LTORG"]  = "(AD,05)";

    // DECLARATIVE STATEMENTS
    MOT["DS"] = "(DL,01)";
    MOT["DC"] = "(DL,02)";

    // REGISTERS
    REG["AREG"] = "(RG,01)";
    REG["BREG"] = "(RG,02)";
    REG["CREG"] = "(RG,03)";
    REG["DREG"] = "(RG,04)";

    // CONDITION CODES
    REG["LT"]  = "(CC,01)";
    REG["LE"]  = "(CC,02)";
    REG["EQ"]  = "(CC,03)";
    REG["GT"]  = "(CC,04)";
    REG["GE"]  = "(CC,05)";
    REG["ANY"] = "(CC,06)";
}


// RETURN INPUT ASSEMBLY PROGRAM
vector<string> getProgram()
{
    return {
        "START 100",
        "READ A",
        "MOVER AREG, ='5'",
        "MOVEM AREG, B",
        "LOOP ADD AREG, ='1'",
        "SUB BREG, ='2'",
        "LTORG",
        "MOVER CREG, A",
        "MULT CREG, B",
        "DIV CREG, ='2'",
        "COMP AREG, B",
        "BC LT, LOOP",
        "MOVEM CREG, B",
        "PRINT B",
        "STOP",
        "NEXT EQU LOOP",
        "ORIGIN NEXT+15",
        "A DS 1",
        "B DC 10",
        "END"
    };
}


// SPLIT STATEMENT INTO WORDS
vector<string> splitLine(string line)
{
    // Replace commas with spaces
    replace(line.begin(), line.end(), ',', ' ');

    stringstream ss(line);

    vector<string> parts;
    string word;

    // Read one word at a time
    while (ss >> word)
    {
        parts.push_back(word);
    }

    return parts;
}


// CHECK WHETHER STRING IS A NUMBER
bool isNumber(string str)
{
    if (str.empty())
        return false;

    int i = 0;

    // Allow negative numbers
    if (str[0] == '-')
        i = 1;

    if (i == str.size())
        return false;

    for (; i < str.size(); i++)
    {
        if (str[i] < '0' || str[i] > '9')
            return false;
    }

    return true;
}


// FIND SYMBOL INDEX
int findSymbol(string symbol)
{
    for (int i = 0; i < symtab.size(); i++)
    {
        if (symtab[i] == symbol)
            return i;
    }

    return -1;
}


// ADD SYMBOL AND RETURN INDEX
int addSymbol(string symbol)
{
    int index = findSymbol(symbol);

    // Return index if symbol already exists
    if (index != -1)
        return index;

    // Add new symbol with unknown address
    symtab.push_back(symbol);
    symaddr.push_back(-1);

    return symtab.size() - 1;
}


// ADD LITERAL AND RETURN INDEX
int addLiteral(string literal)
{
    // Search only in current pool
    for (int i = pool; i < littab.size(); i++)
    {
        if (littab[i] == literal)
            return i;
    }

    // Add new literal with unknown address
    littab.push_back(literal);
    litaddr.push_back(-1);

    return littab.size() - 1;
}


// ALLOCATE PENDING LITERALS
void assignLiterals()
{
    // Store starting index of current pool
    if (pool < littab.size())
        pooltab.push_back(pool + 1);

    // Assign addresses to pending literals
    for (int i = pool; i < littab.size(); i++)
    {
        litaddr[i] = lc;

        // Convert ='5' into 5
        string value = "";

        for (char ch : littab[i])
        {
            if (ch != '=' && ch != '\'')
                value += ch;
        }

        IC.push_back(to_string(lc)
                     + "\t(DL,02) (C," + value + ")");

        lc++;
    }

    // Starting index of next pool
    pool = littab.size();
}


// EVALUATE ORIGIN AND EQU EXPRESSIONS
int evaluate(string exp)
{
    // Direct numerical address
    if (isNumber(exp))
        return stoi(exp);

    // Symbol + Constant
    if (exp.find('+') != string::npos)
    {
        int pos = exp.find('+');

        string symbol = exp.substr(0, pos);
        int value = stoi(exp.substr(pos + 1));

        return symaddr[findSymbol(symbol)] + value;
    }

    // Symbol - Constant
    if (exp.find('-') != string::npos)
    {
        int pos = exp.find('-');

        string symbol = exp.substr(0, pos);
        int value = stoi(exp.substr(pos + 1));

        return symaddr[findSymbol(symbol)] - value;
    }

    // Direct symbol address
    return symaddr[findSymbol(exp)];
}


// CONVERT OPERAND INTO INTERMEDIATE CODE
string operand(string op)
{
    // Register or condition code
    if (REG.count(op))
        return REG[op];

    // Literal
    if (op[0] == '=')
        return "(L," + to_string(addLiteral(op) + 1) + ")";

    // Constant
    if (isNumber(op))
        return "(C," + op + ")";

    // Symbol
    return "(S," + to_string(addSymbol(op) + 1) + ")";
}


// PASS 1 OF ASSEMBLER
void pass1(const vector<string>& program)
{
    for (string line : program)
    {
        // Split statement into words
        vector<string> p = splitLine(line);

        // Ignore empty lines
        if (p.empty())
            continue;

        int i = 0;
        int label = -1;

        // Identify label if present
        if (!MOT.count(p[0]))
        {
            label = addSymbol(p[0]);
            symaddr[label] = lc;

            i++;
        }

        // Get opcode and its intermediate code
        string op = p[i];
        string code = MOT[op];


        // SET LOCATION COUNTER
        if (op == "START" || op == "ORIGIN")
        {
            lc = evaluate(p[i+1]);

            IC.push_back("-\t" + code
                         + " (C," + to_string(lc) + ")");
        }


        // ASSIGN ADDRESS TO SYMBOL
        else if (op == "EQU")
        {
            int addr = evaluate(p[i+1]);

            symaddr[label] = addr;

            IC.push_back("-\t" + code
                         + " (C," + to_string(addr) + ")");
        }


        // ALLOCATE PENDING LITERALS
        else if (op == "LTORG" || op == "END")
        {
            IC.push_back("-\t" + code);

            assignLiterals();

            if (op == "END")
                return;
        }


        // DECLARE OR RESERVE MEMORY
        else if (op == "DS" || op == "DC")
        {
            int value = stoi(p[i+1]);

            IC.push_back(to_string(lc) + "\t" + code
                         + " (C," + to_string(value) + ")");

            if (op == "DS")
                lc += value;
            else
                lc++;
        }


        // IMPERATIVE STATEMENTS
        else
        {
            // Convert all operands into IC
            for (int j = i+1; j < p.size(); j++)
            {
                code += " " + operand(p[j]);
            }

            IC.push_back(to_string(lc) + "\t" + code);

            lc++;
        }
    }
}


// DISPLAY ALL TABLES AND INTERMEDIATE CODE
void display()
{
    // SYMBOL TABLE
    cout << "\nSYMBOL TABLE\n";
    cout << "Index\tSymbol\tAddress\n";

    for (int i = 0; i < symtab.size(); i++)
    {
        cout << i+1 << "\t"
             << symtab[i] << "\t"
             << symaddr[i] << endl;
    }


    // LITERAL TABLE
    cout << "\nLITERAL TABLE\n";
    cout << "Index\tLiteral\tAddress\n";

    for (int i = 0; i < littab.size(); i++)
    {
        cout << i+1 << "\t"
             << littab[i] << "\t"
             << litaddr[i] << endl;
    }


    // POOL TABLE
    cout << "\nPOOL TABLE\n";
    cout << "Pool\tIndex\n";

    for (int i = 0; i < pooltab.size(); i++)
    {
        cout << i+1 << "\t"
             << pooltab[i] << endl;
    }


    // INTERMEDIATE CODE
    cout << "\nINTERMEDIATE CODE\n";
    cout << "LC\tCode\n";

    for (string code : IC)
    {
        cout << code << endl;
    }
}


// ENTRY POINT FUNCTION
int main()
{
    initialize();

    vector<string> program = getProgram();

    pass1(program);

    display();

    return 0;
}
