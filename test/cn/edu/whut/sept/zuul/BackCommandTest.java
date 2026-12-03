package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** 通过真实游戏入口验证 back 多步回退命令及其边界行为。 */
public final class BackCommandTest
{
    private static final String ENTRANCE = "You are outside the main entrance of the university.";
    private static final String THEATER = "You are in a lecture theater.";
    private static final String LAB = "You are in a computing lab.";
    private static final String OFFICE = "You are in the computing admin office.";
    private static final String CANNOT_BACK = "> You cannot go back any further.\n";
    private static final String BACK_WHERE = "> Back where?\n";
    private static final String GOODBYE = "> Thank you for playing.  Good bye.\n";

    /**
     * 执行 back 命令单元测试，失败时抛出包含终端输出的异常。
     * @param args 测试运行器不读取启动参数
     */
    public static void main(String[] args)
    {
        cannotGoBackAtStart();
        goBackThroughMultipleRooms();
        invalidMovesDoNotPolluteHistory();
        goBackAndExploreNewBranch();
        rejectBackWithExtraArgument();
        System.out.println("5 back command tests passed.");
    }

    private static void cannotGoBackAtStart()
    {
        String output = play("back", "go east", "quit");
        expectInOrder(output, ENTRANCE, CANNOT_BACK, "> " + THEATER, GOODBYE);
    }

    private static void goBackThroughMultipleRooms()
    {
        String output = play("go south", "go east", "back", "back", "back", "quit");
        expectInOrder(output,
                ENTRANCE,
                "> " + LAB,
                "> " + OFFICE,
                "> " + LAB,
                "> " + ENTRANCE,
                CANNOT_BACK,
                GOODBYE);
    }

    private static void invalidMovesDoNotPolluteHistory()
    {
        String output = play("go", "go north", "go south", "go south", "back", "back", "quit");
        expectInOrder(output,
                ENTRANCE,
                "> Go where?\n",
                "> There is no door!\n",
                "> " + LAB,
                "> There is no door!\n",
                "> " + ENTRANCE,
                CANNOT_BACK,
                GOODBYE);
    }

    private static void goBackAndExploreNewBranch()
    {
        String output = play("go east", "back", "go south", "go east", "back", "back", "quit");
        expectInOrder(output,
                ENTRANCE,
                "> " + THEATER,
                "> " + ENTRANCE,
                "> " + LAB,
                "> " + OFFICE,
                "> " + LAB,
                "> " + ENTRANCE,
                GOODBYE);
    }

    private static void rejectBackWithExtraArgument()
    {
        String output = play("go east", "back twice", "back", "back", "quit");
        expectInOrder(output,
                ENTRANCE,
                "> " + THEATER,
                BACK_WHERE,
                "> " + ENTRANCE,
                CANNOT_BACK,
                GOODBYE);
    }

    private static String play(String... commands)
    {
        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        byte[] input = (String.join("\n", commands) + "\n").getBytes(StandardCharsets.UTF_8);

        try (PrintStream output = new PrintStream(captured, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input));
            System.setOut(output);
            Main.main(new String[0]);
        }
        finally {
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }

        return captured.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    private static void expectInOrder(String output, String... expected)
    {
        int position = 0;
        for (String text : expected) {
            int match = output.indexOf(text, position);
            if (match < 0) {
                throw new AssertionError("Expected: " + text + "\nActual output:\n" + output);
            }
            position = match + text.length();
        }
    }
}
