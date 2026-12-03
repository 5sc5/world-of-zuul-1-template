package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** 通过真实游戏入口验证原版命令的终端行为。 */
public final class CommandDispatchTest
{
    private static final String ENTRANCE = "You are outside the main entrance of the university.";
    private static final String THEATER = "You are in a lecture theater.";
    private static final String HELP = "Your command words are:\ngo  quit  help  back  look  map  \n";
    private static final String GOODBYE = "> Thank you for playing.  Good bye.\n";

    /**
     * 执行回归测试，失败时抛出包含终端输出的异常。
     * @param args 测试运行器不读取启动参数
     */
    public static void main(String[] args)
    {
        moveAndReportInvalidDirections();
        showTheOriginalHelp();
        quitOnlyWithoutAnArgument();
        rejectUnknownAndEmptyCommands();
        System.out.println("4 command regression tests passed.");
    }

    private static void moveAndReportInvalidDirections()
    {
        String output = play("go", "go east", "go north", "go west", "quit");
        expectInOrder(output, ENTRANCE, "> Go where?\n", "> " + THEATER + "\nExits: west\n",
                "> There is no door!\n", "> " + ENTRANCE, GOODBYE);
    }

    private static void showTheOriginalHelp()
    {
        String output = play("help", "help extra", "quit");
        String helpMessage = "> You are lost. You are alone. You wander\n"
                + "around at the university.\n\n" + HELP;
        expectInOrder(output, helpMessage, helpMessage, GOODBYE);
    }

    private static void quitOnlyWithoutAnArgument()
    {
        String output = play("quit now", "help", "quit", "go east");
        expectInOrder(output, "> Quit what?\n", HELP, GOODBYE);
        if (!output.endsWith(GOODBYE) || output.contains(THEATER)) {
            throw new AssertionError("The game did not stop at quit:\n" + output);
        }
    }

    private static void rejectUnknownAndEmptyCommands()
    {
        String output = play("", "dance", "GO east", "go east", "quit");
        String unknown = "> I don't know what you mean...\n";
        expectInOrder(output, unknown, unknown, unknown, "> " + THEATER, GOODBYE);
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
