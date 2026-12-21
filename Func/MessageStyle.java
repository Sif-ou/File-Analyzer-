package Func;

import javafx.scene.control.TextArea;

/**
 * Strategy pattern (enum form): each style is a strategy that knows how to apply itself to a text area.
 * The CONTEXT that holds a strategy and can swap it is OutputPanel.
 * Adding a style (WARNING, SUCCESS...) means adding one constant here.
 */
public enum MessageStyle {

	ERROR {
		@Override
		public void apply ( TextArea area ) {
			area.setStyle( "-fx-text-fill: red ;" ) ;
		}
	},

	WARNING {
		@Override
		public void apply ( TextArea area ) {
			area.setStyle( "-fx-text-fill: darkorange ;" ) ;
		}
	},

	NORMAL {
		@Override
		public void apply ( TextArea area ) {
			area.setStyle( "" ) ;                    // back to the default look
		}
	} ;

	public abstract void apply ( TextArea area ) ;

}
