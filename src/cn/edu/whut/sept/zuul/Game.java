package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 你们可以通过扩展该游戏的功能使它更有趣!.
 *
 * 如果想开始执行这个游戏，用户需要创建Game类的一个实例并调用“play”方法。
 *
 * Game类的实例将创建并初始化所有其他类:它创建所有房间，并将它们连接成迷宫；它创建解析器
 * 接收用户输入，并将用户输入转换成命令后开始运行游戏。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game
{
    /** 执行命令，并返回游戏是否应当结束。 */
    @FunctionalInterface
    private interface CommandHandler
    {
        boolean execute(Game game, Command command);
    }

    /** 命令名与处理方法，注册顺序也是帮助菜单的显示顺序。 */
    private static final Map<String, CommandHandler> COMMAND_HANDLERS;

    static {
        Map<String, CommandHandler> handlers = new LinkedHashMap<>();
        handlers.put("go", (game, command) -> {
            game.goRoom(command);
            return false;
        });
        handlers.put("quit", Game::quit);
        handlers.put("help", (game, command) -> {
            game.printHelp();
            return false;
        });
        handlers.put("back", (game, command) -> {
            game.goBack(command);
            return false;
        });
        handlers.put("look", (game, command) -> {
            game.look(command);
            return false;
        });
        handlers.put("map", (game, command) -> {
            game.printMap(command);
            return false;
        });
        COMMAND_HANDLERS = Collections.unmodifiableMap(handlers);
    }

    /**
     * 读取并解析终端输入的解析器。
     */
    private Parser parser;
    /**
     * 玩家当前所在的房间，成功移动后更新。
     */
    private Room currentRoom;
    /**
     * 按移动顺序记录的历史房间栈，用于支持多步回退。
     */
    private Deque<Room> roomHistory;
    /**
     * 按首次到达顺序记录的已探索房间集合，用于生成探索地图并自动去重。
     */
    private Set<Room> visitedRooms;

    /**
     * 创建游戏并初始化内部数据和解析器.
     */
    public Game()
    {
        roomHistory = new ArrayDeque<>();
        visitedRooms = new LinkedHashSet<>();
        createRooms();
        parser = new Parser();
    }

    /**
     * 创建所有房间对象并连接其出口用以构建迷宫.
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        currentRoom = outside;  // start game outside
        visitedRooms.add(currentRoom);
    }

    /**
     *  游戏主控循环，直到用户输入退出命令后结束整个程序.
     */
    public void play()
    {
        printWelcome();

        // Enter the main command loop.  Here we repeatedly read commands and
        // execute them until the game is over.

        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息.
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 执行用户输入的游戏指令.
     * @param command 待处理的游戏指令，由解析器从用户输入内容生成.
     * @return 如果执行的是游戏结束指令，则返回true，否则返回false.
     */
    private boolean processCommand(Command command)
    {
        CommandHandler handler = COMMAND_HANDLERS.get(command.getCommandWord());
        if (handler == null) {
            System.out.println("I don't know what you mean...");
            return false;
        }
        return handler.execute(this, command);
    }

    /**
     * 提供命令名，供解析器校验输入和生成帮助菜单。
     * @return 按注册顺序排列的只读命令名集合
     */
    static Set<String> commandNames()
    {
        return COMMAND_HANDLERS.keySet();
    }

    // implementations of user commands:

    /**
     * 执行help指令，在终端打印游戏帮助信息.
     * 此处会输出游戏中用户可以输入的命令列表
     */
    private void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 执行go指令，向房间的指定方向出口移动，如果该出口连接了另一个房间，则会进入该房间，
     * 否则打印输出错误提示信息。
     * @param command 包含移动方向的命令
     */
    private void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            // if there is no second word, we don't know where to go...
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        // Try to leave current room.
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            roomHistory.push(currentRoom);
            currentRoom = nextRoom;
            visitedRooms.add(currentRoom);
            System.out.println(currentRoom.getLongDescription());
        }
    }

    /**
     * 执行back指令，沿已走过的房间路径向前回退一步。
     * 若带有额外参数或已处于起点，则输出提示并保持当前位置不变。
     * @param command 待处理的回退命令
     */
    private void goBack(Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Back where?");
            return;
        }

        if (roomHistory.isEmpty()) {
            System.out.println("You cannot go back any further.");
            return;
        }

        currentRoom = roomHistory.pop();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 执行look指令，重新输出玩家当前所在房间的描述与可用出口。
     * 该操作不会改变玩家当前位置，也不会影响回退历史。
     * @param command 待处理的查看命令
     */
    private void look(Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Look at what?");
            return;
        }

        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 执行map指令，按首次到达顺序输出所有已探索房间，并标记玩家当前所在位置。
     * @param command 待处理的地图查看命令
     */
    private void printMap(Command command)
    {
        if (command.hasSecondWord()) {
            System.out.println("Map what?");
            return;
        }

        System.out.println("Visited rooms:");
        for (Room room : visitedRooms) {
            if (room == currentRoom) {
                System.out.println("- " + room.getShortDescription() + " [current]");
            }
            else {
                System.out.println("- " + room.getShortDescription());
            }
        }
    }

    /**
     * 判断退出命令是否带有多余参数，并在参数存在时显示提示。
     * @param command 待检查的退出命令
     * @return 无额外参数时返回 {@code true}，表示结束游戏
     */
    private boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;  // signal that we want to quit
        }
    }
}
