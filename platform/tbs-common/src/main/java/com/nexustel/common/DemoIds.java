package com.nexustel.common;

public final class DemoIds {
    public static final String ADMIN_ID = "a00000000000000000000001";
    public static final String SUPPORT_ID = "a00000000000000000000002";
    public static final String USER_1 = "a00000000000000000000011";
    public static final String USER_2 = "a00000000000000000000012";
    public static final String USER_3 = "a00000000000000000000013";

    public static final String CUST_1 = "b00000000000000000000011";
    public static final String CUST_2 = "b00000000000000000000012";
    public static final String CUST_3 = "b00000000000000000000013";

    public static final String PLAN_SAVER = "c00000000000000000000499";
    public static final String PLAN_PRO = "c00000000000000000000799";
    public static final String PLAN_MAX = "c00000000000000000001299";
    public static final String PLAN_ENT = "c00000000000000000002499";

    public static final String SUB_1 = "d00000000000000000000011";
    public static final String SUB_2 = "d00000000000000000000012";
    public static final String SUB_3 = "d00000000000000000000013";

    public static final String INV_10000 = "e00000000000000000010000";
    public static final String INV_10001 = "e00000000000000000010001";
    public static final String INV_10002 = "e00000000000000000010002";

    public static final String PAY_1 = "f00000000000000000000011";
    public static final String PAY_2 = "f00000000000000000000012";

    public static final String USE_1 = "ab0000000000000000000001";
    public static final String USE_2 = "ab0000000000000000000002";
    public static final String USE_3 = "ab0000000000000000000003";
    public static final String USE_4 = "ab0000000000000000000004";
    public static final String USE_5 = "ab0000000000000000000005";
    public static final String USE_6 = "ab0000000000000000000006";
    public static final String USE_7 = "ab0000000000000000000007";

    public static final String NOTIF_1 = "bb0000000000000000000001";
    public static final String NOTIF_2 = "bb0000000000000000000002";
    public static final String NOTIF_3 = "bb0000000000000000000003";

    public static final String DEMO_PASSWORD = "Password@123";

    static {
        assertLen(ADMIN_ID);
        assertLen(CUST_1);
        assertLen(PLAN_SAVER);
        assertLen(PLAN_MAX);
        assertLen(INV_10001);
        assertLen(USE_1);
        assertLen(NOTIF_1);
    }

    private DemoIds() {
    }

    private static void assertLen(String id) {
        if (id.length() != 24) {
            throw new ExceptionInInitializerError(id + " length " + id.length());
        }
    }
}
