package org.aldomanco.game_screen;

import org.aldomanco.display.Display;
import org.aldomanco.handler.EnemyBulletHandler;
import org.aldomanco.levels.LevelConfig;
import org.aldomanco.levels.MultiPlayerLevel;
import org.aldomanco.sprite.SpriteAnimation;
import org.aldomanco.state.StateMachine;
import org.aldomanco.state.SuperStateMachine;
import org.aldomanco.timer.TickTimer;
import org.aldomanco.timer.Timer;

import java.awt.*;

/**
 * Created by unieuro on 1/18/2020.
 */
public class MultiPlayerScreen extends SuperStateMachine {

    private Player player;
    private BasicBlocks blocks;

    private EnemyBulletHandler bulletHandler;

    public static int firstPlayer_SCORE = 0;
    public static int secondPlayer_SCORE = 0;

    private Font font = new Font("Arial", Font.PLAIN, 48);
    private TickTimer gameOverTimer = new TickTimer(120);
    private TickTimer completeTimer = new TickTimer(120);
    private Timer scoreTimer = new Timer();

    private MultiPlayerLevel level;

    private SpriteAnimation wallpaper;
    private Rectangle rectangle;

    private Font fontData = new Font("Arial", Font.PLAIN, 24);

    private int limitBullet, scoreIncrement, violence, rowsOfEnemies;
    double speedEnemies;
    private double bulletSpeed;

    public static int whichPlayer = 1;

    public MultiPlayerScreen(StateMachine stateMachine) {
        super(stateMachine);
        blocks = new BasicBlocks();
        bulletHandler = new EnemyBulletHandler();
        player = new Player(Display.WIDTH / 2 - 50, Display.HEIGHT - 175, 50, 50, blocks, 200);

        applyLevelConfig(1);

        level = new MultiPlayerLevel(player, bulletHandler, limitBullet, speedEnemies, scoreIncrement, violence, bulletSpeed, 1, rowsOfEnemies);

        wallpaper = new SpriteAnimation(0, 0, 1, 29, 100, "/org/aldomanco/media/sprites/GiphyGameScreen.png");
        wallpaper.setWidth(800);
        wallpaper.setHeight(700);

        this.setRectangle(new Rectangle((int) wallpaper.getXPosition(), (int) wallpaper.getYPosition(), wallpaper.getWidth(), wallpaper.getHeight()));
        wallpaper.setLoop(true);
    }

    private void applyLevelConfig(int levelNumber) {
        LevelConfig config = LevelConfig.forLevel(levelNumber);
        this.limitBullet = config.limitBullet;
        this.speedEnemies = config.speedEnemies;
        this.scoreIncrement = config.scoreIncrement;
        this.violence = config.violence;
        this.bulletSpeed = config.bulletSpeed;
        this.rowsOfEnemies = config.rowsOfEnemies;
    }

    @SuppressWarnings("all")
    public void update(double lastLoopTicks) {

        wallpaper.update(lastLoopTicks);
        this.getRectangle().x = (int) wallpaper.getXPosition();

        player.update(lastLoopTicks);
        level.update(lastLoopTicks, blocks);

        if (level.isGameOver()) {

            gameOverTimer.tick(lastLoopTicks);

            if (gameOverTimer.isEventReady()) {

                level.reset();

                if (whichPlayer == 1) {
                    whichPlayer = 2;
                    applyLevelConfig(1);
                } else if (whichPlayer == 2) {
                    System.out.println("23");
                    whichPlayer = 1;
                    applyLevelConfig(1);
                    ScoreScreen.state = 2;
                    getStateMachine().setState((byte) 3);
                }

                level = new MultiPlayerLevel(player, bulletHandler, limitBullet, speedEnemies, scoreIncrement, violence, bulletSpeed, 1, rowsOfEnemies);
                blocks.reset();
                bulletHandler.reset();
            }
        }

        if (level.isComplete()) {

            completeTimer.tick(lastLoopTicks);

            if (completeTimer.isEventReady()) {

                level.reset();

                if (level.getCurrentLevel() < 10) {
                    int nextLevel = level.getCurrentLevel() + 1;
                    applyLevelConfig(nextLevel);
                    level.setCurrentLevel(nextLevel);
                } else if (level.getCurrentLevel() == 10) {

                    if (whichPlayer == 1) {
                        whichPlayer = 2;
                        applyLevelConfig(1);
                        level.setCurrentLevel(1);
                        blocks.reset();
                        bulletHandler.reset();
                    } else {
                        ScoreScreen.state = 2;
                        getStateMachine().setState((byte) 3);
                        whichPlayer = 1;
                        applyLevelConfig(1);
                        level.setCurrentLevel(1);
                        blocks.reset();
                        bulletHandler.reset();
                    }
                }

                level = new MultiPlayerLevel(player, bulletHandler, limitBullet, speedEnemies, scoreIncrement, violence, bulletSpeed, getLevel(), rowsOfEnemies);
            }
        }
    }

    @SuppressWarnings("all")
    public void draw(Graphics2D graphic) {

        wallpaper.draw(graphic);

        graphic.setColor(Color.CYAN);
        graphic.setFont(fontData);
        graphic.drawString("First Player Score: " + firstPlayer_SCORE, 5, 625);

        graphic.setColor(Color.CYAN);
        graphic.drawString("Second Player Score: " + secondPlayer_SCORE, 5, 655);

        graphic.setColor(Color.CYAN);
        graphic.drawString("Health: " + player.getHealth(), 405, 625);

        graphic.setColor(Color.CYAN);
        graphic.drawString("Level: " + getLevel(), 405, 655);

        graphic.setColor(Color.CYAN);
        graphic.drawString("Bullets: " + player.getLimitBullet(), 405, 685);

        blocks.draw(graphic);
        player.draw(graphic);
        level.draw(graphic);

        if (level.isGameOver()) {

            graphic.setColor(Color.RED);
            graphic.setFont(font);
            String textGameOver = "GAME OVER!";
            int textGameOverWidth = graphic.getFontMetrics().stringWidth(textGameOver);
            graphic.drawString(textGameOver, (Display.WIDTH / 2) - (textGameOverWidth / 2), Display.HEIGHT / 2);

            if (scoreTimer.timerEvent(3000)) {

                if (whichPlayer == 2) {
                    ScoreScreen.state = 2;
                    getStateMachine().setState((byte) 3);
                    level.reset();
                }
            }
        }

        if (level.isComplete()) {
            graphic.setColor(Color.GREEN);
            graphic.setFont(font);
            String textComplete = "LEVEL COMPLETE!";
            int textCompleteWidth = graphic.getFontMetrics().stringWidth(textComplete);
            graphic.drawString(textComplete, (Display.WIDTH / 2) - (textCompleteWidth / 2), Display.HEIGHT / 2);
        }
    }

    @SuppressWarnings("all")
    public int getLevel() {

        switch (this.level.getCurrentLevel()) {

            case 1:
                return 1;
            case 2:
                return 2;
            case 3:
                return 3;
            case 4:
                return 4;
            case 5:
                return 5;
            case 6:
                return 6;
            case 7:
                return 7;
            case 8:
                return 8;
            case 9:
                return 9;
            case 10:
                return 10;
            default:
                this.level.setCurrentLevel(1);
                return 1;
        }
    }

    public void initialize(Canvas canvas) {
        canvas.addKeyListener(player);
    }

    public Rectangle getRectangle() {
        return rectangle;
    }

    public void setRectangle(Rectangle rectangle) {
        this.rectangle = rectangle;
    }
}
