import java.util.Map;
import java.util.Set;
import java.util.*;

public class Grammar {
    private ArrayList<Production> productions;
    private Set<Character> nonterminals;
    private Set<Character> terminals;

    private Map<Character, Set<Character>> first;
    private Map<Character, Set<Character>> follow;

    private Map<Character, Map<Character, ArrayList<String>>> table;

    private char startSymbol;

    public Grammar() {
        productions = new ArrayList<>();
        nonterminals = new HashSet<>();
        terminals = new HashSet<>();
        first = new HashMap<>();
        follow = new HashMap<>();
        table = new HashMap<>();
        startSymbol = ' ';

    }
    /*
    this method takes in a scanner and adds productions similar to the last project.
    we just split the productions at the arrow, add the LHS to our nonterminals set,
    and then create Production (from our production class) and add that to our list for later.
    We also add start symbol here, since that is used later as well.
     */
    public void addProduction(Scanner input) {
        boolean firstProduction = true;
        while (input.hasNextLine()) {
            String line = input.nextLine().trim();
            if (line.isEmpty()) {
                break;
            }
            String[] parts = line.split("-->");
            char lhs = parts[0].trim().charAt(0);
            String rhs = parts[1].trim();
            Production p = new Production(lhs, rhs);
            nonterminals.add(lhs);
            productions.add(p);
            if (firstProduction) {
                startSymbol = lhs;
                firstProduction = false;
            }
            for (char c : rhs.toCharArray()) {
                if (Character.isUpperCase(c)) {
                    nonterminals.add(c);
                } else if (c != 'λ') {
                    terminals.add(c);
                }

            }


        }
        for (char nt : nonterminals) {
            first.put(nt, new HashSet<>());
            follow.put(nt, new HashSet<>());
        }
    }
    /*
    This is a bit tricky. Basically, we want to associate each Nonterminal with a set
    of terminals that can appear first in a string derived from them. We will compute this
    all in waves and then once no first set changes, we exit the loop (which means we're done).
    the boolean changed determines whether or not we should exit at the end.
    First we check if a given production can produce lambda, in which case we add it to the
    first set if it isn't already in there. Then, we sequentially move through the RHS
    of the production until we either add a terminal to the first set directly or run into
    a nonterminal, in which case we add things from their first set and repeat. allEmpty keeps
    track of if every nonterminal so far can derive the empty string. at the point in which one can't,
    we know that first is forced at that character, and we don't have to keep moving to the next character.
     */
    public void computeFirst() {
        boolean changed;
        do {
            changed = false;
            for (Production p : productions) {
                char lhs = p.getLhs();
                String rhs = p.getRhs();

                if (rhs.equals("λ")) {
                    if (!first.get(lhs).contains('λ')) {
                        first.get(lhs).add('λ');
                        changed = true;
                    }
                    continue;
                }
                boolean allEmpty = true;
                for (int i = 0; i < rhs.length(); i++) {
                    char symbol = rhs.charAt(i);
                    if (Character.isLowerCase(symbol)) {
                        if (!first.get(lhs).contains(symbol)) {
                            first.get(lhs).add(symbol);
                            changed = true;
                        }
                        allEmpty = false;
                        break;
                    } else if (Character.isUpperCase(symbol)) {
                        Set<Character> firstSymbol = first.get(symbol);
                        for (char c : firstSymbol) {
                            if (c != 'λ' && !first.get(lhs).contains(c)) {
                                first.get(lhs).add(c);
                                changed = true;
                            }
                        }
                        if (!firstSymbol.contains('λ')) {
                            allEmpty = false;
                            break;
                        }
                    }
                }
                if (allEmpty) {
                    if (!first.get(lhs).contains('λ')) {
                        first.get(lhs).add('λ');
                        changed = true;

                    }
                }

            }
        } while (changed);

    }
    /*
    I did use AI on this method to help me through it, as first was a lot easier to code in my
    opinion. owever, here is how I would desribe what's going on.
    The following method computes the follow for all nonterminals provided. First, we add $ to S
    since $ will always follow s at the start. Then, we track a boolean changed to make sure that
    we stop looping through the function once nothing changes (which would imply that we're done).
    Then, for each production, we take the LHS and the RHS and we move through them until we add a character
    to the follow set associated with each nonterminal. If we don't, we just move on and leave changed
    unchanged. If we do, we change changed to true and then must loop again. If we run into a terminal,
    we go right agead and add it to the follow set for the thing before. If a nonterminal appears at the
    end of a production, or everything after can go to empty string, then anything that could follow the LHS is added
    to follow of symbol.
     */
    public void computeFollow() {
        follow.get(startSymbol).add('$');
        boolean changed;
        do {
            changed = false;
            for (Production p : productions) {
                char lhs = p.getLhs();
                String rhs = p.getRhs();

                for (int i = 0; i < rhs.length(); i++) {
                    char symbol = rhs.charAt(i);
                    if (Character.isUpperCase(symbol)) {
                        boolean allEmpty = true;
                        for (int j = i + 1; j < rhs.length(); j++) {
                            char next = rhs.charAt(j);
                            if (Character.isLowerCase(next)) {
                                if (!follow.get(symbol).contains(next)) {
                                    follow.get(symbol).add(next);
                                    changed = true;
                                }
                                allEmpty = false;
                                break;
                            } else if (Character.isUpperCase(next)) {
                                Set<Character> firstNext = first.get(next);
                                for (char c : firstNext) {
                                    if (c != 'λ' && !follow.get(symbol).contains(c)) {
                                        follow.get(symbol).add(c);
                                        changed = true;
                                    }
                                }
                                if (!firstNext.contains('λ')) {
                                    allEmpty = false;
                                    break;
                                }
                            }
                        }
                        if (i == rhs.length() - 1 || allEmpty) {
                            Set<Character> followLHS = follow.get(lhs);
                            for (char c : followLHS) {
                                if (!follow.get(symbol).contains(c)) {
                                    follow.get(symbol).add(c);
                                    changed = true;
                                }
                            }
                        }
                    }
                }

            }
        } while (changed);
    }
    /*
    honestly this isn't as bad as follow or first. we just set up our Hashmap
     with (key, value) <-> (nonterminal, hashmap for terminals), and then the terminal hashmap
     just stores (key, value) <-> (terminal, productions for that terminal). Then, we compute First of the
     RHS. Then for each terminal in the RHS, we place the associated production in the table at the (nonterminal, terminal)
     pair. Then, we can also check the follow function if the RHS can derive lambda, in which case the follow
     gives us a list of things that could show up directly after. If a terminal is there, we place the associated
     production into the table.
     */
    public void computeTable() {
        for (char nt : nonterminals) {
            table.put(nt, new HashMap<>());
            for (char t : terminals) {
                table.get(nt).put(t, new ArrayList<>());
            }
            table.get(nt).put('$', new ArrayList<>());
        }
        for (Production p : productions) {
            char lhs = p.getLhs();
            String rhs = p.getRhs();
            Set<Character> firstAlpha = computeFirstOfString(rhs);

            for (char t : firstAlpha) {
                if (t != 'λ') {
                    table.get(lhs).get(t).add(rhs);
                }
            }
            if (firstAlpha.contains('λ')) {
                for (char f : follow.get(lhs)) {
                    table.get(lhs).get(f).add(rhs);
                }
            }
        }
    }
    //Helper method for the table
    private Set<Character> computeFirstOfString(String alpha) {
        Set<Character> result = new HashSet<>();
        if (alpha.equals("λ")) {
            result.add('λ');
            return result;
        }
        boolean allEmpty = true;
        for (int i = 0; i < alpha.length(); i++) {
            char symbol = alpha.charAt(i);
            if (Character.isLowerCase(symbol)) {
                result.add(symbol);
                allEmpty = false;
                break;
            } else if (Character.isUpperCase(symbol)) {
                Set<Character> firstSet = first.get(symbol);
                result.addAll(firstSet);
                result.remove('λ');
                if (!firstSet.contains('λ')) {
                    allEmpty = false;
                    break;
                }

            }
        }
        if (allEmpty) {
            result.add('λ');
        }
        return result;
    }

    public boolean isLL1() {
        for (char nt : table.keySet()) {
            Map<Character, ArrayList<String>> row = table.get(nt);
            for (char t : row.keySet()) {
                ArrayList<String> entries = row.get(t);
                if (entries.size() > 1) {
                    return false;
                }
            }
        }
        return true;
    }
   /*
   Just simulates the parsing process like an NPDA. Uses a stack in the same way.
   Not particularly complicated.
    */
    public boolean parseString(String query) {
        String input = query + "$";
        Stack<Character> stack = new Stack<>();
        stack.push('$');
        stack.push(startSymbol);
        int index = 0;

        while (!stack.isEmpty()) {
            char top = stack.pop();
            char a = input.charAt(index);
            if (Character.isLowerCase(top) || top == '$') {
                if (top == a) {
                    index++;
                } else {
                    return false;
                }
            } else if (Character.isUpperCase(top)) {
                ArrayList<String> productionsList = table.get(top).get(a);
                if (productionsList == null || productionsList.isEmpty()) {
                    return false;
                }
                String rhs = productionsList.getFirst();
                if (!rhs.equals("λ")) {
                    for (int i = rhs.length() - 1; i >= 0; i--) {
                        stack.push(rhs.charAt(i));
                    }
                }
            }

        }
        return index == input.length();
    }

    public List<Character> getNonterminalsSorted() {
        List<Character> sorted = new ArrayList<>(nonterminals);
        Collections.sort(sorted);
        return sorted;
    }
    /*
    this just returns out the whole first set as a string, handling empty sets and
    otherwise just building strings together
     */
    public String getFirstSetString(char nt) {
        if (!first.containsKey(nt)) return "{}";
        Set<Character> set = first.get(nt);
        List<Character> list = new ArrayList<>(set);
        Collections.sort(list);
        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < list.size(); i++) {
            sb.append(list.get(i));
            if (i != list.size() - 1) sb.append(",");
        }
        sb.append("}");
        return sb.toString();
    }
    /*
    this just returns the whole follow set as a string, handling empty sets and
    otherwise just building strings together with commas separating them
     */
    public String getFollowSetString(char nt) {
        if (!follow.containsKey(nt)) return "{}";
        Set<Character> set = follow.get(nt);
        List<Character> list = new ArrayList<>(set);
        Collections.sort(list);
        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < list.size(); i++) {
            sb.append(list.get(i));
            if (i != list.size() - 1) sb.append(",");
        }
        sb.append("}");
        return sb.toString();
    }
        /*
         The following is not my method, I had to use AI to make this as I couldn't figure out
         how to print the table with the right formatting. Then, I just tweaked the one it provided
         to make the formatting look better. I am aware it still isn't the same as the given output,
         but I think it at least looks pretty clean.
          */
    public String getTableString() {

        List<Character> sortedTerminals = new ArrayList<>(terminals);
        Collections.sort(sortedTerminals);
        sortedTerminals.add('$');
        List<Character> sortedNonterminals = getNonterminalsSorted();

        StringBuilder sb = new StringBuilder();

        sb.append(String.format("%-14s", ""));
        for (char t : sortedTerminals) {
            sb.append(String.format("%-11s", t));
        }
        sb.append("\n");

        for (char nt : sortedNonterminals) {
            sb.append(String.format("%-10s", nt) + "|");
            Map<Character, ArrayList<String>> row = table.get(nt);
            for (char t : sortedTerminals) {
                ArrayList<String> entries = row.get(t);
                if (entries != null && !entries.isEmpty()) {
                    sb.append(String.format("%-10s", String.join(",", entries)) + "|");
                } else {
                    sb.append(String.format("%-10s", "") + "|");
                }
            }
            sb.append("\n");
        }

        return sb.toString();
    }

}
