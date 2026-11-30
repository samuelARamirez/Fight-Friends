package fightfriends.artifacts;

import fightfriends.Gold;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

public class ArtifactTest {
    private static final ArtifactFactory factory = new ArtifactFactory();

    @Test
    void testFoodConstruction(){
        final double HP = 5.1;
        final String NAME = "Bread";
        Food testFood = (Food) factory.createFood(NAME, HP);

        assertEquals(NAME, testFood.getName());
        assertEquals(HP, testFood.getNutrition());
    }

    @Test
    void testFoodListConstruction(){
        final int N_FOODS = 10;
        List<Artifact> foods = factory.createNFoods(N_FOODS);

        assertEquals(N_FOODS, foods.size());
    }

    @Test
    void testPotionConstruction(){
        final double HEAL_PERCENT = 25.1;
        final double STRENGTH_PERCENT = 16.2;
        final String NAME = "Silly Juice";
        FriendPotion testPotion = (FriendPotion) factory.createPotion(NAME, HEAL_PERCENT, STRENGTH_PERCENT);

        assertEquals(NAME, testPotion.getName());
        assertEquals(HEAL_PERCENT, testPotion.getHealPercent());
        assertEquals(STRENGTH_PERCENT, testPotion.getStrengthBoostPercent());
    }

    @Test
    void testPotionListConstruction(){
        final int N_POTIONS = 10;
        List<Artifact> potions = factory.createNPotions(N_POTIONS);

        assertEquals(N_POTIONS, potions.size());
    }

    @Test
    void testFoodPower() {
        Artifact food = factory.createFood("Bread", 3.5);
        assertEquals(3.5, food.getPower());
    }

    @Test
    void testPotionPower() {
        // every 10 percent is worth 1 power
        Artifact potion = factory.createPotion("Potion", 35, 20);
        assertEquals(5.5, potion.getPower());
    }

    @Test
    void testFoodDescriptionIncludesNameAndNutrition() {
        Artifact food = factory.createFood("Bread", 3.5);
        assertTrue(food.toString().contains("Bread"));
        assertTrue(food.toString().contains(String.format("%.2f", 3.5)));
    }

    @Test
    void testPotionDescriptionIncludesNameAndStats() {
        Artifact potion = factory.createPotion("Potion", 3.5, 2.0);
        assertTrue(potion.toString().contains("Potion"));
        assertTrue(potion.toString().contains(String.format("%.2f", 3.5)));
        assertTrue(potion.toString().contains(String.format("%.2f", 2.0)));
    }

    @Test
    void testRandomGoldConstruction(){
        for(int i=0; i<20; i++){
            Gold gold = assertInstanceOf(Gold.class, factory.createGold());
            assertEquals("Gold", gold.getName());
            assertTrue(gold.getAmount() >= 10 && gold.getAmount() < 50);
        }
    }

    @Test
    void testRandomArtifactConstruction(){
        for(int i=0; i<20; i++){
            Artifact artifact = factory.createArtifact();
            assertTrue(artifact instanceof Food || artifact instanceof FriendPotion || artifact instanceof Leash);
        }
    }

    @Test
    void testRandomLeashConstruction(){
        for(int i=0; i<20; i++){
            Leash leash = factory.createLeash();
            assertTrue(leash.getCapturePower() >= 20 && leash.getCapturePower() < 80);
            assertTrue(leash.getName().contains("Leash") || leash.getName().contains("Chain")
                    || leash.getName().contains("Lasso"));
        }
    }

    @Test
    void testRandomPotionsUsePercentRanges(){
        for(int i=0; i<20; i++){
            FriendPotion potion = (FriendPotion) factory.createPotion();
            assertTrue(potion.getHealPercent() >= 20 && potion.getHealPercent() <= 50);
            assertTrue(potion.getStrengthBoostPercent() >= 10 && potion.getStrengthBoostPercent() <= 30);
        }
    }
}
