/*
There isn't really anything special about this class, it just assigns
lhs and rhs and ha a couple of helper methods inside which are useful for printing (toString)
and getting lhs and rhs
 */
public class Production {

    private char lhs;
    private String rhs;

    public Production(char lhs, String rhs){
        this.lhs = lhs;
        this.rhs = rhs;
    }

    public char getLhs(){
        return lhs;
    }

    public String getRhs(){
        return rhs;
    }

    @Override
    public String toString(){
        return lhs + "-->" + rhs;
    }


}
