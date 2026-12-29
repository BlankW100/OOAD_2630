package itms.control;

/**
 * &lt;&lt;control&gt;&gt; Lightweight outcome object returned by controller actions.
 * Carries a success flag + human-readable message so the boundary layer can
 * display feedback without embedding any business logic. Shared by all four
 * controllers to keep result handling uniform.
 */
public final class Result {

    private final boolean success;
    private final String message;

    private Result(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public static Result ok(String message) {
        return new Result(true, message);
    }

    public static Result fail(String message) {
        return new Result(false, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }
}
