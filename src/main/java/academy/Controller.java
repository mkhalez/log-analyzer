package academy;

import academy.tools.AppConfig;

public interface Controller {
    boolean validate();
    default int execute() {
        if(!validate()) return 2;

        return 0;
    }
}
