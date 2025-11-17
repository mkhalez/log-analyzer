package academy;

import academy.tools.AppConfig;

public interface Controller {
    boolean validate(AppConfig config);
    boolean execute();
}
