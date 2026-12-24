import java.nio.file.*;
import java.util.Scanner;
import java.util.regex.*;

public class OBF {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("путь к java-файлу: ");
        Path path = Path.of(sc.nextLine());
        System.out.print("имя локальной переменной: ");
        String name = sc.nextLine().trim();
        if (!path.toString().endsWith(".java")
                || !javax.lang.model.SourceVersion.isIdentifier(name)
                || javax.lang.model.SourceVersion.isKeyword(name)) {
            System.out.println("неверное имя или файл");
            return;
        }
        String source = Files.readString(path);
        String newName = "v1";
        while (source.contains(newName)) {
            newName += "a";
        }

        // сначала ищем строки, комментарии и имена
        String expression = "\"(?:\\\\.|[^\"\\\\])*\""
                + "|'(?:\\\\.|[^'\\\\])*'"
                + "|//[^\r\n]*|/\\*[\\s\\S]*?\\*/"
                + "|[a-zA-Z_$][a-zA-Z0-9_$]*";

        Matcher matcher = Pattern.compile(expression).matcher(source);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String part = matcher.group();
            if (part.startsWith("//") || part.startsWith("/*")) {
                part = " ";
            } else if (part.equals(name)) {
                String before = source.substring(0, matcher.start()).stripTrailing();
                String after = source.substring(matcher.end()).stripLeading();
                // не трогаем чужие поля, вызовы и объявления методов
                if (!before.endsWith(".") && !after.startsWith("(")) {
                    part = newName;
                }
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(part));
        }
        matcher.appendTail(result);
        Path folder = Path.of("obfuscated");
        Files.createDirectories(folder);
        Path target = folder.resolve(path.getFileName());
        Files.writeString(target, result.toString());
        System.out.println("готово: " + target);
    }
}
