package cn.edu.whut.sept.zuul;

/**
 * 维护原版游戏支持的命令名，并提供校验和帮助输出。
 */
public class CommandWords
{
    /**
     * 可用命令名，排列顺序也是帮助菜单的显示顺序。
     */
    private static final String[] validCommands = {
            "go", "quit", "help"
    };

    /**
     * 创建命令名校验对象。
     */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 检查输入是否与某个已知命令名完全匹配。
     * @param aString 待检查的命令名，允许为 {@code null}
     * @return 匹配时返回 {@code true}，否则返回 {@code false}
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 按命令表的顺序将可用命令名打印到标准输出。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
