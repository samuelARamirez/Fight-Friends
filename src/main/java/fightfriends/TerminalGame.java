package fightfriends;

import fightfriends.battle.RandomChoiceProvider;
import fightfriends.battle.TerminalChoiceProvider;
import fightfriends.characters.CharacterFactory;
import fightfriends.characters.Player;
import fightfriends.commands.CommandFactory;
import fightfriends.commands.TerminalCommandProvider;

import java.io.PrintStream;
import java.awt.GraphicsEnvironment;
import fightfriends.ui.WorldMapObserver;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Scanner;

/** Command line entry point: a person chooses every command, and the game goes until the player is out or quits. */
public class TerminalGame {

    public static void main(String[] args){
        play(new Scanner(System.in), System.out, new Random());
    }

    public static void play(Scanner input, PrintStream output, Random random){
        output.print("What is your name? ");
        output.flush();
        String name = input.hasNextLine() ? input.nextLine().trim() : "";
        CharacterFactory characterFactory = new CharacterFactory();
        Player player = (Player) (name.isEmpty() ? characterFactory.createPlayer() : characterFactory.createPlayer(name));

        CommandFactory commandFactory = new CommandFactory(new TerminalChoiceProvider(input, output, random),
                new RandomChoiceProvider(random));
        World world = FightFriends.buildWorld(player, random);
        FightFriends game = new FightFriends(world,
                new TerminalCommandProvider(input, output, commandFactory), FightFriends.UNLIMITED_TURNS);
        WorldMapObserver map = null;
        if (!GraphicsEnvironment.isHeadless()) {
            map = new WorldMapObserver(world);
            game.attach(map);
        }
        try {
            game.play();
        } catch (NoSuchElementException closedInput) {
            // closing the input (Ctrl+D, or Ctrl+Z then Enter on Windows) is how a person stops playing
        } finally {
            if (map != null) {
                game.detach(map);
                map.close();
            }
        }
        output.println("Thanks for playing!");
    }
}
