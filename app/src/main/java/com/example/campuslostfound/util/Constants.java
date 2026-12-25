package com.example.campuslostfound.util;

/**
 * 全局常量：广播 action、Intent extra 和状态值。
 */
public final class Constants {

    public static final String ACTION_ITEM_CHANGED =
            "com.example.campuslostfound.action.ITEM_CHANGED";

    public static final String EXTRA_ITEM_ID = "item_id";

    public static final String STATUS_UNMATCHED = "未匹配";
    public static final String STATUS_MATCHED = "已匹配";

    public static final String TYPE_LOST = "寻物";
    public static final String TYPE_FOUND = "招领";

    private Constants() {
    }
}
