package fightfriends.commands;

public interface ICommand {
    boolean execute();

    void executeCommand();

    CommandType getType();

    String optionString();

    /** A short name for what this command acts on, shown next to its type in the main menu. */
    String summaryString();

    /** Whether the player's turn is over once this command runs. */
    boolean endsTurn();
}
