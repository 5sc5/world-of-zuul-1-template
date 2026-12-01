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
