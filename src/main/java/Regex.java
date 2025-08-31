public class Regex{
    String pattern;
    public enum RepeatType {
    ZERO_OR_ONE, // ?
    ZERO_OR_MORE, // *
    ONE_OR_MORE, // +
    EXACTLY_ONE
}   RepeatType repeat = RepeatType.EXACTLY_ONE;

    public Regex(String pattern){
        this.pattern = pattern;
    }

    public Regex(String pattern, RepeatType repeat){
        this.pattern = pattern;
        this.repeat = repeat;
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

    public int getFirstMatch(String s, int startPos){
        if(startPos < 0 || startPos >= s.length()) return -1;
        if(pattern.equals("^")) return startPos;
        for(int i = startPos; i < s.length(); i++){
            if(getMatchLength(s, i)!=-1) return i;
        }
        return -1;
    }

    public int getMatchLength(String s, int startPos){
        int count = 0;
        int i = startPos;
        if(null == repeat){
            throw new RuntimeException("Unhandled repeat type: " + repeat);
        } else switch (repeat) {
            case EXACTLY_ONE -> {
                if(i < s.length() && matchWithChar(s.charAt(i))){
                    return 1;
                } else {
                    return -1;
                }
            }
            case ZERO_OR_ONE -> {
                if(i < s.length() && matchWithChar(s.charAt(i))){
                    return 1;
                } else {
                    return 0;
                }
            }
            case ZERO_OR_MORE -> {
                while(i < s.length() && matchWithChar(s.charAt(i))){
                    count++;
                    i++;
                }
                return count;
            }
            case ONE_OR_MORE -> {
                if(i < s.length() && matchWithChar(s.charAt(i))){
                    count++;
                    i++;
                    while(i < s.length() && matchWithChar(s.charAt(i))){
                        count++;
                        i++;
                    }
                    return count;
                } else {
                    return -1;
                }
            }
            default -> throw new RuntimeException("Unhandled repeat type: " + repeat);
        }       
    }
}