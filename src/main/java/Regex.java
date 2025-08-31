public class Regex{
    String pattern;
    public Regex(String pattern){
        this.pattern = pattern;
    }

    public boolean matchWithChar(char c){
        if (pattern.length() == 1) {
            return c == pattern.charAt(0);
        }
        else if (pattern.equals("\\d")) {
            return Character.isDigit(c);
        }
        else if(pattern.equals("\\w")){
            return Character.isLetterOrDigit(c) || c == '_';
        }
        else if (pattern.startsWith("[") && pattern.endsWith("]")) {
            String subString = pattern.substring(1, pattern.length() - 1);
            if(subString.startsWith("^")){
                String negatedSubString = subString.substring(1);
                return negatedSubString.indexOf(c) < 0;
            }
            return subString.indexOf(c) >= 0;
        }
        else {
            throw new RuntimeException("Unhandled pattern: " + pattern);
        }
    }

    public int matchWithString(String s){
        if(pattern.equals("^")) return 0;
        for(int i = 0; i < s.length(); i++){
            if(matchWithChar(s.charAt(i))) return i;
        }
        return -1;
    }
}