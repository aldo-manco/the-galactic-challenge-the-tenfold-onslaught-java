package org.aldomanco.levels;

import org.aldomanco.enemy_types.EnemyType;
import org.aldomanco.enemy_types.EnemyTypeBasic;
import org.aldomanco.game_screen.BasicBlocks;
import org.aldomanco.game_screen.Player;
import org.aldomanco.handler.EnemyBulletHandler;
import org.aldomanco.sound.Sound;

import java.awt.*;
import java.util.ArrayList;

/**
 * Created by unieuro on 1/4/2020.
 */
public class Level {

    private Player player;
    private ArrayList<EnemyType> enemies = new ArrayList<>();
    private EnemyBulletHandler bulletHandler;

    private Sound beep, boop;
    private boolean beep_OR_boop;

    private int limitBullet;
    private double speedEnemies;
    private int scoreIncrement;
    private int violence;
    private double bulletSpeed;

    private int currentLevel;
    private int rowsOfEnemies;

    public Level(Player player, EnemyBulletHandler bulletHandler, int limit, double speedEnemies, int scoreIncrement, int violence, int currentLevel, int rowsOfEnemies) {
        this(player, bulletHandler, limit, speedEnemies, scoreIncrement, violence, 2.5d, currentLevel, rowsOfEnemies);
    }

    public Level(Player player, EnemyBulletHandler bulletHandler, int limit, double speedEnemies, int scoreIncrement, int violence, double bulletSpeed, int currentLevel, int rowsOfEnemies) {

        this.player = player;
        this.bulletHandler = bulletHandler;

        this.speedEnemies = speedEnemies;
        this.scoreIncrement = scoreIncrement;
        this.violence = violence;
        this.bulletSpeed = bulletSpeed;

        this.currentLevel = currentLevel;
        this.rowsOfEnemies = rowsOfEnemies;

        addEnemies();

        this.player.setLimitBullet(limit);
        limitBullet = limit;

        beep = new Sound("/org/aldomanco/media/sounds/beep.wav");
        boop = new Sound("/org/aldomanco/media/sounds/boop.wav");
    }

    public void draw(Graphics2D graphics) {

        if (enemies == null) {
            return;
        }

        for (int i = 0; i < enemies.size(); i++) {
            enemies.get(i).draw(graphics);
        }
        bulletHandler.draw(graphics);
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    @SuppressWarnings("all")
    public void update(double lastLoopTicks, BasicBlocks blocks) {

        if (enemies == null) {
            return;
        }

        for (int i = 0; i < enemies.size(); i++) {
            enemies.get(i).update(lastLoopTicks, blocks, player);
        }

        for (int i = 0; i < enemies.size(); i++) {
            enemies.get(i).hasCollided(i, blocks, player, enemies);
        }

        bulletHandler.update(lastLoopTicks, blocks, player);
        hasDirectionChanged(lastLoopTicks);
    }

    public void hasDirectionChanged(double lastLoopTicks) {

        if (enemies == null) {
            return;
        }

        for (int i = 0; i < enemies.size(); i++) {

            if (enemies.get(i).isOutOfBounds()) {
                changeDirectionAllEnemies(lastLoopTicks);
            }
        }
    }

    @SuppressWarnings("all")
    public void changeDirectionAllEnemies(double lastLoopTicks) {

        for (int i = 0; i < enemies.size(); i++) {
            enemies.get(i).changeDirection(lastLoopTicks);
        }

        if (beep_OR_boop) {
            beep_OR_boop = false;
            boop.play();
        } else {
            beep_OR_boop = true;
            beep.play();
        }
    }

    public void setCurrentLevel(int currentLevel) {
        this.currentLevel = currentLevel;
    }

    @SuppressWarnings("all")
    public boolean isGameOver() {

        for (int i = 0; i < enemies.size(); i++) {

            EnemyTypeBasic currentEnemy = (EnemyTypeBasic) enemies.get(i);

            if (currentEnemy.getRectangle().y > 390) {
                return true;
            }

            if(player.getLimitBullet()<=0){
                return true;
            }
        }

        return player.getHealth() <= 0;
    }

    public void setScoreIncrement(int scoreIncrement) {
        this.scoreIncrement = scoreIncrement;
    }

    public boolean isComplete() {
        return enemies.isEmpty();
    }

    public void destroy() {

    }

    public void reset() {
        player.reset();
        enemies.clear();
        addEnemies();

        bulletHandler.reset();
    }

    @SuppressWarnings("all")
    public void addEnemies() {
        addEnemiesForMode(enemies, bulletHandler, speedEnemies, scoreIncrement, violence, bulletSpeed, rowsOfEnemies, 1);
    }

    static void addEnemiesForMode(ArrayList<EnemyType> enemies, EnemyBulletHandler bulletHandler,
                                  double speedEnemies, int scoreIncrement, int violence,
                                  double bulletSpeed, int rowsOfEnemies, int stateMachine) {
        String[] fiveRowSprites = {
            "/org/aldomanco/media/sprites/Invader1.png",
            "/org/aldomanco/media/sprites/Invader2.png",
            "/org/aldomanco/media/sprites/Invader3.png",
            "/org/aldomanco/media/sprites/Invader4.png",
            "/org/aldomanco/media/sprites/Invader6.png"
        };
        String[] sixRowSprites = {
            "/org/aldomanco/media/sprites/Invader1.png",
            "/org/aldomanco/media/sprites/Invader2.png",
            "/org/aldomanco/media/sprites/Invader3.png",
            "/org/aldomanco/media/sprites/Invader4.png",
            "/org/aldomanco/media/sprites/Invader5.png",
            "/org/aldomanco/media/sprites/Invader6.png"
        };
        String[] sprites = (rowsOfEnemies == 6) ? sixRowSprites : fiveRowSprites;

        for (int y = 0; y < rowsOfEnemies; y++) {
            String spritePath = (y < sprites.length) ? sprites[y] : sprites[sprites.length - 1];
            for (int x = 0; x < 10; x++) {
                EnemyType enemy = new EnemyTypeBasic(150 + (x * 40), 25 + (y * 40), 1, 3, bulletHandler, speedEnemies, scoreIncrement, violence, bulletSpeed, stateMachine, spritePath);
                enemies.add(enemy);
            }
        }
    }
}
