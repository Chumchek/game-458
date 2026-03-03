package com.factory.bricksmash;

/** Defines brick layouts for all levels.
 *  Grid is BRICK_ROWS × BRICK_COLS (6 rows, 10 cols), row 0 = topmost.
 *  Values: 0=empty, 1=red(1hit), 2=blue(2hits), 3=green(3hits), 4=gold(1hit bonus). */
public class LevelData {

    public static int[][] getLevel(int level) {
        switch (level) {
            case  1: return LEVEL_1;
            case  2: return LEVEL_2;
            case  3: return LEVEL_3;
            case  4: return LEVEL_4;
            case  5: return LEVEL_5;
            case  6: return LEVEL_6;
            case  7: return LEVEL_7;
            case  8: return LEVEL_8;
            case  9: return LEVEL_9;
            case 10: return LEVEL_10;
            default: return LEVEL_1;
        }
    }

    // Level 1 – three rows of red bricks
    private static final int[][] LEVEL_1 = {
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
    };

    // Level 2 – red checkerboard
    private static final int[][] LEVEL_2 = {
        {1, 0, 1, 0, 1, 0, 1, 0, 1, 0},
        {0, 1, 0, 1, 0, 1, 0, 1, 0, 1},
        {1, 0, 1, 0, 1, 0, 1, 0, 1, 0},
        {0, 1, 0, 1, 0, 1, 0, 1, 0, 1},
        {1, 0, 1, 0, 1, 0, 1, 0, 1, 0},
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
    };

    // Level 3 – pyramid
    private static final int[][] LEVEL_3 = {
        {0, 0, 0, 0, 1, 1, 0, 0, 0, 0},
        {0, 0, 0, 1, 1, 1, 1, 0, 0, 0},
        {0, 0, 1, 1, 1, 1, 1, 1, 0, 0},
        {0, 1, 1, 1, 1, 1, 1, 1, 1, 0},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
    };

    // Level 4 – alternating red/blue rows
    private static final int[][] LEVEL_4 = {
        {2, 2, 2, 2, 2, 2, 2, 2, 2, 2},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
        {2, 2, 2, 2, 2, 2, 2, 2, 2, 2},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
        {2, 2, 2, 2, 2, 2, 2, 2, 2, 2},
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 0},
    };

    // Level 5 – red/blue checkerboard
    private static final int[][] LEVEL_5 = {
        {2, 1, 2, 1, 2, 1, 2, 1, 2, 1},
        {1, 2, 1, 2, 1, 2, 1, 2, 1, 2},
        {2, 1, 2, 1, 2, 1, 2, 1, 2, 1},
        {1, 2, 1, 2, 1, 2, 1, 2, 1, 2},
        {2, 1, 2, 1, 2, 1, 2, 1, 2, 1},
        {1, 2, 1, 2, 1, 2, 1, 2, 1, 2},
    };

    // Level 6 – red/blue 2×2 tiles
    private static final int[][] LEVEL_6 = {
        {2, 2, 1, 1, 2, 2, 1, 1, 2, 2},
        {2, 2, 1, 1, 2, 2, 1, 1, 2, 2},
        {1, 1, 2, 2, 1, 1, 2, 2, 1, 1},
        {1, 1, 2, 2, 1, 1, 2, 2, 1, 1},
        {2, 2, 1, 1, 2, 2, 1, 1, 2, 2},
        {2, 2, 1, 1, 2, 2, 1, 1, 2, 2},
    };

    // Level 7 – three-colour stripes
    private static final int[][] LEVEL_7 = {
        {3, 3, 3, 3, 3, 3, 3, 3, 3, 3},
        {2, 2, 2, 2, 2, 2, 2, 2, 2, 2},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
        {2, 2, 2, 2, 2, 2, 2, 2, 2, 2},
        {3, 3, 3, 3, 3, 3, 3, 3, 3, 3},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
    };

    // Level 8 – diagonal pattern
    private static final int[][] LEVEL_8 = {
        {3, 0, 2, 0, 1, 1, 0, 2, 0, 3},
        {0, 3, 0, 2, 1, 1, 2, 0, 3, 0},
        {2, 0, 3, 0, 2, 2, 0, 3, 0, 2},
        {0, 2, 0, 3, 2, 2, 3, 0, 2, 0},
        {1, 1, 2, 2, 3, 3, 2, 2, 1, 1},
        {3, 2, 1, 0, 3, 3, 0, 1, 2, 3},
    };

    // Level 9 – concentric rings with gold corners
    private static final int[][] LEVEL_9 = {
        {4, 3, 3, 3, 3, 3, 3, 3, 3, 4},
        {3, 4, 2, 2, 2, 2, 2, 2, 4, 3},
        {3, 2, 4, 1, 1, 1, 1, 4, 2, 3},
        {3, 2, 1, 4, 0, 0, 4, 1, 2, 3},
        {3, 2, 2, 2, 4, 4, 2, 2, 2, 3},
        {4, 3, 3, 3, 3, 3, 3, 3, 3, 4},
    };

    // Level 10 – maximum density, all types
    private static final int[][] LEVEL_10 = {
        {4, 3, 4, 3, 4, 3, 4, 3, 4, 3},
        {3, 4, 3, 4, 3, 4, 3, 4, 3, 4},
        {2, 2, 3, 3, 2, 2, 3, 3, 2, 2},
        {2, 2, 3, 3, 2, 2, 3, 3, 2, 2},
        {1, 2, 3, 4, 1, 2, 3, 4, 1, 2},
        {4, 3, 2, 1, 4, 3, 2, 1, 4, 3},
    };
}
