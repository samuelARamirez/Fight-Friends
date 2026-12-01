package fightfriends;

import fightfriends.battle.RandomChoiceProvider;
import fightfriends.characters.Player;
import fightfriends.commands.AutomaticCommandProvider;
import fightfriends.commands.CommandFactory;
import fightfriends.commands.CommandProvider;
import fightfriends.commands.ICommand;
import fightfriends.move.RandomMoveProvider;
import fightfriends.purchase.BuyEverythingProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Random;
import java.util.ArrayList;
import java.util.List;
import fightfriends.observers.Observer;
import fightfriends.observers.Subject;


/** Runs a game of Fight Friends; see TerminalGame for playing it from the command line. */
public class FightFriends implements Subject {
    private final List<Observer> observers = new ArrayList<>();

    @Override
    public void attach(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void detach(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(String event) {
        for (Observer observer : List.copyOf(observers)) {
            observer.update(event);
        }
    }
    private static final Logger logger = LoggerFactory.getLogger(FightFriends.class);
    private static final int DEFAULT_MAX_TURNS = 100;
    public static final int UNLIMITED_TURNS = Integer.MAX_VALUE;
    public static final int WORLD_SIZE = 10;
    public static final int VILLAGE_X = WORLD_SIZE / 2;
    public static final int VILLAGE_Y = WORLD_SIZE / 2;

    private final World world;
    private final CommandProvider commands;
    private final int maxTurns;
    private int turnCount = 0;

    public FightFriends(World world){
        this(world, new AutomaticCommandProvider(new RandomMoveProvider(new Random()), new BuyEverythingProvider(),
                new CommandFactory(new RandomChoiceProvider(new Random()), new RandomChoiceProvider(new Random()))),
                DEFAULT_MAX_TURNS);
    }

    public FightFriends(World world, CommandProvider commands, int maxTurns){
        this.world = world;
        this.commands = commands;
        this.maxTurns = maxTurns;
    }

    /** A 10 x 10 world with the home village (one merchant, one trainer) and the player in the center. */
    public static World buildWorld(Player player, Random random){
        return new World.Builder(random)
                .randomGridOfNxM(WORLD_SIZE, WORLD_SIZE)
                .setHomeVillageAtXY(VILLAGE_X, VILLAGE_Y)
                .addPlayerAtXY(VILLAGE_X, VILLAGE_Y, player)
                .populateAreasRandomly()
                .build();
    }

    public void play(){
        notifyObservers("Game started");
        logger.info("{} starts in {}", world.getPlayer().getName(), world.getPlayerArea().getName());
        while (playerIsAlive() && !isGameOver()) {
            playTurn();
        }
        logger.info("Game over after {} turns", turnCount);
        notifyObservers("Game over");
    }

    // The player keeps acting until a command ends the turn, such as moving or resting.
    private void playTurn(){
        turnCount++;
        ICommand command;
        do {
            command = commands.chooseCommand(world);
            command.executeCommand();
            notifyObservers("Turn " + turnCount + ": " + command.getType());
        } while (!command.endsTurn() && playerIsAlive());
    }

    //TODO: add a win condition once a person can play (the game is endless for now)
    public boolean isGameOver(){
        return turnCount >= maxTurns;
    }

    public int getTurnCount(){
        return turnCount;
    }

    public boolean playerIsAlive(){
        return world.getPlayer() != null && world.getPlayer().isAlive();
    }

}
