package fightfriends.artifacts;

import fightfriends.Die;
import fightfriends.RandomDie;

import fightfriends.Collectible;
import fightfriends.Gold;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ArtifactFactory {
    private final String[] foodNames = {"apple", "bread", "wild berry", "cherries", "cheese"};
    private final String[] potionNames = {"Magic Elixir", "Water of Life", "Fruit Juice", "Baja Blast"};
    private final String[] leashNames = {"Rope Leash", "Silk Leash", "Iron Chain", "Vine Lasso"};
    private final Random rand = new Random();

    private static final double MIN_FOOD_HP = 0.5;
    private static final double MAX_FOOD_HP = 2.0;
    private static final double MEAN_FOOD_HP = (MAX_FOOD_HP + MIN_FOOD_HP)/2.0;
    private static final double STD_DEV_FOOD_HP = (MAX_FOOD_HP - MIN_FOOD_HP)/3.0;

    // potion values are percents: heal percent of max health, attack boost percent for the next battle
    private static final double MIN_POTION_HEAL_PERCENT = 20.0;
    private static final double MAX_POTION_HEAL_PERCENT = 50.0;
    private static final double MEAN_POTION_HEAL_PERCENT = (MAX_POTION_HEAL_PERCENT + MIN_POTION_HEAL_PERCENT)/2.0;
    private static final double STD_DEV_POTION_HEAL_PERCENT = (MAX_POTION_HEAL_PERCENT - MIN_POTION_HEAL_PERCENT)/3.0;
    private static final double MIN_POTION_STRENGTH_PERCENT = 10.0;
    private static final double MAX_POTION_STRENGTH_PERCENT = 30.0;
    private static final double MEAN_POTION_STRENGTH_PERCENT = (MAX_POTION_STRENGTH_PERCENT + MIN_POTION_STRENGTH_PERCENT)/2.0;
    private static final double STD_DEV_POTION_STRENGTH_PERCENT = (MAX_POTION_STRENGTH_PERCENT - MIN_POTION_STRENGTH_PERCENT)/3.0;

    private static final String GOLD_NAME = "Gold";
    private static final double MIN_AMT_GOLD = 10;
    private static final double MAX_AMT_GOLD = 50;
    private static final double MIN_LEASH_CAPTURE_POWER = 20;
    private static final double MAX_LEASH_CAPTURE_POWER = 80;

    private static final double CHANCE_OF_FOOD = .4;
    private static final double CHANCE_OF_POTION = .4;
    private static final double CHANCE_OF_LEASH = 1-(CHANCE_OF_FOOD+CHANCE_OF_POTION);


    private double getRandomFoodHP(){
        double randomValue =  rand.nextGaussian(MEAN_FOOD_HP, STD_DEV_FOOD_HP);
        if(randomValue < MIN_FOOD_HP){
            randomValue = MIN_FOOD_HP;
        }else if(randomValue > MAX_FOOD_HP){
            randomValue = MAX_FOOD_HP;
        }
        return randomValue;
    }

    private String getRandomFoodName(){
        return foodNames[rand.nextInt(0, foodNames.length)];
    }

    private double getRandomPotionHealPercent(){
        double randomValue =  rand.nextGaussian(MEAN_POTION_HEAL_PERCENT, STD_DEV_POTION_HEAL_PERCENT);
        if(randomValue < MIN_POTION_HEAL_PERCENT){
            randomValue = MIN_POTION_HEAL_PERCENT;
        }else if(randomValue > MAX_POTION_HEAL_PERCENT){
            randomValue = MAX_POTION_HEAL_PERCENT;
        }
        return randomValue;
    }

    private double getRandomPotionStrengthPercent(){
        double randomValue =  rand.nextGaussian(MEAN_POTION_STRENGTH_PERCENT, STD_DEV_POTION_STRENGTH_PERCENT);
        if(randomValue < MIN_POTION_STRENGTH_PERCENT){
            randomValue = MIN_POTION_STRENGTH_PERCENT;
        }else if(randomValue > MAX_POTION_STRENGTH_PERCENT){
            randomValue = MAX_POTION_STRENGTH_PERCENT;
        }
        return randomValue;
    }

    private String getRandomPotionName(){
        return potionNames[rand.nextInt(0, potionNames.length)];
    }

    public Collectible createGold(String name, double amount){
        return new Gold(name, amount);
    }

    public Collectible createGold(){
        return createGold(GOLD_NAME, rand.nextDouble(MIN_AMT_GOLD, MAX_AMT_GOLD));
    }

    public Artifact createArtifact(){
        double randomNumber = rand.nextDouble();
        if(randomNumber < CHANCE_OF_FOOD){
            return createFood();
        }else if(randomNumber < CHANCE_OF_FOOD+CHANCE_OF_POTION){
            return createPotion();
        }
        return createLeash();
    }

    public Artifact createFood(String name, double healthValue){
        return new Food(name, healthValue);
    }

    public Artifact createFood(){
        return createFood(getRandomFoodName(), getRandomFoodHP());
    }
    
    public Artifact createPotion(String name, double healPercent, double strengthBoostPercent){
        return new FriendPotion(name, healPercent, strengthBoostPercent);
    }
    
    public Artifact createPotion(){
        return createPotion(getRandomPotionName(), getRandomPotionHealPercent(), getRandomPotionStrengthPercent());
    }
    
    public List<Artifact> createNFoods(int nFoods){
        List<Artifact> foods = new ArrayList<>(nFoods);
        for(int i=0; i<nFoods; i++){
            foods.add(createFood());
        }
        return foods;
    }
    
    public List<Artifact> createNPotions(int nPotions){
        List<Artifact> potions = new ArrayList<>(nPotions);
        for(int i=0; i<nPotions; i++){
            potions.add(createPotion());
        }
        return potions;
    }

    private String getRandomLeashName(){
        return leashNames[rand.nextInt(0, leashNames.length)];
    }

    public Leash createLeash() {
        return createLeash(getRandomLeashName(), rand.nextDouble(MIN_LEASH_CAPTURE_POWER, MAX_LEASH_CAPTURE_POWER));
    }

    public Leash createLeash(String name, double capturePower) {
        return createLeash(name, capturePower, RandomDie.hundredSided());
    }
    public Leash createLeash(String name, double capturePower, Die die) {
        return new Leash(name, capturePower, die);
    }
}
