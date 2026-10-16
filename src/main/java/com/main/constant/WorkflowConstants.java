package com.main.constant;

public final class WorkflowConstants {

    private WorkflowConstants() {
    }

    // Workflow stage codes
    public static final String STAGE_ICD = "1.1";
    public static final String STAGE_CMD_INPUTTER = "2.1";
    public static final String STAGE_CMD_AUTHORIZER = "3.1";
    public static final String STAGE_CSD_INPUTTER = "4.1";
    public static final String STAGE_CSD_AUTHORIZER = "5.1";

    // Audit log actions
    public static final String ACTION_CREATE = "CREATE";
    public static final String ACTION_EDIT = "EDIT/UPDATE";
    public static final String ACTION_APPROVE = "CHECK/APPROVE";
    public static final String ACTION_REJECT = "REJECT";
    public static final String ACTION_RETURN = "RETURN";
}
