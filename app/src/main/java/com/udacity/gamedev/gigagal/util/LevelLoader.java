package com.udacity.gamedev.gigagal.util;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.udacity.gamedev.gigagal.Level;
import com.udacity.gamedev.gigagal.entities.Enemy;
import com.udacity.gamedev.gigagal.entities.ExitPortal;
import com.udacity.gamedev.gigagal.entities.GigaGal;
import com.udacity.gamedev.gigagal.entities.Platform;
import com.udacity.gamedev.gigagal.entities.Powerup;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Comparator;


public class LevelLoader {

    public static final String TAG = LevelLoader.class.toString();


    public static Level load(String path) {
        Level level = new Level();


        FileHandle file = Gdx.files.internal(path);

        try {
            JSONObject rootJsonObject = new JSONObject(file.readString("UTF-8"));

            JSONObject composite = rootJsonObject.getJSONObject(Constants.LEVEL_COMPOSITE);

            JSONArray platforms = composite.optJSONArray(Constants.LEVEL_9PATCHES);
            if (platforms != null) {
                loadPlatforms(platforms, level);
            }

            JSONArray nonPlatformObjects = composite.optJSONArray(Constants.LEVEL_IMAGES);
            if (nonPlatformObjects != null) {
                loadNonPlatformEntities(level, nonPlatformObjects);
            }

        } catch (Exception ex) {
            Gdx.app.log(TAG, ex.getMessage());
            Gdx.app.log(TAG, Constants.LEVEL_ERROR_MESSAGE);
        }

        return level;
    }

    private static Vector2 extractXY(JSONObject object) {
        float x = (float) object.optDouble(Constants.LEVEL_X_KEY, 0.0);
        float y = (float) object.optDouble(Constants.LEVEL_Y_KEY, 0.0);
        return new Vector2(x, y);
    }

    private static void loadNonPlatformEntities(Level level, JSONArray nonPlatformObjects) throws JSONException {
        for (int i = 0; i < nonPlatformObjects.length(); i++) {
            JSONObject item = nonPlatformObjects.getJSONObject(i);

            final Vector2 imagePosition = extractXY(item);
            final String imageName = item.optString(Constants.LEVEL_IMAGENAME_KEY, "");

            if (imageName.equals(Constants.POWERUP_SPRITE)) {
                final Vector2 powerupPosition = imagePosition.add(Constants.POWERUP_CENTER);
                Gdx.app.log(TAG, "Loaded a powerup at " + powerupPosition);
                level.getPowerups().add(new Powerup(powerupPosition));
            } else if (imageName.equals(Constants.STANDING_RIGHT)) {
                final Vector2 gigaGalPosition = imagePosition.add(Constants.GIGAGAL_EYE_POSITION);
                Gdx.app.log(TAG, "Loaded GigaGal at " + gigaGalPosition);
                level.setGigaGal(new GigaGal(gigaGalPosition, level));
            } else if (imageName.equals(Constants.EXIT_PORTAL_SPRITE_1)) {
                final Vector2 exitPortalPosition = imagePosition.add(Constants.EXIT_PORTAL_CENTER);
                Gdx.app.log(TAG, "Loaded the exit portal at " + exitPortalPosition);
                level.setExitPortal(new ExitPortal(exitPortalPosition));
            }

        }
    }


    private static void loadPlatforms(JSONArray array, Level level) throws JSONException {

        Array<Platform> platformArray = new Array<Platform>();

        for (int i = 0; i < array.length(); i++) {
            final JSONObject platformObject = array.getJSONObject(i);

            Vector2 bottomLeft = extractXY(platformObject);

            final float width = (float) platformObject.getDouble(Constants.LEVEL_WIDTH_KEY);
            final float height = (float) platformObject.getDouble(Constants.LEVEL_HEIGHT_KEY);


            final Platform platform = new Platform(bottomLeft.x, bottomLeft.y + height, width, height);

            platformArray.add(platform);


            final String identifier = platformObject.optString(Constants.LEVEL_IDENTIFIER_KEY, "");


            if (!identifier.isEmpty() && identifier.equals(Constants.LEVEL_ENEMY_TAG)) {
                final Enemy enemy = new Enemy(platform);
                level.getEnemies().add(enemy);
            }


        }


        platformArray.sort(new Comparator<Platform>() {
            @Override
            public int compare(Platform o1, Platform o2) {
                if (o1.top < o2.top) {
                    return 1;
                } else if (o1.top > o2.top) {
                    return -1;
                }
                return 0;
            }
        });

        level.getPlatforms().addAll(platformArray);

    }

}
