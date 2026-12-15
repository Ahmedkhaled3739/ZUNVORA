package de.swagner.paxbritannica;

import com.badlogic.gdx.Game;

import de.swagner.paxbritannica.mainmenu.MainMenu;

public class PaxBritannica extends Game {
	@Override 
	public void create () {
		Resources.getInstance().reInit();
		GameInstance.getInstance().resetGame();
		setScreen(new MainMenu(this));
	}

	@Override
	public void dispose () {
		super.dispose();
		if (Resources.instance != null) {
			if (Resources.instance.music != null) {
				Resources.instance.music.stop();
				Resources.instance.music.dispose();
			}
			Resources.instance.dispose();
		}
	}
}
