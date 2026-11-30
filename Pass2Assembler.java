package pass2;

import java.util.*;

public class Pass2Assembler
{
    // SYMBOL AND LITERAL ADDRESSES
    static List<Integer> symaddr = new ArrayList<>();
    static List<Integer> litaddr = new ArrayList<>();

    // INTERMEDIATE CODE AND MACHINE CODE
    static List<String> IC = new ArrayList<>();
    static List<String> MC = new ArrayList<>();


    // MAIN FUNCTION
    public static void main(String[] args)
    {
        initialize();

        getProgram();

        pass2();

        display();
    }


    // INPUT SYMBOL AND LITERAL TABLE ADDRESSES
    static void initialize()
    {
        // SYMBOL TABLE
        symaddr.add(118);    // A
        symaddr.add(119);    // B
        symaddr.add(103);    // LOOP
        symaddr.add(103);    // NEXT

        // LITERAL TABLE
        litaddr.add(105);    // ='5'
        litaddr.add(106);    // ='1'
        litaddr.add(107);    // ='2'
        litaddr.add(120);    // ='2'
    }


    // INPUT INTERMEDIATE CODE
    static void getProgram()
    {
        IC.add("- (AD,01) (C,100)");
        IC.add("100 (IS,09) (S,1)");
        IC.add("101 (IS,04) (RG,01) (L,1)");
        IC.add("102 (IS,05) (RG,01) (S,2)");
        IC.add("103 (IS,01) (RG,01) (L,2)");
        IC.add("104 (IS,02) (RG,02) (L,3)");
        IC.add("- (AD,05)");
        IC.add("105 (DL,02) (C,5)");
        IC.add("106 (DL,02) (C,1)");
        IC.add("107 (DL,02) (C,2)");
        IC.add("108 (IS,04) (RG,03) (S,1)");
        IC.add("109 (IS,03) (RG,03) (S,2)");
        IC.add("110 (IS,08) (RG,03) (L,4)");
        IC.add("111 (IS,06) (RG,01) (S,2)");
        IC.add("112 (IS,07) (CC,01) (S,3)");
        IC.add("113 (IS,05) (RG,03) (S,2)");
        IC.add("114 (IS,10) (S,2)");
        IC.add("115 (IS,00)");
        IC.add("- (AD,04) (C,103)");
        IC.add("- (AD,03) (C,118)");
        IC.add("118 (DL,01) (C,1)");
        IC.add("119 (DL,02) (C,10)");
        IC.add("- (AD,02)");
        IC.add("120 (DL,02) (C,2)");
    }


    // SEPARATE TYPE AND VALUE
    static String[] splitCode(String code)
    {
        // Example: (IS,04) becomes IS and 04
        return code.replace("(", "")
                .replace(")", "")
                .split(",");
    }


    // PASS 2 OF ASSEMBLER
    static void pass2()
    {
        for (String line : IC)
        {
            // Ignore empty lines
            if (line.trim().isEmpty())
                continue;

            // Split statement into words
            String[] p = line.trim().split("\\s+");

            String lc = p[0];

            // Identify statement type and opcode
            String[] instruction = splitCode(p[1]);

            String type = instruction[0];
            String opcode = instruction[1];


            switch (type)
            {
                // ASSEMBLER DIRECTIVES
                case "AD":

                    // No machine code is generated
                    break;


                // DECLARATIVE STATEMENTS
                case "DL":

                    int value = Integer.parseInt(splitCode(p[2])[1]);

                    // DS: Reserve memory
                    if (opcode.equals("01"))
                    {
                        for (int i = 0; i < value; i++)
                        {
                            int addr = Integer.parseInt(lc) + i;

                            MC.add(addr + "\t--\t--\t---");
                        }
                    }

                    // DC: Store constant
                    else if (opcode.equals("02"))
                    {
                        MC.add(lc + "\t00\t0\t" + value);
                    }

                    break;


                // IMPERATIVE STATEMENTS
                case "IS":

                    int reg = 0;
                    int address = 0;

                    // Process all operands
                    for (int i = 2; i < p.length; i++)
                    {
                        String[] op = splitCode(p[i]);

                        String opType = op[0];
                        int num = Integer.parseInt(op[1]);

                        switch (opType)
                        {
                            // Register or condition code
                            case "RG":
                            case "CC":

                                reg = num;
                                break;

                            // Symbol address
                            case "S":

                                address = symaddr.get(num - 1);
                                break;

                            // Literal address
                            case "L":

                                address = litaddr.get(num - 1);
                                break;

                            // Direct constant
                            case "C":

                                address = num;
                                break;
                        }
                    }

                    // Generate machine code
                    MC.add(lc + "\t" + opcode + "\t"
                            + reg + "\t" + address);

                    break;
            }
        }
    }


    // DISPLAY INPUT AND OUTPUT
    static void display()
    {
        // SYMBOL TABLE
        System.out.println("\nSYMBOL TABLE");
        System.out.println("Index\tAddress");

        for (int i = 0; i < symaddr.size(); i++)
        {
            System.out.println((i+1) + "\t" + symaddr.get(i));
        }


        // LITERAL TABLE
        System.out.println("\nLITERAL TABLE");
        System.out.println("Index\tAddress");

        for (int i = 0; i < litaddr.size(); i++)
        {
            System.out.println((i+1) + "\t" + litaddr.get(i));
        }


        // INTERMEDIATE CODE
        System.out.println("\nINTERMEDIATE CODE");

        for (String code : IC)
        {
            System.out.println(code);
        }


        // MACHINE CODE
        System.out.println("\nMACHINE CODE");
        System.out.println("LC\tOpcode\tReg/CC\tAddress");

        for (String code : MC)
        {
            System.out.println(code);
        }
    }
}