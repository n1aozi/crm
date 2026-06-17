/**
 * @author hellowolrd  2026/06/17 10:30
 * @description: 菜单类型枚举（1目录 2菜单 3按钮）
 */
package com.ccsu.crm.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum MenuType {

    DIRECTORY(1, "目录"),
    MENU(2, "菜单"),
    BUTTON(3, "按钮");

    @EnumValue
    private final int code;
    private final String desc;

    MenuType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
