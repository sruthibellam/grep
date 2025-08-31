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

  public static boolean matchPattern(String inputLine, String pattern) {
    if (pattern.length() == 1) {
      return inputLine.contains(pattern);
    }
    else if (pattern.equals("\\d")) {
      return inputLine.contains("0") || inputLine.contains("1") || inputLine.contains("2") || inputLine.contains("3") || inputLine.contains("4") || inputLine.contains("5") || inputLine.contains("6") || inputLine.contains("7") || inputLine.contains("8") || inputLine.contains("9");
    }
     else {
      throw new RuntimeException("Unhandled pattern: " + pattern);
    }
  }
}
