package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

/**
 * 表示地图上的一个地点，保存地点描述和沿各方向可到达的房间。
 */
public class Room
{
    /**
     * 用于位置提示的简短地点描述。
     */
    private String description;
    /**
     * 从方向名称到相邻房间的映射。
     */
    private HashMap<String, Room> exits;

    /**
     * 创建一个尚未设置出口的房间。
     * @param description 地点描述
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 设置一个单向出口。为同一方向再次设置出口时会替换原连接。
     * @param direction 出口方向
     * @param neighbor 沿该方向可到达的房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 读取地点的简短描述。
     * @return 创建房间时提供的描述
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 生成终端中显示的当前位置说明。
     * @return 地点描述及另起一行的可用出口
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 将出口方向拼接成一行。
     * @return 以 {@code Exits:} 开头的出口列表
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 查询指定方向的出口。
     * @param direction 要查找的出口方向
     * @return 沿该方向可到达的房间，找不到时返回 {@code null}
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}


