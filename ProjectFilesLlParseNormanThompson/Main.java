
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.*;
public class Main {
    public static void main(String[] args) {
        try {
            //opens input and makes a new file to write to
            Scanner scanner = new Scanner(new File("input.txt")); // replace with actual input file
            BufferedWriter writer = new BufferedWriter(new FileWriter("output.txt"));
            //how many grammars do we have
            int numGrammars = Integer.parseInt(scanner.nextLine().trim());
            //for each grammar we have
            for (int g = 0; g < numGrammars; g++) {
                //clear blank line
                if (scanner.hasNextLine()) scanner.nextLine();
                //make a new gramar and scan in productions
                ArrayList<String> productionLines = new ArrayList<>();
                Grammar grammar = new Grammar();
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine().trim();
                    if (line.isEmpty()) break;
                    productionLines.add(line);
                }
                //passing in all productions we just scanned to dismantle them in grammar
                Scanner prodScanner = new Scanner(String.join("\n", productionLines));
                grammar.addProduction(prodScanner);
                //compute first and follow and LL(1) table for the grammar
                grammar.computeFirst();
                grammar.computeFollow();
                grammar.computeTable();
                //just writing out all the productions to the file
                for (String prod : productionLines) {
                    writer.write(prod);
                    writer.newLine();
                }
                writer.newLine();
                //write out the first set
                for (char nt : grammar.getNonterminalsSorted()) {
                    writer.write("FIRST(" + nt + ") = " + grammar.getFirstSetString(nt));
                    writer.newLine();
                }
                //write out the follow set
                for (char nt : grammar.getNonterminalsSorted()) {
                    writer.write("FOLLOW(" + nt + ") = " + grammar.getFollowSetString(nt));
                    writer.newLine();
                }

                writer.newLine();
                //write out the LL(1) table
                writer.write(grammar.getTableString());
                writer.newLine();
                //write out if the grammar is or isn't LL(1)
                if (grammar.isLL1()) {
                    writer.write("This grammar is LL(1).\n");
                } else {
                    writer.write("This grammar is not LL(1).\n");
                }
                /*this section checks if a string is in the grammar using a method from Grammar.
                starts by reading the current line to get the number of strings and then reads in the strings.
                Then uses parseString to simulate an NPDA stack using the LL(1) table
                 */
                if (scanner.hasNextLine()) {
                    String numQueriesLine = scanner.nextLine().trim();
                    if (!numQueriesLine.isEmpty()) {
                        int numQueries = Integer.parseInt(numQueriesLine);

                        for (int q = 0; q < numQueries; q++) {
                            String query = scanner.nextLine().trim();
                            if (grammar.isLL1()) {
                                boolean accepted = grammar.parseString(query);
                                writer.write(query + " is " + (accepted ? "in" : "NOT in") +
                                        " the language defined by the above grammar.\n");
                            }
                        }
                    }
                }

                writer.newLine();
            }

            writer.close();
            scanner.close();
            //regular catch statement for bad initialization
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}