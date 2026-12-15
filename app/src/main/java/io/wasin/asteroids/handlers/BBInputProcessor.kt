package io.wasin.asteroids.handlers

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputAdapter

/**
 * Created by haxpor on 5/16/17.
 */
class BBInputProcessor : InputAdapter() {

    /** Keyboard, Mouse, and Touch **/
    override fun mouseMoved(screenX: Int, screenY: Int): Boolean {
        BBInput.screenX = screenX
        BBInput.screenY = screenY
        return true
    }

    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        // keyboard
        BBInput.screenX = screenX
        BBInput.screenY = screenY
        BBInput.down = true

        // mouse
        BBInput.mouseDown = true
        if (button == Input.Buttons.LEFT) {
            BBInput.setMouseKey(BBInput.MouseKey.LEFT, true)
        }
        if (button == Input.Buttons.RIGHT) {
            BBInput.setMouseKey(BBInput.MouseKey.RIGHT, true)
        }

        return true
    }

    override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int): Boolean {
        // keyboard
        BBInput.screenX = screenX
        BBInput.screenY = screenY
        BBInput.down = false

        // mouse
        BBInput.mouseDown = false
        if (button == Input.Buttons.LEFT) {
            BBInput.setMouseKey(BBInput.MouseKey.LEFT, false)
        }
        if (button == Input.Buttons.RIGHT) {
            BBInput.setMouseKey(BBInput.MouseKey.RIGHT, false)
        }

        return true
    }

    override fun touchDragged(screenX: Int, screenY: Int, pointer: Int): Boolean {
        BBInput.screenX = screenX
        BBInput.screenY = screenY
        BBInput.down = true
        BBInput.mouseDown = true
        return true
    }

    override fun keyDown(keycode: Int): Boolean {
        if (keycode == Input.Keys.ENTER) {
            BBInput.setButtonKey(BBInput.ButtonKey.ENTER, true)
        }
        if (keycode == Input.Keys.ESCAPE) {
            BBInput.setButtonKey(BBInput.ButtonKey.ESCAPE, true)
        }
        if (keycode == Input.Keys.SPACE) {
            BBInput.setButtonKey(BBInput.ButtonKey.SPACE, true)
        }
        if (keycode == Input.Keys.SHIFT_LEFT || keycode == Input.Keys.SHIFT_RIGHT) {
            BBInput.setButtonKey(BBInput.ButtonKey.SHIFT, true)
        }
        if (keycode == Input.Keys.LEFT) {
            BBInput.setButtonKey(BBInput.ButtonKey.LEFT, true)
        }
        if (keycode == Input.Keys.RIGHT) {
            BBInput.setButtonKey(BBInput.ButtonKey.RIGHT, true)
        }
        if (keycode == Input.Keys.UP) {
            BBInput.setButtonKey(BBInput.ButtonKey.UP, true)
        }
        if (keycode == Input.Keys.DOWN) {
            BBInput.setButtonKey(BBInput.ButtonKey.DOWN, true)
        }
        return true
    }

    override fun keyUp(keycode: Int): Boolean {
        if (keycode == Input.Keys.ENTER) {
            BBInput.setButtonKey(BBInput.ButtonKey.ENTER, false)
        }
        if (keycode == Input.Keys.ESCAPE) {
            BBInput.setButtonKey(BBInput.ButtonKey.ESCAPE, false)
        }
        if (keycode == Input.Keys.SPACE) {
            BBInput.setButtonKey(BBInput.ButtonKey.SPACE, false)
        }
        if (keycode == Input.Keys.SHIFT_LEFT || keycode == Input.Keys.SHIFT_RIGHT) {
            BBInput.setButtonKey(BBInput.ButtonKey.SHIFT, false)
        }
        if (keycode == Input.Keys.LEFT) {
            BBInput.setButtonKey(BBInput.ButtonKey.LEFT, false)
        }
        if (keycode == Input.Keys.RIGHT) {
            BBInput.setButtonKey(BBInput.ButtonKey.RIGHT, false)
        }
        if (keycode == Input.Keys.UP) {
            BBInput.setButtonKey(BBInput.ButtonKey.UP, false)
        }
        if (keycode == Input.Keys.DOWN) {
            BBInput.setButtonKey(BBInput.ButtonKey.DOWN, false)
        }
        return true
    }

}