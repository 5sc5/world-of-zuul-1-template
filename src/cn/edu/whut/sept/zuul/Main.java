package cn.edu.whut.sept.zuul;

/**
 * 应用程序入口，负责创建并启动文本冒险游戏。
 */
public class Main {

    /**
     * 创建游戏实例并进入命令循环。
     * @param args 启动参数，当前实现不读取
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
