package academy;

import academy.tools.AppConfig;

public interface Controller {
    boolean validate();
    void outputInformation();
    default int execute() {
        if(!validate()) return 2;

        outputInformation();
        return 0;
    }
}
