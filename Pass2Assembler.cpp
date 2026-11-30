
#include <iostream>
#include <string>
#include <vector>
#include <sstream>

using namespace std;


// SYMBOL AND LITERAL ADDRESSES
vector<int> symaddr;
vector<int> litaddr;

// INTERMEDIATE CODE AND MACHINE CODE
vector<string> IC;
vector<string> MC;


// INPUT SYMBOL AND LITERAL TABLE ADDRESSES
void initialize()
{
    // SYMBOL TABLE
    symaddr.push_back(118);    // A
    symaddr.push_back(119);    // B
    symaddr.push_back(103);    // LOOP
    symaddr.push_back(103);    // NEXT

    // LITERAL TABLE
    litaddr.push_back(105);    // ='5'
    litaddr.push_back(106);    // ='1'
    litaddr.push_back(107);    // ='2'
    litaddr.push_back(120);    // ='2'
}


// INPUT INTERMEDIATE CODE
void getProgram()
{
    IC = {
        "- (AD,01) (C,100)",
        "100 (IS,09) (S,1)",
        "101 (IS,04) (RG,01) (L,1)",
        "102 (IS,05) (RG,01) (S,2)",
        "103 (IS,01) (RG,01) (L,2)",
        "104 (IS,02) (RG,02) (L,3)",
        "- (AD,05)",
        "105 (DL,02) (C,5)",
        "106 (DL,02) (C,1)",
        "107 (DL,02) (C,2)",
        "108 (IS,04) (RG,03) (S,1)",
        "109 (IS,03) (RG,03) (S,2)",
        "110 (IS,08) (RG,03) (L,4)",
        "111 (IS,06) (RG,01) (S,2)",
        "112 (IS,07) (CC,01) (S,3)",
        "113 (IS,05) (RG,03) (S,2)",
        "114 (IS,10) (S,2)",
        "115 (IS,00)",
        "- (AD,04) (C,103)",
        "- (AD,03) (C,118)",
        "118 (DL,01) (C,1)",
        "119 (DL,02) (C,10)",
        "- (AD,02)",
        "120 (DL,02) (C,2)"
    };
}


// SPLIT STATEMENT INTO WORDS
vector<string> splitLine(string line)
{
    stringstream ss(line);

    vector<string> parts;
    string word;

    while (ss >> word)
    {
        parts.push_back(word);
    }

    return parts;
}


// SEPARATE TYPE AND VALUE
vector<string> splitCode(string code)
{
    // Example: (IS,04) becomes IS and 04
    int pos = code.find(',');

    string type = code.substr(1, pos - 1);

    string value = code.substr(pos + 1,
                               code.size() - pos - 2);

    return {type, value};
}


// PASS 2 OF ASSEMBLER
void pass2()
{
    for (string line : IC)
    {
        // Split statement into words
        vector<string> p = splitLine(line);

        // Ignore empty lines
        if (p.empty())
            continue;

        string lc = p[0];

        // Identify statement type and opcode
        vector<string> instruction = splitCode(p[1]);

        string type = instruction[0];
        string opcode = instruction[1];


        // ASSEMBLER DIRECTIVES
        if (type == "AD")
        {
            // No machine code is generated
            continue;
        }


        // DECLARATIVE STATEMENTS
        else if (type == "DL")
        {
            int value = stoi(splitCode(p[2])[1]);

            // DS: Reserve memory
            if (opcode == "01")
            {
                for (int i = 0; i < value; i++)
                {
                    int addr = stoi(lc) + i;

                    MC.push_back(to_string(addr)
                                 + "\t--\t--\t---");
                }
            }

            // DC: Store constant
            else if (opcode == "02")
            {
                MC.push_back(lc + "\t00\t0\t"
                             + to_string(value));
            }
        }


        // IMPERATIVE STATEMENTS
        else if (type == "IS")
        {
            int reg = 0;
            int address = 0;

            // Process all operands
            for (int i = 2; i < p.size(); i++)
            {
                vector<string> op = splitCode(p[i]);

                string opType = op[0];
                int num = stoi(op[1]);


                // Register or condition code
                if (opType == "RG" || opType == "CC")
                {
                    reg = num;
                }


                // Symbol address
                else if (opType == "S")
                {
                    address = symaddr[num - 1];
                }


                // Literal address
                else if (opType == "L")
                {
                    address = litaddr[num - 1];
                }


                // Direct constant
                else if (opType == "C")
                {
                    address = num;
                }
            }

            // Generate machine code
            MC.push_back(lc + "\t" + opcode + "\t"
                         + to_string(reg) + "\t"
                         + to_string(address));
        }
    }
}


// DISPLAY INPUT AND OUTPUT
void display()
{
    // SYMBOL TABLE
    cout << "\nSYMBOL TABLE\n";
    cout << "Index\tAddress\n";

    for (int i = 0; i < symaddr.size(); i++)
    {
        cout << i+1 << "\t"
             << symaddr[i] << endl;
    }


    // LITERAL TABLE
    cout << "\nLITERAL TABLE\n";
    cout << "Index\tAddress\n";

    for (int i = 0; i < litaddr.size(); i++)
    {
        cout << i+1 << "\t"
             << litaddr[i] << endl;
    }


    // INTERMEDIATE CODE
    cout << "\nINTERMEDIATE CODE\n";

    for (string code : IC)
    {
        cout << code << endl;
    }


    // MACHINE CODE
    cout << "\nMACHINE CODE\n";
    cout << "LC\tOpcode\tReg/CC\tAddress\n";

    for (string code : MC)
    {
        cout << code << endl;
    }
}


// ENTRY POINT FUNCTION
int main()
{
    initialize();

    getProgram();

    pass2();

    display();

    return 0;
}
