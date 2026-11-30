
# SYMBOL AND LITERAL ADDRESSES
symaddr = [118, 119, 103, 103]
litaddr = [105, 106, 107, 120]

# INTERMEDIATE CODE
IC = [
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
]

# MACHINE CODE
MC = []


# SEPARATE TYPE AND VALUE
def splitCode(code):

    # Example: (IS,04) becomes IS and 04
    return code.strip("()").split(",")


# PASS 2 OF ASSEMBLER
def pass2():

    for line in IC:

        p = line.split()

        if not p:
            continue

        lc = p[0]

        # Identify statement type and opcode
        type, opcode = splitCode(p[1])

        # ASSEMBLER DIRECTIVES
        if type == "AD":
            continue

        # DECLARATIVE STATEMENTS
        elif type == "DL":

            value = int(splitCode(p[2])[1])

            # DS: Reserve memory
            if opcode == "01":

                for i in range(value):
                    addr = int(lc) + i
                    MC.append(f"{addr}\t--\t--\t---")

            # DC: Store constant
            elif opcode == "02":

                MC.append(f"{lc}\t00\t0\t{value}")

        # IMPERATIVE STATEMENTS
        elif type == "IS":

            reg = 0
            address = 0

            # Process all operands
            for op in p[2:]:

                opType, num = splitCode(op)
                num = int(num)

                # Register or condition code
                if opType in ["RG", "CC"]:
                    reg = num

                # Symbol address
                elif opType == "S":
                    address = symaddr[num - 1]

                # Literal address
                elif opType == "L":
                    address = litaddr[num - 1]

                # Direct constant
                elif opType == "C":
                    address = num

            MC.append(f"{lc}\t{opcode}\t{reg}\t{address}")


# DISPLAY INPUT AND OUTPUT
def display():

    print("\nSYMBOL TABLE")
    print("Index\tAddress")

    for i in range(len(symaddr)):
        print(i+1, symaddr[i], sep="\t")

    print("\nLITERAL TABLE")
    print("Index\tAddress")

    for i in range(len(litaddr)):
        print(i+1, litaddr[i], sep="\t")

    print("\nINTERMEDIATE CODE")

    for code in IC:
        print(code)

    print("\nMACHINE CODE")
    print("LC\tOpcode\tReg/CC\tAddress")

    for code in MC:
        print(code)


# MAIN PROGRAM
pass2()

display()
