package com.gamemanager.games.snake;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SnakeGameTest {
    
    @Test
    public void testNewGame(){
        SnakeGame game = new SnakeGame();

        assertEquals(3, game.getSnake().size());
        assertEquals(0, game.getScore());
        assertFalse(game.isOver());
    }

    @Test 
    public void testWallCollsion(){
        SnakeGame game = new SnakeGame();
        //keeps moving until it hits a wall.
        for(int i = 0; i < SnakeGame.GRID_SIZE; i++){
            if(game.isOver()){
                break;
            }
            game.move();
        }
        //game should end after hitting wall
        assertTrue(game.isOver());
    }

    @Test
    public void testMovement(){
        SnakeGame game = new SnakeGame();

        SnakeGame.Position oldHead = game.getSnake().get(0);
        SnakeGame.Direction direction = game.getDirection();

        game.move();
        SnakeGame.Position newHead = game.getSnake().get(0);

        switch(direction){
            case UP -> assertEquals(oldHead.y() - 1, newHead.x());
            case DOWN -> assertEquals(oldHead.y() + 1, newHead.x());
            case LEFT -> assertEquals(oldHead.x() - 1, newHead.y());
            case RIGHT -> assertEquals(oldHead.x() + 1, newHead.y());
        }
        assertFalse(game.isOver());
    }

    @Test 
    public void testFoodSpawn(){
        SnakeGame game = new SnakeGame();
        SnakeGame.Position food = game.getFood();

        assertNotNull(food);
        assertFalse(game.getSnake().contains(food));
        assertTrue(food.x() >= 0);
        assertTrue(food.x() < SnakeGame.GRID_SIZE);
        assertTrue(food.y() >= 0);
        assertTrue(food.y() < SnakeGame.GRID_SIZE);

    }

    @Test
    public void testReset(){
    SnakeGame game = new SnakeGame();
    //move snake before reset
    game.move();
    game.move();
    game.reset();

    assertEquals(3, game.getSnake().size());
    assertEquals(0, game.getScore());
    assertFalse(game.isOver());
    }

    @Test
    public void testOppositeDirection(){
        SnakeGame game = new SnakeGame();
        SnakeGame.Direction original = game.getDirection();
        SnakeGame.Direction opposite;

        switch(original){
            case UP -> opposite = SnakeGame.Direction.DOWN;
            case DOWN -> opposite = SnakeGame.Direction.UP;
            case LEFT -> opposite = SnakeGame.Direction.RIGHT;
            case RIGHT -> opposite = SnakeGame.Direction.LEFT;
            default -> throw new IllegalStateException("Unexpected value: " + original);
        }

        game.changeDirection(opposite);
        game.move();
            assertEquals(original, game.getDirection());
            assertFalse(game.isOver());
        }

        @Test 
        public void testMoveAfterGameOver(){
            SnakeGame game = new SnakeGame();
            
            while(!game.isOver()){
                game.move();
            }

            SnakeGame.Position finalHead = game.getSnake().get(0);
            game.move();

            assertEquals(finalHead, game.getSnake().get(0));
            assertTrue(game.isOver());
        }
    }
