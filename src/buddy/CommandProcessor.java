package buddy;

public class CommandProcessor {

    public CommandResult processCommand(String commandText) {
        String cmd = commandText.toLowerCase();

        if (cmd.contains("time")) return new CommandResult(InfoActions.getTime());

        if (cmd.contains("date")) return new CommandResult(InfoActions.getDate());

        if (cmd.contains("hello") || cmd.contains("hi")) return new CommandResult(FunActions.greeting());

        if (cmd.contains("joke")) return new CommandResult(FunActions.randomJoke());

        if (cmd.contains("open notepad")) return new CommandResult(SystemActions.openNotepad());

        if (cmd.contains("open calculator")) return new CommandResult(SystemActions.openCalculator());

        return new CommandResult("Sorry, I did not understand that command.");
    }
}

