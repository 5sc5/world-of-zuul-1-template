package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** 通过真实游戏入口验证 look 查看房间命令及其对位置与历史的影响。 */
public final class LookCommandTest
{
    private static final String ENTRANCE = "You are outside the main entrance of the university.";
    private static final String THEATER_LONG = "You are in a lecture theater.\nExits: west\n";
    private static final String LAB = "You are in a computing lab.";
    private static final String CANNOT_BACK = "> You cannot go back any further.\n";
    private static final String LOOK_WHAT = "> Look at what?\n";
    private static final String GOODBYE = "> Thank you for playing.  Good bye.\n";

    /**
     * 执行 look 命令单元测试，失败时抛出包含终端输出的异常。
     * @param args 测试运行器不读取启动参数
     */
    public static void main(String[] args)
    {
        lookAtStartKeepsPositionAndEmptyHistory();
        lookAfterMovingShowsCurrentRoomAndExits();
        lookAfterBackShowsReturnedRoom();
        rejectLookWithExtraArgument();
        System.out.println("4 look command tests passed.");
    }

    private static void lookAtStartKeepsPositionAndEmptyHistory()
    {
        String output = play("look", "back", "quit");
        expectInOrder(output,
                ENTRANCE,
                "> " + ENTRANCE + "\nExits:",
                CANNOT_BACK,
                GOODBYE);
    }

    private static void lookAfterMovingShowsCurrentRoomAndExits()
    {
        String output = play("go east", "look", "back", "quit");
        expectInOrder(output,
                ENTRANCE,
                "> " + THEATER_LONG,
                "> " + THEATER_LONG,
                "> " + ENTRANCE,
                GOODBYE);
    }

    private static void lookAfterBackShowsReturnedRoom()
    {
        String output = play("go south", "go east", "back", "look", "quit");
        expectInOrder(output,
                ENTRANCE,
                "> " + LAB,
                "> You are in the computing admin office.",
                "> " + LAB,
                "> " + LAB + "\nExits:",
                GOODBYE);
    }

    private static void rejectLookWithExtraArgument()
    {
        String output = play("go east", "look around", "look", "back", "quit");
        expectInOrder(output,
                ENTRANCE,
                "> " + THEATER_LONG,
                LOOK_WHAT,
                "> " + THEATER_LONG,
                "> " + ENTRANCE,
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
