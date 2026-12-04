package com.name.frontend.singleton;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

/**
 * Singleton: shares one F1 sprite sheet between all cars and Grand Prix races.
 * Call init() and dispose() on the libGDX render thread.
 */
public final class CarAssetManager implements Disposable {

    private static CarAssetManager instance;

    private static final String SPRITE_PATH = "F1.jpeg";
    private static final int ROWS = 4;
    private static final int COLUMNS = 5;

    // Approximate margins measured from the supplied 787 x 1280 sprite sheet.
    private static final int HORIZONTAL_MARGIN = 27;
    private static final int VERTICAL_MARGIN = 29;

    // Zero-based sprite indexes, read from left to right, then top to bottom.
    private static final int PLAYER_CAR = 9;
    private static final int[] OPPONENT_CARS = {
        0, 1, 3, 4, 5, 6, 8, 13, 15
    };

    private Texture carSheet;
    private final TextureRegion[] carSprites = new TextureRegion[ROWS * COLUMNS];

    // Prevents other classes from creating another manager.
    private CarAssetManager() {
    }

    // Lazy initialization: creates only one instance.
    public static synchronized CarAssetManager getInstance() {
        if (instance == null) {
            instance = new CarAssetManager();
        }
        return instance;
    }

    // Loads the texture once, not once per car or race.
    public void init() {
        if (isLoaded()) {
            return;
        }

        carSheet = new Texture(Gdx.files.internal(SPRITE_PATH));
        carSheet.setFilter(Texture.TextureFilter.Nearest,
                           Texture.TextureFilter.Nearest);

        int sheetWidth = carSheet.getWidth();
        int sheetHeight = carSheet.getHeight();

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                int left = col * sheetWidth / COLUMNS;
                int right = (col + 1) * sheetWidth / COLUMNS;
                int top = row * sheetHeight / ROWS;
                int bottom = (row + 1) * sheetHeight / ROWS;

                int x = left + HORIZONTAL_MARGIN;
                int y = top + VERTICAL_MARGIN;
                int width = right - left - 2 * HORIZONTAL_MARGIN;
                int height = bottom - top - 2 * VERTICAL_MARGIN;

                int index = row * COLUMNS + col;
                carSprites[index] = new TextureRegion(carSheet, x, y,
                                                      width, height);
            }
        }
    }

    public boolean isLoaded() {
        return carSheet != null;
    }

    public int getCarCount() {
        return carSprites.length;
    }

    // Retrieves an existing sprite without loading a new texture.
    public TextureRegion getCarSprite(int index) {
        if (!isLoaded()) {
            throw new IllegalStateException("Call init() before requesting sprites.");
        }
        if (index < 0 || index >= carSprites.length) {
            throw new IllegalArgumentException("Invalid car index: " + index);
        }
        return carSprites[index];
    }

    public TextureRegion getPlayerSprite() {
        return getCarSprite(PLAYER_CAR);
    }

    public TextureRegion getOpponentSprite(int opponentIndex) {
        if (opponentIndex < 0) {
            throw new IllegalArgumentException("Opponent index cannot be negative.");
        }
        return getCarSprite(OPPONENT_CARS[opponentIndex % OPPONENT_CARS.length]);
    }

    // Releases shared GPU memory when the entire game closes.
    @Override
    public void dispose() {
        if (carSheet != null) {
            carSheet.dispose();
            carSheet = null;
        }
        for (int i = 0; i < carSprites.length; i++) {
            carSprites[i] = null;
        }
    }
}
