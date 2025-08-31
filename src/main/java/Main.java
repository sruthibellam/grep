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
      } else {
        regexList.add(new Regex(String.valueOf(currentChar)));
      }
  }
    return regexList;
  }

  public static boolean matchPattern(String inputLine, String pattern) {
    ArrayList<Regex> regexList = parsePatten(pattern);
    int inpPos = regexList.get(0).matchWithString(inputLine);
    // System.err.println("inpPos: " + inpPos);
    // for(Regex regex : regexList){
    //   System.err.println("Regex: " + regex.pattern);
    // }
    if(inpPos == -1) return false;
    for(Regex regex : regexList){
      if(regex.pattern.equals("^")) continue;
      if(regex.pattern.equals("$")) {
        if(inpPos != inputLine.length()) return false;
        return true;
      }
      if(inpPos == inputLine.length() || !regex.matchWithChar(inputLine.charAt(inpPos))) return false;
      inpPos++;
    }
    return true;
  }
}
