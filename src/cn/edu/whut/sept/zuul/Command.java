package cn.edu.whut.sept.zuul;

/**
 * 保存解析器从一行输入中提取的命令名和可选参数。
 */
public class Command
{
    /**
     * 通过校验的命令名，未知命令使用 {@code null}。
     */
    private String commandWord;
    /**
     * 输入中的第二个词，未提供时为 {@code null}。
     */
    private String secondWord;

    /**
     * 创建解析结果。
     * @param firstWord 命令名，未知命令使用 {@code null}
     * @param secondWord 命令参数，允许为 {@code null}
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 读取命令名。
     * @return 已识别的命令名，未知命令返回 {@code null}
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 读取命令参数。
     * @return 第二个词，未提供时返回 {@code null}
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断解析器是否未识别出有效命令。
     * @return 命令名为 {@code null} 时返回 {@code true}
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断输入是否包含第二个词。
     * @return 参数存在时返回 {@code true}
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
