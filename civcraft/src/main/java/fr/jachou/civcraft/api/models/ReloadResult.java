package fr.jachou.civcraft.api.models;

public class ReloadResult {
    private final boolean success;
    private final String module;
    private final String message;
    private final String exceptionSummary;

    public ReloadResult(boolean success, String module, String message, String exceptionSummary) {
        this.success = success;
        this.module = module;
        this.message = message;
        this.exceptionSummary = exceptionSummary;
    }

    public static ReloadResult success(String module, String message) {
        return new ReloadResult(true, module, message, "");
    }

    public static ReloadResult failure(String module, String message, Throwable throwable) {
        String summary = "";
        if (throwable != null) {
            summary = throwable.getClass().getSimpleName();
            if (throwable.getMessage() != null && !throwable.getMessage().isBlank()) {
                summary += ": " + throwable.getMessage();
            }
        }
        return new ReloadResult(false, module, message, summary);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getModule() {
        return module;
    }

    public String getMessage() {
        return message;
    }

    public String getExceptionSummary() {
        return exceptionSummary;
    }
}
