package Func;

import javafx.scene.control.TextArea;
import javafx.scene.text.Font;

/**
 * Strategy pattern - the CONTEXT.
 * Holds the current MessageStyle (the strategy) and can swap it at runtime.
 */
public class OutputPanel {

	private final TextArea area ;
	private MessageStyle style = MessageStyle.NORMAL ;

	public OutputPanel ( TextArea area ) {
		this.area = area ;
	}

	/** Swaps the strategy. */
	public void setStyle ( MessageStyle style ) {
		this.style = style ;
	}

	public MessageStyle getStyle () {
		return style ;
	}

	/** Shows the text using the current strategy. */
	public void show ( String text ) {
		area.setText( text ) ;
		area.setFont( new Font( area.getFont().getName() , 13 ) ) ;
		style.apply( area ) ;
	}

	/** Convenience: pick the style and show in one call. */
	public void show ( MessageStyle style , String text ) {
		setStyle( style ) ;
		show( text ) ;
	}

}
