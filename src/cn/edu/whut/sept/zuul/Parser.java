package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 从终端读取一行输入，并将命令名和可选参数封装为 {@link Command}。
 */
public class Parser
{
    /**
     * 用于验证命令名和打印帮助的命令表。
     */
    private CommandWords commands;
    /**
     * 由标准输入逐行读取用户输入的扫描器。
     */
    private Scanner reader;

    /**
     * 创建读取标准输入的解析器和命令表。
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 打印提示符并读取一行输入，仅取前两个以空白分隔的词。
     * @return 命令及其参数，空行或未知命令的命令名为 {@code null}
     * @throws java.util.NoSuchElementException 标准输入结束且没有可读行
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();   
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 通过命令表输出可用的命令名。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
