
# MACHINE OPCODE TABLE
MOT = {
    "STOP":  "(IS,00)",
    "ADD":   "(IS,01)",
    "SUB":   "(IS,02)",
    "MULT":  "(IS,03)",
    "MOVER": "(IS,04)",
    "MOVEM": "(IS,05)",
    "COMP":  "(IS,06)",
    "BC":    "(IS,07)",
    "DIV":   "(IS,08)",
    "READ":  "(IS,09)",
    "PRINT": "(IS,10)",

    "START":  "(AD,01)",
    "END":    "(AD,02)",
    "ORIGIN": "(AD,03)",
    "EQU":    "(AD,04)",
    "LTORG":  "(AD,05)",

    "DS": "(DL,01)",
    "DC": "(DL,02)"
}

# REGISTER AND CONDITION CODES
REG = {
    "AREG": "(RG,01)",
    "BREG": "(RG,02)",
    "CREG": "(RG,03)",
    "DREG": "(RG,04)",

    "LT":  "(CC,01)",
    "LE":  "(CC,02)",
    "EQ":  "(CC,03)",
    "GT":  "(CC,04)",
    "GE":  "(CC,05)",
    "ANY": "(CC,06)"
}

# SYMBOL TABLE
symtab = []
symaddr = []

# LITERAL TABLE
littab = []
litaddr = []

# POOL TABLE AND INTERMEDIATE CODE
pooltab = []
IC = []

# LOCATION COUNTER AND CURRENT POOL
lc = 0
pool = 0


# INPUT ASSEMBLY PROGRAM
def getProgram():
    return [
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
    ]


# ADD SYMBOL AND RETURN INDEX
def addSymbol(symbol):

    if symbol not in symtab:
        symtab.append(symbol)
        symaddr.append(-1)

    return symtab.index(symbol)


# ADD LITERAL AND RETURN INDEX
def addLiteral(literal):

    # Search only in current pool
    for i in range(pool, len(littab)):
        if littab[i] == literal:
            return i

    littab.append(literal)
    litaddr.append(-1)

    return len(littab) - 1


# ALLOCATE PENDING LITERALS
def assignLiterals():
    global lc, pool

    # Store starting index of current pool
    if pool < len(littab):
        pooltab.append(pool + 1)

    for i in range(pool, len(littab)):

        litaddr[i] = lc

        # Convert ='5' into 5
        value = littab[i].replace("=", "").replace("'", "")

        IC.append(f"{lc}\t(DL,02) (C,{value})")

        lc += 1

    # Starting index of next pool
    pool = len(littab)


# EVALUATE ORIGIN AND EQU EXPRESSIONS
def evaluate(exp):

    # Direct numerical address
    if exp.lstrip("-").isdigit():
        return int(exp)

    # Symbol + Constant
    if "+" in exp:
        symbol, value = exp.split("+")
        return symaddr[symtab.index(symbol)] + int(value)

    # Symbol - Constant
    if "-" in exp:
        symbol, value = exp.split("-")
        return symaddr[symtab.index(symbol)] - int(value)

    # Direct symbol address
    return symaddr[symtab.index(exp)]


# CONVERT OPERAND INTO INTERMEDIATE CODE
def operand(op):

    # Register or condition code
    if op in REG:
        return REG[op]

    # Literal
    if op.startswith("="):
        return f"(L,{addLiteral(op) + 1})"

    # Constant
    if op.lstrip("-").isdigit():
        return f"(C,{op})"

    # Symbol
    return f"(S,{addSymbol(op) + 1})"


# PASS 1 OF ASSEMBLER
def pass1(program):
    global lc

    for line in program:

        # Split using commas and spaces
        p = line.replace(",", " ").split()

        if not p:
            continue

        i = 0
        label = -1

        # Identify label if present
        if p[0] not in MOT:
            label = addSymbol(p[0])
            symaddr[label] = lc
            i += 1

        op = p[i]
        code = MOT[op]

        # SET LOCATION COUNTER
        if op in ["START", "ORIGIN"]:

            lc = evaluate(p[i+1])

            IC.append(f"-\t{code} (C,{lc})")

        # ASSIGN ADDRESS TO SYMBOL
        elif op == "EQU":

            addr = evaluate(p[i+1])
            symaddr[label] = addr

            IC.append(f"-\t{code} (C,{addr})")

        # ALLOCATE PENDING LITERALS
        elif op in ["LTORG", "END"]:

            IC.append(f"-\t{code}")

            assignLiterals()

            if op == "END":
                return

        # DECLARE OR RESERVE MEMORY
        elif op in ["DS", "DC"]:

            value = int(p[i+1])

            IC.append(f"{lc}\t{code} (C,{value})")

            if op == "DS":
                lc += value
            else:
                lc += 1

        # IMPERATIVE STATEMENTS
        else:

            for j in range(i+1, len(p)):
                code += " " + operand(p[j])

            IC.append(f"{lc}\t{code}")

            lc += 1


# DISPLAY ALL TABLES
def display():

    print("\nSYMBOL TABLE")
    print("Index\tSymbol\tAddress")

    for i in range(len(symtab)):
        print(i+1, symtab[i], symaddr[i], sep="\t")

    print("\nLITERAL TABLE")
    print("Index\tLiteral\tAddress")

    for i in range(len(littab)):
        print(i+1, littab[i], litaddr[i], sep="\t")

    print("\nPOOL TABLE")
    print("Pool\tIndex")

    for i in range(len(pooltab)):
        print(i+1, pooltab[i], sep="\t")

    print("\nINTERMEDIATE CODE")
    print("LC\tCode")

    for code in IC:
        print(code)


# MAIN PROGRAM
program = getProgram()

pass1(program)

display()
