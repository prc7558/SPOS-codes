package pass1;

import java.util.*;

public class Pass1Assembler
{
    // MACHINE OPCODE TABLE
    static Map<String, String> MOT = new HashMap<>();

    // REGISTER AND CONDITION CODES
    static Map<String, String> REG = new HashMap<>();

    // SYMBOL TABLE
    static List<String> symtab = new ArrayList<>();
    static List<Integer> symaddr = new ArrayList<>();

    // LITERAL TABLE
    static List<String> littab = new ArrayList<>();
    static List<Integer> litaddr = new ArrayList<>();

    // POOL TABLE AND INTERMEDIATE CODE
    static List<Integer> pooltab = new ArrayList<>();
    static List<String> IC = new ArrayList<>();

    // LOCATION COUNTER AND CURRENT POOL START INDEX
    static int lc = 0;
    static int pool = 0;


    // ENTRY POINT FUNCTION
    public static void main(String[] args)
    {
        initialize();

        String[] program = getProgram();

        pass1(program);

        display();
    }


    // INITIALIZE OPCODE AND REGISTER TABLES
    static void initialize()
    {
        // IMPERATIVE STATEMENTS
        MOT.put("STOP",  "(IS,00)");
        MOT.put("ADD",   "(IS,01)");
        MOT.put("SUB",   "(IS,02)");
        MOT.put("MULT",  "(IS,03)");
        MOT.put("MOVER", "(IS,04)");
        MOT.put("MOVEM", "(IS,05)");
        MOT.put("COMP",  "(IS,06)");
        MOT.put("BC",    "(IS,07)");
        MOT.put("DIV",   "(IS,08)");
        MOT.put("READ",  "(IS,09)");
        MOT.put("PRINT", "(IS,10)");

        // ASSEMBLER DIRECTIVES
        MOT.put("START",  "(AD,01)");
        MOT.put("END",    "(AD,02)");
        MOT.put("ORIGIN", "(AD,03)");
        MOT.put("EQU",    "(AD,04)");
        MOT.put("LTORG",  "(AD,05)");

        // DECLARATIVE STATEMENTS
        MOT.put("DS", "(DL,01)");
        MOT.put("DC", "(DL,02)");

        // REGISTERS
        REG.put("AREG", "(RG,01)");
        REG.put("BREG", "(RG,02)");
        REG.put("CREG", "(RG,03)");
        REG.put("DREG", "(RG,04)");

        // CONDITION CODES
        REG.put("LT",  "(CC,01)");
        REG.put("LE",  "(CC,02)");
        REG.put("EQ",  "(CC,03)");
        REG.put("GT",  "(CC,04)");
        REG.put("GE",  "(CC,05)");
        REG.put("ANY", "(CC,06)");
    }


    // RETURN INPUT ASSEMBLY PROGRAM
    static String[] getProgram()
    {

        return new String[]{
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


    // ADD SYMBOL AND RETURN INDEX
    static int addSymbol(String symbol)
    {
        // Add only if symbol does not exist
        if (!symtab.contains(symbol))
        {
            symtab.add(symbol);
            symaddr.add(-1);
        }

        return symtab.indexOf(symbol);
    }


    // ADD LITERAL AND RETURN INDEX
    static int addLiteral(String literal)
    {
        // Search for literal in current pool
        for (int i = pool; i < littab.size(); i++)
        {
            if (littab.get(i).equals(literal))
                return i;
        }

        // Add new literal with unknown address
        littab.add(literal);
        litaddr.add(-1);

        return littab.size() - 1;
    }


    // ALLOCATE PENDING LITERALS
    static void assignLiterals()
    {
        // Add current pool's starting index
        if (pool < littab.size())
            pooltab.add(pool + 1);

        // Assign addresses to pending literals
        for (int i = pool; i < littab.size(); i++)
        {
            litaddr.set(i, lc);

            // Convert ='5' into 5
            String value = littab.get(i)
                    .replace("=", "").replace("'", "");

            IC.add(lc + "\t(DL,02) (C," + value + ")");

            lc++;
        }

        // Set starting index of next pool
        pool = littab.size();
    }


    // EVALUATE ORIGIN AND EQU EXPRESSIONS
    static int evaluate(String exp)
    {
        // Direct numerical address
        if (exp.matches("-?\\d+"))
            return Integer.parseInt(exp);

        // Symbol + Constant
        if (exp.contains("+"))
        {
            String[] p = exp.split("\\+");

            return symaddr.get(symtab.indexOf(p[0]))
                    + Integer.parseInt(p[1]);
        }

        // Symbol - Constant
        if (exp.contains("-"))
        {
            String[] p = exp.split("-");

            return symaddr.get(symtab.indexOf(p[0]))
                    - Integer.parseInt(p[1]);
        }

        // Direct symbol address
        return symaddr.get(symtab.indexOf(exp));
    }


    // CONVERT OPERAND INTO INTERMEDIATE CODE
    static String operand(String op)
    {
        // Register or condition code
        if (REG.containsKey(op))
            return REG.get(op);

        // Literal
        if (op.startsWith("="))
            return "(L," + (addLiteral(op) + 1) + ")";

        // Constant
        if (op.matches("-?\\d+"))
            return "(C," + op + ")";

        // Symbol
        return "(S," + (addSymbol(op) + 1) + ")";
    }


    // PASS 1 OF ASSEMBLER
    static void pass1(String[] program)
    {
        for (String line : program)
        {
            // Ignore empty lines
            if (line.trim().isEmpty())
                continue;

            // Split statement using spaces and commas
            String[] p = line.trim().split("[,\\s]+");

            int i = 0;
            int label = -1;

            // Identify label if present
            if (!MOT.containsKey(p[0]))
            {
                label = addSymbol(p[0]);
                symaddr.set(label, lc);
                i++;
            }

            // Get opcode and its intermediate code
            String op = p[i];
            StringBuilder code = new StringBuilder(MOT.get(op));

            switch (op)
            {
                // SET LOCATION COUNTER
                case "START":
                case "ORIGIN":

                    lc = evaluate(p[i+1]);

                    IC.add("-\t" + code + " (C," + lc + ")");
                    break;


                // ASSIGN ADDRESS TO SYMBOL
                case "EQU":

                    int addr = evaluate(p[i+1]);

                    symaddr.set(label, addr);

                    IC.add("-\t" + code + " (C," + addr + ")");
                    break;


                // ALLOCATE PENDING LITERALS
                case "LTORG":
                case "END":

                    IC.add("-\t" + code);

                    assignLiterals();

                    if (op.equals("END"))
                        return;

                    break;


                // DECLARE OR RESERVE MEMORY
                case "DS":
                case "DC":

                    int value = Integer.parseInt(p[i+1]);

                    IC.add(lc + "\t" + code + " (C," + value + ")");

                    if (op.equals("DS"))
                        lc += value;
                    else
                        lc++;

                    break;


                // IMPERATIVE STATEMENTS
                default:

                    // Convert all operands into IC
                    for (int j = i+1; j < p.length; j++)
                    {
                        code.append(" ").append(operand(p[j]));
                    }

                    IC.add(lc + "\t" + code);

                    lc++;
            }
        }
    }


    // DISPLAY ALL TABLES AND INTERMEDIATE CODE
    static void display()
    {
        // SYMBOL TABLE
        System.out.println("\nSYMBOL TABLE");
        System.out.println("Index\tSymbol\tAddress");

        for (int i = 0; i < symtab.size(); i++)
        {
            System.out.println((i+1) + "\t" +
                    symtab.get(i) + "\t" + symaddr.get(i));
        }


        // LITERAL TABLE
        System.out.println("\nLITERAL TABLE");
        System.out.println("Index\tLiteral\tAddress");

        for (int i = 0; i < littab.size(); i++)
        {
            System.out.println((i+1) + "\t" +
                    littab.get(i) + "\t" + litaddr.get(i));
        }


        // POOL TABLE
        System.out.println("\nPOOL TABLE");
        System.out.println("Pool\tIndex");

        for (int i = 0; i < pooltab.size(); i++)
        {
            System.out.println((i+1) + "\t" + pooltab.get(i));
        }


        // INTERMEDIATE CODE
        System.out.println("\nINTERMEDIATE CODE");
        System.out.println("LC\tCode");

        for (String code : IC)
        {
            System.out.println(code);
        }
    }
}