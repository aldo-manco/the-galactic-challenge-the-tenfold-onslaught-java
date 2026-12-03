package org.aldomanco.levels;

/**
 * Shared configuration table for levels 1 through 10.
 */
public final class LevelConfig {

    private static final double MAX_BULLET_SPEED = 2.5d;
    private static final int MIN_VIOLENCE = 10_000;

    private static final LevelConfig[] LEVELS = {
        new LevelConfig(100, 80, 1.2, 1, 5),
        new LevelConfig(96, 78, 1.25, 2, 5),
        new LevelConfig(92, 76, 1.3, 3, 5),
        new LevelConfig(88, 74, 1.35, 3, 5),
        new LevelConfig(84, 72, 1.4, 4, 5),
        new LevelConfig(80, 70, 1.45, 4, 5),
        new LevelConfig(80, 69, 1.3, 5, 6),
        new LevelConfig(80, 68, 1.35, 5, 6),
        new LevelConfig(80, 67, 1.2, 6, 6),
        new LevelConfig(80, 66, 1.2, 7, 5)
    };

    public final int limitBullet;
    public final double speedEnemies;
    public final int scoreIncrement;
    public final int violence;
    public final double bulletSpeed;
    public final int rowsOfEnemies;

    private LevelConfig(int dcnPercent, int limitBullet, double speedEnemies, int scoreIncrement, int rowsOfEnemies) {
        this.limitBullet = limitBullet;
        this.speedEnemies = speedEnemies;
        this.scoreIncrement = scoreIncrement;
        this.violence = (int) Math.round(MIN_VIOLENCE / (dcnPercent / 100.0));
        this.bulletSpeed = MAX_BULLET_SPEED * (dcnPercent / 100.0);
        this.rowsOfEnemies = rowsOfEnemies;
    }

    public static LevelConfig forLevel(int levelNumber) {
        if (levelNumber < 1 || levelNumber > LEVELS.length) {
            return LEVELS[0];
        }
        return LEVELS[levelNumber - 1];
    }
}
