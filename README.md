LL(1) Parsing Implementation

Overview:
This program is an implementation of LL(1) parsing, which is a way of parsing strings used to determine language membership. It does this by reading in productions for a number of given languages, and takes them one at a time as it solves the membership question for any number of given strings. For each language, it takes each nonterminal individually and computes FIRST sets and FOLLOW sets for them. The first set is basically the set of terminals that could be produced as the first symbol in a string derived from that nonterminal. The follow set is the set of terminals which can follow that nonterminal directly after on the RHS of a production. Follow sets can be computed manually quite easily by taking the first sets of each nonterminal that follows them on the RHS of a productioon and unioning them, moving an extra nonterminal to the right if the current one can go to the empty string. With the first and follow sets, the LL(1) parsing table can be computed, and this is what is used to check the strings individually.

Features:
Computes the FIRST sets for a number of productions.
Computes the FOLLOW sets for a number of productions.
Computes and prints the LL(1) Parsing table for each language.
Affirms or denies the membership of a number of strings to their respective languages.

Input Format Specifications:
Number of query languages m
Blank line
language 1 production 1
language 1 production 2
...
language 1 production n1
Blank Line
Number of query strings for language 1
language 1 query string 1
language 1 query string 2
...
language 1 query string s1
blank line
language 2 production 1
language 2 production 2
...
language 2 production n2
Blank line
Number of query strings for language 2
language 2 query string 1
language 2 query string 2
...
language 2 query string s2
blank line
...
language m production 1
language m production 2
...
language m production nm
Blank line
Numbery of query strings for language m
language m query string 1
language m query string 2
...
language m query string sm
