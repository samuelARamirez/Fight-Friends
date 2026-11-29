package fightfriends.characters;

import fightfriends.Collectible;
import fightfriends.Gold;
import fightfriends.artifacts.Artifact;
import fightfriends.artifacts.ArtifactFactory;
import fightfriends.friends.Friend;
import fightfriends.friends.FriendFactory;

import java.util.*;

public class CharacterFactory {
    private static final ArtifactFactory artifactFactory = new ArtifactFactory();
    private static final FriendFactory friendFactory = new FriendFactory();
    private static final Random rand = new Random();

    private static final String[] MERCHANT_NAMES = {"Melvin", "Marv", "Marco", "Mlav the Blacksmith", "Madeline" };
    private static final String[] TRAINER_NAMES = {"Steve", "Anthony", "Bartholomew", "Anita", "Lestra", "Daphne",
            "Violet", "Tegan"};

    private static final int DEFAULT_NUM_ITEMS_FOR_SALE = 3;
    private static final double DEFAULT_GOLD_PER_POWER = 2.5;
    private static final double CHANCE_OF_POTION = .4;
    private static final double CHANCE_OF_FOOD = .4;
    private static final double CHANCE_OF_GOLD = 1-(CHANCE_OF_FOOD+CHANCE_OF_POTION);
    private static final double MIN_AMT_GOLD = 10;
    private static final double MAX_AMT_GOLD = 50;
    private static final int MIN_TRAINER_SKILL_LEVEL = 1;
    private static final int MAX_TRAINER_SKILL_LEVEL = 10;
    private static final int DEFAULT_NUM_TRAINER_FRIENDS = 3;
    private static final double MIN_FRIEND_LEVEL_RATIO = .6;

    private static String getRandomMerchantName(){
        return MERCHANT_NAMES[rand.nextInt(0, MERCHANT_NAMES.length)];
    }


    private static String getRandomTrainerName(){
        return TRAINER_NAMES[rand.nextInt(0, TRAINER_NAMES.length)];
    }

    private static int getRandomTrainerSkillLevel(){
        return rand.nextInt(MIN_TRAINER_SKILL_LEVEL, MAX_TRAINER_SKILL_LEVEL + 1);
    }

    // friends are between 60% and 100% of the trainer's skill level, and never below level 1
    private List<Friend> getRandomTrainerFriends(int skillLevel){
        int minFriendLevel = Math.max(1, (int) Math.ceil(skillLevel * MIN_FRIEND_LEVEL_RATIO));
        List<Friend> friends = new ArrayList<>(DEFAULT_NUM_TRAINER_FRIENDS);
        for(int i=0; i<DEFAULT_NUM_TRAINER_FRIENDS; i++){
            friends.add(friendFactory.createFriend(rand.nextInt(minFriendLevel, skillLevel + 1)));
        }
        return friends;
    }

    private static double findPrice(Collectible item){
        return item.getPower()*DEFAULT_GOLD_PER_POWER;
    }

    //TODO add in the ability to randomly sell friends
    private Map<Collectible, Double> getRandomMerchantItems(){
        Map<Collectible, Double> itemsForSale = new HashMap<>();
        for(int i=0;i<DEFAULT_NUM_ITEMS_FOR_SALE; i++){
            double randomNumber = rand.nextDouble(0, 1);
            Collectible itemForSale;
            if(randomNumber < CHANCE_OF_FOOD ){
                //make food
                 itemForSale = artifactFactory.createFood();
            }else if(randomNumber < CHANCE_OF_FOOD+CHANCE_OF_POTION){
                //make potion
                itemForSale = artifactFactory.createPotion();
            }else{
                //make gold
                //TODO don't use concrete subclass here, maybe need a CollectibleFactory?
                itemForSale = new Gold("Gold", rand.nextDouble(MIN_AMT_GOLD, MAX_AMT_GOLD));
            }
            itemsForSale.put(itemForSale, findPrice(itemForSale));
        }
        return itemsForSale;
    }

    public Character createMerchant(){
        return createMerchant(getRandomMerchantName(), getRandomMerchantItems());
    }

    public Character createMerchant(String name, Map<Collectible, Double> itemsForSale){
        return new Merchant(name, itemsForSale);
    }

    public Character createTrainer(){
        return createTrainer(getRandomTrainerName(), getRandomTrainerSkillLevel());
    }

    public Character createTrainer(String name, int skillLevel){
        if(skillLevel < 1){
            throw new IllegalArgumentException("Trainer skill level must be at least 1");
        }
        Trainer trainer = new Trainer(name);
        for(Friend friend : getRandomTrainerFriends(skillLevel)){
            trainer.addFriend(friend);
        }
        return trainer;
    }

    public Character createTrainer(String name){
        return new Trainer(name);

    }

    public Character createPlayer(){
        //TODO this should be looked at to make sure its working
        return createPlayer(getRandomTrainerName());
    }

    public Character createPlayer(String name){
        //TODO probably need to update fields in this function
        return new Player(name);

    }


}
