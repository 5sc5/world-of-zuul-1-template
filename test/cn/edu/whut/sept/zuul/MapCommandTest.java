package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** 通过真实游戏入口验证 map 探索地图命令的去重、顺序与当前位置标记。 */
public final class MapCommandTest
{
    private static final String ENTRANCE_DESC = "outside the main entrance of the university";
    private static final String THEATER_DESC = "in a lecture theater";
    private static final String LAB_DESC = "in a computing lab";
    private static final String OFFICE_DESC = "in the computing admin office";
    private static final String MAP_WHAT = "> Map what?\n";
    private static final String GOODBYE = "> Thank you for playing.  Good bye.\n";

    /**
     * 执行 map 命令单元测试，失败时抛出包含终端输出的异常。
     * @param args 测试运行器不读取启动参数
     */
    public static void main(String[] args)
    {
        mapAtStartListsOnlyEntranceAsCurrent();
        mapDeduplicatesRevisitedRoomsInVisitOrder();
        mapUpdatesCurrentMarkerAfterBack();
        invalidMovesDoNotPolluteVisitedRooms();
        rejectMapWithExtraArgument();
        System.out.println("5 map command tests passed.");
    }

    private static void mapAtStartListsOnlyEntranceAsCurrent()
    {
        String output = play("map", "quit");
        String expectedMap = "> Visited rooms:\n- " + ENTRANCE_DESC + " [current]\n";
        expectInOrder(output, expectedMap, GOODBYE);
    }

    private static void mapDeduplicatesRevisitedRoomsInVisitOrder()
    {
        String output = play("go east", "go west", "go east", "go west", "go south", "map", "quit");
        String expectedMap = "> Visited rooms:\n"
                + "- " + ENTRANCE_DESC + "\n"
                + "- " + THEATER_DESC + "\n"
                + "- " + LAB_DESC + " [current]\n";
        expectInOrder(output, expectedMap, GOODBYE);
        int firstMapIndex = output.indexOf("> Visited rooms:\n");
        String mapSection = output.substring(firstMapIndex);
        if (countOccurrences(mapSection, "- " + ENTRANCE_DESC) != 1
                || countOccurrences(mapSection, "- " + THEATER_DESC) != 1) {
            throw new AssertionError("Visited rooms were not deduplicated:\n" + mapSection);
        }
    }

    private static void mapUpdatesCurrentMarkerAfterBack()
    {
        String output = play("go south", "go east", "back", "map", "back", "map", "quit");
        String mapInLab = "> Visited rooms:\n"
                + "- " + ENTRANCE_DESC + "\n"
                + "- " + LAB_DESC + " [current]\n"
                + "- " + OFFICE_DESC + "\n";
        String mapAtEntrance = "> Visited rooms:\n"
                + "- " + ENTRANCE_DESC + " [current]\n"
                + "- " + LAB_DESC + "\n"
                + "- " + OFFICE_DESC + "\n";
        expectInOrder(output, mapInLab, mapAtEntrance, GOODBYE);
    }

    private static void invalidMovesDoNotPolluteVisitedRooms()
    {
        String output = play("go north", "go east", "go south", "map", "quit");
        String expectedMap = "> Visited rooms:\n"
                + "- " + ENTRANCE_DESC + "\n"
                + "- " + THEATER_DESC + " [current]\n";
        expectInOrder(output, "> There is no door!\n", "> There is no door!\n", expectedMap, GOODBYE);
    }

    private static void rejectMapWithExtraArgument()
    {
        String output = play("go east", "map all", "map", "quit");
        String expectedMap = "> Visited rooms:\n"
                + "- " + ENTRANCE_DESC + "\n"
                + "- " + THEATER_DESC + " [current]\n";
        expectInOrder(output, MAP_WHAT, expectedMap, GOODBYE);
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

    private static int countOccurrences(String text, String target)
    {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(target, index)) >= 0) {
            count++;
            index += target.length();
        }
        return count;
    }
}
