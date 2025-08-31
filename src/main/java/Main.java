import java.util.ArrayList;
import java.util.Scanner;

public class Main {
  public static void main(String[] args){
    if (args.length != 2 || !args[0].equals("-E")) {
      System.out.println("Usage: ./your_program.sh -E <pattern>");
      System.exit(1);
    }

    String pattern = args[1];  
    Scanner scanner = new Scanner(System.in);
    String inputLine = scanner.nextLine();

    if (matchPattern(inputLine, pattern)) {
        System.exit(0);
    } else {
        System.exit(1);
    }
  }

  public static ArrayList<Regex> parsePatten(String pattern){
    ArrayList<Regex> regexList = new ArrayList<>();
    for(int i = 0; i < pattern.length(); i++){
      char currentChar = pattern.charAt(i);
      if(currentChar == '\\'){
        if(i + 1 < pattern.length()){
          char nextChar = pattern.charAt(i + 1);
          if(nextChar == 'd' || nextChar == 'w'){
            regexList.add(new Regex("\\" + nextChar));
            i++;
          } else {
            throw new RuntimeException("Invalid escape sequence: \\" + nextChar);
          }
        } else {
          throw new RuntimeException("Pattern ends with a single backslash");
        }
      } else if(currentChar == '['){
        int closingIndex = pattern.indexOf(']', i);
        if(closingIndex != -1){
          String charClass = pattern.substring(i, closingIndex + 1);
          regexList.add(new Regex(charClass));
          i = closingIndex;
        } else {
          throw new RuntimeException("Unclosed character class starting at index " + i);
        }
      } else if(currentChar == '^'){
        if(i == 0){
          regexList.add(new Regex("^"));
        } else {
          throw new RuntimeException("'^' can only appear at the start of the pattern");
        }
      } else if(currentChar == '$'){
        if(i == pattern.length() - 1){
          // We can handle '$' at the end of the pattern if needed
          // For now, we will ignore it as per the current implementation
          regexList.add(new Regex("$"));
        } else {
          throw new RuntimeException("'$' can only appear at the end of the pattern");
        }
      // } else if(currentChar == '?*+' ){} 
      } else if("?*+".indexOf(currentChar) != -1){
        if(regexList.isEmpty()){
          throw new RuntimeException("Quantifier " + currentChar + " cannot be the first element in the pattern");
        }
        Regex lastRegex = regexList.get(regexList.size() - 1);
        if(lastRegex.repeat != Regex.RepeatType.EXACTLY_ONE){
          throw new RuntimeException("Multiple quantifiers applied to the same element");
        }
        if(lastRegex.pattern.equals("^") || lastRegex.pattern.equals("$")){
          throw new RuntimeException("Quantifier " + currentChar + " cannot be applied to " + lastRegex.pattern);
        }
        switch (currentChar) {
          case '?' -> lastRegex.repeat = Regex.RepeatType.ZERO_OR_ONE;
          case '*' -> lastRegex.repeat = Regex.RepeatType.ZERO_OR_MORE;
          case '+' -> lastRegex.repeat = Regex.RepeatType.ONE_OR_MORE;
        }
      }else {
        regexList.add(new Regex(String.valueOf(currentChar)));
      }
  }
    return regexList;
  }

  public static boolean matchPattern(String inputLine, String pattern) {
    ArrayList<Regex> regexList = parsePatten(pattern);
    int inpPos = regexList.get(0).getFirstMatch(inputLine, 0);
    if(inpPos == -1) return false;
    for(Regex regex : regexList){
      if(regex.pattern.equals("^")) continue;
      if(regex.pattern.equals("$")) {
        return inpPos == inputLine.length();
      }
      // if(inpPos == inputLine.length() || !regex.matchWithChar(inputLine.charAt(inpPos))) return false;
      if(inpPos > inputLine.length()) return false;
      if(inpPos == inputLine.length() && regex.repeat == Regex.RepeatType.EXACTLY_ONE) return false;
      if(inpPos == inputLine.length() && regex.repeat == Regex.RepeatType.ONE_OR_MORE) return false;
      int matchLength = regex.getMatchLength(inputLine, inpPos);
      if(matchLength == -1) return false;
      inpPos += matchLength;
    }
    return true;
  }
}
