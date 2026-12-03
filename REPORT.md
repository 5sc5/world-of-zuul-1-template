# World of Zuul 实训报告

项目负责人：吴英杰

## 原版运行验证

基线提交为 `9c68839`，验证环境为 JDK 21。在仓库根目录运行：

```bash
mkdir -p out
javac -encoding UTF-8 -Xlint:all -Werror -d out src/cn/edu/whut/sept/zuul/*.java
printf '%s\n' help 'go east' 'go north' 'go west' quit | java -cp out cn.edu.whut.sept.zuul.Main
```

编译无警告，游戏从大学主入口外开始。执行结果如下：

| 输入 | 观察到的结果 |
| --- | --- |
| `help` | 显示 `go`、`quit`、`help`。 |
| `go east` | 进入阶梯教室，此处只显示西向出口。 |
| `go north` | 提示 `There is no door!`。 |
| `go west` | 从阶梯教室返回大学主入口外，说明上一步无效移动未改变位置。 |
| `quit` | 显示告别信息并退出。 |

## 原版代码结构

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }
    class Game {
        -Parser parser
        -Room currentRoom
        +play() void
        -processCommand(Command command) boolean
        -goRoom(Command command) void
    }
    class Parser {
        +getCommand() Command
        +showCommands() void
    }
    class CommandWords {
        +isCommand(String word) boolean
        +showAll() void
    }
    class Command {
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
    }
    class Room {
        +setExit(String direction, Room neighbor) void
        +getExit(String direction) Room
        +getLongDescription() String
    }

    Main ..> Game : 创建并启动
    Game --> Parser : 读取输入
    Game --> Room : 保存当前位置
    Game ..> Command : 处理命令
    Parser --> CommandWords : 校验命令名
    Parser ..> Command : 生成命令
    Room --> Room : 连接相邻房间
```

`Main` 是启动入口。 `Game` 初始化地图、运行命令循环并维护玩家位置。 `Parser` 读取终端输入，用 `CommandWords` 验证第一个词，将解析结果封装为 `Command`。 `Room` 保存地点描述和按方向索引的出口。

### `go east` 的处理过程

1. `Main.main()` 创建 `Game` 并调用 `play()`。创建地图时，`outside.setExit("east", theater)` 把大学入口的东向出口连到阶梯教室。
2. `Parser.getCommand()` 读取输入，从 `go east` 中取出命令名 `go` 和参数 `east`。校验命令名后，返回存有这两个词的 `Command`。
3. `Game.processCommand()` 识别 `go`，调用 `goRoom()`。它从当前房间调用 `getExit("east")`，取得阶梯教室，更新 `currentRoom`，然后显示新房间的描述和出口。
4. 如果方向没有对应出口，`getExit()` 返回 `null`，游戏显示提示，并保留原来的 `currentRoom`。

### 原版的命令扩充点

原版在 `CommandWords` 维护命令名，在 `Game.processCommand()` 用条件分支调用具体方法。新增命令时两个位置都要修改，否则可能出现命令能被识别却没有对应处理，或已有处理方法却无法通过输入校验。这个依赖关系可以作为后续重构的检查点。

## Javadoc 规范标注

参考原版 `Game.java` 的注释风格，为全部 6 个核心类（`Main`、`Game`、`Parser`、`CommandWords`、`Command`、`Room`）补齐了类说明、字段说明以及方法的 `@param` / `@return` 标注，重点补充了 `Room.getExit()` 找不到出口时返回 `null`、`CommandWords.isCommand()` 允许 `null` 输入等边界说明。后续新增的命令方法与字段均同步维护 Javadoc，使用 `javadoc -encoding UTF-8` 可完整生成文档。

## 结构优化与功能扩充

### 1. 命令分发重构（表驱动设计）

为消除原版中“命令列表在 `CommandWords`、分发逻辑在 `Game.processCommand()`”的双重维护问题：

- 在 `Game` 中定义内部函数式接口 `CommandHandler`，并使用不可变的 `LinkedHashMap<String, CommandHandler> COMMAND_HANDLERS` 统一注册命令名与处理逻辑，同时保持帮助菜单的显示顺序。
- 通过包内可见方法 `Game.commandNames()` 向 `CommandWords` 暴露只读命令名集合，`CommandWords.isCommand()` 与 `showAll()` 直接读取该集合，不再维护独立数组。
- `Game.processCommand()` 改为一次哈希表查找与回调执行；此后新增命令只需在 `COMMAND_HANDLERS` 中注册一项并实现对应方法，无需改动 `CommandWords` 或修改分支结构。

### 2. 功能扩充：`back` 多步回退

- 在 `Game` 中引入历史房间栈 `private Deque<Room> roomHistory = new ArrayDeque<>()`。
- 仅当 `goRoom()` 成功移动到相邻房间时，先将移动前的 `currentRoom` 压入栈中；缺少方向或遇到无门方向时不入栈，避免无效操作污染路径历史。
- 在 `COMMAND_HANDLERS` 中注册 `back` 命令并实现 `goBack(Command)`：
  - 若带有多余参数，输出 `Back where?` 并保持状态不变；
  - 若栈为空（处于起点或已退回起点），输出 `You cannot go back any further.`；
  - 否则弹出栈顶房间作为当前位置并输出其完整描述与出口。

### 3. 功能扩充：`look` 查看当前房间

- 在 `COMMAND_HANDLERS` 中注册 `look` 命令并实现 `look(Command)`。
- 执行时重新输出 `currentRoom.getLongDescription()`，便于玩家在多轮交互后确认当前所处房间与可用出口。
- 该命令为只读操作，不会改变 `currentRoom`，也不会向 `roomHistory` 压栈；若带有多余参数，输出 `Look at what?`。

### 4. 功能扩充：`map` 探索地图

- 在 `Game` 中引入已访问房间集合 `private Set<Room> visitedRooms = new LinkedHashSet<>()`。
- 在初始化起点以及每次 `goRoom()` 成功切换房间时将 `currentRoom` 加入集合，利用 `LinkedHashSet` 按首次到达顺序保存且自动去重。
- 在 `COMMAND_HANDLERS` 中注册 `map` 命令并实现 `printMap(Command)`：
  - 逐行打印所有已探索房间的简短描述，并在玩家当前所在房间后标记 `[current]`；
  - 使用 `back` 回退后，已探索记录保留，`[current]` 标记随当前房间同步更新；
  - 若带有多余参数，输出 `Map what?`。

### 改进后的类图

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }
    class Game {
        -Map~String, CommandHandler~ COMMAND_HANDLERS$
        -Parser parser
        -Room currentRoom
        -Deque~Room~ roomHistory
        -Set~Room~ visitedRooms
        +play() void
        ~commandNames()$ Set~String~
        -processCommand(Command command) boolean
        -goRoom(Command command) void
        -goBack(Command command) void
        -look(Command command) void
        -printMap(Command command) void
        -quit(Command command) boolean
    }
    class CommandHandler {
        <<interface>>
        +execute(Game game, Command command) boolean
    }
    class Parser {
        +getCommand() Command
        +showCommands() void
    }
    class CommandWords {
        +isCommand(String aString) boolean
        +showAll() void
    }
    class Command {
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }
    class Room {
        +setExit(String direction, Room neighbor) void
        +getShortDescription() String
        +getLongDescription() String
        +getExit(String direction) Room
    }

    Main ..> Game : 创建并启动
    Game *-- CommandHandler : 注册命令处理
    Game --> Parser : 读取输入
    Game --> Room : 当前位置 / 历史栈 / 已访问集合
    Game ..> Command : 分发执行
    Parser --> CommandWords : 校验命令名
    CommandWords ..> Game : 读取统一命令表
    Parser ..> Command : 生成命令
    Room --> Room : 连接相邻房间
```

## 单元测试与复现验证

在 `test/cn/edu/whut/sept/zuul/` 下针对命令分发与各项扩充功能编写了 4 套独立单元测试，共 **18 项测试用例**，全部通过真实游戏入口 `Main.main()` 驱动标准输入输出进行端到端验证：

| 测试类 | 用例数 | 覆盖要点 | 结果 |
| --- | --- | --- | --- |
| `CommandDispatchTest` | 4 | `go` 正常移动与无效方向、`help` 帮助列表、`quit` 参数校验、空命令与未知命令处理 | 全部通过 |
| `BackCommandTest` | 5 | 起点无法回退、连续多步回退、无效移动不污染历史、回退后再走新分支、`back` 多余参数校验 | 全部通过 |
| `LookCommandTest` | 4 | 起点查看且不污染历史、移动后查看当前房间与出口、回退后查看、`look` 多余参数校验 | 全部通过 |
| `MapCommandTest` | 5 | 起点地图显示、重复往返按首次到访顺序去重、`back` 后 `[current]` 标记更新、无效移动不污染、`map` 多余参数校验 | 全部通过 |

### 复现步骤

在仓库根目录（JDK 21 环境）执行以下命令即可完整编译源码、运行全部 18 项单元测试并生成 Javadoc：

```bash
mkdir -p out/classes out/test-classes out/javadoc
javac -encoding UTF-8 -Xlint:all -Werror -d out/classes src/cn/edu/whut/sept/zuul/*.java
javac -encoding UTF-8 -cp out/classes -d out/test-classes test/cn/edu/whut/sept/zuul/*.java
java -cp out/classes:out/test-classes cn.edu.whut.sept.zuul.CommandDispatchTest
java -cp out/classes:out/test-classes cn.edu.whut.sept.zuul.BackCommandTest
java -cp out/classes:out/test-classes cn.edu.whut.sept.zuul.LookCommandTest
java -cp out/classes:out/test-classes cn.edu.whut.sept.zuul.MapCommandTest
javadoc -encoding UTF-8 -charset UTF-8 -d out/javadoc src/cn/edu/whut/sept/zuul/*.java
```

## 分阶段开发过程记录

本次实践按照个人软件过程要求分阶段推进，每完成一个可独立验证的目标即完成测试、提交并同步推送到个人远程仓库：

| 阶段 | 提交号 | 完成内容 |
| --- | --- | --- |
| 阶段 1 | `39afa38` | 编译运行原版游戏，完成代码结构分析、命令流程梳理与原版 UML 类图（初版 `REPORT.md`） |
| 阶段 2 | `d09b6bb` | 为全部 6 个原版 Java 源文件补充规范 Javadoc 注释并验证字节码与行为一致 |
| 阶段 3 | `4e52764` | 将命令分发重构为表驱动设计，使校验、帮助与分发共用命令表，补充 `CommandDispatchTest` |
| 阶段 4 | `ac37071` | 实现 `back` 多步回退命令，补充 `BackCommandTest` 并更新帮助回归预期 |
| 阶段 5 | `62e23d7` | 实现 `look` 查看房间命令，补充 `LookCommandTest` 并验证全量测试通过 |
| 阶段 6 | `65900af` | 实现 `map` 探索地图命令，补充 `MapCommandTest` 并验证全量测试通过 |
| 阶段 7 | 本次提交 | 完善 `REPORT.md`，补齐重构方案、扩充功能说明、改进后 UML、测试结果与复现步骤 |
